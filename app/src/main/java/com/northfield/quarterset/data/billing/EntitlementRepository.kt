package com.northfield.quarterset.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.android.billingclient.api.acknowledgePurchase
import com.android.billingclient.api.queryProductDetails
import com.android.billingclient.api.queryPurchasesAsync
import com.northfield.quarterset.data.local.UserPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class BillingPlanId(val productId: String, val isSubscription: Boolean, val fallbackPrice: String) {
    MONTHLY("quarterset_pro_monthly", true, "$5.99/mo"),
    YEARLY("quarterset_pro_yearly", true, "$39.99/yr"),
    LIFETIME("quarterset_pro_lifetime", false, "$69.99"),
}

data class BillingPlanOffer(
    val plan: BillingPlanId,
    val formattedPrice: String,
    val isAvailableInStore: Boolean,
)

data class EntitlementState(
    val isPro: Boolean = false,
    val hasPlayEntitlement: Boolean = false,
    val isDebugPreviewEnabled: Boolean = false,
    val hasPendingPurchase: Boolean = false,
    val isBillingReady: Boolean = false,
    val offers: List<BillingPlanOffer> = BillingPlanId.entries.map {
        BillingPlanOffer(it, it.fallbackPrice, false)
    },
    val statusMessage: String? = null,
)

class EntitlementRepository(
    context: Context,
    private val prefsRepo: UserPreferencesRepository,
) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val mutableState = MutableStateFlow(EntitlementState())
    val state: StateFlow<EntitlementState> = mutableState.asStateFlow()

    private val productDetailsMap = mutableMapOf<String, ProductDetails>()
    private var subsEntitled = false
    private var inappEntitled = false
    private var pendingPurchaseDetected = false
    private var debugPreviewFlag = false

    private val purchasesUpdatedListener = PurchasesUpdatedListener { result, purchases ->
        if (result.responseCode == BillingClient.BillingResponseCode.OK && purchases != null) {
            scope.launch {
                handlePurchasesList(purchases)
                recomputeEntitlement()
            }
        } else if (result.responseCode == BillingClient.BillingResponseCode.USER_CANCELED) {
            mutableState.update { it.copy(statusMessage = "Purchase canceled") }
        } else if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            mutableState.update { it.copy(statusMessage = result.debugMessage.ifBlank { "Billing unavailable" }) }
        }
    }

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(purchasesUpdatedListener)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build(),
        )
        .build()

    init {
        scope.launch {
            prefsRepo.prefsFlow.collect { prefs ->
                debugPreviewFlag = prefs.debugProPreview
                recomputeEntitlement()
            }
        }
        connectAndRefresh()
    }

    fun connectAndRefresh() {
        if (billingClient.isReady) {
            scope.launch { refreshAll() }
            return
        }
        runCatching {
            billingClient.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(result: BillingResult) {
                        val ready = result.responseCode == BillingClient.BillingResponseCode.OK
                        mutableState.update { it.copy(isBillingReady = ready) }
                        if (ready) {
                            scope.launch { refreshAll() }
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        mutableState.update { it.copy(isBillingReady = false) }
                    }
                },
            )
        }
    }

    fun onResume() {
        if (billingClient.isReady) {
            scope.launch { queryExistingPurchases() }
        } else {
            connectAndRefresh()
        }
    }

    suspend fun restorePurchases(): Boolean {
        if (!billingClient.isReady) {
            connectAndRefresh()
            mutableState.update { it.copy(statusMessage = "Play Store unavailable offline") }
            return false
        }
        queryExistingPurchases()
        val active = subsEntitled || inappEntitled
        mutableState.update {
            it.copy(
                statusMessage = if (active) {
                    "Pro entitlement restored"
                } else {
                    "No active Play purchases found"
                },
            )
        }
        return active
    }

    fun launchPurchase(activity: Activity, plan: BillingPlanId) {
        val details = productDetailsMap[plan.productId]
        if (!billingClient.isReady || details == null) {
            mutableState.update {
                it.copy(statusMessage = "Google Play SKU ${plan.productId} requires Play Store connection")
            }
            return
        }
        val pdParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        if (plan.isSubscription) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken != null) {
                pdParamsBuilder.setOfferToken(offerToken)
            }
        }
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(pdParamsBuilder.build()))
            .build()
        billingClient.launchBillingFlow(activity, flowParams)
    }

    fun clearStatusMessage() {
        mutableState.update { it.copy(statusMessage = null) }
    }

    private suspend fun refreshAll() {
        querySkuCatalog()
        queryExistingPurchases()
    }

    private suspend fun querySkuCatalog() = withContext(Dispatchers.IO) {
        val subsParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                BillingPlanId.entries.filter { it.isSubscription }.map { plan ->
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(plan.productId)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build()
                },
            )
            .build()

        val inappParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                BillingPlanId.entries.filter { !it.isSubscription }.map { plan ->
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(plan.productId)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build()
                },
            )
            .build()

        val subsRes = runCatching { billingClient.queryProductDetails(subsParams) }.getOrNull()
        val inappRes = runCatching { billingClient.queryProductDetails(inappParams) }.getOrNull()

        subsRes?.productDetailsList?.forEach { pd -> productDetailsMap[pd.productId] = pd }
        inappRes?.productDetailsList?.forEach { pd -> productDetailsMap[pd.productId] = pd }

        val updatedOffers = BillingPlanId.entries.map { plan ->
            val pd = productDetailsMap[plan.productId]
            val price = if (pd == null) {
                plan.fallbackPrice
            } else if (plan.isSubscription) {
                pd.subscriptionOfferDetails
                    ?.firstOrNull()
                    ?.pricingPhases
                    ?.pricingPhaseList
                    ?.firstOrNull()
                    ?.formattedPrice ?: plan.fallbackPrice
            } else {
                pd.oneTimePurchaseOfferDetails?.formattedPrice ?: plan.fallbackPrice
            }
            BillingPlanOffer(
                plan = plan,
                formattedPrice = price,
                isAvailableInStore = pd != null,
            )
        }
        mutableState.update { it.copy(offers = updatedOffers) }
    }

    private suspend fun queryExistingPurchases() = withContext(Dispatchers.IO) {
        val subsResult = runCatching {
            billingClient.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.SUBS).build(),
            )
        }.getOrNull()

        val inappResult = runCatching {
            billingClient.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build(),
            )
        }.getOrNull()

        pendingPurchaseDetected = false

        if (subsResult?.billingResult?.responseCode == BillingClient.BillingResponseCode.OK) {
            val subPlans = BillingPlanId.entries.filter { it.isSubscription }
            subsEntitled = processCategoryPurchases(subsResult.purchasesList, subPlans)
        }
        if (inappResult?.billingResult?.responseCode == BillingClient.BillingResponseCode.OK) {
            val inappPlans = BillingPlanId.entries.filter { !it.isSubscription }
            inappEntitled = processCategoryPurchases(inappResult.purchasesList, inappPlans)
        }
        recomputeEntitlement()
    }

    private suspend fun handlePurchasesList(purchases: List<Purchase>) {
        val subIds = BillingPlanId.entries.filter { it.isSubscription }.map { it.productId }.toSet()
        val inappIds = BillingPlanId.entries.filter { !it.isSubscription }.map { it.productId }.toSet()
        for (purchase in purchases) {
            if (purchase.purchaseState == Purchase.PurchaseState.PENDING) {
                pendingPurchaseDetected = true
                continue
            }
            if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                acknowledgeIfNeeded(purchase)
                if (purchase.products.any { it in subIds }) subsEntitled = true
                if (purchase.products.any { it in inappIds }) inappEntitled = true
            }
        }
    }

    private suspend fun processCategoryPurchases(
        purchases: List<Purchase>,
        plans: List<BillingPlanId>,
    ): Boolean {
        val validIds = plans.map { it.productId }.toSet()
        var active = false
        for (purchase in purchases) {
            if (purchase.products.none { it in validIds }) continue
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    acknowledgeIfNeeded(purchase)
                    active = true
                }
                Purchase.PurchaseState.PENDING -> {
                    pendingPurchaseDetected = true
                }
            }
        }
        return active
    }

    private suspend fun acknowledgeIfNeeded(purchase: Purchase) {
        if (purchase.isAcknowledged) return
        val params = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        runCatching { billingClient.acknowledgePurchase(params) }
    }

    private fun recomputeEntitlement() {
        val hasPlay = subsEntitled || inappEntitled
        mutableState.update {
            it.copy(
                hasPlayEntitlement = hasPlay,
                isDebugPreviewEnabled = debugPreviewFlag,
                hasPendingPurchase = pendingPurchaseDetected,
                isPro = hasPlay || debugPreviewFlag,
            )
        }
    }
}
