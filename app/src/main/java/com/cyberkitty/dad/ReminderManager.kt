package com.cyberkitty.dad

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat

class ReminderManager(
    private val context: Context,
    private val petStateManager: PetStateManager
) {

    private val replyRepository = ReplyRepository(context)
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    companion object {
        private const val CHANNEL_ID = "cat_reminder"
        private const val NOTIFICATION_ID_REST = 1001
        private const val NOTIFICATION_ID_WATER = 1002
        private const val NOTIFICATION_ID_SLEEP = 1003
    }

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            try {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "小猫提醒",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "小猫的温暖提醒"
                    enableVibration(true)
                }
                notificationManager.createNotificationChannel(channel)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun showRestReminder() {
        if (petStateManager.isNoRemindToday()) return

        try {
            val reply = replyRepository.getRestReply()
            showNotification(
                id = NOTIFICATION_ID_REST,
                title = "小猫想对你说",
                message = reply
            )
            petStateManager.incrementRemindCount()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun showWaterReminder() {
        if (petStateManager.isNoRemindToday()) return

        try {
            val reply = replyRepository.getWaterReply()
            showNotification(
                id = NOTIFICATION_ID_WATER,
                title = "小猫想对你说",
                message = reply
            )
            petStateManager.incrementRemindCount()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun showSleepReminder() {
        if (petStateManager.isNoRemindToday()) return

        try {
            val reply = replyRepository.getSleepReply()
            showNotification(
                id = NOTIFICATION_ID_SLEEP,
                title = "小猫想对你说",
                message = reply
            )
            petStateManager.incrementRemindCount()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun showNotification(id: Int, title: String, message: String) {
        try {
            val intent = Intent(context, HomeActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                id,
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.cat_happy)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .setVibrate(longArrayOf(0, 300, 200, 300))
                .build()

            notificationManager.notify(id, notification)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
