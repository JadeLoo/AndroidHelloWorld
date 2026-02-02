package com.example.myandroidhelloworld

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myandroidhelloworld.data.Task
import com.example.myandroidhelloworld.ui.TaskViewModel
import com.example.myandroidhelloworld.ui.theme.MyAndroidHelloWorldTheme
import java.util.Date

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyAndroidHelloWorldTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    TaskScreen()
                }
            }
        }
    }
}

@Composable
fun TaskScreen(taskViewModel: TaskViewModel = viewModel()) {
    val tasks by taskViewModel.uncompletedTasks.collectAsState(initial = emptyList())

    Column(modifier = Modifier.padding(16.dp)) {
        Button(onClick = { taskViewModel.addTask("New Task", Date().time) }) {
            Text("Add Task")
        }

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(tasks) { task ->
                TaskItem(task = task, onTaskCompleted = { taskViewModel.completeTask(task) })
            }
        }
    }
}

@Composable
fun TaskItem(task: Task, onTaskCompleted: () -> Unit) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(text = task.title)
        Text(text = "Due: ${Date(task.dueDate)}")
        Button(onClick = onTaskCompleted) {
            Text("Complete")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    MyAndroidHelloWorldTheme {
        TaskScreen()
    }
}
