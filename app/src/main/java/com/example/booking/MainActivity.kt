package com.example.booking

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import com.example.booking.di.AppContainer
import com.example.booking.ui.navigation.CaboxApp
import com.example.booking.ui.theme.CaboxBookingTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val container = remember { AppContainer(applicationContext) }
            CaboxBookingTheme {
                CaboxApp(container = container)
            }
        }
    }
}
