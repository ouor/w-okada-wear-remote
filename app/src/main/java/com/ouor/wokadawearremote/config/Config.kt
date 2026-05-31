package com.ouor.wokadawearremote.config

/** 앱 전반의 튜닝 가능한 타이밍 상수를 한 곳에 모은다. */
object Config {
    /** 서버 상태 폴링 주기. */
    const val POLL_INTERVAL_MS = 2500L

    /** 설정 진입을 위한 길게 누르기 시간. */
    const val SETTINGS_HOLD_MS = 5000L

    /** 단일 탭과 3연속 탭을 구분하는 멀티탭 판정 창. */
    const val MULTI_TAP_WINDOW_MS = 350L

    /** 모델 적용 후 tune 재전송 1차 지연(빠른 모델 대응). */
    const val TUNE_REAPPLY_DELAY_MS = 400L

    /** 모델 적용 후 tune 재전송 2차 지연(느린 모델 대응). */
    const val TUNE_REAPPLY_DELAY2_MS = 1300L

    /** 배터리 상태에서 마지막 조작 이후 화면을 켜두는 세션 유지 시간. */
    const val SESSION_IDLE_MS = 180_000L

    /** 모델 아이콘 다운샘플 목표 픽셀(워치 화면 표시용). */
    const val ICON_TARGET_PX = 140

    /** 베젤 빠른 스크롤 시 아이콘 로드 디바운스. */
    const val ICON_DEBOUNCE_MS = 130L
}
