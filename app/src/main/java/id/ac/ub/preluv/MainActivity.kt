package id.ac.ub.preluv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import id.ac.ub.preluv.feature.admin.AdminGraphContributor
import id.ac.ub.preluv.feature.auth.authGraphContributor
import id.ac.ub.preluv.navigation.PreLuvNavHost
import id.ac.ub.preluv.ui.theme.PreLuvTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appContainer = (application as PreLuvApp).container
        setContent {
            PreLuvTheme {
                PreLuvNavHost(
                    sessionProvider = appContainer.authSessionProvider,
                    authGraphBuilder = authGraphContributor,
                    adminGraphBuilder = AdminGraphContributor,
                )
            }
        }
    }
}
