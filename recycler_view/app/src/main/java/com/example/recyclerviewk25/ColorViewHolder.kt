package com.example.recyclerviewk25

import android.content.res.ColorStateList
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView

internal class ColorViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    private val label = itemView.findViewById<TextView>(R.id.color)

    init {
        itemView.setOnClickListener {
            Toast.makeText(itemView.context, label.text, Toast.LENGTH_SHORT).show()
        }
    }

    fun bindTo(color: Int) {
        label.backgroundTintList = ColorStateList.valueOf(color)
        label.text = itemView.context.getString(R.string.template, color and 0xFFFFFF)
    }
}
