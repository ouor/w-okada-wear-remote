package com.ouor.wokadawearremote.control

/**
 * 메인 화면 렌더링에 필요한 의미 단위 스냅샷(불변).
 * 문자열 포맷·색상 같은 표현은 렌더러가 담당하고, 여기엔 값만 담는다.
 */
data class UiState(
    val connected: Boolean,
    val modelName: String?,   // null = 모델 없음
    val position: Int,        // 1-based 순번(없으면 0)
    val total: Int,
    val tune: Int,
    val isApplied: Boolean,   // 선택 == 적용
    val convOn: Boolean,      // 변환 켜짐(=!passThrough)
    val iconSlot: Int,        // 현재 슬롯 인덱스(아이콘 URL용, 없으면 -1)
    val iconFile: String?,    // 아이콘 파일명(없으면 null)
    val server: String        // 시도 중인 서버 주소(host:port) — 끊김 화면 표시용
)
