package docs

import kotlin.math.min
import kotlin.system.measureTimeMillis

data class TokenBucketConfig(
    val capacity: Double,
    val fillRatePerSec: Double,
    val warmStartTokens: Double
)

class TokenBucket(private val config: TokenBucketConfig) {
    private var tokens: Double = config.warmStartTokens
    private var lastRefillNs: Long = System.nanoTime()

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

fun main() {
    val textBucket = TokenBucket(TokenBucketConfig(3.0, 0.83, 3.0))
    val mediaBucket = TokenBucket(TokenBucketConfig(2.0, 0.2857, 2.0))

    repeat(5) { i ->
        val wait = if (i % 2 == 0) textBucket.tryConsume() else mediaBucket.tryConsume()
        if (wait > 0) Thread.sleep(wait)
        println("sent #$i after wait=${wait}ms")
    }
}


