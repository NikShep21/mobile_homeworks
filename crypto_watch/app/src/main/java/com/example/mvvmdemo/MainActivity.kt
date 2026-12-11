package com.example.mvvmdemo

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import java.text.DateFormat
import java.text.NumberFormat
import java.util.Date
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private var timer: Job? = null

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
        val crypto = findViewById<Spinner>(R.id.crypto)
        val fiat = findViewById<Spinner>(R.id.fiat)
        val interval = findViewById<Spinner>(R.id.interval)
        val auto = findViewById<SwitchCompat>(R.id.auto)
        val refresh = findViewById<Button>(R.id.refresh)
        val price = findViewById<TextView>(R.id.price)
        val pair = findViewById<TextView>(R.id.pair)
        val status = findViewById<TextView>(R.id.status)
        val history = findViewById<ListView>(R.id.history)
        val rows = ArrayAdapter<String>(this, android.R.layout.simple_list_item_1)
        history.adapter = rows
        history.emptyView = findViewById(R.id.empty_history)

        val priceFormat = NumberFormat.getNumberInstance().apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 6
        }
        val dateFormat = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.MEDIUM)
        val seconds = resources.getIntArray(R.array.interval_seconds)

        fun requestQuote() {
            viewModel.refresh(crypto.selectedItem.toString(), Fiat.entries[fiat.selectedItemPosition])
        }

        refresh.setOnClickListener { requestQuote() }
        auto.setOnCheckedChangeListener { _, checked ->
            timer?.cancel()
            interval.isEnabled = !checked
            if (checked) {
                val intervalMs = seconds[interval.selectedItemPosition] * 1_000L
                timer = lifecycleScope.launch {
                    repeatOnLifecycle(Lifecycle.State.STARTED) {
                        while (true) {
                            delay(intervalMs)
                            requestQuote()
                        }
                    }
                }
            }
        }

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
                rows.addAll(state.history.map { quote ->
                    getString(
                        R.string.history_row,
                        quote.crypto,
                        quote.fiat.name,
                        priceFormat.format(quote.price),
                        dateFormat.format(Date(quote.timestamp))
                    )
                })
                rows.notifyDataSetChanged()
            }
        }
    }
}
