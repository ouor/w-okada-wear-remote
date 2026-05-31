package com.ouor.wokadawearremote.input

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import com.ouor.wokadawearremote.config.Config
import kotlin.math.abs

/**
 * 화면 터치를 세 가지 제스처로 해석한다.
 * - 단일(1~2회) 탭 → [onTap]
 * - 3연속 탭 → [onMultiTap]
 * - 길게(Config.SETTINGS_HOLD_MS) 누르기 → [onHold]
 *
 * 손가락이 touchSlop 이상 움직이면 탭/홀드로 보지 않는다.
 */
class TapGestureDetector(
    context: Context,
    private val onTap: () -> Unit,
    private val onMultiTap: () -> Unit,
    private val onHold: () -> Unit
) : View.OnTouchListener {

    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop
    private val handler = Handler(Looper.getMainLooper())
    private var tapCount = 0
    private var downX = 0f
    private var downY = 0f
    private var holdFired = false

    private val tapRunnable = Runnable {
        val c = tapCount
        tapCount = 0
        when {
            c >= 3 -> onMultiTap()
            c >= 1 -> onTap()
        }
    }

    private val holdRunnable = Runnable {
        holdFired = true
        handler.removeCallbacks(tapRunnable)
        tapCount = 0
        onHold()
    }

    override fun onTouch(v: View, ev: MotionEvent): Boolean {
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = ev.x; downY = ev.y; holdFired = false
                handler.removeCallbacks(holdRunnable)
                handler.postDelayed(holdRunnable, Config.SETTINGS_HOLD_MS)
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (moved(ev)) handler.removeCallbacks(holdRunnable) // 움직이면 홀드 취소
                return true
            }
            MotionEvent.ACTION_UP -> {
                handler.removeCallbacks(holdRunnable)
                if (!holdFired && !moved(ev)) {
                    tapCount++
                    handler.removeCallbacks(tapRunnable)
                    handler.postDelayed(tapRunnable, Config.MULTI_TAP_WINDOW_MS)
                }
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                handler.removeCallbacks(holdRunnable)
                return true
            }
        }
        return false
    }

    private fun moved(ev: MotionEvent) =
        abs(ev.x - downX) > touchSlop || abs(ev.y - downY) > touchSlop

    /** 화면 이탈(onPause 등) 시 보류 중인 콜백 취소. */
    fun cancel() {
        handler.removeCallbacksAndMessages(null)
        tapCount = 0
    }
}
