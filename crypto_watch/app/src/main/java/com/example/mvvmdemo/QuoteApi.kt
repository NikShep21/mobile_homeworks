package com.example.mvvmdemo

import android.os.SystemClock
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
    private data class Rate(val usd: BigDecimal, val expiresAt: Long)

    private val rates = mutableMapOf<String, Rate>()
    private var retryAt = 0L

    suspend fun price(crypto: String, fiat: Fiat): BigDecimal = withContext(Dispatchers.IO) {
        val usdPrice = get("price/bysymbol/$crypto").getJSONArray("data").getString(0).toBigDecimal()
        val rateId = fiat.rateId
        if (rateId == null) usdPrice else usdPrice.divide(rate(rateId), MathContext.DECIMAL64)
    }

    private fun rate(id: String): BigDecimal {
        rates[id]?.takeIf { it.expiresAt > SystemClock.elapsedRealtime() }?.let { return it.usd }
        val usd = get("rates/$id").getJSONObject("data").getString("rateUsd").toBigDecimal()
        rates[id] = Rate(usd, SystemClock.elapsedRealtime() + 300_000)
        return usd
    }

    private fun get(path: String): JSONObject {
        if (SystemClock.elapsedRealtime() < retryAt) throw QuoteApiException(429)

        val connection = URL("https://rest.coincap.io/v3/$path").openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000
            connection.setRequestProperty("Authorization", "Bearer $apiKey")
            val status = connection.responseCode
            if (status == 429) {
                val retryAfter = connection.getHeaderField("Retry-After")?.toLongOrNull()?.times(1_000)
                    ?: connection.getHeaderFieldDate("Retry-After", -1)
                        .takeIf { it > 0 }?.minus(System.currentTimeMillis())
                    ?: 60_000
                retryAt = SystemClock.elapsedRealtime() + retryAfter.coerceAtLeast(1_000)
            }
            if (status != HttpURLConnection.HTTP_OK) throw QuoteApiException(status)
            return connection.inputStream.bufferedReader().use { JSONObject(it.readText()) }
        } finally {
            connection.disconnect()
        }
    }
}

class QuoteApiException(val status: Int) : IOException()
