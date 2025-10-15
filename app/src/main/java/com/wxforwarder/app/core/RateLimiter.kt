package com.wxforwarder.app.core

import kotlin.math.min

data class TokenBucketConfig(
    val capacity: Double,
    val fillRatePerSec: Double,
    val warmStartTokens: Double
)

class TokenBucket(private val config: TokenBucketConfig) {
    private var tokens: Double = config.warmStartTokens
    private var lastRefillNs: Long = System.nanoTime()

    @Synchronized
    fun waitIfNeededAndConsume(cost: Double = 1.0) {
        val delay = tryConsume(cost)
        if (delay > 0) Thread.sleep(delay)
    }

    @Synchronized
    fun tryConsume(cost: Double = 1.0): Long {
        refill()
        return if (tokens >= cost) {
            tokens -= cost
            0L
        } else {
            val need = cost - tokens
            val seconds = need / config.fillRatePerSec
            (seconds * 1000).toLong().coerceAtLeast(1L)
        }
    }

    @Synchronized
    private fun refill() {
        val now = System.nanoTime()
        val elapsedSec = (now - lastRefillNs) / 1_000_000_000.0
        if (elapsedSec <= 0) return
        tokens = min(config.capacity, tokens + elapsedSec * config.fillRatePerSec)
        lastRefillNs = now
    }
}

class DualRateLimiter(
    textCfg: TokenBucketConfig,
    mediaCfg: TokenBucketConfig
) {
    private val textBucket = TokenBucket(textCfg)
    private val mediaBucket = TokenBucket(mediaCfg)

    fun acquireText() { textBucket.waitIfNeededAndConsume() }
    fun acquireMedia() { mediaBucket.waitIfNeededAndConsume() }
}


