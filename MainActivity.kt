package com.courtace.tennis

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.remember
import com.courtace.tennis.engine.SoundEffects
import com.courtace.tennis.engine.TennisGameEngine
import com.courtace.tennis.ui.TennisApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val soundEffects = remember { SoundEffects() }
            val engine = remember { TennisGameEngine(soundEffects) }
            MaterialTheme {
                TennisApp(engine = engine)
            }
        }
    }
}
