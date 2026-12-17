package com.example.monitoreossilos.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.monitoreossilos.model.roles.RolFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroScreen(
    authViewModel: AuthViewModel,
    onRegistroSuccess: () -> Unit,
    onVolverClick: () -> Unit
) {
    val uiState by authViewModel.uiState.collectAsState()
    val rolesDisponibles = remember { RolFactory.obtenerTodos() }

    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var granjaAsignada by remember { mutableStateOf("") }
    var rolSeleccionado by remember { mutableStateOf("OPERADOR") }
    var password by remember { mutableStateOf("") }
    var confirmarPassword by remember { mutableStateOf("") }
    var mostrarPassword by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Crear Cuenta", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            authViewModel.limpiarMensajes()
                            onVolverClick()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0288D1),
                    titleContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF4F6F9))
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = nombre,
                onValueChange = {
                    nombre = it
                    authViewModel.limpiarMensajes()
                },
                label = { Text("Nombre completo") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                singleLine = true,
                enabled = !uiState.cargando,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = correo,
                onValueChange = {
                    correo = it
                    authViewModel.limpiarMensajes()
                },
                label = { Text("Correo electrónico") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                enabled = !uiState.cargando,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = granjaAsignada,
                onValueChange = {
                    granjaAsignada = it
                    authViewModel.limpiarMensajes()
                },
                label = { Text("Granja asignada (opcional)") },
                placeholder = { Text("Ej: Granja Norte") },
                leadingIcon = { Icon(Icons.Default.Home, contentDescription = null) },
                singleLine = true,
                enabled = !uiState.cargando,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Selecciona tu rol",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Color(0xFF1E293B)
            )

            rolesDisponibles.forEach { rol ->
                val seleccionado = rolSeleccionado == rol.codigo
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !uiState.cargando) {
                            rolSeleccionado = rol.codigo
                            authViewModel.limpiarMensajes()
                        },
                    shape = RoundedCornerShape(12.dp),
                    color = if (seleccionado) Color(0xFFE1F5FE) else Color.White,
                    border = BorderStroke(
                        width = if (seleccionado) 1.5.dp else 1.dp,
                        color = if (seleccionado) Color(0xFF0288D1) else Color(0xFFCBD5E1)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = seleccionado,
                            onClick = {
                                rolSeleccionado = rol.codigo
                                authViewModel.limpiarMensajes()
                            },
                            enabled = !uiState.cargando
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = rol.nombreVisible,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = Color(0xFF1E293B)
                            )
                            Text(
                                text = rol.descripcion,
                                fontSize = 12.sp,
                                color = Color(0xFF475569)
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    authViewModel.limpiarMensajes()
                },
                label = { Text("Contraseña (mínimo 6 caracteres)") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = { mostrarPassword = !mostrarPassword }) {
                        Icon(
                            imageVector = if (mostrarPassword) {
                                Icons.Default.VisibilityOff
                            } else {
                                Icons.Default.Visibility
                            },
                            contentDescription = "Mostrar u ocultar contraseña"
                        )
                    }
                },
                visualTransformation = if (mostrarPassword) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                enabled = !uiState.cargando,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = confirmarPassword,
                onValueChange = {
                    confirmarPassword = it
                    authViewModel.limpiarMensajes()
                },
                label = { Text("Confirmar contraseña") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                visualTransformation = if (mostrarPassword) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                enabled = !uiState.cargando,
                modifier = Modifier.fillMaxWidth()
            )

            if (!uiState.errorGeneral.isNullOrBlank()) {
                Text(
                    text = uiState.errorGeneral.orEmpty(),
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 14.sp
                )
            }

            Button(
                onClick = {
                    authViewModel.registrar(
                        nombre = nombre,
                        correo = correo,
                        password = password,
                        confirmacionPassword = confirmarPassword,
                        rolCodigo = rolSeleccionado,
                        granjaAsignada = granjaAsignada,
                        iniciarSesionAuto = true
                    ) {
                        onRegistroSuccess()
                    }
                },
                enabled = !uiState.cargando,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                if (uiState.cargando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Registrarme", fontSize = 16.sp)
                }
            }
        }
    }
}