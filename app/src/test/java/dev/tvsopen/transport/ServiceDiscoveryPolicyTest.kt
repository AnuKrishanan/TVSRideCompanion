package dev.tvsopen.transport

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ServiceDiscoveryPolicyTest {

    @Test
    fun `absent discovery retries up to MAX_REFRESH_RETRIES then stops`() {
        assertEquals(2, ServiceDiscoveryPolicy.MAX_REFRESH_RETRIES)
        assertTrue(ServiceDiscoveryPolicy.shouldRefreshAndRetry(exactServiceMissingChar = false, refreshAttempts = 0))
        assertTrue(ServiceDiscoveryPolicy.shouldRefreshAndRetry(exactServiceMissingChar = false, refreshAttempts = 1))
        assertFalse(ServiceDiscoveryPolicy.shouldRefreshAndRetry(exactServiceMissingChar = false, refreshAttempts = 2))
        assertFalse(ServiceDiscoveryPolicy.shouldRefreshAndRetry(exactServiceMissingChar = false, refreshAttempts = 3))
    }

    @Test
    fun `exact service missing a characteristic is always a hard failure`() {
        assertFalse(ServiceDiscoveryPolicy.shouldRefreshAndRetry(exactServiceMissingChar = true, refreshAttempts = 0))
        assertFalse(ServiceDiscoveryPolicy.shouldRefreshAndRetry(exactServiceMissingChar = true, refreshAttempts = 1))
    }

    @Test
    fun `refresh retry delay scales linearly and clamps non-positive attempts`() {
        assertEquals(600L, ServiceDiscoveryPolicy.refreshDelayMs(0))
        assertEquals(600L, ServiceDiscoveryPolicy.refreshDelayMs(1))
        assertEquals(1_200L, ServiceDiscoveryPolicy.refreshDelayMs(2))
    }

    @Test
    fun `formatDiscoveredServices handles empty list on one line`() {
        assertEquals(
            "discovered services (0): none",
            ServiceDiscoveryPolicy.formatDiscoveredServices(emptyList()),
        )
    }

    @Test
    fun `formatDiscoveredServices renders services and characteristics on one line`() {
        val services = listOf(
            "00001800-0000-1000-8000-00805f9b34fb" to listOf("00002a00-0000-1000-8000-00805f9b34fb"),
            "00001801-0000-1000-8000-00805f9b34fb" to emptyList(),
        )
        val formatted = ServiceDiscoveryPolicy.formatDiscoveredServices(services)
        assertFalse(formatted.contains('\n'))
        assertEquals(
            "discovered services (2): " +
                "00001800-0000-1000-8000-00805f9b34fb[00002a00-0000-1000-8000-00805f9b34fb], " +
                "00001801-0000-1000-8000-00805f9b34fb[none]",
            formatted,
        )
    }
}
