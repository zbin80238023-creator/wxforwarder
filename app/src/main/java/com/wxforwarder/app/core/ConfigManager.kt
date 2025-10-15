package com.wxforwarder.app.core

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import timber.log.Timber

object ConfigManager {
    private lateinit var application: Application
    private val repository by lazy { ConfigRepository(application) }

    private val _config = MutableStateFlow<AppConfig?>(null)
    val config: StateFlow<AppConfig?> = _config

    fun init(app: Application) {
        application = app
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val cfg = repository.loadDefault()
                _config.value = cfg
                Timber.i("Config loaded: mappings=%d", cfg.mappings.size)
            } catch (e: Exception) {
                Timber.e(e, "Failed to load default config")
            }
        }
    }
}


