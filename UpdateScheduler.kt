package com.voznova.app

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

object UpdateScheduler {
    fun schedule(context: Context) {
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, DailyUpdateReceiver::class.java)
        val pending = PendingIntent.getBroadcast(context, 600, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val next = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 6); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }.timeInMillis
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            // Inexact alarm: more compatible with Android battery policies; delivery may be delayed by Doze.
            alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, pending)
        } else alarm.set(AlarmManager.RTC_WAKEUP, next, pending)
    }
}
