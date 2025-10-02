package com.example.datossinmvvm

import android.content.Context
import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.room.Room
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenUser() {
    val context = LocalContext.current
    val db = crearDatabase(context)
    val dao = db.userDao()
    val coroutineScope = rememberCoroutineScope()

    var id by remember { mutableStateOf("") }
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var dataUser = remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gestión de Usuarios") },
                actions = {
                    // Acción: Agregar Usuario
                    IconButton(onClick = {
                        val user = User(0, firstName, lastName)
                        coroutineScope.launch {
                            AgregarUsuario(user, dao)
                            val data = getUsers(dao)
                            dataUser.value = data
                        }
                        firstName = ""
                        lastName = ""
                    }) {
                        Text("➕")
                    }

                    // Acción: Listar Usuarios
                    IconButton(onClick = {
                        coroutineScope.launch {
                            val data = getUsers(dao)
                            dataUser.value = data
                        }
                    }) {
                        Text("📋")
                    }
                }
            )
        },
        content = { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {
                Spacer(Modifier.height(16.dp))

                // ID (solo lectura, autogenerado en BD)
                OutlinedTextField(
                    value = id,
                    onValueChange = { id = it },
                    label = { Text("ID (auto)") },
                    readOnly = true,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Nombre
                OutlinedTextField(
                    value = firstName,
                    onValueChange = { firstName = it },
                    label = { Text("First Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Apellido
                OutlinedTextField(
                    value = lastName,
                    onValueChange = { lastName = it },
                    label = { Text("Last Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(16.dp))

                // Botón eliminar último usuario
                Button(
                    onClick = {
                        coroutineScope.launch {
                            EliminarUltimoUsuario(dao)
                            val data = getUsers(dao)
                            dataUser.value = data
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Eliminar Último Usuario", fontSize = 16.sp)
                }

                Spacer(Modifier.height(16.dp))

                // Mostrar usuarios
                Text(
                    text = dataUser.value,
                    fontSize = 18.sp
                )
            }
        }
    )
}

// Función para crear la base de datos
@Composable
fun crearDatabase(context: Context): UserDatabase {
    return Room.databaseBuilder(
        context,
        UserDatabase::class.java,
        "user_db"
    ).build()
}

// Función para obtener todos los usuarios
suspend fun getUsers(dao: UserDao): String {
    val users = dao.getAll()
    var rpta = ""
    users.forEach { user ->
        rpta += "${user.uid}: ${user.firstName} - ${user.lastName}\n"
    }
    return rpta
}

// Función para agregar un usuario
suspend fun AgregarUsuario(user: User, dao: UserDao) {
    try {
        dao.insert(user)
    } catch (e: Exception) {
        Log.e("User", "Error insert: ${e.message}")
    }
}

// Función para eliminar el último usuario
suspend fun EliminarUltimoUsuario(dao: UserDao) {
    try {
        val lastUser = dao.getLastUser()
        lastUser?.let {
            dao.delete(it)
            Log.i("User", "Usuario eliminado: ${it.uid} - ${it.firstName} ${it.lastName}")
        }
    } catch (e: Exception) {
        Log.e("User", "Error delete: ${e.message}")
    }
}
