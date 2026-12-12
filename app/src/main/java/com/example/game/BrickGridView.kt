package com.example.game

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat

class BrickGridView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var rows = 20
    private var cols = 10
    private var grid = Array(rows) { IntArray(cols) { 0 } }
    
    private val paintOn = Paint().apply {
        color = ContextCompat.getColor(context, R.color.pixel_on)
        style = Paint.Style.FILL
    }
    
    private val paintOff = Paint().apply {
        color = ContextCompat.getColor(context, R.color.pixel_off)
        style = Paint.Style.FILL
    }

    private var pixelSize = 0f
    private var padding = 4f
    private val rects = mutableListOf<RectF>()
    private var backgroundBitmap: Bitmap? = null

    fun setGridSize(rows: Int, cols: Int) {
        this.rows = rows
        this.cols = cols
        this.grid = Array(rows) { IntArray(cols) { 0 } }
        precalculateRects()
        requestLayout()
        invalidate()
    }

    private fun precalculateRects() {
        rects.clear()
        backgroundBitmap?.recycle()
        backgroundBitmap = null
        
        if (pixelSize <= 0 || width <= 0 || height <= 0) return
        
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val left = c * pixelSize + padding
                val top = r * pixelSize + padding
                val right = (c + 1) * pixelSize - padding
                val bottom = (r + 1) * pixelSize - padding
                rects.add(RectF(left, top, right, bottom))
            }
        }
        
        // Create background cache
        backgroundBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val cacheCanvas = Canvas(backgroundBitmap!!)
        for (rect in rects) {
            cacheCanvas.drawRect(rect, paintOff)
        }
    }

    fun updateGrid(newGrid: Array<IntArray>) {
        this.grid = newGrid
        invalidate()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w <= 0 || h <= 0) return
        val availableWidth = w.toFloat()
        val availableHeight = h.toFloat()
        pixelSize = minOf(availableWidth / cols, availableHeight / rows)
        precalculateRects()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        val bg = backgroundBitmap
        if (bg != null) {
            canvas.drawBitmap(bg, 0f, 0f, null)
        } else if (rects.isNotEmpty()) {
            for (rect in rects) canvas.drawRect(rect, paintOff)
        }

        if (rects.isEmpty()) return
        
        var i = 0
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                if (i >= rects.size) break
                if (grid[r][c] == 1) {
                    canvas.drawRect(rects[i], paintOn)
                }
                i++
            }
        }
    }
}
