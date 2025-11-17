package com.app.myapplication

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View

class AgeGraphView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    var ages: List<Int> = emptyList()
        set(value) {
            field = value
            invalidate()
        }

    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2870AA")
        style = Paint.Style.FILL
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK
        textSize = 42f
        textAlign = Paint.Align.CENTER
    }

    private val axisPaint = Paint().apply {
        color = Color.BLACK
        strokeWidth = 6f
        style = Paint.Style.STROKE
    }

    private val gridPaint = Paint().apply {
        color = Color.LTGRAY
        strokeWidth = 2f
        alpha = 100
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (ages.isEmpty()) {
            canvas.drawText("No data yet", width / 2f, height / 2f, textPaint)
            return
        }

        val maxAge = ages.maxOrNull()!!.coerceAtLeast(50)
        val paddingLeft = 120f
        val paddingBottom = 150f
        val paddingTop = 100f
        val availableHeight = height - paddingTop - paddingBottom
        val availableWidth = width - paddingLeft - 100f

        val barWidth = 80f
        val barSpacing = (availableWidth - (ages.size * barWidth)) / (ages.size + 1)
        var currentX = paddingLeft + barSpacing

        for (i in 0..maxAge step 10) {
            val y = paddingTop + (availableHeight * (1f - i / maxAge.toFloat()))
            canvas.drawLine(paddingLeft, y, width - 50f, y, gridPaint)
            canvas.drawText(i.toString(), paddingLeft - 50, y + 15, textPaint.apply { textAlign = Paint.Align.RIGHT })
        }

        ages.forEach { age ->
            val barHeight = (age / maxAge.toFloat()) * availableHeight
            val topY = paddingTop + (availableHeight - barHeight)
            val rect = RectF(currentX, topY, currentX + barWidth, paddingTop + availableHeight)

            canvas.drawRoundRect(rect, 20f, 20f, barPaint)

            canvas.drawText(age.toString(), currentX + barWidth / 2, topY - 20, textPaint.apply {
                color = Color.RED
                setShadowLayer(4f, 0f, 0f, Color.RED)
            })

            currentX += barWidth + barSpacing
        }

        canvas.drawLine(paddingLeft, paddingTop, paddingLeft, height - paddingBottom, axisPaint)
        canvas.drawLine(paddingLeft, height - paddingBottom, width - 50f, height - paddingBottom, axisPaint)

        textPaint.color = Color.BLACK
        textPaint.textSize = 56f
       // canvas.drawText("Age Distribution", width / 2f, 70f, textPaint)
    }
}