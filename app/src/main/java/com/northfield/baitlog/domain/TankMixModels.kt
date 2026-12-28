package com.northfield.baitlog.domain

import kotlin.math.ceil

enum class EquipmentRig(
    val id: String,
    val defaultGallons: Double,
) {
    BG_1GAL("bg_1gal", 1.0),
    BACKPACK_4GAL("backpack_4gal", 4.0),
    TRUCK_50GAL("truck_50gal", 50.0),
    POWER_100GAL("power_100gal", 100.0),
    TRENCH_LINEAR("trench_linear", 4.0),
}

enum class DilutionRateMode {
    FL_OZ_PER_1000_SQ_FT,
    FL_OZ_PER_GAL,
    PERCENT_FINISHED_SPRAY,
    LINEAR_FT_TRENCH,
}

enum class ApplicationMethod(val displayLabel: String) {
    PERIMETER_BAND("Perimeter Band"),
    TRENCH_RODDING("Trench & Rodding"),
    CRACK_CREVICE("Crack & Crevice"),
    INTERIOR_GEL("Interior Gel Bait"),
    BAIT_STATION_SERVICE("Bait Station Service"),
}

enum class EpaComplianceStatus {
    WITHIN_LABEL,
    BELOW_MIN_LABEL,
    EXCEEDS_MAX_LABEL,
}

data class ChemicalPreset(
    val id: String,
    val shortcutId: String?,
    val productName: String,
    val epaRegNumber: String,
    val activeIngredient: String,
    val activeIngredientPct: Double,
    val labelMinFlOzPerGal: Double,
    val labelMaxFlOzPerGal: Double,
    val defaultRateMode: DilutionRateMode,
    val defaultRateValue: Double,
    val defaultRig: EquipmentRig,
    val defaultMethod: ApplicationMethod,
    val defaultTargetPest: String,
    val defaultLotBatch: String,
)

object ChemicalCatalog {
    const val SHORTCUT_TERMITICIDE = "shortcut_termiticide_trench"
    const val SHORTCUT_BIFENTHRIN = "shortcut_perimeter_bifenthrin"
    const val SHORTCUT_INTERIOR_GEL = "shortcut_interior_gel"

    val presets: List<ChemicalPreset> = listOf(
        ChemicalPreset(
            id = "perimeter_bifenthrin",
            shortcutId = SHORTCUT_BIFENTHRIN,
            productName = "Bifenthrin 7.9% SC",
            epaRegNumber = "279-3206",
            activeIngredient = "Bifenthrin",
            activeIngredientPct = 7.9,
            labelMinFlOzPerGal = 0.33,
            labelMaxFlOzPerGal = 1.0,
            defaultRateMode = DilutionRateMode.FL_OZ_PER_GAL,
            defaultRateValue = 0.5,
            defaultRig = EquipmentRig.BACKPACK_4GAL,
            defaultMethod = ApplicationMethod.PERIMETER_BAND,
            defaultTargetPest = "Ants, Spiders, Perimeter Invaders",
            defaultLotBatch = "BF-2026-04A",
        ),
        ChemicalPreset(
            id = "termiticide_trench",
            shortcutId = SHORTCUT_TERMITICIDE,
            productName = "Fipronil 9.1% Termiticide",
            epaRegNumber = "7969-210",
            activeIngredient = "Fipronil",
            activeIngredientPct = 9.1,
            labelMinFlOzPerGal = 0.8,
            labelMaxFlOzPerGal = 1.6,
            defaultRateMode = DilutionRateMode.LINEAR_FT_TRENCH,
            defaultRateValue = 0.8,
            defaultRig = EquipmentRig.TRENCH_LINEAR,
            defaultMethod = ApplicationMethod.TRENCH_RODDING,
            defaultTargetPest = "Subterranean Termites",
            defaultLotBatch = "FP-2026-11T",
        ),
        ChemicalPreset(
            id = "interior_gel",
            shortcutId = SHORTCUT_INTERIOR_GEL,
            productName = "Fipronil 0.05% Gel Bait",
            epaRegNumber = "432-1264",
            activeIngredient = "Fipronil",
            activeIngredientPct = 0.05,
            labelMinFlOzPerGal = 0.25,
            labelMaxFlOzPerGal = 1.0,
            defaultRateMode = DilutionRateMode.FL_OZ_PER_1000_SQ_FT,
            defaultRateValue = 0.5,
            defaultRig = EquipmentRig.BG_1GAL,
            defaultMethod = ApplicationMethod.INTERIOR_GEL,
            defaultTargetPest = "German Cockroaches",
            defaultLotBatch = "GL-2026-09C",
        ),
        ChemicalPreset(
            id = "chlorfenapyr_crack",
            shortcutId = null,
            productName = "Chlorfenapyr 21.45% SC",
            epaRegNumber = "7969-285",
            activeIngredient = "Chlorfenapyr",
            activeIngredientPct = 21.45,
            labelMinFlOzPerGal = 0.5,
            labelMaxFlOzPerGal = 1.5,
            defaultRateMode = DilutionRateMode.PERCENT_FINISHED_SPRAY,
            defaultRateValue = 0.125,
            defaultRig = EquipmentRig.BG_1GAL,
            defaultMethod = ApplicationMethod.CRACK_CREVICE,
            defaultTargetPest = "Bed Bugs, Ants, Cockroaches",
            defaultLotBatch = "CF-2026-02K",
        ),
        ChemicalPreset(
            id = "truck_permethrin",
            shortcutId = null,
            productName = "Permethrin 36.8% EC",
            epaRegNumber = "1021-1772",
            activeIngredient = "Permethrin",
            activeIngredientPct = 36.8,
            labelMinFlOzPerGal = 0.4,
            labelMaxFlOzPerGal = 1.6,
            defaultRateMode = DilutionRateMode.FL_OZ_PER_GAL,
            defaultRateValue = 0.8,
            defaultRig = EquipmentRig.TRUCK_50GAL,
            defaultMethod = ApplicationMethod.PERIMETER_BAND,
            defaultTargetPest = "Mosquitoes, Ticks, Perimeter Pests",
            defaultLotBatch = "PM-2026-07R",
        ),
    )

    fun byIdOrDefault(id: String?): ChemicalPreset = presets.firstOrNull { it.id == id } ?: presets.first()

    fun byShortcutId(shortcutId: String?): ChemicalPreset? =
        if (shortcutId.isNullOrBlank()) null else presets.firstOrNull { it.shortcutId == shortcutId }
}

data class TankMixInput(
    val tankGallons: Double,
    val rateMode: DilutionRateMode,
    val rateValue: Double,
    val activeIngredientPct: Double,
    val labelMinFlOzPerGal: Double,
    val labelMaxFlOzPerGal: Double,
    val linearFeetTrench: Double = 40.0,
    val sprayGalPer1000SqFt: Double = 1.0,
)

data class TankMixCalculation(
    val concentrateFlOz: Double,
    val concentrateMl: Double,
    val totalSolutionGallons: Double,
    val waterFillGallons: Double,
    val finishedPctAi: Double,
    val effectiveFlOzPerGal: Double,
    val coverageSqFt: Double,
    val coverageLinearFt: Double,
    val tankBatchesNeeded: Int,
    val complianceStatus: EpaComplianceStatus,
)

object TankMixCalculator {
    private const val FL_OZ_PER_GALLON = 128.0
    private const val ML_PER_FL_OZ = 29.5735
    private const val TRENCH_GAL_PER_10_FT = 4.0
    private const val TRENCH_GAL_PER_FT = TRENCH_GAL_PER_10_FT / 10.0

    fun calculate(input: TankMixInput): TankMixCalculation {
        val safeTankGal = input.tankGallons.coerceIn(0.1, 1000.0)
        val safeRate = input.rateValue.coerceAtLeast(0.0)
        val safeAiPct = input.activeIngredientPct.coerceIn(0.001, 100.0)
        val safeSprayGalPer1000 = input.sprayGalPer1000SqFt.coerceIn(0.25, 10.0)
        val safeLinearFt = input.linearFeetTrench.coerceIn(1.0, 5000.0)

        val totalSolutionGallons: Double
        val concentrateFlOz: Double
        val coverageSqFt: Double
        val coverageLinearFt: Double
        val tankBatches: Int

        when (input.rateMode) {
            DilutionRateMode.FL_OZ_PER_GAL -> {
                totalSolutionGallons = safeTankGal
                concentrateFlOz = safeRate * safeTankGal
                coverageSqFt = (safeTankGal / safeSprayGalPer1000) * 1000.0
                coverageLinearFt = safeTankGal / TRENCH_GAL_PER_FT
                tankBatches = 1
            }

            DilutionRateMode.FL_OZ_PER_1000_SQ_FT -> {
                totalSolutionGallons = safeTankGal
                coverageSqFt = (safeTankGal / safeSprayGalPer1000) * 1000.0
                concentrateFlOz = (coverageSqFt / 1000.0) * safeRate
                coverageLinearFt = safeTankGal / TRENCH_GAL_PER_FT
                tankBatches = 1
            }

            DilutionRateMode.PERCENT_FINISHED_SPRAY -> {
                totalSolutionGallons = safeTankGal
                // (targetPct / activeIngredientPct) * totalFlOz
                concentrateFlOz = (safeRate / safeAiPct) * (safeTankGal * FL_OZ_PER_GALLON)
                coverageSqFt = (safeTankGal / safeSprayGalPer1000) * 1000.0
                coverageLinearFt = safeTankGal / TRENCH_GAL_PER_FT
                tankBatches = 1
            }

            DilutionRateMode.LINEAR_FT_TRENCH -> {
                totalSolutionGallons = safeLinearFt * TRENCH_GAL_PER_FT
                concentrateFlOz = totalSolutionGallons * safeRate
                coverageLinearFt = safeLinearFt
                coverageSqFt = safeLinearFt * 4.0
                tankBatches = ceil(totalSolutionGallons / safeTankGal).toInt().coerceAtLeast(1)
            }
        }

        val concentrateGallons = concentrateFlOz / FL_OZ_PER_GALLON
        val waterFillGallons = (totalSolutionGallons - concentrateGallons).coerceAtLeast(0.0)
        val concentrateMl = concentrateFlOz * ML_PER_FL_OZ
        val effectiveFlOzPerGal = if (totalSolutionGallons > 0.0) {
            concentrateFlOz / totalSolutionGallons
        } else {
            0.0
        }
        val finishedPctAi = if (totalSolutionGallons > 0.0) {
            (concentrateFlOz * safeAiPct) / (totalSolutionGallons * FL_OZ_PER_GALLON)
        } else {
            0.0
        }

        val minRate = input.labelMinFlOzPerGal.coerceAtLeast(0.0)
        val maxRate = input.labelMaxFlOzPerGal.coerceAtLeast(minRate)
        val compliance = when {
            effectiveFlOzPerGal < minRate - 0.001 -> EpaComplianceStatus.BELOW_MIN_LABEL
            effectiveFlOzPerGal > maxRate + 0.001 -> EpaComplianceStatus.EXCEEDS_MAX_LABEL
            else -> EpaComplianceStatus.WITHIN_LABEL
        }

        return TankMixCalculation(
            concentrateFlOz = concentrateFlOz,
            concentrateMl = concentrateMl,
            totalSolutionGallons = totalSolutionGallons,
            waterFillGallons = waterFillGallons,
            finishedPctAi = finishedPctAi,
            effectiveFlOzPerGal = effectiveFlOzPerGal,
            coverageSqFt = coverageSqFt,
            coverageLinearFt = coverageLinearFt,
            tankBatchesNeeded = tankBatches,
            complianceStatus = compliance,
        )
    }
}
