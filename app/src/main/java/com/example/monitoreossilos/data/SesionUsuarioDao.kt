package com.example.monitoreossilos.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SesionUsuarioDao {

    @Query("SELECT * FROM sesion_usuario WHERE idLocal = 1 LIMIT 1")
    fun observarSesion(): Flow<SesionUsuarioEntity?>

    @Query("SELECT * FROM sesion_usuario WHERE idLocal = 1 LIMIT 1")
    suspend fun obtenerSesion(): SesionUsuarioEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarSesion(sesion: SesionUsuarioEntity)

    @Query("DELETE FROM sesion_usuario")
    suspend fun cerrarSesion()
}