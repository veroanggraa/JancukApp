package dev.veroanggra.jancukapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import dev.veroanggra.jancukapp.ui.JancukApp
import dev.veroanggra.jancukapp.ui.theme.JancukAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JancukAppTheme {
                JancukApp(modifier = Modifier.fillMaxSize())
            }
        }
    }
}
