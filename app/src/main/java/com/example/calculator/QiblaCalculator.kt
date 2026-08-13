package com.example.calculator

import kotlin.math.*

object QiblaCalculator {
    private const val MECCA_LAT = 21.4225
    private const val MECCA_LON = 39.8262
    private const val EARTH_RADIUS_KM = 6371.0

    /**
     * Calculates Qibla direction in degrees clockwise from True North (0° = North, 90° = East, etc.)
     */
    fun calculateQiblaDirection(latitude: Double, longitude: Double): Double {
        val latRad = Math.toRadians(latitude)
        val meccaLatRad = Math.toRadians(MECCA_LAT)
        val deltaLonRad = Math.toRadians(MECCA_LON - longitude)

        val y = sin(deltaLonRad)
        val x = cos(latRad) * tan(meccaLatRad) - sin(latRad) * cos(deltaLonRad)

        var qiblaRad = atan2(y, x)
        var qiblaDeg = Math.toDegrees(qiblaRad)

        return (qiblaDeg + 360.0) % 360.0
    }

    /**
     * Calculates distance to Kaaba in kilometers
     */
    fun calculateDistanceToMecca(latitude: Double, longitude: Double): Double {
        val dLat = Math.toRadians(MECCA_LAT - latitude)
        val dLon = Math.toRadians(MECCA_LON - longitude)

        val lat1 = Math.toRadians(latitude)
        val lat2 = Math.toRadians(MECCA_LAT)

        val a = sin(dLat / 2).pow(2) + sin(dLon / 2).pow(2) * cos(lat1) * cos(lat2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))

        return EARTH_RADIUS_KM * c
    }
}
