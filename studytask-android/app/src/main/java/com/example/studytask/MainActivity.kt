package com.example.studytask

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.studytask.data.ApiClient
import com.example.studytask.data.ProjectRequest
import com.example.studytask.data.ProjectResponse
import com.example.studytask.data.RegisterRequest
import com.example.studytask.data.TaskRequest
import com.example.studytask.data.TaskResponse
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    StudyTaskApp()
                }
            }
        }
    }
}

@Composable
fun StudyTaskApp() {
    var token by remember { mutableStateOf<String?>(null) }
    val api = remember(token) { ApiClient.create { token } }

    if (token == null) {
        AuthScreen(
            onToken = { token = it },
            api = api,
        )
    } else {
        DashboardScreen(
            api = api,
            onLogout = { token = null },
        )
    }
}

@Composable
fun AuthScreen(
    api: com.example.studytask.data.StudyTaskApi,
    onToken: (String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var email by remember { mutableStateOf("student@example.com") }
    var password by remember { mutableStateOf("secret123") }
    var message by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text("StudyTask", style = MaterialTheme.typography.headlineLarge)
        Text("Android + FastAPI", style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            singleLine = true,
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = password,
            onValueChange = { password = it },
            label = { Text("Haslo") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
        )
        Spacer(Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = {
                    scope.launch {
                        runCatching {
                            api.login(email, password)
                        }.onSuccess {
                            onToken(it.access_token)
                        }.onFailure {
                            message = "Logowanie nieudane: ${it.message}"
                        }
                    }
                },
            ) {
                Text("Zaloguj")
            }

            TextButton(
                onClick = {
                    scope.launch {
                        runCatching {
                            api.register(RegisterRequest(email, password))
                            api.login(email, password)
                        }.onSuccess {
                            onToken(it.access_token)
                        }.onFailure {
                            message = "Rejestracja nieudana: ${it.message}"
                        }
                    }
                },
            ) {
                Text("Zarejestruj")
            }
        }

        if (message.isNotBlank()) {
            Spacer(Modifier.height(12.dp))
            Text(message, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
fun DashboardScreen(
    api: com.example.studytask.data.StudyTaskApi,
    onLogout: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var projects by remember { mutableStateOf(emptyList<ProjectResponse>()) }
    var tasks by remember { mutableStateOf(emptyList<TaskResponse>()) }
    var projectName by remember { mutableStateOf("Programowanie mobilne") }
    var taskTitle by remember { mutableStateOf("Dopisac endpointy FastAPI") }
    var message by remember { mutableStateOf("") }

    fun refresh() {
        scope.launch {
            runCatching {
                projects = api.getProjects()
                tasks = api.getTasks()
            }.onFailure {
                message = "Nie udalo sie pobrac danych: ${it.message}"
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("Zadania", style = MaterialTheme.typography.headlineMedium)
            TextButton(onClick = onLogout) {
                Text("Wyloguj")
            }
        }

        Spacer(Modifier.height(12.dp))
        Button(onClick = { refresh() }) {
            Text("Odswiez")
        }

        Spacer(Modifier.height(20.dp))
        Text("Nowy projekt", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = projectName,
            onValueChange = { projectName = it },
            label = { Text("Nazwa projektu") },
        )
        Button(
            modifier = Modifier.padding(top = 8.dp),
            onClick = {
                scope.launch {
                    runCatching {
                        api.createProject(ProjectRequest(projectName))
                    }.onSuccess {
                        message = "Projekt dodany"
                        refresh()
                    }.onFailure {
                        message = "Blad projektu: ${it.message}"
                    }
                }
            },
        ) {
            Text("Dodaj projekt")
        }

        Spacer(Modifier.height(20.dp))
        Text("Nowe zadanie", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = taskTitle,
            onValueChange = { taskTitle = it },
            label = { Text("Tytul zadania") },
        )
        Button(
            modifier = Modifier.padding(top = 8.dp),
            enabled = projects.isNotEmpty(),
            onClick = {
                scope.launch {
                    val project = projects.first()
                    runCatching {
                        api.createTask(
                            TaskRequest(
                                title = taskTitle,
                                priority = "high",
                                project_id = project.id,
                            ),
                        )
                    }.onSuccess {
                        message = "Zadanie dodane"
                        refresh()
                    }.onFailure {
                        message = "Blad zadania: ${it.message}"
                    }
                }
            },
        ) {
            Text("Dodaj zadanie")
        }

        if (message.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(message)
        }

        Spacer(Modifier.height(20.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(tasks) { task ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(Modifier.padding(14.dp)) {
                        Text(task.title, style = MaterialTheme.typography.titleMedium)
                        Text("Status: ${task.status} | Priorytet: ${task.priority}")
                    }
                }
            }
        }
    }
}

