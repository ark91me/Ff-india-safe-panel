package com.cybershr1k.rex

import android.app.*
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.CountDownTimer
import android.os.IBinder
import android.view.*
import android.widget.*

class FloatingPanelService : Service() {
    private lateinit var windowManager: WindowManager
    private var panel: View? = null
    private var timer: CountDownTimer? = null
    private var remainingMs = 5L * 60L * 60L * 1000L
    private var timerLabel: TextView? = null
    private var running = false

    override fun onCreate() {
        super.onCreate()
        startForeground(77, makeNotification())
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        try {
            showPanel()
            startSessionTimer()
        } catch (error: Exception) {
            stopSelf()
        }
    }

    private fun makeNotification(): Notification {
        val channelId = "rex_companion"
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(channelId, "REX Companion", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        val openIntent = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or if (Build.VERSION.SDK_INT >= 23) PendingIntent.FLAG_IMMUTABLE else 0
        )
        return Notification.Builder(this, channelId)
            .setContentTitle("REX floating companion is active")
            .setContentText("Five-hour session timer is running.")
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .setContentIntent(openIntent)
            .setOngoing(true)
            .build()
    }

    private fun glassBackground(): GradientDrawable =
        GradientDrawable().apply {
            setColor(Color.argb(224, 15, 25, 43))
            cornerRadius = 28f
            setStroke(2, Color.rgb(238, 73, 190))
        }

    private fun text(value: String, size: Float, color: Int = Color.WHITE): TextView =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            setPadding(12, 8, 12, 8)
        }

    private fun showPanel() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = glassBackground()
            setPadding(10, 8, 10, 10)
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val heading = text("REX  •  GAMING", 15f, Color.rgb(72, 255, 174))
        val close = Button(this).apply {
            text = "×"
            setOnClickListener { stopSelf() }
        }
        header.addView(heading, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(close)
        root.addView(header)

        timerLabel = text("SESSION  05:00:00", 13f, Color.rgb(255, 112, 190))
        root.addView(timerLabel)

        root.addView(toggleRow("Practice session tracker"))
        root.addView(toggleRow("Training notes"))
        root.addView(toggleRow("HUD checklist"))
        root.addView(toggleRow("Session reminders"))

        val status = text("Companion only • No game modification", 10f, Color.LTGRAY)
        root.addView(status)

        val params = WindowManager.LayoutParams(
            dp(270), WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(16)
            y = dp(120)
        }

        header.setOnTouchListener(object : View.OnTouchListener {
            var startX = 0
            var startY = 0
            var touchX = 0f
            var touchY = 0f
            override fun onTouch(v: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        startX = params.x; startY = params.y
                        touchX = event.rawX; touchY = event.rawY
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        params.x = startX + (event.rawX - touchX).toInt()
                        params.y = startY + (event.rawY - touchY).toInt()
                        windowManager.updateViewLayout(root, params)
                        return true
                    }
                }
                return false
            }
        })

        windowManager.addView(root, params)
        panel = root
    }

    private fun toggleRow(label: String): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        row.addView(text(label, 12f), LinearLayout.LayoutParams(0, -2, 1f))
        val toggle = Switch(this).apply {
            isChecked = false
            setOnCheckedChangeListener { _, checked ->
                // These switches control companion UI state only.
                contentDescription = if (checked) "$label enabled" else "$label disabled"
            }
        }
        row.addView(toggle)
        return row
    }

    private fun startSessionTimer() {
        if (running) return
        running = true
        timer = object : CountDownTimer(remainingMs, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                remainingMs = millisUntilFinished
                val total = millisUntilFinished / 1000
                val h = total / 3600
                val m = (total % 3600) / 60
                val s = total % 60
                timerLabel?.text = String.format("SESSION  %02d:%02d:%02d", h, m, s)
            }
            override fun onFinish() {
                timerLabel?.text = "SESSION EXPIRED"
                stopSelf()
            }
        }.start()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        timer?.cancel()
        panel?.let { try { windowManager.removeView(it) } catch (_: Exception) {} }
        panel = null
        running = false
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
