package com.example.data

enum class EzanType(
    val id: String,
    val title: String,
    val subtitle: String,
    val reciterName: String,
    val durationSec: Int = 12
) {
    MEKKE("mekke", "Mekke-i Mükerreme Ezanı", "Mescid-i Haram Üslubu", "Müezzin Şeyh Ali Mulla"),
    MEDINE("medine", "Medine-i Münevvere Ezanı", "Mescid-i Nebevi Üslubu", "Müezzin Şeyh İsam Buhari"),
    ISTANBUL("istanbul", "İstanbul Makam Ezanı", "Türk Diyanet Üslubu (Hicaz / Rast)", "İstanbul Müezzinliği"),
    HUZUR("huzur", "Yumuşak Huzur Ezanı", "Dingin ve Dinlendirici Ton", "Huzur Melodisi"),
    KLASIK_TON("klasik", "Klasik Hatırlatıcı Ses", "Kısa Melodik Bip Tonu", "Sistem Tonu")
}

data class AppSettings(
    val selectedCityId: String = "34_istanbul",
    val selectedEzanType: EzanType = EzanType.ISTANBUL,
    val isNotificationEnabled: Boolean = true,
    val isVibrationEnabled: Boolean = true,
    val preNotificationMinutes: Int = 15, // 0 = off, 15 = 15 mins before
    val enabledPrayers: Map<PrayerType, Boolean> = mapOf(
        PrayerType.IMSAK to true,
        PrayerType.GUNES to false,
        PrayerType.OGLE to true,
        PrayerType.IKINDI to true,
        PrayerType.AKSAM to true,
        PrayerType.YATSI to true
    ),
    val qadaCounts: Map<PrayerType, Int> = mapOf(
        PrayerType.IMSAK to 0,
        PrayerType.OGLE to 0,
        PrayerType.IKINDI to 0,
        PrayerType.AKSAM to 0,
        PrayerType.YATSI to 0
    )
)
