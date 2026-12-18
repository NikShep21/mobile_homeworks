package com.example.coloredballsk

import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val restart = MaterialButton(this).apply {
            setText(R.string.restart)
            visibility = View.GONE
            translationY = 40 * resources.displayMetrics.density
        }
        val game = GameView(this) { restart.visibility = View.VISIBLE }
        restart.setOnClickListener {
            restart.visibility = View.GONE
            game.startRound()
        }
        val root = FrameLayout(this)
        root.setBackgroundColor(0xFF111827.toInt())
        root.addView(game, FrameLayout.LayoutParams(-1, -1))
        root.addView(restart, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.CENTER
        ))
        setContentView(root)
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        window.decorView.post {
            ViewCompat.getWindowInsetsController(root)?.apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
        }
    }
}
