package com.dawrati.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.dawrati.app.data.CycleRepository

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (
            action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            val db = CycleRepository(context).load()
            NotificationHelper.rescheduleAll(context, db)
        }
    }
}
