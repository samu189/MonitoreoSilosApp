package com.example.monitoreossilos.network

import com.example.monitoreossilos.model.Usuario

data class UsuarioDto(
    val id: Long,
    val nombre: String,
    val correo: String,
    val rol: String,
    val granjaAsignada: String? = "",
    val activo: Boolean? = true
)

data class LoginRequestDto(
    val correo: String,
    val password: String
)

data class RegistroRequestDto(
    val nombre: String,
    val correo: String,
    val password: String,
    val rol: String,
    val granjaAsignada: String,
    val activo: Boolean = true
)

data class RecuperarPasswordRequestDto(
    val correo: String,
    val nuevaPassword: String
)

data class ActualizarPerfilRequestDto(
    val nombre: String? = null,
    val granjaAsignada: String? = null,
    val password: String? = null
)

data class MensajeResponseDto(
    val mensaje: String? = null,
    val error: String? = null
)

fun UsuarioDto.toUsuario(): Usuario = Usuario.crear(
    id = id,
    nombre = nombre,
    correo = correo,
    rolCodigo = rol,
    granjaAsignada = granjaAsignada,
    activo = activo
)