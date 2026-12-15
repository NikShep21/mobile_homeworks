package com.example.recyclerviewk25

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {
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

        val colors = resources.obtainTypedArray(R.array.palette)
        val palette = try {
            List(colors.length()) { index -> colors.getColor(index, 0) }
        } finally {
            colors.recycle()
        }

        val colorAdapter = ColorAdapter()
        findViewById<RecyclerView>(R.id.rview).apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = colorAdapter
        }
        colorAdapter.submitList(palette)
    }
}
