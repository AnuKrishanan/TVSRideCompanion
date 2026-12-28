package dev.tvsopen.transport

/**
 * Retry policy and diagnostic formatting when GATT service discovery returns
 * `GATT_SUCCESS` without a verified SmartXonnect service.
 *
 * Kept pure so the retry bounds, hard-failure gate, and service-list log
 * formatting are covered by JVM unit tests without an Android BLE stack.
 */
internal object ServiceDiscoveryPolicy {

    /** Bounded `BluetoothGatt.refresh()` + re-discover retries per connection. */
    const val MAX_REFRESH_RETRIES = 2

    /** Base delay between `refresh()` and the follow-up `discoverServices()` call. */
    const val REFRESH_RETRY_DELAY_MS = 600L

    /**
     * Whether service discovery should refresh the GATT cache and re-discover
     * instead of hard-failing the link.
     *
     * An exact SmartXonnect service that is missing a required characteristic
     * is always a hard failure (`exactServiceMissingChar = true`) — never
     * retried, preserving the verified-open gate.
     */
    fun shouldRefreshAndRetry(
        exactServiceMissingChar: Boolean,
        refreshAttempts: Int,
    ): Boolean = !exactServiceMissingChar && refreshAttempts < MAX_REFRESH_RETRIES

    /** Delay before the [attempt]-th (1-based) post-refresh discovery call. */
    fun refreshDelayMs(attempt: Int): Long = REFRESH_RETRY_DELAY_MS * attempt.coerceAtLeast(1)

    /**
     * Single-line, privacy-safe summary of all discovered GATT services and
     * their characteristic UUIDs (no device MAC or name).
     */
    fun formatDiscoveredServices(services: List<Pair<String, List<String>>>): String {
        if (services.isEmpty()) return "discovered services (0): none"
        val summary = services.joinToString(", ") { (svcUuid, charUuids) ->
            val chars = if (charUuids.isEmpty()) "none" else charUuids.joinToString(",")
            "$svcUuid[$chars]"
        }
        return "discovered services (${services.size}): $summary"
    }
}
