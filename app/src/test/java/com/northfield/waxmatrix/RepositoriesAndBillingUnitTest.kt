package com.northfield.waxmatrix

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import app.cash.turbine.test
import com.northfield.waxmatrix.data.ai.FirebaseDeadwaxAiRepository
import com.northfield.waxmatrix.data.billing.PlayBillingRepository
import com.northfield.waxmatrix.data.local.PreferencesStore
import com.northfield.waxmatrix.data.sync.FirebaseCloudCrateSyncRepository
import com.northfield.waxmatrix.domain.PressingRingProfile
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RepositoriesAndBillingUnitTest {

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun `deadwax ai repository falls back deterministically when offline or unprovisioned`() = runTest {
        val repo = FirebaseDeadwaxAiRepository(context)
        val result = repo.analyzeDeadwaxPhoto(
            imageUri = null,
            hintRing = PressingRingProfile.MONARCH_SPECIALTY,
            scratchpadHint = "SD-8236-A-1A RL MR",
        )
        assertTrue(result.isSuccess)
        val scan = result.getOrThrow()
        assertEquals("SD-8236-A-1A RL MR", scan.sideAMatrix)
        assertTrue(scan.pressingPlant.contains("Monarch"))
        assertTrue(scan.confidencePercent >= 70)
    }

    @Test
    fun `cloud sync degrades cleanly without firebase configuration`() = runTest {
        val prefs = PreferencesStore(context)
        val syncRepo = FirebaseCloudCrateSyncRepository(context, prefs)
        syncRepo.refreshAuthState()
        val res = syncRepo.syncCrate(emptyList())
        assertTrue(res.isFailure)
    }

    @Test
    fun `billing repository toggles debug pro preview and updates state flow`() = runTest {
        val prefs = PreferencesStore(context)
        val billing = PlayBillingRepository(context, prefs)
        billing.state.test {
            val initial = awaitItem()
            assertFalse(initial.isPro)

            billing.setDebugProPreview(true)
            val enabled = awaitItem()
            assertTrue(enabled.debugProPreview)
            assertTrue(enabled.isPro)

            billing.setDebugProPreview(false)
            val disabled = awaitItem()
            assertFalse(disabled.debugProPreview)
            assertFalse(disabled.isPro)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `preferences store persists dynamic color and ring selection off main thread`() = runTest {
        val prefs = PreferencesStore(context)
        prefs.setUseDynamicColor(true)
        prefs.setSelectedRingProfile(PressingRingProfile.RCA_DEEP_GROOVE)
        val snap = prefs.snapshot()
        assertTrue(snap.useDynamicColor)
        assertEquals(PressingRingProfile.RCA_DEEP_GROOVE, snap.selectedRingProfile)
    }
}
