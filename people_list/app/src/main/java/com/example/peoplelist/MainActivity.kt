package com.example.peoplelist

import android.os.Bundle
import android.widget.AdapterView
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    private lateinit var people: ArrayList<String>
    private lateinit var adapter: PeopleAdapter
    private val firstNames by lazy { resources.getStringArray(R.array.first_names) }
    private val lastNames by lazy { resources.getStringArray(R.array.last_names) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        people = savedInstanceState?.getStringArrayList("people")
            ?: ArrayList(List(20) { randomPerson() })

        val list = findViewById<ListView>(R.id.people)
        val count = findViewById<TextView>(R.id.people_count)
        adapter =
            PeopleAdapter(this, people, savedInstanceState?.getInt("selectedPosition", -1) ?: -1)
        list.adapter = adapter
        list.onItemClickListener = AdapterView.OnItemClickListener { _, _, position, _ ->
            adapter.select(position)
        }
        count.text = getString(R.string.people_count, people.size)

        findViewById<Button>(R.id.add_person).setOnClickListener {
            people.add(randomPerson())
            adapter.notifyDataSetChanged()
            count.text = getString(R.string.people_count, people.size)
            list.setSelection(people.lastIndex)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putStringArrayList("people", people)
        outState.putInt("selectedPosition", adapter.selectedPosition)
    }

    private fun randomPerson() =
        getString(R.string.full_name, firstNames.random(), lastNames.random())
}
