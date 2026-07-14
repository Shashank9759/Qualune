package io.qualune.benchmark

enum class NetworkProfile(
    val bandwidthBps: Long,
    val jitter: Double,
) {
    WIFI_STABLE(20_000_000, 0.05),
    LTE_GOOD(8_000_000, 0.15),
    LTE_POOR(2_000_000, 0.30),
    THREE_G(1_500_000, 0.40),
    THROTTLED(800_000, 0.50),
    FLAPPING(5_000_000, 0.60),
    ;

    fun bandwidthAt(positionSec: Double, random: kotlin.random.Random): Long {
        val base = when (this) {
            FLAPPING -> when {
                positionSec < 20.0 -> 5_000_000L
                positionSec < 40.0 -> 800_000L
                else -> 5_000_000L
            }
            else -> bandwidthBps
        }
        val jitterFactor = 1.0 + ((random.nextDouble() * 2.0) - 1.0) * jitter
        return (base * jitterFactor).toLong().coerceAtLeast(100_000L)
    }
}
