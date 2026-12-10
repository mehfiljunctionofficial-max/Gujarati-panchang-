package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.panchang.ui.MainAppShell
import com.example.panchang.viewmodel.PanchangViewModel
import com.example.ui.theme.GujaratiPanchangTheme

class MainActivity : ComponentActivity() {
  private val viewModel: PanchangViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val uiState by viewModel.uiState.collectAsState()

      GujaratiPanchangTheme(darkTheme = uiState.isDarkTheme) {
        Surface(modifier = Modifier.fillMaxSize()) {
          MainAppShell(
            viewModel = viewModel,
            uiState = uiState
          )
        }
      }
    }
  }
}
