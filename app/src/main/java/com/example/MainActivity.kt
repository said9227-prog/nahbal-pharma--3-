package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.navigation.AppNav
import com.example.ui.theme.NAHBALPharmaTheme
import com.example.viewmodel.MainViewModel
import kotlinx.coroutines.flow.map

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            val settings by viewModel.settings.collectAsState(initial = emptyList())
            val darkMode = settings.find { it.key == "dark_mode" }?.value == "true"

            NAHBALPharmaTheme(darkTheme = darkMode) {
                AppNav(viewModel = viewModel)
            }
        }
    }
}
