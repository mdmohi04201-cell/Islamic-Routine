package com.islamic.dailyroutine

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.widget.Toast

class PrayerSilentReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.getStringExtra("ACTION_TYPE")
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

        if (notificationManager.isNotificationPolicyAccessGranted) {
            if (action == "SILENT_ON") {
                audioManager.ringerMode = AudioManager.RINGER_MODE_SILENT
                Toast.makeText(context, "নামাজের সময় হয়েছে: ফোন সাইলেন্ট করা হলো", Toast.LENGTH_LONG).show()
            } else if (action == "SILENT_OFF") {
                audioManager.ringerMode = AudioManager.RINGER_MODE_NORMAL
                Toast.makeText(context, "নামাজের সময় শেষ: ফোন নরমাল মোডে ফিরে এসেছে", Toast.LENGTH_LONG).show()
            }
        }
    }
}
