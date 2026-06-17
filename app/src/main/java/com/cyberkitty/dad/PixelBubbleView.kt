package com.cyberkitty.dad

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View

class PixelBubbleView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#F8BBD0")
    }

    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 4f
        color = Color.parseColor("#3A2E39")
    }

    private var text: String = ""
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#3A2E39")
        textSize = 32f
        textAlign = Paint.Align.CENTER
    }

    fun setText(message: String) {
        text = message
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val cx = width / 2f
        val cy = height / 2f
        val radius = Math.min(width, height) / 2f - 10f

        canvas.drawCircle(cx, cy, radius, paint)
        canvas.drawCircle(cx, cy, radius, strokePaint)

        if (text.isNotEmpty()) {
            val textY = cy - (textPaint.descent() + textPaint.ascent()) / 2
            canvas.drawText(text, cx, textY, textPaint)
        }
    }
}
