package com.example.monitoreossilos.data

import com.example.monitoreossilos.model.Usuario
import com.example.monitoreossilos.network.ActualizarPerfilRequestDto
import com.example.monitoreossilos.network.LoginRequestDto
import com.example.monitoreossilos.network.MensajeResponseDto
import com.example.monitoreossilos.network.RecuperarPasswordRequestDto
import com.example.monitoreossilos.network.RegistroRequestDto
import com.example.monitoreossilos.network.UsuarioApiService
import com.example.monitoreossilos.network.toUsuario
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.Response
import java.io.IOException

sealed class AuthResult<out T> {
    data class Exito<T>(val data: T) : AuthResult<T>()
    data class Error(val mensaje: String) : AuthResult<Nothing>()
}

class AuthRepository(
    private val api: UsuarioApiService,
    private val sesionDao: SesionUsuarioDao
) {
    private val gson = Gson()

    val usuarioActual: Flow<Usuario?> =
        sesionDao.observarSesion().map { it?.toDomain() }

    suspend fun login(correo: String, password: String): AuthResult<Usuario> =
        ejecutar {
            val respuesta = api.login(
                LoginRequestDto(
                    correo = correo.trim().lowercase(),
                    password = password
                )
            )
            val cuerpo = respuesta.body()
            if (respuesta.isSuccessful && cuerpo != null) {
                val usuario = cuerpo.toUsuario()
                sesionDao.guardarSesion(usuario.toSesionEntity())
                AuthResult.Exito(usuario)
            } else {
                AuthResult.Error(extraerMensajeError(respuesta))
            }
        }

    suspend fun registrar(
        nombre: String,
        correo: String,
        password: String,
        rolCodigo: String,
        granjaAsignada: String,
        iniciarSesionAuto: Boolean = true
    ): AuthResult<Usuario> = ejecutar {
        val respuesta = api.registrar(
            RegistroRequestDto(
                nombre = nombre.trim(),
                correo = correo.trim().lowercase(),
                password = password,
                rol = rolCodigo.trim().uppercase(),
                granjaAsignada = granjaAsignada.trim(),
                activo = true
            )
        )
        val cuerpo = respuesta.body()
        if (respuesta.isSuccessful && cuerpo != null) {
            val usuario = cuerpo.toUsuario()
            if (iniciarSesionAuto) {
                sesionDao.guardarSesion(usuario.toSesionEntity())
            }
            AuthResult.Exito(usuario)
        } else {
            AuthResult.Error(extraerMensajeError(respuesta))
        }
    }

    suspend fun recuperarPassword(
        correo: String,
        nuevaPassword: String
    ): AuthResult<String> = ejecutar {
        val respuesta = api.recuperarPassword(
            RecuperarPasswordRequestDto(
                correo = correo.trim().lowercase(),
                nuevaPassword = nuevaPassword
            )
        )
        if (respuesta.isSuccessful) {
            AuthResult.Exito(
                respuesta.body()?.mensaje ?: "Contraseña actualizada correctamente."
            )
        } else {
            AuthResult.Error(extraerMensajeError(respuesta))
        }
    }

    suspend fun actualizarPerfil(
        id: Long,
        nombre: String?,
        granjaAsignada: String?,
        nuevaPassword: String?
    ): AuthResult<Usuario> = ejecutar {
        val respuesta = api.actualizarPerfil(
            id = id,
            request = ActualizarPerfilRequestDto(
                nombre = nombre?.trim()?.takeIf { it.isNotBlank() },
                granjaAsignada = granjaAsignada?.trim(),
                password = nuevaPassword?.takeIf { it.isNotBlank() }
            )
        )
        val cuerpo = respuesta.body()
        if (respuesta.isSuccessful && cuerpo != null) {
            val usuario = cuerpo.toUsuario()
            val sesionLocal = sesionDao.obtenerSesion()
            if (sesionLocal?.idUsuario == id) {
                sesionDao.guardarSesion(
                    usuario.toSesionEntity(fechaLogin = sesionLocal.fechaLogin)
                )
            }
            AuthResult.Exito(usuario)
        } else {
            AuthResult.Error(extraerMensajeError(respuesta))
        }
    }

    suspend fun listarUsuarios(): AuthResult<List<Usuario>> = ejecutar {
        val respuesta = api.listarUsuarios()
        val cuerpo = respuesta.body()
        if (respuesta.isSuccessful && cuerpo != null) {
            AuthResult.Exito(cuerpo.map { it.toUsuario() })
        } else {
            AuthResult.Error(extraerMensajeError(respuesta))
        }
    }

    suspend fun eliminarUsuario(id: Long): AuthResult<Unit> = ejecutar {
        val respuesta = api.eliminarUsuario(id)
        if (respuesta.isSuccessful) {
            if (sesionDao.obtenerSesion()?.idUsuario == id) {
                sesionDao.cerrarSesion()
            }
            AuthResult.Exito(Unit)
        } else {
            AuthResult.Error(extraerMensajeError(respuesta))
        }
    }

    suspend fun cerrarSesion() {
        sesionDao.cerrarSesion()
    }

    private suspend fun <T> ejecutar(
        bloque: suspend () -> AuthResult<T>
    ): AuthResult<T> = try {
        bloque()
    } catch (e: CancellationException) {
        throw e
    } catch (e: IOException) {
        AuthResult.Error(
            "No se pudo conectar con el servidor. Verifica que Spring Boot esté activo en el puerto 8081."
        )
    } catch (e: Exception) {
        AuthResult.Error(e.localizedMessage ?: "Ocurrió un error inesperado.")
    }

    private fun extraerMensajeError(respuesta: Response<*>): String {
        val raw = try {
            respuesta.errorBody()?.string()
        } catch (_: Exception) {
            null
        }
        val mensajeBackend = raw?.let {
            try {
                gson.fromJson(it, MensajeResponseDto::class.java)?.error
            } catch (_: Exception) {
                null
            }
        }
        if (!mensajeBackend.isNullOrBlank()) return mensajeBackend

        return when (respuesta.code()) {
            400 -> "Revisa los datos ingresados."
            401 -> "Credenciales inválidas o usuario inactivo."
            404 -> "Usuario no encontrado."
            409 -> "El correo ya está registrado."
            else -> "Error del servidor (HTTP ${respuesta.code()})."
        }
    }
}