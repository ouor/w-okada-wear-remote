package com.ouor.wokadawearremote

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.ouor.wokadawearremote.control.Effect
import com.ouor.wokadawearremote.control.RemoteController
import com.ouor.wokadawearremote.feedback.Haptics
import com.ouor.wokadawearremote.input.RotaryScrollDetector
import com.ouor.wokadawearremote.input.TapGestureDetector
import com.ouor.wokadawearremote.power.KeepAwake
import com.ouor.wokadawearremote.ui.MainRenderer

/**
 * 배선 전용 액티비티: 의존성 생성·입력 연결·수명주기 위임·효과(햅틱/네비) 해석만 담당한다.
 * 상태·규칙은 [RemoteController], 렌더링은 [MainRenderer], 입력은 input 패키지가 맡는다.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var root: View
    private lateinit var haptics: Haptics
    private lateinit var controller: RemoteController
    private lateinit var tapDetector: TapGestureDetector
    private lateinit var keepAwake: KeepAwake

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        keepAwake = KeepAwake(window, this)

        haptics = Haptics(this)
        root = findViewById(R.id.root)
        val renderer = MainRenderer(root, ServiceLocator.api::loadIcon)

        controller = RemoteController(
            api = ServiceLocator.api,
            prefs = ServiceLocator.prefs,
            onState = renderer::render,
            onEffect = ::handleEffect
        )

        // 회전 베젤 → 목록 탐색
        root.setOnGenericMotionListener(
            RotaryScrollDetector { dir -> keepAwake.onInteraction(); controller.moveSelection(dir) }
        )

        // 화면 전체 컨트롤: 탭=적용, 3연속 탭=ON/OFF, 5초 홀드=설정
        tapDetector = TapGestureDetector(
            context = this,
            onTap = { keepAwake.onInteraction(); controller.applySelected() },
            onMultiTap = { keepAwake.onInteraction(); controller.togglePassThrough() },
            onHold = { keepAwake.onInteraction(); openSettings() }
        )
        root.setOnTouchListener(tapDetector)
    }

    override fun onResume() {
        super.onResume()
        root.requestFocus() // 베젤 이벤트 수신을 위해 포커스 확보
        keepAwake.start()
        controller.start()
    }

    override fun onPause() {
        super.onPause()
        keepAwake.stop()
        controller.stop()
        tapDetector.cancel()
    }

    private fun handleEffect(effect: Effect) = when (effect) {
        Effect.Tick -> haptics.tick()
        Effect.Applied -> haptics.apply()
        Effect.Toggled -> haptics.toggle()
        Effect.Error -> haptics.error()
    }

    private fun openSettings() {
        haptics.hold()
        startActivity(Intent(this, SettingsActivity::class.java))
    }
}
