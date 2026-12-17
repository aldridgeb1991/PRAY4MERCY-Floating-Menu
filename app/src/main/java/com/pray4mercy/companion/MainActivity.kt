package com.pray4mercy.companion

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private val purple = Color.rgb(177, 91, 255)
    private val cyan = Color.rgb(35, 211, 245)
    private val white = Color.rgb(240, 245, 255)

    private fun panel(color: Int, stroke: Int = 0) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = 24f
        if (stroke != 0) setStroke(2, stroke)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 48, 28, 28)
            setBackgroundColor(Color.rgb(8, 12, 24))
        }
        val brand = TextView(this).apply {
            text = "PRAY4MERCY"
            textSize = 30f
            setTextColor(white)
            setTypeface(typeface, Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        val tag = TextView(this).apply {
            text = "[ HEY-DONT ]   •   COMPANION HUD"
            textSize = 12f
            setTextColor(cyan)
            gravity = Gravity.CENTER
            letterSpacing = 0.08f
        }
        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = panel(Color.rgb(18, 29, 51), purple)
            setPadding(20, 30, 20, 30)
            addView(brand)
            addView(tag)
            addView(TextView(this@MainActivity).apply {
                text = "CONTROL CENTER"
                textSize = 13f
                setTextColor(purple)
                gravity = Gravity.CENTER
                setPadding(0, 24, 0, 0)
            })
        }
        val description = TextView(this).apply {
            text = "\nYour purple-neon gaming companion. Open the floating HUD for practice routines, sensitivity notes, and device tips."
            textSize = 16f
            setTextColor(white)
            setPadding(4, 12, 4, 20)
        }
        val start = Button(this).apply {
            text = "LAUNCH FLOATING HUD"
            isAllCaps = false
            textSize = 16f
            setTextColor(white)
            background = panel(Color.rgb(93, 39, 151), purple)
            setPadding(12, 18, 12, 18)
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                } else {
                    startService(Intent(this@MainActivity, OverlayService::class.java))
                    finish()
                }
            }
        }
        val note = TextView(this).apply {
            text = "\nSTATUS  •  PRACTICE COMPANION\n\nThe HUD is a standalone helper. It does not read or change game data, automate gameplay, or provide cheats."
            textSize = 12f
            setTextColor(Color.rgb(151, 169, 195))
            background = panel(Color.rgb(17, 25, 43))
            setPadding(16, 16, 16, 16)
        }
        root.addView(hero)
        root.addView(description)
        root.addView(start, LinearLayout.LayoutParams(-1, -2))
        root.addView(note, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 22 })
        setContentView(root)
    }
}