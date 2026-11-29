
package com.xzerd.mobilador

import android.app.Activity
import android.app.ActivityManager
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.InputDevice
import android.view.View
import android.view.ViewGroup
import android.widget.*
import android.content.res.ColorStateList

data class GameEntry(
    val name: String,
    val packageName: String,
    val icon: android.graphics.drawable.Drawable
)

class MainActivity : Activity() {

    private val prefs by lazy {
        getSharedPreferences("xzerd_settings", MODE_PRIVATE)
    }

    private val selectedGames = linkedSetOf<String>()
    private lateinit var content: LinearLayout

    private val cyan = Color.rgb(0, 220, 255)
    private val dark = Color.rgb(10, 15, 27)
    private val card = Color.rgb(20, 29, 46)
    private val white = Color.WHITE
    private val muted = Color.rgb(165, 180, 200)

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestedOrientation =
            android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE

        window.statusBarColor = dark
        window.navigationBarColor = dark

        selectedGames.addAll(
            prefs.getStringSet("games", emptySet()) ?: emptySet()
        )

        createLayout()
        showLibrary()
    }

    private fun createLayout() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(dark)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(20), dp(12), dp(20), dp(12))
            setBackgroundColor(Color.rgb(15, 23, 40))
        }

        val title = TextView(this).apply {
            text = "XZERD"
            textSize = 25f
            setTextColor(cyan)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        val subtitle = TextView(this).apply {
            text = "  MOBILADOR V2  |  ULTIMATE GAMING LAUNCHER"
            textSize = 12f
            setTextColor(white)
        }

        header.addView(title)
        header.addView(subtitle)

        root.addView(
            header,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(65)
            )
        )

        val body = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val sidebar = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(12), dp(12), dp(12))
            setBackgroundColor(Color.rgb(13, 20, 34))
        }

        addNav(sidebar, "🎮  GAME LIBRARY") { showLibrary() }
        addNav(sidebar, "⌨  KEYBOARD & MOUSE") { showControls() }
        addNav(sidebar, "⚡  PERFORMANCE") { showPerformance() }
        addNav(sidebar, "◈  FLOATING PANEL") { openFloatingPanel() }

        body.addView(
            sidebar,
            LinearLayout.LayoutParams(dp(205), ViewGroup.LayoutParams.MATCH_PARENT)
        )

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(16), dp(18), dp(16))
        }

        body.addView(
            content,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
        )

        root.addView(
            body,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        setContentView(root)
    }

    private fun addNav(
        parent: LinearLayout,
        label: String,
        action: () -> Unit
    ) {
        val button = makeButton(label)
        button.textSize = 12f
        parent.addView(
            button,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(52)
            ).apply {
                bottomMargin = dp(9)
            }
        )
        button.setOnClickListener { action() }
    }

    private fun makeButton(label: String): Button {
        return Button(this).apply {
            text = label
            textSize = 13f
            isAllCaps = false
            setTextColor(white)
            background = GradientDrawable().apply {
                setColor(Color.rgb(27, 43, 64))
                cornerRadius = dp(12).toFloat()
                setStroke(dp(1), Color.rgb(0, 150, 190))
            }
        }
    }

    private fun addHeading(title: String, description: String) {
        content.removeAllViews()

        val heading = TextView(this).apply {
            text = title
            textSize = 23f
            setTextColor(cyan)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        val detail = TextView(this).apply {
            text = description
            textSize = 12f
            setTextColor(muted)
        }

        content.addView(heading)
        content.addView(detail)
    }

    private fun queryApps(): List<GameEntry> {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        return packageManager.queryIntentActivities(intent, 0)
            .mapNotNull { info ->
                val packageName = info.activityInfo.packageName

                if (packageName == packageNameForSelf()) {
                    null
                } else {
                    try {
                        GameEntry(
                            info.loadLabel(packageManager).toString(),
                            packageName,
                            info.loadIcon(packageManager)
                        )
                    } catch (_: Exception) {
                        null
                    }
                }
            }
            .distinctBy { it.packageName }
            .sortedBy { it.name.lowercase() }
    }

    private fun packageNameForSelf() = packageName

    private fun saveGames() {
        prefs.edit()
            .putStringSet("games", HashSet(selectedGames))
            .apply()
    }

    private fun showLibrary() {
        addHeading(
            "MY GAME LIBRARY",
            "Kelola aplikasi dan mulai game dari satu tempat."
        )

        val addButton = makeButton("+ TAMBAH GAME")
        addButton.setOnClickListener { showAddGameDialog() }

        content.addView(
            addButton,
            LinearLayout.LayoutParams(
                dp(190),
                dp(48)
            ).apply {
                topMargin = dp(14)
                bottomMargin = dp(12)
            }
        )

        val scroll = ScrollView(this)
        val list = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val available = queryApps()
        val games = available.filter {
            selectedGames.contains(it.packageName)
        }

        if (games.isEmpty()) {
            val empty = TextView(this).apply {
                text = "Belum ada game ditambahkan.\nTekan + TAMBAH GAME untuk memilih aplikasi."
                textSize = 15f
                setTextColor(muted)
                setPadding(dp(15), dp(25), dp(15), dp(25))
            }
            list.addView(empty)
        }

        games.forEach { game ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(12), dp(7), dp(12), dp(7))
                background = GradientDrawable().apply {
                    setColor(card)
                    cornerRadius = dp(13).toFloat()
                }
            }

            val icon = ImageView(this).apply {
                setImageDrawable(game.icon)
                scaleType = ImageView.ScaleType.FIT_CENTER
            }

            row.addView(
                icon,
                LinearLayout.LayoutParams(dp(42), dp(42))
            )

            val name = TextView(this).apply {
                text = game.name
                textSize = 15f
                setTextColor(white)
                setPadding(dp(12), 0, dp(8), 0)
            }

            row.addView(
                name,
                LinearLayout.LayoutParams(0, dp(48), 1f)
            )

            val play = makeButton("PLAY")
            play.backgroundTintList = ColorStateList.valueOf(
                Color.rgb(0, 125, 160)
            )
            play.setOnClickListener {
                launchGame(game.packageName)
            }

            row.addView(
                play,
                LinearLayout.LayoutParams(dp(90), dp(43))
            )

            row.setOnLongClickListener {
                AlertDialog.Builder(this)
                    .setTitle("Hapus ${game.name}?")
                    .setMessage("Game hanya dihapus dari daftar launcher, bukan dari HP.")
                    .setNegativeButton("BATAL", null)
                    .setPositiveButton("HAPUS") { _, _ ->
                        selectedGames.remove(game.packageName)
                        saveGames()
                        showLibrary()
                    }
                    .show()
                true
            }

            list.addView(
                row,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    dp(65)
                ).apply {
                    bottomMargin = dp(8)
                }
            )
        }

        scroll.addView(list)

        content.addView(
            scroll,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )
    }

    private fun showAddGameDialog() {
        val apps = queryApps().filter {
            !selectedGames.contains(it.packageName)
        }

        if (apps.isEmpty()) {
            Toast.makeText(
                this,
                "Tidak ada aplikasi lain untuk ditambahkan.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val labels = apps.map { it.name }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("Pilih aplikasi atau game")
            .setItems(labels) { _, index ->
                selectedGames.add(apps[index].packageName)
                saveGames()
                showLibrary()
            }
            .setNegativeButton("TUTUP", null)
            .show()
    }

    private fun launchGame(packageName: String) {
        val launchIntent =
            packageManager.getLaunchIntentForPackage(packageName)

        if (launchIntent == null) {
            Toast.makeText(
                this,
                "Aplikasi tidak dapat dibuka.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        try {
            startActivity(launchIntent)
        } catch (_: Exception) {
            Toast.makeText(
                this,
                "Gagal membuka aplikasi.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun showControls() {
        addHeading(
            "KEYBOARD & MOUSE",
            "Profil penggunaan perangkat eksternal."
        )

        val keyboardFound = InputDevice.getDeviceIds().any { id ->
            val device = InputDevice.getDevice(id)
            device != null &&
                device.sources and InputDevice.SOURCE_KEYBOARD ==
                InputDevice.SOURCE_KEYBOARD
        }

        val mouseFound = InputDevice.getDeviceIds().any { id ->
            val device = InputDevice.getDevice(id)
            device != null &&
                device.sources and InputDevice.SOURCE_MOUSE ==
                InputDevice.SOURCE_MOUSE
        }

        addInfoCard(
            "KEYBOARD",
            if (keyboardFound) "Perangkat keyboard terdeteksi"
            else "Keyboard belum terdeteksi"
        )

        addInfoCard(
            "MOUSE",
            if (mouseFound) "Perangkat mouse terdeteksi"
            else "Mouse belum terdeteksi"
        )

        val note = TextView(this).apply {
            text = "Mode: Keyboard + Mouse\n\n" +
                "Input perangkat fisik diteruskan oleh Android ke game. " +
                "Kontrol dalam game bergantung pada dukungan game tersebut. " +
                "Aplikasi ini tidak mengubah sistem anti-cheat dan tidak " +
                "menjamin pemetaan tombol universal."
            textSize = 14f
            setTextColor(white)
            setPadding(dp(14), dp(14), dp(14), dp(14))
        }

        content.addView(note)

        val label = TextView(this).apply {
            text = "PROFIL SENSITIVITAS: ${prefs.getInt("sensitivity", 50)}"
            textSize = 15f
            setTextColor(cyan)
            setPadding(0, dp(14), 0, dp(5))
        }

        content.addView(label)

        val seek = SeekBar(this).apply {
            max = 100
            progress = prefs.getInt("sensitivity", 50)
            progressTintList = ColorStateList.valueOf(cyan)
            thumbTintList = ColorStateList.valueOf(cyan)
            setOnSeekBarChangeListener(
                object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(
                        bar: SeekBar?,
                        value: Int,
                        fromUser: Boolean
                    ) {
                        label.text = "PROFIL SENSITIVITAS: $value"
                        if (fromUser) {
                            prefs.edit()
                                .putInt("sensitivity", value)
                                .apply()
                        }
                    }

                    override fun onStartTrackingTouch(bar: SeekBar?) {}
                    override fun onStopTrackingTouch(bar: SeekBar?) {}
                }
            )
        }

        content.addView(
            seek,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(50)
            )
        )

        val disclaimer = TextView(this).apply {
            text = "Penggeser ini menyimpan nilai profil XZERD. " +
                "Nilainya tidak mengubah sensitivitas internal game secara otomatis."
            textSize = 11f
            setTextColor(muted)
        }
        content.addView(disclaimer)
    }

    private fun addInfoCard(title: String, description: String) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(10), dp(14), dp(10))
            background = GradientDrawable().apply {
                setColor(card)
                cornerRadius = dp(12).toFloat()
            }
        }

        val heading = TextView(this).apply {
            text = title
            textSize = 13f
            setTextColor(cyan)
        }

        val detail = TextView(this).apply {
            text = description
            textSize = 14f
            setTextColor(white)
        }

        box.addView(heading)
        box.addView(detail)

        content.addView(
            box,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(65)
            ).apply {
                topMargin = dp(8)
            }
        )
    }

    private fun showPerformance() {
        addHeading(
            "PERFORMANCE CENTER",
            "Informasi memori dan pengaturan perangkat."
        )

        val manager = getSystemService(Context.ACTIVITY_SERVICE)
                as ActivityManager

        val memory = ActivityManager.MemoryInfo()
        manager.getMemoryInfo(memory)

        val availableMb = memory.availMem / (1024 * 1024)
        val totalMb = memory.totalMem / (1024 * 1024)

        addInfoCard(
            "MEMORI TERSEDIA",
            "$availableMb MB dari $totalMb MB"
        )

        addInfoCard(
            "ANDROID",
            "SDK ${android.os.Build.VERSION.SDK_INT}"
        )

        addInfoCard(
            "PERANGKAT",
            android.os.Build.MODEL
        )

        val settingsButton = makeButton("BUKA PENGATURAN APLIKASI")
        settingsButton.setOnClickListener {
            val intent = Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
        }

        content.addView(
            settingsButton,
            LinearLayout.LayoutParams(
                dp(260),
                dp(48)
            ).apply {
                topMargin = dp(15)
            }
        )

        val note = TextView(this).apply {
            text = "XZERD menampilkan informasi perangkat. " +
                "Aplikasi tidak dapat menjamin peningkatan FPS, " +
                "mengubah batas refresh rate, atau mendinginkan " +
                "perangkat secara paksa."
            textSize = 12f
            setTextColor(muted)
            setPadding(0, dp(12), 0, 0)
        }
        content.addView(note)
    }

    private fun openFloatingPanel() {
        if (!Settings.canDrawOverlays(this)) {
            AlertDialog.Builder(this)
                .setTitle("Izin Floating Panel")
                .setMessage(
                    "Izinkan XZERD tampil di atas aplikasi lain " +
                    "agar panel mengambang dapat digunakan."
                )
                .setNegativeButton("BATAL", null)
                .setPositiveButton("BUKA IZIN") { _, _ ->
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                    startActivity(intent)
                }
                .show()
            return
        }

        startService(
            Intent(this, FloatingPanelService::class.java)
        )

        Toast.makeText(
            this,
            "Floating Panel diaktifkan.",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun addInfoText(text: String) {
        val view = TextView(this).apply {
            this.text = text
            textSize = 14f
            setTextColor(white)
            setPadding(0, dp(10), 0, dp(10))
        }
        content.addView(view)
    }
}
