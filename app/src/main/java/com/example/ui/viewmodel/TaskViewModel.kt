package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.Task
import com.example.data.TaskRepository
import com.example.data.User
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class TaskViewModel(private val repository: TaskRepository) : ViewModel() {

    // Current logged-in user state
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    // Tasks flow for active user
    val tasks: StateFlow<List<Task>> = _currentUser.flatMapLatest { user ->
        if (user != null) {
            repository.getTasks(user.username)
        } else {
            flowOf(emptyList())
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Task details state for view/edit
    private val _selectedTask = MutableStateFlow<Task?>(null)
    val selectedTask: StateFlow<Task?> = _selectedTask.asStateFlow()

    // Auth state messages
    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _authSuccess = MutableStateFlow<Boolean>(false)
    val authSuccess: StateFlow<Boolean> = _authSuccess.asStateFlow()

    fun clearAuthStates() {
        _authError.value = null
        _authSuccess.value = false
    }

    fun login(username: String, password: String) {
        viewModelScope.launch {
            val trimmedUsername = username.trim()
            val trimmedPassword = password.trim()
            if (trimmedUsername.isBlank() || trimmedPassword.isBlank()) {
                _authError.value = "يرجى ملء جميع الحقول"
                return@launch
            }
            val user = repository.authenticate(trimmedUsername, trimmedPassword)
            if (user != null) {
                _currentUser.value = user
                _authSuccess.value = true
                _authError.value = null
            } else {
                _authError.value = "اسم المستخدم أو كلمة المرور غير صحيحة"
            }
        }
    }

    fun signup(username: String, password: String, fullName: String) {
        viewModelScope.launch {
            val trimmedUsername = username.trim()
            val trimmedPassword = password.trim()
            val trimmedName = fullName.trim()
            if (trimmedUsername.isBlank() || trimmedPassword.isBlank() || trimmedName.isBlank()) {
                _authError.value = "يرجى ملء جميع الحقول"
                return@launch
            }
            val success = repository.registerUser(User(trimmedUsername, trimmedPassword, trimmedName))
            if (success) {
                _currentUser.value = User(trimmedUsername, trimmedPassword, trimmedName)
                _authSuccess.value = true
                _authError.value = null
            } else {
                _authError.value = "اسم المستخدم موجود بالفعل"
            }
        }
    }

    fun logout() {
        _currentUser.value = null
        _authSuccess.value = false
        _selectedTask.value = null
    }

    // Task details loading
    fun selectTask(taskId: Int) {
        viewModelScope.launch {
            val task = repository.getTaskById(taskId)
            _selectedTask.value = task
        }
    }

    fun clearSelectedTask() {
        _selectedTask.value = null
    }

    // Task Mutators
    fun addTask(title: String, description: String, category: String, dueDate: Long, priority: String) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val newTask = Task(
                username = user.username,
                title = title.trim(),
                description = description.trim(),
                category = category,
                dueDate = dueDate,
                priority = priority
            )
            repository.saveTask(newTask)
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            repository.updateTask(task)
            if (_selectedTask.value?.id == task.id) {
                _selectedTask.value = task
            }
        }
    }

    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            val updated = task.copy(isCompleted = !task.isCompleted)
            repository.updateTask(updated)
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.deleteTask(task)
            if (_selectedTask.value?.id == task.id) {
                _selectedTask.value = null
            }
        }
    }

    // Factory Class pattern
    class Factory(private val context: Context) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(TaskViewModel::class.java)) {
                val db = AppDatabase.getDatabase(context)
                val repo = TaskRepository(db)
                @Suppress("UNCHECKED_CAST")
                return TaskViewModel(repo) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
