package id.ac.ub.preluv.feature.seller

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
import id.ac.ub.preluv.core.session.AuthSessionState
import id.ac.ub.preluv.ui.components.LiquidGlassFloatingNav
import id.ac.ub.preluv.ui.components.PreLuvMetaChips
import id.ac.ub.preluv.ui.components.PreLuvNavTab
import id.ac.ub.preluv.ui.components.PreLuvStatusPill
import id.ac.ub.preluv.ui.components.PreLuvStatusTone
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvRadius
import id.ac.ub.preluv.ui.theme.PreLuvSpacing
import id.ac.ub.preluv.ui.theme.PreLuvTypography

/**
 * Placeholder entry screen for Modul 1 (Seller Flow) owned by Lingga.
 */
@Composable
fun SellerStubEntry(
    session: AuthSessionState,
    onNavigateTab: (PreLuvNavTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PreLuvColors.current
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.background,
        bottomBar = {
            LiquidGlassFloatingNav(
                activeTab = PreLuvNavTab.Jual,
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
            PreLuvStatusPill(text = "Modul 1 Penjual", tone = PreLuvStatusTone.Reserved)
            Text(
                text = "Produk Saya",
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
                        text = "Titik Sambung Modul 1 (Lingga)",
                        style = PreLuvTypography.SectionTitle,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = "Ganti layar ini lewat NavGraphBuilder.sellerGraph untuk alur Jual 3 langkah, foto 4 sudut, dan tawaran masuk.",
                        style = PreLuvTypography.Body,
                        color = colors.textSecondary,
                    )
                    PreLuvMetaChips(
                        items = listOf("products", "listing_measurements", "listing_photos", "offers"),
                        compact = true,
                    )
                }
            }
        }
    }
}
