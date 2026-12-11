package com.example.mvvmdemo

import java.io.IOException
import java.math.BigDecimal
import java.math.MathContext
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

enum class Fiat(val rateId: String?) {
    USD(null),
    EUR("euro"),
    JPY("japanese-yen")
}

class QuoteApi(private val apiKey: String) {
    suspend fun price(crypto: String, fiat: Fiat): BigDecimal = withContext(Dispatchers.IO) {
        val usdPrice = get("price/bysymbol/$crypto").getJSONArray("data").getString(0).toBigDecimal()
        val rateId = fiat.rateId
        if (rateId == null) {
            usdPrice
        } else {
            val rate = get("rates/$rateId").getJSONObject("data").getString("rateUsd").toBigDecimal()
            usdPrice.divide(rate, MathContext.DECIMAL64)
        }
    }

    private fun get(path: String): JSONObject {
        val connection = URL("https://rest.coincap.io/v3/$path").openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000
            connection.setRequestProperty("Authorization", "Bearer $apiKey")
            val status = connection.responseCode
            if (status != HttpURLConnection.HTTP_OK) throw QuoteApiException(status)
            return connection.inputStream.bufferedReader().use { JSONObject(it.readText()) }
        } finally {
            connection.disconnect()
        }
    }
}

class QuoteApiException(val status: Int) : IOException()
