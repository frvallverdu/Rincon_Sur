package cl.duoc.rinconsur

/* Comentario general: Aquí se conectan las pantallas principales y se prepara la navegación de la aplicación. */

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import cl.duoc.rinconsur.data.local.storage.UserSessionPrefs
import cl.duoc.rinconsur.data.remote.RetrofitClient
import cl.duoc.rinconsur.data.sync.IngresoSyncScheduler
import cl.duoc.rinconsur.data.repository.UserRepository
import cl.duoc.rinconsur.navigation.Screen
import cl.duoc.rinconsur.ui.screens.EditarPerfilScreen
import cl.duoc.rinconsur.ui.screens.EditarIngresosScreen
import cl.duoc.rinconsur.ui.screens.AdminUsuariosScreen
import cl.duoc.rinconsur.ui.screens.FormularioEntradaScreen
import cl.duoc.rinconsur.ui.screens.EntradasScreen
import cl.duoc.rinconsur.ui.screens.LoginScreen
import cl.duoc.rinconsur.ui.screens.PerfilScreen
import cl.duoc.rinconsur.ui.screens.RegistroScreen
import cl.duoc.rinconsur.ui.screens.ResultadosScreen
import cl.duoc.rinconsur.ui.screens.UbicacionRoute
import cl.duoc.rinconsur.ui.theme.ColoresRinconSur
import cl.duoc.rinconsur.viewmodel.AuthViewModel
import cl.duoc.rinconsur.viewmodel.AuthViewModelFactory
import cl.duoc.rinconsur.viewmodel.EstadoSesion
import cl.duoc.rinconsur.viewmodel.IngresoViewModel

class MainActivity : ComponentActivity() {

    private val ingresoViewModel: IngresoViewModel by viewModels()

    private val authViewModel: AuthViewModel by viewModels {
        val userPreferences = UserSessionPrefs(applicationContext)
        val repository = UserRepository(
            userPreferences = userPreferences
        )
        AuthViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        RetrofitClient.inicializar(applicationContext)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = ColoresRinconSur) {
                val navController = rememberNavController()
                val backStackEntry by navController.currentBackStackEntryAsState()
                val authState by authViewModel.uiState.collectAsStateWithLifecycle()
                val estadoSesion by authViewModel.estadoSesion.collectAsStateWithLifecycle()
                val nombreUsuario by authViewModel.nombreUsuario.collectAsStateWithLifecycle(initialValue = "")
                val rolUsuario by authViewModel.rolUsuario.collectAsStateWithLifecycle(initialValue = null)
                val context = LocalContext.current

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    when (estadoSesion) {
                        EstadoSesion.Cargando -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }

                        EstadoSesion.Error -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "No se pudo leer la sesion. Cierra y vuelve a abrir la aplicación")
                            }
                        }

                        EstadoSesion.SinSesion,
                        EstadoSesion.ConSesion -> {
                            NavHost(
                                navController = navController,
                                startDestination = Screen.Login.route,
                                modifier = Modifier.padding(innerPadding)
                            ) {
                                composable(Screen.Login.route) {
                                    LoginScreen(
                                        estado = authState,
                                        onEmailChange = authViewModel::actualizarEmail,
                                        onContrasenaChange = authViewModel::actualizarContrasena,
                                        onIniciarSesion = authViewModel::iniciarSesion,
                                        onIrARegistro = {
                                            authViewModel.limpiarFormulario()

                                            navController.navigate(Screen.Registro.route) {
                                                launchSingleTop = true
                                            }
                                        }
                                    )
                                }
                                composable(Screen.Registro.route) {
                                    BackHandler {
                                        if (!authState.estaCargando) {
                                            authViewModel.limpiarFormulario()
                                            navController.popBackStack()
                                        }
                                    }
                                    LaunchedEffect(authState.registroCompletado) {
                                        if (authState.registroCompletado) {
                                            authViewModel.prepararLoginRegistro()
                                            Toast.makeText(
                                                context,
                                                "Cuenta creada. Ahora puedes iniciar sesión",
                                                Toast.LENGTH_LONG
                                            ).show()
                                            navController.popBackStack()
                                        }
                                    }
                                    RegistroScreen(
                                        estado = authState,
                                        onNombreChange = authViewModel::actualizarNombre,
                                        onEmailChange = authViewModel::actualizarEmail,
                                        onContrasenaChange = authViewModel::actualizarContrasena,
                                        onRegistrarUsuario = { fotoPerfilUri ->
                                            authViewModel.registrarUsuario(fotoPerfilUri)
                                        },
                                        onVolverALogin = {
                                            authViewModel.limpiarFormulario()
                                            navController.popBackStack()
                                        }
                                    )
                                }
                                // Ruta de inicio
                                composable(Screen.Inicio.route) {
                                    EntradasScreen(
                                        nombreUsuario = nombreUsuario,
                                        esAdministrador = rolUsuario == "ADMIN",
                                        onNavegarAAdministracion = {
                                            navController.navigate(Screen.AdministrarUsuarios.route) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onNavegarAEntrada = { numeroEntrada ->
                                            navController.navigate(Screen.VerificarEntrada(numeroEntrada).buildRoute()) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onNavegarAResultados = {
                                            navController.navigate(Screen.Resultados.route) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onNavegarAEditarIngresos = {
                                            navController.navigate(Screen.EditarIngresos.route) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onNavegarAPerfil = {
                                            navController.navigate(Screen.Perfil.route) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onCerrarSesion = authViewModel::cerrarSesion
                                    )
                                }

                                // Ruta de resultados / estadísticas
                                composable(Screen.Resultados.route) {
                                    ResultadosScreen(
                                        viewModel = ingresoViewModel,
                                        onVolver = { navController.navigateUp() }
                                    )
                                }

                                composable(Screen.EditarIngresos.route) {
                                    EditarIngresosScreen(
                                        viewModel = ingresoViewModel,
                                        onVolver = { navController.popBackStack() }
                                    )
                                }

                                composable(Screen.Perfil.route) {
                                    val estadoPerfil by authViewModel.estadoPerfil.collectAsStateWithLifecycle()
                                    PerfilScreen(
                                        estado = estadoPerfil,
                                        onEditar = {
                                            authViewModel.prepararEdicionPerfil()
                                            navController.navigate(Screen.EditarPerfil.route) {
                                                launchSingleTop = true
                                            }
                                        },
                                        onVolver = {
                                            navController.popBackStack()
                                        }
                                    )
                                }
                                composable(Screen.EditarPerfil.route) {
                                    val estadoEdicion by authViewModel.estadoEdicion.collectAsStateWithLifecycle()
                                    LaunchedEffect(estadoEdicion.guardadoCompletado) {
                                        if (estadoEdicion.guardadoCompletado) {
                                            Toast.makeText(
                                                context,
                                                "Perfil Actualizado.",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                            navController.popBackStack()
                                        }
                                    }
                                    EditarPerfilScreen(
                                        estado = estadoEdicion,
                                        onNombreChange = authViewModel::actualizarNombrePerfil,
                                        onEmailChange = authViewModel::actualizarEmailPerfil,
                                        onFotoChange = authViewModel::actualizarFotoPerfil,
                                        onGuardar = authViewModel::guardarPerfil,
                                        onCancelar = { navController.popBackStack() }
                                    )
                                }
                                composable(Screen.AdministrarUsuarios.route) {
                                    if (rolUsuario == "ADMIN") {
                                        AdminUsuariosScreen(
                                            onVolver = { navController.popBackStack() }
                                        )
                                    } else {
                                        LaunchedEffect(rolUsuario) {
                                            navController.popBackStack()
                                        }
                                    }
                                }
                                composable(
                                    route = Screen.VerificarEntrada.ROUTE,
                                    arguments = listOf(
                                        navArgument("numeroEntrada") {
                                            type = NavType.IntType
                                        }
                                    )
                                ) { backStackEntry ->
                                    val numeroEntrada = backStackEntry.arguments?.getInt("numeroEntrada") ?: 1
                                    UbicacionRoute(
                                        onVolver = { navController.navigateUp() },
                                        onUbicacionVerificada = {
                                            navController.navigate(
                                                Screen.Entrada(numeroEntrada).buildRoute()
                                            ) {
                                                popUpTo(backStackEntry.destination.id) {
                                                    inclusive = true
                                                }
                                                launchSingleTop = true
                                            }
                                        }
                                    )
                                }

                                // Ruta de entradas con argumento entero
                                composable(
                                    route = Screen.Entrada.ROUTE,
                                    arguments = listOf(
                                        navArgument("numeroEntrada") { type = NavType.IntType }
                                    )
                                ) { backStackEntry ->
                                    val numeroEntrada =
                                        backStackEntry.arguments?.getInt("numeroEntrada") ?: 1
                                    FormularioEntradaScreen(
                                        numeroEntrada = numeroEntrada,
                                        viewModel = ingresoViewModel,
                                        onVolver = { navController.navigateUp() }
                                    )
                                }
                            }
                            LaunchedEffect(estadoSesion) {
                                if (estadoSesion == EstadoSesion.ConSesion) {
                                    IngresoSyncScheduler.programar(context)
                                }
                            }
                            LaunchedEffect(
                                estadoSesion,
                                backStackEntry
                            ) {
                                val rutaActual = backStackEntry?.destination?.route
                                val estaEnAutenticacion =
                                    rutaActual == Screen.Login.route || rutaActual == Screen.Registro.route
                                if (
                                    estadoSesion == EstadoSesion.ConSesion && estaEnAutenticacion
                                ) {
                                    navController.navigate(Screen.Inicio.route) {
                                        popUpTo(navController.graph.id) {
                                            inclusive = true
                                        }
                                        launchSingleTop = true
                                    }
                                } else if (
                                    estadoSesion == EstadoSesion.SinSesion && !estaEnAutenticacion
                                ) {
                                    navController.navigate(Screen.Login.route) {
                                        popUpTo(navController.graph.id) {
                                            inclusive = true
                                        }
                                        launchSingleTop = true
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
