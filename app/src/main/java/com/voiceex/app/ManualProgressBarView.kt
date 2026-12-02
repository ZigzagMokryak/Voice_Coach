package com.voiceex.app

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.PorterDuff
import android.graphics.RectF
import android.view.SurfaceHolder
import android.view.SurfaceView

internal class ManualProgressBarView(context: Context) : SurfaceView(context), SurfaceHolder.Callback {
    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFDCE3DC.toInt()
    }
    private val progressPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF15765F.toInt()
    }
    private var progress: Float? = null

    var onSurfaceReady: (() -> Unit)? = null

    init {
        setZOrderOnTop(true)
        holder.setFormat(PixelFormat.TRANSLUCENT)
        holder.addCallback(this)
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        redraw()
        onSurfaceReady?.invoke()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        redraw()
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) = Unit

    fun showProgress(value: Float) {
        progress = value.coerceIn(0f, 1f)
        redraw()
    }

    fun clearProgress() {
        progress = null
        redraw()
    }

    private fun redraw() {
        if (!holder.surface.isValid) return
        val canvas = holder.lockCanvas() ?: return
        try {
            canvas.drawColor(android.graphics.Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
            val currentProgress = progress ?: return
            val width = canvas.width.toFloat()
            val height = canvas.height.toFloat()
            if (width <= 0f || height <= 0f) return
            val radius = height / 2f
            canvas.drawRoundRect(RectF(0f, 0f, width, height), radius, radius, trackPaint)
            if (currentProgress > 0f) {
                canvas.drawRoundRect(
                    RectF(0f, 0f, width * currentProgress, height),
                    radius,
                    radius,
                    progressPaint,
                )
            }
        } finally {
            holder.unlockCanvasAndPost(canvas)
        }
    }
}
