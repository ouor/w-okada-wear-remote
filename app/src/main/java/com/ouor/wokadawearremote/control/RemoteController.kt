package com.ouor.wokadawearremote.control

import android.os.Handler
import android.os.Looper
import com.ouor.wokadawearremote.Prefs
import com.ouor.wokadawearremote.config.Config
import com.ouor.wokadawearremote.remote.ModelSlot
import com.ouor.wokadawearremote.remote.VcGateway
import com.ouor.wokadawearremote.remote.VcState

/**
 * 리모컨의 두뇌. 서버 상태 폴링, 선택/적용/토글 의도 처리, 음정 재적용 규칙을 담당한다.
 * 안드로이드 UI(View/Context)에 의존하지 않으며, 상태는 [onState], 효과는 [onEffect]로만 내보낸다.
 *
 * 모든 콜백은 메인 스레드에서 호출된다([VcGateway] 구현이 메인으로 마샬링).
 */
class RemoteController(
    private val api: VcGateway,
    private val prefs: Prefs,
    private val onState: (UiState) -> Unit,
    private val onEffect: (Effect) -> Unit
) {
    private val handler = Handler(Looper.getMainLooper())

    private var slots: List<ModelSlot> = emptyList()
    private var selectedSlotIndex = -1          // 베젤로 미리 선택 중인 슬롯
    private var appliedSlotIndex = -1           // 서버가 실제 적용 중인 슬롯
    private var lastModelSlot = Int.MIN_VALUE   // 모델 교체 감지용
    private var passThrough = false
    private var connected = false

    private var polling = false
    private val pollRunnable = Runnable { poll() }

    // ---- 수명주기 ----

    fun start() {
        if (polling) return
        polling = true
        poll()
    }

    fun stop() {
        polling = false
        handler.removeCallbacksAndMessages(null)
    }

    // ---- 입력 의도 ----

    /** 베젤 탐색. dir: +1 다음 / -1 이전. */
    fun moveSelection(dir: Int) {
        if (slots.isEmpty()) return
        val pos = currentPos()
        val newPos = if (pos < 0) 0 else (pos + dir).coerceIn(0, slots.size - 1)
        if (newPos != pos) {
            selectedSlotIndex = slots[newPos].slotIndex
            onEffect(Effect.Tick)
            emit()
        }
    }

    /** 현재 선택한 모델 적용. */
    fun applySelected() {
        val slot = slots.firstOrNull { it.slotIndex == selectedSlotIndex } ?: return
        api.setModel(
            slot.slotIndex,
            onOk = {
                appliedSlotIndex = slot.slotIndex
                onEffect(Effect.Applied)
                emit()
                // 모델 로딩이 tune을 0으로 초기화하는 타이밍이 모델마다 달라 두 차례 늦게 재적용한다.
                // (모델 교체 감지 폴링이 최종 안전망)
                handler.postDelayed({ api.setTune(prefs.tune, {}, {}) }, Config.TUNE_REAPPLY_DELAY_MS)
                handler.postDelayed({ api.setTune(prefs.tune, {}, {}) }, Config.TUNE_REAPPLY_DELAY2_MS)
            },
            onErr = { onEffect(Effect.Error) }
        )
    }

    /** 변환 ON/OFF(passThrough) 토글. */
    fun togglePassThrough() {
        val target = !passThrough
        api.setPassThrough(
            target,
            onOk = {
                passThrough = target
                onEffect(Effect.Toggled)
                emit()
            },
            onErr = { onEffect(Effect.Error) }
        )
    }

    // ---- 폴링/동기화 ----

    private fun poll() {
        api.getInfo(
            onOk = { state -> onInfo(state); scheduleNext() },
            onErr = { connected = false; emit(); scheduleNext() }
        )
    }

    private fun scheduleNext() {
        if (!polling) return
        handler.removeCallbacks(pollRunnable)
        handler.postDelayed(pollRunnable, Config.POLL_INTERVAL_MS)
    }

    private fun onInfo(state: VcState) {
        connected = true
        slots = state.slots
        appliedSlotIndex = state.modelSlotIndex
        passThrough = state.passThrough

        // 선택 위치 유지: 기존 선택이 사라졌으면 적용중 슬롯, 그것도 없으면 첫 슬롯으로
        if (slots.none { it.slotIndex == selectedSlotIndex }) {
            selectedSlotIndex = when {
                slots.any { it.slotIndex == appliedSlotIndex } -> appliedSlotIndex
                slots.isNotEmpty() -> slots.first().slotIndex
                else -> -1
            }
        }

        // 음정 재적용: 모델이 (워치/PC 어디서든) 바뀌면 서버가 tune을 0으로 초기화하므로
        // 워치 설정값을 다시 적용한다. 모델 교체 사이에는 건드리지 않아 PC 조정도 허용한다.
        val first = lastModelSlot == Int.MIN_VALUE
        val modelChanged = state.modelSlotIndex != lastModelSlot
        lastModelSlot = state.modelSlotIndex
        if (!first && modelChanged && state.modelSlotIndex >= 0 && state.tran != prefs.tune) {
            api.setTune(prefs.tune, {}, {})
        }

        emit()
    }

    // ---- 상태 방출 ----

    private fun currentPos(): Int = slots.indexOfFirst { it.slotIndex == selectedSlotIndex }

    private fun emit() {
        val pos = currentPos()
        val slot = if (pos >= 0) slots[pos] else null
        onState(
            UiState(
                connected = connected,
                modelName = slot?.name,
                position = if (pos >= 0) pos + 1 else 0,
                total = slots.size,
                tune = prefs.tune,
                isApplied = pos >= 0 && selectedSlotIndex == appliedSlotIndex,
                convOn = !passThrough,
                iconSlot = slot?.slotIndex ?: -1,
                iconFile = slot?.iconFile?.takeIf { it.isNotBlank() },
                server = "${prefs.host}:${prefs.port}"
            )
        )
    }
}
