package com.example.peoplelist

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter

class PeopleAdapter(context: Context, people: List<String>, initialSelection: Int) :
    ArrayAdapter<String>(context, R.layout.item_person, people) {

    var selectedPosition = initialSelection
        private set

    fun select(position: Int) {
        selectedPosition = position
        notifyDataSetChanged()
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        return super.getView(position, convertView, parent).apply {
            isActivated = position == selectedPosition
        }
    }
}
