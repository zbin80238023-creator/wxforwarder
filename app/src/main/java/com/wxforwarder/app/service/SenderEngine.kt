package com.wxforwarder.app.service

import com.wxforwarder.app.core.DualRateLimiter
import com.wxforwarder.app.core.MsgType
import com.wxforwarder.app.core.OutgoingTask
import timber.log.Timber

class SenderEngine(private val limiter: DualRateLimiter) {
    fun send(task: OutgoingTask) {
        when (task.type) {
            MsgType.TEXT -> {
                limiter.acquireText()
                // TODO: 打开B群、输入文本并发送
                Timber.i("send text to=%s", task.targetGroup)
            }
            MsgType.MEDIA -> {
                limiter.acquireMedia()
                // TODO: 进入A群或使用引用转发，长按→转发→选择B群→发送
                Timber.i("send media to=%s", task.targetGroup)
            }
        }
    }
}


