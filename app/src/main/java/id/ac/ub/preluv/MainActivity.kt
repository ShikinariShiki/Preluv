package id.ac.ub.preluv

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import id.ac.ub.preluv.core.config.PreLuvSupabaseClient
import id.ac.ub.preluv.feature.admin.AdminGraphContributor
import id.ac.ub.preluv.feature.auth.authGraphContributor
import id.ac.ub.preluv.feature.buyer.BuyerGraphContributor
import id.ac.ub.preluv.feature.seller.SellerGraphContributor
import id.ac.ub.preluv.navigation.PreLuvNavHost
import id.ac.ub.preluv.ui.theme.PreLuvTheme
import io.github.jan.supabase.auth.handleDeeplinks
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleSupabaseAuthDeepLink(intent)
        val appContainer = (application as PreLuvApp).container
        setContent {
            PreLuvTheme {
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
