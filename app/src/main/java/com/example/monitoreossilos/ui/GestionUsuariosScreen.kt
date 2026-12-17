package com.example.monitoreossilos.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.monitoreossilos.model.Usuario
import com.example.monitoreossilos.model.roles.RolFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GestionUsuariosScreen(
    authViewModel: AuthViewModel,
    onVolverClick: () -> Unit
) {
    val usuarioActual by authViewModel.usuarioActual.collectAsState()
    val uiState by authViewModel.uiState.collectAsState()
    val puedeGestionar = usuarioActual?.rol?.puedeGestionarUsuarios() == true
    val rolesDisponibles = remember { RolFactory.obtenerTodos() }

    var mostrarDialogoNuevo by remember { mutableStateOf(false) }
    var usuarioAEliminar by remember { mutableStateOf<Usuario?>(null) }

    var nuevoNombre by remember { mutableStateOf("") }
    var nuevoCorreo by remember { mutableStateOf("") }
    var nuevaGranja by remember { mutableStateOf("") }
    var nuevoRol by remember { mutableStateOf("OPERADOR") }
    var nuevaPassword by remember { mutableStateOf("") }
    var confirmarPassword by remember { mutableStateOf("") }

    LaunchedEffect(usuarioActual?.id, puedeGestionar) {
        if (puedeGestionar) {
            authViewModel.cargarUsuarios()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gestión de Usuarios", fontWeight = FontWeight.Bold) },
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
                actions = {
                    if (puedeGestionar) {
                        IconButton(
                            onClick = { authViewModel.cargarUsuarios() },
                            enabled = !uiState.cargando
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Actualizar lista",
                                tint = Color.White
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0288D1),
                    titleContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            if (puedeGestionar) {
                FloatingActionButton(
                    onClick = {
                        nuevoNombre = ""
                        nuevoCorreo = ""
                        nuevaGranja = ""
                        nuevoRol = "OPERADOR"
                        nuevaPassword = ""
                        confirmarPassword = ""
                        authViewModel.limpiarMensajes()
                        mostrarDialogoNuevo = true
                    },
                    containerColor = Color(0xFF0288D1),
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Crear usuario")
                }
            }
        }
    ) { paddingValues ->

        if (!puedeGestionar) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(Color(0xFFF4F6F9))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = Color(0xFFDC2626),
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = "Acceso exclusivo de Administrador",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Tu rol actual no tiene permisos para gestionar usuarios.",
                            fontSize = 14.sp,
                            color = Color(0xFF475569),
                            textAlign = TextAlign.Center
                        )
                        Button(onClick = onVolverClick) {
                            Text("Volver")
                        }
                    }
                }
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF4F6F9))
        ) {
            if (!uiState.mensajeExito.isNullOrBlank()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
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

            if (!mostrarDialogoNuevo && !uiState.errorGeneral.isNullOrBlank()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = uiState.errorGeneral.orEmpty(),
                        color = Color(0xFFC62828),
                        fontSize = 14.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            if (uiState.cargando && uiState.usuarios.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFF0288D1))
                }
            } else if (uiState.usuarios.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No se encontraron usuarios registrados.",
                        color = Color(0xFF475569),
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 12.dp,
                        bottom = 88.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "${uiState.usuarios.size} usuarios registrados",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF475569)
                        )
                    }

                    items(items = uiState.usuarios, key = { it.id }) { usuario ->
                        UsuarioCardItem(
                            usuario = usuario,
                            esUsuarioActual = usuario.id == usuarioActual?.id,
                            onEliminarClick = {
                                authViewModel.limpiarMensajes()
                                usuarioAEliminar = usuario
                            }
                        )
                    }
                }
            }
        }
    }

    if (mostrarDialogoNuevo) {
        AlertDialog(
            onDismissRequest = {
                if (!uiState.cargando) {
                    authViewModel.limpiarMensajes()
                    mostrarDialogoNuevo = false
                }
            },
            title = { Text("Crear nuevo usuario", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = nuevoNombre,
                        onValueChange = {
                            nuevoNombre = it
                            authViewModel.limpiarMensajes()
                        },
                        label = { Text("Nombre completo") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                        singleLine = true,
                        enabled = !uiState.cargando,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = nuevoCorreo,
                        onValueChange = {
                            nuevoCorreo = it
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
                        value = nuevaGranja,
                        onValueChange = {
                            nuevaGranja = it
                            authViewModel.limpiarMensajes()
                        },
                        label = { Text("Granja asignada (opcional)") },
                        leadingIcon = { Icon(Icons.Default.Home, contentDescription = null) },
                        singleLine = true,
                        enabled = !uiState.cargando,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "Rol",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )

                    rolesDisponibles.forEach { rol ->
                        val seleccionado = nuevoRol == rol.codigo
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !uiState.cargando) {
                                    nuevoRol = rol.codigo
                                    authViewModel.limpiarMensajes()
                                },
                            shape = RoundedCornerShape(10.dp),
                            color = if (seleccionado) Color(0xFFE1F5FE) else Color(0xFFF8FAFC),
                            border = BorderStroke(
                                width = if (seleccionado) 1.5.dp else 1.dp,
                                color = if (seleccionado) Color(0xFF0288D1) else Color(0xFFCBD5E1)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = seleccionado,
                                    onClick = {
                                        nuevoRol = rol.codigo
                                        authViewModel.limpiarMensajes()
                                    },
                                    enabled = !uiState.cargando
                                )
                                Text(
                                    text = rol.nombreVisible,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = nuevaPassword,
                        onValueChange = {
                            nuevaPassword = it
                            authViewModel.limpiarMensajes()
                        },
                        label = { Text("Contraseña (mín. 6)") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        visualTransformation = PasswordVisualTransformation(),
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
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        enabled = !uiState.cargando,
                        modifier = Modifier.fillMaxWidth()
                    )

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
                        authViewModel.registrar(
                            nombre = nuevoNombre,
                            correo = nuevoCorreo,
                            password = nuevaPassword,
                            confirmacionPassword = confirmarPassword,
                            rolCodigo = nuevoRol,
                            granjaAsignada = nuevaGranja,
                            iniciarSesionAuto = false
                        ) {
                            mostrarDialogoNuevo = false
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
                        Text("Crear")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        authViewModel.limpiarMensajes()
                        mostrarDialogoNuevo = false
                    },
                    enabled = !uiState.cargando
                ) {
                    Text("Cancelar")
                }
            }
        )
    }

    val aEliminar = usuarioAEliminar
    if (aEliminar != null) {
        AlertDialog(
            onDismissRequest = { usuarioAEliminar = null },
            title = { Text("Eliminar usuario", fontWeight = FontWeight.Bold) },
            text = {
                Text("¿Seguro que deseas eliminar la cuenta de ${aEliminar.nombre} (${aEliminar.correo})?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        usuarioAEliminar = null
                        authViewModel.eliminarUsuario(aEliminar.id)
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Sí, eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { usuarioAEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun UsuarioCardItem(
    usuario: Usuario,
    esUsuarioActual: Boolean,
    onEliminarClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE1F5FE)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = Color(0xFF0288D1)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = usuario.nombre,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color(0xFF1E293B)
                    )
                    if (esUsuarioActual) {
                        Surface(
                            color = Color(0xFFE8F5E9),
                            shape = CircleShape
                        ) {
                            Text(
                                text = "Tú",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2E7D32),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Text(
                    text = usuario.correo,
                    fontSize = 13.sp,
                    color = Color(0xFF475569)
                )

                Text(
                    text = "Rol: ${usuario.rol.nombreVisible} • Granja: ${usuario.granjaAsignada.ifBlank { "Todas" }}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF0288D1)
                )

                Text(
                    text = if (usuario.activo) usuario.rol.obtenerResumenPermisos() else "Cuenta inactiva",
                    fontSize = 11.sp,
                    color = if (usuario.activo) Color.Gray else Color(0xFFDC2626)
                )
            }

            if (!esUsuarioActual) {
                IconButton(onClick = onEliminarClick) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Eliminar usuario",
                        tint = Color(0xFFDC2626)
                    )
                }
            }
        }
    }
}