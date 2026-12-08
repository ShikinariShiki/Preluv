package id.ac.ub.preluv.core.session

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class PreLuvLanguage(
    val code: String,
    val displayLabel: String,
) {
    ID("id", "Bahasa Indonesia"),
    EN("en", "English");

    companion object {
        fun fromCode(code: String?): PreLuvLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ID
    }
}

enum class PreLuvThemeMode(
    val code: String,
) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromCode(code: String?): PreLuvThemeMode =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: SYSTEM
    }
}

enum class UserPreferredMode(
    val code: String,
) {
    BUYER("buyer"),
    SELLER("seller"),
    BOTH("both");

    companion object {
        fun fromCode(code: String?): UserPreferredMode =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: BOTH
    }
}

@Immutable
data class AppPreferencesState(
    val language: PreLuvLanguage = PreLuvLanguage.ID,
    val themeMode: PreLuvThemeMode = PreLuvThemeMode.SYSTEM,
    val preferredMode: UserPreferredMode = UserPreferredMode.BOTH,
)

/**
 * SharedPreferences-backed app preferences store exposing reactive StateFlows for language,
 * theme mode, and buyer/seller role preference. Supports null context for unit tests and previews.
 */
class AppPreferences(context: Context? = null) {

    private val prefs: SharedPreferences? =
        context?.applicationContext?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val initialLanguage = PreLuvLanguage.fromCode(prefs?.getString(KEY_LANGUAGE, null))
    private val initialTheme = PreLuvThemeMode.fromCode(prefs?.getString(KEY_THEME_MODE, null))
    private val initialMode = UserPreferredMode.fromCode(prefs?.getString(KEY_PREFERRED_MODE, null))

    private val _language = MutableStateFlow(initialLanguage)
    val language: StateFlow<PreLuvLanguage> = _language.asStateFlow()

    private val _themeMode = MutableStateFlow(initialTheme)
    val themeMode: StateFlow<PreLuvThemeMode> = _themeMode.asStateFlow()

    private val _preferredMode = MutableStateFlow(initialMode)
    val preferredMode: StateFlow<UserPreferredMode> = _preferredMode.asStateFlow()

    private val _state = MutableStateFlow(
        AppPreferencesState(
            language = initialLanguage,
            themeMode = initialTheme,
            preferredMode = initialMode,
        ),
    )
    val state: StateFlow<AppPreferencesState> = _state.asStateFlow()

    fun setLanguage(value: PreLuvLanguage) {
        prefs?.edit()?.putString(KEY_LANGUAGE, value.code)?.apply()
        _language.value = value
        _state.update { it.copy(language = value) }
    }

    fun setThemeMode(value: PreLuvThemeMode) {
        prefs?.edit()?.putString(KEY_THEME_MODE, value.code)?.apply()
        _themeMode.value = value
        _state.update { it.copy(themeMode = value) }
    }

    fun setPreferredMode(value: UserPreferredMode) {
        prefs?.edit()?.putString(KEY_PREFERRED_MODE, value.code)?.apply()
        _preferredMode.value = value
        _state.update { it.copy(preferredMode = value) }
    }

    fun toggleLanguage() {
        val next = if (_language.value == PreLuvLanguage.ID) PreLuvLanguage.EN else PreLuvLanguage.ID
        setLanguage(next)
    }

    fun cycleThemeMode() {
        val next = when (_themeMode.value) {
            PreLuvThemeMode.SYSTEM -> PreLuvThemeMode.LIGHT
            PreLuvThemeMode.LIGHT -> PreLuvThemeMode.DARK
            PreLuvThemeMode.DARK -> PreLuvThemeMode.SYSTEM
        }
        setThemeMode(next)
    }

    fun hasCompletedSetup(userId: String): Boolean {
        if (userId.isBlank()) return false
        return prefs?.getBoolean("${KEY_SETUP_COMPLETED_PREFIX}$userId", false) ?: false
    }

    fun markSetupCompleted(userId: String) {
        if (userId.isBlank()) return
        prefs?.edit()?.putBoolean("${KEY_SETUP_COMPLETED_PREFIX}$userId", true)?.apply()
    }

    fun hasSeenTour(userId: String): Boolean {
        if (userId.isBlank()) return false
        return prefs?.getBoolean("${KEY_TOUR_SEEN_PREFIX}$userId", false) ?: false
    }

    fun markTourSeen(userId: String) {
        if (userId.isBlank()) return
        prefs?.edit()?.putBoolean("${KEY_TOUR_SEEN_PREFIX}$userId", true)?.apply()
    }

    fun getAvatarUrl(userId: String): String? {
        if (userId.isBlank()) return null
        return prefs?.getString("${KEY_AVATAR_URL_PREFIX}$userId", null)
    }

    fun setAvatarUrl(userId: String, url: String?) {
        if (userId.isBlank()) return
        prefs?.edit()?.apply {
            if (url.isNullOrBlank()) {
                remove("${KEY_AVATAR_URL_PREFIX}$userId")
            } else {
                putString("${KEY_AVATAR_URL_PREFIX}$userId", url)
            }
        }?.apply()
    }

    fun hasRequestedLocation(): Boolean =
        prefs?.getBoolean(KEY_LOCATION_REQUESTED, false) ?: false

    fun markLocationRequested() {
        prefs?.edit()?.putBoolean(KEY_LOCATION_REQUESTED, true)?.apply()
    }

    fun clearActiveUserCache() {
        prefs?.edit()?.remove(KEY_PREFERRED_MODE)?.apply()
        _preferredMode.value = UserPreferredMode.BOTH
        _state.update { it.copy(preferredMode = UserPreferredMode.BOTH) }
    }

    companion object {
        private const val PREFS_NAME = "preluv_app_preferences"
        private const val KEY_LANGUAGE = "language"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_PREFERRED_MODE = "preferred_mode"
        private const val KEY_SETUP_COMPLETED_PREFIX = "setup_completed_"
        private const val KEY_TOUR_SEEN_PREFIX = "tour_seen_"
        private const val KEY_AVATAR_URL_PREFIX = "avatar_url_"
        private const val KEY_LOCATION_REQUESTED = "location_requested"

        @Volatile
        private var instance: AppPreferences? = null

        fun getInstance(context: Context): AppPreferences {
            return instance ?: synchronized(this) {
                instance ?: AppPreferences(context.applicationContext).also { instance = it }
            }
        }
    }
}

val LocalAppPreferences = staticCompositionLocalOf { AppPreferences(context = null) }
