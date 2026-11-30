
package com.xzerd.mobilador

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.Typeface
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.StatFs
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Locale

class SystemMonitorActivity : Activity() {

    private lateinit var container: LinearLayout
    private lateinit var batteryInfo: TextView
    private lateinit var memoryInfo: TextView
    private lateinit var storageInfo: TextView
    private lateinit var deviceInfo: TextView

    private val backgroundColor = Color.rgb(10, 14, 25)
    private val cardColor = Color.rgb(22, 30, 48)
    private val accentColor = Color.rgb(0, 220, 180)
    private val textColor = Color.WHITE
    private val mutedColor = Color.rgb(165, 180, 200)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(backgroundColor)
        }

        val header = TextView(this).apply {
            text = "XZERD  /  SYSTEM MONITOR"
            textSize = 21f
            setTextColor(accentColor)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(dp(16), dp(22), dp(16), dp(18))
        }

        root.addView(header)

        val scroll = ScrollView(this)
        container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(15), dp(5), dp(15), dp(20))
        }

        scroll.addView(container)
        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        batteryInfo = addMonitorCard("BATTERY STATUS")
        memoryInfo = addMonitorCard("SYSTEM RAM")
        storageInfo = addMonitorCard("INTERNAL STORAGE")
        deviceInfo = addMonitorCard("DEVICE INFORMATION")

        val refreshButton = Button(this).apply {
            text = "⟳  REFRESH SYSTEM DATA"
            textSize = 15f
            setTextColor(Color.BLACK)
            setBackgroundColor(accentColor)
            typeface = Typeface.DEFAULT_BOLD
            setOnClickListener {
                refreshMonitor()
            }
        }

        root.addView(
            refreshButton,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(55)
            ).apply {
                setMargins(dp(15), dp(5), dp(15), dp(12))
            }
        )

        setContentView(root)
        refreshMonitor()
    }

    private fun addMonitorCard(title: String): TextView {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(cardColor)
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }

        val heading = TextView(this).apply {
            text = title
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(accentColor)
        }

        val content = TextView(this).apply {
            text = "Loading..."
            textSize = 14f
            setTextColor(textColor)
            setPadding(0, dp(10), 0, 0)
        }

        card.addView(heading)
        card.addView(content)

        container.addView(
            card,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, dp(7), 0, dp(7))
            }
        )

        return content
    }

    private fun refreshMonitor() {
        refreshBattery()
        refreshMemory()
        refreshStorage()
        refreshDevice()
    }

    private fun refreshBattery() {
        val batteryIntent = registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )

        if (batteryIntent == null) {
            batteryInfo.text = "Battery information unavailable"
            return
        }

        val level = batteryIntent.getIntExtra(
            BatteryManager.EXTRA_LEVEL, -1
        )

        val scale = batteryIntent.getIntExtra(
            BatteryManager.EXTRA_SCALE, 100
        )

        val percent = if (level >= 0 && scale > 0) {
            level * 100 / scale
        } else {
            -1
        }

        val temperature = batteryIntent.getIntExtra(
            BatteryManager.EXTRA_TEMPERATURE, -1
        )

        val status = batteryIntent.getIntExtra(
            BatteryManager.EXTRA_STATUS, -1
        )

        val charging = when (status) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
            BatteryManager.BATTERY_STATUS_FULL -> "Full"
            else -> "Not charging"
        }

        val tempText = if (temperature >= 0) {
            String.format(
                Locale.US,
                "%.1f °C",
                temperature / 10f
            )
        } else {
            "Unavailable"
        }

        batteryInfo.text =
            "Battery level : ${if (percent >= 0) "$percent%" else "Unavailable"}\n" +
            "Battery temp  : $tempText\n" +
            "Power status  : $charging"
    }

    private fun refreshMemory() {
        val manager = getSystemService(
            Context.ACTIVITY_SERVICE
        ) as ActivityManager

        val memory = ActivityManager.MemoryInfo()
        manager.getMemoryInfo(memory)

        val total = memory.totalMem
        val available = memory.availMem
        val used = (total - available).coerceAtLeast(0)

        memoryInfo.text =
            "Total RAM     : ${formatBytes(total)}\n" +
            "Used RAM      : ${formatBytes(used)}\n" +
            "Available RAM : ${formatBytes(available)}\n" +
            "Low memory    : ${if (memory.lowMemory) "Yes" else "No"}"
    }

    private fun refreshStorage() {
        try {
            val path = Environment.getDataDirectory()
            val stat = StatFs(path.path)

            val total = stat.totalBytes
            val available = stat.availableBytes
            val used = (total - available).coerceAtLeast(0)

            storageInfo.text =
                "Total storage : ${formatBytes(total)}\n" +
                "Used storage  : ${formatBytes(used)}\n" +
                "Free storage  : ${formatBytes(available)}"
        } catch (e: Exception) {
            storageInfo.text = "Storage information unavailable"
        }
    }

    private fun refreshDevice() {
        deviceInfo.text =
            "Manufacturer : ${Build.MANUFACTURER}\n" +
            "Model        : ${Build.MODEL}\n" +
            "Android      : ${Build.VERSION.RELEASE}\n" +
            "SDK version  : ${Build.VERSION.SDK_INT}\n" +
            "Architecture : ${Build.SUPPORTED_ABIS.firstOrNull() ?: "Unknown"}"
    }

    private fun formatBytes(bytes: Long): String {
        val gb = bytes / (1024.0 * 1024.0 * 1024.0)
        val mb = bytes / (1024.0 * 1024.0)

        return if (gb >= 1) {
            String.format(Locale.US, "%.2f GB", gb)
        } else {
            String.format(Locale.US, "%.0f MB", mb)
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
