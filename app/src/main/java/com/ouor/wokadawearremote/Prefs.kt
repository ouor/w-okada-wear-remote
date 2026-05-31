package com.ouor.wokadawearremote

import android.content.Context

/** 서버 접속 설정(IP/포트)을 SharedPreferences에 저장한다. */
class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("vc_remote", Context.MODE_PRIVATE)

    var host: String
        get() = sp.getString("host", DEFAULT_HOST) ?: DEFAULT_HOST
        set(v) { sp.edit().putString("host", v).apply() }

    var port: Int
        get() = sp.getInt("port", DEFAULT_PORT)
        set(v) { sp.edit().putInt("port", v).apply() }

    /** 음정(반음 단위 transpose). 모델 교체 시 서버가 0으로 초기화하므로 적용 후 재전송한다. */
    var tune: Int
        get() = sp.getInt("tune", DEFAULT_TUNE)
        set(v) { sp.edit().putInt("tune", v.coerceIn(TUNE_MIN, TUNE_MAX)).apply() }

    companion object {
        const val DEFAULT_HOST = "192.168.31.101"
        const val DEFAULT_PORT = 18888
        const val DEFAULT_TUNE = 12
        const val TUNE_MIN = -50
        const val TUNE_MAX = 50
    }
}
