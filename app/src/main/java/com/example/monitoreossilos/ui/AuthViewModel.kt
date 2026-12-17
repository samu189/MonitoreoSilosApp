package com.example.monitoreossilos.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.monitoreossilos.data.AuthRepository
import com.example.monitoreossilos.data.AuthResult
import com.example.monitoreossilos.model.Usuario
import com.example.monitoreossilos.validation.UsuarioValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val cargando: Boolean = false,
    val errorGeneral: String? = null,
    val mensajeExito: String? = null,
    val usuarios: List<Usuario> = emptyList()
)

class AuthViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    val usuarioActual: StateFlow<Usuario?> = repository.usuarioActual.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null
    )

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(
        correo: String,
        password: String,
        onExito: (Usuario) -> Unit = {}
    ) {
        val error = UsuarioValidator.validarCorreo(correo)
            ?: if (password.isBlank()) "La contraseña es obligatoria" else null

        if (error != null) {
            _uiState.update { it.copy(errorGeneral = error, mensajeExito = null) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, errorGeneral = null, mensajeExito = null) }
            when (val resultado = repository.login(correo, password)) {
                is AuthResult.Exito -> {
                    _uiState.update { it.copy(cargando = false) }
                    onExito(resultado.data)
                }
                is AuthResult.Error -> {
                    _uiState.update { it.copy(cargando = false, errorGeneral = resultado.mensaje) }
                }
            }
        }
    }

    fun registrar(
        nombre: String,
        correo: String,
        password: String,
        confirmacionPassword: String,
        rolCodigo: String,
        granjaAsignada: String,
        iniciarSesionAuto: Boolean = true,
        onExito: (Usuario) -> Unit = {}
    ) {
        val error = UsuarioValidator.validarNombre(nombre)
            ?: UsuarioValidator.validarCorreo(correo)
            ?: UsuarioValidator.validarPassword(password)
            ?: UsuarioValidator.validarConfirmacionPassword(password, confirmacionPassword)
            ?: UsuarioValidator.validarRol(rolCodigo)
            ?: UsuarioValidator.validarGranjaOpcional(granjaAsignada)

        if (error != null) {
            _uiState.update { it.copy(errorGeneral = error, mensajeExito = null) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, errorGeneral = null, mensajeExito = null) }
            when (
                val resultado = repository.registrar(
                    nombre = nombre,
                    correo = correo,
                    password = password,
                    rolCodigo = rolCodigo,
                    granjaAsignada = granjaAsignada,
                    iniciarSesionAuto = iniciarSesionAuto
                )
            ) {
                is AuthResult.Exito -> {
                    val mensaje = if (iniciarSesionAuto) {
                        "Cuenta creada correctamente."
                    } else {
                        "Usuario registrado correctamente."
                    }
                    _uiState.update { it.copy(cargando = false, mensajeExito = mensaje) }
                    if (!iniciarSesionAuto) cargarUsuarios()
                    onExito(resultado.data)
                }
                is AuthResult.Error -> {
                    _uiState.update { it.copy(cargando = false, errorGeneral = resultado.mensaje) }
                }
            }
        }
    }

    fun recuperarPassword(
        correo: String,
        nuevaPassword: String,
        confirmacionPassword: String,
        onExito: () -> Unit = {}
    ) {
        val error = UsuarioValidator.validarCorreo(correo)
            ?: UsuarioValidator.validarPassword(nuevaPassword)
            ?: UsuarioValidator.validarConfirmacionPassword(nuevaPassword, confirmacionPassword)

        if (error != null) {
            _uiState.update { it.copy(errorGeneral = error, mensajeExito = null) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, errorGeneral = null, mensajeExito = null) }
            when (val resultado = repository.recuperarPassword(correo, nuevaPassword)) {
                is AuthResult.Exito -> {
                    _uiState.update { it.copy(cargando = false, mensajeExito = resultado.data) }
                    onExito()
                }
                is AuthResult.Error -> {
                    _uiState.update { it.copy(cargando = false, errorGeneral = resultado.mensaje) }
                }
            }
        }
    }

    fun actualizarPerfil(
        nombre: String,
        granjaAsignada: String,
        nuevaPassword: String = "",
        confirmacionPassword: String = "",
        onExito: (Usuario) -> Unit = {}
    ) {
        val actual = usuarioActual.value
        if (actual == null) {
            _uiState.update { it.copy(errorGeneral = "No hay una sesión activa.") }
            return
        }

        val error = UsuarioValidator.validarNombre(nombre)
            ?: UsuarioValidator.validarGranjaOpcional(granjaAsignada)
            ?: if (nuevaPassword.isNotBlank()) {
                UsuarioValidator.validarPassword(nuevaPassword)
                    ?: UsuarioValidator.validarConfirmacionPassword(
                        nuevaPassword,
                        confirmacionPassword
                    )
            } else {
                null
            }

        if (error != null) {
            _uiState.update { it.copy(errorGeneral = error, mensajeExito = null) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, errorGeneral = null, mensajeExito = null) }
            when (
                val resultado = repository.actualizarPerfil(
                    id = actual.id,
                    nombre = nombre,
                    granjaAsignada = granjaAsignada,
                    nuevaPassword = nuevaPassword
                )
            ) {
                is AuthResult.Exito -> {
                    _uiState.update {
                        it.copy(cargando = false, mensajeExito = "Perfil actualizado correctamente.")
                    }
                    onExito(resultado.data)
                }
                is AuthResult.Error -> {
                    _uiState.update { it.copy(cargando = false, errorGeneral = resultado.mensaje) }
                }
            }
        }
    }

    fun cargarUsuarios() {
        val actual = usuarioActual.value
        if (actual == null || !actual.rol.puedeGestionarUsuarios()) {
            _uiState.update {
                it.copy(errorGeneral = "Tu rol no tiene permisos para gestionar usuarios.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, errorGeneral = null) }
            when (val resultado = repository.listarUsuarios()) {
                is AuthResult.Exito -> {
                    _uiState.update { it.copy(cargando = false, usuarios = resultado.data) }
                }
                is AuthResult.Error -> {
                    _uiState.update { it.copy(cargando = false, errorGeneral = resultado.mensaje) }
                }
            }
        }
    }

    fun eliminarUsuario(id: Long, onExito: () -> Unit = {}) {
        val actual = usuarioActual.value
        if (actual == null || !actual.rol.puedeGestionarUsuarios()) {
            _uiState.update {
                it.copy(errorGeneral = "Tu rol no tiene permisos para eliminar usuarios.")
            }
            return
        }
        if (actual.id == id) {
            _uiState.update { it.copy(errorGeneral = "No puedes eliminar tu propia cuenta activa.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, errorGeneral = null, mensajeExito = null) }
            when (val resultado = repository.eliminarUsuario(id)) {
                is AuthResult.Exito -> {
                    _uiState.update {
                        it.copy(cargando = false, mensajeExito = "Usuario eliminado.")
                    }
                    cargarUsuarios()
                    onExito()
                }
                is AuthResult.Error -> {
                    _uiState.update { it.copy(cargando = false, errorGeneral = resultado.mensaje) }
                }
            }
        }
    }

    fun cerrarSesion() {
        viewModelScope.launch {
            repository.cerrarSesion()
            _uiState.value = AuthUiState()
        }
    }

    fun limpiarMensajes() {
        _uiState.update { it.copy(errorGeneral = null, mensajeExito = null) }
    }
}

class AuthViewModelFactory(
    private val repository: AuthRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            return AuthViewModel(repository) as T
        }
        throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    }
}