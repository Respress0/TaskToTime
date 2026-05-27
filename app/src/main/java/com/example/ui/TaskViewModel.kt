package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.Task
import com.example.data.TaskRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import java.time.LocalDate

sealed class Screen {
    object TasksList : Screen()
    object Calendar : Screen()
    object NewTask : Screen()
    data class ActiveTimer(val task: Task) : Screen()
}

@OptIn(ExperimentalCoroutinesApi::class)
class TaskViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: TaskRepository
    
    init {
        val database = AppDatabase.getDatabase(application)
        repository = TaskRepository(database.taskDao())
    }

    // Selected screen State
    private val _currentScreen = MutableStateFlow<Screen>(Screen.TasksList)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
        if (screen is Screen.ActiveTimer) {
            startTimerFor(screen.task)
        } else {
            stopTimer()
        }
    }

    // Selected date state (defaults to today)
    private val todayStr = LocalDate.now().toString() // "YYYY-MM-DD"
    private val _selectedDate = MutableStateFlow<String>(todayStr)
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    fun selectDate(date: String) {
        _selectedDate.value = date
    }

    // Tasks list for selected date
    val tasksForSelectedDate: StateFlow<List<Task>> = _selectedDate
        .flatMapLatest { date -> repository.getTasksForDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All tasks to show dots in the calendar
    val allTasks: StateFlow<List<Task>> = repository.allTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active Timer State details
    private val _timerTask = MutableStateFlow<Task?>(null)
    val timerTask: StateFlow<Task?> = _timerTask.asStateFlow()

    private val _timerSecondsRemaining = MutableStateFlow(0)
    val timerSecondsRemaining: StateFlow<Int> = _timerSecondsRemaining.asStateFlow()

    private val _timerIsRunning = MutableStateFlow(false)
    val timerIsRunning: StateFlow<Boolean> = _timerIsRunning.asStateFlow()

    private var timerJob: Job? = null

    private fun startTimerFor(task: Task) {
        _timerTask.value = task
        _timerSecondsRemaining.value = task.timerMinutes * 60
        _timerIsRunning.value = true
        launchTimerTicker()
    }

    fun togglePlayPauseTimer() {
        _timerIsRunning.value = !_timerIsRunning.value
    }

    private fun launchTimerTicker() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                if (_timerIsRunning.value) {
                    val currentVal = _timerSecondsRemaining.value
                    if (currentVal > 0) {
                        _timerSecondsRemaining.value = currentVal - 1
                    } else {
                        // Timer completed!
                        _timerIsRunning.value = false
                        markActiveTaskCompleted()
                        break
                    }
                }
            }
        }
    }

    private fun markActiveTaskCompleted() {
        val task = _timerTask.value ?: return
        viewModelScope.launch {
            val updated = task.copy(completed = true)
            repository.update(updated)
            _timerTask.value = updated
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
        _timerIsRunning.value = false
        _timerTask.value = null
        _timerSecondsRemaining.value = 0
    }

    // Add task
    fun addTask(title: String, date: String, time: String, durationMinutes: Int) {
        viewModelScope.launch {
            val newTask = Task(
                title = title,
                date = date,
                time = time,
                timerMinutes = durationMinutes,
                completed = false
            )
            repository.insert(newTask)
        }
    }

    // Toggle complete
    fun toggleTaskComplete(task: Task) {
        viewModelScope.launch {
            repository.update(task.copy(completed = !task.completed))
        }
    }

    // Delete task
    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.deleteById(task.id)
        }
    }

    // Clear completed for selected date
    fun clearCompletedForSelectedDate() {
        viewModelScope.launch {
            repository.clearCompletedForDate(_selectedDate.value)
        }
    }

    // Clear all data
    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAll()
        }
    }
}
