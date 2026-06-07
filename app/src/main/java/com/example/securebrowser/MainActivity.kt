package com.example.securebrowser

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.securebrowser.navigation.AppNavigation
import com.example.securebrowser.ui.theme.SecureBrowserTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            SecureBrowserTheme {
                AppNavigation()
            }
        }
    }
}