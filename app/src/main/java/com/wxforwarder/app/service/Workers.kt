package com.wxforwarder.app.service

import com.wxforwarder.app.core.ConfigManager
import com.wxforwarder.app.core.DualRateLimiter
import com.wxforwarder.app.core.MessageQueue
import com.wxforwarder.app.core.TokenBucketConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

object Workers {
    private val scope = CoroutineScope(Dispatchers.IO)

    fun start() {
        scope.launch {
            val cfg = ConfigManager.config.filterNotNull().first()
            val limiter = DualRateLimiter(
                textCfg = TokenBucketConfig(
                    capacity = cfg.rate_limit.text_bucket.capacity,
                    fillRatePerSec = cfg.rate_limit.text_bucket.fill_rate_per_sec,
                    warmStartTokens = cfg.rate_limit.text_bucket.warm_start_tokens
                ),
                mediaCfg = TokenBucketConfig(
                    capacity = cfg.rate_limit.media_bucket.capacity,
                    fillRatePerSec = cfg.rate_limit.media_bucket.fill_rate_per_sec,
                    warmStartTokens = cfg.rate_limit.media_bucket.warm_start_tokens
                )
            )
            val sender = SenderEngine(limiter)
            for (task in MessageQueue.channel) {
                sender.send(task)
            }
        }
    }
}


