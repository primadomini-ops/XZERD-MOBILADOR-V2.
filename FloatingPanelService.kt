
package com.xzerd.mobilador

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class FloatingPanelService : Service() {

    private lateinit var windowManager: WindowManager
    private var panelView: LinearLayout? = null
    private lateinit var windowParams: WindowManager.LayoutParams

    private val cyan = Color.rgb(0, 220, 255)
    private val dark = Color.rgb(10, 17, 31)
    private val card = Color.rgb(24, 36, 55)
    private val white = Color.WHITE

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        if (panelView == null) {
            showPanel()
        }

        return START_NOT_STICKY
    }

    private fun showPanel() {
        windowManager =
            getSystemService(WINDOW_SERVICE) as WindowManager

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(10), dp(12), dp(12))
            background = roundedBackground(dark, 18)
        }

        panelView = root

        // HEADER
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val title = TextView(this).apply {
            text = "XZERD  |  GAMING HUD"
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(cyan)
            gravity = Gravity.CENTER_VERTICAL
        }

        val close = TextView(this).apply {
            text = "  ✕  "
            textSize = 19f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(5), dp(8), dp(5))
            background = roundedBackground(
                Color.rgb(150, 35, 45),
                10
            )

            setOnClickListener {
                stopSelf()
            }
        }

        header.addView(
            title,
            LinearLayout.LayoutParams(0, dp(42), 1f)
        )

        header.addView(
            close,
            LinearLayout.LayoutParams(dp(48), dp(38))
        )

        root.addView(header)

        // DRAG PANEL USING HEADER
        header.setOnTouchListener(
            object : View.OnTouchListener {

                private var initialX = 0
                private var initialY = 0
                private var touchX = 0f
                private var touchY = 0f

                override fun onTouch(
                    view: View,
                    event: MotionEvent
                ): Boolean {

                    when (event.action) {

                        MotionEvent.ACTION_DOWN -> {
                            initialX = windowParams.x
                            initialY = windowParams.y
                            touchX = event.rawX
                            touchY = event.rawY
                            return true
                        }

                        MotionEvent.ACTION_MOVE -> {
                            windowParams.x =
                                initialX + (event.rawX - touchX).toInt()

                            windowParams.y =
                                initialY + (event.rawY - touchY).toInt()

                            try {
                                windowManager.updateViewLayout(
                                    root,
                                    windowParams
                                )
                            } catch (_: Exception) {
                            }

                            return true
                        }

                        MotionEvent.ACTION_UP -> {
                            return true
                        }
                    }

                    return false
                }
            }
        )

        // DEVICE INFORMATION
        val info = TextView(this).apply {
            text = "DEVICE INFORMATION"
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(cyan)
            setPadding(0, dp(12), 0, dp(5))
        }

        root.addView(info)

        val deviceInfo = TextView(this).apply {
            text = "${Build.MANUFACTURER} ${Build.MODEL}\n" +
                "Android ${Build.VERSION.RELEASE}"

            textSize = 12f
            setTextColor(white)
            setPadding(dp(10), dp(9), dp(10), dp(9))
            background = roundedBackground(card, 10)
        }

        root.addView(
            deviceInfo,
            LinearLayout.LayoutParams(-1, -2)
        )

        // MEMORY INFORMATION
        val runtime = Runtime.getRuntime()

        val usedMemory =
            (runtime.totalMemory() - runtime.freeMemory()) /
                (1024 * 1024)

        val memory = TextView(this).apply {
            text = "APP MEMORY: $usedMemory MB"
            textSize = 12f
            setTextColor(white)
            setPadding(0, dp(12), 0, dp(12))
        }

        root.addView(memory)

        // OPEN LAUNCHER BUTTON
        val launcherButton = createButton("OPEN XZERD LAUNCHER")

        launcherButton.setOnClickListener {
            val intent = Intent(
                this,
                MainActivity::class.java
            ).apply {
                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
                )
            }

            startActivity(intent)
        }

        root.addView(
            launcherButton,
            buttonParams()
        )

        // REFRESH BUTTON
        val refreshButton = createButton("REFRESH INFORMATION")

        refreshButton.setOnClickListener {
            val currentRuntime = Runtime.getRuntime()

            val currentMemory =
                (currentRuntime.totalMemory() -
                    currentRuntime.freeMemory()) /
                    (1024 * 1024)

            memory.text = "APP MEMORY: $currentMemory MB"

            Toast.makeText(
                this,
                "Informasi diperbarui",
                Toast.LENGTH_SHORT
            ).show()
        }

        root.addView(
            refreshButton,
            buttonParams()
        )

        // CLOSE BUTTON
        val closeButton = createButton("CLOSE PANEL")

        closeButton.setOnClickListener {
            stopSelf()
        }

        root.addView(
            closeButton,
            buttonParams()
        )

        // WINDOW SETTINGS
        val windowType =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                WindowManager.LayoutParams.TYPE_PHONE
            }

        windowParams = WindowManager.LayoutParams(
            dp(300),
            WindowManager.LayoutParams.WRAP_CONTENT,
            windowType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(15)
            y = dp(100)
        }

        try {
            windowManager.addView(root, windowParams)
        } catch (e: Exception) {
            panelView = null
            stopSelf()
            Toast.makeText(
                this,
                "Panel gagal dibuka. Periksa izin overlay.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun createButton(label: String): Button {
        return Button(this).apply {
            text = label
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
            background = roundedBackground(
                Color.rgb(0, 105, 150),
                10
            )
        }
    }

    private fun buttonParams(): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(
            -1,
            dp(45)
        ).apply {
            topMargin = dp(6)
        }
    }

    private fun roundedBackground(
        color: Int,
        radius: Int
    ): GradientDrawable {

        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun dp(value: Int): Int {
        return (
            value * resources.displayMetrics.density
        ).toInt()
    }

    override fun onDestroy() {
        super.onDestroy()

        try {
            panelView?.let {
                if (it.parent != null) {
                    windowManager.removeView(it)
                }
            }
        } catch (_: Exception) {
        }

        panelView = null
    }
}
