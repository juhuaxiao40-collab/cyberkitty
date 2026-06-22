package com.cyberkitty.dad

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.cyberkitty.dad.CatEventRepository.CatEvent
import com.cyberkitty.dad.CatEventRepository.CatEventType
import com.cyberkitty.dad.CatEventRepository.CatReward
import com.cyberkitty.dad.PetStateManager.CatMood

class HomeActivity : AppCompatActivity() {

    private lateinit var petStateManager: PetStateManager
    private lateinit var replyRepository: ReplyRepository
    private lateinit var catEventRepository: CatEventRepository
    private lateinit var ivCatDisplay: ImageView
    private lateinit var tvCatSpeech: TextView
    private lateinit var tvEventReward: TextView
    private lateinit var tvCatStatus: TextView
    private lateinit var tvCompanyCount: TextView
    private lateinit var tvTouchCount: TextView
    private lateinit var tvChatCount: TextView
    private lateinit var tvTreasureCount: TextView

    private val handler = Handler(Looper.getMainLooper())
    private val hideSpeechRunnable = Runnable {
        tvCatSpeech.text = ""
    }
    private val hideRewardRunnable = Runnable {
        tvEventReward.text = ""
        tvEventReward.visibility = View.GONE
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            setContentView(R.layout.activity_home)

            petStateManager = PetStateManager(this)
            replyRepository = ReplyRepository(this)
            catEventRepository = CatEventRepository()

            ivCatDisplay = findViewById(R.id.ivCatDisplay)
            tvCatSpeech = findViewById(R.id.tvCatSpeech)
            tvEventReward = findViewById(R.id.tvEventReward)
            tvCatStatus = findViewById(R.id.tvCatStatus)
            tvCompanyCount = findViewById(R.id.tvCompanyCount)
            tvTouchCount = findViewById(R.id.tvTouchCount)
            tvChatCount = findViewById(R.id.tvChatCount)
            tvTreasureCount = findViewById(R.id.tvTreasureCount)

            // 点击小猫互动
            ivCatDisplay.setOnClickListener {
                handleCatTap()
            }

            findViewById<Button>(R.id.btnTouchCat).setOnClickListener {
                handleCatTap()
            }

            findViewById<Button>(R.id.btnDrinkWater).setOnClickListener {
                petStateManager.incrementWaterCount()
                showCatSpeech("好哒！小猫也陪爸爸喝一口水 💧")
            }

            findViewById<Button>(R.id.btnStandUp).setOnClickListener {
                showCatSpeech("小猫陪爸爸走两步～ 🚶")
            }

            findViewById<Button>(R.id.btnNoRemind).setOnClickListener {
                val noRemind = !petStateManager.isNoRemindToday()
                petStateManager.setNoRemindToday(noRemind)
                val msg = if (noRemind) "今天小猫会安静陪着爸爸 ✅" else "小猫会继续轻轻来找爸爸 🔔"
                showCatSpeech(msg)
                updateNoRemindButton()
            }

            updateCatMood(petStateManager.getCurrentMood())
            updateCatStatus()
            updateStats()
            updateNoRemindButton()
            handleNotificationIntent(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onResume() {
        super.onResume()
        try {
            petStateManager.noteAppOpened()
            updateStats()
            updateNoRemindButton()
            updateCatStatus()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        if (intent != null) {
            setIntent(intent)
        }
        handleNotificationIntent(intent)
        petStateManager.noteAppOpened()
        updateStats()
        updateCatStatus()
    }

    private fun handleCatTap() {
        try {
            val reply = replyRepository.getTapReply()
            showCatSpeech(reply)
            petStateManager.incrementTapCount()
            petStateManager.incrementChatCount()
            updateStats()

            // 短暂变开心表情
            petStateManager.setMoodForDuration(CatMood.HAPPY, 3000) {
                updateCatMood(CatMood.NORMAL)
            }
            updateCatMood(CatMood.HAPPY)
        } catch (e: Exception) {
            e.printStackTrace()
            showCatSpeech("喵~ 🐱")
        }
    }

    private fun showCatSpeech(text: String, durationMs: Long = 3000) {
        try {
            handler.removeCallbacks(hideSpeechRunnable)
            tvCatSpeech.text = text
            handler.postDelayed(hideSpeechRunnable, durationMs)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun showEventReward(text: String?, durationMs: Long = 7000) {
        try {
            handler.removeCallbacks(hideRewardRunnable)
            if (text.isNullOrBlank()) {
                tvEventReward.text = ""
                tvEventReward.visibility = View.GONE
                return
            }

            tvEventReward.text = text
            tvEventReward.visibility = View.VISIBLE
            handler.postDelayed(hideRewardRunnable, durationMs)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun handleNotificationIntent(sourceIntent: Intent?) {
        try {
            val eventId = sourceIntent?.getStringExtra(ReminderManager.EXTRA_EVENT_ID)
                ?: petStateManager.getPendingEventId()
                ?: return
            val event = catEventRepository.getEventById(eventId) ?: return

            showCatEvent(event)
            petStateManager.clearPendingEvent()
            sourceIntent?.removeExtra(ReminderManager.EXTRA_EVENT_ID)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun showCatEvent(event: CatEvent) {
        try {
            showCatSpeech(event.arrivalSpeech, 8000)
            applyEventReward(event)
            petStateManager.incrementChatCount()

            val mood = when (event.type) {
                CatEventType.REST -> CatMood.TIRED
                CatEventType.SLEEP -> CatMood.SLEEPY1
                CatEventType.MISS, CatEventType.PLAY, CatEventType.WATER, CatEventType.LIFE -> CatMood.HAPPY
            }
            petStateManager.setMoodForDuration(mood, 5000) {
                updateCatMood(CatMood.NORMAL)
                updateCatStatus()
            }
            updateCatMood(mood)
            updateStats()
            updateCatStatus()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun applyEventReward(event: CatEvent) {
        when (event.reward) {
            CatReward.DRIED_FISH -> petStateManager.incrementDriedFishCount()
            CatReward.HEART -> petStateManager.incrementHeartCount()
            CatReward.HUG_BUFF -> petStateManager.activateHugBuff()
            CatReward.NONE -> Unit
        }
        showEventReward(event.rewardText)
    }

    private fun updateCatMood(mood: CatMood) {
        try {
            val drawableRes = when (mood) {
                CatMood.NORMAL -> R.drawable.cat_normal
                CatMood.HAPPY -> R.drawable.cat_happy
                CatMood.TIRED -> R.drawable.cat_tired
                CatMood.SLEEPY1 -> R.drawable.cat_sleepy1
                CatMood.SLEEPY2 -> R.drawable.cat_sleepy2
                CatMood.SLEEPY3 -> R.drawable.cat_sleepy3
            }
            ivCatDisplay.setImageResource(drawableRes)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun updateCatStatus() {
        try {
            if (petStateManager.isHugBuffActive()) {
                tvCatStatus.text = "小猫状态：拥抱BUFF中 ❤"
                return
            }

            val mood = petStateManager.getCurrentMood()
            val statusText = when (mood) {
                CatMood.NORMAL -> "小猫状态：精神满满 😊"
                CatMood.HAPPY -> "小猫状态：超级开心 😄"
                CatMood.TIRED -> "小猫状态：有点累了 😌"
                CatMood.SLEEPY1, CatMood.SLEEPY2, CatMood.SLEEPY3 -> "小猫状态：好困呀 😴"
            }
            tvCatStatus.text = statusText
        } catch (e: Exception) {
            e.printStackTrace()
            tvCatStatus.text = "小猫状态：陪伴中 🐱"
        }
    }

    private fun updateStats() {
        try {
            tvCompanyCount.text = "今日陪伴：${petStateManager.getRemindCount()}次"
            tvTouchCount.text = "今日摸摸：${petStateManager.getTapCount()}次"
            tvChatCount.text = "今日聊天：${petStateManager.getChatCount()}次"
            tvTreasureCount.text = "小鱼干：${petStateManager.getDriedFishCount()}条  爱心：${petStateManager.getHeartCount()}颗"
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun updateNoRemindButton() {
        try {
            val btn = findViewById<Button>(R.id.btnNoRemind)
            btn.text = if (petStateManager.isNoRemindToday()) "小猫安静陪着 ✅" else "今天不提醒"
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(hideSpeechRunnable)
        handler.removeCallbacks(hideRewardRunnable)
    }
}
