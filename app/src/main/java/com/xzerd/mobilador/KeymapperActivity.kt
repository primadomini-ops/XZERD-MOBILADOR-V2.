
package com.xzerd.mobilador

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.MotionEvent
import android.widget.*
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
        val id: Int,
        var label: String,
        var x: Int,
        var y: Int,
        var size: Int,
        var color: Int
    )

    private val bg = Color.rgb(7, 11, 22)
    private val cyan = Color.rgb(0, 220, 255)
    private val white = Color.WHITE

    private var nextId = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        createEditor()
    }

    private fun createEditor() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(10), dp(12), dp(10))
            setBackgroundColor(bg)
        }

        val title = TextView(this).apply {
            text = "XZERD KEYMAPPER PRO"
            textSize = 22f
            gravity = Gravity.CENTER
            setTextColor(cyan)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(4, 8, 4, 8)
        }

        root.addView(title)

        status = TextView(this).apply {
            text = "CONTROL EDITOR • READY"
            textSize = 11f
            gravity = Gravity.CENTER
            setTextColor(Color.LTGRAY)
            setPadding(4, 4, 4, 10)
        }

        root.addView(status)

        canvas = FrameLayout(this).apply {
            background = GradientDrawable().apply {
                setColor(Color.rgb(18, 27, 43))
                cornerRadius = dp(16).toFloat()
                setStroke(dp(1), cyan)
            }
            clipChildren = true
        }

        root.addView(
            canvas,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        val menu = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        addMenuButton(menu, "ADD") { addControl() }
        addMenuButton(menu, "SAVE") { saveLayout() }
        addMenuButton(menu, "LOAD") {
            loadLayout()
            renderControls()
        }
        addMenuButton(menu, "RESET") { confirmReset() }

        root.addView(menu)

        val back = Button(this).apply {
            text = "BACK TO XZERD"
            isAllCaps = false
            setOnClickListener { finish() }
        }

        root.addView(back)

        setContentView(root)

        canvas.post {
            loadLayout()
            if (controls.isEmpty()) {
                resetLayout()
            } else {
                renderControls()
            }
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
            isAllCaps = false
            setTextColor(white)
            background = createBackground(
                Color.rgb(24, 48, 68),
                cyan
            )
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
            .setTitle("ADD CONTROL")
            .setView(input)
            .setNegativeButton("CANCEL", null)
            .setPositiveButton("ADD") { _, _ ->
                val name = input.text.toString()
                    .trim()
                    .uppercase()

                if (name.isNotEmpty()) {
                    controls.add(
                        Control(
                            nextId++,
                            name,
                            dp(20),
                            dp(20),
                            65,
                            Color.rgb(20, 105, 145)
                        )
                    )
                    renderControls()
                    status.text = "$name ADDED"
                } else {
                    status.text = "Nama tombol tidak boleh kosong"
                }
            }
            .show()
    }

    private fun confirmReset() {
        AlertDialog.Builder(this)
            .setTitle("RESET LAYOUT")
            .setMessage("Pulihkan posisi tombol awal?")
            .setNegativeButton("CANCEL", null)
            .setPositiveButton("RESET") { _, _ ->
                resetLayout()
            }
            .show()
    }

    private fun resetLayout() {
        controls.clear()

        val defaults = listOf(
            Triple("W", 70, 40),
            Triple("A", 10, 100),
            Triple("S", 70, 100),
            Triple("D", 130, 100),
            Triple("SPACE", 70, 170),
            Triple("E", 220, 50),
            Triple("R", 220, 110),
            Triple("LMB", 300, 60),
            Triple("RMB", 300, 130)
        )

        defaults.forEach {
            controls.add(
                Control(
                    nextId++,
                    it.first,
                    dp(it.second),
                    dp(it.third),
                    65,
                    Color.rgb(20, 105, 145)
                )
            )
        }

        renderControls()
        status.text = "DEFAULT LAYOUT RESTORED"
    }

    private fun renderControls() {
        canvas.removeAllViews()

        controls.forEach { control ->
            val button = TextView(this).apply {
                text = control.label
                textSize = 11f
                gravity = Gravity.CENTER
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(white)
                background = createBackground(
                    control.color,
                    cyan
                )
            }

            val buttonSize = dp(control.size)

            val params = FrameLayout.LayoutParams(
                buttonSize,
                dp(48)
            ).apply {
                leftMargin = control.x
                topMargin = control.y
            }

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
                        status.text = "${control.label} POSITION UPDATED"
                        true
                    }

                    else -> true
                }
            }

            button.setOnLongClickListener {
                showControlOptions(control)
                true
            }
        }
    }

    private fun showControlOptions(control: Control) {
        val options = arrayOf(
            "EDIT NAME",
            "CHANGE SIZE",
            "CHANGE COLOR",
            "DELETE"
        )

        AlertDialog.Builder(this)
            .setTitle("CONTROL: ${control.label}")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> editName(control)
                    1 -> changeSize(control)
                    2 -> changeColor(control)
                    3 -> deleteControl(control)
                }
            }
            .show()
    }

    private fun editName(control: Control) {
        val input = EditText(this).apply {
            setText(control.label)
            setSingleLine()
        }

        AlertDialog.Builder(this)
            .setTitle("EDIT CONTROL")
            .setView(input)
            .setNegativeButton("CANCEL", null)
            .setPositiveButton("SAVE") { _, _ ->
                val name = input.text.toString()
                    .trim()
                    .uppercase()

                if (name.isNotEmpty()) {
                    control.label = name
                    renderControls()
                    status.text = "CONTROL UPDATED"
                }
            }
            .show()
    }

    private fun changeSize(control: Control) {
        val sizes = arrayOf(
            "SMALL",
            "MEDIUM",
            "LARGE"
        )

        AlertDialog.Builder(this)
            .setTitle("BUTTON SIZE")
            .setItems(sizes) { _, which ->
                control.size = when (which) {
                    0 -> 50
                    1 -> 65
                    else -> 80
                }

                renderControls()
                status.text = "BUTTON SIZE UPDATED"
            }
            .show()
    }

    private fun changeColor(control: Control) {
        val colors = intArrayOf(
            Color.rgb(20, 105, 145),
            Color.rgb(170, 25, 45),
            Color.rgb(35, 130, 75),
            Color.rgb(100, 60, 160)
        )

        val names = arrayOf(
            "CYAN",
            "RED",
            "GREEN",
            "PURPLE"
        )

        AlertDialog.Builder(this)
            .setTitle("BUTTON COLOR")
            .setItems(names) { _, which ->
                control.color = colors[which]
                renderControls()
                status.text = "BUTTON COLOR UPDATED"
            }
            .show()
    }

    private fun deleteControl(control: Control) {
        controls.remove(control)
        renderControls()
        status.text = "${control.label} DELETED"
    }

    private fun saveLayout() {
        try {
            val array = JSONArray()

            controls.forEach {
                val item = JSONObject()
                item.put("id", it.id)
                item.put("label", it.label)
                item.put("x", it.x)
                item.put("y", it.y)
                item.put("size", it.size)
                item.put("color", it.color)
                array.put(item)
            }

            prefs.edit()
                .putString("layout", array.toString())
                .putInt("next_id", nextId)
                .apply()

            status.text = "LAYOUT SAVED SUCCESSFULLY"

        } catch (_: Exception) {
            status.text = "SAVE FAILED"
        }
    }

    private fun loadLayout() {
        controls.clear()

        val saved = prefs.getString("layout", null)
            ?: return

        try {
            val array = JSONArray(saved)

            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)

                controls.add(
                    Control(
                        item.optInt("id", i + 1),
                        item.getString("label"),
                        item.getInt("x"),
                        item.getInt("y"),
                        item.optInt("size", 65),
                        item.optInt(
                            "color",
                            Color.rgb(20, 105, 145)
                        )
                    )
                )
            }

            nextId = prefs.getInt(
                "next_id",
                controls.size + 1
            )

            status.text = "LAYOUT LOADED"

        } catch (_: Exception) {
            controls.clear()
            status.text = "LAYOUT DATA INVALID"
        }
    }

    private fun createBackground(
        color: Int,
        borderColor: Int
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(12).toFloat()
            setStroke(dp(1), borderColor)
        }
    }

    private fun dp(value: Int): Int {
        return (
            value * resources.displayMetrics.density
        ).toInt()
    }
}
