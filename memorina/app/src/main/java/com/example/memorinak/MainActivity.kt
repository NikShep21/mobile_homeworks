package com.example.memorinak

import android.graphics.Color
import android.os.Bundle
import android.os.SystemClock
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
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
    private lateinit var game: MemoryGame
    private lateinit var board: LinearLayout
    private lateinit var instruction: TextView
    private lateinit var playAgain: View
    private val cardViews = mutableListOf<ImageView>()
    private var resolveAt = 0L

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

        board = findViewById(R.id.board)
        instruction = findViewById(R.id.instruction)
        playAgain = findViewById(R.id.play_again)
        playAgain.setOnClickListener { startGame(MemoryGame.shuffled(faces.size)) }

        val savedDeck = savedInstanceState?.getIntArray("deck")
        startGame(
            if (savedDeck == null) MemoryGame.shuffled(faces.size)
            else MemoryGame(
                savedDeck,
                savedInstanceState.getIntArray("matched") ?: intArrayOf(),
                savedInstanceState.getIntArray("opened") ?: intArrayOf()
            )
        )
        if (game.hasOpenPair) {
            resolveAt = savedInstanceState?.getLong("resolveAt") ?: 0L
            resolveAfterDelay()
        }
    }

    private fun startGame(newGame: MemoryGame) {
        game = newGame
        board.removeAllViews()
        cardViews.clear()
        val margin = (4 * resources.displayMetrics.density).roundToInt()

        for (indices in game.deck.indices.chunked(4)) {
            val row = LinearLayout(this)
            for (index in indices) {
                val card = ImageView(this).apply {
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                        setMargins(margin, margin, margin, margin)
                    }
                    adjustViewBounds = true
                    isFocusable = true
                    tag = index
                    setImageResource(R.drawable.card_back)
                    setOnClickListener { openCard(it.tag as Int) }
                }
                row.addView(card)
                cardViews.add(card)
            }
            board.addView(row)
        }
        render()
    }

    private fun openCard(index: Int) {
        if (!game.open(index)) return
        val (image, title) = faces[game.deck[index]]
        flipCard(cardViews[index], image, title)
        if (game.hasOpenPair) {
            val pause = if (game.openPairMatches) 250L else 700L
            resolveAt = SystemClock.elapsedRealtime() + pause
            resolveAfterDelay()
        }
    }

    private fun resolveAfterDelay() {
        lifecycleScope.launch {
            delay((resolveAt - SystemClock.elapsedRealtime()).coerceAtLeast(0))
            val opened = game.openedPositions()
            val matched = game.openPairMatches
            game.resolvePair()
            if (matched) {
                render()
            } else {
                for (index in opened) {
                    flipCard(cardViews[index], R.drawable.card_back, R.string.closed_card)
                }
            }
        }
    }

    private fun flipCard(card: ImageView, image: Int, title: Int) {
        card.animate().cancel()
        card.animate().rotationY(90f).setDuration(110L).withEndAction {
            card.setImageResource(image)
            card.contentDescription = getString(title)
            card.rotationY = -90f
            card.animate().rotationY(0f).setDuration(110L).start()
        }.start()
    }

    private fun render() {
        cardViews.forEachIndexed { index, card ->
            if (game.isMatched(index)) {
                card.visibility = View.INVISIBLE
            } else if (game.isOpen(index)) {
                val (image, title) = faces[game.deck[index]]
                card.setImageResource(image)
                card.contentDescription = getString(title)
            } else {
                card.setImageResource(R.drawable.card_back)
                card.contentDescription = getString(R.string.closed_card)
            }
        }

        instruction.setText(if (game.won) R.string.win_message else R.string.instruction)
        board.visibility = if (game.won) View.GONE else View.VISIBLE
        playAgain.visibility = if (game.won) View.VISIBLE else View.GONE
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putIntArray("deck", game.deck)
        outState.putIntArray("matched", game.matchedPositions())
        outState.putIntArray("opened", game.openedPositions())
        outState.putLong("resolveAt", resolveAt)
        super.onSaveInstanceState(outState)
    }
}
