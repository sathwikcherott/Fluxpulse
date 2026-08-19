package com.fluxpulse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.fluxpulse.ui.home.HomeScreen
import com.fluxpulse.ui.theme.FluxpulseTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FluxpulseTheme {
                HomeScreen()
            }
        }
    }
}
