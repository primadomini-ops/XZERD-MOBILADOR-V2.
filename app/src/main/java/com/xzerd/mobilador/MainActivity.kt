
package com.xzerd.mobilador

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.net.Uri
import android.view.Gravity
import android.view.InputDevice
import android.view.View
import android.view.ViewGroup
import android.widget.*

class MainActivity : Activity() {

    private val bg = Color.rgb(7, 12, 25)
    private val cardColor = Color.rgb(20, 30, 48)
    private val cyan = Color.rgb(0, 210, 255)
    private val red = Color.rgb(255, 45, 75)
    private val white = Color.WHITE
    private val muted = Color.LTGRAY

    private lateinit var content: LinearLayout

    private val prefs by lazy {
        getSharedPreferences("xzerd_settings", Context.MODE_PRIVATE)
    }

    private val games = mutableListOf<String>()

    private var sensitivity = 50
    private var startupSoundEnabled = true
    private var toneGenerator: ToneGenerator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        loadSavedData()
        createInterface()
        showDashboard()
        showIntroAnimation()
    }

    // =====================================
    // GAMING INTRO
    // =====================================

    private fun showIntroAnimation() {

        val container = findViewById<FrameLayout>(
            android.R.id.content
        )

        val root = FrameLayout(this).apply {
            setBackgroundColor(Color.rgb(4, 7, 15))
            alpha = 1f
            isClickable = true
            isFocusable = true
        }

        val center = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }

        val logo = TextView(this).apply {
            text = "XZERD"
            textSize = 48f
            typeface = Typeface.create(
                "sans-serif-black",
                Typeface.BOLD
            )
            letterSpacing = 0.16f
            gravity = Gravity.CENTER
            setTextColor(white)
            alpha = 0f
            scaleX = 0.5f
            scaleY = 0.5f
        }

        val subtitle = TextView(this).apply {
            text = "MOBILADOR V2"
            textSize = 19f
            typeface = Typeface.DEFAULT_BOLD
            letterSpacing = 0.20f
            gravity = Gravity.CENTER
            setTextColor(cyan)
            alpha = 0f
        }

        val tagline = TextView(this).apply {
            text = "UNLEASH YOUR GAMING POWER"
            textSize = 11f
            gravity = Gravity.CENTER
            setTextColor(muted)
            alpha = 0f
        }

        val line = View(this).apply {
            background = GradientDrawable().apply {
                setColor(red)
                cornerRadius = dp(5).toFloat()
            }
            scaleX = 0f
        }

        center.addView(
            logo,
            LinearLayout.LayoutParams(-1, dp(75))
        )

        center.addView(
            subtitle,
            LinearLayout.LayoutParams(-1, dp(40))
        )

        center.addView(
            tagline,
            LinearLayout.LayoutParams(-1, dp(35))
        )

        center.addView(
            line,
            LinearLayout.LayoutParams(
                dp(210),
                dp(3)
            ).apply {
                gravity = Gravity.CENTER
                topMargin = dp(15)
            }
        )

        root.addView(
            center,
            FrameLayout.LayoutParams(
                -1,
                -2,
                Gravity.CENTER
            )
        )

        val loading = TextView(this).apply {
            text = "SYSTEM INITIALIZING..."
            textSize = 11f
            letterSpacing = 0.15f
            gravity = Gravity.CENTER
            setTextColor(Color.GRAY)
        }

        root.addView(
            loading,
            FrameLayout.LayoutParams(
                -1,
                dp(45),
                Gravity.BOTTOM
            ).apply {
                bottomMargin = dp(25)
            }
        )

        val soundButton = TextView(this).apply {
            text = if (startupSoundEnabled) {
                "SOUND: ON"
            } else {
                "SOUND: OFF"
            }

            textSize = 11f
            gravity = Gravity.CENTER
            setTextColor(cyan)
            setPadding(dp(12), dp(10), dp(12), dp(10))

            setOnClickListener {
                startupSoundEnabled = !startupSoundEnabled

                prefs.edit()
                    .putBoolean(
                        "startup_sound",
                        startupSoundEnabled
                    )
                    .apply()

                text = if (startupSoundEnabled) {
                    "SOUND: ON"
                } else {
                    "SOUND: OFF"
                }

                if (startupSoundEnabled) {
                    playStartupSound()
                }
            }
        }

        root.addView(
            soundButton,
            FrameLayout.LayoutParams(
                dp(120),
                dp(45),
                Gravity.TOP or Gravity.END
            ).apply {
                topMargin = dp(12)
                marginEnd = dp(12)
            }
        )

        container.addView(
            root,
            FrameLayout.LayoutParams(-1, -1)
        )

        if (startupSoundEnabled) {
            root.postDelayed({
                playStartupSound()
            }, 250)
        }

        logo.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(700)
            .start()

        subtitle.animate()
            .alpha(1f)
            .setStartDelay(350)
            .setDuration(600)
            .start()

        tagline.animate()
            .alpha(1f)
            .setStartDelay(650)
            .setDuration(500)
            .start()

        line.animate()
            .scaleX(1f)
            .setStartDelay(700)
            .setDuration(700)
            .start()

        root.postDelayed({

            root.animate()
                .alpha(0f)
                .setDuration(450)
                .withEndAction {
                    container.removeView(root)
                }
                .start()

        }, 2800)
    }

    private fun playStartupSound() {

        if (!startupSoundEnabled) return

        try {
            toneGenerator?.release()

            toneGenerator = ToneGenerator(
                AudioManager.STREAM_MUSIC,
                70
            )

            toneGenerator?.startTone(
                ToneGenerator.TONE_PROP_ACK,
                250
            )

        } catch (_: Exception) {
            toneGenerator = null
        }
    }

    // =====================================
    // LOAD AND SAVE
    // =====================================

    private fun loadSavedData() {

        games.clear()

        games.addAll(
            prefs.getStringSet(
                "saved_games",
                emptySet()
            ) ?: emptySet()
        )

        sensitivity = prefs.getInt(
            "sensitivity",
            50
        )

        startupSoundEnabled = prefs.getBoolean(
            "startup_sound",
            true
        )
    }

    private fun saveGames() {

        prefs.edit()
            .putStringSet(
                "saved_games",
                games.toSet()
            )
            .apply()
    }

    // =====================================
    // MAIN INTERFACE
    // =====================================

    private fun createInterface() {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(bg)
        }

        val sidebar = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.TOP
            setPadding(
                dp(10),
                dp(20),
                dp(10),
                dp(12)
            )
            setBackgroundColor(Color.rgb(9, 13, 24))
        }

        val logo = TextView(this).apply {
            text = "XZERD\nMOBILADOR"
            textSize = 19f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(cyan)
            setPadding(
                dp(4),
                dp(10),
                dp(4),
                dp(25)
            )
        }

        sidebar.addView(logo)

        addMenu(sidebar, "DASHBOARD") {
            showDashboard()
        }

        addMenu(sidebar, "MY GAMES") {
            showGames()
        }

        addMenu(sidebar, "CONTROLS") {
            showControls()
        }

        addMenu(sidebar, "BOOSTER") {
            showBooster()
        }

        addMenu(sidebar, "FLOATING") {
            openFloatingPanel()
        }

        val scroll = ScrollView(this).apply {
            isFillViewport = true
        }

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                dp(18),
                dp(20),
                dp(18),
                dp(20)
            )
        }

        scroll.addView(content)

        root.addView(
            sidebar,
            LinearLayout.LayoutParams(
                dp(145),
                -1
            )
        )

        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                0,
                -1,
                1f
            )
        )

        setContentView(root)
    }

    private fun addMenu(
        parent: LinearLayout,
        title: String,
        action: () -> Unit
    ) {

        val button = Button(this).apply {
            text = title
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
            setBackgroundColor(Color.TRANSPARENT)

            setOnClickListener {
                action()
            }
        }

        parent.addView(
            button,
            LinearLayout.LayoutParams(
                -1,
                dp(54)
            )
        )
    }

    private fun clearPage(
        title: String,
        subtitle: String = ""
    ) {

        content.removeAllViews()

        val heading = TextView(this).apply {
            text = title
            textSize = 25f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(cyan)
            setPadding(0, 0, 0, dp(8))
        }

        content.addView(heading)

        if (subtitle.isNotEmpty()) {

            val detail = TextView(this).apply {
                text = subtitle
                textSize = 13f
                setTextColor(muted)
                setPadding(0, 0, 0, dp(18))
            }

            content.addView(detail)
        }
    }

    private fun addCard(
        title: String,
        description: String
    ) {

        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                dp(16),
                dp(14),
                dp(16),
                dp(14)
            )

            background = GradientDrawable().apply {
                setColor(cardColor)
                cornerRadius = dp(12).toFloat()
                setStroke(dp(1), Color.rgb(35, 55, 78))
            }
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
            setPadding(0, dp(8), 0, 0)
        }

        box.addView(heading)
        box.addView(detail)

        val params = LinearLayout.LayoutParams(
            -1,
            -2
        )

        params.bottomMargin = dp(12)

        content.addView(box, params)
    }

    private fun addButton(
        title: String,
        action: () -> Unit
    ) {

        val button = Button(this).apply {
            text = title
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)

            background = GradientDrawable().apply {
                setColor(Color.rgb(150, 25, 48))
                cornerRadius = dp(9).toFloat()
            }

            setOnClickListener {
                action()
            }
        }

        val params = LinearLayout.LayoutParams(
            -1,
            dp(52)
        )

        params.bottomMargin = dp(10)

        content.addView(button, params)
    }

    // =====================================
    // DASHBOARD
    // =====================================

    private fun showDashboard() {

        clearPage(
            "XZERD MOBILADOR V2",
            "ULTIMATE GAMING COMMAND CENTER"
        )

        addCard(
            "GAMING MODE",
            "UNLEASH YOUR GAMING POWER"
        )

        addCard(
            "DEVICE",
            "${Build.MANUFACTURER} ${Build.MODEL}"
        )

        addCard(
            "ANDROID VERSION",
            "Android ${Build.VERSION.RELEASE} | SDK ${Build.VERSION.SDK_INT}"
        )

        addCard(
            "MY GAME LIBRARY",
            "${games.size} aplikasi tersimpan"
        )

        addCard(
            "CONTROL PROFILE",
            "Sensitivitas profil: $sensitivity"
        )

        addButton("OPEN GAME LIBRARY") {
            showGames()
        }

        addButton("OPEN KEYMAPPER EDITOR") {
            startActivity(
                Intent(this, KeymapperActivity::class.java)
            )
        }

        addButton("OPEN CONTROL CENTER") {
            showControls()
        }

        addButton("OPEN FLOATING HUD") {
            openFloatingPanel()
        }
    }

    // =====================================
    // GAME LIBRARY
    // =====================================

    private fun showGames() {

        clearPage(
            "GAME LIBRARY",
            "YOUR PERSONAL GAMING COLLECTION"
        )

        addButton("+ ADD GAME / APP") {
            showAvailableApps()
        }

        if (games.isEmpty()) {

            addCard(
                "LIBRARY EMPTY",
                "Tekan ADD GAME untuk menambahkan aplikasi."
            )

            return
        }

        games.toList().forEach { packageName ->

            val appName = try {

                val info = packageManager.getApplicationInfo(
                    packageName,
                    0
                )

                packageManager.getApplicationLabel(info).toString()

            } catch (_: Exception) {
                packageName
            }

            val box = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(
                    dp(14),
                    dp(12),
                    dp(14),
                    dp(12)
                )
                setBackgroundColor(cardColor)
            }

            val title = TextView(this).apply {
                text = appName
                textSize = 17f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(white)
            }

            box.addView(title)

            val launch = Button(this).apply {
                text = "PLAY / OPEN"
                setOnClickListener {
                    launchGame(packageName)
                }
            }

            val remove = Button(this).apply {
                text = "REMOVE FROM LIBRARY"

                setOnClickListener {
                    games.remove(packageName)
                    saveGames()
                    showGames()
                }
            }

            box.addView(launch)
            box.addView(remove)

            val params = LinearLayout.LayoutParams(
                -1,
                -2
            )

            params.bottomMargin = dp(12)

            content.addView(box, params)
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
            toast("Tidak ada aplikasi ditemukan.")
            return
        }

        val names = activities.map {
            it.loadLabel(packageManager).toString()
        }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("SELECT GAME / APP")
            .setItems(names) { _, index ->

                val packageName =
                    activities[index].activityInfo.packageName

                if (!games.contains(packageName)) {

                    games.add(packageName)
                    saveGames()

                    toast("Aplikasi berhasil ditambahkan.")

                } else {
                    toast("Aplikasi sudah ada.")
                }

                showGames()
            }
            .setNegativeButton("CANCEL", null)
            .show()
    }

    private fun launchGame(packageName: String) {

        try {

            val launchIntent =
                packageManager.getLaunchIntentForPackage(packageName)

            if (launchIntent == null) {

                toast("Aplikasi tidak dapat dibuka.")

            } else {

                startActivity(launchIntent)
            }

        } catch (_: Exception) {
            toast("Gagal membuka aplikasi.")
        }
    }

    // =====================================
    // CONTROL CENTER
    // =====================================

    private fun showControls() {

        clearPage(
            "CONTROL CENTER",
            "KEYBOARD AND MOUSE CONFIGURATION"
        )

        var keyboard = false
        var mouse = false

        for (id in InputDevice.getDeviceIds()) {

            val device = InputDevice.getDevice(id)
                ?: continue

            if (
                (device.sources and InputDevice.SOURCE_KEYBOARD)
                == InputDevice.SOURCE_KEYBOARD
            ) {
                keyboard = true
            }

            if (
                (device.sources and InputDevice.SOURCE_MOUSE)
                == InputDevice.SOURCE_MOUSE
            ) {
                mouse = true
            }
        }

        addCard(
            "KEYBOARD",
            if (keyboard) {
                "Keyboard terdeteksi."
            } else {
                "Keyboard belum terdeteksi."
            }
        )

        addCard(
            "MOUSE",
            if (mouse) {
                "Mouse terdeteksi."
            } else {
                "Mouse belum terdeteksi."
            }
        )

        addCard(
            "SENSITIVITY PROFILE",
            "Nilai profil tersimpan: $sensitivity"
        )

        val valueText = TextView(this).apply {
            text = "Sensitivitas profil: $sensitivity"
            textSize = 16f
            setTextColor(white)
            setPadding(0, dp(15), 0, dp(8))
        }

        content.addView(valueText)

        val seekBar = SeekBar(this).apply {
            max = 100
            progress = sensitivity
        }

        seekBar.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {

                override fun onProgressChanged(
                    seekBar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    sensitivity = progress

                    valueText.text =
                        "Sensitivitas profil: $sensitivity"
                }

                override fun onStartTrackingTouch(
                    seekBar: SeekBar?
                ) {}

                override fun onStopTrackingTouch(
                    seekBar: SeekBar?
                ) {
                    prefs.edit()
                        .putInt("sensitivity", sensitivity)
                        .apply()

                    toast("Profil sensitivitas disimpan.")
                }
            }
        )

        content.addView(seekBar)

        addButton("SAVE CONTROL PROFILE") {

            prefs.edit()
                .putInt("sensitivity", sensitivity)
                .apply()

            toast("Profil berhasil disimpan.")
        }

        addCard(
            "IMPORTANT",
            "Profil sensitivitas hanya menyimpan nilai di XZERD. Nilainya tidak otomatis mengubah sensitivitas di dalam game."
        )
    }

    // =====================================
    // GAMING BOOSTER
    // =====================================

    private fun showBooster() {

        clearPage(
            "GAMING BOOSTER",
            "DEVICE INFORMATION AND SYSTEM TOOLS"
        )

        val runtime = Runtime.getRuntime()

        val usedMemory = (
            runtime.totalMemory() - runtime.freeMemory()
        ) / (1024 * 1024)

        val maxMemory =
            runtime.maxMemory() / (1024 * 1024)

        addCard(
            "APP MEMORY",
            "Memori terpakai: $usedMemory MB\nBatas aplikasi: $maxMemory MB"
        )

        addCard(
            "DEVICE",
            "${Build.MANUFACTURER} ${Build.MODEL}"
        )

        addCard(
            "ANDROID",
            "Android ${Build.VERSION.RELEASE}"
        )

        addButton("OPEN APP SETTINGS") {

            startActivity(
                Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:$packageName")
                )
            )
        }

        addButton("OPEN DISPLAY SETTINGS") {

            startActivity(
                Intent(Settings.ACTION_DISPLAY_SETTINGS)
            )
        }

        addCard(
            "PERFORMANCE NOTE",
            "XZERD menyediakan informasi dan pintasan pengaturan. Aplikasi tidak menjamin kenaikan FPS, pengurangan suhu, atau perubahan batas sistem."
        )
    }

    // =====================================
    // FLOATING HUD
    // =====================================

    private fun openFloatingPanel() {

        if (!Settings.canDrawOverlays(this)) {

            AlertDialog.Builder(this)
                .setTitle("FLOATING PANEL PERMISSION")
                .setMessage(
                    "Izinkan XZERD tampil di atas aplikasi lain untuk menggunakan panel mengambang."
                )
                .setNegativeButton("CANCEL", null)
                .setPositiveButton("OPEN SETTINGS") { _, _ ->

                    val permissionIntent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )

                    startActivity(permissionIntent)
                }
                .show()

            return
        }

        try {

            val serviceIntent = Intent(
                this,
                FloatingPanelService::class.java
            )

            startService(serviceIntent)

            toast("Floating Panel dimulai.")

        } catch (_: Exception) {
            toast("Floating Panel gagal dimulai.")
        }
    }

    // =====================================
    // UTILITIES
    // =====================================

    private fun toast(message: String) {

        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun dp(value: Int): Int {

        return (
            value * resources.displayMetrics.density
        ).toInt()
    }

    override fun onDestroy() {
        toneGenerator?.release()
        toneGenerator = null
        super.onDestroy()
    }
}
