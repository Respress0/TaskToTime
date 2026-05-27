package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.Screen
import com.example.ui.TaskViewModel
import com.example.ui.components.SketchBottomBar
import com.example.ui.screens.ActiveTimerScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.NewTaskScreen
import com.example.ui.screens.TasksListScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        val viewModel = androidx.lifecycle.viewmodel.compose.viewModel<TaskViewModel>()
        val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()

        Scaffold(
          modifier = Modifier.fillMaxSize(),
          bottomBar = {
            // Only show bottom navigation on home & calendar screens
            if (currentScreen is Screen.TasksList || currentScreen is Screen.Calendar) {
              val selectedTab = when (currentScreen) {
                is Screen.TasksList -> "home"
                is Screen.Calendar -> "calendar"
                else -> "add"
              }
              SketchBottomBar(
                selectedTab = selectedTab,
                onTabSelected = { tab ->
                  when (tab) {
                    "home" -> viewModel.navigateTo(Screen.TasksList)
                    "calendar" -> viewModel.navigateTo(Screen.Calendar)
                    "add" -> viewModel.navigateTo(Screen.NewTask)
                  }
                }
              )
            }
          }
        ) { innerPadding ->
          Box(
            modifier = Modifier
              .fillMaxSize()
              .padding(innerPadding)
          ) {
            when (currentScreen) {
              is Screen.TasksList -> {
                TasksListScreen(viewModel = viewModel)
              }
              is Screen.Calendar -> {
                CalendarScreen(viewModel = viewModel)
              }
              is Screen.NewTask -> {
                NewTaskScreen(viewModel = viewModel)
              }
              is Screen.ActiveTimer -> {
                ActiveTimerScreen(viewModel = viewModel)
              }
            }
          }
        }
      }
    }
  }
}
