package com.example.datossinmvvm

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Delete

@Dao
interface UserDao {

    // Obtener todos los usuarios
    @Query("SELECT * FROM User")
    suspend fun getAll(): List<User>

    // Insertar un usuario
    @Insert
    suspend fun insert(user: User)

    // Eliminar un usuario específico
    @Delete
    suspend fun delete(user: User)

    // Obtener el último usuario añadido (mayor ID)
    @Query("SELECT * FROM User ORDER BY uid DESC LIMIT 1")
    suspend fun getLastUser(): User?
}
