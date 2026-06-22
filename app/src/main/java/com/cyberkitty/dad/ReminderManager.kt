package com.cyberkitty.dad

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import androidx.core.app.NotificationCompat
import com.cyberkitty.dad.CatEventRepository.CatEvent
import com.cyberkitty.dad.CatEventRepository.CatEventType

class ReminderManager(
    private val context: Context,
    private val petStateManager: PetStateManager
) {

    private val eventRepository = CatEventRepository()
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    companion object {
        const val EXTRA_EVENT_ID = "com.cyberkitty.dad.EXTRA_EVENT_ID"

        private const val CHANNEL_ID = "cat_reminder"
        private const val NOTIFICATION_ID_REST = 1001
        private const val NOTIFICATION_ID_WATER = 1002
        private const val NOTIFICATION_ID_SLEEP = 1003
        private const val NOTIFICATION_ID_PROACTIVE = 2000
    }

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            try {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "赛博小猫",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "来自小猫的问候"
                    enableVibration(true)
                    setShowBadge(true)
                }
                notificationManager.createNotificationChannel(channel)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun showRestReminder(): Boolean {
        return showEventNotification(
            event = eventRepository.getRandomEvent(CatEventType.REST),
            id = NOTIFICATION_ID_REST
        )
    }

    fun showWaterReminder(): Boolean {
        return showEventNotification(
            event = eventRepository.getRandomEvent(CatEventType.WATER),
            id = NOTIFICATION_ID_WATER
        )
    }

    fun showSleepReminder(): Boolean {
        return showEventNotification(
            event = eventRepository.getRandomEvent(CatEventType.SLEEP),
            id = NOTIFICATION_ID_SLEEP
        )
    }

    fun showProactiveReminder(isMissingDaddy: Boolean, hourOfDay: Int): Boolean {
        val event = eventRepository.getRandomProactiveEvent(isMissingDaddy, hourOfDay)
        val notificationId = NOTIFICATION_ID_PROACTIVE + (System.currentTimeMillis() % 1000).toInt()
        return showEventNotification(event, notificationId)
    }

    private fun showEventNotification(event: CatEvent, id: Int): Boolean {
        if (!petStateManager.canSendNotificationToday()) return false
        if (!PermissionHelper.checkNotificationPermission(context)) return true

        return try {
            petStateManager.setPendingEventId(event.id)

            val intent = Intent(context, HomeActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(EXTRA_EVENT_ID, event.id)
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                id,
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

            val largeIcon = BitmapFactory.decodeResource(context.resources, R.drawable.cat_happy)
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.cat_happy)
                .setLargeIcon(largeIcon)
                .setContentTitle(event.notificationTitle)
                .setContentText(event.notificationMessage)
                .setStyle(NotificationCompat.BigTextStyle().bigText(event.notificationMessage))
                .setSubText("赛博小猫")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .setVibrate(longArrayOf(0, 180, 120, 180))
                .build()

            notificationManager.notify(id, notification)
            petStateManager.incrementRemindCount()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
