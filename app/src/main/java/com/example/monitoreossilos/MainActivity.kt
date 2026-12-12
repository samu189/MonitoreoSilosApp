package com.example.monitoreossilos

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle

import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Text

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

import androidx.core.content.ContextCompat

import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

import com.example.monitoreossilos.data.AppDatabase
import com.example.monitoreossilos.data.SiloRepository
import com.example.monitoreossilos.model.EstadoSilo

import com.example.monitoreossilos.ui.AlertasScreen
import com.example.monitoreossilos.ui.GranjaListScreen
import com.example.monitoreossilos.ui.HomeScreen
import com.example.monitoreossilos.ui.LoginScreen
import com.example.monitoreossilos.ui.PerfilScreen
import com.example.monitoreossilos.ui.SiloDetailScreen
import com.example.monitoreossilos.ui.SiloFormScreen
import com.example.monitoreossilos.ui.SiloListScreen
import com.example.monitoreossilos.ui.SiloViewModel
import com.example.monitoreossilos.ui.SiloViewModelFactory
import com.example.monitoreossilos.ui.SplashScreen
import com.example.monitoreossilos.network.RetrofitClient

import com.example.monitoreossilos.ui.theme.MonitoreosSilosTheme
import com.example.monitoreossilos.util.NotificationHelper

class MainActivity : ComponentActivity() {

    // Base de datos Room
    private val database by lazy {
        AppDatabase.getDatabase(this)
    }

    // Repositorio
    private val repository by lazy {
        SiloRepository(RetrofitClient.siloApi, database.siloDao())
    }

    // Administrador de notificaciones
    private val notificationHelper by lazy {
        NotificationHelper(this)
    }

    // ViewModel principal
    private val siloViewModel: SiloViewModel by viewModels {
        SiloViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MonitoreosSilosTheme {

                SolicitarPermisoNotificaciones()

                AppNavigation(
                    viewModel = siloViewModel,
                    notificationHelper = notificationHelper
                )
            }
        }
    }
}

// Permiso de notificaciones Android 13+
@Composable
private fun SolicitarPermisoNotificaciones() {

    val context = LocalContext.current

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            launcher.launch(
                Manifest.permission.POST_NOTIFICATIONS
            )
        }
    }
}

// Navegación principal
@Composable
fun AppNavigation(
    viewModel: SiloViewModel,
    notificationHelper: NotificationHelper
) {

    val navController = rememberNavController()

    // Enviar notificaciones para silos críticos
    LaunchedEffect(viewModel, notificationHelper) {
        viewModel.alertas.collect { silo ->
            notificationHelper.enviarAlertaSiloCritico(
                silo.idSilo,
                silo.granjaNombre,
                silo.porcentajeDisponible
            )
        }
    }

    NavHost(
        navController = navController,
        startDestination = "splash",

        enterTransition = {
            slideInHorizontally(
                animationSpec = tween(300)
            ) { it } + fadeIn(tween(300))
        },

        exitTransition = {
            slideOutHorizontally(
                animationSpec = tween(300)
            ) { -it / 3 } + fadeOut(tween(300))
        },

        popEnterTransition = {
            slideInHorizontally(
                animationSpec = tween(300)
            ) { -it / 3 } + fadeIn(tween(300))
        },

        popExitTransition = {
            slideOutHorizontally(
                animationSpec = tween(300)
            ) { it } + fadeOut(tween(300))
        }

    ) {

        // PANTALLA 0: Splash
        composable("splash") {
            SplashScreen(
                onSplashFinished = {
                    navController.navigate("login") {
                        popUpTo("splash") {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        // PANTALLA 1: Login
        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("inicio") {
                        popUpTo("login") {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        // PANTALLA 2: Inicio
        composable("inicio") {
            Box(modifier = Modifier.fillMaxSize()) {
                HomeScreen(
                    viewModel = viewModel,

                    onVerSilosClick = {
                        viewModel.onFiltroChange(null)
                        navController.navigate("lista")
                    },

                    onAlertasClick = {
                        navController.navigate("alertas")
                    },

                    onPerfilClick = {
                        navController.navigate("perfil")
                    },

                    onGranjaClick = { granja ->
                        viewModel.onFiltroChange(null)
                        navController.navigate(
                            "silosGranja/${Uri.encode(granja)}"
                        )
                    },

                    onVerGranjasClick = {
                        navController.navigate("granjas")
                    }
                )
            }
        }

        // PANTALLA: Alertas y notificaciones
        composable("alertas") {
            AlertasScreen(
                viewModel = viewModel,

                onVolverClick = {
                    navController.popBackStack()
                },

                onInicioClick = {
                    navController.popBackStack("inicio", false)
                },

                onSiloClick = { id ->
                    navController.navigate(
                        "detalle/${Uri.encode(id)}"
                    )
                }
            )
        }

        // PANTALLA 3: Mis Granjas
        composable("granjas") {
            GranjaListScreen(
                viewModel = viewModel,

                onGranjaClick = { nombre ->
                    viewModel.onFiltroChange(null)
                    navController.navigate(
                        "silosGranja/${Uri.encode(nombre)}"
                    )
                },

                onVolverClick = {
                    navController.popBackStack()
                }
            )
        }

        // PANTALLA 4: Silos de una granja
        composable(
            route = "silosGranja/{nombre}",
            arguments = listOf(
                navArgument("nombre") {
                    type = NavType.StringType
                }
            )
        ) { entry ->

            val nombre = entry.arguments
                ?.getString("nombre")
                ?: return@composable

            SiloListScreen(
                viewModel = viewModel,
                granjaSeleccionada = nombre,

                onNuevoSiloClick = {
                    navController.navigate("formulario")
                },

                onSiloClick = { id ->
                    navController.navigate(
                        "detalle/${Uri.encode(id)}"
                    )
                },

                onVolverClick = {
                    navController.popBackStack()
                },

                onInicioClick = {
                    navController.popBackStack("inicio", false)
                }
            )
        }

        // PANTALLA 5: Todos los silos
        composable("lista") {
            SiloListScreen(
                viewModel = viewModel,

                onNuevoSiloClick = {
                    navController.navigate("formulario")
                },

                onSiloClick = { id ->
                    navController.navigate(
                        "detalle/${Uri.encode(id)}"
                    )
                },

                onVolverClick = {
                    navController.popBackStack()
                }
            )
        }

        // PANTALLA 6: Formulario
        composable("formulario") {
            SiloFormScreen(
                viewModel = viewModel,

                onVolverClick = {
                    navController.popBackStack()
                }
            )
        }

        // PANTALLA 7: Detalle del silo
        composable(
            route = "detalle/{idSilo}",
            arguments = listOf(
                navArgument("idSilo") {
                    type = NavType.StringType
                }
            )
        ) { entry ->

            val id = entry.arguments
                ?.getString("idSilo")
                ?: return@composable

            SiloDetailScreen(
                viewModel = viewModel,
                idSilo = id,

                onVolverClick = {
                    navController.popBackStack()
                },

                onInicioClick = {
                    navController.popBackStack("inicio", false)
                }
            )
        }

        // PANTALLA 8: Perfil
        composable("perfil") {
            PerfilScreen(
                onVolverClick = {
                    navController.popBackStack()
                },
                onLogoutClick = {
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

    }
}