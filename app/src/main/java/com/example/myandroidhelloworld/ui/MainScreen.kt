package com.example.myandroidhelloworld.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
// 如果这一行爆红，请检查 build.gradle 是否添加了 lifecycle-runtime-compose 依赖
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.myandroidhelloworld.data.TodoItem
// 请确认你的 TodoViewModel 放在哪个包下，如果是 viewmodel 包，请保持如下：
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// --- 路由定义 (修复了 screen -> sealed class) ---
sealed class NavRoutes(val route: String) {
    object Backlog : NavRoutes("backlog")
    object Today : NavRoutes("today")
}

// --- 主入口 ---
@Composable
fun MainScreen(viewModel: TodoViewModel) {
    val navController = rememberNavController()
    // 控制弹窗显示的 State
    val showAddTaskDialog = rememberSaveable { mutableStateOf(false) }

    Scaffold(
        bottomBar = {
            AppNavigationBar(navController = navController)
        },
        floatingActionButton = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route
            // 只在“待办池”页面显示添加按钮
            if (currentRoute == NavRoutes.Backlog.route) {
                FloatingActionButton(onClick = { showAddTaskDialog.value = true }) {
                    Icon(Icons.Filled.Add, contentDescription = "Add Task")
                }
            }
        }
    ) { paddingValues ->
        // 这里调用了下面定义的 AppNavHost
        AppNavHost(
            navController = navController,
            viewModel = viewModel,
            modifier = Modifier.padding(paddingValues)
        )
    }

    // 这里调用了下面定义的 AddTaskDialog
    if (showAddTaskDialog.value) {
        AddTaskDialog(
            viewModel = viewModel,
            onDismiss = { showAddTaskDialog.value = false }
        )
    }
}

// --- 底部导航栏 ---
@Composable
fun AppNavigationBar(navController: NavController) {
    val items = listOf(
        NavRoutes.Backlog to "待办池",
        NavRoutes.Today to "今日执行"
    )

    NavigationBar {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        items.forEach { (navRoute, label) ->
            NavigationBarItem(
                icon = {
                    Icon(
                        if (navRoute == NavRoutes.Backlog) Icons.Filled.Home else Icons.Filled.DateRange,
                        contentDescription = label
                    )
                },
                label = { Text(label) },
                selected = currentRoute == navRoute.route,
                onClick = {
                    if (currentRoute != navRoute.route) {
                        navController.navigate(navRoute.route) {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }
    }
}

// --- 导航主机 (之前你缺失的部分) ---
@Composable
fun AppNavHost(navController: NavHostController, viewModel: TodoViewModel, modifier: Modifier = Modifier) {
    NavHost(
        navController = navController,
        startDestination = NavRoutes.Backlog.route,
        modifier = modifier
    ) {
        composable(NavRoutes.Backlog.route) {
            BacklogScreen(viewModel = viewModel)
        }
        composable(NavRoutes.Today.route) {
            TodayScreen(viewModel = viewModel)
        }
    }
}

// --- 待办池页面 ---
@Composable
fun BacklogScreen(viewModel: TodoViewModel) {
    // 使用 collectAsStateWithLifecycle 收集 Flow 数据
    val tasks by viewModel.backlogTasks.collectAsStateWithLifecycle(initialValue = emptyList())

    if (tasks.isEmpty()) {
        EmptyStateMessage("暂无待办任务，点 + 号添加")
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(tasks, key = { it.id }) { task ->
                TaskCard(task) {
                    Button(onClick = { viewModel.addToToday(task) }) {
                        Text("加入今日")
                    }
                }
            }
        }
    }
}

// --- 今日执行页面 ---
@Composable
fun TodayScreen(viewModel: TodoViewModel) {
    val tasks by viewModel.todayTasks.collectAsStateWithLifecycle(initialValue = emptyList())

    if (tasks.isEmpty()) {
        EmptyStateMessage("今日暂无任务，去待办池选几个吧")
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(tasks, key = { it.id }) { task ->
                TaskCard(task) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("完成", style = MaterialTheme.typography.labelLarge)
                        Checkbox(
                            checked = false,
                            onCheckedChange = { viewModel.markAsDone(task) }
                        )
                    }
                }
            }
        }
    }
}

// --- 空状态提示 ---
@Composable
fun EmptyStateMessage(msg: String) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = msg, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.secondary)
    }
}

// --- 任务卡片 ---
@Composable
fun TaskCard(task: TodoItem, actions: @Composable () -> Unit) {
    val deadlineDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(task.deadline))

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "截止: $deadlineDate",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }
            actions()
        }
    }
}

// --- 添加任务弹窗 (之前你缺失的部分) ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskDialog(viewModel: TodoViewModel, onDismiss: () -> Unit) {
    var title by rememberSaveable { mutableStateOf("") }
    // 初始化日期为当前时间
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = System.currentTimeMillis())
    val showDatePicker = remember { mutableStateOf(false) }

    // 主对话框
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("新建待办事项") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("任务内容") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // 显示当前选中的日期
                val selectedDate = datePickerState.selectedDateMillis ?: System.currentTimeMillis()
                val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(selectedDate))

                OutlinedButton(
                    onClick = { showDatePicker.value = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.DateRange, contentDescription = null)
                    Text(text = " 截止日期: $dateStr")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val deadline = datePickerState.selectedDateMillis ?: System.currentTimeMillis()
                        // 创建新对象，id=0 让 Room 自动生成
                        val newItem = TodoItem(
                            id = 0,
                            title = title,
                            content = "",
                            deadline = deadline,
                            isDone = false,
                            isTodayTarget = false
                        )
                        viewModel.addTask(newItem)
                        onDismiss()
                    }
                },
                enabled = title.isNotBlank()
            ) {
                Text("确定")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )

    // 日期选择器弹窗
    if (showDatePicker.value) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker.value = false },
            confirmButton = {
                TextButton(onClick = { showDatePicker.value = false }) { Text("确定") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker.value = false }) { Text("取消") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}