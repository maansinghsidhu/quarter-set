package com.northfield.quarterset.data.sync

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.northfield.quarterset.BuildConfig
import com.northfield.quarterset.data.QuarterSetRepository
import com.northfield.quarterset.data.local.UserPreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

enum class CloudSyncStatus {
    LOCAL_ONLY_PREVIEW,
    SIGNED_OUT,
    SYNCING,
    SYNCED,
    ERROR,
}

data class CloudSyncState(
    val isFirebaseConfigured: Boolean = false,
    val signedInEmail: String? = null,
    val signedInUid: String? = null,
    val status: CloudSyncStatus = CloudSyncStatus.LOCAL_ONLY_PREVIEW,
    val lastSyncedEpochMs: Long = 0L,
    val message: String? = null,
)

class CloudSyncRepository(
    context: Context,
    private val ledgerRepo: QuarterSetRepository,
    private val prefsRepo: UserPreferencesRepository,
) {
    private val appContext = context.applicationContext
    private val mutableState = MutableStateFlow(CloudSyncState())
    val state: StateFlow<CloudSyncState> = mutableState.asStateFlow()

    init {
        refreshAuthSnapshot()
    }

    fun refreshAuthSnapshot() {
        val firebaseReady = isFirebaseAvailable()
        if (!firebaseReady) {
            mutableState.update {
                it.copy(
                    isFirebaseConfigured = false,
                    status = CloudSyncStatus.LOCAL_ONLY_PREVIEW,
                    signedInEmail = null,
                    signedInUid = null,
                )
            }
            return
        }
        val auth = tenantAuth()
        val user = auth?.currentUser
        mutableState.update {
            it.copy(
                isFirebaseConfigured = true,
                signedInEmail = user?.email,
                signedInUid = user?.uid,
                status = if (user != null) CloudSyncStatus.SYNCED else CloudSyncStatus.SIGNED_OUT,
            )
        }
    }

    @SuppressLint("DiscouragedApi")
    suspend fun signInWithGoogle(activity: Activity): Result<String> {
        if (!isFirebaseAvailable()) {
            return Result.failure(IllegalStateException("Firebase not provisioned in this build"))
        }
        val webClientIdRes = appContext.resources.getIdentifier(
            "default_web_client_id",
            "string",
            appContext.packageName,
        )
        if (webClientIdRes == 0) {
            return Result.failure(IllegalStateException("Google OAuth web client ID not configured"))
        }
        val webClientId = appContext.getString(webClientIdRes)
        if (webClientId.isBlank()) {
            return Result.failure(IllegalStateException("Google OAuth web client ID is empty"))
        }

        return runCatching {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val credentialManager = CredentialManager.create(activity)
            val result = credentialManager.getCredential(activity, request)
            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleToken = GoogleIdTokenCredential.createFrom(credential.data)
                val firebaseCred = GoogleAuthProvider.getCredential(googleToken.idToken, null)
                val auth = tenantAuth() ?: error("FirebaseAuth unavailable")
                val authResult = auth.signInWithCredential(firebaseCred).await()
                val email = authResult.user?.email ?: "Signed in"
                refreshAuthSnapshot()
                email
            } else {
                error("Unsupported credential type")
            }
        }.onFailure { err ->
            mutableState.update { it.copy(status = CloudSyncStatus.ERROR, message = err.message) }
        }
    }

    suspend fun signOut() {
        runCatching { tenantAuth()?.signOut() }
        refreshAuthSnapshot()
    }

    suspend fun syncNow(): Result<Int> = withContext(Dispatchers.IO) {
        if (!isFirebaseAvailable()) {
            return@withContext Result.failure(IllegalStateException("Local preview mode"))
        }
        val uid = tenantAuth()?.currentUser?.uid
            ?: return@withContext Result.failure(IllegalStateException("Sign in required for cloud sync"))

        mutableState.update { it.copy(status = CloudSyncStatus.SYNCING, message = null) }
        return@withContext runCatching {
            val db = FirebaseFirestore.getInstance(
                FirebaseApp.getInstance(),
                BuildConfig.FIRESTORE_DATABASE_ID,
            )
            val payload = ledgerRepo.exportBackupPayload()
            val userRoot = db.collection("users").document(uid)

            var count = 0
            payload.configs.forEach { cfg ->
                userRoot.collection("records").document("tax_years")
                    .collection("items").document(cfg.taxYear.toString())
                    .set(
                        mapOf(
                            "taxYear" to cfg.taxYear,
                            "filingStatus" to cfg.filingStatus.name,
                            "stateTaxRatePercent" to cfg.stateTaxRatePercent,
                            "priorYearTotalTaxCents" to cfg.priorYearTotalTaxCents,
                            "priorYearAgiCents" to cfg.priorYearAgiCents,
                            "homeTotalSqFt" to cfg.homeTotalSqFt,
                            "officeSqFt" to cfg.officeSqFt,
                            "useSimplifiedHomeOffice" to cfg.useSimplifiedHomeOffice,
                            "actualHomeExpensesAnnualCents" to cfg.actualHomeExpensesAnnualCents,
                            "mileageRateCentsPerMile" to cfg.mileageRateCentsPerMile,
                        ),
                        SetOptions.merge(),
                    ).await()
                count++
            }
            payload.incomeEntries.forEach { item ->
                userRoot.collection("records").document("income_entries")
                    .collection("items").document(item.id)
                    .set(
                        mapOf(
                            "id" to item.id,
                            "taxYear" to item.taxYear,
                            "quarter" to item.quarter,
                            "clientName" to item.clientName,
                            "amountCents" to item.amountCents,
                            "category" to item.category.name,
                            "receivedDateEpochDays" to item.receivedDateEpochDays,
                            "notes" to item.notes,
                        ),
                        SetOptions.merge(),
                    ).await()
                count++
            }
            payload.deductionEntries.forEach { item ->
                userRoot.collection("records").document("deduction_ledger")
                    .collection("items").document(item.id)
                    .set(
                        mapOf(
                            "id" to item.id,
                            "taxYear" to item.taxYear,
                            "quarter" to item.quarter,
                            "vendorName" to item.vendorName,
                            "amountCents" to item.amountCents,
                            "scheduleCCategory" to item.scheduleCCategory.name,
                            "deductibleRatioPercent" to item.deductibleRatioPercent,
                            "dateEpochDays" to item.dateEpochDays,
                            "notes" to item.notes,
                            "aiClassified" to item.aiClassified,
                        ),
                        SetOptions.merge(),
                    ).await()
                count++
            }
            payload.mileageTrips.forEach { trip ->
                userRoot.collection("records").document("mileage_trips")
                    .collection("items").document(trip.id)
                    .set(
                        mapOf(
                            "id" to trip.id,
                            "taxYear" to trip.taxYear,
                            "quarter" to trip.quarter,
                            "purpose" to trip.purpose,
                            "odometerStartTenths" to trip.odometerStartTenths,
                            "odometerEndTenths" to trip.odometerEndTenths,
                            "milesTenths" to trip.milesTenths,
                            "dateEpochDays" to trip.dateEpochDays,
                            "isRoundTrip" to trip.isRoundTrip,
                        ),
                        SetOptions.merge(),
                    ).await()
                count++
            }
            val nowMs = System.currentTimeMillis()
            userRoot.collection("backups").document("latest")
                .set(mapOf("exportedAtIso" to payload.exportedAtIso, "recordCount" to count, "syncedAtMs" to nowMs))
                .await()
            prefsRepo.setLastCloudSync(nowMs)
            mutableState.update {
                it.copy(
                    status = CloudSyncStatus.SYNCED,
                    lastSyncedEpochMs = nowMs,
                    message = "Synced $count records",
                )
            }
            count
        }.onFailure { err ->
            mutableState.update { it.copy(status = CloudSyncStatus.ERROR, message = err.message) }
        }
    }

    private fun isFirebaseAvailable(): Boolean =
        runCatching { FirebaseApp.getApps(appContext).isNotEmpty() }.getOrDefault(false)

    private fun tenantAuth(): FirebaseAuth? = runCatching {
        FirebaseAuth.getInstance().apply {
            tenantId = BuildConfig.FIREBASE_TENANT_ID
        }
    }.getOrNull()
}
