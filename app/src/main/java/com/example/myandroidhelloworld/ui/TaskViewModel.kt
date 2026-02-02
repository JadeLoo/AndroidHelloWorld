package com.example.myandroidhelloworld.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myandroidhelloworld.data.AppDatabase
import com.example.myandroidhelloworld.data.Task
import com.example.myandroidhelloworld.reminders.ReminderManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val taskDao = AppDatabase.getDatabase(application).taskDao()
    private val context = application.applicationContext

    val uncompletedTasks: Flow<List<Task>> = taskDao.getAllUncompletedTasks()

    fun addTask(title: String, dueDate: Long) {
        viewModelScope.launch {
            val task = Task(title = title, dueDate = dueDate)
            taskDao.insertTask(task)
            ReminderManager.setReminder(context, task)
        }
    }

    fun completeTask(task: Task) {
        viewModelScope.launch {
            taskDao.updateTask(task.copy(isCompleted = true))
            ReminderManager.cancelReminder(context, task)
        }
    }
}