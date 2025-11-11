package com.example.prayer.model


data class PrayerResponse(
    val data: List<PrayerData>
)

data class PrayerData(
    val date: DateInfo,
    val timings:Timings
)

data class DateInfo(
    val readable: String
)

data class Timings(
    val  Fajr: String,
    val  Sunrise: String,
    val  Dhuhr: String,
    val  Asr: String,
    val  Maghrib: String,
    val  Isha: String,
)










