package com.example.module_4_prac_11

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val scheduler = AlarmScheduler(context)

            if (scheduler.isAlarmEnabled()) {
                scheduler.scheduleAlarm()
            }
        }
    }
}
