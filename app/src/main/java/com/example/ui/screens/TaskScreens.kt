@file:Suppress("DEPRECATION")
package com.example.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Task
import com.example.ui.Screen
import com.example.ui.TaskViewModel
import com.example.ui.components.*
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.*

/**
 * Main Layout wrapper with Paper Background.
 */
@Composable
fun PaperBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PaperColor)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Subtle drawn pencil boundary framing the page for visual depth
        Canvas(modifier = Modifier.fillMaxSize()) {
            val pad = 12.dp.toPx()
            val w = size.width
            val h = size.height
            
            // Frame boundaries sketchy style
            drawSketchedStroke(Offset(pad, pad), Offset(w - pad, pad), DeepCharcoal.copy(alpha = 0.15f), 1.5f)
            drawSketchedStroke(Offset(w - pad, pad), Offset(w - pad, h - pad), DeepCharcoal.copy(alpha = 0.15f), 1.5f)
            drawSketchedStroke(Offset(w - pad, h - pad), Offset(pad, h - pad), DeepCharcoal.copy(alpha = 0.15f), 1.5f)
            drawSketchedStroke(Offset(pad, h - pad), Offset(pad, pad), DeepCharcoal.copy(alpha = 0.15f), 1.5f)
        }
        content()
    }
}

/**
 * Screen 2: "Мои задачи" Tasks List.
 */
@Composable
fun TasksListScreen(
    viewModel: TaskViewModel,
    modifier: Modifier = Modifier
) {
    val tasks by viewModel.tasksForSelectedDate.collectAsStateWithLifecycle()
    val selectedDateStr by viewModel.selectedDate.collectAsStateWithLifecycle()
    val context = LocalContext.current
    
    val formattedDateDisplay = remember(selectedDateStr) {
        try {
            val date = LocalDate.parse(selectedDateStr)
            val formatter = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("ru"))
            date.format(formatter)
        } catch (e: Exception) {
            selectedDateStr
        }
    }

    PaperBackground(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 80.dp) // space for bottom tab bar
        ) {
            // Header Oval
            SketchOvalHeader(text = "Мои задачи")
            
            // Date label
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formattedDateDisplay,
                    fontSize = 16.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = DuskyPink
                )
                
                if (tasks.any { it.completed }) {
                    Text(
                        text = "Очистить вып. ✕",
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Medium,
                        color = DuskyPink,
                        modifier = Modifier
                            .clickable {
                                viewModel.clearCompletedForSelectedDate()
                                Toast.makeText(context, "Выполненные задачи удалены", Toast.LENGTH_SHORT).show()
                            }
                            .padding(4.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            SketchDivider(color = DeepCharcoal, strokeWidth = 3f)

            // Tasks List
            if (tasks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Canvas(modifier = Modifier.size(80.dp)) {
                            val w = size.width
                            val h = size.height
                            drawSketchedOval(Rect(12f, 12f, w - 12f, h - 12f), LightCharcoal.copy(alpha = 0.5f), 1.5f)
                            drawSketchedStroke(Offset(w * 0.3f, h * 0.4f), Offset(w * 0.7f, h * 0.4f), LightCharcoal.copy(alpha = 0.5f), 2f)
                            drawSketchedStroke(Offset(w * 0.3f, h * 0.55f), Offset(w * 0.6f, h * 0.55f), LightCharcoal.copy(alpha = 0.5f), 2f)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Нет задач на сегодня",
                            fontSize = 18.sp,
                            fontFamily = FontFamily.Serif,
                            color = LightCharcoal,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Нажмите + снизу, чтобы написать новую!",
                            fontSize = 14.sp,
                            fontFamily = FontFamily.Serif,
                            color = LightCharcoal.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f)
                ) {
                    items(tasks, key = { it.id }) { task ->
                        SketchTaskCard(
                            task = task,
                            onClick = {
                                viewModel.navigateTo(Screen.ActiveTimer(task))
                            },
                            onChecked = {
                                viewModel.toggleTaskComplete(task)
                            },
                            onDelete = {
                                viewModel.deleteTask(task)
                            },
                            modifier = Modifier.testTag("task_item_${task.id}")
                        )
                    }
                }
            }
        }
    }
}

/**
 * Screen 4: "Календарь" Month View Calendar.
 */
@Composable
fun CalendarScreen(
    viewModel: TaskViewModel,
    modifier: Modifier = Modifier
) {
    val allTasks by viewModel.allTasks.collectAsStateWithLifecycle()
    val selectedDateStr by viewModel.selectedDate.collectAsStateWithLifecycle()
    val tasksForDay by viewModel.tasksForSelectedDate.collectAsStateWithLifecycle()
    
    var currentYearMonth by remember { mutableStateOf(YearMonth.now()) }
    
    val selectedDate = remember(selectedDateStr) {
        try { LocalDate.parse(selectedDateStr) } catch(e: Exception) { LocalDate.now() }
    }

    val monthNamesRu = remember {
        listOf(
            "Январь", "Февраль", "Март", "Апрель", "Май", "Июнь",
            "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"
        )
    }

    val daysOfWeekRu = remember { listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс") }

    // Calendar Calculations
    val daysInMonth = currentYearMonth.lengthOfMonth()
    val firstDayOfMonth = currentYearMonth.atDay(1)
    val startDayOfWeek = firstDayOfMonth.dayOfWeek.value // 1 (Mon) - 7 (Sun)
    
    val totalCells = 42 
    val calendarDays = remember(currentYearMonth) {
        val daysList = mutableListOf<LocalDate?>()
        for (i in 1 until startDayOfWeek) {
            daysList.add(null)
        }
        for (dayNum in 1..daysInMonth) {
            daysList.add(currentYearMonth.atDay(dayNum))
        }
        while (daysList.size < totalCells) {
            daysList.add(null)
        }
        daysList
    }

    PaperBackground(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 80.dp)
        ) {
            // Header Oval
            SketchOvalHeader(text = "Календарь")

            // Calendar Card Container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .background(Color.Transparent)
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawSketchedOval(Rect(0f, 0f, size.width, size.height), DeepCharcoal.copy(alpha = 0.2f), 2f)
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    // Month Navigation Header: < Май > 2026
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "<",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            color = DeepCharcoal,
                            modifier = Modifier
                                .clickable {
                                    currentYearMonth = currentYearMonth.minusMonths(1)
                                }
                                .padding(8.dp)
                        )

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = monthNamesRu[currentYearMonth.monthValue - 1],
                                fontSize = 28.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Normal,
                                color = DeepCharcoal
                            )
                            Text(
                                text = currentYearMonth.year.toString(),
                                fontSize = 14.sp,
                                fontFamily = FontFamily.Serif,
                                color = LightCharcoal
                            )
                        }

                        Text(
                            text = ">",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            color = DeepCharcoal,
                            modifier = Modifier
                                .clickable {
                                    currentYearMonth = currentYearMonth.plusMonths(1)
                                }
                                .padding(8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    SketchDivider(color = DeepCharcoal.copy(alpha = 0.3f), strokeWidth = 1.5f)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        daysOfWeekRu.forEach { dayName ->
                            Text(
                                text = dayName,
                                fontSize = 16.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                color = DeepCharcoal,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Days Grid
                    for (row in 0 until 6) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            for (col in 0 until 7) {
                                val cellIndex = row * 7 + col
                                val dayDate = calendarDays.getOrNull(cellIndex)

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) {
                                            if (dayDate != null) {
                                                viewModel.selectDate(dayDate.toString())
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (dayDate != null) {
                                        val isSelected = dayDate == selectedDate
                                        val isToday = dayDate == LocalDate.now()

                                        val dayTasks = allTasks.filter { it.date == dayDate.toString() }
                                        val hasTasks = dayTasks.isNotEmpty()
                                        val allCompleted = hasTasks && dayTasks.all { it.completed }

                                        if (isSelected) {
                                            Canvas(modifier = Modifier.fillMaxSize(0.9f)) {
                                                drawSketchedOval(Rect(0f, 0f, size.width, size.height), DeepCharcoal, 2.5f)
                                            }
                                        }

                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = dayDate.dayOfMonth.toString(),
                                                fontSize = 17.sp,
                                                fontFamily = FontFamily.Serif,
                                                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSelected) DeepCharcoal else if (isToday) DuskyPink else DeepCharcoal
                                            )
                                            
                                            if (hasTasks) {
                                                Canvas(modifier = Modifier.size(6.dp)) {
                                                    drawCircle(
                                                        color = if (allCompleted) AccentGreen else DuskyPink,
                                                        radius = 3f
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            SketchDivider(color = DeepCharcoal, strokeWidth = 2f)

            // Tasks List of selected day
            Text(
                text = "Задачи на выбранный день:",
                fontSize = 15.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = DuskyPink,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
            )

            if (tasksForDay.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Нет запланированных задач",
                        fontSize = 15.sp,
                        fontFamily = FontFamily.Serif,
                        color = LightCharcoal
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f)
                ) {
                    items(tasksForDay, key = { it.id }) { task ->
                        SketchTaskCard(
                            task = task,
                            onClick = { viewModel.navigateTo(Screen.ActiveTimer(task)) },
                            onChecked = { viewModel.toggleTaskComplete(task) },
                            onDelete = { viewModel.deleteTask(task) }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Screen 3: "Новая задача" (New Task) Form with sketchy inputs.
 */
@Composable
fun NewTaskScreen(
    viewModel: TaskViewModel,
    modifier: Modifier = Modifier
) {
    var title by remember { mutableStateOf("") }
    var taskDateStr by remember { mutableStateOf(LocalDate.now().toString()) }
    var taskTimeStr by remember { mutableStateOf("12:00") }
    var durationMinutesStr by remember { mutableStateOf("15") }

    val context = LocalContext.current

    val showDatePicker = {
        val parsed = try { LocalDate.parse(taskDateStr) } catch (e: Exception) { LocalDate.now() }
        DatePickerDialog(context, { _, year, month, dayOfMonth ->
            val selected = LocalDate.of(year, month + 1, dayOfMonth)
            taskDateStr = selected.toString()
        }, parsed.year, parsed.monthValue - 1, parsed.dayOfMonth).show()
    }

    val showTimePicker = {
        val parts = taskTimeStr.split(":")
        val hour = parts.getOrNull(0)?.toIntOrNull() ?: 12
        val min = parts.getOrNull(1)?.toIntOrNull() ?: 0
        TimePickerDialog(context, { _, selectedHour, selectedMinute ->
            taskTimeStr = String.format("%02d:%02d", selectedHour, selectedMinute)
        }, hour, min, true).show()
    }

    PaperBackground(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 24.dp)
        ) {
            SketchOvalHeader(text = "Новая задача")

            Spacer(modifier = Modifier.height(40.dp))

            // 1. Task Name Input
            SketchTextField(
                value = title,
                onValueChange = { title = it },
                placeholder = "Название задачи",
                modifier = Modifier.testTag("task_title_input")
            )

            Spacer(modifier = Modifier.height(28.dp))

            // 2. Date and Time Input
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDatePicker() }
                    .padding(horizontal = 24.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Дата и время",
                    color = LightCharcoal.copy(alpha = 0.5f),
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Serif
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$taskDateStr в $taskTimeStr",
                        color = DeepCharcoal,
                        fontSize = 18.sp,
                        fontFamily = FontFamily.Serif
                    )
                    Text(
                        text = "🗓️",
                        fontSize = 18.sp,
                        modifier = Modifier.clickable { showTimePicker() }
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                SketchDivider(color = DeepCharcoal, strokeWidth = 2.5f)
            }

            Spacer(modifier = Modifier.height(28.dp))

            // 3. Task duration list min
            SketchTextField(
                value = durationMinutesStr,
                onValueChange = { durationMinutesStr = it },
                placeholder = "Время для задачи в минутах (например, 15)",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.testTag("task_duration_input")
            )

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 36.dp, vertical = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Cancel Button "X"
                SketchCircleActionButton(
                    type = "X",
                    onClick = {
                        viewModel.selectDate(LocalDate.now().toString())
                        viewModel.navigateTo(Screen.TasksList)
                    },
                    modifier = Modifier.testTag("cancel_add_button")
                )

                // Confirm Button "V"
                SketchCircleActionButton(
                    type = "V",
                    onClick = {
                        if (title.isBlank()) {
                            Toast.makeText(context, "Введите название задачи!", Toast.LENGTH_SHORT).show()
                        } else {
                            val duration = durationMinutesStr.toIntOrNull() ?: 15
                            viewModel.addTask(
                                title = title,
                                date = taskDateStr,
                                time = taskTimeStr,
                                durationMinutes = duration
                            )
                            viewModel.selectDate(taskDateStr)
                            viewModel.navigateTo(Screen.TasksList)
                            Toast.makeText(context, "Задача добавлена!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.testTag("confirm_add_button")
                )
            }
        }
    }
}

/**
 * Screen 1: "Задача" Timer Details.
 */
@Composable
fun ActiveTimerScreen(
    viewModel: TaskViewModel,
    modifier: Modifier = Modifier
) {
    val task by viewModel.timerTask.collectAsStateWithLifecycle()
    val secondsRemaining by viewModel.timerSecondsRemaining.collectAsStateWithLifecycle()
    val isRunning by viewModel.timerIsRunning.collectAsStateWithLifecycle()

    val currentTask = task ?: return

    val totalSeconds = currentTask.timerMinutes * 60
    val progressFraction = if (totalSeconds > 0) {
        secondsRemaining.toFloat() / totalSeconds.toFloat()
    } else {
        0f
    }

    val timeFormatted = remember(secondsRemaining) {
        val minutesText = (secondsRemaining / 60).toString()
        val seconds = secondsRemaining % 60
        val secondsText = String.format("%02d", seconds)
        "$minutesText:$secondsText"
    }

    PaperBackground(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SketchOvalHeader(text = "Задача")

            Spacer(modifier = Modifier.height(30.dp))

            Text(
                text = currentTask.title,
                fontSize = 26.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = DeepCharcoal,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${currentTask.time} • ${currentTask.date}",
                fontSize = 15.sp,
                fontFamily = FontFamily.Monospace,
                color = LightCharcoal
            )

            Spacer(modifier = Modifier.weight(1f))

            // Timer Big Circle widget
            Box(
                modifier = Modifier
                    .size(280.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val pad = 12f
                    val w = size.width
                    val h = size.height
                    
                    drawSketchedOval(Rect(pad, pad, w - pad, h - pad), DeepCharcoal, 2.5f)
                    
                    val arcRect = Rect(pad + 6f, pad + 6f, w - pad - 6f, h - pad - 6f)
                    
                    drawArc(
                        color = TimerBgColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 15f)
                    )

                    drawArc(
                        color = DeepCharcoal,
                        startAngle = -90f,
                        sweepAngle = progressFraction * 360f,
                        useCenter = false,
                        style = Stroke(width = 18f)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "${currentTask.timerMinutes}мин.",
                        fontSize = 18.sp,
                        fontFamily = FontFamily.Serif,
                        color = DuskyPink,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = timeFormatted,
                        fontSize = 52.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        color = DeepCharcoal,
                        modifier = Modifier.testTag("timer_countdown_display")
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 48.dp, vertical = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SketchCircleActionButton(
                    type = if (isRunning) "PAUSE" else "PLAY",
                    onClick = {
                        viewModel.togglePlayPauseTimer()
                    },
                    modifier = Modifier.testTag("timer_play_pause_button")
                )

                SketchCircleActionButton(
                    type = "X",
                    onClick = {
                        viewModel.navigateTo(Screen.TasksList)
                    },
                    modifier = Modifier.testTag("timer_stop_button")
                )
            }
        }
    }
}

/**
 * Custom Simple Sketch TextField used in Screen 3.
 */
@Composable
fun SketchTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp)
    ) {
        Box(
            contentAlignment = Alignment.CenterStart,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    color = LightCharcoal.copy(alpha = 0.5f),
                    fontSize = 18.sp,
                    fontFamily = FontFamily.Serif
                )
            }
            androidx.compose.foundation.text.BasicTextField(
                value = value,
                onValueChange = onValueChange,
                keyboardOptions = keyboardOptions,
                textStyle = androidx.compose.ui.text.TextStyle(
                    color = DeepCharcoal,
                    fontSize = 18.sp,
                    fontFamily = FontFamily.Serif
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        SketchDivider(color = DeepCharcoal, strokeWidth = 2.5f)
    }
}
