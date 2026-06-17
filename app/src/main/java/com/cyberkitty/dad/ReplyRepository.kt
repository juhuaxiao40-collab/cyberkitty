package com.cyberkitty.dad

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlin.random.Random

class ReplyRepository(private val context: Context) {

    private var replies: Map<String, List<String>>? = null

    init {
        loadReplies()
    }

    private fun loadReplies() {
        try {
            val json = context.assets.open("replies.json").bufferedReader().use { it.readText() }
            val type = object : TypeToken<Map<String, List<String>>>() {}.type
            replies = Gson().fromJson(json, type)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getRandomReply(category: String): String {
        val list = replies?.get(category) ?: return "喵～"
        return if (list.isNotEmpty()) {
            list[Random.nextInt(list.size)]
        } else {
            "喵～"
        }
    }

    fun getTapReply() = getRandomReply("tap")
    fun getRestReply() = getRandomReply("rest")
    fun getWaterReply() = getRandomReply("water")
    fun getSleepReply() = getRandomReply("sleep")
    fun getHappyReply() = getRandomReply("happy")
    fun getHideReply() = getRandomReply("hide")
}
