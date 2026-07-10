package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.ui.MainViewModel
import com.example.ui.screens.AppNavigationWrapper
import com.example.ui.screens.AuthScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val currentUser by viewModel.currentUser.collectAsState()

                if (currentUser == null) {
                    AuthScreen(viewModel = viewModel) {
                        // On successful auth trigger, refresh internal database flows
                    }
                } else {
                    AppNavigationWrapper(viewModel = viewModel) {
                        // On logout, clear active states and return to login screen
                        viewModel.clearAuthStates()
                    }
                }
            }
        }
    }
}
