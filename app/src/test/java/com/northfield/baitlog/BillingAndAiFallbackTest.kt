package com.northfield.baitlog

import android.app.Application
import androidx.lifecycle.SavedStateHandle
import androidx.test.core.app.ApplicationProvider
import com.northfield.baitlog.data.ai.FirebaseAiLabelRepository
import com.northfield.baitlog.data.ai.SampleScanMode
import com.northfield.baitlog.data.billing.PlayBillingRepository
import com.northfield.baitlog.data.billing.ProProductIds
import com.northfield.baitlog.domain.CanvasEditMode
import com.northfield.baitlog.domain.ChemicalCatalog
import com.northfield.baitlog.ui.BaitLogViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BillingAndAiFallbackTest {

    @Test
    fun billingExposesAllThreeCommercialOffers() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val repo = PlayBillingRepository(app)
        val offers = repo.state.value.offers
        assertEquals(3, offers.size)
        assertTrue(offers.any { it.productId == ProProductIds.MONTHLY && it.formattedPrice == "$5.99" })
        assertTrue(offers.any { it.productId == ProProductIds.YEARLY && it.isBestValue })
        assertTrue(offers.any { it.productId == ProProductIds.LIFETIME && !it.isSubscription })
        assertFalse(repo.state.value.hasPlayProEntitlement)
        repo.close()
    }

    @Test
    fun aiRepositoryReturnsDeterministicOfflineFallbackWhenUninitialized() = runTest {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val aiRepo = FirebaseAiLabelRepository(app)

        val labelRes = aiRepo.analyzeLabelOrEvidence(null, SampleScanMode.JUG_LABEL)
        assertEquals("7969-210", labelRes.epaRegNumber)
        assertEquals("OFFLINE_PREVIEW", labelRes.sourceMode)

        val evidenceRes = aiRepo.analyzeLabelOrEvidence(null, SampleScanMode.PEST_EVIDENCE)
        assertEquals("279-3206", evidenceRes.epaRegNumber)
        assertEquals("OFFLINE_PREVIEW", evidenceRes.sourceMode)
    }

    @Test
    fun viewModelRestoresCanvasAndDraftFromSavedStateHandle() = runTest {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val handle = SavedStateHandle()
        val firstVm = BaitLogViewModel(app, handle)
        firstVm.setCanvasMode(CanvasEditMode.MARK_ENTRY)
        firstVm.setDoseDrawerExpanded(true)
        firstVm.applyPreset(ChemicalCatalog.presets.last())

        val restoredVm = BaitLogViewModel(app, handle)
        val restoredState = withContext(Dispatchers.Default) {
            withTimeout(5_000) {
                restoredVm.uiState.first { it.canvasMode == CanvasEditMode.MARK_ENTRY }
            }
        }
        assertEquals(CanvasEditMode.MARK_ENTRY, restoredState.canvasMode)
        assertTrue(restoredState.doseDrawerExpanded)
        assertEquals(ChemicalCatalog.presets.last().id, restoredState.doseDraft.presetId)
    }
}
