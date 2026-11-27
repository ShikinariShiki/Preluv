package id.ac.ub.preluv.core.config

import id.ac.ub.preluv.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.storage.Storage
import io.ktor.client.engine.okhttp.OkHttp

/**
 * Public Supabase & Google OAuth configuration sourced from BuildConfig (local.properties).
 * Only the public anon key is embedded in the Android client.
 */
data class SupabaseConfig(
    val supabaseUrl: String = BuildConfig.SUPABASE_URL.trim(),
    val supabaseAnonKey: String = BuildConfig.SUPABASE_ANON_KEY.trim(),
    val googleWebClientId: String = BuildConfig.GOOGLE_WEB_CLIENT_ID.trim(),
) {
    val isConfigured: Boolean
        get() = supabaseUrl.startsWith("https://") && supabaseAnonKey.isNotBlank()
}

/**
 * Shared Supabase client provider for Auth, Postgrest, Storage, and Realtime modules.
 */
object PreLuvSupabaseClient {
    @Volatile
    private var cachedClient: SupabaseClient? = null

    fun clientOrNull(config: SupabaseConfig = SupabaseConfig()): SupabaseClient? {
        if (!config.isConfigured) return null
        return cachedClient ?: synchronized(this) {
            cachedClient ?: createSupabaseClient(
                supabaseUrl = config.supabaseUrl,
                supabaseKey = config.supabaseAnonKey,
            ) {
                httpEngine = OkHttp.create()
                install(Auth) {
                    scheme = "preluv"
                    host = "auth-callback"
                }
                install(Postgrest)
                install(Storage)
                install(Realtime)
            }.also { cachedClient = it }
        }
    }

    fun requireClient(config: SupabaseConfig = SupabaseConfig()): SupabaseClient =
        requireNotNull(clientOrNull(config)) {
            "Konfigurasi Supabase belum diisi di local.properties (SUPABASE_URL dan SUPABASE_ANON_KEY)."
        }
}
