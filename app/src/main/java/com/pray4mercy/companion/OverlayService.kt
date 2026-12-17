package com.pray4mercy.companion

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class OverlayService : Service() {
    private lateinit var windowManager: WindowManager
    private var panel: LinearLayout? = null
    private var bubble: TextView? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (panel == null) showOverlay()
        return START_NOT_STICKY
    }

    private fun showOverlay() {
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        val type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.END; x = 24; y = 180 }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 14, 18, 14)
            setBackgroundColor(Color.rgb(29, 12, 48))
        }
        val header = TextView(this).apply {
            text = "PRAY4MERCY  •  HEY-DONT"
            textSize = 15f
            setTextColor(Color.rgb(220, 170, 255))
            setPadding(4, 4, 4, 12)
        }
        val hide = Button(this).apply { text = "Collapse"; setOnClickListener { container.visibility = View.GONE; bubble?.visibility = View.VISIBLE } }
        container.addView(header)
        listOf("Aim practice: training tips", "Sensitivity: save profile", "Recoil: practice routine", "HUD: layout notes", "Performance: device tips").forEach { label ->
            container.addView(TextView(this).apply {
                text = label
                textSize = 14f
                setTextColor(Color.WHITE)
                setPadding(4, 10, 4, 10)
            })
        }
        container.addView(hide)

        val mini = TextView(this).apply {
            text = "P4M"
            textSize = 14f
            setTextColor(Color.WHITE)
            setPadding(16, 12, 16, 12)
            setBackgroundColor(Color.rgb(112, 42, 180))
            visibility = View.GONE
            setOnClickListener { visibility = View.GONE; container.visibility = View.VISIBLE }
        }
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; addView(container); addView(mini) }
        bubble = mini
        panel = root
        root.setOnTouchListener(DragTouchListener(params))
        windowManager.addView(root, params)
    }

    private inner class DragTouchListener(private val params: WindowManager.LayoutParams) : View.OnTouchListener {
        private var downX = 0f
        private var downY = 0f
        private var startX = 0
        private var startY = 0
        override fun onTouch(view: View, event: MotionEvent): Boolean {
            when (event.action) {
                MotionEvent.ACTION_DOWN -> { downX = event.rawX; downY = event.rawY; startX = params.x; startY = params.y; return true }
                MotionEvent.ACTION_MOVE -> {
                    params.x = startX + (downX - event.rawX).toInt()
                    params.y = startY + (event.rawY - downY).toInt()
                    windowManager.updateViewLayout(panel, params)
                    return true
                }
            }
            return false
        }
    }

    override fun onDestroy() {
        panel?.let { windowManager.removeView(it) }
        panel = null
        super.onDestroy()
    }
}
