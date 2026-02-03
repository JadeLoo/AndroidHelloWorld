package com.example.myandroidhelloworld.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myandroidhelloworld.data.TodoItem
import com.example.myandroidhelloworld.data.TodoRepository
import com.example.myandroidhelloworld.reminders.ReminderManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TodoViewModel(application: Application, private val repository: TodoRepository) : AndroidViewModel(application) {

    private val context = application.applicationContext

    val backlogTasks: StateFlow<List<TodoItem>> = repository.getBacklogTasks()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val todayTasks: StateFlow<List<TodoItem>> = repository.getTodayTasks()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addToToday(task: TodoItem) {
        viewModelScope.launch {
            val updatedTask = task.copy(isTodayTarget = true)
            repository.update(updatedTask)
        }
    }

    fun addTask(task: TodoItem) {
        viewModelScope.launch {
            val newId = repository.insert(task)
            if (newId > -1) { // Check if insertion was successful
                val insertedTask = repository.getTaskById(newId.toInt())
                insertedTask?.let { ReminderManager.setReminder(context, it) }
            }
        }
    }

    fun markAsDone(task: TodoItem) {
        viewModelScope.launch {
            val updatedTask = task.copy(isDone = true)
            repository.update(updatedTask)
            ReminderManager.cancelReminder(context, task)
        }
    }
}

class TodoViewModelFactory(private val application: Application, private val repository: TodoRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TodoViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TodoViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
