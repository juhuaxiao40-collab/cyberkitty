package com.cyberkitty.dad

import android.content.Context
import android.content.SharedPreferences
import java.text.SimpleDateFormat
import java.util.*
import kotlin.random.Random

class PetStateManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("pet_state", Context.MODE_PRIVATE)

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    enum class CatMood {
        NORMAL, HAPPY, TIRED, SLEEPY1, SLEEPY2, SLEEPY3
    }

    private var currentMood = CatMood.NORMAL

    fun getCurrentMood(): CatMood = currentMood

    fun setMood(mood: CatMood) {
        currentMood = mood
    }

    fun setMoodForDuration(mood: CatMood, durationMs: Long, onExpire: () -> Unit) {
        currentMood = mood
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            currentMood = CatMood.NORMAL
            onExpire()
        }, durationMs)
    }

    private fun getTodayKey(): String = dateFormat.format(Date())

    private fun checkAndResetDaily() {
        val lastDate = prefs.getString("last_date", "")
        val today = getTodayKey()
        if (lastDate != today) {
            prefs.edit().apply {
                putString("last_date", today)
                putInt("tap_count", 0)
                putInt("water_count", 0)
                putInt("chat_count", 0)
                putInt("remind_count", 0)
                putInt("daily_notification_target", Random.nextInt(2, 6))
                putString("proactive_slots", "")
                putString("proactive_slots_sent", "")
                putLong("next_water_remind", 0)
                putBoolean("no_remind_today", false)
                apply()
            }
        }
    }

    fun incrementTapCount() {
        checkAndResetDaily()
        val count = prefs.getInt("tap_count", 0)
        prefs.edit().putInt("tap_count", count + 1).apply()
    }

    fun incrementWaterCount() {
        checkAndResetDaily()
        val count = prefs.getInt("water_count", 0)
        prefs.edit().putInt("water_count", count + 1).apply()
    }

    fun incrementChatCount() {
        checkAndResetDaily()
        val count = prefs.getInt("chat_count", 0)
        prefs.edit().putInt("chat_count", count + 1).apply()
    }

    fun incrementRemindCount() {
        checkAndResetDaily()
        val count = prefs.getInt("remind_count", 0)
        prefs.edit().apply {
            putInt("remind_count", count + 1)
            putLong("last_notification_time", System.currentTimeMillis())
            apply()
        }
    }

    fun getTapCount(): Int {
        checkAndResetDaily()
        return prefs.getInt("tap_count", 0)
    }

    fun getWaterCount(): Int {
        checkAndResetDaily()
        return prefs.getInt("water_count", 0)
    }

    fun getChatCount(): Int {
        checkAndResetDaily()
        return prefs.getInt("chat_count", 0)
    }

    fun getRemindCount(): Int {
        checkAndResetDaily()
        return prefs.getInt("remind_count", 0)
    }

    fun getDailyNotificationTarget(): Int {
        checkAndResetDaily()
        val target = prefs.getInt("daily_notification_target", 0)
        if (target in 2..5) return target

        val newTarget = Random.nextInt(2, 6)
        prefs.edit().putInt("daily_notification_target", newTarget).apply()
        return newTarget
    }

    fun canSendNotificationToday(): Boolean {
        checkAndResetDaily()
        return !isNoRemindToday() && getRemindCount() < getDailyNotificationTarget()
    }

    fun setNoRemindToday(noRemind: Boolean) {
        checkAndResetDaily()
        prefs.edit().putBoolean("no_remind_today", noRemind).apply()
    }

    fun isNoRemindToday(): Boolean {
        checkAndResetDaily()
        return prefs.getBoolean("no_remind_today", false)
    }

    fun noteAppOpened(time: Long = System.currentTimeMillis()) {
        prefs.edit().putLong("last_app_open", time).apply()
    }

    fun getLastAppOpenTime(): Long {
        return prefs.getLong("last_app_open", 0)
    }

    fun setPendingEventId(eventId: String) {
        prefs.edit().putString("pending_event_id", eventId).apply()
    }

    fun getPendingEventId(): String? {
        return prefs.getString("pending_event_id", null)
    }

    fun clearPendingEvent() {
        prefs.edit().remove("pending_event_id").apply()
    }

    fun getLastNotificationTime(): Long {
        return prefs.getLong("last_notification_time", 0)
    }

    fun getDueProactiveSlot(now: Long = System.currentTimeMillis()): Long? {
        checkAndResetDaily()
        val sentSlots = getSentProactiveSlots()
        return getDailyProactiveSlots().firstOrNull { slot ->
            slot <= now && !sentSlots.contains(slot)
        }
    }

    fun markProactiveSlotSent(slot: Long) {
        checkAndResetDaily()
        val sentSlots = getSentProactiveSlots().toMutableSet()
        sentSlots.add(slot)
        prefs.edit()
            .putString("proactive_slots_sent", sentSlots.sorted().joinToString(","))
            .apply()
    }

    private fun getDailyProactiveSlots(): List<Long> {
        val storedSlots = parseLongList(prefs.getString("proactive_slots", "") ?: "")
        if (storedSlots.isNotEmpty()) return storedSlots

        val anchorHours = listOf(9, 12, 15, 18, 21)
        val chosenHours = anchorHours.shuffled().take(getDailyNotificationTarget()).sorted()
        val slots = chosenHours.map { hour ->
            Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, Random.nextInt(-35, 36))
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        }.sorted()

        prefs.edit()
            .putString("proactive_slots", slots.joinToString(","))
            .putString("proactive_slots_sent", "")
            .apply()

        return slots
    }

    private fun getSentProactiveSlots(): Set<Long> {
        return parseLongList(prefs.getString("proactive_slots_sent", "") ?: "").toSet()
    }

    private fun parseLongList(value: String): List<Long> {
        if (value.isBlank()) return emptyList()
        return value.split(",").mapNotNull { it.toLongOrNull() }
    }

    fun saveCatPosition(x: Int, y: Int) {
        prefs.edit().apply {
            putInt("cat_x", x)
            putInt("cat_y", y)
            apply()
        }
    }

    fun getCatPosition(): Pair<Int, Int> {
        val x = prefs.getInt("cat_x", 100)
        val y = prefs.getInt("cat_y", 100)
        return Pair(x, y)
    }

    fun setLastWaterRemindTime(time: Long) {
        prefs.edit().putLong("last_water_remind", time).apply()
    }

    fun getLastWaterRemindTime(): Long {
        return prefs.getLong("last_water_remind", 0)
    }

    fun getNextWaterRemindTime(): Long {
        checkAndResetDaily()
        return prefs.getLong("next_water_remind", 0)
    }

    fun scheduleNextWaterRemindTime(fromTime: Long = System.currentTimeMillis()) {
        val intervalMinutes = Random.nextInt(150, 271)
        prefs.edit()
            .putLong("next_water_remind", fromTime + intervalMinutes * 60 * 1000L)
            .apply()
    }

    fun setLastSleepRemindTime(time: Long) {
        prefs.edit().putLong("last_sleep_remind", time).apply()
    }

    fun getLastSleepRemindTime(): Long {
        return prefs.getLong("last_sleep_remind", 0)
    }

    fun incrementDriedFishCount() {
        val count = prefs.getInt("dried_fish_count", 0)
        prefs.edit().putInt("dried_fish_count", count + 1).apply()
    }

    fun getDriedFishCount(): Int {
        return prefs.getInt("dried_fish_count", 0)
    }

    fun incrementHeartCount() {
        val count = prefs.getInt("heart_count", 0)
        prefs.edit().putInt("heart_count", count + 1).apply()
    }

    fun getHeartCount(): Int {
        return prefs.getInt("heart_count", 0)
    }

    fun activateHugBuff(durationMs: Long = 3 * 60 * 60 * 1000L) {
        prefs.edit()
            .putLong("hug_buff_until", System.currentTimeMillis() + durationMs)
            .apply()
    }

    fun isHugBuffActive(): Boolean {
        return prefs.getLong("hug_buff_until", 0) > System.currentTimeMillis()
    }
}
