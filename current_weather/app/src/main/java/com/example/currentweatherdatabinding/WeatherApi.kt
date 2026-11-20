package com.example.currentweatherdatabinding

import android.net.Uri
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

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

internal suspend fun loadWeather(city: String, apiKey: String): Weather =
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

internal class WeatherHttpException(val statusCode: Int) : IOException()
