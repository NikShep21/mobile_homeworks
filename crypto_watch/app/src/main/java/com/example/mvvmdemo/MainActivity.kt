package com.example.mvvmdemo

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import java.text.NumberFormat
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private var timer: Job? = null
    private var intervalIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        val viewModel = ViewModelProvider(this)[MainViewModel::class.java]
        val crypto = findViewById<MaterialAutoCompleteTextView>(R.id.crypto)
        val fiat = findViewById<MaterialAutoCompleteTextView>(R.id.fiat)
        val interval = findViewById<MaterialAutoCompleteTextView>(R.id.interval)
        val refresh = findViewById<Button>(R.id.refresh)
        val price = findViewById<TextView>(R.id.price)
        val pair = findViewById<TextView>(R.id.pair)
        val status = findViewById<TextView>(R.id.status)
        val history = findViewById<ListView>(R.id.history)

        val priceFormat = NumberFormat.getNumberInstance().apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
        val rows = QuoteAdapter(this, priceFormat)
        history.adapter = rows
        history.emptyView = findViewById(R.id.empty_history)

        crypto.setText(resources.getStringArray(R.array.cryptos).first(), false)
        fiat.setText(Fiat.USD.name, false)
        intervalIndex = savedInstanceState?.getInt("interval") ?: 0
        interval.setText(resources.getStringArray(R.array.intervals)[intervalIndex], false)
        val seconds = resources.getIntArray(R.array.interval_seconds)

        val requestQuote = {
            viewModel.refresh(crypto.text.toString(), Fiat.valueOf(fiat.text.toString()))
        }

        refresh.setOnClickListener { requestQuote() }
        interval.setOnItemClickListener { _, _, position, _ ->
            intervalIndex = position
            scheduleUpdates(seconds[position], requestQuote)
        }
        scheduleUpdates(seconds[intervalIndex], requestQuote)

        viewModel.state.observe(this) { state ->
            refresh.isEnabled = !state.loading
            status.text = when {
                state.loading -> getString(R.string.loading)
                state.message != null -> getString(state.message)
                else -> ""
            }
            status.visibility = if (status.text.isEmpty()) View.GONE else View.VISIBLE

            val latest = state.history.firstOrNull()
            pair.text = latest?.let { getString(R.string.pair_format, it.crypto, it.fiat.name) }.orEmpty()
            price.text = latest?.let { getString(R.string.price_format, priceFormat.format(it.price), it.fiat.name) }
                ?: getString(R.string.no_quote)

            if (rows.count != state.history.size) {
                rows.setNotifyOnChange(false)
                rows.clear()
                rows.addAll(state.history)
                rows.notifyDataSetChanged()
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("interval", intervalIndex)
    }

    private fun scheduleUpdates(seconds: Int, refresh: () -> Unit) {
        timer?.cancel()
        timer = if (seconds == 0) null else lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (true) {
                    delay(seconds * 1_000L)
                    refresh()
                }
            }
        }
    }
}
