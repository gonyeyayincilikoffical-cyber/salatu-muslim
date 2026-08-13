package com.example.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.EzanType

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayerName = intent.getStringExtra("PRAYER_NAME") ?: "Namaz"
        val ezanTypeName = intent.getStringExtra("EZAN_TYPE") ?: EzanType.ISTANBUL.name
        val ezanType = try {
            EzanType.valueOf(ezanTypeName)
        } catch (e: Exception) {
            EzanType.ISTANBUL
        }

        PrayerNotificationHelper.showPrayerNotification(context, prayerName, ezanType)
    }
}
