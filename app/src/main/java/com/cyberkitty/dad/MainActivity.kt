package com.cyberkitty.dad

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    companion object {
        private const val REQUEST_OVERLAY_PERMISSION = 1001
    }

    private lateinit var btnStart: Button
    private var hasRequestedOverlay = false
    private var hasRequestedUsage = false

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> checkAndStart() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (checkAllPermissions()) {
            tryRequestNotificationPermission()
            startServices()
            navigateToHome()
            return
        }

        setContentView(R.layout.activity_main)
        btnStart = findViewById(R.id.btnStart)
        btnStart.setOnClickListener { requestPermissions() }
    }

    private fun checkAllPermissions(): Boolean {
        return PermissionHelper.checkOverlayPermission(this) &&
                PermissionHelper.checkUsageStatsPermission(this)
    }

    private fun tryRequestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
                try {
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } catch (_: Exception) {}
            }
        }
    }

    private fun requestPermissions() {
        when {
            !PermissionHelper.checkOverlayPermission(this) && !hasRequestedOverlay -> {
                hasRequestedOverlay = true
                Toast.makeText(this, R.string.permission_overlay_desc, Toast.LENGTH_LONG).show()
                PermissionHelper.requestOverlayPermission(this, REQUEST_OVERLAY_PERMISSION)
            }
            !PermissionHelper.checkUsageStatsPermission(this) && !hasRequestedUsage -> {
                hasRequestedUsage = true
                Toast.makeText(this, R.string.permission_usage_desc, Toast.LENGTH_LONG).show()
                PermissionHelper.requestUsageStatsPermission(this)
            }
            else -> {
                checkAndStart()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (hasRequestedOverlay || hasRequestedUsage) {
            checkAndStart()
        }
    }

    private fun checkAndStart() {
        if (checkAllPermissions()) {
            tryRequestNotificationPermission()
            startServices()
            Toast.makeText(this, "小猫已经住进手机啦～", Toast.LENGTH_SHORT).show()
            navigateToHome()
        } else {
            requestPermissions()
        }
    }

    private fun startServices() {
        if (!FloatingCatService.isRunning) {
            val floatingIntent = Intent(this, FloatingCatService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(floatingIntent)
            } else {
                startService(floatingIntent)
            }
        }
        val monitorIntent = Intent(this, UsageMonitorService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(monitorIntent)
        } else {
            startService(monitorIntent)
        }
    }

    private fun navigateToHome() {
        val intent = Intent(this, HomeActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_OVERLAY_PERMISSION) {
            checkAndStart()
        }
    }
}
