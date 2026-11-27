package id.ac.ub.preluv

import android.app.Application
import id.ac.ub.preluv.core.config.PreLuvSupabaseClient
import id.ac.ub.preluv.core.config.SupabaseConfig
import id.ac.ub.preluv.core.session.AuthSessionProvider
import id.ac.ub.preluv.core.session.DefaultAuthSessionProvider

/**
 * Shared application-level dependency container accessible from MainActivity and feature ViewModels.
 */
class PreLuvAppContainer {
    val supabaseConfig: SupabaseConfig = SupabaseConfig()

    val authSessionProvider: AuthSessionProvider by lazy {
        DefaultAuthSessionProvider(
            clientProvider = { PreLuvSupabaseClient.clientOrNull(supabaseConfig) },
        )
    }
}

class PreLuvApp : Application() {
    lateinit var container: PreLuvAppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = PreLuvAppContainer()
    }
}
