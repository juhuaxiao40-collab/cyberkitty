package com.cyberkitty.dad

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat

class UsageMonitorService : Service() {

    private lateinit var petStateManager: PetStateManager
    private lateinit var reminderManager: ReminderManager
    private val handler = Handler(Looper.getMainLooper())
    private var screenOnTime = 0L
    private var lastCheckTime = 0L

    private val checkRunnable = object : Runnable {
        override fun run() {
            try {
                checkScreenUsage()
                checkProactiveNotifications()
                checkWaterReminder()
                checkSleepReminder()
            } catch (e: Exception) {
                e.printStackTrace()
            }
            handler.postDelayed(this, 60000)
        }
    }

    override fun onCreate() {
        super.onCreate()
        try {
            petStateManager = PetStateManager(this)
            reminderManager = ReminderManager(this, petStateManager)
            lastCheckTime = System.currentTimeMillis()

            createNotificationChannel()
            startForeground(2, createNotification())

            handler.post(checkRunnable)
        } catch (e: Exception) {
            e.printStackTrace()
            stopSelf()
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                val channel = NotificationChannel(
                    "monitor_service",
                    "小猫常驻",
                    NotificationManager.IMPORTANCE_MIN
                ).apply {
                    description = "让小猫可以偶尔来找爸爸"
                }
                val manager = getSystemService(NotificationManager::class.java)
                manager?.createNotificationChannel(channel)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun createNotification(): android.app.Notification {
        return try {
            val intent = Intent(this, HomeActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                this,
                0,
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

            NotificationCompat.Builder(this, "monitor_service")
                .setContentTitle("赛博小猫")
                .setContentText("小猫住在手机里")
                .setSmallIcon(R.drawable.cat_normal)
                .setContentIntent(pendingIntent)
                .setOngoing(true)
                .build()
        } catch (e: Exception) {
            e.printStackTrace()
            NotificationCompat.Builder(this, "monitor_service")
                .setContentTitle("赛博小猫")
                .setContentText("小猫住在手机里")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setOngoing(true)
                .build()
        }
    }

    private fun checkScreenUsage() {
        if (petStateManager.isNoRemindToday()) return

        try {
            val usageStatsManager = getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            if (usageStatsManager == null) return

            val currentTime = System.currentTimeMillis()
            val queryStart = currentTime - 60000

            val usageStats = usageStatsManager.queryUsageStats(
                UsageStatsManager.INTERVAL_BEST,
                queryStart,
                currentTime
            )

            var totalTime = 0L
            usageStats?.forEach { stat ->
                totalTime += stat.totalTimeInForeground
            }

            if (totalTime > 0) {
                screenOnTime += totalTime
            }

            if (screenOnTime >= 45 * 60 * 1000) {
                val sent = reminderManager.showRestReminder()
                if (sent || !petStateManager.canSendNotificationToday()) {
                    screenOnTime = 0
                }
            }

            lastCheckTime = currentTime
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun checkProactiveNotifications() {
        if (petStateManager.isNoRemindToday()) return

        try {
            val currentTime = System.currentTimeMillis()
            val dueSlot = petStateManager.getDueProactiveSlot(currentTime) ?: return

            if (!petStateManager.canSendNotificationToday()) {
                petStateManager.markProactiveSlotSent(dueSlot)
                return
            }

            val lastNotificationTime = petStateManager.getLastNotificationTime()
            if (currentTime - lastNotificationTime < 60 * 60 * 1000) return

            val calendar = java.util.Calendar.getInstance()
            val hour = calendar.get(java.util.Calendar.HOUR_OF_DAY)
            val lastOpenTime = petStateManager.getLastAppOpenTime()
            val isMissingDaddy = lastOpenTime > 0 &&
                currentTime - lastOpenTime >= 12 * 60 * 60 * 1000

            if (reminderManager.showProactiveReminder(isMissingDaddy, hour)) {
                petStateManager.markProactiveSlotSent(dueSlot)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun checkWaterReminder() {
        if (petStateManager.isNoRemindToday()) return

        try {
            val currentTime = System.currentTimeMillis()
            val nextRemind = petStateManager.getNextWaterRemindTime()

            if (nextRemind == 0L) {
                petStateManager.scheduleNextWaterRemindTime(currentTime)
                return
            }

            if (currentTime >= nextRemind) {
                if (reminderManager.showWaterReminder()) {
                    petStateManager.setLastWaterRemindTime(currentTime)
                }
                petStateManager.scheduleNextWaterRemindTime(currentTime)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun checkSleepReminder() {
        try {
            val currentTime = System.currentTimeMillis()
            val lastRemind = petStateManager.getLastSleepRemindTime()
            val calendar = java.util.Calendar.getInstance()
            val hour = calendar.get(java.util.Calendar.HOUR_OF_DAY)

            if (hour == 23 && currentTime - lastRemind >= 24 * 60 * 60 * 1000) {
                val sent = reminderManager.showSleepReminder()
                if (sent || !petStateManager.canSendNotificationToday()) {
                    petStateManager.setLastSleepRemindTime(currentTime)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun resetScreenOnTime() {
        screenOnTime = 0
    }

    fun getScreenOnTimeMinutes(): Int {
        return (screenOnTime / 60000).toInt()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        try {
            handler.removeCallbacks(checkRunnable)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
