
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
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class FloatingPanelService : Service() {

    private lateinit var windowManager: WindowManager
    private var panel: LinearLayout? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(
                this,
                "Izin overlay belum diberikan",
                Toast.LENGTH_LONG
            ).show()
            stopSelf()
            return START_NOT_STICKY
        }

        if (panel == null) {
            showPanel()
        }

        return START_NOT_STICKY
    }

    private fun showPanel() {
        try {
            windowManager =
                getSystemService(WINDOW_SERVICE) as WindowManager

            val container = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(18, 14, 18, 14)

                background = GradientDrawable().apply {
                    setColor(Color.rgb(20, 24, 35))
                    cornerRadius = 22f
                    setStroke(2, Color.rgb(0, 190, 255))
                }
            }

            val title = TextView(this).apply {
                text = "XZERD GAMING HUD"
                textSize = 16f
                setTextColor(Color.CYAN)
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
                setPadding(8, 8, 8, 14)
            }

            container.addView(title)

            addButton(container, "OPEN LAUNCHER") {
                val launchIntent =
                    packageManager.getLaunchIntentForPackage(packageName)

                launchIntent?.addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK
                )

                if (launchIntent != null) {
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
                Toast.makeText(
                    this,
                    "Panel diperbarui",
                    Toast.LENGTH_SHORT
                ).show()
            }

            addButton(container, "CLOSE HUD") {
                stopSelf()
            }

            val params = WindowManager.LayoutParams(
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

            windowManager.addView(container, params)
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

    private fun addButton(
        parent: LinearLayout,
        label: String,
        action: () -> Unit
    ) {
        val button = Button(this).apply {
            text = label
            textSize = 11f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(35, 65, 90))
            setOnClickListener {
                action()
            }
        }

        parent.addView(
            button,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                48
            )
        )
    }

    override fun onDestroy() {
        panel?.let {
            try {
                windowManager.removeView(it)
            } catch (_: Exception) {
            }
        }

        panel = null
        super.onDestroy()
    }
}
