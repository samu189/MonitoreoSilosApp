package com.example.monitoreossilos.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(
    authViewModel: AuthViewModel,
    onVolverClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {},
    onGestionUsuariosClick: (() -> Unit)? = null
) {
    val usuario by authViewModel.usuarioActual.collectAsState()
    val uiState by authViewModel.uiState.collectAsState()

    var notificationsEnabled by remember { mutableStateOf(true) }
    var mostrarDialogoEditar by remember { mutableStateOf(false) }

    var editNombre by remember { mutableStateOf("") }
    var editGranja by remember { mutableStateOf("") }
    var editPassword by remember { mutableStateOf("") }
    var editConfirmPassword by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi Perfil", fontWeight = FontWeight.Bold) },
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (!uiState.mensajeExito.isNullOrBlank()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = uiState.mensajeExito.orEmpty(),
                        color = Color(0xFF2E7D32),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            if (!mostrarDialogoEditar && !uiState.errorGeneral.isNullOrBlank()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = uiState.errorGeneral.orEmpty(),
                        color = Color(0xFFC62828),
                        fontSize = 14.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Tarjeta Principal de Usuario
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE1F5FE)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Avatar de Usuario",
                            modifier = Modifier.size(48.dp),
                            tint = Color(0xFF0288D1)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = usuario?.nombre ?: "Sin sesión activa",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )

                    Text(
                        text = usuario?.correo ?: "—",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Surface(
                        color = Color(0xFFE1F5FE),
                        shape = CircleShape
                    ) {
                        Text(
                            text = usuario?.rol?.nombreVisible ?: "Sin rol",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF0288D1)
                        )
                    }

                    if (usuario != null) {
                        Spacer(modifier = Modifier.height(14.dp))
                        FilledTonalButton(
                            onClick = {
                                val actual = usuario ?: return@FilledTonalButton
                                editNombre = actual.nombre
                                editGranja = actual.granjaAsignada
                                editPassword = ""
                                editConfirmPassword = ""
                                authViewModel.limpiarMensajes()
                                mostrarDialogoEditar = true
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Editar Perfil")
                        }
                    }
                }
            }

            // Sección de Datos Personales y Permisos del Rol
            Text(
                text = "Información y Permisos",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color(0xFF1E293B)
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    PerfilInfoRow(
                        icon = Icons.Default.Home,
                        label = "Granja Asignada",
                        value = usuario?.granjaAsignada?.ifBlank { "Todas / Sin asignar" } ?: "—"
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = Color(0xFFF1F5F9)
                    )
                    PerfilInfoRow(
                        icon = Icons.Default.Badge,
                        label = "Descripción del Rol",
                        value = usuario?.rol?.descripcion ?: "—"
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = Color(0xFFF1F5F9)
                    )
                    PerfilInfoRow(
                        icon = Icons.Default.Security,
                        label = "Permisos Activos",
                        value = usuario?.rol?.obtenerResumenPermisos() ?: "—"
                    )
                }
            }

            // Acceso exclusivo para ADMIN (se conectará a la pantalla de usuarios en el Paso 5)
            if (usuario?.rol?.puedeGestionarUsuarios() == true && onGestionUsuariosClick != null) {
                Button(
                    onClick = onGestionUsuariosClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0288D1))
                ) {
                    Icon(imageVector = Icons.Default.Group, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Gestionar Usuarios", fontWeight = FontWeight.Bold)
                }
            }

            // Configuración
            Text(
                text = "Configuración",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color(0xFF1E293B)
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = null,
                                tint = Color(0xFF0288D1)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(text = "Notificaciones de Alerta", fontSize = 14.sp)
                        }
                        Switch(
                            checked = notificationsEnabled,
                            onCheckedChange = { notificationsEnabled = it }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Botón de Salir
            OutlinedButton(
                onClick = {
                    authViewModel.cerrarSesion()
                    onLogoutClick()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFDC2626))
            ) {
                Icon(imageVector = Icons.Default.ExitToApp, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Cerrar Sesión", fontWeight = FontWeight.Bold)
            }
        }
    }

    if (mostrarDialogoEditar) {
        AlertDialog(
            onDismissRequest = {
                if (!uiState.cargando) {
                    authViewModel.limpiarMensajes()
                    mostrarDialogoEditar = false
                }
            },
            title = { Text("Editar Perfil", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editNombre,
                        onValueChange = {
                            editNombre = it
                            authViewModel.limpiarMensajes()
                        },
                        label = { Text("Nombre") },
                        singleLine = true,
                        enabled = !uiState.cargando,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = editGranja,
                        onValueChange = {
                            editGranja = it
                            authViewModel.limpiarMensajes()
                        },
                        label = { Text("Granja asignada") },
                        singleLine = true,
                        enabled = !uiState.cargando,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = editPassword,
                        onValueChange = {
                            editPassword = it
                            authViewModel.limpiarMensajes()
                        },
                        label = { Text("Nueva contraseña (opcional)") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        enabled = !uiState.cargando,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (editPassword.isNotBlank()) {
                        OutlinedTextField(
                            value = editConfirmPassword,
                            onValueChange = {
                                editConfirmPassword = it
                                authViewModel.limpiarMensajes()
                            },
                            label = { Text("Confirmar nueva contraseña") },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true,
                            enabled = !uiState.cargando,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (!uiState.errorGeneral.isNullOrBlank()) {
                        Text(
                            text = uiState.errorGeneral.orEmpty(),
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 13.sp
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        authViewModel.actualizarPerfil(
                            nombre = editNombre,
                            granjaAsignada = editGranja,
                            nuevaPassword = editPassword,
                            confirmacionPassword = editConfirmPassword
                        ) {
                            mostrarDialogoEditar = false
                        }
                    },
                    enabled = !uiState.cargando
                ) {
                    if (uiState.cargando) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Guardar")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        authViewModel.limpiarMensajes()
                        mostrarDialogoEditar = false
                    },
                    enabled = !uiState.cargando
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun PerfilInfoRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFF0288D1),
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = label, fontSize = 12.sp, color = Color.Gray)
            Text(
                text = value,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1E293B)
            )
        }
    }
}