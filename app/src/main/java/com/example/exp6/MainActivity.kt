package com.example.exp6 // Ensure this matches your package

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.material3.FabPosition
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.exp6.api.RetrofitInstance
import kotlinx.coroutines.launch
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
class MainActivity : AppCompatActivity() {
    private val API_KEY = "c3231d43500cb38b805a4ccc3b2e8293"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        // Inside onCreate, after setContentView
        val mainLayout = findViewById<View>(R.id.main_root_layout) // Make sure your top XML tag has this ID
        ViewCompat.setOnApplyWindowInsetsListener(mainLayout) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val spinner = findViewById<Spinner>(R.id.citySpinner)
        val tvCity = findViewById<TextView>(R.id.tvCityName)
        val tvTemp = findViewById<TextView>(R.id.tvTemp)
        val tvDesc = findViewById<TextView>(R.id.tvDescription)
        val tvFeels = findViewById<TextView>(R.id.tvFeelsLike)
        val tvWind = findViewById<TextView>(R.id.tvWind)
        val ivIcon = findViewById<ImageView>(R.id.ivWeatherIcon)

        // Dropdown Items
        val cities = arrayOf("Mumbai", "Kalyan","Dombivli","Pune", "Nagpur", "Ooty", "Delhi","Chennai","Goa",)
        val adapter = object:ArrayAdapter<String>(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            cities){
            override fun getView(position: Int, convertView: android.view.View?, parent: android.view.ViewGroup): android.view.View {
                val view = super.getView(position, convertView, parent)
                (view as android.widget.TextView).setTextColor(android.graphics.Color.BLACK) // Collapsed text color
                return view
            }
        }
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        // Listen for selection changes
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val city = cities[position]
                fetchWeather(city, tvCity, tvTemp, tvDesc, tvFeels, tvWind, ivIcon)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }
    private fun fetchWeather(
        city: String, tvCity: TextView, tvTemp: TextView,
        tvDesc: TextView, tvFeels: TextView, tvWind: TextView, ivIcon: ImageView
    ) {
        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.getWeather(city, API_KEY)

                // Update UI with API data
                tvCity.text = response.name
                tvTemp.text = "${response.main.temp.toInt()}°C"
                tvFeels.text = "${response.main.feels_like.toInt()}°C"
                tvWind.text = "${response.wind.speed} m/s"
                tvDesc.text = response.weather[0].description

                // Load Weather Icon using Glide
                val iconCode = response.weather[0].icon
                val iconUrl = "https://openweathermap.org/img/wn/$iconCode@4x.png"

                Glide.with(this@MainActivity)
                    .load(iconUrl)
                    .placeholder(android.R.drawable.progress_indeterminate_horizontal)
                    .into(ivIcon)

            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Network Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}