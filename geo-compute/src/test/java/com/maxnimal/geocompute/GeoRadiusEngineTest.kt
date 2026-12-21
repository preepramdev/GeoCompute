package com.maxnimal.geocompute

import com.maxnimal.geocompute.core.GeoRadiusEngine
import com.maxnimal.geocompute.model.GeoPoint
import org.junit.Assert.*
import org.junit.Test

class GeoRadiusEngineTest {

    @Test
    fun `test distance between Bangkok and Chiang Mai`() {
        val bangkok = GeoPoint(13.7563, 100.5018)
        val chiangMai = GeoPoint(18.7883, 98.9853)
        
        val distance = GeoRadiusEngine.calculateDistance(bangkok, chiangMai)
        
        // Approx 583 km
        assertEquals(583000.0, distance, 1000.0) 
    }

    @Test
    fun `test distance close range`() {
        val pointA = GeoPoint(13.7563, 100.5018)
        val pointB = GeoPoint(13.7563, 100.5022)
        
        val distance = GeoRadiusEngine.calculateDistance(pointA, pointB)
        
        // Approx 43 meters
        assertEquals(43.0, distance, 2.0)
    }

    @Test
    fun `test isWithinRadius`() {
        val center = GeoPoint(13.7563, 100.5018)
        val inside = GeoPoint(13.7563, 100.5020) // Very close
        val outside = GeoPoint(18.7883, 98.9853) // Chiang Mai
        
        assertTrue(GeoRadiusEngine.isWithinRadius(center, inside, 100.0))
        assertFalse(GeoRadiusEngine.isWithinRadius(center, outside, 100000.0)) // 100km
    }

    @Test
    fun `test filterWithinRadius`() {
        val center = GeoPoint(13.7563, 100.5018)
        val points = listOf(
            GeoPoint(13.7563, 100.5019), // Inside
            GeoPoint(13.7563, 100.5020), // Inside
            GeoPoint(18.7883, 98.9853)   // Outside
        )
        
        val filtered = GeoRadiusEngine.filterWithinRadius(center, points, 500.0)
        
        assertEquals(2, filtered.size)
        assertTrue(filtered.contains(points[0]))
        assertTrue(filtered.contains(points[1]))
        assertFalse(filtered.contains(points[2]))
    }

    @Test
    fun `test distance to same point is zero`() {
        val p = GeoPoint(13.7563, 100.5018)
        assertEquals(0.0, GeoRadiusEngine.calculateDistance(p, p), 1e-9)
    }

    @Test
    fun `test antipodal points are never NaN`() {
        // half the Earth's circumference: pi * 6,371,000 m
        val half = Math.PI * 6371000.0
        listOf(
            GeoPoint(0.0, 0.0) to GeoPoint(0.0, 180.0),
            GeoPoint(45.0, 10.0) to GeoPoint(-45.0, -170.0),
            GeoPoint(90.0, 0.0) to GeoPoint(-90.0, 0.0),
            // found by search: the haversine term comes out as 1.0000000000000002 here
            GeoPoint(84.19606369634172, -177.79781438432593) to GeoPoint(-84.19606369634172, 2.2021856156740682),
            GeoPoint(28.780687564815594, -123.57111939485534) to GeoPoint(-28.780687564815594, 56.428880605144656)
        ).forEach { (a, b) ->
            val d = GeoRadiusEngine.calculateDistance(a, b)
            assertFalse("NaN for $a -> $b", d.isNaN())
            assertEquals(half, d, 1.0)
        }
    }

    @Test
    fun `test distance across the antimeridian is short`() {
        // 0.2 deg of longitude at the equator, about 22.2 km, not 359.8 deg
        val d = GeoRadiusEngine.calculateDistance(GeoPoint(0.0, 179.9), GeoPoint(0.0, -179.9))
        assertEquals(22239.0, d, 50.0)
    }

    @Test
    fun `test isWithinRadius includes the exact boundary`() {
        val a = GeoPoint(13.7563, 100.5018)
        val b = GeoPoint(13.7563, 100.5022)
        val d = GeoRadiusEngine.calculateDistance(a, b)
        assertTrue(GeoRadiusEngine.isWithinRadius(a, b, d))
        assertFalse(GeoRadiusEngine.isWithinRadius(a, b, d - 0.001))
    }

    @Test
    fun `test filterWithinRadius on empty list`() {
        assertTrue(GeoRadiusEngine.filterWithinRadius(GeoPoint(0.0, 0.0), emptyList(), 100.0).isEmpty())
    }

    // 0.01 deg x 0.01 deg at the equator is about 1112 m x 1112 m
    private val square = listOf(
        GeoPoint(0.0, 0.0), GeoPoint(0.0, 0.01), GeoPoint(0.01, 0.01), GeoPoint(0.01, 0.0)
    )

    @Test
    fun `test polygonArea ignores vertex order`() {
        val expected = 1112.0 * 1112.0
        assertEquals(expected, GeoRadiusEngine.polygonArea(square), expected * 0.01)
        assertEquals(expected, GeoRadiusEngine.polygonArea(square.reversed()), expected * 0.01)
    }

    @Test
    fun `test polygonCenter of square`() {
        val c = GeoRadiusEngine.polygonCenter(square)!!
        assertEquals(0.005, c.latitude, 1e-6)
        assertEquals(0.005, c.longitude, 1e-6)
    }

    @Test
    fun `test polygonCenter is area based not vertex average`() {
        // extra vertex on the bottom edge would pull a vertex average left; the area centroid stays put
        val c = GeoRadiusEngine.polygonCenter(
            listOf(GeoPoint(0.0, 0.0), GeoPoint(0.0, 0.0099), GeoPoint(0.0, 0.01), GeoPoint(0.01, 0.01), GeoPoint(0.01, 0.0))
        )!!
        assertEquals(0.005, c.longitude, 1e-6)
    }

    @Test
    fun `test polygonCenter null when collinear`() {
        val line = listOf(GeoPoint(0.0, 0.0), GeoPoint(0.0, 0.01), GeoPoint(0.0, 0.02))
        assertNull(GeoRadiusEngine.polygonCenter(line))
        assertEquals(0.0, GeoRadiusEngine.polygonArea(line), 1e-6)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `test polygon needs 3 vertices`() {
        GeoRadiusEngine.polygonArea(listOf(GeoPoint(0.0, 0.0), GeoPoint(1.0, 1.0)))
    }
}
