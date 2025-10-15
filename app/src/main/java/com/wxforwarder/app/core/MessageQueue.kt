package com.wxforwarder.app.core

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch

object MessageQueue {
    private val scope = CoroutineScope(Dispatchers.IO)
    val channel = Channel<OutgoingTask>(capacity = Channel.UNLIMITED)

    fun enqueue(task: OutgoingTask) {
        scope.launch { channel.send(task) }
    }
}


