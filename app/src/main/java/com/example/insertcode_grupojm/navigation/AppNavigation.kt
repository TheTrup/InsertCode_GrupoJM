package com.example.insertcode_grupojm.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.insertcode_grupojm.model.PerfilRol
import com.example.insertcode_grupojm.ui.components.BottomNavBar
import com.example.insertcode_grupojm.ui.screen.CatalogoScreen
import com.example.insertcode_grupojm.ui.screen.InicioScreen
import com.example.insertcode_grupojm.ui.screen.ListadoOfflineScreen
import com.example.insertcode_grupojm.ui.screen.LoginScreen
import com.example.insertcode_grupojm.ui.screen.PedidosScreen
import com.example.insertcode_grupojm.ui.screen.PerfilScreen
import com.example.insertcode_grupojm.ui.screen.PostScreen
import com.example.insertcode_grupojm.ui.screen.RecuperarClaveScreen
import com.example.insertcode_grupojm.ui.screen.RegisterScreen
import com.example.insertcode_grupojm.ui.screen.RegistroIntegralScreen
import com.example.insertcode_grupojm.ui.screen.RutaScreen
import com.example.insertcode_grupojm.ui.screen.UsuariosScreen
import com.example.insertcode_grupojm.viewmodel.CatalogoViewModel
import com.example.insertcode_grupojm.viewmodel.DashboardViewModel
import com.example.insertcode_grupojm.viewmodel.Fabrica
import com.example.insertcode_grupojm.viewmodel.LoginViewModel
import com.example.insertcode_grupojm.viewmodel.PerfilViewModel
import com.example.insertcode_grupojm.viewmodel.RecuperarClaveViewModel
import com.example.insertcode_grupojm.viewmodel.RegisterViewModel
import com.example.insertcode_grupojm.viewmodel.RutaViewModel
import com.example.insertcode_grupojm.viewmodel.UsuarioIntegralViewModel
import com.example.insertcode_grupojm.viewmodel.UsuariosViewModel
import com.example.insertcode_grupojm.viewmodel.VentasViewModel
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(
    navigationViewModel: NavigationViewModel,
    loginViewModel: LoginViewModel,
    isDarkMode: Boolean = false,
    onToggleDarkMode: () -> Unit = {}
) {
    val navController = rememberNavController()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    // Escucha los eventos de navegación emitidos por los ViewModels
    LaunchedEffect(Unit) {
        navigationViewModel.eventos.collectLatest { evento ->
            when (evento) {
                is NavigationEvent.NavigateTo -> navController.navigate(evento.route) {
                    evento.popUpTo?.let { destino -> popUpTo(destino) { inclusive = evento.inclusive } }
                    launchSingleTop = true
                }
                is NavigationEvent.NavigateBack -> navController.popBackStack()
            }
        }
    }

    val loginState by loginViewModel.estado.collectAsState()
    val usuario = loginState.usuario
    val claveSesion = usuario?.id ?: 0L   // cada usuario obtiene ViewModels nuevos (sin datos del anterior)

    val dashboardVm: DashboardViewModel = viewModel(key = "dash-$claveSesion", factory = Fabrica)
    val ventasVm: VentasViewModel = viewModel(key = "ventas-$claveSesion", factory = Fabrica)
    val catalogoVm: CatalogoViewModel = viewModel(key = "catalogo-$claveSesion", factory = Fabrica)
    val rutaVm: RutaViewModel = viewModel(key = "ruta-$claveSesion", factory = Fabrica)
    val perfilVm: PerfilViewModel = viewModel(key = "perfil-$claveSesion", factory = Fabrica)
    val usuariosVm: UsuariosViewModel = viewModel(key = "usuarios-$claveSesion", factory = Fabrica)

    val mostrarBarras = currentRoute in bottomNavItems.map { it.route }

    val irAInicio = {
        navigationViewModel.navigateTo(route = Screen.Inicio.route, popUpTo = Screen.Login.route, inclusive = true)
    }

    Scaffold(
        topBar = {
            if (mostrarBarras) {
                TopAppBar(
                    title = {
                        Column {
                            Text("InsertCode Ventas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Ventas y distribución móvil", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    },
                    actions = {
                        FilledTonalIconButton(onClick = onToggleDarkMode) {
                            Icon(
                                imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = if (isDarkMode) "Cambiar a modo claro" else "Activar modo oscuro",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                )
            }
        },
        bottomBar = { if (mostrarBarras) BottomNavBar(navController = navController) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Login.route,
            modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding),
            enterTransition = { fadeIn() + slideInHorizontally { it / 8 } },
            exitTransition = { fadeOut() },
            popEnterTransition = { fadeIn() },
            popExitTransition = { fadeOut() + slideOutHorizontally { it / 8 } }
        ) {
            composable(Screen.Login.route) {
                LoginScreen(
                    viewModel = loginViewModel,
                    onExito = { irAInicio() },
                    onRegistro = { navigationViewModel.navigateTo(Screen.Register.route) },
                    onRecuperar = { navigationViewModel.navigateTo(Screen.Recuperar.route) }
                )
            }
            composable(Screen.Register.route) {
                val registerVm: RegisterViewModel = viewModel(factory = Fabrica)
                RegisterScreen(
                    viewModel = registerVm,
                    onExito = { nuevo ->
                        loginViewModel.actualizarUsuario(nuevo)
                        irAInicio()
                    },
                    onVolver = { navigationViewModel.navigateBack() }
                )
            }
            composable(Screen.Recuperar.route) {
                val recuperarVm: RecuperarClaveViewModel = viewModel(factory = Fabrica)
                RecuperarClaveScreen(viewModel = recuperarVm, onVolver = { navigationViewModel.navigateBack() })
            }

            composable(Screen.Inicio.route) {
                usuario?.let { InicioScreen(usuario = it, viewModel = dashboardVm) }
            }
            composable(Screen.Pedidos.route) {
                usuario?.let { PedidosScreen(perfil = PerfilRol.de(it.rol), viewModel = ventasVm) }
            }
            composable(Screen.Catalogo.route) {
                usuario?.let { CatalogoScreen(perfil = PerfilRol.de(it.rol), viewModel = catalogoVm) }
            }
            composable(Screen.Ruta.route) {
                usuario?.let { RutaScreen(perfil = PerfilRol.de(it.rol), viewModel = rutaVm) }
            }
            composable(Screen.Perfil.route) {
                usuario?.let { u ->
                    PerfilScreen(
                        usuario = u,
                        viewModel = perfilVm,
                        onPerfilActualizado = loginViewModel::actualizarUsuario,
                        onUsuarios = { navigationViewModel.navigateTo(Screen.Usuarios.route) },
                        onPosts = { navigationViewModel.navigateTo(Screen.Posts.route) },
                        onModuloIntegral = { navigationViewModel.navigateTo(Screen.RegistroIntegral.route) },
                        onCerrarSesion = {
                            loginViewModel.cerrarSesion()
                            navigationViewModel.navigateTo(route = Screen.Login.route, popUpTo = Screen.Inicio.route, inclusive = true)
                        }
                    )
                }
            }

            composable(Screen.Usuarios.route) {
                usuario?.let { UsuariosScreen(usuarioActual = it, viewModel = usuariosVm, onVolver = { navigationViewModel.navigateBack() }) }
            }

            // Módulos técnicos de entregas anteriores (API REST de práctica y Room)
            composable(Screen.Posts.route) { PostScreen() }
            composable(Screen.RegistroIntegral.route) {
                val integralVm: UsuarioIntegralViewModel = viewModel()
                RegistroIntegralScreen(
                    viewModel = integralVm,
                    onNavigateResumen = { navigationViewModel.navigateTo(Screen.ListadoOffline.route) },
                    onNavigateListado = { navigationViewModel.navigateTo(Screen.ListadoOffline.route) }
                )
            }
            composable(Screen.ListadoOffline.route) {
                val integralVm: UsuarioIntegralViewModel = viewModel()
                ListadoOfflineScreen(viewModel = integralVm, onVolver = { navigationViewModel.navigateBack() })
            }
        }
    }
}
