package com.example.calculator

import com.example.data.City
import com.example.data.PrayerTime
import com.example.data.PrayerType
import java.util.*
import kotlin.math.*

object PrayerCalculator {

    /**
     * Calculates prayer times for a given city and calendar date aligned with T.C. Diyanet İşleri Başkanlığı guidelines.
     */
    fun calculatePrayerTimes(city: City, calendar: Calendar = Calendar.getInstance()): List<PrayerTime> {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val julianDay = julianDay(year, month, day)
        val d = julianDay - 2451545.0

        // High precision Meeus Solar Position Algorithm
        val g = fixAngle(357.529 + 0.98560028 * d) // Mean Anomaly
        val q = fixAngle(280.459 + 0.98564736 * d) // Mean Longitude
        val L = fixAngle(q + 1.915 * dsin(g) + 0.020 * dsin(2 * g)) // Apparent Longitude

        val e = 23.439 - 0.00000036 * d // Obliquity of Ecliptic
        val declination = dasin(dsin(e) * dsin(L)) // Solar Declination

        // Right Ascension of Sun
        val ra = fixAngle(datan2(dcos(e) * dsin(L), dcos(L)))
        // Equation of Time in minutes
        var eqTime = (q - ra) * 4.0
        while (eqTime < -20) eqTime += 1440.0
        while (eqTime > 20) eqTime -= 1440.0

        // Solar Noon (UTC hours)
        val solarNoonUtc = 12.0 - (city.longitude / 15.0) - (eqTime / 60.0)

        // Local Solar Noon
        val dhuhrLocalUnadjusted = solarNoonUtc + city.timezoneOffset

        // Hour angles for Fajr (18°), Sunrise (0.833°), Asr (Standard), Maghrib (0.833°), Isha (17°)
        val fajrHA = sunAngleTime(18.0, city.latitude, declination)
        val sunriseHA = sunAngleTime(0.833, city.latitude, declination)
        val asrHA = asrTime(1, city.latitude, declination)
        val maghribHA = sunAngleTime(0.833, city.latitude, declination)
        val ishaHA = sunAngleTime(17.0, city.latitude, declination)

        // Raw local times
        val fajrRaw = dhuhrLocalUnadjusted - fajrHA
        val sunriseRaw = dhuhrLocalUnadjusted - sunriseHA
        val dhuhrRaw = dhuhrLocalUnadjusted
        val asrRaw = dhuhrLocalUnadjusted + asrHA
        val maghribRaw = dhuhrLocalUnadjusted + maghribHA
        val ishaRaw = dhuhrLocalUnadjusted + ishaHA

        // Diyanet Temkin (Safety Buffer) offsets in minutes converted to fractional hours
        val imsakTemkinMin = -2.0
        val gunesTemkinMin = -7.0
        val ogleTemkinMin = 7.0
        val ikindiTemkinMin = 5.0
        val aksamTemkinMin = 7.0
        val yatsiTemkinMin = 5.0

        val imsakFinal = fajrRaw + (imsakTemkinMin / 60.0)
        val gunesFinal = sunriseRaw + (gunesTemkinMin / 60.0)
        val ogleFinal = dhuhrRaw + (ogleTemkinMin / 60.0)
        val ikindiFinal = asrRaw + (ikindiTemkinMin / 60.0)
        val aksamFinal = maghribRaw + (aksamTemkinMin / 60.0)
        val yatsiFinal = ishaRaw + (yatsiTemkinMin / 60.0)

        val calBase = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        fun toTimestamp(timeHours: Double): Long {
            val c = calBase.clone() as Calendar
            val totalSec = round(timeHours * 3600.0).toLong()
            val hrs = (totalSec / 3600 % 24).toInt()
            val mins = (totalSec % 3600 / 60).toInt()
            c.set(Calendar.HOUR_OF_DAY, hrs.coerceIn(0, 23))
            c.set(Calendar.MINUTE, mins.coerceIn(0, 59))
            return c.timeInMillis
        }

        fun formatTime(timeHours: Double): String {
            val totalSec = round(timeHours * 3600.0).toLong()
            val h = (totalSec / 3600 % 24).toInt()
            val m = (totalSec % 3600 / 60).toInt()
            return String.format(Locale.getDefault(), "%02d:%02d", h, m)
        }

        val rawList = listOf(
            PrayerTime(PrayerType.IMSAK, formatTime(imsakFinal), toTimestamp(imsakFinal)),
            PrayerTime(PrayerType.GUNES, formatTime(gunesFinal), toTimestamp(gunesFinal)),
            PrayerTime(PrayerType.OGLE, formatTime(ogleFinal), toTimestamp(ogleFinal)),
            PrayerTime(PrayerType.IKINDI, formatTime(ikindiFinal), toTimestamp(ikindiFinal)),
            PrayerTime(PrayerType.AKSAM, formatTime(aksamFinal), toTimestamp(aksamFinal)),
            PrayerTime(PrayerType.YATSI, formatTime(yatsiFinal), toTimestamp(yatsiFinal))
        )

        val nowMs = System.currentTimeMillis()

        // Find next prayer
        var foundNext = false
        return rawList.map { prayer ->
            val isPast = nowMs > prayer.timestampMs
            val isNext = if (!isPast && !foundNext) {
                foundNext = true
                true
            } else false

            prayer.copy(isNext = isNext, isPast = isPast)
        }.let { list ->
            // If all prayers today are past, next is IMSAK of tomorrow
            if (!foundNext && list.isNotEmpty()) {
                list.mapIndexed { idx, p ->
                    if (idx == 0) p.copy(isNext = true) else p
                }
            } else list
        }
    }

    private fun sunAngleTime(angle: Double, lat: Double, declination: Double): Double {
        val num = -dsin(angle) - dsin(lat) * dsin(declination)
        val den = dcos(lat) * dcos(declination)
        val cosH = num / den
        if (cosH > 1.0) return 0.0
        if (cosH < -1.0) return 12.0
        return dacos(cosH) / 15.0
    }

    private fun asrTime(factor: Int, lat: Double, declination: Double): Double {
        val phi = Math.toRadians(lat)
        val delta = Math.toRadians(declination)
        val tanDiff = tan(abs(phi - delta))
        val acotVal = atan(1.0 / (factor + tanDiff))
        val cosH = (sin(acotVal) - sin(phi) * sin(delta)) / (cos(phi) * cos(delta))
        if (cosH > 1.0) return 0.0
        if (cosH < -1.0) return 12.0
        return Math.toDegrees(acos(cosH)) / 15.0
    }

    private fun julianDay(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun fixAngle(angle: Double): Double {
        val a = angle % 360.0
        return if (a < 0) a + 360.0 else a
    }

    private fun fixHour(hour: Double): Double {
        val h = hour % 24.0
        return if (h < 0) h + 24.0 else h
    }

    private fun dsin(degree: Double) = sin(Math.toRadians(degree))
    private fun dcos(degree: Double) = cos(Math.toRadians(degree))
    private fun dasin(x: Double) = Math.toDegrees(asin(x))
    private fun dacos(x: Double) = Math.toDegrees(acos(x))
    private fun datan2(y: Double, x: Double) = Math.toDegrees(atan2(y, x))
}
