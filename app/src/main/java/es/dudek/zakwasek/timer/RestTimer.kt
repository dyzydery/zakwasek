package es.dudek.zakwasek.timer

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class RestState(val id: Long, val endAt: Long, val totalSec: Int, val label: String) {
    fun remainingSec(now: Long = System.currentTimeMillis()) = ((endAt - now + 999) / 1000).toInt().coerceAtLeast(0)
}

/**
 * Timer przerwy. Trzy warstwy, bo MIUI lubi ubijać procesy:
 *  1. foreground service z powiadomieniem (odliczanie w powiadomieniu) + wake lock na czas przerwy,
 *  2. dokładny alarm (setExactAndAllowWhileIdle) — odpali nawet gdy serwis zostanie zabity,
 *  3. stan w SharedPreferences — UI odtwarza odliczanie po restarcie procesu.
 */
class RestTimer(private val ctx: Context) {
    private val prefs = ctx.getSharedPreferences("rest_timer", Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(restore())
    val state: StateFlow<RestState?> = _state.asStateFlow()

    /** Ostatni moment zakończenia przerwy (do krótkiego komunikatu w UI). */
    private val _finishedAt = MutableStateFlow(0L)
    val finishedAt: StateFlow<Long> = _finishedAt.asStateFlow()

    fun start(seconds: Int, label: String) {
        if (seconds <= 0) return
        val s = RestState(System.currentTimeMillis(), System.currentTimeMillis() + seconds * 1000L, seconds, label)
        set(s)
        scheduleAlarm(s)
        RestTimerService.start(ctx)
    }

    fun add(seconds: Int) {
        val s = _state.value ?: return
        val n = s.copy(endAt = s.endAt + seconds * 1000L, totalSec = s.totalSec + seconds)
        if (n.remainingSec() <= 0) { cancel(); return }
        set(n); scheduleAlarm(n); RestTimerService.start(ctx)
    }

    fun cancel() {
        _state.value?.let { cancelAlarm() }
        set(null)
        RestTimerService.stop(ctx)
    }

    /** Wywoływane przez serwis albo alarm — tylko raz na dany timer. */
    @Synchronized
    fun fire(id: Long) {
        if (prefs.getLong("firedId", -1) == id) return
        prefs.edit().putLong("firedId", id).apply()
        val label = _state.value?.takeIf { it.id == id }?.label ?: restore()?.label.orEmpty()
        RestAlert.fire(ctx, label)
        if (_state.value?.id == id || restore()?.id == id) set(null)
        _finishedAt.value = System.currentTimeMillis()
        cancelAlarm()
        RestTimerService.stop(ctx)
    }

    private fun set(s: RestState?) {
        _state.value = s
        prefs.edit().apply {
            if (s == null) remove("id").remove("endAt").remove("total").remove("label")
            else putLong("id", s.id).putLong("endAt", s.endAt).putInt("total", s.totalSec).putString("label", s.label)
        }.apply()
    }

    private fun restore(): RestState? {
        val id = prefs.getLong("id", -1).takeIf { it > 0 } ?: return null
        val s = RestState(id, prefs.getLong("endAt", 0), prefs.getInt("total", 0), prefs.getString("label", "").orEmpty())
        return s.takeIf { it.endAt > System.currentTimeMillis() - 5_000 }
    }

    private fun alarmIntent() = PendingIntent.getBroadcast(
        ctx, 1, Intent(ctx, RestAlarmReceiver::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private fun scheduleAlarm(s: RestState) {
        val am = ctx.getSystemService(AlarmManager::class.java)
        prefs.edit().putLong("alarmId", s.id).apply()
        runCatching { am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, s.endAt, alarmIntent()) }
            .onFailure { am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, s.endAt, alarmIntent()) }
    }

    private fun cancelAlarm() = ctx.getSystemService(AlarmManager::class.java).cancel(alarmIntent())

    internal fun alarmTimerId() = prefs.getLong("alarmId", -1)
}
