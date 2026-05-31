package com.ouor.wokadawearremote

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.ouor.wokadawearremote.control.SettingsController

/** 설정 화면: 뷰 배선과 결과 표시만 담당하고, 로직은 [SettingsController]에 위임한다. */
class SettingsActivity : AppCompatActivity() {

    private lateinit var controller: SettingsController
    private lateinit var hostInput: EditText
    private lateinit var portInput: EditText
    private lateinit var tuneInput: EditText
    private lateinit var resultText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        controller = SettingsController(ServiceLocator.prefs, ServiceLocator.api)
        hostInput = findViewById(R.id.hostInput)
        portInput = findViewById(R.id.portInput)
        tuneInput = findViewById(R.id.tuneInput)
        resultText = findViewById(R.id.resultText)

        hostInput.setText(controller.host)
        portInput.setText(controller.port.toString())
        tuneInput.setText(controller.tune.toString())

        findViewById<Button>(R.id.tuneMinus).setOnClickListener { adjustTune(-1) }
        findViewById<Button>(R.id.tunePlus).setOnClickListener { adjustTune(1) }

        findViewById<Button>(R.id.testBtn).setOnClickListener { runTest(getString(R.string.testing)) }
        findViewById<Button>(R.id.refreshBtn).setOnClickListener { runTest(getString(R.string.refreshing)) }
        findViewById<Button>(R.id.saveBtn).setOnClickListener {
            val saved = controller.saveAndPushTune(
                hostInput.text.toString(), portInput.text.toString(), tuneInput.text.toString()
            )
            reflect(saved.host, saved.port, saved.tune)
            resultText.setTextColor(GREEN)
            resultText.setText(R.string.saved)
            finish()
        }
    }

    private fun adjustTune(delta: Int) {
        val cur = tuneInput.text.toString().trim().toIntOrNull() ?: 0
        tuneInput.setText(controller.clampTune(cur + delta).toString())
    }

    private fun runTest(progress: String) {
        resultText.setTextColor(GRAY)
        resultText.text = progress
        controller.test(
            hostInput.text.toString(), portInput.text.toString(), tuneInput.text.toString(),
            onOk = { count ->
                resultText.setTextColor(GREEN)
                resultText.text = getString(R.string.result_connected, count)
            },
            onErr = { msg ->
                resultText.setTextColor(RED)
                resultText.text = getString(R.string.result_failed, msg)
            }
        )
    }

    /** 정규화된 값으로 입력 필드를 되비춘다. */
    private fun reflect(host: String, port: Int, tune: Int) {
        hostInput.setText(host)
        portInput.setText(port.toString())
        tuneInput.setText(tune.toString())
    }

    companion object {
        private const val GREEN = 0xFF4CAF50.toInt()
        private const val RED = 0xFFE53935.toInt()
        private const val GRAY = 0xFF888888.toInt()
    }
}
