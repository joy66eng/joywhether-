package com.example.assignment3

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.assignment3.api.AtmosphericDataService
import com.example.assignment3.data.AtmosphericDataModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var searchInputField: EditText
    private lateinit var submitQueryButton: Button
    private lateinit var dataFetchProgress: ProgressBar
    private lateinit var statusMessageDisplay: TextView
    private lateinit var primaryDataCard: CardView
    private lateinit var detailsPanel: android.view.View
    
    // Weather info views
    private lateinit var cityNameTextView: TextView
    private lateinit var countryTextView: TextView
    private lateinit var temperatureTextView: TextView
    private lateinit var weatherDescriptionTextView: TextView
    private lateinit var feelsLikeTextView: TextView
    private lateinit var weatherIconImageView: ImageView
    
    // Details views
    private lateinit var humidityTextView: TextView
    private lateinit var pressureTextView: TextView
    private lateinit var windSpeedTextView: TextView
    private lateinit var cloudinessTextView: TextView
    private lateinit var minTempTextView: TextView
    private lateinit var maxTempTextView: TextView
    
    private lateinit var atmosphericDataService: AtmosphericDataService
    // Weatherstack API credentials - Updated for dark theme version
    private val API_KEY = "e6898ebed4a57d66dc8924b6df8aeb17"
    private val BASE_URL = "https://api.weatherstack.com/"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        setupUIElements()
        initializeAPIConnection()
        configureSearchListeners()
        
        // Load default city on app start
        fetchAtmosphericData("London")
    }

    /**
     * Initialize and bind all UI components to their corresponding view IDs
     */
    private fun setupUIElements() {
        searchInputField = findViewById(R.id.searchEditText)
        submitQueryButton = findViewById(R.id.searchButton)
        dataFetchProgress = findViewById(R.id.loadingProgressBar)
        statusMessageDisplay = findViewById(R.id.errorTextView)
        primaryDataCard = findViewById(R.id.mainWeatherCard)
        detailsPanel = findViewById(R.id.detailsContainer)
        
        cityNameTextView = findViewById(R.id.cityNameTextView)
        countryTextView = findViewById(R.id.countryTextView)
        temperatureTextView = findViewById(R.id.temperatureTextView)
        weatherDescriptionTextView = findViewById(R.id.weatherDescriptionTextView)
        feelsLikeTextView = findViewById(R.id.feelsLikeTextView)
        weatherIconImageView = findViewById(R.id.weatherIconImageView)
        
        humidityTextView = findViewById(R.id.humidityTextView)
        pressureTextView = findViewById(R.id.pressureTextView)
        windSpeedTextView = findViewById(R.id.windSpeedTextView)
        cloudinessTextView = findViewById(R.id.cloudinessTextView)
        minTempTextView = findViewById(R.id.minTempTextView)
        maxTempTextView = findViewById(R.id.maxTempTextView)
    }

    /**
     * Initialize Retrofit HTTP client for API communication
     */
    private fun initializeAPIConnection() {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        
        atmosphericDataService = retrofit.create(AtmosphericDataService::class.java)
    }

    /**
     * Configure event handlers for user interactions
     */
    private fun configureSearchListeners() {
        submitQueryButton.setOnClickListener {
            val cityName = searchInputField.text.toString().trim()
            if (cityName.isEmpty()) {
                Toast.makeText(
                    this,
                    getString(R.string.please_enter_city),
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                fetchAtmosphericData(cityName)
            }
        }
        
        // Allow search on keyboard Enter
        searchInputField.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH) {
                submitQueryButton.performClick()
                true
            } else {
                false
            }
        }
    }

    /**
     * Fetch atmospheric data from API for specified location
     * @param cityName Name of city to retrieve data for
     */
    private fun fetchAtmosphericData(cityName: String) {
        lifecycleScope.launch {
            try {
                displayLoadingState(true)
                clearErrorMessage()
                
                val responseData = withContext(Dispatchers.IO) {
                    atmosphericDataService.retrieveAtmosphericDataByCity(API_KEY, cityName)
                }
                
                displayAtmosphericData(responseData)
                displayLoadingState(false)
                
            } catch (e: Exception) {
                displayLoadingState(false)
                val errorMsg = if (e.message?.contains("401") == true || e.message?.contains("unauthorized") == true) {
                    "API Key is invalid or expired"
                } else {
                    "${getString(R.string.error_fetching_weather)}: ${e.message}"
                }
                displayErrorMessage(errorMsg)
                primaryDataCard.visibility = android.view.View.GONE
                detailsPanel.visibility = android.view.View.GONE
            }
        }
    }

    /**
     * Update UI to display atmospheric and location information
     * @param response AtmosphericDataModel containing weather and location data from API
     */
    private fun displayAtmosphericData(response: AtmosphericDataModel) {
        // Main weather info from Weatherstack API
        cityNameTextView.text = response.locationData.cityName
        countryTextView.text = response.locationData.country
        
        temperatureTextView.text = response.atmosphericConditions.temperature.toString()
        
        val description = response.atmosphericConditions.weatherDescriptions.firstOrNull()?.replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
        } ?: "N/A"
        weatherDescriptionTextView.text = description
        
        feelsLikeTextView.text = "Feels like ${response.atmosphericConditions.feelslike}°C"
        
        // Load weather icon from Weatherstack
        val iconUrl = response.atmosphericConditions.weatherIcons.firstOrNull()
        if (!iconUrl.isNullOrEmpty()) {
            Glide.with(this)
                .load(iconUrl)
                .into(weatherIconImageView)
        }
        
        // Details
        humidityTextView.text = "${response.atmosphericConditions.humidity}%"
        pressureTextView.text = "${response.atmosphericConditions.pressure} mb"
        windSpeedTextView.text = "${response.atmosphericConditions.windSpeed} km/h"
        cloudinessTextView.text = "${response.atmosphericConditions.cloudcover}%"
        minTempTextView.text = "Min: ${response.atmosphericConditions.temperature}°C"
        maxTempTextView.text = "Max: ${response.atmosphericConditions.temperature}°C"
        
        // Show cards
        primaryDataCard.visibility = android.view.View.VISIBLE
        detailsPanel.visibility = android.view.View.VISIBLE
        
        // Clear search field
        searchInputField.text.clear()
    }

    /**
     * Display or hide loading progress indicator
     * @param show true to display loading state, false to hide
     */
    private fun displayLoadingState(show: Boolean) {
        dataFetchProgress.visibility = if (show) android.view.View.VISIBLE else android.view.View.GONE
    }

    /**
     * Display error message to user
     * @param message Error message text to display
     */
    private fun displayErrorMessage(message: String) {
        statusMessageDisplay.text = message
        statusMessageDisplay.visibility = android.view.View.VISIBLE
    }

    /**
     * Clear any displayed error message
     */
    private fun clearErrorMessage() {
        statusMessageDisplay.visibility = android.view.View.GONE
    }
}
