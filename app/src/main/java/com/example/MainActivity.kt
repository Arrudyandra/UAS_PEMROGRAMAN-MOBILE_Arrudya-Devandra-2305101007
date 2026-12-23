package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.local.KostCareDatabase
import com.example.data.repository.KostCareRepository
import com.example.ui.KostCareApp
import com.example.ui.state.KostCareViewModel
import com.example.ui.theme.KostCareTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
    )

    val database = KostCareDatabase.getInstance(applicationContext)
    val repository = KostCareRepository(
      stockDao = database.stockDao(),
      routineDao = database.routineDao(),
      expenseDao = database.expenseDao(),
      budgetDao = database.budgetDao(),
    )
    val viewModel = ViewModelProvider(
      this,
      KostCareViewModel.Factory(repository),
    )[KostCareViewModel::class.java]

    setContent {
      KostCareTheme {
        KostCareApp(viewModel = viewModel)
      }
    }
  }
}
