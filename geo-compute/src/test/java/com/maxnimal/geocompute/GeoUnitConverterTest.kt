package com.maxnimal.geocompute

import com.maxnimal.geocompute.utils.*
import org.junit.Assert.assertEquals
import org.junit.Test

class GeoUnitConverterTest {

    @Test
    fun `test conversion to kilometers`() {
        val meters = 1500.0
        assertEquals(1.5, meters.toKilometers(), 0.001)
    }

    @Test
    fun `test conversion to miles`() {
        val meters = 1609.344
        assertEquals(1.0, meters.toMiles(), 0.001)
    }

    @Test
    fun `test area conversions`() {
        assertEquals(2.0, 2_000_000.0.toSquareKilometers(), 1e-9)
        assertEquals(3.0, 30_000.0.toHectares(), 1e-9)
        assertEquals(2.0, 3_200.0.toRai(), 1e-9)
        assertEquals(1.0, 0.09290304.toSquareFeet(), 1e-9)
        assertEquals(1.0, 4046.8564224.toAcres(), 1e-9)
        assertEquals(1.0, 2_589_988.110336.toSquareMiles(), 1e-9)
    }

    @Test
    fun `test toReadableDistance below 1km`() {
        val meters = 450.0
        assertEquals("450.00 m", meters.toReadableDistance())
    }

    @Test
    fun `test toReadableDistance above 1km`() {
        val meters = 1250.0
        assertEquals("1.25 km", meters.toReadableDistance())
    }

    @Test
    fun `test toReadableDistance with custom digits`() {
        val meters = 1234.567
        assertEquals("1.235 km", meters.toReadableDistance(3))
    }
}
