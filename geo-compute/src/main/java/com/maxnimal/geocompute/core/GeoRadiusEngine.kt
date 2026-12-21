package com.maxnimal.geocompute.core

import com.maxnimal.geocompute.model.GeoPoint
import kotlin.math.*

/**
 * Implementation of [GeoRadiusClient] using the Haversine formula.
 */
object GeoRadiusEngine : GeoRadiusClient {

    private const val EARTH_RADIUS_METERS = 6371000.0

    override fun calculateDistance(start: GeoPoint, end: GeoPoint): Double {
        val lat1 = Math.toRadians(start.latitude)
        val lon1 = Math.toRadians(start.longitude)
        val lat2 = Math.toRadians(end.latitude)
        val lon2 = Math.toRadians(end.longitude)

        val dLat = lat2 - lat1
        val dLon = lon2 - lon1

        // coerce: rounding can push `a` slightly past 1 for near-antipodal points, making sqrt(1 - a) NaN
        val a = (sin(dLat / 2).pow(2) +
                cos(lat1) * cos(lat2) *
                sin(dLon / 2).pow(2)).coerceIn(0.0, 1.0)

        val c = 2 * atan2(sqrt(a), sqrt(1 - a))

        return EARTH_RADIUS_METERS * c
    }

    override fun isWithinRadius(center: GeoPoint, target: GeoPoint, radiusInMeters: Double): Boolean {
        return calculateDistance(center, target) <= radiusInMeters
    }

    override fun filterWithinRadius(
        center: GeoPoint,
        targets: List<GeoPoint>,
        radiusInMeters: Double
    ): List<GeoPoint> {
        return targets.filter { isWithinRadius(center, it, radiusInMeters) }
    }

    override fun polygonArea(vertices: List<GeoPoint>): Double {
        val p = project(vertices)
        return abs(p.indices.sumOf { cross(p[it], p[(it + 1) % p.size]) }) / 2
    }

    override fun polygonCenter(vertices: List<GeoPoint>): GeoPoint? {
        val p = project(vertices)
        var a = 0.0
        var cx = 0.0
        var cy = 0.0
        for (i in p.indices) {
            val q = p[i]
            val r = p[(i + 1) % p.size]
            val c = cross(q, r)
            a += c
            cx += (q[0] + r[0]) * c
            cy += (q[1] + r[1]) * c
        }
        if (a == 0.0) return null
        val origin = vertices[0]
        val cosLat = cosMeanLat(vertices)
        return GeoPoint(
            origin.latitude + Math.toDegrees(cy / (3 * a) / EARTH_RADIUS_METERS),
            origin.longitude + Math.toDegrees(cx / (3 * a) / (EARTH_RADIUS_METERS * cosLat))
        )
    }

    private fun cosMeanLat(vertices: List<GeoPoint>) =
        cos(Math.toRadians(vertices.map { it.latitude }.average()))

    // shortcut: equirectangular projection around the first vertex, wrong near the poles or across the antimeridian; use a spherical method if that's needed
    private fun project(vertices: List<GeoPoint>): List<DoubleArray> {
        require(vertices.size >= 3) { "A polygon needs at least 3 vertices" }
        val origin = vertices[0]
        val cosLat = cosMeanLat(vertices)
        return vertices.map {
            doubleArrayOf(
                EARTH_RADIUS_METERS * Math.toRadians(it.longitude - origin.longitude) * cosLat,
                EARTH_RADIUS_METERS * Math.toRadians(it.latitude - origin.latitude)
            )
        }
    }

    private fun cross(p: DoubleArray, q: DoubleArray) = p[0] * q[1] - q[0] * p[1]
}
