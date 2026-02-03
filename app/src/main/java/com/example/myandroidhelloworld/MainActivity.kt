package com.example.myandroidhelloworld

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.myandroidhelloworld.data.AppDatabase
import com.example.myandroidhelloworld.data.TodoRepository
import com.example.myandroidhelloworld.ui.MainScreen
import com.example.myandroidhelloworld.ui.TodoViewModel
import com.example.myandroidhelloworld.ui.TodoViewModelFactory
import com.example.myandroidhelloworld.ui.theme.MyAndroidHelloWorldTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Get the database instance
        val database = AppDatabase.getDatabase(applicationContext)

        // 2. Create the Repository
        val repository = TodoRepository(database.todoDao())

        // 3. Initialize the ViewModel using the factory
        val viewModel: TodoViewModel by viewModels {
            TodoViewModelFactory(application, repository)
        }

        setContent {
            MyAndroidHelloWorldTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen(viewModel = viewModel)
                }
            }
        }
    }
}
