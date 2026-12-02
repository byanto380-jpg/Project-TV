package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.LauncherDatabase
import com.example.data.local.LauncherPreferences
import com.example.data.repository.LauncherRepository
import com.example.navigation.LauncherNavHost
import com.example.ui.theme.ProjectivyTvTheme
import com.example.ui.viewmodel.LauncherViewModel
import com.example.ui.viewmodel.LauncherViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        val database = LauncherDatabase.getInstance(applicationContext)
        val preferences = LauncherPreferences(applicationContext)
        val repository = LauncherRepository(
            context = applicationContext,
            database = database,
            preferences = preferences
        )

        setContent {
            ProjectivyTvTheme {
                val launcherViewModel: LauncherViewModel = viewModel(
                    factory = LauncherViewModelFactory(repository)
                )
                LauncherNavHost(viewModel = launcherViewModel)
            }
        }
    }
}
