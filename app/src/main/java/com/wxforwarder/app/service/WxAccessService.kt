package com.wxforwarder.app.service

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import timber.log.Timber

class WxAccessService : AccessibilityService() {
    override fun onServiceConnected() {
        Timber.i("Accessibility connected")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // 监听页面变化，按需驱动发送流程
    }

    override fun onInterrupt() {
    }
}


