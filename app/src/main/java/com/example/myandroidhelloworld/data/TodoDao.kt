package com.example.myandroidhelloworld.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TodoDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(item: TodoItem): Long // Changed to return Long

    @Delete
    suspend fun delete(item: TodoItem)

    @Update
    suspend fun update(item: TodoItem)

    @Query("SELECT * FROM todo_items WHERE isDone = 0 AND isTodayTarget = 0 ORDER BY deadline ASC")
    fun getBacklogTasks(): Flow<List<TodoItem>>

    @Query("SELECT * FROM todo_items WHERE isTodayTarget = 1 AND isDone = 0 ORDER BY deadline ASC")
    fun getTodayTasks(): Flow<List<TodoItem>>

    @Query("SELECT * FROM todo_items WHERE id = :id")
    suspend fun getTaskById(id: Int): TodoItem?
}
