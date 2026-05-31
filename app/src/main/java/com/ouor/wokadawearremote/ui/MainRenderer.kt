package com.ouor.wokadawearremote.ui

import android.graphics.Bitmap
import android.graphics.Outline
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewOutlineProvider
import android.widget.ImageView
import android.widget.TextView
import com.ouor.wokadawearremote.R
import com.ouor.wokadawearremote.config.Config
import com.ouor.wokadawearremote.control.UiState

/**
 * UiState를 메인 화면에 반영한다. 문자열·색상 포맷과 아이콘 로딩을 이 클래스에서만 다룬다.
 * 상단 신호등(연결/변환), 큰 라운드 이미지, 이미지 위 오버레이(제목·적용상태, 흰 스트로크).
 */
class MainRenderer(
    root: View,
    private val loadIcon: (slotIndex: Int, iconFile: String, onResult: (Bitmap?) -> Unit) -> Unit
) {
    private val connDot: TextView = root.findViewById(R.id.connDot)
    private val convDot: TextView = root.findViewById(R.id.convDot)
    private val imageBox: View = root.findViewById(R.id.imageBox)
    private val avatar: ImageView = root.findViewById(R.id.avatar)
    private val modelName: TextView = root.findViewById(R.id.modelName)
    private val appliedBadge: TextView = root.findViewById(R.id.appliedBadge)
    private val metaText: TextView = root.findViewById(R.id.metaText)
    private val disconnectedBox: View = root.findViewById(R.id.disconnectedBox)
    private val msgServer: TextView = root.findViewById(R.id.msgServer)

    private val iconHandler = Handler(Looper.getMainLooper())
    private var shownIconSlot = Int.MIN_VALUE
    private var pendingIconSlot = -1
    private var pendingIconFile: String? = null
    private val iconRunnable = Runnable { doLoadIcon() }

    init {
        // 이미지 꼭짓점 라운딩
        val radius = avatar.resources.displayMetrics.density * 16f
        avatar.clipToOutline = true
        avatar.outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) {
                outline.setRoundRect(0, 0, view.width, view.height, radius)
            }
        }
    }

    fun render(s: UiState) {
        // 신호등: 연결(녹/적), 변환(연결+ON 일 때만 녹, 그 외 회색)
        connDot.setTextColor(if (s.connected) GREEN else RED)
        convDot.setTextColor(if (s.connected && s.convOn) GREEN else GRAY_OFF)

        // 서버를 찾을 수 없을 때: 안내 화면으로 전환
        if (!s.connected) {
            imageBox.visibility = View.GONE
            metaText.visibility = View.GONE
            disconnectedBox.visibility = View.VISIBLE
            msgServer.text = s.server
            updateIcon(-1, null) // 보류 중 아이콘 로드 취소
            return
        }
        imageBox.visibility = View.VISIBLE
        metaText.visibility = View.VISIBLE
        disconnectedBox.visibility = View.GONE

        if (s.modelName == null) {
            modelName.setText(R.string.no_model)
            metaText.text = "-"
            appliedBadge.setText(R.string.tap_to_apply)
            appliedBadge.setTextColor(BADGE_TAP)
            updateIcon(-1, null)
            return
        }

        modelName.text = s.modelName
        val tuneStr = if (s.tune > 0) "+${s.tune}" else s.tune.toString()
        metaText.text = "${s.position} / ${s.total}    ♪ $tuneStr"
        if (s.isApplied) {
            appliedBadge.setText(R.string.applied_now)
            appliedBadge.setTextColor(BADGE_APPLIED)
        } else {
            appliedBadge.setText(R.string.tap_to_apply)
            appliedBadge.setTextColor(BADGE_TAP)
        }
        updateIcon(s.iconSlot, s.iconFile)
    }

    /** 선택 슬롯이 바뀌면 디바운스 후 아이콘을 로드한다(빠른 베젤 스크롤 시 깜빡임 방지). */
    private fun updateIcon(slot: Int, file: String?) {
        if (file == null || slot < 0) {
            iconHandler.removeCallbacks(iconRunnable)
            shownIconSlot = Int.MIN_VALUE
            avatar.setImageDrawable(null)
            return
        }
        if (slot == shownIconSlot) return // 이미 표시 중
        pendingIconSlot = slot
        pendingIconFile = file
        iconHandler.removeCallbacks(iconRunnable)
        iconHandler.postDelayed(iconRunnable, Config.ICON_DEBOUNCE_MS)
    }

    private fun doLoadIcon() {
        val slot = pendingIconSlot
        val file = pendingIconFile ?: return
        loadIcon(slot, file) { bmp ->
            if (pendingIconSlot == slot) { // 그 사이 다른 슬롯으로 안 넘어갔을 때만 반영
                avatar.setImageBitmap(bmp)
                shownIconSlot = if (bmp != null) slot else Int.MIN_VALUE
            }
        }
    }

    companion object {
        private const val GREEN = 0xFF4CAF50.toInt()
        private const val RED = 0xFFE53935.toInt()
        private const val GRAY_OFF = 0xFF777777.toInt()
        private const val BADGE_APPLIED = 0xFF2E7D32.toInt()
        private const val BADGE_TAP = 0xFF333333.toInt()
    }
}
