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
import com.northfield.baitlog.ui.BaitLogUiState
import com.northfield.baitlog.ui.BaitLogViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.shadows.ShadowLooper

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

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun viewModelRestoresCanvasAndDraftFromSavedStateHandle() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val handle = SavedStateHandle()
        val firstVm = BaitLogViewModel(app, handle)
        firstVm.setCanvasMode(CanvasEditMode.MARK_ENTRY)
        firstVm.setDoseDrawerExpanded(true)
        firstVm.applyPreset(ChemicalCatalog.presets.last())

        val restoredVm = BaitLogViewModel(app, handle)
        val latch = CompletableDeferred<BaitLogUiState>()
        val collector = CoroutineScope(Dispatchers.Main.immediate).launch {
            val state = restoredVm.uiState.first { it.canvasMode == CanvasEditMode.MARK_ENTRY }
            latch.complete(state)
        }
        val deadline = System.currentTimeMillis() + 5_000
        while (!latch.isCompleted && System.currentTimeMillis() < deadline) {
            ShadowLooper.idleMainLooper()
            Thread.sleep(25)
        }
        collector.cancel()
        assertTrue("Expected restored ViewModel state from SavedStateHandle", latch.isCompleted)
        val restoredState = latch.getCompleted()
        assertEquals(CanvasEditMode.MARK_ENTRY, restoredState.canvasMode)
        assertTrue(restoredState.doseDrawerExpanded)
        assertEquals(ChemicalCatalog.presets.last().id, restoredState.doseDraft.presetId)
    }
}
