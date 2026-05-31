package com.ouor.wokadawearremote.control

/** 컨트롤러가 방출하는 일회성 효과(주로 햅틱). UI 계층이 해석한다. */
sealed interface Effect {
    /** 베젤 한 칸 이동. */
    object Tick : Effect

    /** 모델 적용 성공. */
    object Applied : Effect

    /** 변환 ON/OFF 토글 성공. */
    object Toggled : Effect

    /** 전송 실패. */
    object Error : Effect
}
