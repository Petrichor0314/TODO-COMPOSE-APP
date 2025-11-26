package com.example.todocomposedemo.data

/**
 * ---- DATA MODEL ----
 *
 * Simple immutable data class that represents a todo task.
 * We use a generated id (timestamp) as a unique key for lists.
 */
data class TodoItem(
    val id: Long = System.currentTimeMillis(),
    val text: String
)
