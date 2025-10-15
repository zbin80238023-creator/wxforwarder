package com.wxforwarder.app.core

data class IncomingMessage(
    val sourceGroup: String,
    val sender: String,
    val content: String,
    val timestamp: Long,
    val type: MsgType
)

enum class MsgType { TEXT, MEDIA }

data class OutgoingTask(
    val targetGroup: String,
    val displayText: String?,
    val type: MsgType,
    val rawRef: Any? = null
)


