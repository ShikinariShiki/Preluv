package id.ac.ub.preluv.feature.auth.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.ub.preluv.ui.components.GlassCircleIconButton
import id.ac.ub.preluv.ui.components.PreLuvSquircleMark
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvSpacing
import id.ac.ub.preluv.ui.theme.PreLuvTypography

/**
 * Page 03 Row 1 AUTH-0 Selamat Datang: dedicated Superlist-inspired gateway.
 * Contains zero email/password form inputs; routes strictly to Google OAuth, Email Login, or Sign Up.
 */
@Composable
fun AuthWelcomeScreen(
    isGoogleLoading: Boolean,
    errorMessage: String?,
    onBackClick: () -> Unit,
    onContinueWithGoogle: () -> Unit,
    onContinueWithEmail: () -> Unit,
    onNavigateToSignUp: () -> Unit,
) {
    val colors = PreLuvColors.current
    val stageBrush = if (colors.isDark) {
        Brush.verticalGradient(listOf(Color(0xFF0C1210), Color(0xFF131F1B)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFF4F7F6), Color(0xFFE7F2EE)))
    }
    val headlineColor = if (colors.isDark) Color.White else Color(0xFF111315)
    val taglineColor = if (colors.isDark) Color(0xFFE5EBE8) else Color(0xFF3D4743)
    val registerLinkColor = if (colors.isDark) Color(0xFF34D399) else colors.actionPrimary

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(stageBrush),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = PreLuvSpacing.Md),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                GlassCircleIconButton(
                    icon = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Kembali",
                    onClick = onBackClick,
                    size = 48.dp,
                    modifier = Modifier.align(Alignment.CenterStart),
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            PreLuvSquircleMark(size = 56.dp)

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Selamat Datang\ndi PreLuv",
                style = PreLuvTypography.Display.copy(
                    fontSize = 34.sp,
                    lineHeight = 40.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = headlineColor,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(18.dp))

            AuthGatewayDoodleBand(isDark = colors.isDark)

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "Kurasi pakaian kampus.",
                    style = PreLuvTypography.Body.copy(fontWeight = FontWeight.Medium),
                    color = taglineColor,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "Aman ketemuan di Malang.",
                    style = PreLuvTypography.Body.copy(fontWeight = FontWeight.Medium),
                    color = taglineColor,
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(modifier = Modifier.weight(1f, fill = true))
            Spacer(modifier = Modifier.height(24.dp))

            if (!errorMessage.isNullOrBlank()) {
                AuthFeedbackBanner(
                    message = errorMessage,
                    isError = true,
                    modifier = Modifier.padding(bottom = 12.dp),
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                GoogleAuthPillButton(
                    text = "Lanjutkan dengan Google",
                    onClick = onContinueWithGoogle,
                    loading = isGoogleLoading,
                    brightSurface = true,
                )
                DarkEmailPillButton(
                    text = "Lanjutkan dengan Email",
                    onClick = onContinueWithEmail,
                )
                AuthClickableTextLink(
                    text = "Belum punya akun? Daftar",
                    onClick = onNavigateToSignUp,
                    color = registerLinkColor,
                )
            }
        }
    }
}
