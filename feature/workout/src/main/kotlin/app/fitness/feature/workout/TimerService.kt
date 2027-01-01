package app.fitness.feature.workout

import android.app.ActivityManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.getSystemService
import app.fitness.core.data.ExerciseRepository
import app.fitness.core.data.WorkoutRepository
import app.fitness.core.model.SetTimer
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import app.fitness.core.ui.R as UiR

/** What the service needs. Android creates a service itself, so it asks the application for it. */
interface WorkoutHost {
    val workouts: WorkoutRepository
    val exercises: ExerciseRepository
}

/** Runs while a timer runs: shows the countdown, and buzzes at the end even when the phone is locked. */
class TimerService : Service() {
    private val scope = MainScope()
    private val host get() = application as WorkoutHost
    private val notifications by lazy { getSystemService<NotificationManager>()!! }
    private val awake by lazy { getSystemService<PowerManager>()!!.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "$packageName:timer").apply { setReferenceCounted(false) } }
    private var sound: Ringtone? = null
    private var watching: Job? = null
    private var lastStart = 0

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        notifications.createNotificationChannel(NotificationChannel(RUNNING, getString(R.string.channel_running), NotificationManager.IMPORTANCE_LOW))
        // The service makes the sound itself, so that it also works without the notification permission.
        notifications.createNotificationChannel(
            NotificationChannel(OVER, getString(R.string.channel_over), NotificationManager.IMPORTANCE_HIGH).apply { setSound(null, null) },
        )
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        lastStart = startId
        // Android wants the notification at once, also when the timer has just ended.
        show(null)
        when (intent?.action) {
            MORE -> host.workouts.change { it.changeTimer(15, System.currentTimeMillis()) }
            SKIP -> host.workouts.change { it.stopTimer() }
        }
        watching?.cancel()
        watching = scope.launch { host.workouts.session.map { it?.timer }.distinctUntilChanged().collectLatest(::follow) }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        scope.cancel()
        awake.release()
        super.onDestroy()
    }

    private suspend fun follow(timer: SetTimer?) {
        if (timer == null) {
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
            stopSelf(lastStart)
            return
        }
        val left = (timer.endsAt - System.currentTimeMillis()).coerceAtLeast(0)
        awake.acquire(left + 10_000)
        notifications.cancel(OVER_ID)
        show(timer)
        delay(left)
        // A timer that ended long ago, while the app was closed, must not buzz now.
        if (System.currentTimeMillis() - timer.endsAt < LATE) alert(timer)
        host.workouts.change { it.timerEnded(timer, System.currentTimeMillis()) }
    }

    private fun show(timer: SetTimer?) {
        val notification = builder(RUNNING, if (timer?.work == null) R.string.timer_rest else R.string.timer_work).setOngoing(true).setSilent(true)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
        if (timer != null) notification.setUsesChronometer(true).setChronometerCountDown(true).setWhen(timer.endsAt).setShowWhen(true)
            .addAction(0, getString(R.string.timer_more), action(MORE))
            .addAction(0, getString(if (timer.work == null) R.string.timer_skip else R.string.timer_stop), action(SKIP))
        val type = if (Build.VERSION.SDK_INT >= 34) ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE else 0
        ServiceCompat.startForeground(this, RUNNING_ID, notification.build(), type)
    }

    private suspend fun alert(timer: SetTimer) {
        getSystemService<VibratorManager>()!!.defaultVibrator.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 350, 150, 350, 150, 350), -1))
        sound = RingtoneManager.getRingtone(this, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))?.apply {
            audioAttributes = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION).build()
            play()
        }
        // The screen shows it when the app is open.
        val app = ActivityManager.RunningAppProcessInfo().also(ActivityManager::getMyMemoryState)
        if (app.importance > ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND) notifications.notify(OVER_ID, over(timer))
    }

    private suspend fun over(timer: SetTimer): Notification {
        val notification = builder(OVER, if (timer.work == null) R.string.over_rest else R.string.over_work).setAutoCancel(true)
        val session = host.workouts.session.first()
        // The one on screen first, then those after it.
        val item = session?.run { (exercises.drop(current) + exercises.take(current)).find { !it.isDone } }
        val set = item?.nextSet
        val name = item?.let { host.exercises.exercise(it.exercise)?.name }
        if (timer.work == null && set != null && name != null) notification.setContentText(getString(R.string.over_next, name, set + 1))
        return notification.build()
    }

    private fun builder(channel: String, title: Int) = NotificationCompat.Builder(this, channel)
        .setSmallIcon(UiR.drawable.ic_exercises).setContentTitle(getString(title)).setCategory(NotificationCompat.CATEGORY_STOPWATCH)
        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
        .setContentIntent(PendingIntent.getActivity(this, 0, packageManager.getLaunchIntentForPackage(packageName), PendingIntent.FLAG_IMMUTABLE))

    private fun action(name: String) =
        PendingIntent.getForegroundService(this, 0, Intent(this, TimerService::class.java).setAction(name), PendingIntent.FLAG_IMMUTABLE)

    companion object {
        private const val RUNNING = "timer"
        private const val OVER = "timer-over"
        private const val RUNNING_ID = 1
        private const val OVER_ID = 2
        private const val LATE = 10_000L
        private const val MORE = "more"
        private const val SKIP = "skip"

        /** Call it only while the app is on screen: Android does not allow it from the background. */
        fun start(context: Context) {
            context.startForegroundService(Intent(context, TimerService::class.java))
        }
    }
}
