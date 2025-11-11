package com.example.prayer

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.prayer.databinding.ActivityMainBinding
import com.example.prayer.model.PrayerResponse
import com.example.prayer.model.RetrofitClient
import com.example.prayer.utility.SharedPrefs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val TAG = "MainActivity"
    private var countDownTimer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.goToSelectLocationActivityBtn.setOnClickListener {
            startActivity(Intent(this, SelectLocationActivity::class.java))
        }

        if (!SharedPrefs.hasLocation(this)) {
            val intent = Intent(this, SelectLocationActivity::class.java)
            startActivity(intent)
            finish()
            return
        }

        val city = SharedPrefs.getCity(this)
        val country = SharedPrefs.getCountry(this)
        binding.locationMainActivityTextView.text = "$city/$country"

        fetchPrayerTimes()
    }

    private fun fetchPrayerTimes() {
        val city = SharedPrefs.getCity(this)
        val country = SharedPrefs.getCountry(this)

        if (city!!.isEmpty() || country!!.isEmpty()) {
            Toast.makeText(this, "Location not set properly", Toast.LENGTH_SHORT).show()
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val today = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
                    .format(Calendar.getInstance().time)

                val response = RetrofitClient.apiService.getPrayerTimes(today, city, country, 7)

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && response.body() != null) {
                        val prayerResponse = response.body()!!
                        updatePrayerTimesUI(prayerResponse)
                        startCountdown(prayerResponse)
                    } else {
                        val errorMessage = "Failed to fetch prayer times. Code: ${response.code()}"
                        Toast.makeText(this@MainActivity, errorMessage, Toast.LENGTH_SHORT).show()
                        Log.e(TAG, errorMessage)
                    }
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@MainActivity,
                        "Error: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                    Log.e(TAG, "Error fetching prayer times", e)
                }
            }
        }
    }

    private fun updatePrayerTimesUI(prayerResponse: PrayerResponse) {
        val timings = prayerResponse.data.timings
        binding.tvFajrTime.text = timings.fajr
        binding.tvSunriseTime.text = timings.sunrise
        binding.tvDhuhrTime.text = timings.dhuhr
        binding.tvAsrTime.text = timings.asr
        binding.tvMaghribTime.text = timings.maghrib
        binding.tvIshaTime.text = timings.isha
    }

    private fun startCountdown(prayerResponse: PrayerResponse) {
        val timings = prayerResponse.data.timings

        // List of prayer times with their names
        val prayerTimes = listOf(
            Pair("Fajr", timings.fajr),
            Pair("Dhuhr", timings.dhuhr),
            Pair("Asr", timings.asr),
            Pair("Maghrib", timings.maghrib),
            Pair("Isha", timings.isha)
        )

        val currentTime = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

        // Find the next prayer
        var nextPrayer: Pair<String, String>? = null
        var millisToNextPrayer: Long = 0

        for (prayer in prayerTimes) {
            val prayerTime = Calendar.getInstance()
            val time = dateFormat.parse(prayer.second.split(" ")[0]) // Remove (IRST) or timezone info
            if (time != null) {
                prayerTime.set(Calendar.HOUR_OF_DAY, time.hours)
                prayerTime.set(Calendar.MINUTE, time.minutes)
                prayerTime.set(Calendar.SECOND, 0)

                if (prayerTime.after(currentTime)) {
                    nextPrayer = prayer
                    millisToNextPrayer = prayerTime.timeInMillis - currentTime.timeInMillis
                    break
                }
            }
        }

        // If no prayer found today, set to Fajr tomorrow
        if (nextPrayer == null) {
            nextPrayer = prayerTimes[0]
            val fajrTime = Calendar.getInstance()
            val time = dateFormat.parse(nextPrayer.second.split(" ")[0])
            if (time != null) {
                fajrTime.set(Calendar.HOUR_OF_DAY, time.hours)
                fajrTime.set(Calendar.MINUTE, time.minutes)
                fajrTime.set(Calendar.SECOND, 0)
                fajrTime.add(Calendar.DAY_OF_MONTH, 1)
                millisToNextPrayer = fajrTime.timeInMillis - currentTime.timeInMillis
            }
        }

        // Update UI with next prayer name
        binding.tvCurrentPrayer.text = nextPrayer.first

        // Cancel existing timer if any
        countDownTimer?.cancel()

        // Start countdown timer
        countDownTimer = object : CountDownTimer(millisToNextPrayer, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val hours = TimeUnit.MILLISECONDS.toHours(millisUntilFinished)
                val minutes = TimeUnit.MILLISECONDS.toMinutes(millisUntilFinished) % 60
                val seconds = TimeUnit.MILLISECONDS.toSeconds(millisUntilFinished) % 60

                binding.tvCountdown.text = String.format(
                    Locale.getDefault(),
                    "%02d:%02d:%02d",
                    hours,
                    minutes,
                    seconds
                )
            }

            override fun onFinish() {
                binding.tvCountdown.text = "00:00:00"
                // Refresh prayer times and restart countdown
                fetchPrayerTimes()
            }
        }.start()
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }
}