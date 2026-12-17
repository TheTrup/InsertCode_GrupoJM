package com.example.insertcode_grupojm.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector? = null) {
    // Las 5 pantallas con botón en la barra inferior
    object Inicio : Screen("inicio", "Inicio", Icons.Default.Home)
    object Pedidos : Screen("pedidos", "Pedidos", Icons.Default.ShoppingCart)
    object Catalogo : Screen("catalogo", "Catálogo", Icons.Default.Inventory2)
    object Ruta : Screen("ruta", "Ruta GPS", Icons.Default.Map)
    object Perfil : Screen("perfil", "Perfil", Icons.Default.Person)

    // Autenticación
    object Login : Screen("login", "Iniciar sesión")
    object Register : Screen("register", "Registro")
    object Recuperar : Screen("recuperar", "Recuperar contraseña")

    // Pantallas secundarias
    object Usuarios : Screen("usuarios", "Usuarios y roles")
    object Posts : Screen("posts", "API REST Posts")
    object RegistroIntegral : Screen("registro_integral", "Módulo Integral")
    object ListadoOffline : Screen("listado_offline", "Usuarios Offline")
}

// Exactamente 5 botones de acción en la barra inferior.
val bottomNavItems = listOf(
    Screen.Inicio,
    Screen.Pedidos,
    Screen.Catalogo,
    Screen.Ruta,
    Screen.Perfil
)
