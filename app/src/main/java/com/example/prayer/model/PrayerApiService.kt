package com.example.prayer.model

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface PrayerApiService {

    @GET("timingsByCity/{date}")
    suspend fun getPrayerTimes(@Path("date") date: String, @Query("city") city: String, @Query("country") country: String, @Query("method") method: Int)
    : Response<PrayerResponse>

}