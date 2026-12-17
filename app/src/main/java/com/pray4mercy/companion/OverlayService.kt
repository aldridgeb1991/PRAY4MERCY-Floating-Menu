package com.pray4mercy.companion

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class OverlayService : Service() {
    private lateinit var windowManager: WindowManager
    private var root: LinearLayout? = null
    private var bubble: TextView? = null
    private var panel: LinearLayout? = null
    private var content: LinearLayout? = null
    private var activeTab = "DASHBOARD"

    private val bg = Color.rgb(9, 13, 25)
    private val panelBg = Color.rgb(17, 25, 43)
    private val cardBg = Color.rgb(24, 39, 64)
    private val purple = Color.rgb(176, 91, 255)
    private val cyan = Color.rgb(35, 211, 245)
    private val white = Color.rgb(238, 244, 255)
    private val muted = Color.rgb(151, 169, 195)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (root == null) showOverlay()
        return START_NOT_STICKY
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun shape(color: Int, stroke: Int = 0): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(12).toFloat()
            if (stroke != 0) setStroke(dp(1), stroke)
        }

    private fun text(value: String, size: Float, color: Int, bold: Boolean = false): TextView =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
            gravity = Gravity.CENTER_VERTICAL
        }

    private fun sectionLabel(value: String) = text(value, 11f, cyan, true).apply {
        letterSpacing = 0.08f
        setPadding(0, dp(10), 0, dp(6))
    }

    private fun card(title: String, body: String): LinearLayout =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = shape(cardBg, Color.rgb(49, 75, 111))
            setPadding(dp(12), dp(10), dp(12), dp(10))
            addView(text(title, 13f, white, true))
            addView(text(body, 11f, muted).apply { setPadding(0, dp(5), 0, 0) })
        }

    private fun actionButton(label: String, onClick: () -> Unit) =
        Button(this).apply {
            text = label
            textSize = 11f
            isAllCaps = false
            setTextColor(white)
            background = shape(Color.rgb(43, 58, 91), purple)
            setPadding(dp(8), 0, dp(8), 0)
            setOnClickListener { onClick() }
        }

    private fun showOverlay() {
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        val params = WindowManager.LayoutParams(
            dp(350), WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = dp(12); y = dp(90)
        }

        val shell = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = shape(bg, purple)
            setPadding(dp(10), dp(9), dp(10), dp(10))
        }
        root = shell

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = shape(Color.rgb(23, 40, 72), cyan)
            setPadding(dp(10), dp(9), dp(8), dp(9))
        }
        val brand = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        brand.addView(text("PRAY4MERCY", 15f, white, true))
        brand.addView(text("[HEY-DONT]  •  COMPANION HUD", 9f, cyan, true))
        header.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(text("● READY", 10f, Color.rgb(70, 235, 176), true))
        val collapse = actionButton("—") {
            shell.visibility = View.GONE
            bubble?.visibility = View.VISIBLE
        }
        header.addView(collapse, LinearLayout.LayoutParams(dp(44), dp(38)))
        shell.addView(header)
        header.setOnTouchListener(DragTouchListener(params))

        val status = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = shape(panelBg)
            setPadding(dp(10), dp(8), dp(10), dp(8))
        }
        status.addView(text("CONTROL CENTER   /   PRACTICE HUB", 10f, white, true),
            LinearLayout.LayoutParams(0, -2, 1f))
        status.addView(text("LOCAL ONLY", 9f, muted, true))
        val statusParams = LinearLayout.LayoutParams(-1, -2)
        statusParams.topMargin = dp(8)
        shell.addView(status, statusParams)

        val tabsScroll = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
        val tabs = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf("DASHBOARD", "SENSITIVITY", "PRACTICE", "DEVICE").forEach { tab ->
            val button = actionButton(tab) { showTab(tab) }
            val lp = LinearLayout.LayoutParams(-2, dp(38))
            lp.setMargins(0, dp(8), dp(6), dp(4))
            tabs.addView(button, lp)
        }
        tabsScroll.addView(tabs)
        shell.addView(tabsScroll)

        val scroll = ScrollView(this).apply { isFillViewport = true }
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(2), dp(2), dp(2), dp(2))
        }
        scroll.addView(content)
        shell.addView(scroll, LinearLayout.LayoutParams(-1, dp(360)))
        showTab(activeTab)

        val mini = text("P4M", 13f, white, true).apply {
            gravity = Gravity.CENTER
            background = shape(Color.rgb(94, 38, 150), purple)
            setPadding(dp(15), dp(12), dp(15), dp(12))
            visibility = View.GONE
            setOnClickListener { visibility = View.GONE; shell.visibility = View.VISIBLE }
        }
        bubble = mini
        val holder = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(shell)
            addView(mini)
        }
        windowManager.addView(holder, params)
    }

    private fun showTab(tab: String) {
        activeTab = tab
        val target = content ?: return
        target.removeAllViews()
        when (tab) {
            "DASHBOARD" -> {
                target.addView(sectionLabel("OVERVIEW"))
                target.addView(card("WELCOME BACK, HEY-DONT", "Your gaming companion is ready. Choose a practice tool below."))
                target.addView(sectionLabel("QUICK TOOLS"))
                target.addView(card("AIM TRAINING", "Warm-up drills, tracking practice and accuracy notes."))
                target.addView(card("SENSITIVITY PROFILES", "Save your preferred camera and firing sensitivity values.").apply {
                    setOnClickListener { showTab("SENSITIVITY") }
                }, spaced())
                target.addView(card("RECOIL PRACTICE", "Use in-game training range drills to build consistent control."), spaced())
                target.addView(sectionLabel("SESSION STATUS"))
                target.addView(card("COMPANION STATUS", "Overlay active  •  Settings stored on this device"))
            }
            "SENSITIVITY" -> {
                target.addView(sectionLabel("SENSITIVITY LAB"))
                target.addView(card("PROFILE 01  •  BALANCED", "A starting-point profile label. Enter and test your own values in COD Mobile."))
                target.addView(card("PROFILE 02  •  FAST", "A faster-turning profile label for personal testing."), spaced())
                target.addView(card("PROFILE 03  •  PRECISION", "A slower profile label for steadier adjustments."), spaced())
                target.addView(sectionLabel("SETUP NOTES"))
                target.addView(card("TUNE IN GAME", "Change sensitivity only in the game's own settings, then test in the practice range."))
            }
            "PRACTICE" -> {
                target.addView(sectionLabel("TRAINING ROUTINES"))
                target.addView(card("01  •  TRACKING", "Follow moving targets smoothly for 3 minutes. Keep your movement controlled."))
                target.addView(card("02  •  FLICK CONTROL", "Practice short target-to-target transitions for 3 minutes."), spaced())
                target.addView(card("03  •  RECOIL CONTROL", "Practice short bursts on a wall target and review your pattern."), spaced())
                target.addView(card("04  •  MOVEMENT", "Combine strafing, aiming and repositioning in the training area."), spaced())
            }
            else -> {
                target.addView(sectionLabel("DEVICE TUNING"))
                target.addView(card("PERFORMANCE", "Close unused apps, keep your phone cool and use a stable network."))
                target.addView(card("DISPLAY", "Choose a comfortable refresh-rate and brightness setting."), spaced())
                target.addView(card("HUD LAYOUT", "Use the game's own HUD editor to move and resize controls."), spaced())
                target.addView(card("SAFETY", "This companion does not read game memory, alter game files, or automate gameplay."), spaced())
            }
        }
        target.addView(text("PRAY4MERCY  •  PLAY FAIR  •  PRACTICE SMART", 9f, muted).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(14), 0, dp(8))
        })
    }

    private fun spaced(): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) }

    private inner class DragTouchListener(private val params: WindowManager.LayoutParams) : View.OnTouchListener {
        private var downX = 0f
        private var downY = 0f
        private var startX = 0
        private var startY = 0
        override fun onTouch(view: View, event: MotionEvent): Boolean {
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.rawX; downY = event.rawY
                    startX = params.x; startY = params.y
                    return true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = startX + (downX - event.rawX).toInt()
                    params.y = startY + (event.rawY - downY).toInt()
                    root?.let { windowManager.updateViewLayout(it.parent as View, params) }
                    return true
                }
            }
            return false
        }
    }

    override fun onDestroy() {
        root?.parent?.let { (it as? android.view.View)?.let { view ->
            try { windowManager.removeView(view) } catch (_: Exception) {}
        } }
        root = null
        super.onDestroy()
    }
}