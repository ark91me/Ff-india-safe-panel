package com.cybershr1k.rex

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.graphics.Color
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 41)
        }
    }

    private fun buildScreen() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(22), dp(30), dp(22), dp(24))
            setBackgroundColor(Color.rgb(8, 15, 23))
        }
        val title = TextView(this).apply {
            text = "REX  /  GAMING COMPANION"
            textSize = 24f
            setTextColor(Color.rgb(72, 255, 174))
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "LIQUID GLASS • FLOATING CONTROL PANEL"
            textSize = 12f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, dp(10), 0, dp(24))
        }
        val description = TextView(this).apply {
            text = "A standalone companion overlay for session timing, practice notes and training statistics. It does not read, modify or interact with Free Fire game data."
            textSize = 15f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(24))
        }
        val launch = Button(this).apply {
            text = "ENABLE FLOATING REX PANEL"
            setOnClickListener { enablePanel() }
        }
        val note = TextView(this).apply {
            text = "Session limit: 5 hours • Panel can be closed at any time"
            textSize = 13f
            setTextColor(Color.rgb(255, 112, 190))
            gravity = Gravity.CENTER
            setPadding(0, dp(20), 0, 0)
        }
        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(description)
        layout.addView(launch, LinearLayout.LayoutParams(-1, dp(54)))
        layout.addView(note)
        setContentView(layout)
    }

    private fun enablePanel() {
        if (!Settings.canDrawOverlays(this)) {
            try {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                Toast.makeText(this, "Allow display over other apps, return to REX, then tap Enable again.", Toast.LENGTH_LONG).show()
            } catch (error: Exception) {
                Toast.makeText(this, "Unable to open overlay settings: ${error.message}", Toast.LENGTH_LONG).show()
            }
            return
        }
        try {
            val serviceIntent = Intent(this, FloatingPanelService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(serviceIntent)
            else startService(serviceIntent)
        } catch (error: Exception) {
            Toast.makeText(this, "Could not start floating panel: ${error.message}", Toast.LENGTH_LONG).show()
        }
    }
}
