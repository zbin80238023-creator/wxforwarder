package com.wxforwarder.app.core

object RoutingEngine {
    fun route(inMsg: IncomingMessage, config: AppConfig): OutgoingTask? {
        val src = inMsg.sourceGroup.trim()
        val mapping = config.mappings.firstOrNull { m ->
            m.enabled && (m.sourceGroup.equals(src, true) || src.contains(m.sourceGroup, true))
        } ?: return null

        val text = when (inMsg.type) {
            MsgType.TEXT -> "[来自${inMsg.sourceGroup}-${inMsg.sender}]\n${inMsg.content}"
            MsgType.MEDIA -> "[来自${inMsg.sourceGroup}-${inMsg.sender}] 【多媒体】"
        }
        return OutgoingTask(targetGroup = mapping.targetGroup, displayText = text, type = inMsg.type, rawRef = null)
    }
}


