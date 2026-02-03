package com.example.myandroidhelloworld.data

import kotlinx.coroutines.flow.Flow

class TodoRepository(private val todoDao: TodoDao) {

    fun getBacklogTasks(): Flow<List<TodoItem>> {
        return todoDao.getBacklogTasks()
    }

    fun getTodayTasks(): Flow<List<TodoItem>> {
        return todoDao.getTodayTasks()
    }

    suspend fun insert(item: TodoItem): Long { // Changed to return Long
        return todoDao.insert(item)
    }

    suspend fun update(item: TodoItem) {
        todoDao.update(item)
    }

    suspend fun deleteTask(item: TodoItem) {
        todoDao.delete(item)
    }
    
    suspend fun getTaskById(id: Int): TodoItem? {
        return todoDao.getTaskById(id)
    }
}
