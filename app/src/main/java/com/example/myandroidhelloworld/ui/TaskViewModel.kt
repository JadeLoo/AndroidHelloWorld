package com.example.myandroidhelloworld.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myandroidhelloworld.data.AppDatabase
import com.example.myandroidhelloworld.data.Task
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val taskDao = AppDatabase.getDatabase(application).taskDao()

    val uncompletedTasks: Flow<List<Task>> = taskDao.getAllUncompletedTasks()

    fun addTask(title: String, dueDate: Long) {
        viewModelScope.launch {
            taskDao.insertTask(Task(title = title, dueDate = dueDate))
        }
    }

    fun completeTask(task: Task) {
        viewModelScope.launch {
            taskDao.updateTask(task.copy(isCompleted = true))
        }
    }
}