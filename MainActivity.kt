package com.example.ffindiasafepanel

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val gamePackage = "com.garena.game.ffi"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 48, 36, 36)
            setBackgroundColor(0xFF101426.toInt())
        }
        fun label(s: String, size: Float = 17f) {
            layout.addView(TextView(this).apply {
                text = s; textSize = size; setTextColor(0xFFEAF2FF.toInt())
                setPadding(0, 12, 0, 12)
            })
        }
        fun action(title: String, run: () -> Unit) {
            layout.addView(Button(this).apply { text = title; setOnClickListener { run() } })
        }
        label("FF INDIA  •  SAFE PANEL", 24f)
        label("Floating dashboard + game launcher")
        label("This panel does not modify the game or provide cheats.")
        action("1. Allow floating overlay") {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")))
            } else Toast.makeText(this, "Overlay permission already enabled", Toast.LENGTH_SHORT).show()
        }
        action("2. Start floating panel") {
            if (!Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "Allow overlay permission first", Toast.LENGTH_LONG).show()
            } else {
                startForegroundService(Intent(this, OverlayService::class.java))
                Toast.makeText(this, "Floating panel started", Toast.LENGTH_SHORT).show()
            }
        }
        action("3. Launch Free Fire ") {
            val launch = packageManager.getLaunchIntentForPackage(gamePackage)
            if (launch != null) startActivity(launch)
            else Toast.makeText(this, "Game not found. Install the official game first.", Toast.LENGTH_LONG).show()
        }
        action("Stop floating panel") { stopService(Intent(this, OverlayService::class.java)) }
        label("Included: FPS/device dashboard placeholder, session notes, manual accuracy tracker.")
        label("Not included: enemy ESP, wall tracking, aim-lock, aimbot, anti-ban bypass.")
        setContentView(layout)
    }
}
