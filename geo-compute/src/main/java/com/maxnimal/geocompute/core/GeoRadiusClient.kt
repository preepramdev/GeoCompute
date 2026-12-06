package com.maxnimal.geocompute.core

import com.maxnimal.geocompute.model.GeoPoint

/**
 * Interface for the GeoRadius client.
 */
interface GeoRadiusClient {
    /**
     * Calculates the distance between two points in meters.
     */
    fun calculateDistance(start: GeoPoint, end: GeoPoint): Double

    /**
     * Checks if a target point is within a given radius from a center point.
     */
    fun isWithinRadius(center: GeoPoint, target: GeoPoint, radiusInMeters: Double): Boolean

    /**
     * Filters a list of target points that are within a given radius from a center point.
     */
    fun filterWithinRadius(center: GeoPoint, targets: List<GeoPoint>, radiusInMeters: Double): List<GeoPoint>

    /**
     * Area of a polygon in square meters. [vertices] are the corners in boundary order
     * (clockwise or not); do not repeat the first point at the end.
     * Planar approximation: fine for city/province-sized polygons, not for ones crossing
     * the antimeridian or spanning continents. Throws if fewer than 3 vertices.
     */
    fun polygonArea(vertices: List<GeoPoint>): Double

    /**
     * Area centroid of a polygon, or null if its area is zero (all vertices collinear).
     * For concave polygons the centroid may lie outside the polygon.
     * Same input rules and approximation as [polygonArea].
     */
    fun polygonCenter(vertices: List<GeoPoint>): GeoPoint?
}
