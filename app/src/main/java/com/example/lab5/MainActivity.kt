package com.example.lab5

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lab5.ui.FlightSearchScreen
import com.example.lab5.ui.FlightSearchViewModel
import com.example.lab5.ui.FlightSearchViewModelFactory
import com.example.lab5.ui.theme.Lab5Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Lab5Theme {
                val appContainer = (application as FlightSearchApplication).container
                val viewModel: FlightSearchViewModel = viewModel(
                    factory = FlightSearchViewModelFactory(appContainer.useCases)
                )
                FlightSearchScreen(viewModel = viewModel)
            }
        }
    }
}
