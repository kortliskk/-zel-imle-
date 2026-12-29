package com.example.ozelimlec

import android.content.Context
import android.graphics.*
import android.view.View

class CursorOverlayView(context: Context) : View(context) {

    enum class CursorShape {
        ARROW, CIRCLE, CROSSHAIR, DIAMOND, TRIANGLE, STAR, TARGET, RING
    }

    var cursorShape: CursorShape = CursorShape.ARROW
    var cursorColor: Int = Color.CYAN
    var borderColor: Int = Color.BLACK
    var cursorSize: Float = 64f
    var borderWidth: Float = 4f
    var cursorAlpha: Int = 255
    var glowEnabled: Boolean = true
    var glowColor: Int = Color.CYAN

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val path = Path()

    init {
        setLayerType(LAYER_TYPE_SOFTWARE, null)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        fillPaint.color = cursorColor
        fillPaint.alpha = cursorAlpha
        strokePaint.color = borderColor
        strokePaint.strokeWidth = borderWidth
        strokePaint.alpha = cursorAlpha

        if (glowEnabled) {
            fillPaint.setShadowLayer(16f, 0f, 0f, glowColor)
        } else {
            fillPaint.clearShadowLayer()
        }

        val s = cursorSize
        val cx = s / 2f
        val cy = s / 2f

        path.reset()

        when (cursorShape) {
            CursorShape.ARROW -> {
                path.moveTo(0f, 0f)
                path.lineTo(0f, s * 0.9f)
                path.lineTo(s * 0.25f, s * 0.65f)
                path.lineTo(s * 0.45f, s)
                path.lineTo(s * 0.6f, s * 0.92f)
                path.lineTo(s * 0.4f, s * 0.58f)
                path.lineTo(s * 0.72f, s * 0.58f)
                path.close()
                canvas.drawPath(path, fillPaint)
                canvas.drawPath(path, strokePaint)
            }
            CursorShape.CIRCLE -> {
                canvas.drawCircle(cx, cy, s * 0.35f, fillPaint)
                canvas.drawCircle(cx, cy, s * 0.35f, strokePaint)
            }
            CursorShape.RING -> {
                strokePaint.color = cursorColor
                strokePaint.strokeWidth = borderWidth + 4f
                canvas.drawCircle(cx, cy, s * 0.35f, strokePaint)
            }
            CursorShape.CROSSHAIR -> {
                val len = s * 0.45f
                strokePaint.color = cursorColor
                strokePaint.strokeWidth = borderWidth + 2f
                canvas.drawLine(cx - len, cy, cx + len, cy, strokePaint)
                canvas.drawLine(cx, cy - len, cx, cy + len, strokePaint)
                canvas.drawCircle(cx, cy, s * 0.08f, fillPaint)
            }
            CursorShape.TARGET -> {
                strokePaint.color = cursorColor
                canvas.drawCircle(cx, cy, s * 0.35f, strokePaint)
                canvas.drawLine(0f, cy, s, cy, strokePaint)
                canvas.drawLine(cx, 0f, cx, s, strokePaint)
                canvas.drawCircle(cx, cy, s * 0.08f, fillPaint)
            }
            CursorShape.DIAMOND -> {
                path.moveTo(cx, 0f)
                path.lineTo(s, cy)
                path.lineTo(cx, s)
                path.lineTo(0f, cy)
                path.close()
                canvas.drawPath(path, fillPaint)
                canvas.drawPath(path, strokePaint)
            }
            CursorShape.TRIANGLE -> {
                path.moveTo(0f, 0f)
                path.lineTo(s * 0.9f, s * 0.3f)
                path.lineTo(s * 0.3f, s * 0.9f)
                path.close()
                canvas.drawPath(path, fillPaint)
                canvas.drawPath(path, strokePaint)
            }
            CursorShape.STAR -> {
                val outerR = s * 0.45f
                val innerR = s * 0.2f
                for (i in 0 until 10) {
                    val r = if (i % 2 == 0) outerR else innerR
                    val angle = Math.toRadians((i * 36 - 90).toDouble())
                    val x = cx + (r * Math.cos(angle)).toFloat()
                    val y = cy + (r * Math.sin(angle)).toFloat()
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
                canvas.drawPath(path, fillPaint)
                canvas.drawPath(path, strokePaint)
            }
        }
    }
}
