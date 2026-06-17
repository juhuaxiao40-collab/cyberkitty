package com.cyberkitty.dad

import android.content.Context
import android.content.SharedPreferences
import java.text.SimpleDateFormat
import java.util.*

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
        prefs.edit().putInt("remind_count", count + 1).apply()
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

    fun setNoRemindToday(noRemind: Boolean) {
        checkAndResetDaily()
        prefs.edit().putBoolean("no_remind_today", noRemind).apply()
    }

    fun isNoRemindToday(): Boolean {
        checkAndResetDaily()
        return prefs.getBoolean("no_remind_today", false)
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

    fun setLastSleepRemindTime(time: Long) {
        prefs.edit().putLong("last_sleep_remind", time).apply()
    }

    fun getLastSleepRemindTime(): Long {
        return prefs.getLong("last_sleep_remind", 0)
    }
}
