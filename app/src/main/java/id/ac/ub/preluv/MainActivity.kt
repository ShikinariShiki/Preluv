package id.ac.ub.preluv

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import id.ac.ub.preluv.core.config.PreLuvSupabaseClient
import id.ac.ub.preluv.core.session.AppPreferences
import id.ac.ub.preluv.feature.admin.AdminGraphContributor
import id.ac.ub.preluv.feature.auth.authGraphContributor
import id.ac.ub.preluv.feature.buyer.BuyerGraphContributor
import id.ac.ub.preluv.feature.seller.SellerGraphContributor
import id.ac.ub.preluv.navigation.PreLuvNavHost
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvTheme
import io.github.jan.supabase.auth.handleDeeplinks
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleSupabaseAuthDeepLink(intent)
        val appContainer = (application as PreLuvApp).container
        val appPreferences = AppPreferences.getInstance(applicationContext)

        setContent {
            val prefsState by appPreferences.state.collectAsStateWithLifecycle()
            val locationPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestMultiplePermissions(),
            ) {
                appPreferences.markLocationRequested()
            }

            LaunchedEffect(Unit) {
                val hasCoarse = ContextCompat.checkSelfPermission(
                    this@MainActivity,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                ) == PackageManager.PERMISSION_GRANTED
                val hasFine = ContextCompat.checkSelfPermission(
                    this@MainActivity,
                    Manifest.permission.ACCESS_FINE_LOCATION,
                ) == PackageManager.PERMISSION_GRANTED
                if (!appPreferences.hasRequestedLocation() && !hasCoarse && !hasFine) {
                    appPreferences.markLocationRequested()
                    locationPermissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_COARSE_LOCATION,
                            Manifest.permission.ACCESS_FINE_LOCATION,
                        ),
                    )
                }
            }

            PreLuvTheme(
                themeMode = prefsState.themeMode,
                language = prefsState.language,
                appPreferences = appPreferences,
            ) {
                val colors = PreLuvColors.current
                val view = LocalView.current

                SideEffect {
                    window.decorView.setBackgroundColor(colors.background.toArgb())
                    val insetsController = WindowCompat.getInsetsController(window, view)
                    insetsController.isAppearanceLightStatusBars = !colors.isDark
                    insetsController.isAppearanceLightNavigationBars = !colors.isDark
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.background),
                ) {
                    PreLuvNavHost(
                        sessionProvider = appContainer.authSessionProvider,
                        authGraphBuilder = authGraphContributor,
                        buyerGraphBuilder = BuyerGraphContributor,
                        sellerGraphBuilder = SellerGraphContributor,
                        adminGraphBuilder = AdminGraphContributor,
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleSupabaseAuthDeepLink(intent)
    }

    private fun handleSupabaseAuthDeepLink(intent: Intent?) {
        val data = intent?.data ?: return
        if (data.scheme != "preluv" || data.host != "auth-callback") return
        val appContainer = (application as PreLuvApp).container
        val client = PreLuvSupabaseClient.clientOrNull(appContainer.supabaseConfig) ?: return
        client.handleDeeplinks(intent) {
            lifecycleScope.launch {
                appContainer.authSessionProvider.refreshSession()
            }
        }
    }
}
