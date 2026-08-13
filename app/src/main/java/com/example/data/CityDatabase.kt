package com.example.data

object CityDatabase {
    val cities = listOf(
        City("34_istanbul", "İstanbul", "Marmara", "Türkiye", 41.0082, 28.9784, 3.0),
        City("06_ankara", "Ankara", "İç Anadolu", "Türkiye", 39.9334, 32.8597, 3.0),
        City("35_izmir", "İzmir", "Ege", "Türkiye", 38.4237, 27.1428, 3.0),
        City("16_bursa", "Bursa", "Marmara", "Türkiye", 40.1885, 29.0610, 3.0),
        City("07_antalya", "Antalya", "Akdeniz", "Türkiye", 36.8969, 30.7133, 3.0),
        City("01_adana", "Adana", "Akdeniz", "Türkiye", 37.0000, 35.3213, 3.0),
        City("42_konya", "Konya", "İç Anadolu", "Türkiye", 37.8746, 32.4932, 3.0),
        City("27_gaziantep", "Gaziantep", "Güneydoğu Anadolu", "Türkiye", 37.0662, 37.3833, 3.0),
        City("63_sanliurfa", "Şanlıurfa", "Güneydoğu Anadolu", "Türkiye", 37.1674, 38.7954, 3.0),
        City("41_kocaeli", "Kocaeli (İzmit)", "Marmara", "Türkiye", 40.7654, 29.9408, 3.0),
        City("33_mersin", "Mersin", "Akdeniz", "Türkiye", 36.8121, 34.6415, 3.0),
        City("21_diyarbakir", "Diyarbakır", "Güneydoğu Anadolu", "Türkiye", 37.9144, 40.2306, 3.0),
        City("31_hatay", "Hatay (Antakya)", "Akdeniz", "Türkiye", 36.2023, 36.1613, 3.0),
        City("45_manisa", "Manisa", "Ege", "Türkiye", 38.6191, 27.4289, 3.0),
        City("38_kayseri", "Kayseri", "İç Anadolu", "Türkiye", 38.7205, 35.4826, 3.0),
        City("55_samsun", "Samsun", "Karadeniz", "Türkiye", 41.2928, 36.3313, 3.0),
        City("10_balikesir", "Balıkesir", "Marmara", "Türkiye", 39.6484, 27.8826, 3.0),
        City("46_kahramanmaras", "Kahramanmaraş", "Akdeniz", "Türkiye", 37.5858, 36.9371, 3.0),
        City("65_van", "Van", "Doğu Anadolu", "Türkiye", 38.4891, 43.4089, 3.0),
        City("09_aydin", "Aydın", "Ege", "Türkiye", 37.8560, 27.8416, 3.0),
        City("20_denizli", "Denizli", "Ege", "Türkiye", 37.7765, 29.0864, 3.0),
        City("54_sakarya", "Sakarya (Adapazarı)", "Marmara", "Türkiye", 40.7569, 30.3783, 3.0),
        City("25_erzurum", "Erzurum", "Doğu Anadolu", "Türkiye", 39.9043, 41.2679, 3.0),
        City("48_mugla", "Muğla", "Ege", "Türkiye", 37.2153, 28.3636, 3.0),
        City("26_eskisehir", "Eskişehir", "İç Anadolu", "Türkiye", 39.7767, 30.5206, 3.0),
        City("47_mardin", "Mardin", "Güneydoğu Anadolu", "Türkiye", 37.3212, 40.7245, 3.0),
        City("61_trabzon", "Trabzon", "Karadeniz", "Türkiye", 41.0027, 39.7168, 3.0),
        City("44_malatya", "Malatya", "Doğu Anadolu", "Türkiye", 38.3552, 38.3095, 3.0),
        City("52_ordu", "Ordu", "Karadeniz", "Türkiye", 40.9839, 37.8764, 3.0),
        City("03_afyon", "Afyonkarahisar", "Ege", "Türkiye", 38.7507, 30.5567, 3.0),
        City("53_rize", "Rize", "Karadeniz", "Türkiye", 41.0201, 40.5234, 3.0),
        City("58_sivas", "Sivas", "İç Anadolu", "Türkiye", 39.7477, 37.0179, 3.0),
        City("19_corum", "Çorum", "Karadeniz", "Türkiye", 40.5506, 34.9556, 3.0),
        City("23_elazig", "Elazığ", "Doğu Anadolu", "Türkiye", 38.6810, 39.2264, 3.0),
        City("32_isparta", "Isparta", "Akdeniz", "Türkiye", 37.7648, 30.5566, 3.0),
        City("14_bolu", "Bolu", "Karadeniz", "Türkiye", 40.7358, 31.6061, 3.0),
        City("17_canakkale", "Çanakkale", "Marmara", "Türkiye", 40.1553, 26.4142, 3.0),

        // World Cities
        City("world_mekke", "Mekke-i Mükerreme", "Hicaz", "Suudi Arabistan", 21.4225, 39.8262, 3.0),
        City("world_medine", "Medine-i Münevvere", "Hicaz", "Suudi Arabistan", 24.5247, 39.5692, 3.0),
        City("world_kudus", "Kudüs-ü Şerif", "Filistin", "Filistin", 31.7683, 35.2137, 2.0),
        City("world_baku", "Bakü", "Absheron", "Azerbaycan", 40.4093, 49.8671, 4.0),
        City("world_tashkent", "Taşkent", "Taşkent", "Özbekistan", 41.2995, 69.2401, 5.0),
        City("world_london", "Londra", "England", "İngiltere", 51.5074, -0.1278, 1.0),
        City("world_berlin", "Berlin", "Brandenburg", "Almanya", 52.5200, 13.4050, 2.0),
        City("world_paris", "Paris", "Île-de-France", "Fransa", 48.8566, 2.3522, 2.0),
        City("world_newyork", "New York", "NY", "ABD", 40.7128, -74.0060, -4.0),
        City("world_tokyo", "Tokyo", "Kanto", "Japonya", 35.6762, 139.6503, 9.0)
    )

    fun getCityById(id: String): City {
        return cities.find { it.id == id } ?: cities.first()
    }
}
