package com.cybershr1k.rex

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.app.Activity
import android.content.pm.PackageManager
import android.graphics.Color
import android.view.Gravity

class MainActivity : Activity() {
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 41)
        }
        buildScreen()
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
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName"))
                    startActivity(intent)
                    Toast.makeText(this@MainActivity, "Allow display over other apps, then return and tap Enable.", Toast.LENGTH_LONG).show()
                } else {
                    val service = Intent(this@MainActivity, FloatingPanelService::class.java)
                    if (Build.VERSION.SDK_INT >= 26) startForegroundService(service) else startService(service)
                }
            }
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
}
