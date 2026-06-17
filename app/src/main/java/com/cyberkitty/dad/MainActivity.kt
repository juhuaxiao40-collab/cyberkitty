package com.cyberkitty.dad

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            // 检查使用情况权限
            if (!PermissionHelper.checkUsageStatsPermission(this)) {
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
                .setMessage("小猫需要「使用情况访问权限」来监控使用时长，以便在合适的时候提醒你休息哦～")
                .setPositiveButton("去设置") { _, _ ->
                    PermissionHelper.requestUsageStatsPermission(this)
                }
                .setNegativeButton("稍后") { _, _ ->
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
            if (PermissionHelper.checkUsageStatsPermission(this)) {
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
