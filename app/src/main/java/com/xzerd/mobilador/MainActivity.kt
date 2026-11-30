
package com.xzerd.mobilador

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.*
import java.util.Locale

class MainActivity : Activity() {

    private val bg = Color.rgb(8, 12, 23)
    private val panel = Color.rgb(21, 30, 47)
    private val cyan = Color.rgb(0, 220, 255)
    private val white = Color.WHITE

    private lateinit var gameContainer: LinearLayout
    private lateinit var searchInput: EditText

    private data class Game(
        val name: String,
        val packageName: String,
        val icon: android.graphics.drawable.Drawable
    )

    private val games = mutableListOf<Game>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        showDashboard()
    }

    private fun showDashboard() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(20), dp(18), dp(20))
            setBackgroundColor(bg)
        }

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }

        val logo = TextView(this).apply {
            text = "X"
            textSize = 70f
            gravity = Gravity.CENTER
            setTextColor(cyan)
            typeface = Typeface.DEFAULT_BOLD
        }

        val title = TextView(this).apply {
            text = "XZERD MOBILADOR"
            textSize = 25f
            gravity = Gravity.CENTER
            setTextColor(white)
            typeface = Typeface.DEFAULT_BOLD
        }

        val subtitle = TextView(this).apply {
            text = "V2 • GAMING CONTROL CENTER"
            textSize = 11f
            gravity = Gravity.CENTER
            setTextColor(cyan)
        }

        content.addView(logo)
        content.addView(title)
        content.addView(subtitle)
        addSpace(content, 25)

        addSection(content, "GAME CENTER")

        addButton(content, "MY GAME LIBRARY") {
            showGameLibrary()
        }

        addButton(content, "KEYMAPPER EDITOR") {
            startActivity(
                Intent(this, KeymapperActivity::class.java)
            )
        }

        addSpace(content, 15)
        addSection(content, "GAMING TOOLS")

        addButton(content, "FLOATING GAMING HUD") {
            openFloatingPanel()
        }

        addButton(content, "PERFORMANCE CENTER") {
            showPerformance()
        }

        addButton(content, "SENSITIVITY PROFILE") {
            showSensitivity()
        }

        addSpace(content, 25)

        val footer = TextView(this).apply {
            text = "SYSTEM ONLINE • ANDROID ${android.os.Build.VERSION.RELEASE}"
            textSize = 10f
            gravity = Gravity.CENTER
            setTextColor(Color.LTGRAY)
        }

        content.addView(footer)
        scroll.addView(content)
        root.addView(scroll)
        setContentView(root)
    }

    private fun showGameLibrary() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(12))
            setBackgroundColor(bg)
        }

        val title = TextView(this).apply {
            text = "XZERD GAME LIBRARY"
            textSize = 23f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(cyan)
            gravity = Gravity.CENTER
            setPadding(5, 10, 5, 12)
        }

        root.addView(title)

        searchInput = EditText(this).apply {
            hint = "Search games and applications..."
            setSingleLine()
            textSize = 14f
            setTextColor(white)
            setHintTextColor(Color.LTGRAY)
            background = rounded(panel, cyan)
            setPadding(dp(12), dp(10), dp(12), dp(10))
        }

        root.addView(
            searchInput,
            LinearLayout.LayoutParams(-1, dp(52))
        )

        val refresh = Button(this).apply {
            text = "REFRESH GAME LIST"
            isAllCaps = false
            setOnClickListener { loadGames() }
        }

        root.addView(refresh)

        val scroll = ScrollView(this)
        gameContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(8), 0, dp(8))
        }

        scroll.addView(gameContainer)
        root.addView(
            scroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        val back = Button(this).apply {
            text = "BACK TO HOME"
            isAllCaps = false
            setOnClickListener { showDashboard() }
        }

        root.addView(back)
        setContentView(root)

        searchInput.addTextChangedListener(
            object : android.text.TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {}

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                    renderGames(s.toString())
                }

                override fun afterTextChanged(
                    s: android.text.Editable?
                ) {}
            }
        )

        loadGames()
    }

    private fun loadGames() {
        games.clear()

        val installed = packageManager.getInstalledApplications(
            android.content.pm.PackageManager.GET_META_DATA
        )

        installed.forEach { app ->
            if (app.packageName != packageName &&
                packageManager.getLaunchIntentForPackage(
                    app.packageName
                ) != null
            ) {
                try {
                    games.add(
                        Game(
                            packageManager.getApplicationLabel(app).toString(),
                            app.packageName,
                            packageManager.getApplicationIcon(app.packageName)
                        )
                    )
                } catch (_: Exception) {
                }
            }
        }

        games.sortBy { it.name.lowercase(Locale.getDefault()) }

        renderGames(searchInput.text.toString())
        toast("${games.size} aplikasi ditemukan")
    }

    private fun renderGames(query: String = "") {
        gameContainer.removeAllViews()

        val filtered = games.filter {
            it.name.contains(query, ignoreCase = true)
        }

        if (filtered.isEmpty()) {
            val empty = TextView(this).apply {
                text = "Tidak ada aplikasi ditemukan."
                textSize = 14f
                gravity = Gravity.CENTER
                setTextColor(Color.LTGRAY)
                setPadding(10, 35, 10, 35)
            }

            gameContainer.addView(empty)
            return
        }

        filtered.forEach { game ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(10), dp(9), dp(10), dp(9))
                background = rounded(panel, cyan)
            }

            val icon = ImageView(this).apply {
                setImageDrawable(game.icon)
                scaleType = ImageView.ScaleType.FIT_CENTER
            }

            card.addView(
                icon,
                LinearLayout.LayoutParams(dp(52), dp(52))
            )

            val info = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(10), 0, dp(5), 0)
            }

            val name = TextView(this).apply {
                text = game.name
                textSize = 14f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(white)
                maxLines = 2
            }

            val packageText = TextView(this).apply {
                text = game.packageName
                textSize = 9f
                setTextColor(Color.LTGRAY)
                maxLines = 1
            }

            info.addView(name)
            info.addView(packageText)

            card.addView(
                info,
                LinearLayout.LayoutParams(0, -2, 1f)
            )

            val play = Button(this).apply {
                text = "PLAY"
                textSize = 10f
                isAllCaps = false
                setOnClickListener {
                    val launch = packageManager
                        .getLaunchIntentForPackage(game.packageName)

                    if (launch != null) {
                        startActivity(launch)
                    } else {
                        toast("Aplikasi tidak dapat dibuka")
                    }
                }
            }

            card.addView(
                play,
                LinearLayout.LayoutParams(dp(65), dp(45))
            )

            val params = LinearLayout.LayoutParams(
                -1,
                -2
            )
            params.setMargins(0, dp(5), 0, dp(5))

            gameContainer.addView(card, params)
        }
    }

    private fun openFloatingPanel() {
        if (!Settings.canDrawOverlays(this)) {
            AlertDialog.Builder(this)
                .setTitle("FLOATING HUD PERMISSION")
                .setMessage("Izinkan XZERD tampil di atas aplikasi lain.")
                .setNegativeButton("CANCEL", null)
                .setPositiveButton("OPEN SETTINGS") { _, _ ->
                    startActivity(
                        Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:$packageName")
                        )
                    )
                }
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
            toast("Floating HUD dimulai")
        } catch (e: Exception) {
            toast("HUD gagal: ${e.message}")
        }
    }

    private fun showPerformance() {
        val info = """
            XZERD PERFORMANCE CENTER

            Device: ${android.os.Build.MODEL}
            Android: ${android.os.Build.VERSION.RELEASE}
            SDK: ${android.os.Build.VERSION.SDK_INT}

            Gunakan pengaturan baterai Android
            untuk mengatur penggunaan daya.

            XZERD tidak menjamin peningkatan FPS.
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("PERFORMANCE CENTER")
            .setMessage(info)
            .setPositiveButton("BATTERY SETTINGS") { _, _ ->
                startActivity(
                    Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS)
                )
            }
            .setNegativeButton("CLOSE", null)
            .show()
    }

    private fun showSensitivity() {
        val prefs = getSharedPreferences(
            "xzerd_profile",
            MODE_PRIVATE
        )

        val input = EditText(this).apply {
            setText(prefs.getString("sensitivity", "Standard"))
            setTextColor(white)
            hint = "Nama profil"
        }

        AlertDialog.Builder(this)
            .setTitle("SENSITIVITY PROFILE")
            .setMessage("Simpan nama profil sensitivitas.")
            .setView(input)
            .setPositiveButton("SAVE") { _, _ ->
                prefs.edit()
                    .putString(
                        "sensitivity",
                        input.text.toString()
                    )
                    .apply()

                toast("Profil disimpan")
            }
            .setNegativeButton("CANCEL", null)
            .show()
    }

    private fun addSection(
        parent: LinearLayout,
        label: String
    ) {
        val text = TextView(this).apply {
            this.text = label
            textSize = 13f
            setTextColor(cyan)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(4, 12, 4, 8)
        }

        parent.addView(text)
    }

    private fun addButton(
        parent: LinearLayout,
        label: String,
        action: () -> Unit
    ) {
        val button = Button(this).apply {
            text = label
            textSize = 12f
            isAllCaps = false
            setTextColor(white)
            background = rounded(panel, cyan)
            setOnClickListener { action() }
        }

        val params = LinearLayout.LayoutParams(-1, dp(55))
        params.setMargins(0, dp(5), 0, dp(5))
        parent.addView(button, params)
    }

    private fun addSpace(
        parent: LinearLayout,
        height: Int
    ) {
        parent.addView(
            View(this),
            LinearLayout.LayoutParams(1, dp(height))
        )
    }

    private fun rounded(
        color: Int,
        border: Int
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(15).toFloat()
            setStroke(dp(1), border)
        }
    }

    private fun dp(value: Int): Int {
        return (
            value * resources.displayMetrics.density
        ).toInt()
    }

    private fun toast(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }
}
