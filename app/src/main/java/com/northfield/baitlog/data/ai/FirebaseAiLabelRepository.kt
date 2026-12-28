package com.northfield.baitlog.data.ai

import android.content.Context
import android.graphics.Bitmap
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class EpaLabelExtractionResult(
    val productName: String,
    val epaRegNumber: String,
    val activeIngredient: String,
    val activeIngredientPct: Double,
    val minRateFlOzPerGal: Double,
    val maxRateFlOzPerGal: Double,
    val targetPests: String,
    val applicationMethod: String,
    val treatmentNotes: String,
    val sourceMode: String = "OFFLINE_PREVIEW",
)

class FirebaseAiLabelRepository(
    context: Context,
) {
    private val appContext = context.applicationContext
    private val jsonCodec = Json { ignoreUnknownKeys = true }

    suspend fun analyzeLabelOrEvidence(
        bitmap: Bitmap?,
        sampleMode: SampleScanMode,
    ): EpaLabelExtractionResult = withContext(Dispatchers.IO) {
        val firebaseAvailable = runCatching {
            FirebaseApp.getApps(appContext).isNotEmpty()
        }.getOrDefault(false)

        if (!firebaseAvailable) {
            return@withContext offlineFallback(sampleMode)
        }

        val prompt = buildString {
            append("You are an EPA pesticide compliance and pest biology extraction engine. ")
            append("Return ONLY valid JSON matching these keys: ")
            append("productName (string), epaRegNumber (string), activeIngredient (string), ")
            append("activeIngredientPct (number), minRateFlOzPerGal (number), maxRateFlOzPerGal (number), ")
            append("targetPests (string), applicationMethod (string), treatmentNotes (string). ")
            if (bitmap == null) {
                append(
                    when (sampleMode) {
                        SampleScanMode.JUG_LABEL ->
                            "Analyze label text: Termidor SC, EPA Reg No 7969-210, Active Ingredient Fipronil 9.1%, " +
                                "Dilution 0.8 to 1.6 fl oz per gallon for subterranean termite perimeter trench."

                        SampleScanMode.PEST_EVIDENCE ->
                            "Identify evidence: Capsule-shaped rodent droppings 12mm along warehouse baseboard " +
                                "with gnaw marks on corrugated dry food boxes; recommend Norway rat bait station service."
                    },
                )
            } else {
                append(
                    "Extract EPA label registration #, active ingredient %, min/max dilution fl oz/gal, " +
                        "or identify pest droppings/damage into treatment notes.",
                )
            }
        }

        runCatching {
            val model = Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
                modelName = "gemini-2.5-flash",
                generationConfig = generationConfig {
                    temperature = 0.2f
                    responseMimeType = "application/json"
                },
            )
            val response = if (bitmap != null) {
                model.generateContent(
                    content {
                        image(bitmap)
                        text(prompt)
                    },
                )
            } else {
                model.generateContent(prompt)
            }
            val rawText = response.text?.trim().orEmpty()
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()
            val parsed = jsonCodec.decodeFromString<EpaLabelExtractionResult>(rawText)
            parsed.copy(sourceMode = "GEMINI_2_5_FLASH")
        }.getOrElse {
            offlineFallback(sampleMode)
        }
    }

    private fun offlineFallback(sampleMode: SampleScanMode): EpaLabelExtractionResult =
        when (sampleMode) {
            SampleScanMode.JUG_LABEL -> EpaLabelExtractionResult(
                productName = "Fipronil 9.1% Termiticide SC",
                epaRegNumber = "7969-210",
                activeIngredient = "Fipronil",
                activeIngredientPct = 9.1,
                minRateFlOzPerGal = 0.8,
                maxRateFlOzPerGal = 1.6,
                targetPests = "Subterranean Termites, Carpenter Ants",
                applicationMethod = "Trench & Rodding",
                treatmentNotes = "Extracted offline preview from EPA Reg # 7969-210: 4 gal finished spray per 10 linear ft.",
                sourceMode = "OFFLINE_PREVIEW",
            )

            SampleScanMode.PEST_EVIDENCE -> EpaLabelExtractionResult(
                productName = "Bifenthrin 7.9% Perimeter SC",
                epaRegNumber = "279-3206",
                activeIngredient = "Bifenthrin",
                activeIngredientPct = 7.9,
                minRateFlOzPerGal = 0.33,
                maxRateFlOzPerGal = 1.0,
                targetPests = "Norway Rat / Perimeter Invaders",
                applicationMethod = "Bait Station Service + 3ft Band",
                treatmentNotes = "Evidence indicates active rodent/harborage traffic along perimeter " +
                    "foundation gap. Inspect S-02/S-03 stations and seal door sweep.",
                sourceMode = "OFFLINE_PREVIEW",
            )
        }
}

enum class SampleScanMode {
    JUG_LABEL,
    PEST_EVIDENCE,
}
