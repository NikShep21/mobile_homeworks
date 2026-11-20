package com.example.currentweatherdatabinding

import android.net.Uri
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.currentweatherdatabinding.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

data class Weather(
    val city: String,
    val temperature: Double,
    val description: String,
    val clouds: Int,
    val windSpeed: Double,
    val windDirection: Int
) {
    val cloudAlpha: Float get() = (clouds + 30) / 130f
}

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        binding.updateButton.setOnClickListener {
            val city = binding.cityInput.text.toString().trim()
            if (city.isEmpty()) {
                binding.cityInput.error = getString(R.string.enter_city)
                return@setOnClickListener
            }

            val apiKey = getString(R.string.open_weather_map_key)
            binding.weather = null
            if (apiKey.isBlank()) {
                binding.status.setText(R.string.missing_key)
                return@setOnClickListener
            }

            binding.updateButton.isEnabled = false
            binding.status.setText(R.string.loading)
            lifecycleScope.launch {
                try {
                    binding.weather = loadWeather(city, apiKey)
                    binding.status.text = ""
                } catch (error: WeatherHttpException) {
                    binding.status.setText(when (error.statusCode) {
                        401 -> R.string.invalid_key
                        404 -> R.string.city_not_found
                        else -> R.string.load_failed
                    })
                } catch (_: IOException) {
                    binding.status.setText(R.string.load_failed)
                } catch (_: JSONException) {
                    binding.status.setText(R.string.load_failed)
                } finally {
                    binding.updateButton.isEnabled = true
                }
            }
        }
    }

    private suspend fun loadWeather(city: String, apiKey: String): Weather =
        withContext(Dispatchers.IO) {
            val weatherUrl = Uri.parse("https://api.openweathermap.org/data/2.5/weather")
                .buildUpon()
                .appendQueryParameter("q", city)
                .appendQueryParameter("appid", apiKey)
                .appendQueryParameter("units", "metric")
                .appendQueryParameter("lang", "ru")
                .build()
            val connection = URL(weatherUrl.toString()).openConnection() as HttpURLConnection
            try {
                connection.connectTimeout = 10_000
                connection.readTimeout = 10_000
                val statusCode = connection.responseCode
                if (statusCode != HttpURLConnection.HTTP_OK) throw WeatherHttpException(statusCode)

                val data = connection.inputStream.bufferedReader().use { JSONObject(it.readText()) }
                val wind = data.getJSONObject("wind")
                Weather(
                    city = data.getString("name"),
                    temperature = data.getJSONObject("main").getDouble("temp"),
                    description = data.getJSONArray("weather").getJSONObject(0).getString("description"),
                    clouds = data.getJSONObject("clouds").getInt("all"),
                    windSpeed = wind.getDouble("speed"),
                    windDirection = wind.optInt("deg")
                )
            } finally {
                connection.disconnect()
            }
        }

    private class WeatherHttpException(val statusCode: Int) : IOException()
}
