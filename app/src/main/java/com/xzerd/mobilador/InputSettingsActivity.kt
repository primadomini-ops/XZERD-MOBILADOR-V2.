
package com.xzerd.mobilador

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.InputDevice
import android.view.MotionEvent
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class InputSettingsActivity : Activity() {

    private val bg = Color.rgb(10, 10, 15)
    private val panel = Color.rgb(24, 24, 34)
    private val red = Color.rgb(255, 45, 65)
    private val white = Color.WHITE
    private val muted = Color.rgb(160, 160, 175)

    private lateinit var list: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = bg
        window.navigationBarColor = bg

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 18, 18, 18)
            setBackgroundColor(bg)
        }

        val title = TextView(this).apply {
            text = "XZERD INPUT SETTINGS"
            textSize = 23f
            setTextColor(red)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(5, 12, 5, 12)
        }
        root.addView(title)

        val scroll = ScrollView(this)
        list = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        scroll.addView(list)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val refresh = Button(this).apply {
            text = "REFRESH DEVICES"
            setOnClickListener { scanDevices() }
        }
        root.addView(refresh)

        val back = Button(this).apply {
            text = "BACK TO XZERD"
            setOnClickListener { finish() }
        }
        root.addView(back)

        setContentView(root)
        scanDevices()
    }

    private fun scanDevices() {
        list.removeAllViews()

        val ids = InputDevice.getDeviceIds()
        var keyboardCount = 0
        var mouseCount = 0
        var otherCount = 0

        val devices = ids.mapNotNull {
            InputDevice.getDevice(it)
        }

        devices.forEach { device ->
            val isKeyboard =
                device.sources and InputDevice.SOURCE_KEYBOARD ==
                    InputDevice.SOURCE_KEYBOARD

            val isMouse =
                device.sources and InputDevice.SOURCE_MOUSE ==
                    InputDevice.SOURCE_MOUSE

            if (isKeyboard) keyboardCount++
            if (isMouse) mouseCount++
            if (!isKeyboard && !isMouse) otherCount++

            val type = when {
                isKeyboard && isMouse -> "KEYBOARD + MOUSE"
                isKeyboard -> "KEYBOARD"
                isMouse -> "MOUSE"
                else -> "OTHER INPUT DEVICE"
            }

            val details = """
                $type

                Name: ${device.name}
                ID: ${device.id}
                Descriptor: ${device.descriptor}
                Virtual: ${device.isVirtual}
                Keyboard type: ${device.keyboardType}
                Sources: ${device.sources}
            """.trimIndent()

            addInfoCard(details)
        }

        val summary = """
            CONNECTED INPUT SUMMARY

            Keyboard detected: $keyboardCount
            Mouse detected: $mouseCount
            Other devices: $otherCount
            Total devices: ${devices.size}

            Note:
            Detection depends on whether Android recognizes
            the connected device. A USB hub alone does not
            guarantee that every device will be supported.
        """.trimIndent()

        list.addView(
            TextView(this).apply {
                text = summary
                textSize = 13f
                setTextColor(white)
                setPadding(16, 16, 16, 16)
                background = rounded(panel)
            },
            matchWrap()
        )

        if (devices.isEmpty()) {
            addInfoCard("No input devices detected.")
        }
    }

    private fun addInfoCard(value: String) {
        val card = TextView(this).apply {
            text = value
            textSize = 12f
            setTextColor(white)
            setPadding(16, 16, 16, 16)
            background = rounded(panel)
        }

        val params = matchWrap()
        params.topMargin = 10
        list.addView(card, params)
    }

    private fun rounded(color: Int) =
        android.graphics.drawable.GradientDrawable().apply {
            setColor(color)
            cornerRadius = 18f
        }

    private fun matchWrap() =
        LinearLayout.LayoutParams(-1, -2)
}
