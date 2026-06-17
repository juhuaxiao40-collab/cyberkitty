package com.cyberkitty.dad

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.cyberkitty.dad.PetStateManager.CatMood

class HomeActivity : AppCompatActivity() {

    private lateinit var petStateManager: PetStateManager
    private lateinit var ivCatDisplay: ImageView
    private lateinit var tvCompanyCount: TextView
    private lateinit var tvTouchCount: TextView
    private lateinit var tvChatCount: TextView
    private lateinit var tvCatStatus: TextView
    private lateinit var btnToggleCat: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        petStateManager = PetStateManager(this)

        ivCatDisplay = findViewById(R.id.ivCatDisplay)
        tvCompanyCount = findViewById(R.id.tvCompanyCount)
        tvTouchCount = findViewById(R.id.tvTouchCount)
        tvChatCount = findViewById(R.id.tvChatCount)
        tvCatStatus = findViewById(R.id.tvCatStatus)
        btnToggleCat = findViewById(R.id.btnToggleCat)

        findViewById<Button>(R.id.btnTouchCat).setOnClickListener {
            petStateManager.setMood(CatMood.HAPPY)
            ivCatDisplay.setImageResource(R.drawable.cat_happy)
            Toast.makeText(this, "喵~ 🐱", Toast.LENGTH_SHORT).show()
            petStateManager.incrementTapCount()
            updateStats()
            android.os.Handler(mainLooper).postDelayed({
                ivCatDisplay.setImageResource(R.drawable.cat_normal)
                petStateManager.setMood(CatMood.NORMAL)
            }, 2000)
        }

        findViewById<Button>(R.id.btnDrinkWater).setOnClickListener {
            Toast.makeText(this, "要记得多喝水哦 💧", Toast.LENGTH_SHORT).show()
            petStateManager.incrementWaterCount()
        }

        findViewById<Button>(R.id.btnStandUp).setOnClickListener {
            Toast.makeText(this, "站起来活动一下吧 🚶", Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btnNoRemind).setOnClickListener {
            val noRemind = !petStateManager.isNoRemindToday()
            petStateManager.setNoRemindToday(noRemind)
            Toast.makeText(this, if (noRemind) "今天已关闭提醒" else "提醒已开启", Toast.LENGTH_SHORT).show()
            updateNoRemindButton()
        }

        btnToggleCat.setOnClickListener {
            toggleCat()
        }

        updateStats()
        updateCatStatus()
        updateNoRemindButton()
    }

    override fun onResume() {
        super.onResume()
        updateStats()
        updateCatStatus()
        updateNoRemindButton()
    }

    private fun toggleCat() {
        if (FloatingCatService.isRunning) {
            stopService(Intent(this, FloatingCatService::class.java))
            Toast.makeText(this, "小猫已隐藏", Toast.LENGTH_SHORT).show()
        } else {
            if (PermissionHelper.checkOverlayPermission(this)) {
                val intent = Intent(this, FloatingCatService::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    startForegroundService(intent)
                } else {
                    startService(intent)
                }
                Toast.makeText(this, "小猫出现啦~", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "需要悬浮窗权限才能显示小猫", Toast.LENGTH_LONG).show()
                PermissionHelper.requestOverlayPermission(this, 1001)
            }
        }
        updateCatStatus()
    }

    private fun updateStats() {
        tvCompanyCount.text = "今日陪伴：${petStateManager.getTapCount()}次"
        tvTouchCount.text = "今日摸摸：${petStateManager.getTapCount()}次"
        tvChatCount.text = "今日聊天：${petStateManager.getChatCount()}次"
    }

    private fun updateCatStatus() {
        if (FloatingCatService.isRunning) {
            tvCatStatus.text = "小猫状态：陪伴中 🐱"
            btnToggleCat.text = "隐藏小猫"
            ivCatDisplay.setImageResource(R.drawable.cat_happy)
        } else {
            tvCatStatus.text = "小猫状态：已隐藏 😴"
            btnToggleCat.text = "显示小猫"
            ivCatDisplay.setImageResource(R.drawable.cat_normal)
        }
    }

    private fun updateNoRemindButton() {
        val btn = findViewById<Button>(R.id.btnNoRemind)
        btn.text = if (petStateManager.isNoRemindToday()) "已关闭提醒 ✅" else "今天不提醒"
    }
}
