package dev.tvsopen.protocol

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import dev.tvsopen.session.reduce
import org.junit.Test

/** Frames from a Ntorq 150 hybrid console, logged 2026-12-21. */
class NtorqSxRecordsTest {
    private fun hex(s: String) = s.split(" ").map { it.toInt(16).toByte() }.toByteArray()
    private val driver = NtorqDriver(VehicleModel.NTORQ)

    @Test
    fun `0x16 gives top speed and no 0-60`() {
        val d = driver.decode(hex("5A 16 00 00 00 00 00 00 4F 00 5B 00 00 09 58 01 00 00 00 FF"))
        assertEquals(91L, d?.field(Field.TOP_SPEED))
        assertNull(d?.field(Field.TIME_60KMPH))
    }

    @Test
    fun `0x10 does not overwrite them with zero`() {
        val d = driver.decode(hex("5A 10 00 00 08 60 55 00 00 00 14 52 00 00 00 00 EC 00 00 FF"))
        assertNull(d?.field(Field.TOP_SPEED))
        assertNull(d?.field(Field.TIME_60KMPH))
        assertEquals(2144L, d?.field(Field.ODOMETER))
    }

    @Test
    fun `best 0-60 keeps the fastest valid run and ignores the 15 s timeout`() {
        fun run(tenths: Int) = driver.decode(
            hex("5A 10 3C 00 08 60 55 00 00 00 14 50 00 %02X 00 00 EC 08 00 FF".format(tenths)),
        )!!
        var t = dev.tvsopen.session.Telemetry()
        for (v in listOf(103, 75, 150, 90, 0)) {
            t = t.reduce(run(v), true, 1L)
        }
        assertEquals(7.5, t.bestRun60Sec!!, 0.001)
    }
}
