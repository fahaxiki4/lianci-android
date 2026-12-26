package com.lianword.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.hilt.navigation.compose.hiltViewModel
import com.lianword.app.ui.LianWordApp
import com.lianword.app.ui.theme.LianWordTheme
import com.lianword.app.audio.PronunciationEngine
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private lateinit var pronunciationEngine: PronunciationEngine

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pronunciationEngine = PronunciationEngine(this)
        setContent {
            LianWordTheme {
                LianWordApp(
                    viewModel = hiltViewModel(),
                    onSpeak = pronunciationEngine::pronounce
                )
            }
        }
    }

    override fun onDestroy() {
        pronunciationEngine.shutdown()
        super.onDestroy()
    }
}
