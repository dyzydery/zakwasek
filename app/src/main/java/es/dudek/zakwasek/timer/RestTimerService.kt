package es.dudek.zakwasek.timer

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import android.os.PowerManager
import es.dudek.zakwasek.R
import es.dudek.zakwasek.ZakwasekApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class RestTimerService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var job: Job? = null
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val timer = (application as ZakwasekApp).restTimer
        if (intent?.action == ACTION_STOP) { stopEverything(); return START_NOT_STICKY }
        if (intent?.action == ACTION_SKIP) { timer.cancel(); return START_NOT_STICKY }
        if (intent?.action == ACTION_ADD) { timer.add(30); return START_NOT_STICKY }

        val s = timer.state.value ?: run { stopEverything(); return START_NOT_STICKY }
        RestAlert.ensureChannels(this)
        val n = buildNotification(s)
        if (android.os.Build.VERSION.SDK_INT >= 34) {
            startForeground(RestAlert.ID_RUNNING, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(RestAlert.ID_RUNNING, n)
        }
        getSystemService(NotificationManager::class.java).cancel(RestAlert.ID_DONE)

        wakeLock?.takeIf { it.isHeld }?.release()
        wakeLock = getSystemService(PowerManager::class.java)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "zakwasek:rest")
            .apply { acquire(s.endAt - System.currentTimeMillis() + 15_000) }

        job?.cancel()
        job = scope.launch {
            delay((s.endAt - System.currentTimeMillis()).coerceAtLeast(0))
            timer.fire(s.id)
        }
        return START_NOT_STICKY
    }

    private fun buildNotification(s: RestState): Notification {
        fun action(act: String, title: String, code: Int) = Notification.Action.Builder(null, title,
            PendingIntent.getService(this, code, Intent(this, RestTimerService::class.java).setAction(act),
                PendingIntent.FLAG_IMMUTABLE)).build()
        return Notification.Builder(this, RestAlert.CH_RUNNING)
            .setSmallIcon(R.drawable.ic_stat_timer)
            .setContentTitle("Przerwa")
            .setContentText(if (s.label.isNotBlank()) "Dalej: ${s.label}" else "Odpoczywaj")
            .setUsesChronometer(true)
            .setChronometerCountDown(true)
            .setWhen(s.endAt)
            .setShowWhen(true)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(Notification.CATEGORY_STOPWATCH)
            .setContentIntent(RestAlert.openAppIntent(this))
            .addAction(action(ACTION_ADD, "+30 s", 2))
            .addAction(action(ACTION_SKIP, "Pomiń", 3))
            .setForegroundServiceBehavior(Notification.FOREGROUND_SERVICE_IMMEDIATE)
            .build()
    }

    private fun stopEverything() {
        job?.cancel()
        wakeLock?.takeIf { it.isHeld }?.release()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        scope.cancel()
        wakeLock?.takeIf { it.isHeld }?.release()
        super.onDestroy()
    }

    companion object {
        const val ACTION_STOP = "stop"
        const val ACTION_SKIP = "skip"
        const val ACTION_ADD = "add"

        fun start(ctx: Context) {
            runCatching { ctx.startForegroundService(Intent(ctx, RestTimerService::class.java)) }
        }

        fun stop(ctx: Context) {
            runCatching { ctx.startService(Intent(ctx, RestTimerService::class.java).setAction(ACTION_STOP)) }
        }
    }
}
