package com.example.myandroidhelloworld.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "todo_items")
data class TodoItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val content: String,
    val deadline: Long, // Use Long to store timestamp
    val isDone: Boolean = false,
    val isTodayTarget: Boolean = false
)
