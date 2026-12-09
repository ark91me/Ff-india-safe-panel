package com.example.ffindiasafepanel

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.BatteryManager
import android.os.Build
import android.os.IBinder
import android.app.ActivityManager
import android.view.*
import android.widget.*

class OverlayService : Service() {
    private lateinit var wm: WindowManager
    private lateinit var params: WindowManager.LayoutParams
    private var panel: LinearLayout? = null
    private var body: LinearLayout? = null
    private val prefs by lazy { getSharedPreferences("panel_v2", Context.MODE_PRIVATE) }
    private var shots = 0
    private var headshots = 0
    private val white = 0xFFEAF0FF.toInt()
    private val blue = 0xFF2878E8.toInt()
    private val dark = 0xEE111A32.toInt()

    override fun onCreate() {
        super.onCreate()
        val channel = "ff_safe_panel_v2"
        if (Build.VERSION.SDK_INT >= 26) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel(channel, "FF Safe Panel", NotificationManager.IMPORTANCE_LOW))
        }
        val note = if (Build.VERSION.SDK_INT >= 26)
            Notification.Builder(this, channel).setContentTitle("FF Safe Panel V2").setContentText("Floating panel active").setSmallIcon(android.R.drawable.ic_menu_info_details).build()
        else Notification.Builder(this).setContentTitle("FF Safe Panel V2").setContentText("Floating panel active").setSmallIcon(android.R.drawable.ic_menu_info_details).build()
        startForeground(2, note)
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        createPanel()
    }

    private fun label(s: String, size: Float = 13f) = TextView(this).apply {
        text = s; textSize = size; setTextColor(white); setPadding(8, 6, 8, 6)
    }
    private fun button(s: String, click: () -> Unit) = Button(this).apply {
        text = s; isAllCaps = false; textSize = 12f; setOnClickListener { click() }
    }

    private fun createPanel() {
        panel = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(7,7,7,7); setBackgroundColor(dark) }
        val header = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setBackgroundColor(blue) }
        header.addView(label("FF SAFE PANEL  •  DRAG HERE"), LinearLayout.LayoutParams(0,-2,1f))
        header.addView(button("—") { body?.visibility = if (body?.visibility == View.GONE) View.VISIBLE else View.GONE })
        header.addView(button("×") { stopSelf() })
        header.setOnTouchListener(object : View.OnTouchListener {
            var downX = 0f; var downY = 0f; var initialX = 0; var initialY = 0
            override fun onTouch(v: View, e: MotionEvent): Boolean {
                when (e.action) {
                    MotionEvent.ACTION_DOWN -> { downX=e.rawX; downY=e.rawY; initialX=params.x; initialY=params.y; return true }
                    MotionEvent.ACTION_MOVE -> {
                        params.x = initialX - (e.rawX-downX).toInt()
                        params.y = initialY + (e.rawY-downY).toInt()
                        try { wm.updateViewLayout(panel, params) } catch (_: Exception) {}
                        return true
                    }
                    MotionEvent.ACTION_UP -> { prefs.edit().putInt("x",params.x).putInt("y",params.y).apply(); return true }
                }
                return false
            }
        })
        panel!!.addView(header)
        body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        panel!!.addView(body)
        populate()
        val type = if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
        params = WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
            type, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN, PixelFormat.TRANSLUCENT)
        params.gravity = Gravity.TOP or Gravity.END
        params.x = prefs.getInt("x", 24); params.y = prefs.getInt("y", 170)
        wm.addView(panel, params)
    }

    private fun populate() {
        val b = body ?: return
        b.removeAllViews()
        b.addView(label("GAMING DASHBOARD", 15f))
        val names = arrayOf("Balanced", "Smooth", "Custom")
        val current = prefs.getInt("profile", 0)
        b.addView(button("Sensitivity profile: ${names[current]}  •  Change") {
            prefs.edit().putInt("profile", (current + 1) % names.size).apply(); populate()
        })
        b.addView(button("Edit HUD / sensitivity notes") { notesDialog() })
        b.addView(button("Record headshot  +1") { headshots++; shots++; populate() })
        b.addView(button("Record shot  +1") { shots++; populate() })
        val rate = if (shots == 0) 0 else headshots * 100 / shots
        b.addView(label("Manual headshot rate: $rate%  ($headshots / $shots)"))
        b.addView(button("Reset counters") { headshots=0; shots=0; populate() })
        val battery = (getSystemService(BATTERY_SERVICE) as BatteryManager).getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        b.addView(label("Battery: ${if (battery >= 0) "$battery%" else "N/A"}"))
        val mem = ActivityManager.MemoryInfo()
        (getSystemService(ACTIVITY_SERVICE) as ActivityManager).getMemoryInfo(mem)
        b.addView(label("Free RAM: ${mem.availMem/(1024*1024)} MB"))
        b.addView(label("FPS: Not available to ordinary overlay apps"))
        b.addView(label("Manual session dashboard • no game modification"))
    }

    private fun notesDialog() {
        val input = EditText(this).apply { setText(prefs.getString("notes","My HUD and sensitivity notes")) }
        AlertDialog.Builder(this).setTitle("Personal gaming notes").setView(input)
            .setPositiveButton("Save") { _, _ -> prefs.edit().putString("notes",input.text.toString()).apply() }
            .setNegativeButton("Cancel", null).show()
    }

    override fun onDestroy() {
        try { panel?.let { wm.removeView(it) }; prefs.edit().putInt("x",params.x).putInt("y",params.y).apply() } catch (_: Exception) {}
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
