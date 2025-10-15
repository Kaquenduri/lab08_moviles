package com.kaquenduri.lab09

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch


class TaskViewModel(private val dao: TaskDao, private val daoNube: FirebaseFirestore) : ViewModel() {


    // Estado para la lista de tareas
    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    val tasks: StateFlow<List<Task>> = _tasks


    init {
        // Al inicializar, cargamos las tareas de la base de datos
        viewModelScope.launch {
            if (dao.getAllTasks(). isNotEmpty()){
                _tasks.value = dao.getAllTasks()
            }else{

                daoNube.collection("tasks").get().addOnSuccessListener { querySnapshot ->
                    for (doc in querySnapshot) {
                        val datos = doc.data
                        //Crear y almacenarlo en _tasks
                        val newTask = Task(description = datos["description"].toString(), isCompleted = datos["isCompleted"].toString().toBoolean())
                        _tasks.value += newTask
                    }
                }
            }
        }
    }


    // Función para añadir una nueva tarea
    fun addTask(description: String) {
        val newTask = Task(description = description)
        //Armamos el json para la base de datos
        val newTaskFirebase = hashMapOf(
            "description" to description,
            "isCompleted" to "false"
        )
        viewModelScope.launch {
            dao.insertTask(newTask)

            //mandar a la base de datos exterior:
            daoNube.collection("tasks").add(newTask)

            _tasks.value = dao.getAllTasks() // Recargamos la lista
        }
    }


    // Función para alternar el estado de completado de una tarea
    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            val updatedTask = task.copy(isCompleted = !task.isCompleted)
            dao.updateTask(updatedTask)
            _tasks.value = dao.getAllTasks() // Recargamos la lista
        }
    }


    // Función para eliminar todas las tareas
    fun deleteAllTasks() {
        viewModelScope.launch {
            dao.deleteAllTasks()
            _tasks.value = emptyList() // Vaciamos la lista en el estado
        }
    }
}
