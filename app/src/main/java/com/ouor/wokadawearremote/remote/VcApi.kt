package com.ouor.wokadawearremote.remote

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Handler
import android.os.Looper
import android.util.LruCache
import com.ouor.wokadawearremote.Prefs
import com.ouor.wokadawearremote.config.Config
import okhttp3.Call
import okhttp3.Callback
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * w-okada Voice Changer 내장 REST API의 HTTP 전송 계층.
 * 비즈니스 규칙은 갖지 않으며, 모든 콜백은 메인 스레드로 전달된다.
 */
class VcApi(private val prefs: Prefs) : VcGateway {

    private val main = Handler(Looper.getMainLooper())
    private val http = OkHttpClient.Builder()
        .connectTimeout(4, TimeUnit.SECONDS)
        .readTimeout(6, TimeUnit.SECONDS)
        .writeTimeout(4, TimeUnit.SECONDS)
        .build()

    private fun base(): String = "http://${prefs.host}:${prefs.port}"

    /** GET /info — 현재 모델/passThrough/탑재 슬롯 목록을 가져온다. */
    override fun getInfo(onOk: (VcState) -> Unit, onErr: (String) -> Unit) {
        val req = Request.Builder().url("${base()}/info").get().build()
        http.newCall(req).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                main.post { onErr(e.message ?: "network error") }
            }

            override fun onResponse(call: Call, response: Response) {
                response.use {
                    if (!it.isSuccessful) {
                        main.post { onErr("HTTP ${it.code}") }
                        return
                    }
                    val body = it.body?.string().orEmpty()
                    try {
                        val state = parseInfo(body)
                        main.post { onOk(state) }
                    } catch (ex: Exception) {
                        main.post { onErr("parse: ${ex.message}") }
                    }
                }
            }
        })
    }

    private fun parseInfo(body: String): VcState {
        val o = JSONObject(body)
        val modelSlotIndex = o.optInt("modelSlotIndex", -1)
        val passThrough = o.optBoolean("passThrough", false)
        val tran = o.optInt("tran", 0)
        val arr = o.optJSONArray("modelSlots")
        val slots = ArrayList<ModelSlot>()
        if (arr != null) {
            for (i in 0 until arr.length()) {
                val s = arr.optJSONObject(i) ?: continue
                val name = s.optString("name", "")
                val modelFile = s.optString("modelFile", "")
                // 모델이 실제로 탑재된 슬롯만 표시 대상으로 삼는다.
                if (name.isBlank() || modelFile.isBlank()) continue
                slots.add(
                    ModelSlot(
                        slotIndex = s.optInt("slotIndex", i),
                        name = name,
                        type = s.optString("voiceChangerType", ""),
                        f0 = s.optBoolean("f0", false),
                        iconFile = s.optString("iconFile", "")
                    )
                )
            }
        }
        return VcState(modelSlotIndex, passThrough, tran, slots)
    }

    /** POST /update_settings — key/val 폼 전송. */
    private fun updateSetting(key: String, value: String, onOk: () -> Unit, onErr: (String) -> Unit) {
        val form = FormBody.Builder().add("key", key).add("val", value).build()
        val req = Request.Builder().url("${base()}/update_settings").post(form).build()
        http.newCall(req).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                main.post { onErr(e.message ?: "network error") }
            }

            override fun onResponse(call: Call, response: Response) {
                response.use {
                    if (it.isSuccessful) main.post { onOk() }
                    else main.post { onErr("HTTP ${it.code}") }
                }
            }
        })
    }

    /** 모델 전환: modelSlotIndex 변경. */
    override fun setModel(slotIndex: Int, onOk: () -> Unit, onErr: (String) -> Unit) =
        updateSetting("modelSlotIndex", slotIndex.toString(), onOk, onErr)

    /** 변환 ON/OFF: passThrough=true 면 원본(무변환), false 면 변환. */
    override fun setPassThrough(on: Boolean, onOk: () -> Unit, onErr: (String) -> Unit) =
        updateSetting("passThrough", if (on) "true" else "false", onOk, onErr)

    /** 음정 변경: tran(반음 단위 transpose). */
    override fun setTune(semitones: Int, onOk: () -> Unit, onErr: (String) -> Unit) =
        updateSetting("tran", semitones.toString(), onOk, onErr)

    // ---- 아이콘 이미지 ----

    private val iconCache = LruCache<Int, Bitmap>(ICON_CACHE_SIZE)

    override fun loadIcon(slotIndex: Int, iconFile: String, onResult: (Bitmap?) -> Unit) {
        if (iconFile.isBlank()) {
            onResult(null); return
        }
        iconCache.get(slotIndex)?.let { onResult(it); return } // 캐시 적중 → 즉시

        val req = Request.Builder().url("${base()}/model_dir/$slotIndex/$iconFile").get().build()
        http.newCall(req).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                main.post { onResult(null) }
            }

            override fun onResponse(call: Call, response: Response) {
                response.use {
                    val bytes = if (it.isSuccessful) it.body?.bytes() else null
                    val bmp = bytes?.let { b -> decodeDownsampled(b, Config.ICON_TARGET_PX) }
                    if (bmp != null) iconCache.put(slotIndex, bmp)
                    main.post { onResult(bmp) }
                }
            }
        })
    }

    /** 화면 표시 크기에 맞춰 inSampleSize로 메모리를 줄여 디코드한다. */
    private fun decodeDownsampled(bytes: ByteArray, targetPx: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        var sample = 1
        val maxDim = maxOf(bounds.outWidth, bounds.outHeight)
        while (maxDim / (sample * 2) >= targetPx) sample *= 2
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
    }

    companion object {
        private const val ICON_CACHE_SIZE = 16
    }
}
