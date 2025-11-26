package com.example.todocomposedemo.vm

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todocomposedemo.data.TodoItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ---- VIEWMODEL / STATE MANAGEMENT ----
 *
 * Responsibilities:
 * - Hold the current list of todos as a StateFlow so Compose can collect it.
 * - Expose immutable StateFlow to UI.
 * - Persist the minimal state into SavedStateHandle so data survives rotation and
 *   process recreation (simulated persistence).
 *
 * Why StateFlow?
 * - It's a Kotlin-native, hot stream that always has a value.
 * - Works well with coroutines and UI collection (collectAsState).
 *
 * Why SavedStateHandle?
 * - Android system-friendly small persistence store that survives process death for simple data.
 * - Here we store the list of task texts (simple types) — avoids Parcelable complexity.
 */
class TodoViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    companion object {
        private const val KEY_TODOS_TEXTS = "todos_texts"
    }

    // Backing mutable StateFlow (internal)
    private val _todos = MutableStateFlow<List<TodoItem>>(emptyList())

    // Public read-only StateFlow for UI to collect.
    val todos: StateFlow<List<TodoItem>> = _todos.asStateFlow()

    init {
        // ---- RESTORE FROM SavedStateHandle (simple simulated persistence) ----
        // We saved the todo texts as a MutableList<String> previously.
        val saved = savedStateHandle.get<List<String>>(KEY_TODOS_TEXTS)
        if (!saved.isNullOrEmpty()) {
            // Recreate TodoItem objects from texts (new ids are generated here;
            // the important part is the text persistence across rotations)
            viewModelScope.launch {
                _todos.value = saved.map { TodoItem(text = it) }
            }
        }
    }

    // Add a task
    fun addTask(text: String) {
        if (text.isBlank()) return
        val newList = _todos.value + TodoItem(text = text.trim())
        _todos.value = newList
        persistToSavedState(newList)
    }

    // Remove a task by id
    fun removeTask(id: Long) {
        val newList = _todos.value.filterNot { it.id == id }
        _todos.value = newList
        persistToSavedState(newList)
    }

    // Persist minimal data into SavedStateHandle (list of strings)
    private fun persistToSavedState(list: List<TodoItem>) {
        savedStateHandle[KEY_TODOS_TEXTS] = list.map { it.text }.toMutableList()
    }
}
