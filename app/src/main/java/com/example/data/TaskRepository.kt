package com.example.data

import kotlinx.coroutines.flow.Flow

class TaskRepository(private val database: AppDatabase) {
    private val userDao = database.userDao()
    private val taskDao = database.taskDao()

    suspend fun registerUser(user: User): Boolean {
        return try {
            val existing = userDao.getUser(user.username)
            if (existing != null) {
                false
            } else {
                userDao.insertUser(user)
                true
            }
        } catch (e: Exception) {
            false
        }
    }

    suspend fun authenticate(username: String, password: String): User? {
        val user = userDao.getUser(username)
        return if (user != null && user.password == password) {
            user
        } else {
            null
        }
    }

    fun getTasks(username: String): Flow<List<Task>> {
        return taskDao.getTasksForUser(username)
    }

    suspend fun getTaskById(id: Int): Task? {
        return taskDao.getTaskById(id)
    }

    suspend fun saveTask(task: Task) {
        taskDao.insertTask(task)
    }

    suspend fun updateTask(task: Task) {
        taskDao.updateTask(task)
    }

    suspend fun deleteTask(task: Task) {
        taskDao.deleteTask(task)
    }
}
