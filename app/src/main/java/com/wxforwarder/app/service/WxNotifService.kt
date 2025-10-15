package com.wxforwarder.app.service

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.wxforwarder.app.core.ConfigManager
import com.wxforwarder.app.core.IncomingMessage
import com.wxforwarder.app.core.MessageQueue
import com.wxforwarder.app.core.MsgType
import com.wxforwarder.app.core.RoutingEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import timber.log.Timber

class WxNotifService : NotificationListenerService() {
    private val scope = CoroutineScope(Dispatchers.IO)
    override fun onListenerConnected() {
        Timber.i("Notification listener connected")
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName != "com.tencent.mm") return
        val extras = sbn.notification.extras
        val title = extras.getString("android.title") ?: return
        val text = extras.getCharSequence("android.text")?.toString() ?: return
        Timber.d("WeChat notif title=%s text=%s", title, text)
        // 简化解析：title 作为群名，text 作为内容，sender 暂用“未知”
        val inMsg = IncomingMessage(
            sourceGroup = title,
            sender = "未知",
            content = text,
            timestamp = sbn.postTime,
            type = if (text.contains("[图片]") || text.contains("[视频]") || text.contains("[文件]") || text.contains("[语音]")) MsgType.MEDIA else MsgType.TEXT
        )
        scope.launch {
            val cfg = ConfigManager.config.filterNotNull().value ?: return@launch
            val task = RoutingEngine.route(inMsg, cfg) ?: return@launch
            MessageQueue.enqueue(task)
        }
    }
}


