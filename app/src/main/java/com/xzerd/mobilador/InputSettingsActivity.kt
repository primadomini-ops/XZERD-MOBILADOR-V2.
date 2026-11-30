
package com.xzerd.mobilador

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.InputDevice
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class InputSettingsActivity : Activity() {

    private val bg = Color.rgb(10, 10, 15)
    private val panel = Color.rgb(24, 24, 34)
    private val red = Color.rgb(255, 45, 65)
    private val white = Color.WHITE

    private lateinit var deviceList: LinearLayout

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

        deviceList = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        scroll.addView(deviceList)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        val refresh = Button(this).apply {
            text = "REFRESH DEVICES"
            setOnClickListener {
                scanDevices()
            }
        }

        root.addView(refresh)

        val back = Button(this).apply {
            text = "BACK TO XZERD"
            setOnClickListener {
                finish()
            }
        }

        root.addView(back)

        setContentView(root)

        scanDevices()
    }

    private fun scanDevices() {
        deviceList.removeAllViews()

        val ids: IntArray = InputDevice.getDeviceIds()
        val devices = ArrayList<InputDevice>()

        for (id in ids) {
            val device = InputDevice.getDevice(id)

            if (device != null) {
                devices.add(device)
            }
        }

        var keyboardCount = 0
        var mouseCount = 0
        var otherCount = 0

        for (device in devices) {

            val keyboard =
                (device.sources and InputDevice.SOURCE_KEYBOARD) ==
                InputDevice.SOURCE_KEYBOARD

            val mouse =
                (device.sources and InputDevice.SOURCE_MOUSE) ==
                InputDevice.SOURCE_MOUSE

            if (keyboard) keyboardCount++
            if (mouse) mouseCount++

            if (!keyboard && !mouse) {
                otherCount++
            }

            val type = when {
                keyboard && mouse -> "KEYBOARD + MOUSE"
                keyboard -> "KEYBOARD"
                mouse -> "MOUSE"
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

            Detection depends on Android recognition.
        """.trimIndent()

        addInfoCard(summary)

        if (devices.size == 0) {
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

        val params = LinearLayout.LayoutParams(-1, -2)
        params.topMargin = 10

        deviceList.addView(card, params)
    }

    private fun rounded(color: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = 18f
        }
    }
}
