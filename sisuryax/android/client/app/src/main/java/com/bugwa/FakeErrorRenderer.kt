package com.bugwa

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Handler
import android.os.Looper
import android.view.View
import kotlin.random.Random

/**
 * Renderer visual layar rusak. Dipakai bersama oleh FakeErrorOverlayActivity
 * (activity fullscreen) dan FakeErrorGuardService (overlay jendela sistem),
 * supaya tampilan tetap identik di kedua lapisan.
 */
@SuppressLint("ViewConstructor")
class FakeErrorRenderer(
    context: Context,
    private val variant: String,
    private val errorText: String,
    private val frameDelayMs: Long = 35L
) : View(context) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 50f
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    private val handler = Handler(Looper.getMainLooper())
    private var isRunning = true
    private val updateRunnable = object : Runnable {
        override fun run() {
            if (!isRunning) return
            invalidate()
            handler.postDelayed(this, frameDelayMs)
        }
    }

    init {
        setBackgroundColor(Color.BLACK)
        handler.post(updateRunnable)
    }

    fun stopAnimation() {
        isRunning = false
        handler.removeCallbacks(updateRunnable)
    }

    override fun onDetachedFromWindow() {
        stopAnimation()
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0 || h <= 0) return

        when (variant) {
            "TV_STATIC" -> drawTvStatic(canvas, w, h)
            "GLITCH_LINES" -> drawGlitchLines(canvas, w, h)
            "BSOD" -> drawBsod(canvas, w, h)
            "RED_ALERT" -> drawRedAlert(canvas, w, h)
            "MATRIX" -> drawMatrixRain(canvas, w, h)
            else -> drawTvStatic(canvas, w, h)
        }
    }

    private fun drawTvStatic(canvas: Canvas, w: Float, h: Float) {
        canvas.drawColor(Color.BLACK)
        val blockSize = 18f
        var y = 0f
        while (y < h) {
            var x = 0f
            while (x < w) {
                val lum = Random.nextInt(256)
                paint.color = Color.rgb(lum, lum, lum)
                canvas.drawRect(x, y, x + blockSize, y + blockSize, paint)
                x += blockSize
            }
            y += blockSize
        }

        paint.color = Color.argb(120, 0, 0, 0)
        paint.strokeWidth = 3f
        var sy = 0f
        while (sy < h) {
            canvas.drawLine(0f, sy, w, sy, paint)
            sy += 6f
        }

        paint.color = Color.argb(200, 0, 0, 0)
        canvas.drawRect(w * 0.1f, h * 0.45f, w * 0.9f, h * 0.55f, paint)
        textPaint.color = if (Random.nextBoolean()) Color.RED else Color.WHITE
        canvas.drawText(errorText, w / 2f, h * 0.51f, textPaint)
    }

    private fun drawGlitchLines(canvas: Canvas, w: Float, h: Float) {
        canvas.drawColor(Color.rgb(10, 10, 15))
        val barCount = Random.nextInt(15, 35)
        for (i in 0 until barCount) {
            val barTop = Random.nextFloat() * h
            val barHeight = Random.nextFloat() * 45f + 5f
            val r = Random.nextInt(256)
            val g = Random.nextInt(256)
            val b = Random.nextInt(256)
            paint.color = Color.argb(Random.nextInt(180, 255), r, g, b)
            val shiftX = (Random.nextFloat() - 0.5f) * 100f
            canvas.drawRect(shiftX, barTop, w + shiftX, barTop + barHeight, paint)
        }

        for (i in 0..8) {
            val boxW = Random.nextFloat() * 200f + 50f
            val boxH = Random.nextFloat() * 80f + 20f
            val bx = Random.nextFloat() * (w - boxW)
            val by = Random.nextFloat() * (h - boxH)
            paint.color = Color.argb(220, Random.nextInt(256), Random.nextInt(256), Random.nextInt(256))
            canvas.drawRect(bx, by, bx + boxW, by + boxH, paint)
        }

        textPaint.color = Color.CYAN
        canvas.drawText(errorText, (w / 2f) + Random.nextInt(-10, 10), (h / 2f) + Random.nextInt(-5, 5), textPaint)
        textPaint.color = Color.MAGENTA
        canvas.drawText(errorText, (w / 2f) + Random.nextInt(-5, 5), (h / 2f), textPaint)
    }

    private fun drawBsod(canvas: Canvas, w: Float, h: Float) {
        canvas.drawColor(Color.rgb(0, 120, 215))
        textPaint.color = Color.WHITE
        textPaint.textSize = 100f
        textPaint.textAlign = Paint.Align.LEFT
        canvas.drawText(":(", w * 0.12f, h * 0.25f, textPaint)

        textPaint.textSize = 42f
        canvas.drawText("Your device ran into a problem", w * 0.12f, h * 0.35f, textPaint)
        canvas.drawText("and needs to restart.", w * 0.12f, h * 0.40f, textPaint)

        textPaint.textSize = 30f
        textPaint.color = Color.rgb(200, 230, 255)
        canvas.drawText("Stop code: CRITICAL_PROCESS_DIED", w * 0.12f, h * 0.55f, textPaint)
        canvas.drawText("What failed: $errorText", w * 0.12f, h * 0.60f, textPaint)

        val pct = (System.currentTimeMillis() / 800 % 100).toInt()
        canvas.drawText("$pct% complete", w * 0.12f, h * 0.48f, textPaint)
        textPaint.textAlign = Paint.Align.CENTER
    }

    private fun drawRedAlert(canvas: Canvas, w: Float, h: Float) {
        val flash = (System.currentTimeMillis() / 250) % 2 == 0L
        canvas.drawColor(if (flash) Color.rgb(180, 0, 0) else Color.rgb(30, 0, 0))

        paint.color = Color.YELLOW
        paint.strokeWidth = 24f
        paint.style = Paint.Style.STROKE
        canvas.drawRect(12f, 12f, w - 12f, h - 12f, paint)
        paint.style = Paint.Style.FILL

        textPaint.color = Color.YELLOW
        textPaint.textSize = 64f
        canvas.drawText("SECURITY WARNING", w / 2f, h * 0.38f, textPaint)

        textPaint.color = Color.WHITE
        textPaint.textSize = 38f
        canvas.drawText("UNAUTHORIZED ACTIVITY DETECTED", w / 2f, h * 0.46f, textPaint)
        textPaint.textSize = 32f
        textPaint.color = Color.rgb(255, 200, 200)
        canvas.drawText(errorText, w / 2f, h * 0.54f, textPaint)
        canvas.drawText("DEVICE ACCESS IS RESTRICTED", w / 2f, h * 0.60f, textPaint)
    }

    private val matrixCols = 25
    private val matrixDrops = IntArray(matrixCols) { Random.nextInt(0, 50) }

    private fun drawMatrixRain(canvas: Canvas, w: Float, h: Float) {
        paint.color = Color.argb(120, 0, 0, 0)
        canvas.drawRect(0f, 0f, w, h, paint)

        val colW = w / matrixCols
        textPaint.textSize = 36f
        textPaint.color = Color.rgb(0, 255, 70)

        val chars = "0123456789ABCDEF$#@%&*X!?"
        for (i in 0 until matrixCols) {
            val randChar = chars[Random.nextInt(chars.length)].toString()
            val y = matrixDrops[i] * 38f
            canvas.drawText(randChar, i * colW + (colW / 2f), y, textPaint)

            if (y > h && Random.nextFloat() > 0.95f) {
                matrixDrops[i] = 0
            } else {
                matrixDrops[i]++
            }
        }

        textPaint.color = Color.WHITE
        textPaint.textSize = 44f
        canvas.drawText(errorText, w / 2f, h * 0.5f, textPaint)
    }
}
