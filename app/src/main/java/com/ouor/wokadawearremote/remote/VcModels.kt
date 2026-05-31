package com.ouor.wokadawearremote.remote

/** w-okada Voice Changer 서버의 한 모델 슬롯. */
data class ModelSlot(
    val slotIndex: Int,
    val name: String,
    val type: String,
    val f0: Boolean,
    val iconFile: String   // 아이콘 파일명(빈 문자열 = 없음). URL: /model_dir/{slotIndex}/{iconFile}
)

/** /info 에서 추려낸 서버 상태. */
data class VcState(
    val modelSlotIndex: Int,
    val passThrough: Boolean,
    val tran: Int,
    val slots: List<ModelSlot>
)
