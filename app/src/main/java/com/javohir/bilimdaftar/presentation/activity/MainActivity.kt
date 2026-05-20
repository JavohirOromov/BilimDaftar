package com.javohir.bilimdaftar.presentation.activity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.javohir.bilimdaftar.presentation.navigation.MainNavHost
import com.javohir.bilimdaftar.presentation.theme.BilimDaftarTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BilimDaftarTheme {
                MainNavHost()
            }
        }
    }
}