
package com.xzerd.mobilador

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class FloatingPanelService : Service() {

    private lateinit var windowManager: WindowManager
    private var floatingView: View? = null
    private var expanded = true
    private lateinit var body: LinearLayout

    private val red = Color.rgb(255, 35, 65)
    private val dark = Color.rgb(15, 17, 25)
    private val white = Color.WHITE

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(
                this,
                "Izinkan XZERD tampil di atas aplikasi lain",
                Toast.LENGTH_LONG
            ).show()
            stopSelf()
            return START_NOT_STICKY
        }

        if (floatingView == null) {
            showFloatingPanel()
        }

        return START_STICKY
    }

    private fun showFloatingPanel() {
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), dp(8), dp(10), dp(8))
            background = rounded(dark, 16, red)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(5), dp(5), dp(5), dp(5))
        }

        val title = TextView(this).apply {
            text = "XZERD  •  GAMING HUD"
            textSize = 12f
            setTextColor(red)
            typeface = Typeface.DEFAULT_BOLD
        }

        val collapse = TextView(this).apply {
            text = "−"
            textSize = 23f
            gravity = Gravity.CENTER
            setTextColor(white)
        }

        header.addView(
            title,
            LinearLayout.LayoutParams(0, dp(35), 1f)
        )

        header.addView(
            collapse,
            LinearLayout.LayoutParams(dp(35), dp(35))
        )

        root.addView(header)

        body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(5), 0, 0)
        }

        addHudButton(body, "OPEN XZERD LAUNCHER") {
            val intent = Intent(
                this,
                MainActivity::class.java
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
        }

        addHudButton(body, "KEYMAPPER EDITOR") {
            val intent = Intent(
                this,
                KeymapperActivity::class.java
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
        }

        addHudButton(body, "REFRESH INFORMATION") {
            Toast.makeText(
                this,
                "XZERD HUD aktif",
                Toast.LENGTH_SHORT
            ).show()
        }

        addHudButton(body, "CLOSE HUD") {
            stopSelf()
        }

        root.addView(body)

        collapse.setOnClickListener {
            expanded = !expanded
            body.visibility =
                if (expanded) View.VISIBLE else View.GONE
            collapse.text = if (expanded) "−" else "+"
        }

        header.setOnTouchListener(object : View.OnTouchListener {
            private var initialX = 0
            private var initialY = 0
            private var initialTouchX = 0f
            private var initialTouchY = 0f

            override fun onTouch(
                view: View,
                event: MotionEvent
            ): Boolean {
                val params = floatingView?.layoutParams
                    as? WindowManager.LayoutParams
                    ?: return false

                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        initialX = params.x
                        initialY = params.y
                        initialTouchX = event.rawX
                        initialTouchY = event.rawY
                        return true
                    }

                    MotionEvent.ACTION_MOVE -> {
                        params.x = initialX +
                            (event.rawX - initialTouchX).toInt()

                        params.y = initialY +
                            (event.rawY - initialTouchY).toInt()

                        windowManager.updateViewLayout(
                            floatingView,
                            params
                        )
                        return true
                    }
                }
                return false
            }
        })

        val windowType =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                WindowManager.LayoutParams.TYPE_PHONE
            }

        val params = WindowManager.LayoutParams(
            dp(245),
            WindowManager.LayoutParams.WRAP_CONTENT,
            windowType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = dp(12)
            y = dp(100)
        }

        floatingView = root

        try {
            windowManager.addView(root, params)
        } catch (e: Exception) {
            floatingView = null
            stopSelf()
        }
    }

    private fun addHudButton(
        parent: LinearLayout,
        label: String,
        action: () -> Unit
    ) {
        val button = TextView(this).apply {
            text = label
            textSize = 11f
            gravity = Gravity.CENTER
            setTextColor(white)
            typeface = Typeface.DEFAULT_BOLD
            background = rounded(
                Color.rgb(35, 37, 49),
                9,
                Color.rgb(75, 45, 55)
            )
            setPadding(dp(8), dp(10), dp(8), dp(10))
            setOnClickListener { action() }
        }

        parent.addView(
            button,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(42)
            ).apply {
                bottomMargin = dp(7)
            }
        )
    }

    private fun rounded(
        color: Int,
        radius: Int,
        stroke: Int
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            setStroke(dp(1), stroke)
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    override fun onDestroy() {
        super.onDestroy()

        floatingView?.let {
            try {
                windowManager.removeView(it)
            } catch (_: Exception) {
            }
        }

        floatingView = null
    }
}
