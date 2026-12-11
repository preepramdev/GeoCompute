package com.maxnimal.geocompute.utils

import java.util.Locale

/**
 * Extension functions for Double representing meters.
 */

fun Double.toKilometers(): Double = this / 1000.0

fun Double.toMiles(): Double = this / 1609.344

/** Area conversions: the receiver is square meters (e.g. from `polygonArea`). */

fun Double.toSquareKilometers(): Double = this / 1_000_000.0

fun Double.toHectares(): Double = this / 10_000.0

fun Double.toRai(): Double = this / 1_600.0

fun Double.toSquareFeet(): Double = this / 0.09290304

fun Double.toAcres(): Double = this / 4046.8564224

fun Double.toSquareMiles(): Double = this / 2_589_988.110336

/**
 * Formats the distance into a readable string.
 * If < 1000m, returns "X.XX m".
 * If >= 1000m, returns "X.XX km".
 */
fun Double.toReadableDistance(digits: Int = 2): String {
    return if (this < 1000.0) {
        String.format(Locale.US, "%.${digits}f m", this)
    } else {
        String.format(Locale.US, "%.${digits}f km", this.toKilometers())
    }
}
