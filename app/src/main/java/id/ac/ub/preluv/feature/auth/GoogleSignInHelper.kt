package id.ac.ub.preluv.feature.auth

import android.content.Context
import android.content.Intent
import android.credentials.ClearCredentialStateException
import android.credentials.ClearCredentialStateRequest
import android.credentials.CredentialManager
import android.credentials.CredentialOption
import android.credentials.GetCredentialException
import android.credentials.GetCredentialRequest
import android.credentials.GetCredentialResponse
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.OutcomeReceiver
import androidx.browser.customtabs.CustomTabsIntent
import kotlinx.coroutines.suspendCancellableCoroutine
import java.security.MessageDigest
import java.util.UUID
import kotlin.coroutines.resume

sealed interface GoogleCredentialOutcome {
    data class Success(
        val idToken: String,
        val rawNonce: String,
        val displayName: String? = null,
        val email: String? = null,
    ) : GoogleCredentialOutcome

    data object Cancelled : GoogleCredentialOutcome

    data class FallbackToOAuth(val reason: String? = null) : GoogleCredentialOutcome
}

/**
 * In-app Google Account Selector helper.
 *
 * Uses Android's native platform CredentialManager (API 34+, bundled in compileSdk 35 without
 * requiring uncached Jetpack artifacts) to open Google's in-app account selector sheet and obtain
 * a Google ID token for Supabase `signInWith(IDToken)`. On API 26..33 or devices without Play
 * Services credential providers, falls back cleanly to an in-app Chrome Custom Tabs sheet with
 * `prompt=select_account`.
 */
object GoogleSignInHelper {

    private const val TYPE_GOOGLE_ID_TOKEN_CREDENTIAL =
        "com.google.android.libraries.identity.googleid.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL"
    private const val BUNDLE_KEY_SERVER_CLIENT_ID =
        "com.google.android.libraries.identity.googleid.BUNDLE_KEY_SERVER_CLIENT_ID"
    private const val BUNDLE_KEY_NONCE =
        "com.google.android.libraries.identity.googleid.BUNDLE_KEY_NONCE"
    private const val BUNDLE_KEY_FILTER_BY_AUTHORIZED_ACCOUNTS =
        "com.google.android.libraries.identity.googleid.BUNDLE_KEY_FILTER_BY_AUTHORIZED_ACCOUNTS"
    private const val BUNDLE_KEY_AUTO_SELECT_ENABLED =
        "com.google.android.libraries.identity.googleid.BUNDLE_KEY_AUTO_SELECT_ENABLED"
    private const val BUNDLE_KEY_REQUEST_VERIFIED_PHONE_NUMBER =
        "com.google.android.libraries.identity.googleid.BUNDLE_KEY_REQUEST_VERIFIED_PHONE_NUMBER"
    private const val BUNDLE_KEY_ID_TOKEN =
        "com.google.android.libraries.identity.googleid.BUNDLE_KEY_ID_TOKEN"
    private const val BUNDLE_KEY_ID =
        "com.google.android.libraries.identity.googleid.BUNDLE_KEY_ID"
    private const val BUNDLE_KEY_DISPLAY_NAME =
        "com.google.android.libraries.identity.googleid.BUNDLE_KEY_DISPLAY_NAME"

    suspend fun requestGoogleIdToken(
        context: Context,
        webClientId: String,
    ): GoogleCredentialOutcome {
        val cleanClientId = webClientId.trim()
        if (cleanClientId.isEmpty()) {
            return GoogleCredentialOutcome.FallbackToOAuth("GOOGLE_WEB_CLIENT_ID belum dikonfigurasi")
        }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            return GoogleCredentialOutcome.FallbackToOAuth("Gunakan Custom Tabs in-app pada Android < 14")
        }

        val credentialManager = context.getSystemService(CredentialManager::class.java)
            ?: return GoogleCredentialOutcome.FallbackToOAuth("CredentialManager tidak tersedia")

        val rawNonce = UUID.randomUUID().toString()
        val hashedNonce = sha256Hex(rawNonce)

        val requestData = Bundle().apply {
            putString(BUNDLE_KEY_SERVER_CLIENT_ID, cleanClientId)
            putString(BUNDLE_KEY_NONCE, hashedNonce)
            putBoolean(BUNDLE_KEY_FILTER_BY_AUTHORIZED_ACCOUNTS, false)
            putBoolean(BUNDLE_KEY_AUTO_SELECT_ENABLED, false)
            putBoolean(BUNDLE_KEY_REQUEST_VERIFIED_PHONE_NUMBER, false)
        }
        val candidateData = Bundle(requestData)

        val option = CredentialOption.Builder(
            TYPE_GOOGLE_ID_TOKEN_CREDENTIAL,
            requestData,
            candidateData,
        )
            .setIsSystemProviderRequired(false)
            .build()

        val request = GetCredentialRequest.Builder(Bundle())
            .addCredentialOption(option)
            .build()

        return suspendCancellableCoroutine { cont ->
            val signal = CancellationSignal()
            cont.invokeOnCancellation { signal.cancel() }

            runCatching {
                credentialManager.getCredential(
                    context,
                    request,
                    signal,
                    context.mainExecutor,
                    object : OutcomeReceiver<GetCredentialResponse, GetCredentialException> {
                        override fun onResult(response: GetCredentialResponse) {
                            if (!cont.isActive) return
                            val data = response.credential.data
                            val idToken = data.getString(BUNDLE_KEY_ID_TOKEN)
                            if (!idToken.isNullOrBlank()) {
                                cont.resume(
                                    GoogleCredentialOutcome.Success(
                                        idToken = idToken,
                                        rawNonce = rawNonce,
                                        displayName = data.getString(BUNDLE_KEY_DISPLAY_NAME),
                                        email = data.getString(BUNDLE_KEY_ID),
                                    ),
                                )
                            } else {
                                cont.resume(GoogleCredentialOutcome.FallbackToOAuth("ID token Google kosong"))
                            }
                        }

                        override fun onError(error: GetCredentialException) {
                            if (!cont.isActive) return
                            if (error.type == GetCredentialException.TYPE_USER_CANCELED) {
                                cont.resume(GoogleCredentialOutcome.Cancelled)
                            } else {
                                cont.resume(GoogleCredentialOutcome.FallbackToOAuth(error.message))
                            }
                        }
                    },
                )
            }.onFailure { err ->
                if (cont.isActive) {
                    cont.resume(GoogleCredentialOutcome.FallbackToOAuth(err.message))
                }
            }
        }
    }

    /**
     * Opens the Google OAuth account selector inside an in-app Chrome Custom Tab overlay
     * so users stay inside PreLuv rather than switching apps.
     */
    fun launchInAppGoogleOAuth(context: Context, rawUrl: String) {
        val uri = appendSelectAccountPrompt(rawUrl)
        val launchedCustomTab = runCatching {
            CustomTabsIntent.Builder()
                .setShowTitle(true)
                .build()
                .launchUrl(context, uri)
        }.isSuccess
        if (!launchedCustomTab) {
            runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, uri))
            }
        }
    }

    suspend fun clearCredentialState(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) return
        val credentialManager = context.getSystemService(CredentialManager::class.java) ?: return
        runCatching {
            suspendCancellableCoroutine { cont ->
                val signal = CancellationSignal()
                cont.invokeOnCancellation { signal.cancel() }
                credentialManager.clearCredentialState(
                    ClearCredentialStateRequest(Bundle()),
                    signal,
                    context.mainExecutor,
                    object : OutcomeReceiver<Void?, ClearCredentialStateException> {
                        override fun onResult(result: Void?) {
                            if (cont.isActive) cont.resume(Unit)
                        }

                        override fun onError(error: ClearCredentialStateException) {
                            if (cont.isActive) cont.resume(Unit)
                        }
                    },
                )
            }
        }
    }

    internal fun appendSelectAccountPrompt(rawUrl: String): Uri {
        val parsed = Uri.parse(rawUrl)
        return if (parsed.getQueryParameter("prompt") == null) {
            parsed.buildUpon().appendQueryParameter("prompt", "select_account").build()
        } else {
            parsed
        }
    }

    internal fun sha256Hex(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString(separator = "") { "%02x".format(it) }
    }
}
