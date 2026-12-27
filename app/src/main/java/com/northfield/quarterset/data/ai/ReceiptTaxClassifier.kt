package com.northfield.quarterset.data.ai

import android.content.Context
import android.graphics.Bitmap
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import com.northfield.quarterset.domain.ScheduleCCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.math.roundToLong

@Serializable
data class ClassifiedReceiptResult(
    val vendorName: String,
    val amountCents: Long,
    val category: ScheduleCCategory,
    val deductibleRatioPercent: Int,
    val rationaleNote: String,
    val poweredByLiveGemini: Boolean,
)

class ReceiptTaxClassifier(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun classifyReceipt(
        rawText: String,
        receiptBitmap: Bitmap? = null,
    ): ClassifiedReceiptResult = withContext(Dispatchers.IO) {
        val firebaseReady = runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)
        if (firebaseReady && (rawText.isNotBlank() || receiptBitmap != null)) {
            val liveResult = runCatching { classifyViaGemini(rawText, receiptBitmap) }.getOrNull()
            if (liveResult != null) {
                return@withContext liveResult
            }
        }
        classifyDeterministicFallback(rawText)
    }

    private suspend fun classifyViaGemini(
        rawText: String,
        receiptBitmap: Bitmap?,
    ): ClassifiedReceiptResult? {
        val model = Firebase.ai.generativeModel("gemini-2.5-flash")
        val prompt = """
            You are an IRS Schedule C receipt & 1099 expense classifier.
            Parse the provided receipt text and/or image and return ONLY valid JSON matching:
            {"vendorName":"string","amountCents":1234,"category":"LINE_27A_SOFTWARE_SUBS",
             "deductibleRatioPercent":100,"rationaleNote":"short note"}
            Allowed category values:
            LINE_8_ADVERTISING, LINE_15_INSURANCE, LINE_17_LEGAL_PROF, LINE_18_OFFICE,
            LINE_22_SUPPLIES, LINE_24A_TRAVEL, LINE_24B_MEALS_50PCT, LINE_25_UTILITIES,
            LINE_27A_SOFTWARE_SUBS.
            Note: Business meals (LINE_24B_MEALS_50PCT) use deductibleRatioPercent = 50.
            Input text: $rawText
        """.trimIndent()

        val response = model.generateContent(
            content {
                if (receiptBitmap != null) {
                    image(receiptBitmap)
                }
                text(prompt)
            },
        )
        val body = response.text?.trim() ?: return null
        val jsonSlice = body.substringAfter("{").substringBeforeLast("}")
        if (jsonSlice.isBlank()) return null
        val parsed = json.decodeFromString<GeminiWireDto>("{$jsonSlice}")
        val category = ScheduleCCategory.entries.firstOrNull { it.name == parsed.category }
            ?: ScheduleCCategory.LINE_22_SUPPLIES
        return ClassifiedReceiptResult(
            vendorName = parsed.vendorName.ifBlank { "Receipt Vendor" },
            amountCents = parsed.amountCents.coerceAtLeast(0L),
            category = category,
            deductibleRatioPercent = parsed.deductibleRatioPercent.coerceIn(1, 100),
            rationaleNote = "${parsed.rationaleNote} (Gemini 2.5 Flash)",
            poweredByLiveGemini = true,
        )
    }

    fun classifyDeterministicFallback(rawText: String): ClassifiedReceiptResult {
        val normalized = rawText.trim()
        val lower = normalized.lowercase()
        val amountCents = extractAmountCents(normalized)

        val (category, ratio, note) = when {
            lower.containsAny("lunch", "dinner", "coffee", "cafe", "bistro", "restaurant", "meal") ->
                Triple(ScheduleCCategory.LINE_24B_MEALS_50PCT, 50, "Business meal capped at 50% per IRS Pub 463")
            lower.containsAny("adobe", "figma", "github", "google", "aws", "slack", "notion", "saas") ->
                Triple(
                    ScheduleCCategory.LINE_27A_SOFTWARE_SUBS,
                    100,
                    "Ordinary business software subscription (Line 27a)",
                )
            lower.containsAny("flight", "hotel", "uber", "lyft", "airlines", "amtrak", "lodging") ->
                Triple(ScheduleCCategory.LINE_24A_TRAVEL, 100, "Business travel away from tax home (Line 24a)")
            lower.containsAny("cpa", "legal", "attorney", "accounting", "tax prep", "consulting") ->
                Triple(ScheduleCCategory.LINE_17_LEGAL_PROF, 100, "Professional & legal services (Line 17)")
            lower.containsAny("insurance", "liability", "e&o", "policy") ->
                Triple(ScheduleCCategory.LINE_15_INSURANCE, 100, "Business liability coverage (Line 15)")
            lower.containsAny("ads", "meta ads", "google ads", "sponsor", "marketing") ->
                Triple(ScheduleCCategory.LINE_8_ADVERTISING, 100, "Client acquisition & advertising (Line 8)")
            lower.containsAny("internet", "fiber", "electric", "phone", "verizon", "t-mobile") ->
                Triple(ScheduleCCategory.LINE_25_UTILITIES, 100, "Business utilities allocation (Line 25)")
            lower.containsAny("desk", "chair", "monitor", "keyboard", "staples", "office") ->
                Triple(ScheduleCCategory.LINE_18_OFFICE, 100, "Office furniture & equipment (Line 18)")
            else ->
                Triple(ScheduleCCategory.LINE_22_SUPPLIES, 100, "General business supplies (Line 22)")
        }

        val vendor = normalized.lineSequence()
            .firstOrNull { it.isNotBlank() }
            ?.replace(Regex("""\$?\d+([.,]\d{2})?"""), "")
            ?.trim()
            ?.take(40)
            ?.ifBlank { "Parsed Receipt" }
            ?: "Receipt Photo"

        return ClassifiedReceiptResult(
            vendorName = vendor,
            amountCents = amountCents,
            category = category,
            deductibleRatioPercent = ratio,
            rationaleNote = "$note [Offline Preview Classifier]",
            poweredByLiveGemini = false,
        )
    }

    private fun extractAmountCents(text: String): Long {
        val match = Regex("""\$?\s*(\d{1,6}(?:\.\d{1,2})?)""").find(text)
        val parsed = match?.groupValues?.getOrNull(1)?.toDoubleOrNull() ?: 48.0
        return (parsed * 100.0).roundToLong()
    }

    private fun String.containsAny(vararg tokens: String): Boolean = tokens.any { this.contains(it) }

    @Serializable
    private data class GeminiWireDto(
        val vendorName: String = "",
        val amountCents: Long = 0L,
        val category: String = "LINE_22_SUPPLIES",
        val deductibleRatioPercent: Int = 100,
        val rationaleNote: String = "",
    )
}
