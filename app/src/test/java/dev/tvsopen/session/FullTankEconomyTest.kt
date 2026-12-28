package dev.tvsopen.session

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FullTankEconomyTest {
    @Test
    fun `the first fill only sets the starting point`() {
        assertEquals(FillState(224.7), FillState().afterFill(224.7, 4.0))
    }

    @Test
    fun `the next fill divides distance by litres`() {
        val next = FillState(200.0).afterFill(350.0, 3.0)!!
        assertEquals(50.0, next.kmpl!!, 0.001)
        assertEquals(350.0, next.odometerKm!!, 0.001)
    }

    @Test
    fun `impossible entries are refused`() {
        val start = FillState(200.0)
        assertNull(start.afterFill(200.0, 3.0))
        assertNull(start.afterFill(150.0, 3.0))
        assertNull(start.afterFill(350.0, 0.0))
        assertNull(start.afterFill(350.0, null))
    }
}
