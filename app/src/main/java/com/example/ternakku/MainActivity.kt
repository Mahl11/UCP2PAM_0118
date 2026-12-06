package com.example.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.ui.navigation.AppNavGraph
import com.example.ternakku.ui.theme.TernakKuTheme
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.HewanViewModel
import com.example.ternakku.viewmodel.ViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val factory = ViewModelFactory(applicationContext)
        setContent {
            TernakKuTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val authViewModel: AuthViewModel = viewModel(factory = factory)
                    val hewanViewModel: HewanViewModel = viewModel(factory = factory)
                    AppNavGraph(
                        authViewModel = authViewModel,
                        hewanViewModel = hewanViewModel
                    )
                }
            }
        }
    }
}
