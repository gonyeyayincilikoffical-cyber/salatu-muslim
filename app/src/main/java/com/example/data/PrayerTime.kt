package com.example.data

data class City(
    val id: String,
    val name: String,
    val state: String = "",
    val country: String = "Türkiye",
    val latitude: Double,
    val longitude: Double,
    val timezoneOffset: Double = 3.0 // UTC+3 for Turkey
)

data class PrayerTime(
    val type: PrayerType,
    val timeFormatted: String, // e.g. "05:12"
    val timestampMs: Long,
    val isNext: Boolean = false,
    val isPast: Boolean = false
)

enum class PrayerType(
    val turkishName: String,
    val englishName: String,
    val iconName: String,
    val description: String
) {
    IMSAK("İmsak", "Fajr", "nightlight", "Sabah ezanı ve oruç başlangıç vakti"),
    GUNES("Güneş", "Sunrise", "wb_sunny", "Güneş doğuş vakti, kerahat vakti başlangıcı"),
    OGLE("Öğle", "Dhuhr", "sunny", "Güneşin tepe noktasından geçiş vakti"),
    IKINDI("İkindi", "Asr", "wb_twilight", "Gölgenin nesne boyuna ulaştığı vakit"),
    AKSAM("Akşam", "Maghrib", "nights_stay", "Güneşin batış vakti ve iftar zamanı"),
    YATSI("Yatsı", "Isha", "bedtime", "Gece ibadeti ve yatsı namazı vakti")
}
