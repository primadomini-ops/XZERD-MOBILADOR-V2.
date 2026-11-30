
package com.xzerd.mobilador

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {

    private val bg = Color.rgb(10, 14, 25)
    private val panel = Color.rgb(22, 30, 48)
    private val cyan = Color.rgb(0, 220, 255)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        showDashboard()
    }

    private fun showDashboard() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 24, 24, 24)
            setBackgroundColor(bg)
        }

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(8, 24, 8, 24)
        }

        val logo = TextView(this).apply {
            text = "X"
            textSize = 68f
            gravity = Gravity.CENTER
            setTextColor(cyan)
            typeface = Typeface.DEFAULT_BOLD
        }

        val title = TextView(this).apply {
            text = "XZERD MOBILADOR"
            textSize = 25f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        }

        val subtitle = TextView(this).apply {
            text = "V2  •  GAMING CONTROL CENTER"
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(cyan)
        }

        content.addView(logo)
        content.addView(title)
        content.addView(subtitle)
        addSpace(content, 28)

        addSection(content, "GAME CENTER")
        addButton(content, "MY GAME LIBRARY") {
            showGameLibrary()
        }
        addButton(content, "KEYMAPPER EDITOR") {
            openKeymapper()
        }

        addSpace(content, 16)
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

        addSpace(content, 20)

        val status = TextView(this).apply {
            text = "SYSTEM ONLINE  •  ANDROID ${android.os.Build.VERSION.RELEASE}"
            textSize = 11f
            gravity = Gravity.CENTER
            setTextColor(Color.LTGRAY)
        }
        content.addView(status)

        scroll.addView(content)
        root.addView(scroll)
        setContentView(root)
    }

    private fun showGameLibrary() {
        val games = packageManager.getInstalledApplications(0)
            .filter {
                packageManager.getLaunchIntentForPackage(it.packageName) != null &&
                it.packageName != packageName
            }
            .sortedBy { packageManager.getApplicationLabel(it).toString() }

        val root = createPage("MY GAME LIBRARY")

        if (games.isEmpty()) {
            addText(root, "Tidak ditemukan aplikasi yang bisa dibuka.")
        } else {
            games.forEach { app ->
                val name = packageManager.getApplicationLabel(app).toString()
                addButton(root, name) {
                    val launch = packageManager
                        .getLaunchIntentForPackage(app.packageName)
                    if (launch != null) startActivity(launch)
                }
            }
        }

        addButton(root, "BACK TO HOME") { showDashboard() }
        setContentView(root)
    }

    private fun openKeymapper() {
        try {
            startActivity(Intent(this, KeymapperActivity::class.java))
        } catch (e: Exception) {
            toast("Keymapper gagal dibuka: ${e.message}")
        }
    }

    private fun openFloatingPanel() {
        if (!Settings.canDrawOverlays(this)) {
            AlertDialog.Builder(this)
                .setTitle("IZIN FLOATING HUD")
                .setMessage(
                    "Izinkan XZERD tampil di atas aplikasi lain."
                )
                .setNegativeButton("BATAL", null)
                .setPositiveButton("BUKA PENGATURAN") { _, _ ->
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                    startActivity(intent)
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
            toast("Floating HUD dimulai.")
        } catch (e: Exception) {
            toast("HUD gagal: ${e.message}")
        }
    }

    private fun showPerformance() {
        val info = """
            DEVICE INFORMATION

            Device: ${android.os.Build.MODEL}
            Android: ${android.os.Build.VERSION.RELEASE}
            SDK: ${android.os.Build.VERSION.SDK_INT}

            XZERD menyediakan informasi perangkat
            dan akses ke pengaturan Android.

            Tidak menjamin peningkatan FPS atau
            perubahan suhu perangkat.
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("PERFORMANCE CENTER")
            .setMessage(info)
            .setPositiveButton("BATTERY SETTINGS") { _, _ ->
                startActivity(
                    Intent(
                        android.provider.Settings.ACTION_BATTERY_SAVER_SETTINGS
                    )
                )
            }
            .setNegativeButton("TUTUP", null)
            .show()
    }

    private fun showSensitivity() {
        val prefs = getSharedPreferences("xzerd_profile", MODE_PRIVATE)

        val input = EditText(this).apply {
            setText(prefs.getString("sensitivity", "Standard"))
            hint = "Contoh: Standard"
            setTextColor(Color.WHITE)
        }

        AlertDialog.Builder(this)
            .setTitle("SENSITIVITY PROFILE")
            .setMessage("Simpan nama profil sensitivitas pilihanmu.")
            .setView(input)
            .setPositiveButton("SAVE") { _, _ ->
                prefs.edit()
                    .putString("sensitivity", input.text.toString())
                    .apply()
                toast("Profil disimpan.")
            }
            .setNegativeButton("CANCEL", null)
            .show()
    }

    private fun createPage(title: String): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 24, 20, 24)
            setBackgroundColor(bg)
            addText(this, title, 24f, cyan)
        }
    }

    private fun addSection(parent: LinearLayout, text: String) {
        val label = TextView(this).apply {
            this.text = text
            textSize = 13f
            setTextColor(cyan)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(4, 12, 4, 8)
        }
        parent.addView(label)
    }

    private fun addText(
        parent: LinearLayout,
        text: String,
        size: Float = 15f,
        color: Int = Color.WHITE
    ) {
        val view = TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            setPadding(8, 12, 8, 12)
        }
        parent.addView(view)
    }

    private fun addButton(
        parent: LinearLayout,
        label: String,
        action: () -> Unit
    ) {
        val button = Button(this).apply {
            text = label
            textSize = 12f
            setTextColor(Color.WHITE)
            isAllCaps = false
            background = GradientDrawable().apply {
                setColor(panel)
                cornerRadius = 18f
                setStroke(2, cyan)
            }
            setOnClickListener { action() }
        }

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            58
        )
        params.setMargins(0, 7, 0, 7)
        parent.addView(button, params)
    }

    private fun addSpace(parent: LinearLayout, height: Int) {
        parent.addView(
            View(this),
            LinearLayout.LayoutParams(1, height)
        )
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
