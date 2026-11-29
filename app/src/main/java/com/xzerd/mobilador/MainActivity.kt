
package com.xzerd.mobilador

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
            setBackgroundColor(Color.rgb(12, 17, 30))
        }

        val title = TextView(this).apply {
            text = "XZERD MOBILADOR V2"
            textSize = 26f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "ULTIMATE GAMING LAUNCHER"
            textSize = 14f
            setTextColor(Color.CYAN)
            gravity = Gravity.CENTER
        }

        val button = Button(this).apply {
            text = "MY GAME LIBRARY"
            setOnClickListener {
                Toast.makeText(
                    this@MainActivity,
                    "Game Library siap dikembangkan",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        layout.addView(title)
        layout.addView(subtitle)

        layout.addView(button)

        setContentView(layout)
    }
}
