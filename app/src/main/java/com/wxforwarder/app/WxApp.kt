package com.wxforwarder.app

import android.app.Application
import com.wxforwarder.app.core.ConfigManager
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber

@HiltAndroidApp
class WxApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Timber.plant(Timber.DebugTree())
        ConfigManager.init(this)
    }
}


