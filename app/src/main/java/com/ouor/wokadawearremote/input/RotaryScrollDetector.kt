package com.ouor.wokadawearremote.input

import android.view.InputDevice
import android.view.MotionEvent
import android.view.View

/**
 * 회전 베젤(rotary) 스크롤을 방향으로 변환해 전달한다.
 * @param onScroll +1 = 다음, -1 = 이전
 */
class RotaryScrollDetector(
    private val onScroll: (direction: Int) -> Unit
) : View.OnGenericMotionListener {

    override fun onGenericMotion(v: View, ev: MotionEvent): Boolean {
        if (ev.action == MotionEvent.ACTION_SCROLL &&
            ev.isFromSource(InputDevice.SOURCE_ROTARY_ENCODER)
        ) {
            val delta = ev.getAxisValue(MotionEvent.AXIS_SCROLL)
            // 아래로 굴리면(음수) 다음, 위로 굴리면(양수) 이전
            onScroll(if (delta < 0f) 1 else -1)
            return true
        }
        return false
    }
}
