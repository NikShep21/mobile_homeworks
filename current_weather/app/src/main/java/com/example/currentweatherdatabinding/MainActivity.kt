package com.example.currentweatherdatabinding

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.currentweatherdatabinding.databinding.ActivityMainBinding
import kotlinx.coroutines.launch
import org.json.JSONException
import java.io.IOException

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

            binding.updateButton.isEnabled = false
            binding.status.setText(R.string.loading)
            lifecycleScope.launch {
                try {
                    binding.weather = loadWeather(city, apiKey)
                    binding.status.text = ""
                } catch (error: WeatherHttpException) {
                    binding.status.setText(when (error.statusCode) {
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
}
