package com.ouor.wokadawearremote

import android.app.Application

/** 전역 의존성을 초기화하는 Application. */
class App : Application() {
    override fun onCreate() {
        super.onCreate()
        ServiceLocator.init(this)
    }
}
