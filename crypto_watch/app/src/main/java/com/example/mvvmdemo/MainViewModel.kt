package com.example.mvvmdemo

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.math.BigDecimal
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

data class Quote(val crypto: String, val fiat: Fiat, val price: BigDecimal, val timestamp: Long)

data class QuoteState(
    val history: List<Quote> = emptyList(),
    val loading: Boolean = false,
    val message: Int? = null
)

class MainViewModel : ViewModel() {
    private val api = QuoteApi(BuildConfig.COINCAP_API_KEY)
    private val mutableState = MutableLiveData(QuoteState())
    val state: LiveData<QuoteState> = mutableState

    fun refresh(crypto: String, fiat: Fiat) {
        val previous = mutableState.value ?: return
        if (previous.loading) return

        if (BuildConfig.COINCAP_API_KEY.isBlank()) {
            mutableState.value = previous.copy(message = R.string.missing_key)
            return
        }

        mutableState.value = previous.copy(loading = true, message = null)
        viewModelScope.launch {
            mutableState.value = try {
                val quote = Quote(crypto, fiat, api.price(crypto, fiat), System.currentTimeMillis())
                QuoteState(history = listOf(quote) + previous.history)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                val message = when ((error as? QuoteApiException)?.status) {
                    401, 403 -> R.string.access_error
                    429 -> R.string.rate_limit
                    else -> R.string.update_error
                }
                previous.copy(message = message)
            }
        }
    }
}
