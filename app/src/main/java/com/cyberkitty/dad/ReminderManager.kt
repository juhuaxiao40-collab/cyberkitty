package com.cyberkitty.dad

import android.app.AlertDialog
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.view.LayoutInflater
import android.widget.Button
import android.widget.TextView

class ReminderManager(
    private val context: Context,
    private val petStateManager: PetStateManager
) {

    companion object {
        const val ACTION_SHOW_SPEECH = "com.cyberkitty.dad.SHOW_SPEECH"
        const val EXTRA_MESSAGE = "message"
    }

    private val replyRepository = ReplyRepository(context)

    fun showRestReminder() {
        if (petStateManager.isNoRemindToday()) return

        val reply = replyRepository.getRestReply()
        sendSpeechBroadcast(reply)

        showReminderDialog(
            message = reply,
            onRest = {
                petStateManager.incrementRemindCount()
            },
            onContinue = {
            },
            onNoRemindToday = {
                petStateManager.setNoRemindToday(true)
            }
        )
    }

    fun showWaterReminder() {
        if (petStateManager.isNoRemindToday()) return

        val reply = replyRepository.getWaterReply()
        sendSpeechBroadcast(reply)
        petStateManager.incrementRemindCount()
    }

    fun showSleepReminder() {
        if (petStateManager.isNoRemindToday()) return

        val reply = replyRepository.getSleepReply()
        sendSpeechBroadcast(reply)
        petStateManager.incrementRemindCount()
    }

    private fun sendSpeechBroadcast(message: String) {
        val intent = Intent(ACTION_SHOW_SPEECH).apply {
            putExtra(EXTRA_MESSAGE, message)
        }
        context.sendBroadcast(intent)
    }

    private fun showReminderDialog(
        message: String,
        onRest: () -> Unit,
        onContinue: () -> Unit,
        onNoRemindToday: () -> Unit
    ) {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_reminder, null)
        val tvMessage = dialogView.findViewById<TextView>(R.id.tvDialogMessage)
        val btnRest = dialogView.findViewById<Button>(R.id.btnRest)
        val btnContinue = dialogView.findViewById<Button>(R.id.btnContinue)
        val btnNoRemindToday = dialogView.findViewById<Button>(R.id.btnNoRemindToday)

        tvMessage.text = message

        val dialog = AlertDialog.Builder(context)
            .setView(dialogView)
            .setCancelable(true)
            .create()

        btnRest.setOnClickListener {
            onRest()
            dialog.dismiss()
        }

        btnContinue.setOnClickListener {
            onContinue()
            dialog.dismiss()
        }

        btnNoRemindToday.setOnClickListener {
            onNoRemindToday()
            dialog.dismiss()
        }

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            dialog.window?.setType(android.view.WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY)
        }

        dialog.show()
    }
}
