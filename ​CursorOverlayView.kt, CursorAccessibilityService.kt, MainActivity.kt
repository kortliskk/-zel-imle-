package com.example.ozelimlec

import android.accessibilityservice.AccessibilityService
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent

class CursorAccessibilityService : AccessibilityService() {

    private lateinit var windowManager: WindowManager
    private var cursorView: CursorOverlayView? = null
    private lateinit var params: WindowManager.LayoutParams
    private lateinit var prefs: SharedPreferences

    override fun onServiceConnected() {
        super.onServiceConnected()
        prefs = getSharedPreferences("CursorPrefs", MODE_PRIVATE)
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        cursorView = CursorOverlayView(this).apply {
            applyPreferences()
        }

        val sizePx = (prefs.getFloat("size", 64f) * 1.4f).toInt()
        params = WindowManager.LayoutParams(
            sizePx,
            sizePx,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 300
            y = 300
        }

        windowManager.addView(cursorView, params)
    }

    fun applyPreferences() {
        cursorView?.apply {
            val shapeName = prefs.getString("shape", "ARROW") ?: "ARROW"
            cursorShape = CursorOverlayView.CursorShape.valueOf(shapeName)
            cursorColor = prefs.getInt("color", Color.CYAN)
            borderColor = prefs.getInt("borderColor", Color.BLACK)
            cursorSize = prefs.getFloat("size", 64f)
            borderWidth = prefs.getFloat("borderWidth", 4f)
            cursorAlpha = prefs.getInt("alpha", 255)
            glowEnabled = prefs.getBoolean("glow", true)
            glowColor = cursorColor
            invalidate()
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Fare pozisyonu güncellendiğinde veya ayarlardan değişim olduğunda yenile
        applyPreferences()
    }

    fun updatePosition(x: Float, y: Float) {
        if (cursorView != null && ::params.isInitialized) {
            params.x = x.toInt()
            params.y = y.toInt()
            try {
                windowManager.updateViewLayout(cursorView, params)
            } catch (_: Exception) {}
        }
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        super.onDestroy()
        cursorView?.let { windowManager.removeView(it) }
    }
}
