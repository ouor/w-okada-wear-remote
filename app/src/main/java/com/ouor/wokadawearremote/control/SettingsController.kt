package com.ouor.wokadawearremote.control

import com.ouor.wokadawearremote.Prefs
import com.ouor.wokadawearremote.remote.VcGateway

/**
 * 설정 화면의 로직: 입력값 정규화·저장, 음정 즉시 반영, 연결 테스트.
 * 안드로이드 뷰에 의존하지 않으며, 결과는 콜백/반환값으로만 전달한다.
 */
class SettingsController(
    private val prefs: Prefs,
    private val api: VcGateway
) {

    val host: String get() = prefs.host
    val port: Int get() = prefs.port
    val tune: Int get() = prefs.tune

    fun clampTune(value: Int): Int = value.coerceIn(Prefs.TUNE_MIN, Prefs.TUNE_MAX)

    /** 입력값을 정규화해 저장하고, 정규화된 값을 돌려준다. */
    fun save(hostText: String, portText: String, tuneText: String): Saved {
        val host = hostText.trim().ifBlank { Prefs.DEFAULT_HOST }
        val port = portText.trim().toIntOrNull() ?: Prefs.DEFAULT_PORT
        val tune = clampTune(tuneText.trim().toIntOrNull() ?: Prefs.DEFAULT_TUNE)
        prefs.host = host
        prefs.port = port
        prefs.tune = tune
        return Saved(host, port, tune)
    }

    /** 저장 + 현재 서버에 음정 즉시 반영(다음 모델 적용 때도 자동 재전송됨). */
    fun saveAndPushTune(hostText: String, portText: String, tuneText: String): Saved {
        val saved = save(hostText, portText, tuneText)
        api.setTune(saved.tune, onOk = {}, onErr = {})
        return saved
    }

    /** 입력값 저장 후 /info로 연결 테스트. */
    fun test(
        hostText: String,
        portText: String,
        tuneText: String,
        onOk: (modelCount: Int) -> Unit,
        onErr: (String) -> Unit
    ) {
        save(hostText, portText, tuneText)
        api.getInfo(onOk = { onOk(it.slots.size) }, onErr = onErr)
    }

    data class Saved(val host: String, val port: Int, val tune: Int)
}
