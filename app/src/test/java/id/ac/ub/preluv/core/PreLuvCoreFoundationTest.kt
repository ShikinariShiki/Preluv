package id.ac.ub.preluv.core

import androidx.compose.ui.graphics.Color
import id.ac.ub.preluv.core.common.formatRupiah
import id.ac.ub.preluv.core.model.AvailabilityStatus
import id.ac.ub.preluv.core.model.DistrictOption
import id.ac.ub.preluv.core.model.UserRole
import id.ac.ub.preluv.core.session.DefaultAuthSessionProvider
import id.ac.ub.preluv.core.session.PendingAuthAction
import id.ac.ub.preluv.navigation.PreLuvRoutes
import id.ac.ub.preluv.ui.components.PasswordStrengthTier
import id.ac.ub.preluv.ui.components.evaluatePasswordStrength
import id.ac.ub.preluv.ui.theme.PreLuvDarkPalette
import id.ac.ub.preluv.ui.theme.PreLuvLightPalette
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PreLuvCoreFoundationTest {

    @Test
    fun v3PalettesUseCoolPorcelainAndAlpineEmeraldWithoutV1Cream() {
        assertEquals(Color(0xFFF5F6F8), PreLuvLightPalette.background)
        assertEquals(Color(0xFFFFFFFF), PreLuvLightPalette.surface)
        assertEquals(Color(0xFFECEFF3), PreLuvLightPalette.stage)
        assertEquals(Color(0xFF0E6B50), PreLuvLightPalette.actionPrimary)

        assertEquals(Color(0xFF0B0D10), PreLuvDarkPalette.background)
        assertEquals(Color(0xFF151920), PreLuvDarkPalette.surface)
        assertEquals(Color(0xFF1F252F), PreLuvDarkPalette.stage)
        assertEquals(Color(0xFF16A377), PreLuvDarkPalette.actionPrimary)
    }

    @Test
    fun formatRupiahFormatsIndonesianThousands() {
        assertEquals("Rp45.000", formatRupiah(45000))
        assertEquals("Rp120.000", formatRupiah(120000))
    }

    @Test
    fun passwordStrengthEvaluatorClassifiesSuggestedAndWeakPasswords() {
        assertEquals(PasswordStrengthTier.Empty, evaluatePasswordStrength(""))
        assertEquals(PasswordStrengthTier.Weak, evaluatePasswordStrength("12345678"))
        assertEquals(PasswordStrengthTier.Strong, evaluatePasswordStrength("PrLv-84kM-29xA"))
    }

    @Test
    fun defaultAuthSessionProviderHandlesGuestAndPendingActionSafely() = runTest {
        val provider = DefaultAuthSessionProvider(clientProvider = { null })
        val session = provider.refreshSession().getOrThrow()
        assertTrue(session.isGuest)
        assertFalse(session.isAuthenticated)
        assertEquals(UserRole.USER, session.role)

        provider.setPendingAction(PendingAuthAction(PreLuvRoutes.buyerDetail("abc-1"), "abc-1"))
        val consumed = provider.consumePendingAction()
        assertEquals("abc-1", consumed?.listingId)
        assertNull(provider.consumePendingAction())

        val availability = provider.checkListingAvailability("abc-1").getOrThrow()
        assertEquals(AvailabilityStatus.AVAILABLE, availability)
        assertEquals("Lowokwaru", DistrictOption.displayLabel("lowokwaru"))
    }
}
