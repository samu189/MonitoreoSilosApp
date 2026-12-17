package com.example.monitoreossilos.model

import com.example.monitoreossilos.model.roles.RolFactory
import com.example.monitoreossilos.model.roles.RolUsuario

data class Usuario(
    val id: Long,
    val nombre: String,
    val correo: String,
    val rol: RolUsuario,
    val granjaAsignada: String = "",
    val activo: Boolean = true
) {
    companion object {
        fun crear(
            id: Long,
            nombre: String,
            correo: String,
            rolCodigo: String?,
            granjaAsignada: String?,
            activo: Boolean?
        ): Usuario = Usuario(
            id = id,
            nombre = nombre,
            correo = correo,
            rol = RolFactory.desdeCodigo(rolCodigo),
            granjaAsignada = granjaAsignada.orEmpty(),
            activo = activo ?: true
        )
    }
}