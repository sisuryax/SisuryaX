package com.sisuryax

import android.app.Application

class SisuryaXApp : Application() {
    override fun onCreate() {
        super.onCreate()
        TamperGuard.enforce(this)
        com.sisuryax.data.RemoteConfig.start(this)
    }
}
