package es.dudek.zakwasek.timer

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.VibratorManager
import es.dudek.zakwasek.MainActivity
import es.dudek.zakwasek.R

object RestAlert {
    const val CH_RUNNING = "rest_running"
    const val CH_DONE = "rest_done"
    const val ID_RUNNING = 10
    const val ID_DONE = 11

    fun ensureChannels(ctx: Context) {
        val nm = ctx.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel(CH_RUNNING, "Przerwa — odliczanie", NotificationManager.IMPORTANCE_LOW).apply {
            setShowBadge(false)
        })
        // Dźwięk i wibrację robimy ręcznie (niezależnie od ustawień kanału w MIUI).
        nm.createNotificationChannel(NotificationChannel(CH_DONE, "Koniec przerwy", NotificationManager.IMPORTANCE_HIGH).apply {
            setSound(null, null); enableVibration(false)
        })
    }

    fun openAppIntent(ctx: Context): PendingIntent = PendingIntent.getActivity(
        ctx, 0, Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    fun fire(ctx: Context, label: String) {
        ensureChannels(ctx)
        runCatching {
            val vib = ctx.getSystemService(VibratorManager::class.java).defaultVibrator
            vib.vibrate(
                VibrationEffect.createWaveform(longArrayOf(0, 450, 180, 450, 180, 800), -1),
                VibrationAttributes.createForUsage(VibrationAttributes.USAGE_ALARM),
            )
        }
        runCatching {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            RingtoneManager.getRingtone(ctx, uri)?.apply {
                audioAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
                play()
            }
        }
        runCatching {
            val n = Notification.Builder(ctx, CH_DONE)
                .setSmallIcon(R.drawable.ic_stat_timer)
                .setContentTitle("Koniec przerwy 💪")
                .setContentText(if (label.isNotBlank()) "Następna seria: $label" else "Czas na kolejną serię")
                .setCategory(Notification.CATEGORY_ALARM)
                .setContentIntent(openAppIntent(ctx))
                .setAutoCancel(true)
                .setTimeoutAfter(60_000)
                .build()
            ctx.getSystemService(NotificationManager::class.java).notify(ID_DONE, n)
        }
    }
}
