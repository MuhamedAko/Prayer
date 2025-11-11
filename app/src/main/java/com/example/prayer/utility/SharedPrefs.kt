package com.example.prayer.utility

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

object SharedPrefs {

    private const val PREFS_NAME = "LocationPrefs"
    private const val PREF_CITY = "city"
    private const val PREF_COUNTRY = "country"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun saveLocation(context: Context, city: String, country: String) {
        getPrefs(context).edit {
            putString(PREF_CITY, city)
            putString(PREF_COUNTRY, country)
        }
    }

    fun getCity(context: Context): String? {
        return getPrefs(context).getString(PREF_CITY, null)
    }

    fun getCountry(context: Context): String? {
        return getPrefs(context).getString(PREF_COUNTRY, null)
    }

    fun getFormattedLocation(context: Context): String? {
        val city = getCity(context)
        val country = getCountry(context)

        return if (city != null && country != null) {
            "$city/$country"
        } else {
            null
        }
    }

    fun hasLocation(context: Context): Boolean {
        return getCity(context) != null && getCountry(context) != null
    }

    fun clearLocation(context: Context) {
        val editor = getPrefs(context).edit()
        editor.remove(PREF_CITY)
        editor.remove(PREF_COUNTRY)
        editor.apply()
    }
}