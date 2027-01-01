package app.fitness.core.google

import android.content.Context
import android.content.Intent
import android.content.IntentSender
import app.fitness.core.data.CloudFile
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.auth.api.identity.ClearTokenRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.tasks.await
import java.io.IOException

sealed interface LoginStep {
    data object Done : LoginStep

    /** Google wants to ask the user something. The answer goes to [GoogleAccount.finish]. */
    data class Ask(val question: IntentSender) : LoginStep
    data object NoInternet : LoginStep

    /** The user did not allow the backup. */
    data object NotAllowed : LoginStep

    /** Such as on a phone without Google. */
    data object NotPossible : LoginStep
}

/**
 * The Google account of the user. It gives their name, and one file in a hidden folder of their own Google Drive that only this app can open.
 * The app keeps no key or password: Google knows it by its package name and its signing key.
 */
class GoogleAccount(context: Context) : CloudFile {
    /** False until the app is registered at Google. */
    val available = BuildConfig.LOGIN
    private val client = Identity.getAuthorizationClient(context.applicationContext)
    private val web = GoogleWeb(::token) { client.clearToken(ClearTokenRequest.builder().setToken(it).build()).await() }

    suspend fun logIn(): LoginStep = step { client.authorize(request(choose = true)).await() }

    fun finish(answer: Intent?): LoginStep = step { client.getAuthorizationResultFromIntent(answer ?: return LoginStep.NotPossible) }

    /** The first name. Empty when the account has none. */
    suspend fun name(): String = web.name()
    override suspend fun read(): String? = web.read()
    override suspend fun write(text: String) = web.write(text)

    private fun request(choose: Boolean) = AuthorizationRequest.builder().setRequestedScopes(listOf(Scope(NAME), Scope(FOLDER)))
        .apply { if (choose) setPrompt(AuthorizationRequest.Prompt.SELECT_ACCOUNT) }.build()

    private inline fun step(work: () -> AuthorizationResult): LoginStep = try {
        val result = work()
        when {
            result.hasResolution() -> result.pendingIntent?.let { LoginStep.Ask(it.intentSender) } ?: LoginStep.NotPossible
            FOLDER !in result.grantedScopes -> LoginStep.NotAllowed
            else -> LoginStep.Done
        }
    } catch (error: ApiException) {
        when (error.statusCode) {
            CommonStatusCodes.NETWORK_ERROR, CommonStatusCodes.TIMEOUT -> LoginStep.NoInternet
            CommonStatusCodes.CANCELED -> LoginStep.NotAllowed
            else -> LoginStep.NotPossible
        }
    }

    /** Works without the user, as long as they are logged in. */
    private suspend fun token(): String = try {
        client.authorize(request(choose = false)).await().accessToken ?: throw IOException("Not logged in")
    } catch (error: ApiException) {
        throw IOException(error)
    }

    private companion object {
        const val NAME = "https://www.googleapis.com/auth/userinfo.profile"
        const val FOLDER = "https://www.googleapis.com/auth/drive.appdata"
    }
}
