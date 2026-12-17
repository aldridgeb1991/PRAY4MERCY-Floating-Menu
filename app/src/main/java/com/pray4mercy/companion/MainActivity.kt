package com.pray4mercy.companion

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 32)
            setBackgroundColor(Color.rgb(15, 8, 28))
        }
        val title = TextView(this).apply {
            text = "PRAY4MERCY\n[HEY-DONT]"
            textSize = 28f
            setTextColor(Color.rgb(205, 150, 255))
        }
        val info = TextView(this).apply {
            text = "\nPurple Neon Gaming Companion\n\nFloating practice tools and saved setup profiles. This companion does not interact with or modify COD Mobile."
            textSize = 16f
            setTextColor(Color.WHITE)
        }
        val start = Button(this).apply {
            text = "Enable floating companion"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                } else {
                    startService(Intent(this@MainActivity, OverlayService::class.java))
                }
            }
        }
        root.addView(title)
        root.addView(info)
        root.addView(start)
        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        if (Settings.canDrawOverlays(this)) {
            // User can start the floating companion from the launcher button.
        }
    }
}
