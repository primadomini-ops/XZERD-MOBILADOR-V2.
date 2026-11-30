
package com.xzerd.mobilador

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import org.json.JSONArray

class GamingProfileActivity : Activity() {

    private val prefs by lazy {
        getSharedPreferences("xzerd_gaming_profiles", MODE_PRIVATE)
    }

    private val bg = Color.rgb(10, 12, 20)
    private val card = Color.rgb(25, 30, 45)
    private val red = Color.rgb(255, 55, 75)
    private val green = Color.rgb(50, 225, 160)
    private val white = Color.WHITE
    private val muted = Color.rgb(165, 175, 195)

    private lateinit var list: LinearLayout
    private lateinit var activeLabel: TextView

    private var profiles = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        loadProfiles()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(18, 15, 18, 15)
        }

        val title = TextView(this).apply {
            text = "XZERD GAMING PROFILES"
            textSize = 24f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(red)
            gravity = Gravity.CENTER
            setPadding(5, 15, 5, 15)
        }

        root.addView(title)

        activeLabel = TextView(this).apply {
            textSize = 14f
            setTextColor(green)
            gravity = Gravity.CENTER
            setPadding(12, 16, 12, 16)
            background = rounded(card, 14)
        }

        root.addView(activeLabel)

        val createButton = makeButton("+ CREATE NEW PROFILE")
        root.addView(createButton)

        createButton.setOnClickListener {
            createProfile()
        }

        val scroll = ScrollView(this)
        list = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 10, 0, 10)
        }

        scroll.addView(list)
        root.addView(
            scroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        val back = makeButton("BACK")
        root.addView(back)

        back.setOnClickListener {
            finish()
        }

        setContentView(root)
        renderProfiles()
    }

    private fun loadProfiles() {
        val json = prefs.getString("profile_list", null)

        profiles = mutableListOf("Default")

        if (json != null) {
            try {
                val array = JSONArray(json)
                for (i in 0 until array.length()) {
                    val name = array.optString(i).trim()
                    if (name.isNotEmpty() && !profiles.contains(name)) {
                        profiles.add(name)
                    }
                }
            } catch (_: Exception) {
            }
        }

        saveProfiles()
    }

    private fun saveProfiles() {
        val array = JSONArray()
        profiles.forEach { array.put(it) }

        prefs.edit()
            .putString("profile_list", array.toString())
            .apply()
    }

    private fun activeProfile(): String {
        return prefs.getString("active_profile", "Default") ?: "Default"
    }

    private fun selectProfile(name: String) {
        prefs.edit()
            .putString("active_profile", name)
            .apply()

        renderProfiles()
        toast("Active profile: $name")
    }

    private fun createProfile() {
        val input = EditText(this).apply {
            hint = "Enter profile name"
            setTextColor(white)
            setHintTextColor(muted)
            setPadding(20, 15, 20, 15)
        }

        AlertDialog.Builder(this)
            .setTitle("CREATE PROFILE")
            .setView(input)
            .setPositiveButton("CREATE") { _, _ ->
                val name = input.text.toString().trim()

                when {
                    name.isEmpty() -> toast("Name cannot be empty.")
                    name.length > 24 -> toast("Maximum 24 characters.")
                    profiles.any { it.equals(name, true) } ->
                        toast("Profile already exists.")
                    else -> {
                        profiles.add(name)
                        saveProfiles()
                        selectProfile(name)
                    }
                }
            }
            .setNegativeButton("CANCEL", null)
            .show()
    }

    private fun renameProfile(oldName: String) {
        if (oldName == "Default") {
            toast("Default profile cannot be renamed.")
            return
        }

        val input = EditText(this).apply {
            setText(oldName)
            setTextColor(white)
            setPadding(20, 15, 20, 15)
        }

        AlertDialog.Builder(this)
            .setTitle("RENAME PROFILE")
            .setView(input)
            .setPositiveButton("SAVE") { _, _ ->
                val newName = input.text.toString().trim()

                when {
                    newName.isEmpty() ->
                        toast("Name cannot be empty.")
                    newName.length > 24 ->
                        toast("Maximum 24 characters.")
                    profiles.any {
                        it != oldName && it.equals(newName, true)
                    } -> toast("Name already exists.")
                    else -> {
                        val wasActive = activeProfile() == oldName
                        val index = profiles.indexOf(oldName)

                        if (index >= 0) {
                            profiles[index] = newName
                            saveProfiles()

                            if (wasActive) {
                                prefs.edit()
                                    .putString("active_profile", newName)
                                    .apply()
                            }

                            renderProfiles()
                            toast("Profile renamed.")
                        }
                    }
                }
            }
            .setNegativeButton("CANCEL", null)
            .show()
    }

    private fun deleteProfile(name: String) {
        if (name == "Default") {
            toast("Default profile cannot be deleted.")
            return
        }

        AlertDialog.Builder(this)
            .setTitle("DELETE PROFILE")
            .setMessage("Delete profile \"$name\"?")
            .setPositiveButton("DELETE") { _, _ ->
                profiles.remove(name)

                if (activeProfile() == name) {
                    prefs.edit()
                        .putString("active_profile", "Default")
                        .apply()
                }

                saveProfiles()
                renderProfiles()
                toast("Profile deleted.")
            }
            .setNegativeButton("CANCEL", null)
            .show()
    }

    private fun renderProfiles() {
        list.removeAllViews()

        val active = activeProfile()
        activeLabel.text = "● ACTIVE PROFILE: $active"

        profiles.forEach { name ->
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(15, 14, 15, 14)
                background = rounded(card, 14)
            }

            val heading = TextView(this).apply {
                text = if (name == active) "●  $name  (ACTIVE)" else "○  $name"
                textSize = 16f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(if (name == active) green else white)
            }

            item.addView(heading)

            val actions = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            val select = makeSmallButton("SELECT")
            val rename = makeSmallButton("RENAME")
            val delete = makeSmallButton("DELETE")

            select.setOnClickListener {
                selectProfile(name)
            }

            rename.setOnClickListener {
                renameProfile(name)
            }

            delete.setOnClickListener {
                deleteProfile(name)
            }

            actions.addView(select, weightParams())
            actions.addView(rename, weightParams())

            if (name != "Default") {
                actions.addView(delete, weightParams())
            }

            item.addView(actions)

            list.addView(
                item,
                LinearLayout.LayoutParams(-1, -2).apply {
                    bottomMargin = dp(10)
                }
            )
        }
    }

    private fun makeButton(label: String): Button {
        return Button(this).apply {
            text = label
            textSize = 13f
            isAllCaps = false
            setTextColor(white)
            background = rounded(red, 12)
            setPadding(10, 8, 10, 8)
        }
    }

    private fun makeSmallButton(label: String): Button {
        return Button(this).apply {
            text = label
            textSize = 9f
            isAllCaps = false
            setTextColor(white)
            background = rounded(Color.rgb(65, 65, 85), 9)
            setPadding(3, 3, 3, 3)
        }
    }

    private fun weightParams(): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(0, dp(45), 1f).apply {
            setMargins(dp(3), dp(10), dp(3), 0)
        }
    }

    private fun rounded(color: Int, radius: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
