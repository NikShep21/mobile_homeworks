package com.example.weatherwidgets

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.lifecycleScope
import com.example.weatherwidgets.databinding.ActivityMainBinding
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private var request: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = DataBindingUtil.setContentView(this, R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        binding.windCheckbox.setOnCheckedChangeListener { _, checked ->
            binding.showDirection = checked
        }
        binding.temperatureScale.setOnCheckedChangeListener { _, checkedId ->
            binding.fahrenheit = checkedId == R.id.fahrenheitOption
        }

        val cityQueries = resources.getStringArray(R.array.city_queries)
        binding.citySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                updateWeather(cityQueries[position])
            }

            override fun onNothingSelected(parent: AdapterView<*>) = Unit
        }
        binding.refreshButton.setOnClickListener {
            updateWeather(cityQueries[binding.citySpinner.selectedItemPosition])
        }
        binding.showDirection = binding.windCheckbox.isChecked
    }

    private fun updateWeather(city: String) {
        request?.cancel()
        binding.weather = null
        binding.status.setText(R.string.loading)
        val apiKey = getString(R.string.open_weather_map_key)
        request = lifecycleScope.launch {
            try {
                binding.weather = if (apiKey.isBlank()) {
                    withContext(Dispatchers.IO) {
                        val samples = assets.open("weather.json").bufferedReader().use { JSONObject(it.readText()) }
                        parseWeather(samples.getJSONObject(city))
                    }
                } else {
                    loadWeather(city, apiKey)
                }
                if (apiKey.isBlank()) binding.status.setText(R.string.sample_weather)
                else binding.status.text = ""
            } catch (_: IOException) {
                binding.status.setText(R.string.load_failed)
            } catch (_: JSONException) {
                binding.status.setText(R.string.load_failed)
            }
        }
    }
}
