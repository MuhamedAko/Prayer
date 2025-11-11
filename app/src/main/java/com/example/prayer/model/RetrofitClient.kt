package com.example.prayer.model

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private const val BASE_URL = "https://api.aladhan.com/v1/"

    // Retrofit instance
    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    // API Service instance
    val apiService: PrayerApiService by lazy {
        retrofit.create(PrayerApiService::class.java)
    }

}