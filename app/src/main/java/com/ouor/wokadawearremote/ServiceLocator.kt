package com.ouor.wokadawearremote

import android.content.Context
import com.ouor.wokadawearremote.remote.VcApi
import com.ouor.wokadawearremote.remote.VcGateway

/**
 * 앱 전역에서 공유하는 단일 인스턴스를 제공한다(경량 수동 DI).
 * [App.onCreate]에서 [init]된다.
 */
object ServiceLocator {
    private lateinit var appContext: Context

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    /** 설정 저장소(전역 공유). */
    val prefs: Prefs by lazy { Prefs(appContext) }

    /** 서버 게이트웨이(전역 공유 — OkHttpClient 단일화). */
    val api: VcGateway by lazy { VcApi(prefs) }
}
