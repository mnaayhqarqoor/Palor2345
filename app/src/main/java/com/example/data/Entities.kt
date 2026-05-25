package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val username: String,
    val password: String,
    val fullName: String
)

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val title: String,
    val description: String,
    val category: String, // e.g., "Work", "Personal", "Health", "Shopping"
    val dueDate: Long,
    val isCompleted: Boolean = false,
    val priority: String, // "HIGH", "MEDIUM", "LOW"
    val createdAt: Long = System.currentTimeMillis()
)
