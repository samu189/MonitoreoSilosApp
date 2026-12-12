package com.example.monitoreossilos.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny

import androidx.compose.material3.*

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

import com.example.monitoreossilos.ui.theme.AzulPrincipal

private val AzulFuerte = Color(0xFF0864AD)
private val AzulTexto = Color(0xFF123F70)
private val Fondo = Color(0xFFEDF2F7)

@Composable
fun HomeScreen(
    viewModel: SiloViewModel,
    onVerSilosClick: () -> Unit,
    onAlertasClick: () -> Unit,
    onPerfilClick: () -> Unit = {},
    onGranjaClick: (String) -> Unit,
    onVerGranjasClick: () -> Unit
) {
    val silos by viewModel.silos.collectAsState()

    // Obtener las granjas registradas en Room
    val granjas = silos
        .map { it.granjaNombre }
        .distinct()
        .sorted()

    // Cantidad de silos en advertencia
    val advertencias = silos.count {
        it.porcentajeDisponible.toDouble() in 20.0..30.0
    }

    // Cantidad de silos críticos
    val criticos = silos.count {
        it.porcentajeDisponible.toDouble() < 20.0
    }

    // Nivel promedio de alimento
    val promedio = if (silos.isEmpty()) {
        0
    } else {
        silos.map {
            it.porcentajeDisponible.toDouble()
        }.average().toInt().coerceIn(0, 100)
    }

    // Animaciones funcionales para el nivel promedio
    val progresoPromedioAnimado by animateFloatAsState(
        targetValue = promedio / 100f,
        animationSpec = tween(durationMillis = 600),
        label = "progreso_promedio"
    )

    val colorPromedioAnimado by animateColorAsState(
        targetValue = when {
            promedio < 20 -> Color(0xFFE53935)
            promedio <= 30 -> Color(0xFFFB8C00)
            else -> AzulPrincipal
        },
        animationSpec = tween(durationMillis = 500),
        label = "color_promedio"
    )

    Scaffold(
        containerColor = Fondo,

        // Encabezado azul de SiloControl
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AzulFuerte)
                    .height(62.dp)
                    .padding(horizontal = 18.dp),

                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Menú decorativo",
                    tint = Color.White
                )

                Text(
                    text = "SiloControl",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                IconButton(
                    onClick = onAlertasClick
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Ver alertas",
                        tint = Color.White
                    )
                }
            }
        },

        // Barra de navegación inferior
        bottomBar = {
            NavigationBar(
                containerColor = Color.White
            ) {

                // Inicio
                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = {
                        Icon(
                            Icons.Default.Home,
                            contentDescription = null
                        )
                    },
                    label = {
                        Text("Inicio")
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AzulPrincipal,
                        selectedTextColor = AzulPrincipal,
                        indicatorColor = Color(0xFFE3F2FD)
                    )
                )

                // Silos
                NavigationBarItem(
                    selected = false,
                    onClick = onVerSilosClick,
                    icon = {
                        Icon(
                            Icons.Default.Warehouse,
                            contentDescription = null
                        )
                    },
                    label = {
                        Text("Silos")
                    }
                )

                // Alertas
                NavigationBarItem(
                    selected = false,
                    onClick = onAlertasClick,
                    icon = {
                        Icon(
                            Icons.Default.Notifications,
                            contentDescription = null
                        )
                    },
                    label = {
                        Text("Alertas")
                    }
                )

                // Perfil
                NavigationBarItem(
                    selected = false,
                    onClick = onPerfilClick,
                    icon = {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = null
                        )
                    },
                    label = {
                        Text("Perfil")
                    }
                )
            }
        }

    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),

            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 20.dp,
                bottom = 24.dp
            ),

            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            // Mensaje de bienvenida
            item {
                Column {
                    Text(
                        text = "Hola, bienvenido",
                        color = AzulTexto,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(5.dp)
                    )

                    Text(
                        text = "Aquí tienes el resumen de tus silos.",
                        color = Color(0xFF507091),
                        fontSize = 14.sp
                    )
                }
            }

            // Tarjeta del Clima (API externa Open-Meteo vía ClimaViewModel)
            item {
                TarjetaClimaPlanta()
            }

            // Banner animado si existen silos en estado crítico
            item {
                AnimatedVisibility(visible = criticos > 0) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFFEBEE)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onAlertasClick() }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Alerta crítica",
                                tint = Color(0xFFD32F2F)
                            )
                            Text(
                                text = "Tienes $criticos silo(s) en nivel crítico. Toca para revisar.",
                                color = Color(0xFFB71C1C),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Primera fila: Granjas y Silos
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {

                    TarjetaResumen(
                        titulo = "Granjas",
                        cantidad = granjas.size,

                        colores = listOf(
                            Color(0xFF0873D1),
                            Color(0xFF249CF0)
                        ),

                        modifier = Modifier.weight(1f),

                        onClick = onVerGranjasClick,

                        icono = {
                            Icon(
                                Icons.Default.Home,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                    )

                    TarjetaResumen(
                        titulo = "Silos",
                        cantidad = silos.size,

                        colores = listOf(
                            Color(0xFF249CF0),
                            Color(0xFF64B5F6)
                        ),

                        modifier = Modifier.weight(1f),

                        onClick = onVerSilosClick,

                        icono = {
                            Icon(
                                Icons.Default.Warehouse,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                    )
                }
            }

            // Segunda fila: Advertencias y Críticos
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {

                    TarjetaResumen(
                        titulo = "Advertencias",
                        cantidad = advertencias,

                        colores = listOf(
                            Color(0xFFFB8C00),
                            Color(0xFFFFB300)
                        ),

                        modifier = Modifier.weight(1f),

                        onClick = onAlertasClick,

                        icono = {
                            Icon(
                                Icons.Default.Warning,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                    )

                    TarjetaResumen(
                        titulo = "Críticos",
                        cantidad = criticos,

                        colores = listOf(
                            Color(0xFFE53935),
                            Color(0xFFFF5252)
                        ),

                        modifier = Modifier.weight(1f),

                        onClick = onAlertasClick,

                        icono = {
                            Icon(
                                Icons.Default.Notifications,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                    )
                }
            }

            // Indicador circular del nivel promedio (animado)
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),

                    shape = RoundedCornerShape(16.dp),

                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),

                        verticalAlignment = Alignment.CenterVertically,

                        horizontalArrangement = Arrangement.spacedBy(18.dp)
                    ) {

                        IndicadorCircular(
                            porcentaje = promedio,
                            progresoAnimado = progresoPromedioAnimado,
                            colorProgreso = colorPromedioAnimado,
                            modifier = Modifier.size(94.dp)
                        )

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Nivel promedio de silos",
                                fontWeight = FontWeight.Bold,
                                color = AzulTexto,
                                fontSize = 15.sp
                            )

                            Spacer(
                                modifier = Modifier.height(12.dp)
                            )

                            LinearProgressIndicator(
                                progress = {
                                    progresoPromedioAnimado
                                },

                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(9.dp)
                                    .clip(RoundedCornerShape(10.dp)),

                                color = colorPromedioAnimado,
                                trackColor = Color(0xFFE0E0E0)
                            )

                            Spacer(
                                modifier = Modifier.height(7.dp)
                            )

                            Text(
                                text = "$promedio% de llenado promedio",
                                color = Color.Gray,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // Botón para ver todos los silos
            item {
                Button(
                    onClick = onVerSilosClick,

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),

                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Ver todos los silos")

                    Spacer(
                        modifier = Modifier.width(10.dp)
                    )

                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null
                    )
                }
            }

            // Título de la sección de granjas
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),

                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    Text(
                        text = "Mis granjas",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = AzulTexto
                    )

                    TextButton(
                        onClick = onVerGranjasClick
                    ) {
                        Text(
                            text = "Ver todas",
                            color = AzulPrincipal
                        )

                        Icon(
                            imageVector =
                                Icons.AutoMirrored.Filled.ArrowForward,

                            contentDescription = null,

                            tint = AzulPrincipal,

                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Listado de las granjas
            items(
                items = granjas,
                key = { it }
            ) { granja ->

                val cantidad = silos.count {
                    it.granjaNombre == granja
                }

                Card(
                    shape = RoundedCornerShape(16.dp),

                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),

                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onGranjaClick(granja)
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),

                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFE3F2FD)),

                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Home,
                                contentDescription = null,
                                tint = AzulPrincipal,
                                modifier = Modifier.size(27.dp)
                            )
                        }

                        Spacer(
                            modifier = Modifier.width(13.dp)
                        )

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = granja,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = AzulTexto
                            )

                            Text(
                                text = "$cantidad silos registrados",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }

                        Icon(
                            imageVector =
                                Icons.AutoMirrored.Filled.ArrowForward,

                            contentDescription = "Ver silos de esta granja",

                            tint = AzulPrincipal
                        )
                    }
                }
            }

            if (silos.isEmpty()) {
                item {
                    Text(
                        text = "No hay silos registrados.",
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun TarjetaResumen(
    titulo: String,
    cantidad: Int,
    colores: List<Color>,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    icono: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .height(120.dp)
            .clip(RoundedCornerShape(15.dp))
            .then(
                if (onClick != null) {
                    Modifier.clickable {
                        onClick()
                    }
                } else {
                    Modifier
                }
            )
            .background(
                Brush.horizontalGradient(colores)
            )
            .padding(15.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),

            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,

                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                icono()

                Text(
                    text = cantidad.toString(),
                    color = Color.White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = titulo,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun IndicadorCircular(
    porcentaje: Int,
    progresoAnimado: Float,
    colorProgreso: Color,
    modifier: Modifier = Modifier
) {
    val valor = porcentaje.coerceIn(0, 100)

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            val ancho = 10.dp.toPx()

            drawArc(
                color = Color(0xFFDEE8EE),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(
                    width = ancho,
                    cap = StrokeCap.Round
                )
            )

            drawArc(
                color = colorProgreso,
                startAngle = -90f,
                sweepAngle = 360f * progresoAnimado,
                useCenter = false,
                style = Stroke(
                    width = ancho,
                    cap = StrokeCap.Round
                )
            )
        }

        Text(
            text = "$valor%",
            color = AzulTexto,
            fontWeight = FontWeight.Bold,
            fontSize = 23.sp
        )
    }
}

// Tarjeta de la API externa del Clima conectada a ClimaViewModel (MVVM)
@Composable
fun TarjetaClimaPlanta(
    climaViewModel: ClimaViewModel = viewModel()
) {
    val state by climaViewModel.uiState.collectAsState()

    val iconoClima = when (state.weatherCode) {
        0 -> Icons.Default.WbSunny
        51, 53, 55, 61, 63, 65, 80, 81, 82 -> Icons.Default.WaterDrop
        else -> Icons.Default.Cloud
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = iconoClima,
                        contentDescription = "Clima actual",
                        tint = AzulFuerte
                    )
                    Text(
                        text = "Clima Planta Melipilla",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = AzulTexto
                    )
                }

                IconButton(
                    onClick = { climaViewModel.cargarClima() },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Actualizar clima",
                        tint = AzulFuerte
                    )
                }
            }

            when {
                state.cargando -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                        Text(
                            text = "Consultando Open-Meteo...",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                state.error != null -> {
                    Text(
                        text = state.error ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                else -> {
                    Text(
                        text = "${state.temperatura ?: "--"} °C  •  ${state.descripcion}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = AzulTexto
                    )
                    Text(
                        text = "Viento: ${state.vientoKmh ?: "--"} km/h",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF507091)
                    )
                }
            }
        }
    }
}