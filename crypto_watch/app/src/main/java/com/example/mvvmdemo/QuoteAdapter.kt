package com.example.mvvmdemo

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import java.text.DateFormat
import java.text.NumberFormat
import java.util.Date

class QuoteAdapter(context: Context, private val priceFormat: NumberFormat) :
    ArrayAdapter<Quote>(context, R.layout.quote_row) {

    private val inflater = LayoutInflater.from(context)
    private val dateFormat = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.MEDIUM)

    override fun areAllItemsEnabled() = false

    override fun isEnabled(position: Int) = false

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val row = convertView ?: inflater.inflate(R.layout.quote_row, parent, false)
        val quote = requireNotNull(getItem(position))
        row.findViewById<TextView>(R.id.history_pair).text =
            context.getString(R.string.pair_format, quote.crypto, quote.fiat.name)
        row.findViewById<TextView>(R.id.history_time).text = dateFormat.format(Date(quote.timestamp))
        row.findViewById<TextView>(R.id.history_price).text =
            context.getString(R.string.price_format, priceFormat.format(quote.price), quote.fiat.name)
        return row
    }
}
