package com.example.data

import kotlinx.coroutines.flow.Flow

class TaskRepository(private val taskDao: TaskDao) {
    val allTasks: Flow<List<Task>> = taskDao.getAllTasks()

    fun getTasksForDate(date: String): Flow<List<Task>> = taskDao.getTasksForDate(date)

    suspend fun insert(task: Task) = taskDao.insertTask(task)

    suspend fun update(task: Task) = taskDao.updateTask(task)

    suspend fun deleteById(id: String) = taskDao.deleteTaskById(id)

    suspend fun clearCompletedForDate(date: String) = taskDao.clearCompletedForDate(date)

    suspend fun clearAll() = taskDao.clearAll()
}
