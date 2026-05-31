package com.ouor.wokadawearremote.remote

/**
 * w-okada 서버 제어의 추상 게이트웨이.
 * 컨트롤러는 구체 [VcApi] 대신 이 인터페이스에 의존해, 테스트 시 가짜 구현을 주입할 수 있다.
 * 모든 콜백은 메인 스레드에서 호출된다.
 */
interface VcGateway {
    /** GET /info — 현재 모델/passThrough/탑재 슬롯 목록. */
    fun getInfo(onOk: (VcState) -> Unit, onErr: (String) -> Unit)

    /** 모델 전환(modelSlotIndex). */
    fun setModel(slotIndex: Int, onOk: () -> Unit, onErr: (String) -> Unit)

    /** 변환 ON/OFF(passThrough). */
    fun setPassThrough(on: Boolean, onOk: () -> Unit, onErr: (String) -> Unit)

    /** 음정(tran, 반음). */
    fun setTune(semitones: Int, onOk: () -> Unit, onErr: (String) -> Unit)

    /**
     * 모델 아이콘 이미지를 비동기로 받아온다(다운샘플·캐시 포함).
     * 실패 시 null. 콜백은 메인 스레드.
     */
    fun loadIcon(slotIndex: Int, iconFile: String, onResult: (android.graphics.Bitmap?) -> Unit)
}
