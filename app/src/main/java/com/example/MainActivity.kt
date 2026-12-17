package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.CalculatorViewModel
import com.example.ui.CambioVeScreen
import com.example.ui.theme.CambioVeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CambioVeTheme {
                val calculatorViewModel: CalculatorViewModel = viewModel()
                CambioVeScreen(viewModel = calculatorViewModel)
            }
        }
    }
}
