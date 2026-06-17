package com.cyberkitty.dad

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.cyberkitty.dad.PetStateManager.CatMood

class HomeActivity : AppCompatActivity() {

    private lateinit var petStateManager: PetStateManager
    private lateinit var replyRepository: ReplyRepository
    private lateinit var ivCatDisplay: ImageView
    private lateinit var tvCatSpeech: TextView
    private lateinit var tvCatStatus: TextView
    private lateinit var tvCompanyCount: TextView
    private lateinit var tvTouchCount: TextView
    private lateinit var tvChatCount: TextView

    private val handler = Handler(Looper.getMainLooper())
    private val hideSpeechRunnable = Runnable {
        tvCatSpeech.text = ""
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            setContentView(R.layout.activity_home)

            petStateManager = PetStateManager(this)
            replyRepository = ReplyRepository(this)

            ivCatDisplay = findViewById(R.id.ivCatDisplay)
            tvCatSpeech = findViewById(R.id.tvCatSpeech)
            tvCatStatus = findViewById(R.id.tvCatStatus)
            tvCompanyCount = findViewById(R.id.tvCompanyCount)
            tvTouchCount = findViewById(R.id.tvTouchCount)
            tvChatCount = findViewById(R.id.tvChatCount)

            // 点击小猫互动
            ivCatDisplay.setOnClickListener {
                handleCatTap()
            }

            findViewById<Button>(R.id.btnTouchCat).setOnClickListener {
                handleCatTap()
            }

            findViewById<Button>(R.id.btnDrinkWater).setOnClickListener {
                petStateManager.incrementWaterCount()
                showCatSpeech("好哒！要记得多喝水哦 💧")
            }

            findViewById<Button>(R.id.btnStandUp).setOnClickListener {
                showCatSpeech("站起来活动一下吧～ 🚶")
            }

            findViewById<Button>(R.id.btnNoRemind).setOnClickListener {
                val noRemind = !petStateManager.isNoRemindToday()
                petStateManager.setNoRemindToday(noRemind)
                val msg = if (noRemind) "今天已关闭提醒 ✅" else "提醒已开启 🔔"
                showCatSpeech(msg)
                updateNoRemindButton()
            }

            updateCatMood(petStateManager.getCurrentMood())
            updateCatStatus()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onResume() {
        super.onResume()
        try {
            updateStats()
            updateNoRemindButton()
            updateCatStatus()
        } catch (e: Exception) {
            e.printStackTrace()
        }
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

    private fun showCatSpeech(text: String) {
        try {
            handler.removeCallbacks(hideSpeechRunnable)
            tvCatSpeech.text = text
            handler.postDelayed(hideSpeechRunnable, 3000)
        } catch (e: Exception) {
            e.printStackTrace()
        }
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
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun updateNoRemindButton() {
        try {
            val btn = findViewById<Button>(R.id.btnNoRemind)
            btn.text = if (petStateManager.isNoRemindToday()) "已关闭提醒 ✅" else "今天不提醒"
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
