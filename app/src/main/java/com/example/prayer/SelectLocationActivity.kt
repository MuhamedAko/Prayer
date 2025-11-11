package com.example.prayer
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.prayer.databinding.ActivitySelectLocationBinding
import com.example.prayer.utility.SharedPrefs
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority

class SelectLocationActivity : AppCompatActivity() {

    private lateinit var mFusedLocationProviderClient: FusedLocationProviderClient
    private lateinit var binding: ActivitySelectLocationBinding
    private val REQUEST_CODE = 101
    private lateinit var geocoder: Geocoder

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        binding = ActivitySelectLocationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }



        geocoder = Geocoder(this)
        mFusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this)


        loadSavedLocation()
        requestPermission()

        binding.locateMeBtn.setOnClickListener {
            if (checkLocationPermission()){
                getCurrentLocation()
            }else{
                requestPermission()
            }
        }

        binding.completeBtn.setOnClickListener {
            startActivity(Intent(this@SelectLocationActivity, MainActivity::class.java))
        }

    }



    private fun requestPermission(){
        if (ActivityCompat.shouldShowRequestPermissionRationale(
            this,
                android.Manifest.permission.ACCESS_FINE_LOCATION,
        )){
            showRequestDialog()
        }else if (ActivityCompat.shouldShowRequestPermissionRationale(
            this,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        )) {
            showRequestDialog()
        }else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(android.Manifest.permission.ACCESS_COARSE_LOCATION,
                    android.Manifest.permission.ACCESS_FINE_LOCATION),
                REQUEST_CODE
            )
        }
    }


    private fun showRequestDialog() {
        AlertDialog.Builder(this).setTitle("Location Permission required!")
            .setPositiveButton("GRANT"){_,_->
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(android.Manifest.permission.ACCESS_COARSE_LOCATION,
                        android.Manifest.permission.ACCESS_FINE_LOCATION),
                    REQUEST_CODE
                )
            }.setNegativeButton("DENY"){dialog,_->
                dialog.cancel()
            }.setMessage("Location permission is required\nin order to use this feature\nproperly. please grant the\npermission.")
            .show()
    }


    private fun checkLocationPermission(): Boolean{
        return ContextCompat.checkSelfPermission(
            this,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

    }

    private fun getCurrentLocation(){
        if (!checkLocationPermission()){
            return
        }

        val locationRequest = CurrentLocationRequest.Builder()
            .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
            .setDurationMillis(10000L)
            .setMaxUpdateAgeMillis(0L)
            .build()

        mFusedLocationProviderClient.getCurrentLocation(locationRequest,null)
            .addOnSuccessListener { location ->
                if (location != null){
                    val latitude = location.latitude
                    val longitude = location.longitude

                    Toast.makeText(
                        this,
                        "latitude: $latitude\nlongitude: $longitude",
                        Toast.LENGTH_LONG
                    ).show()

                    getAddress(latitude,longitude)

                }else{
                    Toast.makeText(
                        this,
                        "Location not available. Make sure GPS is enabled.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }.addOnFailureListener { exception ->
                Toast.makeText(
                    this,
                    "Error: ${exception.message}",
                    Toast.LENGTH_LONG
                ).show()
            }

    }

    private fun getAddress(lat: Double, lon: Double) {
        try {
            val addresses = geocoder.getFromLocation(lat, lon, 1)

            if (!addresses.isNullOrEmpty()) {
                val address = addresses[0]

                val city = address.locality ?: "Unknown City"

                val country = address.countryName ?: "Unknown Country"

                saveLocation(city,country)
                binding.selectedLocationText.text = "$city/$country"

            } else {
                Toast.makeText(
                    this,
                    "Unable to get address for this location",
                    Toast.LENGTH_LONG
                ).show()
            }
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Error getting address: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun loadSavedLocation(){
        val savedLocation = SharedPrefs.getFormattedLocation(this)
        if (savedLocation!=null){
            binding.selectedLocationText.text = savedLocation
        }
    }

    private fun saveLocation(city: String,country: String){
        SharedPrefs.saveLocation(this,city,country)
    }



}