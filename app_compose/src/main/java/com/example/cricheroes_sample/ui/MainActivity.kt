package com.example.cricheroes_sample.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.cricheroes_sample.ui.navigation.AppNavHost
import com.example.cricheroes_sample.ui.theme.CricHeroes_SampleTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CricHeroes_SampleTheme {
                AppNavHost()
            }
        }
    }
}