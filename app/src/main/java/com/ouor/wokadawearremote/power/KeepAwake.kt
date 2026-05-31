package com.ouor.wokadawearremote.power

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Handler
import android.os.Looper
import android.view.Window
import android.view.WindowManager
import androidx.core.content.ContextCompat
import com.ouor.wokadawearremote.config.Config

/**
 * "항시표시" 정책을 keep-screen-on 으로 구현한다.
 * (이 워치는 dim 앰비언트 콜백을 지원하지 않아 앰비언트 대신 화면 켜둠으로 대체)
 *
 * - 충전 중: 화면을 항상 켜둔다.
 * - 배터리: 마지막 조작 이후 [Config.SESSION_IDLE_MS] 동안만 켜두고, 이후 일반 타임아웃으로 돌아간다.
 */
class KeepAwake(
    private val window: Window,
    private val context: Context
) {
    private val handler = Handler(Looper.getMainLooper())
    private var charging = false
    private var sessionActive = false

    private val idleRunnable = Runnable {
        sessionActive = false
        apply()
    }

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(c: Context, intent: Intent) {
            charging = isPlugged(intent)
            apply()
        }
    }

    fun start() {
        val sticky = ContextCompat.registerReceiver(
            context, batteryReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        charging = sticky?.let { isPlugged(it) } ?: false
        onInteraction() // 화면을 연 것 자체를 세션 시작으로 본다
    }

    fun stop() {
        runCatching { context.unregisterReceiver(batteryReceiver) }
        handler.removeCallbacks(idleRunnable)
        clearFlag()
    }

    /** 사용자 조작이 있을 때마다 호출: 세션 유지 시간을 갱신한다. */
    fun onInteraction() {
        sessionActive = true
        handler.removeCallbacks(idleRunnable)
        handler.postDelayed(idleRunnable, Config.SESSION_IDLE_MS)
        apply()
    }

    private fun apply() {
        if (charging || sessionActive) setFlag() else clearFlag()
    }

    private fun setFlag() = window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    private fun clearFlag() = window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

    private fun isPlugged(intent: Intent): Boolean =
        intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0 // AC/USB/무선/독 포함
}
