package com.example.ffindiasafepanel

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.*

class MainActivity : Activity() {
    private val gamePackage = "com.dts.freefireth"
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 32, 28, 28)
            setBackgroundColor(0xFF0F1426.toInt())
        }
        fun addButton(label: String, action: () -> Unit) {
            root.addView(Button(this).apply { text = label; setOnClickListener { action() } })
        }
        root.addView(TextView(this).apply {
            text = "FF INDIA • SAFE PANEL V2\n\nMovable floating dashboard"
            textSize = 23f; setTextColor(-1); setPadding(0, 12, 0, 18)
        })
        addButton("Allow floating window permission") {
            if (!Settings.canDrawOverlays(this))
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            else Toast.makeText(this, "Permission already allowed", Toast.LENGTH_SHORT).show()
        }
        addButton("START FLOATING PANEL") {
            if (Settings.canDrawOverlays(this)) startService(Intent(this, OverlayService::class.java))
            else Toast.makeText(this, "Allow overlay permission first", Toast.LENGTH_LONG).show()
        }
        addButton("LAUNCH FREE FIRE INDIA") {
            val launch = packageManager.getLaunchIntentForPackage(gamePackage)
            if (launch != null) startActivity(launch)
            else Toast.makeText(this, "Official game app not found", Toast.LENGTH_LONG).show()
        }
        addButton("STOP FLOATING PANEL") { stopService(Intent(this, OverlayService::class.java)) }
        root.addView(TextView(this).apply {
            text = "\nV2 FEATURES\n• Drag overlay from blue title bar\n• Minimize / expand / close\n• Remembers last position\n• Sensitivity profile labels\n• HUD notes saved locally\n• Manual headshot/shot counter\n• Battery and free RAM display\n• Session timer\n\nNo ESP, wall tracking, aim-lock, aimbot or anti-cheat bypass."
            textSize = 15f; setTextColor(0xFFEAF0FF.toInt())
        })
        setContentView(ScrollView(this).apply { addView(root) })
    }
}
