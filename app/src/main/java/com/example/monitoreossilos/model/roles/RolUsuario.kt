package com.example.monitoreossilos.model.roles

/**
 * Clase base abstracta para los 4 roles del sistema.
 * El resto de la app trabaja contra este tipo (polimorfismo)
 * sin preguntar por Strings de rol en la UI.
 */
abstract class RolUsuario(
    val codigo: String,
    val nombreVisible: String,
    val descripcion: String
) {
    abstract fun puedeCrearSilo(): Boolean
    abstract fun puedeEditarSilo(): Boolean
    abstract fun puedeEliminarSilo(): Boolean
    abstract fun puedeGestionarUsuarios(): Boolean
    abstract fun puedeVerAlertas(): Boolean
    abstract fun obtenerResumenPermisos(): String

    /**
     * Permite diferenciar la edición operativa (nivel y foto)
     * de la edición completa de estructura del silo.
     */
    open fun soloActualizaNivelYFoto(): Boolean = false

    override fun equals(other: Any?): Boolean =
        other is RolUsuario && other.codigo == codigo

    override fun hashCode(): Int = codigo.hashCode()
}

class RolAdmin : RolUsuario(
    codigo = "ADMIN",
    nombreVisible = "Administrador",
    descripcion = "Control total sobre silos, granjas, alertas y gestión de usuarios."
) {
    override fun puedeCrearSilo(): Boolean = true
    override fun puedeEditarSilo(): Boolean = true
    override fun puedeEliminarSilo(): Boolean = true
    override fun puedeGestionarUsuarios(): Boolean = true
    override fun puedeVerAlertas(): Boolean = true
    override fun obtenerResumenPermisos(): String =
        "Crear, editar y eliminar silos • Todas las granjas • Gestionar usuarios"
}

class RolEncargado : RolUsuario(
    codigo = "ENCARGADO",
    nombreVisible = "Encargado de Granja",
    descripcion = "Administra la operación de silos y reportes sin eliminar silos ni usuarios."
) {
    override fun puedeCrearSilo(): Boolean = true
    override fun puedeEditarSilo(): Boolean = true
    override fun puedeEliminarSilo(): Boolean = false
    override fun puedeGestionarUsuarios(): Boolean = false
    override fun puedeVerAlertas(): Boolean = true
    override fun obtenerResumenPermisos(): String =
        "Crear y editar silos • Alertas y reportes • Sin eliminar ni administrar usuarios"
}

class RolOperador : RolUsuario(
    codigo = "OPERADOR",
    nombreVisible = "Operador de Planta",
    descripcion = "Actualiza el nivel actual y la fotografía operativa de los silos."
) {
    override fun puedeCrearSilo(): Boolean = false
    override fun puedeEditarSilo(): Boolean = true
    override fun puedeEliminarSilo(): Boolean = false
    override fun puedeGestionarUsuarios(): Boolean = false
    override fun puedeVerAlertas(): Boolean = true
    override fun soloActualizaNivelYFoto(): Boolean = true
    override fun obtenerResumenPermisos(): String =
        "Solo actualiza nivel y foto • Consulta operativa y alertas"
}

class RolAuditor : RolUsuario(
    codigo = "AUDITOR",
    nombreVisible = "Auditor / Consulta",
    descripcion = "Acceso exclusivamente de lectura a silos y alertas."
) {
    override fun puedeCrearSilo(): Boolean = false
    override fun puedeEditarSilo(): Boolean = false
    override fun puedeEliminarSilo(): Boolean = false
    override fun puedeGestionarUsuarios(): Boolean = false
    override fun puedeVerAlertas(): Boolean = true
    override fun obtenerResumenPermisos(): String =
        "Solo lectura de silos y alertas • Sin permisos de modificación"
}

/**
 * Único punto del sistema que traduce el código String del backend
 * a una instancia polimórfica de RolUsuario.
 */
object RolFactory {
    fun desdeCodigo(codigo: String?): RolUsuario {
        return when (codigo?.trim()?.uppercase()) {
            "ADMIN" -> RolAdmin()
            "ENCARGADO" -> RolEncargado()
            "OPERADOR" -> RolOperador()
            "AUDITOR" -> RolAuditor()
            else -> RolAuditor() // Menor privilegio ante un rol desconocido
        }
    }

    fun obtenerTodos(): List<RolUsuario> = listOf(
        RolAdmin(),
        RolEncargado(),
        RolOperador(),
        RolAuditor()
    )
}