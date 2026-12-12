package com.example.game

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class GameSelectionActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_game_selection)
        
        val isDarkMode = (resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES
        androidx.core.view.WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = !isDarkMode

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val games = mapOf(
            R.id.btnGameA to "A",
            R.id.btnGameB to "B",
            R.id.btnGameC to "C",
            R.id.btnGameD to "D",
            R.id.btnGameE to "E",
            R.id.btnGameF to "F",
            R.id.btnGameG to "G",
            R.id.btnGameH to "H",
            R.id.btnGameI to "I"
        )

        games.forEach { (id, type) ->
            findViewById<Button>(id).setOnClickListener {
                val intent = Intent(this, MainActivity::class.java)
                intent.putExtra("GAME_TYPE", type)
                startActivity(intent)
            }
        }

        findViewById<Button>(R.id.btnBack).setOnClickListener {
            finish()
        }
    }
}
