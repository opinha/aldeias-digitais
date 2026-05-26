package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.AldeiasViewModel
import com.example.ui.screens.AldeiasApp
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    
    val viewModel: AldeiasViewModel by viewModels {
      AldeiasViewModel.Factory(application)
    }

    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        AldeiasApp(viewModel = viewModel)
      }
    }
  }
}

