package com.northfield.baitlog

import com.northfield.baitlog.domain.DilutionRateMode
import com.northfield.baitlog.domain.EpaComplianceStatus
import com.northfield.baitlog.domain.PerimeterMapCalculator
import com.northfield.baitlog.domain.StationStatus
import com.northfield.baitlog.domain.TankMixCalculator
import com.northfield.baitlog.domain.TankMixInput
import org.junit.Assert.assertEquals
import org.junit.Test

class TankMixCalculatorTest {

    @Test
    fun calculatesBackpackFourGallonDilutionPerGallon() {
        val calc = TankMixCalculator.calculate(
            TankMixInput(
                tankGallons = 4.0,
                rateMode = DilutionRateMode.FL_OZ_PER_GAL,
                rateValue = 0.5,
                activeIngredientPct = 7.9,
                labelMinFlOzPerGal = 0.33,
                labelMaxFlOzPerGal = 1.0,
            ),
        )
        assertEquals(2.0, calc.concentrateFlOz, 0.001)
        assertEquals(59.147, calc.concentrateMl, 0.05)
        assertEquals(4.0 - (2.0 / 128.0), calc.waterFillGallons, 0.001)
        assertEquals(EpaComplianceStatus.WITHIN_LABEL, calc.complianceStatus)
        assertEquals(1, calc.tankBatchesNeeded)
    }

    @Test
    fun calculatesPercentFinishedSprayForTruckRig() {
        // 50 gal = 6400 fl oz; target 0.06% AI from 7.9% concentrate => (0.06 / 7.9) * 6400 = 48.6076 fl oz
        val calc = TankMixCalculator.calculate(
            TankMixInput(
                tankGallons = 50.0,
                rateMode = DilutionRateMode.PERCENT_FINISHED_SPRAY,
                rateValue = 0.06,
                activeIngredientPct = 7.9,
                labelMinFlOzPerGal = 0.33,
                labelMaxFlOzPerGal = 1.0,
            ),
        )
        assertEquals(48.6076, calc.concentrateFlOz, 0.02)
        assertEquals(0.06, calc.finishedPctAi, 0.001)
        assertEquals(EpaComplianceStatus.WITHIN_LABEL, calc.complianceStatus)
    }

    @Test
    fun calculatesLinearFootTermiticideTrenchAndBatchCount() {
        // 50 linear ft * 0.4 gal/ft = 20 gal finished; 0.8 fl oz/gal = 16 fl oz; 4 gal tank = 5 batches
        val calc = TankMixCalculator.calculate(
            TankMixInput(
                tankGallons = 4.0,
                rateMode = DilutionRateMode.LINEAR_FT_TRENCH,
                rateValue = 0.8,
                activeIngredientPct = 9.1,
                labelMinFlOzPerGal = 0.8,
                labelMaxFlOzPerGal = 1.6,
                linearFeetTrench = 50.0,
            ),
        )
        assertEquals(20.0, calc.totalSolutionGallons, 0.001)
        assertEquals(16.0, calc.concentrateFlOz, 0.001)
        assertEquals(5, calc.tankBatchesNeeded)
        assertEquals(EpaComplianceStatus.WITHIN_LABEL, calc.complianceStatus)
    }

    @Test
    fun flagsExceedsMaxLabelAndBelowMinLabel() {
        val high = TankMixCalculator.calculate(
            TankMixInput(
                tankGallons = 1.0,
                rateMode = DilutionRateMode.FL_OZ_PER_GAL,
                rateValue = 2.0,
                activeIngredientPct = 7.9,
                labelMinFlOzPerGal = 0.33,
                labelMaxFlOzPerGal = 1.0,
            ),
        )
        assertEquals(EpaComplianceStatus.EXCEEDS_MAX_LABEL, high.complianceStatus)

        val low = TankMixCalculator.calculate(
            TankMixInput(
                tankGallons = 1.0,
                rateMode = DilutionRateMode.FL_OZ_PER_GAL,
                rateValue = 0.1,
                activeIngredientPct = 7.9,
                labelMinFlOzPerGal = 0.33,
                labelMaxFlOzPerGal = 1.0,
            ),
        )
        assertEquals(EpaComplianceStatus.BELOW_MIN_LABEL, low.complianceStatus)
    }

    @Test
    fun cyclesStationStatusAndComputesNextCodes() {
        assertEquals(StationStatus.PARTIAL_FEED, StationStatus.INTACT.nextStatus())
        assertEquals(StationStatus.EMPTY, StationStatus.PARTIAL_FEED.nextStatus())
        assertEquals(StationStatus.DAMAGED, StationStatus.EMPTY.nextStatus())
        assertEquals(StationStatus.INTACT, StationStatus.DAMAGED.nextStatus())

        assertEquals("S-05", PerimeterMapCalculator.nextStationCode(listOf("S-01", "S-04")))
        assertEquals("E-02", PerimeterMapCalculator.nextEntryCode(listOf("E-01")))
    }
}
