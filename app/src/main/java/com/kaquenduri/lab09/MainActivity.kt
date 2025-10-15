package com.kaquenduri.lab09

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.room.Room
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.launch
import com.kaquenduri.lab09.TaskDatabase
import com.kaquenduri.lab09.TaskViewModel
import com.kaquenduri.lab09.ui.theme.Lab08Theme
import com.google.firebase.initialize // Importa la extensión para initialize



class MainActivity : ComponentActivity() {
    @SuppressLint("ViewModelConstructorInComposable")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        crearCanalNotificacion(this)
        setContent {
            Firebase.initialize(this)
            val dbNube = Firebase.firestore

            val db = Room.databaseBuilder(
                applicationContext,
                TaskDatabase::class.java,
                "task_db"
            ).build()


            val taskDao = db.taskDao()
            val viewModel = TaskViewModel(taskDao, dbNube)


            TaskScreen(viewModel)

        }
    }
}





@Composable
fun TaskScreen(viewModel: TaskViewModel) {
    val tasks by viewModel.tasks.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    var newTaskDescription by remember { mutableStateOf("") }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        TextField(
            value = newTaskDescription,
            onValueChange = { newTaskDescription = it },
            label = { Text("Nueva tarea") },
            modifier = Modifier.fillMaxWidth()
        )


        Button(
            onClick = {
                if (newTaskDescription.isNotEmpty()) {
                    viewModel.addTask(newTaskDescription)
                    newTaskDescription = ""
                }
            },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        ) {
            Text("Agregar tarea")
        }


        Spacer(modifier = Modifier.height(16.dp))


        tasks.forEach { task ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = task.description)
                Button(onClick = { viewModel.toggleTaskCompletion(task) }) {
                    Text(if (task.isCompleted) "Completada" else "Pendiente")

                }
            }

        }


        Button(
            onClick = { coroutineScope.launch { viewModel.deleteAllTasks() } },
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
        ) {
            Text("Eliminar todas las tareas")
        }

        Button(
            onClick = {
                val pendientes = mutableListOf<String>()
                tasks.forEach { task ->
                if(!task.isCompleted){
                    pendientes.add(task.description)
                }

                mostrarNotificacion(context, "Tareas faltantes: $pendientes")
            }},
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
        ) {
            Text("Tareas pendientes")
        }

    }
}
