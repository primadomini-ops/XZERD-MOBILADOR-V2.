
package com.xzerd.mobilador

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import java.util.Locale

class MainActivity : Activity() {

    private val bg = Color.rgb(10, 10, 15)
    private val panel = Color.rgb(24, 24, 34)
    private val red = Color.rgb(255, 45, 65)
    private val white = Color.WHITE
    private val muted = Color.rgb(160, 160, 175)
    private val green = Color.rgb(70, 230, 140)

    private lateinit var root: FrameLayout
    private lateinit var content: LinearLayout

    private val handler = Handler(Looper.getMainLooper())

    private var soundEnabled = true
    private var tone: ToneGenerator? = null

    private val prefs by lazy {
        getSharedPreferences("xzerd_settings", Context.MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        soundEnabled = prefs.getBoolean("intro_sound", true)

        window.statusBarColor = bg
        window.navigationBarColor = bg
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE

        root = FrameLayout(this).apply {
            setBackgroundColor(bg)
        }

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        root.addView(content, FrameLayout.LayoutParams(-1, -1))
        setContentView(root)

        showDashboard()
        showGamingIntro()
    }

    // ================= INTRO =================

    private fun showGamingIntro() {
        val overlay = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.rgb(5, 5, 10))
            alpha = 0f
        }

        val logo = TextView(this).apply {
            text = "X"
            textSize = 100f
            gravity = Gravity.CENTER
            setTextColor(red)
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
        }

        val title = TextView(this).apply {
            text = "XZERD"
            textSize = 36f
            gravity = Gravity.CENTER
            letterSpacing = 0.18f
            setTextColor(white)
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
        }

        val subtitle = TextView(this).apply {
            text = "MOBILADOR V2"
            textSize = 15f
            gravity = Gravity.CENTER
            letterSpacing = 0.25f
            setTextColor(red)
        }

        val status = TextView(this).apply {
            text = "SYSTEM INITIALIZING..."
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(muted)
        }

        val soundButton = TextView(this).apply {
            text = if (soundEnabled) "♫ SOUND ON" else "♫ SOUND OFF"
            textSize = 11f
            gravity = Gravity.CENTER
            setTextColor(white)
            setPadding(25, 15, 25, 15)
            background = rounded(Color.rgb(35, 35, 48), 30)

            setOnClickListener {
                soundEnabled = !soundEnabled
                prefs.edit().putBoolean("intro_sound", soundEnabled).apply()
                text = if (soundEnabled) "♫ SOUND ON" else "♫ SOUND OFF"
                if (soundEnabled) playStartupTone()
            }
        }

        val loading = View(this).apply {
            background = rounded(red, 10)
        }

        val track = FrameLayout(this).apply {
            background = rounded(Color.rgb(45, 45, 55), 10)
            addView(loading, FrameLayout.LayoutParams(0, 7))
        }

        overlay.addView(logo)
        overlay.addView(title)
        overlay.addView(subtitle)
        addSpace(overlay, 28)
        overlay.addView(status)

        val trackParams = LinearLayout.LayoutParams(220, 7)
        trackParams.topMargin = 22
        trackParams.bottomMargin = 25
        overlay.addView(track, trackParams)
        overlay.addView(soundButton)

        root.addView(overlay, FrameLayout.LayoutParams(-1, -1))

        val fade = ObjectAnimator.ofFloat(overlay, "alpha", 0f, 1f)
        val scaleX = ObjectAnimator.ofFloat(logo, "scaleX", 0.5f, 1f)
        val scaleY = ObjectAnimator.ofFloat(logo, "scaleY", 0.5f, 1f)

        AnimatorSet().apply {
            playTogether(fade, scaleX, scaleY)
            duration = 1000
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }

        ValueAnimator.ofInt(0, 220).apply {
            duration = 2200
            addUpdateListener {
                val params = loading.layoutParams
                params.width = it.animatedValue as Int
                loading.layoutParams = params
            }
            start()
        }

        if (soundEnabled) {
            handler.postDelayed({ playStartupTone() }, 400)
        }

        handler.postDelayed({
            status.text = "SYSTEM ONLINE"
            status.setTextColor(green)
        }, 2200)

        handler.postDelayed({
            ObjectAnimator.ofFloat(overlay, "alpha", 1f, 0f).apply {
                duration = 550
                addListener(object : AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: Animator) {
                        root.removeView(overlay)
                    }
                })
                start()
            }
        }, 3000)
    }

    private fun playStartupTone() {
        if (!soundEnabled) return

        try {
            tone?.release()
            tone = ToneGenerator(AudioManager.STREAM_MUSIC, 65)
            tone?.startTone(ToneGenerator.TONE_PROP_ACK, 180)
        } catch (_: Exception) {
        }
    }

    // ================= DASHBOARD =================

    private fun showDashboard() {
        content.removeAllViews()
        content.setPadding(22, 22, 22, 22)

        val scroll = ScrollView(this)
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        scroll.addView(page)
        content.addView(scroll, matchWrap())

        val header = TextView(this).apply {
            text = "XZERD"
            textSize = 34f
            setTextColor(red)
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            letterSpacing = 0.15f
        }
        page.addView(header)

        val subtitle = TextView(this).apply {
            text = "MOBILADOR V2 • GAMING CONTROL CENTER"
            textSize = 11f
            setTextColor(muted)
            letterSpacing = 0.08f
        }
        page.addView(subtitle)

        addSpace(page, 22)

        val status = TextView(this).apply {
            text = "● SYSTEM READY\n\n" +
                "DEVICE: ${android.os.Build.MODEL}\n" +
                "ANDROID: ${android.os.Build.VERSION.RELEASE}\n" +
                "STATUS: XZERD ONLINE"
            textSize = 13f
            setTextColor(white)
            setPadding(18, 18, 18, 18)
            background = rounded(panel, 18)
        }
        page.addView(status, matchWrap())

        addSpace(page, 20)
        addSectionTitle(page, "GAMING CENTER")

        addMenuButton(page, "MY GAME LIBRARY", "Game Library Pro") {
            showGameLibrary()
        }

        addMenuButton(page, "KEYMAPPER EDITOR", "Create and arrange visual controls") {
            try {
                startActivity(Intent(this, KeymapperActivity::class.java))
            } catch (_: Exception) {
                toast("Keymapper belum tersedia.")
            }
        }

        addMenuButton(page, "FLOATING GAMING HUD", "Open floating control panel") {
            openFloatingPanel()
        }

        addMenuButton(page, "PERFORMANCE CENTER", "Device information and settings") {
            showPerformance()
        }

        addMenuButton(page, "SENSITIVITY PROFILE", "Save your preferred profile") {
            showSensitivity()
        }

        addMenuButton(page, "INTRO SOUND SETTINGS", "Enable or mute startup sound") {
            showSoundSettings()
        }

        addSpace(page, 18)

        val footer = TextView(this).apply {
            text = "XZERD MOBILADOR V2 • BUILT FOR GAMERS"
            textSize = 10f
            setTextColor(muted)
            gravity = Gravity.CENTER
            setPadding(5, 18, 5, 18)
        }
        page.addView(footer)
    }

    // ================= GAME LIBRARY PRO =================

    private data class GameItem(
        val label: String,
        val packageName: String,
        val icon: Drawable
    )

    private fun getFavorites(): MutableSet<String> {
        return prefs.getStringSet("favorite_games", emptySet())
            ?.toMutableSet() ?: mutableSetOf()
    }

    private fun saveFavorites(favorites: Set<String>) {
        prefs.edit()
            .putStringSet("favorite_games", favorites.toSet())
            .apply()
    }

    private fun showGameLibrary() {
        content.removeAllViews()
        content.setPadding(20, 18, 20, 20)

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val scroll = ScrollView(this)
        scroll.addView(page)
        content.addView(scroll, matchWrap())

        addBackButton(page)

        val title = TextView(this).apply {
            text = "GAME LIBRARY"
            textSize = 25f
            setTextColor(white)
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
        }
        page.addView(title)

        val subtitle = TextView(this).apply {
            text = "YOUR INSTALLED APPLICATIONS"
            textSize = 10f
            letterSpacing = 0.12f
            setTextColor(muted)
        }
        page.addView(subtitle)

        addSpace(page, 15)

        val stats = TextView(this).apply {
            text = "SCANNING APPLICATIONS..."
            textSize = 13f
            setTextColor(green)
            setPadding(15, 14, 15, 14)
            background = rounded(panel, 12)
        }
        page.addView(stats, matchWrap())

        addSpace(page, 12)

        val search = EditText(this).apply {
            hint = "Search game or application..."
            setHintTextColor(muted)
            setTextColor(white)
            textSize = 14f
            setSingleLine(true)
            setPadding(15, 12, 15, 12)
            background = rounded(panel, 12)
        }
        page.addView(search, matchWrap())

        addSpace(page, 12)

        var favoritesOnly = false

        val filterRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val allButton = smallButton("ALL APPS")
        val favoriteButton = smallButton("★ FAVORITES")
        val refreshButton = smallButton("REFRESH")

        filterRow.addView(allButton, LinearLayout.LayoutParams(0, -2, 1f))
        filterRow.addView(favoriteButton, LinearLayout.LayoutParams(0, -2, 1f))
        filterRow.addView(refreshButton, LinearLayout.LayoutParams(0, -2, 1f))

        page.addView(filterRow)
        addSpace(page, 12)

        val list = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        page.addView(list, matchWrap())

        var allGames = loadInstalledGames()

        fun render(query: String) {
            list.removeAllViews()

            val favorites = getFavorites()

            val filtered = allGames.filter { game ->
                val matchesSearch =
                    game.label.contains(query, true) ||
                    game.packageName.contains(query, true)

                val matchesFavorite =
                    !favoritesOnly || favorites.contains(game.packageName)

                matchesSearch && matchesFavorite
            }

            stats.text =
                "DETECTED: ${allGames.size} APPS    •    " +
                "FAVORITES: ${favorites.size}"

            if (filtered.isEmpty()) {
                val empty = TextView(this).apply {
                    text = if (favoritesOnly) {
                        "No favorite apps yet.\nTap the star on a game to add it."
                    } else {
                        "No matching applications found."
                    }
                    textSize = 13f
                    setTextColor(muted)
                    gravity = Gravity.CENTER
                    setPadding(15, 30, 15, 30)
                }
                list.addView(empty)
                return
            }

            filtered.forEach { game ->
                val isFavorite = favorites.contains(game.packageName)

                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(12, 12, 12, 12)
                    background = rounded(panel, 15)
                    isClickable = true
                    isFocusable = true
                }

                val icon = ImageView(this).apply {
                    setImageDrawable(game.icon)
                    scaleType = ImageView.ScaleType.FIT_CENTER
                }

                card.addView(
                    icon,
                    LinearLayout.LayoutParams(52, 52)
                )

                val info = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(12, 0, 5, 0)
                }

                val name = TextView(this).apply {
                    text = game.label
                    textSize = 14f
                    setTextColor(white)
                    typeface = Typeface.DEFAULT_BOLD
                    maxLines = 1
                }

                val pkg = TextView(this).apply {
                    text = game.packageName
                    textSize = 9f
                    setTextColor(muted)
                    maxLines = 1
                }

                info.addView(name)
                info.addView(pkg)

                card.addView(
                    info,
                    LinearLayout.LayoutParams(0, -2, 1f)
                )

                val star = TextView(this).apply {
                    text = if (isFavorite) "★" else "☆"
                    textSize = 25f
                    gravity = Gravity.CENTER
                    setTextColor(if (isFavorite) Color.YELLOW else muted)
                    setPadding(8, 5, 8, 5)

                    setOnClickListener {
                        val updated = getFavorites()

                        if (updated.contains(game.packageName)) {
                            updated.remove(game.packageName)
                            toast("Removed from favorites.")
                        } else {
                            updated.add(game.packageName)
                            toast("Added to favorites.")
                        }

                        saveFavorites(updated)
                        render(search.text.toString())
                    }
                }

                card.addView(star)

                val play = smallButton("PLAY")
                play.setOnClickListener {
                    launchGame(game.packageName)
                }
                card.addView(play)

                card.setOnClickListener {
                    animateCard(card) {
                        launchGame(game.packageName)
                    }
                }

                val params = matchWrap()
                params.bottomMargin = 9
                list.addView(card, params)
            }
        }

        allButton.setOnClickListener {
            favoritesOnly = false
            render(search.text.toString())
        }

        favoriteButton.setOnClickListener {
            favoritesOnly = true
            render(search.text.toString())
        }

        refreshButton.setOnClickListener {
            allGames = loadInstalledGames()
            render(search.text.toString())
            toast("Application list refreshed.")
        }

        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?, start: Int, count: Int, after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?, start: Int, before: Int, count: Int
            ) {
                render(s?.toString().orEmpty())
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        render("")
    }

    private fun animateCard(card: View, action: () -> Unit) {
        AnimatorSet().apply {
            playTogether(
                ObjectAnimator.ofFloat(card, "scaleX", 1f, 0.96f, 1f),
                ObjectAnimator.ofFloat(card, "scaleY", 1f, 0.96f, 1f)
            )
            duration = 180
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    action()
                }
            })
            start()
        }
    }

    private fun loadInstalledGames(): List<GameItem> {
        val result = mutableListOf<GameItem>()

        try {
            val intent = Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_LAUNCHER)

            val apps = packageManager.queryIntentActivities(intent, 0)

            apps.forEach { item ->
                val pkg = item.activityInfo.packageName

                if (pkg != packageName) {
                    try {
                        result.add(
                            GameItem(
                                item.loadLabel(packageManager).toString(),
                                pkg,
                                item.loadIcon(packageManager)
                            )
                        )
                    } catch (_: Exception) {
                    }
                }
            }
        } catch (_: Exception) {
        }

        return result.distinctBy { it.packageName }
            .sortedBy { it.label.lowercase(Locale.getDefault()) }
    }

    private fun launchGame(pkg: String) {
        try {
            val launchIntent = packageManager.getLaunchIntentForPackage(pkg)

            if (launchIntent != null) {
                startActivity(launchIntent)
            } else {
                toast("App tidak dapat dibuka.")
            }
        } catch (_: Exception) {
            toast("Gagal membuka aplikasi.")
        }
    }

    // ================= FLOATING HUD =================

    private fun openFloatingPanel() {
        if (!Settings.canDrawOverlays(this)) {
            AlertDialog.Builder(this)
                .setTitle("Floating HUD Permission")
                .setMessage(
                    "Izinkan XZERD tampil di atas aplikasi lain " +
                        "agar panel mengambang dapat digunakan."
                )
                .setPositiveButton("OPEN SETTINGS") { _, _ ->
                    try {
                        startActivity(
                            Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                android.net.Uri.parse("package:$packageName")
                            )
                        )
                    } catch (_: Exception) {
                        toast("Pengaturan izin tidak tersedia.")
                    }
                }
                .setNegativeButton("CANCEL", null)
                .show()
            return
        }

        try {
            val serviceIntent = Intent().apply {
                setClassName(
                    packageName,
                    "com.xzerd.mobilador.FloatingPanelService"
                )
            }
            startService(serviceIntent)
            toast("Floating HUD requested.")
        } catch (_: Exception) {
            toast("Gagal menjalankan Floating HUD.")
        }
    }

    // ================= PERFORMANCE =================

    private fun showPerformance() {
        val runtime = Runtime.getRuntime()

        val usedMemory =
            (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024)

        val maxMemory = runtime.maxMemory() / (1024 * 1024)

        val battery = try {
            val intent = registerReceiver(
                null,
                android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            )

            val level = intent?.getIntExtra("level", -1) ?: -1
            val scale = intent?.getIntExtra("scale", 100) ?: 100

            if (level >= 0 && scale > 0) level * 100 / scale else -1
        } catch (_: Exception) {
            -1
        }

        val info = """
            DEVICE INFORMATION

            Model: ${android.os.Build.MODEL}
            Manufacturer: ${android.os.Build.MANUFACTURER}
            Android: ${android.os.Build.VERSION.RELEASE}
            SDK: ${android.os.Build.VERSION.SDK_INT}

            APP MEMORY
            Used: $usedMemory MB
            Maximum: $maxMemory MB

            BATTERY
            Level: ${if (battery >= 0) "$battery%" else "Unavailable"}

            XZERD STATUS
            Launcher: Active
            Root: Not required
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("PERFORMANCE CENTER")
            .setMessage(info)
            .setPositiveButton("BATTERY SETTINGS") { _, _ ->
                openSystemSettings(
                    Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS)
                )
            }
            .setNeutralButton("DISPLAY SETTINGS") { _, _ ->
                openSystemSettings(
                    Intent(Settings.ACTION_DISPLAY_SETTINGS)
                )
            }
            .setNegativeButton("CLOSE", null)
            .show()
    }

    // ================= SENSITIVITY =================

    private fun showSensitivity() {
        val options = arrayOf("25", "50", "75", "100")
        val current = prefs.getString("sensitivity", "75") ?: "75"
        val selected = options.indexOf(current).coerceAtLeast(0)

        AlertDialog.Builder(this)
            .setTitle("SENSITIVITY PROFILE")
            .setSingleChoiceItems(options, selected) { dialog, which ->
                val value = options[which]
                prefs.edit().putString("sensitivity", value).apply()
                toast("Profile saved: $value")
                dialog.dismiss()
            }
            .setNegativeButton("CLOSE", null)
            .show()
    }

    // ================= SOUND =================

    private fun showSoundSettings() {
        val options = arrayOf("Sound ON", "Sound OFF")
        val selected = if (soundEnabled) 0 else 1

        AlertDialog.Builder(this)
            .setTitle("INTRO SOUND")
            .setSingleChoiceItems(options, selected) { dialog, which ->
                soundEnabled = which == 0

                prefs.edit()
                    .putBoolean("intro_sound", soundEnabled)
                    .apply()

                if (soundEnabled) {
                    playStartupTone()
                    toast("Startup sound enabled.")
                } else {
                    toast("Startup sound muted.")
                }

                dialog.dismiss()
            }
            .setNegativeButton("CLOSE", null)
            .show()
    }

    // ================= UI HELPERS =================

    private fun addBackButton(parent: LinearLayout) {
        val button = smallButton("← BACK TO DASHBOARD")
        button.setOnClickListener { showDashboard() }
        parent.addView(button, matchWrap())
        addSpace(parent, 14)
    }

    private fun addSectionTitle(parent: LinearLayout, title: String) {
        val view = TextView(this).apply {
            text = title
            textSize = 19f
            setTextColor(white)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 8, 0, 15)
        }
        parent.addView(view)
    }

    private fun addMenuButton(
        parent: LinearLayout,
        title: String,
        description: String,
        action: () -> Unit
    ) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(17, 16, 17, 16)
            background = rounded(panel, 15)
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
        }

        val heading = TextView(this).apply {
            text = "▸  $title"
            textSize = 15f
            setTextColor(red)
            typeface = Typeface.DEFAULT_BOLD
        }

        val detail = TextView(this).apply {
            text = description
            textSize = 11f
            setTextColor(muted)
            setPadding(25, 7, 0, 0)
        }

        card.addView(heading)
        card.addView(detail)

        val params = matchWrap()
        params.bottomMargin = 11
        parent.addView(card, params)
    }

    private fun smallButton(label: String): Button {
        return Button(this).apply {
            text = label
            textSize = 10f
            isAllCaps = false
            setTextColor(white)
            background = rounded(red, 12)
            setPadding(10, 5, 10, 5)
        }
    }

    private fun rounded(color: Int, radius: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius.toFloat()
        }
    }

    private fun addSpace(parent: LinearLayout, height: Int) {
        parent.addView(
            View(this),
            LinearLayout.LayoutParams(1, height)
        )
    }

    private fun matchWrap(): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun openSystemSettings(intent: Intent) {
        try {
            startActivity(intent)
        } catch (_: Exception) {
            toast("Pengaturan tidak tersedia.")
        }
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)

        try {
            tone?.release()
            tone = null
        } catch (_: Exception) {
        }

        super.onDestroy()
    }
}
