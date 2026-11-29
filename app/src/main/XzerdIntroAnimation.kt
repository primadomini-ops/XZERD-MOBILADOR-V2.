
package com.xzerd.mobilador

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView

object XzerdIntroAnimation {

    private val red = Color.rgb(255, 25, 45)
    private val white = Color.WHITE

    fun show(activity: Activity) {

        val container = activity.findViewById<ViewGroup>(
            android.R.id.content
        ) ?: return

        val root = FrameLayout(activity).apply {
            setBackgroundColor(Color.rgb(5, 5, 8))
            isClickable = true
            isFocusable = true
            alpha = 1f
        }

        val logo = TextView(activity).apply {
            text = "XZERD"
            textSize = 43f
            typeface = Typeface.create(
                "sans-serif-black",
                Typeface.BOLD
            )
            setTextColor(white)
            gravity = Gravity.CENTER
            letterSpacing = 0.12f
            alpha = 0f
            scaleX = 0.65f
            scaleY = 0.65f
            elevation = dp(activity, 8).toFloat()
        }

        val subtitle = TextView(activity).apply {
            text = "M O B I L A D O R   V 2"
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(red)
            gravity = Gravity.CENTER
            alpha = 0f
        }

        val tagline = TextView(activity).apply {
            text = "UNLEASH YOUR GAMING POWER"
            textSize = 10f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            alpha = 0f
        }

        val line = View(activity).apply {
            background = GradientDrawable().apply {
                setColor(red)
                cornerRadius = dp(activity, 5).toFloat()
            }
            scaleX = 0f
        }

        val center = FrameLayout(activity)

        center.addView(
            logo,
            FrameLayout.LayoutParams(
                -1,
                dp(activity, 65),
                Gravity.CENTER
            )
        )

        val subtitleParams = FrameLayout.LayoutParams(
            -1,
            dp(activity, 35),
            Gravity.CENTER
        ).apply {
            topMargin = dp(activity, 76)
        }

        center.addView(subtitle, subtitleParams)

        val taglineParams = FrameLayout.LayoutParams(
            -1,
            dp(activity, 30),
            Gravity.CENTER
        ).apply {
            topMargin = dp(activity, 120)
        }

        center.addView(tagline, taglineParams)

        val lineParams = FrameLayout.LayoutParams(
            dp(activity, 210),
            dp(activity, 3),
            Gravity.CENTER
        ).apply {
            topMargin = dp(activity, 165)
        }

        center.addView(line, lineParams)

        root.addView(
            center,
            FrameLayout.LayoutParams(
                -1,
                dp(activity, 260),
                Gravity.CENTER
            )
        )

        val footer = TextView(activity).apply {
            text = "INITIALIZING GAMING SYSTEM..."
            textSize = 9f
            setTextColor(Color.GRAY)
            gravity = Gravity.CENTER
            letterSpacing = 0.12f
        }

        val footerParams = FrameLayout.LayoutParams(
            -1,
            dp(activity, 40),
            Gravity.BOTTOM
        ).apply {
            bottomMargin = dp(activity, 35)
        }

        root.addView(footer, footerParams)

        container.addView(
            root,
            ViewGroup.LayoutParams(-1, -1)
        )

        logo.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(650)
            .start()

        subtitle.animate()
            .alpha(1f)
            .setStartDelay(350)
            .setDuration(550)
            .start()

        tagline.animate()
            .alpha(1f)
            .setStartDelay(650)
            .setDuration(500)
            .start()

        line.animate()
            .scaleX(1f)
            .setStartDelay(700)
            .setDuration(650)
            .start()

        root.postDelayed({
            root.animate()
                .alpha(0f)
                .setDuration(400)
                .withEndAction {
                    (root.parent as? ViewGroup)
                        ?.removeView(root)
                }
                .start()
        }, 2200)
    }

    private fun dp(
        activity: Activity,
        value: Int
    ): Int {
        return (
            value * activity.resources.displayMetrics.density
        ).toInt()
    }
}
