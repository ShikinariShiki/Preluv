package id.ac.ub.preluv.feature.buyer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import id.ac.ub.preluv.core.model.DistrictOption
import id.ac.ub.preluv.core.session.AuthSessionState
import id.ac.ub.preluv.ui.components.LiquidGlassFloatingNav
import id.ac.ub.preluv.ui.components.PreLuvBrandLockup
import id.ac.ub.preluv.ui.components.PreLuvButton
import id.ac.ub.preluv.ui.components.PreLuvButtonVariant
import id.ac.ub.preluv.ui.components.PreLuvMetaChips
import id.ac.ub.preluv.ui.components.PreLuvNavTab
import id.ac.ub.preluv.ui.components.PreLuvStatusPill
import id.ac.ub.preluv.ui.components.PreLuvStatusTone
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvRadius
import id.ac.ub.preluv.ui.theme.PreLuvSpacing
import id.ac.ub.preluv.ui.theme.PreLuvTypography

/**
 * Placeholder entry screen for Modul 2 (Buyer Flow) owned by Jeje.
 */
@Composable
fun BuyerStubEntry(
    session: AuthSessionState,
    onNavigateTab: (PreLuvNavTab) -> Unit,
    onOpenAuth: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PreLuvColors.current
    val districtLabel = DistrictOption.displayLabel(session.homeDistrictCode ?: DistrictOption.LOWOKWARU.code)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.background,
        bottomBar = {
            LiquidGlassFloatingNav(
                activeTab = PreLuvNavTab.Jelajah,
                showAdminTab = session.isAdmin,
                onTabSelected = onNavigateTab,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(innerPadding)
                .padding(PreLuvSpacing.Lg),
            verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.ScreenMargin),
        ) {
            PreLuvBrandLockup()
            PreLuvStatusPill(text = "Modul 2 Pembeli", tone = PreLuvStatusTone.Available)
            Text(
                text = "Jelajah Pakaian PreLuv",
                style = PreLuvTypography.ScreenTitle,
                color = colors.textPrimary,
            )
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(PreLuvRadius.Card),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.borderSubtle),
            ) {
                Column(
                    modifier = Modifier.padding(PreLuvSpacing.Lg),
                    verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Md),
                ) {
                    Text(
                        text = "Titik Sambung Modul 2 (Jeje)",
                        style = PreLuvTypography.SectionTitle,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = "Ganti layar ini lewat NavGraphBuilder.buyerGraph untuk katalog LazyVerticalGrid, filter ukuran cm, favorit, ruang chat, dan ringkasan COD.",
                        style = PreLuvTypography.Body,
                        color = colors.textSecondary,
                    )
                    PreLuvMetaChips(
                        items = listOf(districtLabel, "products", "favorites", "conversations"),
                        compact = true,
                    )
                }
            }
            if (session.isGuest) {
                PreLuvButton(
                    text = "Masuk atau Daftar",
                    onClick = onOpenAuth,
                    fillMaxWidth = true,
                    variant = PreLuvButtonVariant.Primary,
                )
            }
        }
    }
}
