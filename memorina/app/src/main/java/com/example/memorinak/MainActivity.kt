package com.example.memorinak

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class MainActivity : AppCompatActivity() {
    private val faces = listOf(
        R.drawable.card_sun to R.string.face_sun,
        R.drawable.card_moon to R.string.face_moon,
        R.drawable.card_leaf to R.string.face_leaf,
        R.drawable.card_wave to R.string.face_wave,
        R.drawable.card_peak to R.string.face_peak,
        R.drawable.card_spark to R.string.face_spark,
        R.drawable.card_gem to R.string.face_gem,
        R.drawable.card_orbit to R.string.face_orbit
    )
    private lateinit var deck: IntArray
    private val openCards = mutableSetOf<ImageView>()

    private val colorListener = View.OnClickListener { view ->
        val card = view as ImageView
        if (openCards.size < 2 && openCards.add(card)) {
            val (image, title) = faces[card.tag as Int]
            card.setImageResource(image)
            card.contentDescription = getString(title)
            lifecycleScope.launch {
                delay(1500)
                card.setImageResource(R.drawable.card_back)
                card.contentDescription = getString(R.string.closed_card)
                openCards.remove(card)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val safe = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            view.setPadding(safe.left, safe.top, safe.right, safe.bottom)
            insets
        }

        deck = savedInstanceState?.getIntArray("deck")
            ?: (faces.indices.toList() + faces.indices.toList()).shuffled().toIntArray()
        val board = findViewById<LinearLayout>(R.id.board)
        val margin = (4 * resources.displayMetrics.density).roundToInt()

        for (cards in deck.toList().chunked(4)) {
            val row = LinearLayout(this)
            for (face in cards) {
                row.addView(ImageView(this).apply {
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                        setMargins(margin, margin, margin, margin)
                    }
                    adjustViewBounds = true
                    isFocusable = true
                    tag = face
                    setImageResource(R.drawable.card_back)
                    contentDescription = getString(R.string.closed_card)
                    setOnClickListener(colorListener)
                })
            }
            board.addView(row)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putIntArray("deck", deck)
        super.onSaveInstanceState(outState)
    }
}
