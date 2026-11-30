
package com.xzerd.mobilador

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.BatteryManager
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FloatingPanelService : Service() {

    private lateinit var windowManager: WindowManager
    private var panel: LinearLayout? = null
    private var layoutParams: WindowManager.LayoutParams? = null

    private val cyan = Color.rgb(0, 220, 255)
    private val dark = Color.rgb(12, 18, 32)
    private val blue = Color.rgb(25, 55, 80)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {
        if (!android.provider.Settings.canDrawOverlays(this)) {
            Toast.makeText(
                this,
                "Izin overlay belum diberikan",
                Toast.LENGTH_LONG
            ).show()
            stopSelf()
            return START_NOT_STICKY
        }

        if (panel == null) showPanel()

        return START_NOT_STICKY
    }

    private fun showPanel() {
        try {
            windowManager =
                getSystemService(WINDOW_SERVICE) as WindowManager

            val container = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(14, 12, 14, 12)
                background = GradientDrawable().apply {
                    setColor(dark)
                    cornerRadius = 24f
                    setStroke(2, cyan)
                }
            }

            val header = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            val title = TextView(this).apply {
                text = "XZERD HUD"
                textSize = 17f
                setTextColor(cyan)
                typeface = Typeface.DEFAULT_BOLD
                setPadding(5, 8, 12, 8)
            }

            val close = TextView(this).apply {
                text = "✕"
                textSize = 20f
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                setPadding(12, 8, 12, 8)
                setOnClickListener { stopSelf() }
            }

            header.addView(
                title,
                LinearLayout.LayoutParams(0, 48, 1f)
            )
            header.addView(close)

            container.addView(header)

            val status = TextView(this).apply {
                text = "● SYSTEM ONLINE"
                textSize = 11f
                setTextColor(cyan)
                setPadding(5, 5, 5, 10)
            }
            container.addView(status)

            val clock = TextView(this).apply {
                text = getCurrentTime()
                textSize = 22f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                setPadding(8, 8, 8, 8)
            }
            container.addView(clock)

            val battery = TextView(this).apply {
                text = "BATTERY: ${getBatteryLevel()}%"
                textSize = 11f
                setTextColor(Color.LTGRAY)
                gravity = Gravity.CENTER
                setPadding(5, 5, 5, 12)
            }
            container.addView(battery)

            addButton(container, "OPEN LAUNCHER") {
                val launchIntent =
                    packageManager.getLaunchIntentForPackage(packageName)

                if (launchIntent != null) {
                    launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(launchIntent)
                }
            }

            addButton(container, "KEYMAPPER EDITOR") {
                val editorIntent = Intent(
                    this,
                    KeymapperActivity::class.java
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

                startActivity(editorIntent)
            }

            addButton(container, "REFRESH INFO") {
                clock.text = getCurrentTime()
                battery.text = "BATTERY: ${getBatteryLevel()}%"
                Toast.makeText(
                    this,
                    "Informasi diperbarui",
                    Toast.LENGTH_SHORT
                ).show()
            }

            addButton(container, "CLOSE HUD") {
                stopSelf()
            }

            layoutParams = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                } else {
                    WindowManager.LayoutParams.TYPE_PHONE
                },
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.TOP or Gravity.END
                x = 20
                y = 120
            }

            enableDragging(header)

            windowManager.addView(container, layoutParams)
            panel = container

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "HUD gagal dibuka: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
            stopSelf()
        }
    }

    private fun enableDragging(view: TextView) {
        view.setOnTouchListener { _, event ->
            val params = layoutParams ?: return@setOnTouchListener false

            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    params.x = params.x
                    params.y = params.y
                    view.tag = floatArrayOf(
                        event.rawX,
                        event.rawY,
                        params.x.toFloat(),
                        params.y.toFloat()
                    )
                    true
                }

                MotionEvent.ACTION_MOVE -> {
                    val start = view.tag as? FloatArray
                        ?: return@setOnTouchListener false

                    params.x =
                        (start[2] - (event.rawX - start[0])).toInt()
                    params.y =
                        (start[3] + (event.rawY - start[1])).toInt()

                    try {
                        windowManager.updateViewLayout(panel, params)
                    } catch (_: Exception) {
                    }
                    true
                }

                MotionEvent.ACTION_UP -> true
                else -> false
            }
        }
    }

    private fun addButton(
        parent: LinearLayout,
        label: String,
        action: () -> Unit
    ) {
        val button = Button(this).apply {
            text = label
            textSize = 11f
            isAllCaps = false
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                setColor(blue)
                cornerRadius = 14f
                setStroke(1, cyan)
            }
            setOnClickListener { action() }
        }

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            46
        )
        params.setMargins(0, 5, 0, 5)
        parent.addView(button, params)
    }

    private fun getCurrentTime(): String {
        return SimpleDateFormat(
            "HH:mm:ss",
            Locale.getDefault()
        ).format(Date())
    }

    private fun getBatteryLevel(): Int {
        val manager = getSystemService(BATTERY_SERVICE) as BatteryManager
        return manager.getIntProperty(
            BatteryManager.BATTERY_PROPERTY_CAPACITY
        ).coerceIn(0, 100)
    }

    override fun onDestroy() {
        panel?.let {
            try {
                windowManager.removeView(it)
            } catch (_: Exception) {
            }
        }

        panel = null
        layoutParams = null
        super.onDestroy()
    }
}
