
package com.xzerd.mobilador

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.hardware.input.InputManager
import android.os.Bundle
import android.os.Build
import android.provider.Settings
import android.net.Uri
import android.view.Gravity
import android.view.InputDevice
import android.view.View
import android.widget.*
import android.content.Context

class MainActivity : Activity() {

    private val bg = Color.rgb(10, 15, 28)
    private val panel = Color.rgb(21, 29, 47)
    private val cyan = Color.rgb(0, 220, 255)
    private val white = Color.WHITE
    private val muted = Color.LTGRAY

    private lateinit var root: LinearLayout
    private lateinit var content: LinearLayout

    private val preferences by lazy {
        getSharedPreferences("xzerd_settings", Context.MODE_PRIVATE)
    }

    private data class Game(
        val name: String,
        val packageName: String
    )

    private val games = mutableListOf<Game>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        createInterface()
        showDashboard()
    }

    private fun createInterface() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(bg)
        }

        val sidebar = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.TOP
            setPadding(12, 20, 12, 12)
            setBackgroundColor(Color.rgb(15, 23, 39))
        }

        val logo = TextView(this).apply {
            text = "XZERD"
            textSize = 25f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(cyan)
            gravity = Gravity.CENTER
            setPadding(5, 10, 5, 25)
        }

        sidebar.addView(logo)

        addMenu(sidebar, "HOME") { showDashboard() }
        addMenu(sidebar, "MY GAMES") { showGames() }
        addMenu(sidebar, "CONTROLS") { showControls() }
        addMenu(sidebar, "BOOSTER") { showPerformance() }
        addMenu(sidebar, "FLOATING") { openFloatingPanel() }

        val scroll = ScrollView(this).apply {
            isFillViewport = true
        }

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 20, 18, 20)
        }

        scroll.addView(content)

        root.addView(
            sidebar,
            LinearLayout.LayoutParams(dp(145), -1)
        )

        root.addView(
            scroll,
            LinearLayout.LayoutParams(0, -1, 1f)
        )

        setContentView(root)
    }

    private fun addMenu(
        parent: LinearLayout,
        label: String,
        action: () -> Unit
    ) {
        val button = Button(this).apply {
            text = label
            textSize = 11f
            setTextColor(white)
            setBackgroundColor(Color.TRANSPARENT)
            setOnClickListener { action() }
        }

        parent.addView(
            button,
            LinearLayout.LayoutParams(-1, dp(55))
        )
    }

    private fun clearContent(title: String) {
        content.removeAllViews()

        val heading = TextView(this).apply {
            text = title
            textSize = 25f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(cyan)
            setPadding(0, 0, 0, 18)
        }

        content.addView(heading)
    }

    private fun addCard(title: String, description: String) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 14, 16, 14)
            setBackgroundColor(panel)
        }

        val heading = TextView(this).apply {
            text = title
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(cyan)
        }

        val detail = TextView(this).apply {
            text = description
            textSize = 13f
            setTextColor(muted)
            setPadding(0, 8, 0, 0)
        }

        card.addView(heading)
        card.addView(detail)

        val params = LinearLayout.LayoutParams(-1, -2)
        params.bottomMargin = dp(12)
        content.addView(card, params)
    }

    private fun addButton(label: String, action: () -> Unit) {
        val button = Button(this).apply {
            text = label
            setTextColor(white)
            setBackgroundColor(Color.rgb(0, 115, 160))
            setOnClickListener { action() }
        }

        val params = LinearLayout.LayoutParams(-1, dp(52))
        params.bottomMargin = dp(10)
        content.addView(button, params)
    }

    private fun showDashboard() {
        clearContent("XZERD MOBILADOR V2")

        addCard(
            "ULTIMATE GAMING LAUNCHER",
            "Launcher gaming Android dengan dukungan keyboard dan mouse."
        )

        addCard(
            "DEVICE",
            "${Build.MANUFACTURER} ${Build.MODEL}"
        )

        addCard(
            "ANDROID",
            "Android ${Build.VERSION.RELEASE} | SDK ${Build.VERSION.SDK_INT}"
        )

        addCard(
            "GAME LIBRARY",
            "${games.size} aplikasi tersimpan"
        )

        addButton("BUKA MY GAMES") {
            showGames()
        }

        addButton("PERIKSA KEYBOARD & MOUSE") {
            showControls()
        }

        addButton("FLOATING GAMING PANEL") {
            openFloatingPanel()
        }
    }

    private fun showGames() {
        clearContent("MY GAME LIBRARY")

        addButton("+ TAMBAHKAN GAME") {
            showAvailableApps()
        }

        if (games.isEmpty()) {
            addCard(
                "BELUM ADA GAME",
                "Tekan tombol tambah untuk memilih aplikasi."
            )
            return
        }

        games.forEach { game ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(14, 12, 14, 12)
                setBackgroundColor(panel)
            }

            val name = TextView(this).apply {
                text = game.name
                textSize = 17f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(white)
            }

            card.addView(name)

            val launch = Button(this).apply {
                text = "MAINkan / BUKA"
                setOnClickListener {
                    launchGame(game.packageName)
                }
            }

            val remove = Button(this).apply {
                text = "HAPUS DARI LIBRARY"
                setOnClickListener {
                    games.remove(game)
                    showGames()
                }
            }

            card.addView(launch)
            card.addView(remove)

            val params = LinearLayout.LayoutParams(-1, -2)
            params.bottomMargin = dp(12)
            content.addView(card, params)
        }
    }

    private fun showAvailableApps() {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val activities = packageManager
            .queryIntentActivities(intent, 0)
            .sortedBy {
                it.loadLabel(packageManager).toString()
            }

        if (activities.isEmpty()) {
            Toast.makeText(
                this,
                "Tidak ada aplikasi ditemukan.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val names = activities.map {
            it.loadLabel(packageManager).toString()
        }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("PILIH GAME / APLIKASI")
            .setItems(names) { _, index ->
                val info = activities[index]
                val packageName = info.activityInfo.packageName
                val name = info.loadLabel(packageManager).toString()

                if (games.none { it.packageName == packageName }) {
                    games.add(Game(name, packageName))
                    Toast.makeText(
                        this,
                        "$name ditambahkan.",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                showGames()
            }
            .setNegativeButton("BATAL", null)
            .show()
    }

    private fun launchGame(packageName: String) {
        val launchIntent =
            packageManager.getLaunchIntentForPackage(packageName)

        if (launchIntent != null) {
            startActivity(launchIntent)
        } else {
            Toast.makeText(
                this,
                "Aplikasi tidak dapat dibuka.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun showControls() {
        clearContent("KEYBOARD & MOUSE")

        var keyboardFound = false
        var mouseFound = false

        for (id in InputDevice.getDeviceIds()) {
            val device = InputDevice.getDevice(id) ?: continue

            if ((device.sources and InputDevice.SOURCE_KEYBOARD) ==
                InputDevice.SOURCE_KEYBOARD
            ) {
                keyboardFound = true
            }

            if ((device.sources and InputDevice.SOURCE_MOUSE) ==
                InputDevice.SOURCE_MOUSE
            ) {
                mouseFound = true
            }
        }

        addCard(
            "KEYBOARD",
            if (keyboardFound) "Perangkat keyboard terdeteksi."
            else "Keyboard belum terdeteksi."
        )

        addCard(
            "MOUSE",
            if (mouseFound) "Perangkat mouse terdeteksi."
            else "Mouse belum terdeteksi."
        )

        addCard(
            "INFORMASI",
            "Deteksi perangkat tidak berarti semua game mendukung kontrol keyboard dan mouse."
        )

        addButton("PERIKSA LAGI") {
            showControls()
        }
    }

    private fun showPerformance() {
        clearContent("GAMING BOOSTER")

        val runtime = Runtime.getRuntime()
        val maxMemory = runtime.maxMemory() / (1024 * 1024)
        val usedMemory =
            (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024)

        addCard(
            "MEMORY INFORMATION",
            "Memori aplikasi: $usedMemory MB\nBatas memori aplikasi: $maxMemory MB"
        )

        addCard(
            "DEVICE INFORMATION",
            "${Build.MODEL}\nAndroid ${Build.VERSION.RELEASE}"
        )

        addCard(
            "CATATAN",
            "Panel ini menampilkan informasi perangkat. " +
                "Aplikasi tidak dapat menjamin peningkatan FPS atau mengubah batas performa sistem."
        )

        addButton("BUKA PENGATURAN APLIKASI") {
            startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.parse("package:$packageName")
                }
            )
        }

        addButton("PENGATURAN NOTIFIKASI") {
            startActivity(
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                    putExtra(
                        Settings.EXTRA_APP_PACKAGE,
                        packageName
                    )
                }
            )
        }
    }

    private fun openFloatingPanel() {
        if (!Settings.canDrawOverlays(this)) {
            AlertDialog.Builder(this)
                .setTitle("IZIN FLOATING PANEL")
                .setMessage(
                    "Izinkan XZERD tampil di atas aplikasi lain " +
                        "agar panel mengambang dapat digunakan."
                )
                .setNegativeButton("BATAL", null)
                .setPositiveButton("BUKA IZIN") { _, _ ->
                    val permissionIntent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                    startActivity(permissionIntent)
                }
                .show()
            return
        }

        val panelIntent = Intent().setClassName(
            this,
            "$packageName.FloatingPanelService"
        )

        startService(panelIntent)

        Toast.makeText(
            this,
            "Floating Panel diaktifkan.",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
