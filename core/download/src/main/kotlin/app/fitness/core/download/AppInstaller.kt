package app.fitness.core.download

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageInstaller
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.File
import java.io.IOException
import kotlin.coroutines.resume

/** Replaces this app with a newer version. Android refuses a file with another signing key. */
internal class AppInstaller(private val context: Context) {
    private val installer = context.packageManager.packageInstaller

    /** Returns only when the user said no. The app closes when it works. */
    suspend fun install(file: File) {
        // One that was left open, for example because the user switched to another app.
        for (old in installer.mySessions) runCatching { installer.abandonSession(old.sessionId) }
        val id = installer.createSession(PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
            setAppPackageName(context.packageName)
            setSize(file.length())
            setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED)
        })
        try {
            installer.openSession(id).use { session ->
                session.openWrite("app", 0, file.length()).use { output ->
                    file.inputStream().use { it.copyTo(output) }
                    session.fsync(output)
                }
                val status = session.commitAndWait(id)
                if (status != PackageInstaller.STATUS_SUCCESS && status != PackageInstaller.STATUS_FAILURE_ABORTED) throw IOException("Install failed: $status")
            }
        } finally {
            runCatching { installer.abandonSession(id) }
        }
    }

    /** Android answers with a broadcast: first maybe "ask the user", then how it ended. */
    private suspend fun PackageInstaller.Session.commitAndWait(id: Int): Int = suspendCancellableCoroutine { done ->
        val action = "${context.packageName}.UPDATE_$id"
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context, answer: Intent) {
                val status = answer.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
                if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) {
                    @Suppress("DEPRECATION") // The typed version fails on some Android 13 phones.
                    val question = answer.getParcelableExtra<Intent>(Intent.EXTRA_INTENT) ?: return
                    context.startActivity(question.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    return
                }
                context.unregisterReceiver(this)
                if (done.isActive) done.resume(status)
            }
        }
        // The flag exists since Android 13. Before that, the action name of this one install is the only way in.
        if (android.os.Build.VERSION.SDK_INT >= 33) context.registerReceiver(receiver, IntentFilter(action), Context.RECEIVER_NOT_EXPORTED)
        else @Suppress("UnspecifiedRegisterReceiverFlag") context.registerReceiver(receiver, IntentFilter(action))
        // Android adds its answer to this message, so it must be changeable. It can only reach this app.
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        commit(PendingIntent.getBroadcast(context, id, Intent(action).setPackage(context.packageName), flags).intentSender)
    }
}
