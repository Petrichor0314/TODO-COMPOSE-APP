package com.example.todocomposedemo.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.*
import androidx.compose.material.DismissValue
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.rememberDismissState
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.saveable.rememberSaveable
import com.example.todocomposedemo.data.TodoItem
import com.example.todocomposedemo.vm.TodoViewModel

/**
 * ---- UI: TODO SCREEN ----
 *
 * This composable is the entry point for the demo screen. It:
 * - Collects the ViewModel StateFlow using collectAsState()
 * - Holds the local TextField state (input text)
 * - Shows a list of tasks with SwipeToDismiss
 *
 * How Compose re-composition works here:
 * - When StateFlow emits a new list, collectAsState updates the local state object, causing
 *   the composable to recompose and display the latest list automatically.
 *
 * Why this demonstrates reactive UI:
 * - UI is a direct function of state. No manual UI updates are required.
 */
@Composable
fun TodoScreen(todoViewModel: TodoViewModel = viewModel()) {
    // Collect the StateFlow from the ViewModel as Compose State.
    // Whenever ViewModel updates the StateFlow, this composable re-composes.
    val todos by todoViewModel.todos.collectAsState()

    // Local UI state for the TextField (this is ephemeral UI state).
    var text by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // ---- INPUT ROW ----
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text("Ajouter une tâche") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(
                onDone = {
                    // Add and clear using keyboard done action
                    if (text.isNotBlank()) {
                        todoViewModel.addTask(text)
                        text = ""
                    }
                }
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                if (text.isNotBlank()) {
                    todoViewModel.addTask(text)
                    text = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ajouter")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ---- TODO LIST ----
        if (todos.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                Text("Aucune tâche. Ajoutez-en une pour commencer.")
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(items = todos, key = { it.id }) { item ->
                    // Row that supports swipe-to-delete
                    TodoItemRow(
                        item = item,
                        onDelete = { todoViewModel.removeTask(it) }
                    )
                }
            }
        }
    }
}

/**
 * ---- UI: TODO ITEM ROW (Swipe-to-delete) ----
 *
 * We use Material's SwipeToDismiss pattern. When user swipes to the end, the confirmStateChange
 * callback is triggered and we call onDelete().
 *
 * This visually and functionally demonstrates reactive UI:
 * - User gesture -> ViewModel action -> StateFlow updates -> UI re-composes removing the item
 */
@OptIn(ExperimentalMaterialApi::class)
@Composable
fun TodoItemRow(
    item: TodoItem,
    onDelete: (Long) -> Unit
) {
    val dismissState = rememberDismissState(
        confirmStateChange = { dismissValue ->
            // When dismissed to the end (swiped to the left), perform delete
            if (dismissValue == DismissValue.DismissedToEnd || dismissValue == DismissValue.DismissedToStart) {
                onDelete(item.id)
            }
            true
        }
    )

    val backgroundColor by animateColorAsState(
        targetValue = when (dismissState.targetValue) {
            DismissValue.Default -> MaterialTheme.colors.surface
            else -> MaterialTheme.colors.error
        }
    )

    SwipeToDismiss(
        state = dismissState,
        background = {
            // Background shown during swipe (red with delete icon)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(backgroundColor)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = MaterialTheme.colors.onError
                )
            }
        },
        dismissContent = {
            // The content of the row (a Card with the task text)
            Card(
                elevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = item.text, modifier = Modifier.weight(1f))
                }
            }
        }
    )
}
