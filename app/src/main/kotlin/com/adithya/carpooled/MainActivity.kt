package com.adithya.carpooled

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.adithya.carpooled.core.navigation.CarpooledApp
import com.adithya.carpooled.ui.theme.CarpooledTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CarpooledTheme {
                CarpooledApp()
            }
        }
    }
}
