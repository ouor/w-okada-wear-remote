package com.ouor.wokadawearremote.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatTextView

/**
 * 글자에 흰색 외곽선(스트로크)을 그려 이미지 위에서도 잘 보이게 하는 TextView.
 * 스트로크를 먼저 그리고 그 위에 채움색을 그려 후광 효과를 낸다.
 */
class OutlinedTextView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : AppCompatTextView(context, attrs, defStyleAttr) {

    private val strokeColor = Color.WHITE
    private val strokeWidthPx = 2.2f * resources.displayMetrics.density
    private var drawing = false

    override fun onDraw(canvas: Canvas) {
        val fillColors = textColors
        drawing = true

        // 1) 스트로크 패스
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = strokeWidthPx
        paint.strokeJoin = Paint.Join.ROUND
        setTextColor(strokeColor)
        super.onDraw(canvas)

        // 2) 채움 패스
        setTextColor(fillColors)
        paint.style = Paint.Style.FILL
        super.onDraw(canvas)

        drawing = false
    }

    // onDraw 중 setTextColor가 일으키는 무한 invalidate를 막는다.
    override fun invalidate() {
        if (!drawing) super.invalidate()
    }
}
