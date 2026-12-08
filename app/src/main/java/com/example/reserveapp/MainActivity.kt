package com.example.reserveapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.reserveapp.features.auth.data.FirebaseAuthRepository
import com.example.reserveapp.features.auth.presentation.AuthViewModel
import com.example.reserveapp.navigation.AppNavHost
import com.example.reserveapp.ui.theme.ReserveAppTheme

class MainActivity : ComponentActivity() {
    private val authViewModel: AuthViewModel by viewModels {
        viewModelFactory {
            initializer { AuthViewModel(FirebaseAuthRepository()) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
        )
        setContent {
            ReserveAppTheme(darkTheme = false, dynamicColor = false) {
                AppNavHost(viewModel = authViewModel)
            }
        }
    }
}
