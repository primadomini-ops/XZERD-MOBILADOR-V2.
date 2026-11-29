
package com.xzerd.mobilador

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.MotionEvent
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import org.json.JSONArray
import org.json.JSONObject

class KeymapperActivity : Activity() {

    private lateinit var canvas: FrameLayout
    private lateinit var status: TextView

    private val controls = mutableListOf<Control>()

    private val prefs by lazy {
        getSharedPreferences("xzerd_keymapper", MODE_PRIVATE)
    }

    private data class Control(
        val label: String,
        var x: Int,
        var y: Int
    )

    private val red = Color.rgb(255, 30, 50)
    private val white = Color.WHITE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        createEditor()
    }

    private fun createEditor() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(10), dp(12), dp(10))
            setBackgroundColor(Color.rgb(8, 8, 13))
        }

        val title = TextView(this).apply {
            text = "XZERD KEYMAPPER"
            textSize = 23f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(red)
        }

        root.addView(title)

        status = TextView(this).apply {
            text = "Geser tombol untuk mengatur posisi"
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(white)
        }

        root.addView(status)

        canvas = FrameLayout(this).apply {
            background = rounded(Color.rgb(24, 24, 32))
            clipChildren = true
        }

        root.addView(
            canvas,
            LinearLayout.LayoutParams( -1, 0, 1f)
        )

        val menu = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        addMenuButton(menu, "ADD") { addControl() }
        addMenuButton(menu, "SAVE") { saveLayout() }
        addMenuButton(menu, "LOAD") { loadLayout(); renderControls() }
        addMenuButton(menu, "RESET") { resetLayout() }

        root.addView(menu)

        val back = Button(this).apply {
            text = "BACK TO XZERD"
            setOnClickListener { finish() }
        }

        root.addView(back)

        setContentView(root)

        canvas.post {
            loadLayout()
            if (controls.isEmpty()) resetLayout()
            else renderControls()
        }
    }

    private fun addMenuButton(
        parent: LinearLayout,
        label: String,
        action: () -> Unit
    ) {
        val button = Button(this).apply {
            text = label
            textSize = 10f
            setTextColor(white)
            setOnClickListener { action() }
        }

        parent.addView(
            button,
            LinearLayout.LayoutParams(0, dp(48), 1f)
        )
    }

    private fun addControl() {
        val input = EditText(this).apply {
            hint = "Nama tombol"
            setSingleLine()
        }

        AlertDialog.Builder(this)
            .setTitle("ADD BUTTON")
            .setView(input)
            .setNegativeButton("CANCEL", null)
            .setPositiveButton("ADD") { _, _ ->
                val name = input.text.toString()
                    .trim()
                    .uppercase()

                if (name.isNotEmpty()) {
                    controls.add(
                        Control(name, dp(20), dp(20))
                    )
                    renderControls()
                }
            }
            .show()
    }

    private fun resetLayout() {
        controls.clear()

        controls.add(Control("W", dp(70), dp(40)))
        controls.add(Control("A", dp(10), dp(100)))
        controls.add(Control("S", dp(70), dp(100)))
        controls.add(Control("D", dp(130), dp(100)))
        controls.add(Control("SPACE", dp(70), dp(170)))
        controls.add(Control("E", dp(220), dp(50)))
        controls.add(Control("R", dp(220), dp(110)))
        controls.add(Control("LMB", dp(300), dp(60)))
        controls.add(Control("RMB", dp(300), dp(130)))

        renderControls()
        status.text = "Layout awal dipulihkan"
    }

    private fun renderControls() {
        canvas.removeAllViews()

        controls.forEach { control ->
            val button = Button(this).apply {
                text = control.label
                textSize = 11f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(white)
                background = rounded(Color.rgb(160, 20, 40))
            }

            val params = FrameLayout.LayoutParams(
                dp(65),
                dp(50)
            )

            params.leftMargin = control.x
            params.topMargin = control.y

            canvas.addView(button, params)

            button.setOnTouchListener { view, event ->
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN -> {
                        view.tag = floatArrayOf(
                            event.rawX,
                            event.rawY,
                            control.x.toFloat(),
                            control.y.toFloat()
                        )
                        true
                    }

                    MotionEvent.ACTION_MOVE -> {
                        val start = view.tag as? FloatArray
                            ?: return@setOnTouchListener false

                        val maxX = (canvas.width - view.width)
                            .coerceAtLeast(0)

                        val maxY = (canvas.height - view.height)
                            .coerceAtLeast(0)

                        control.x = (
                            start[2] + event.rawX - start[0]
                        ).toInt().coerceIn(0, maxX)

                        control.y = (
                            start[3] + event.rawY - start[1]
                        ).toInt().coerceIn(0, maxY)

                        val updated =
                            view.layoutParams as FrameLayout.LayoutParams

                        updated.leftMargin = control.x
                        updated.topMargin = control.y
                        view.layoutParams = updated
                        true
                    }

                    MotionEvent.ACTION_UP -> {
                        status.text = "Posisi ${control.label} diperbarui"
                        true
                    }

                    else -> true
                }
            }

            button.setOnLongClickListener {
                AlertDialog.Builder(this)
                    .setTitle("HAPUS TOMBOL")
                    .setMessage("Hapus ${control.label}?")
                    .setNegativeButton("BATAL", null)
                    .setPositiveButton("HAPUS") { _, _ ->
                        controls.remove(control)
                        renderControls()
                    }
                    .show()
                true
            }
        }
    }

    private fun saveLayout() {
        try {
            val array = JSONArray()

            controls.forEach {
                val item = JSONObject()
                item.put("label", it.label)
                item.put("x", it.x)
                item.put("y", it.y)
                array.put(item)
            }

            prefs.edit()
                .putString("layout", array.toString())
                .apply()

            status.text = "Layout berhasil disimpan"
        } catch (_: Exception) {
            status.text = "Gagal menyimpan layout"
        }
    }

    private fun loadLayout() {
        controls.clear()

        val saved = prefs.getString("layout", null) ?: return

        try {
            val array = JSONArray(saved)

            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)

                controls.add(
                    Control(
                        item.getString("label"),
                        item.getInt("x"),
                        item.getInt("y")
                    )
                )
            }
        } catch (_: Exception) {
            controls.clear()
        }
    }

    private fun rounded(color: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(12).toFloat()
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
