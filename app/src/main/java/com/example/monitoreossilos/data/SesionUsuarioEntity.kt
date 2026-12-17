package com.example.monitoreossilos.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.monitoreossilos.model.Usuario

@Entity(tableName = "sesion_usuario")
data class SesionUsuarioEntity(
    @PrimaryKey val idLocal: Int = 1,
    val idUsuario: Long,
    val nombre: String,
    val correo: String,
    val rolCodigo: String,
    val granjaAsignada: String,
    val activo: Boolean,
    val fechaLogin: Long
)

fun SesionUsuarioEntity.toDomain(): Usuario = Usuario.crear(
    id = idUsuario,
    nombre = nombre,
    correo = correo,
    rolCodigo = rolCodigo,
    granjaAsignada = granjaAsignada,
    activo = activo
)

fun Usuario.toSesionEntity(
    fechaLogin: Long = System.currentTimeMillis()
): SesionUsuarioEntity = SesionUsuarioEntity(
    idLocal = 1,
    idUsuario = id,
    nombre = nombre,
    correo = correo,
    rolCodigo = rol.codigo,
    granjaAsignada = granjaAsignada,
    activo = activo,
    fechaLogin = fechaLogin
)