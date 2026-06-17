package com.cyberkitty.dad

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.widget.Toast
import androidx.core.app.NotificationCompat
import com.cyberkitty.dad.PetStateManager.CatMood

class FloatingCatService : Service() {

    companion object {
        var isRunning = false
        private var catImageViewRef: ImageView? = null
        private var currentMoodRef: CatMood? = null

        fun updateCatMood(mood: CatMood) {
            currentMoodRef = mood
            catImageViewRef?.post {
                val resId = when (mood) {
                    CatMood.NORMAL -> R.drawable.cat_normal
                    CatMood.HAPPY -> R.drawable.cat_happy
                    CatMood.TIRED -> R.drawable.cat_tired
                    CatMood.SLEEPY1 -> R.drawable.cat_sleepy1
                    CatMood.SLEEPY2 -> R.drawable.cat_sleepy2
                    CatMood.SLEEPY3 -> R.drawable.cat_sleepy3
                }
                catImageViewRef?.setImageResource(resId)
            }
        }
    }

    private lateinit var windowManager: WindowManager
    private lateinit var floatingView: View
    private lateinit var catImageView: ImageView
    private lateinit var petStateManager: PetStateManager
    private lateinit var replyRepository: ReplyRepository
    private lateinit var params: WindowManager.LayoutParams

    private var initialX = 0
    private var initialY = 0
    private var initialTouchX = 0f
    private var initialTouchY = 0f
    private var lastTapTime = 0L
    private val doubleTapDelay = 300L
    private var longPressTriggered = false

    private val handler = Handler(Looper.getMainLooper())
    private var screenUsageMinutes = 0

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        petStateManager = PetStateManager(this)
        replyRepository = ReplyRepository(this)
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager

        createNotificationChannel()
        startForeground(1, createNotification())

        setupFloatingView()

        handler.postDelayed(object : Runnable {
            override fun run() {
                screenUsageMinutes++
                updateMoodByUsage()
                handler.postDelayed(this, 60000)
            }
        }, 60000)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                val channel = NotificationChannel(
                    "cat_service",
                    getString(R.string.notification_channel_name),
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = getString(R.string.notification_channel_desc)
                }
                val manager = getSystemService(NotificationManager::class.java)
                manager.createNotificationChannel(channel)
            } catch (_: Exception) {}
        }
    }

    private fun createNotification() = NotificationCompat.Builder(this, "cat_service")
        .setContentTitle(getString(R.string.notification_title))
        .setContentText(getString(R.string.notification_desc))
        .setSmallIcon(R.drawable.cat_normal)
        .setContentIntent(
            PendingIntent.getActivity(
                this, 0,
                Intent(this, HomeActivity::class.java),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
        )
        .setOngoing(true)
        .build()

    private fun updateMoodByUsage() {
        val currentMood = petStateManager.getCurrentMood()
        if (currentMood == CatMood.HAPPY) return

        if (screenUsageMinutes >= 180) {
            val sleepyMoods = arrayOf(CatMood.SLEEPY1, CatMood.SLEEPY2, CatMood.SLEEPY3)
            val randomMood = sleepyMoods[(System.currentTimeMillis() / 60000).toInt() % 3]
            petStateManager.setMood(randomMood)
            updateCatImage(randomMood)
        } else if (screenUsageMinutes >= 60) {
            petStateManager.setMood(CatMood.TIRED)
            updateCatImage(CatMood.TIRED)
        } else {
            petStateManager.setMood(CatMood.NORMAL)
            updateCatImage(CatMood.NORMAL)
        }
    }

    private fun getMoodDrawable(mood: CatMood): Int {
        return when (mood) {
            CatMood.NORMAL -> R.drawable.cat_normal
            CatMood.HAPPY -> R.drawable.cat_happy
            CatMood.TIRED -> R.drawable.cat_tired
            CatMood.SLEEPY1 -> R.drawable.cat_sleepy1
            CatMood.SLEEPY2 -> R.drawable.cat_sleepy2
            CatMood.SLEEPY3 -> R.drawable.cat_sleepy3
        }
    }

    private fun updateCatImage(mood: CatMood) {
        if (::catImageView.isInitialized) {
            catImageView.setImageResource(getMoodDrawable(mood))
        }
        FloatingCatService.catImageViewRef = catImageView
        FloatingCatService.currentMoodRef = mood
    }

    private fun setupFloatingView() {
        try {
            floatingView = LayoutInflater.from(this).inflate(R.layout.floating_cat, null)
            catImageView = floatingView.findViewById(R.id.ivFloatingCat)
            catImageViewRef = catImageView

            params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                else
                    WindowManager.LayoutParams.TYPE_PHONE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.TOP or Gravity.START
                val position = petStateManager.getCatPosition()
                x = position.first
                y = position.second
            }

            val currentMood = petStateManager.getCurrentMood()
            catImageView.setImageResource(getMoodDrawable(currentMood))
            currentMoodRef = currentMood

            setupTouchListener()
            windowManager.addView(floatingView, params)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "小猫显示失败: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun setupTouchListener() {
        floatingView.setOnTouchListener(object : View.OnTouchListener {
            private var moved = false
            private var touchDownTime = 0L

            override fun onTouch(v: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        moved = false
                        longPressTriggered = false
                        touchDownTime = System.currentTimeMillis()
                        initialX = params.x
                        initialY = params.y
                        initialTouchX = event.rawX
                        initialTouchY = event.rawY
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        val deltaX = event.rawX - initialTouchX
                        val deltaY = event.rawY - initialTouchY
                        if (Math.abs(deltaX) > 10 || Math.abs(deltaY) > 10) {
                            moved = true
                            params.x = initialX + deltaX.toInt()
                            params.y = initialY + deltaY.toInt()
                            windowManager.updateViewLayout(floatingView, params)
                        } else if (!moved && !longPressTriggered &&
                            System.currentTimeMillis() - touchDownTime > 800) {
                            longPressTriggered = true
                            handleLongPress()
                        }
                        return true
                    }
                    MotionEvent.ACTION_UP -> {
                        if (!moved && !longPressTriggered) {
                            handleClick()
                        } else if (moved) {
                            snapToEdge()
                        }
                        petStateManager.saveCatPosition(params.x, params.y)
                        return true
                    }
                }
                return false
            }
        })
    }

    private fun handleClick() {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastTapTime < doubleTapDelay) {
            handleDoubleTap()
        } else {
            handleSingleTap()
        }
        lastTapTime = currentTime
    }

    private fun handleSingleTap() {
        val reply = replyRepository.getTapReply()
        Toast.makeText(this, reply, Toast.LENGTH_SHORT).show()
        petStateManager.incrementTapCount()
        petStateManager.incrementChatCount()

        petStateManager.setMood(CatMood.HAPPY)
        updateCatImage(CatMood.HAPPY)
        handler.postDelayed({
            val current = petStateManager.getCurrentMood()
            if (current == CatMood.HAPPY) {
                updateMoodByUsage()
            }
        }, 3000)
    }

    private fun handleDoubleTap() {
        val reply = replyRepository.getHideReply()
        Toast.makeText(this, reply, Toast.LENGTH_SHORT).show()
        floatingView.visibility = View.GONE
        handler.postDelayed({
            try {
                if (::floatingView.isInitialized && !isRunning) return@postDelayed
                floatingView.visibility = View.VISIBLE
            } catch (_: Exception) {}
        }, 30 * 60 * 1000)
    }

    private fun handleLongPress() {
        val intent = Intent(this, HomeActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        startActivity(intent)
    }

    private fun snapToEdge() {
        try {
            val displayMetrics = resources.displayMetrics
            val screenWidth = displayMetrics.widthPixels
            val viewWidth = floatingView.width
            val viewCenterX = params.x + viewWidth / 2

            params.x = if (viewCenterX < screenWidth / 2) 0 else screenWidth - viewWidth
            windowManager.updateViewLayout(floatingView, params)
        } catch (_: Exception) {}
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        catImageViewRef = null
        currentMoodRef = null
        handler.removeCallbacksAndMessages(null)
        try {
            if (::floatingView.isInitialized) {
                windowManager.removeView(floatingView)
            }
        } catch (_: Exception) {}
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
