package com.wandert

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.wandert.core.designsystem.theme.WandertTheme
import com.wandert.feature.chat.presentation.ChatRoot

/** The app's only activity: draws edge to edge and shows the chat in the Topo theme. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WandertTheme {
                ChatRoot()
            }
        }
    }
}
