package es.dudek.zakwasek.timer

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import es.dudek.zakwasek.ZakwasekApp

class RestAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val app = ctx.applicationContext as ZakwasekApp
        app.restTimer.fire(app.restTimer.alarmTimerId())
    }
}
