package com.example.monitoreossilos.validation

import com.example.monitoreossilos.model.roles.RolFactory

object UsuarioValidator {

    private val regexCorreo = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun validarNombre(valor: String): String? = when {
        valor.isBlank() -> "El nombre es obligatorio"
        valor.trim().length < 3 -> "El nombre debe tener al menos 3 caracteres"
        valor.trim().length > 60 -> "El nombre no puede superar los 60 caracteres"
        else -> null
    }

    fun validarCorreo(valor: String): String? = when {
        valor.isBlank() -> "El correo es obligatorio"
        !regexCorreo.matches(valor.trim()) -> "Ingresa un correo válido"
        else -> null
    }

    fun validarPassword(valor: String): String? = when {
        valor.isBlank() -> "La contraseña es obligatoria"
        valor.trim().length < 6 -> "La contraseña debe tener al menos 6 caracteres"
        else -> null
    }

    fun validarConfirmacionPassword(
        password: String,
        confirmacion: String
    ): String? = when {
        confirmacion.isBlank() -> "Confirma tu contraseña"
        password != confirmacion -> "Las contraseñas no coinciden"
        else -> null
    }

    fun validarGranjaOpcional(valor: String): String? = when {
        valor.trim().length > 40 -> "La granja no puede superar los 40 caracteres"
        else -> null
    }

    fun validarRol(codigo: String?): String? {
        val rolesValidos = RolFactory.obtenerTodos().map { it.codigo }.toSet()
        val normalizado = codigo?.trim()?.uppercase()
        return if (normalizado == null || normalizado !in rolesValidos) {
            "Selecciona un rol válido"
        } else {
            null
        }
    }
}