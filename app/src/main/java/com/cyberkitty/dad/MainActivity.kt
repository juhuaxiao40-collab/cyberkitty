package com.cyberkitty.dad

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private var returnedFromUsageSettings = false

    companion object {
        private const val REQUEST_POST_NOTIFICATIONS = 3001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            PermissionHelper.requestNotificationPermissionIfNeeded(
                this,
                REQUEST_POST_NOTIFICATIONS
            )

            // 检查使用情况权限
            if (!PermissionHelper.checkUsageStatsPermission(this)) {
                startMonitorService()
                showPermissionDialog()
            } else {
                startMonitorService()
                navigateToHome()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            // 即使出错也进入主界面
            navigateToHome()
        }
    }

    private fun showPermissionDialog() {
        try {
            AlertDialog.Builder(this)
                .setTitle("需要权限")
                .setMessage("小猫需要「使用情况访问权限」来判断爸爸是不是看手机看久了，好在合适的时候轻轻来找你～")
                .setPositiveButton("去设置") { _, _ ->
                    returnedFromUsageSettings = true
                    PermissionHelper.requestUsageStatsPermission(this)
                }
                .setNegativeButton("稍后") { _, _ ->
                    startMonitorService()
                    navigateToHome()
                }
                .setCancelable(false)
                .show()
        } catch (e: Exception) {
            e.printStackTrace()
            navigateToHome()
        }
    }

    override fun onResume() {
        super.onResume()
        try {
            // 从设置返回后检查权限
            if (PermissionHelper.checkUsageStatsPermission(this) || returnedFromUsageSettings) {
                startMonitorService()
                navigateToHome()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun startMonitorService() {
        try {
            val intent = Intent(this, UsageMonitorService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(intent)
            } else {
                startService(intent)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun navigateToHome() {
        try {
            val intent = Intent(this, HomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
