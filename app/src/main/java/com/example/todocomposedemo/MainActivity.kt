package com.example.todocomposedemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.todocomposedemo.ui.TodoScreen
import com.example.todocomposedemo.ui.theme.TodoComposeDemoTheme

/**
 * ---- MAIN ACTIVITY ----
 *
 * This is the Android entry point. We use ComponentActivity and setContent to host Compose UI.
 * setContent is the replacement for inflating XML; it sets the composable root.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TodoComposeDemoTheme {
                // App root composable. The screen will get a ViewModel via viewModel() call.
                TodoScreen()
            }
        }
    }
}
