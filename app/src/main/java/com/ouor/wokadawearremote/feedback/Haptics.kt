package com.ouor.wokadawearremote.feedback

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/** 진동 피드백 패턴을 의미 단위로 제공한다. Vibrator 획득의 플랫폼 분기를 캡슐화. */
class Haptics(context: Context) {

    private val vibrator: Vibrator? = obtain(context)

    private fun obtain(context: Context): Vibrator? = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    } catch (_: Exception) {
        null
    }

    private fun play(timings: LongArray, amplitudes: IntArray) {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        v.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
    }

    /** 베젤 한 칸 이동. */
    fun tick() = play(longArrayOf(0, 18), intArrayOf(0, 90))

    /** 모델 적용 성공. */
    fun apply() = play(longArrayOf(0, 28, 70, 28), intArrayOf(0, 160, 0, 160))

    /** 변환 ON/OFF 토글. */
    fun toggle() = play(longArrayOf(0, 45), intArrayOf(0, 220))

    /** 설정 진입(5초 홀드 발동). */
    fun hold() = play(longArrayOf(0, 130), intArrayOf(0, 220))

    /** 전송 실패. */
    fun error() = play(longArrayOf(0, 70, 60, 70), intArrayOf(0, 200, 0, 200))
}
