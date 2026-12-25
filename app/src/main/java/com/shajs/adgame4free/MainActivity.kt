package com.shajs.adgame4free

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.shajs.adgame4free.presentation.DashboardScreen
import com.shajs.adgame4free.presentation.DashboardViewModel
import com.shajs.adgame4free.presentation.theme.AdAssistantTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AdAssistantTheme {
                val vm: DashboardViewModel = viewModel()
                val state by vm.uiState.collectAsState()
                Surface(color = MaterialTheme.colorScheme.background) {
                    DashboardScreen(state = state)
                }
            }
        }
    }
}
