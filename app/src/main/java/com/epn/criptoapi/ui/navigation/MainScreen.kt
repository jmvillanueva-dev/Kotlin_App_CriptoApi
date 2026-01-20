package com.epn.criptoapi.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.epn.criptoapi.ui.screens.CryptoDetailScreen
import com.epn.criptoapi.ui.screens.CryptoListScreen
import com.epn.criptoapi.ui.screens.TrendingScreen
import com.epn.criptoapi.ui.viewmodel.CryptoDetailViewModel
import com.epn.criptoapi.ui.viewmodel.CryptoViewModel
import com.epn.criptoapi.ui.viewmodel.TrendingViewModel

/**
 * Rutas de navegación de la app
 */
sealed class Screen(val route: String) {
    object Market : Screen("market")
    object Trending : Screen("trending")
    object Detail : Screen("detail/{cryptoId}") {
        fun createRoute(cryptoId: String) = "detail/$cryptoId"
    }
}

/**
 * Modelo para los items del BottomNavigation
 */
data class BottomNavItem(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val route: String
)

/**
 * Pantalla principal con navegación por tabs y NavHost
 */
@Composable
fun MainScreen() {
    val navController = rememberNavController()
    
    // ViewModels compartidos para mantener estado entre navegaciones
    val cryptoViewModel: CryptoViewModel = viewModel()
    val trendingViewModel: TrendingViewModel = viewModel()
    val detailViewModel: CryptoDetailViewModel = viewModel()
    
    // Items del bottom navigation
    val bottomNavItems = listOf(
        BottomNavItem(
            title = "Mercado",
            selectedIcon = Icons.Filled.Home,
            unselectedIcon = Icons.Outlined.Home,
            route = Screen.Market.route
        ),
        BottomNavItem(
            title = "Trending",
            selectedIcon = Icons.Filled.Star,
            unselectedIcon = Icons.Outlined.Star,
            route = Screen.Trending.route
        )
    )
    
    // Observar la ruta actual para determinar qué tab está activo
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    
    // Determinar si mostrar el BottomBar (no mostrar en pantalla de detalle)
    val showBottomBar = currentRoute in listOf(Screen.Market.route, Screen.Trending.route)

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = NavigationBarDefaults.Elevation
                ) {
                    bottomNavItems.forEach { item ->
                        val isSelected = currentRoute == item.route
                        
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                if (currentRoute != item.route) {
                                    navController.navigate(item.route) {
                                        // Evitar múltiples copias del mismo destino en el back stack
                                        popUpTo(Screen.Market.route) {
                                            saveState = true
                                        }
                                        // Evitar múltiples copias del mismo destino
                                        launchSingleTop = true
                                        // Restaurar estado cuando se reselecciona
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.title
                                )
                            },
                            label = {
                                Text(text = item.title)
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Market.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            // Pantalla de Mercado (Lista de cryptos)
            composable(Screen.Market.route) {
                CryptoListScreen(
                    viewModel = cryptoViewModel,
                    onCryptoClick = { cryptoId ->
                        navController.navigate(Screen.Detail.createRoute(cryptoId))
                    }
                )
            }
            
            // Pantalla de Trending
            composable(Screen.Trending.route) {
                TrendingScreen(
                    viewModel = trendingViewModel,
                    onCryptoClick = { cryptoId ->
                        navController.navigate(Screen.Detail.createRoute(cryptoId))
                    }
                )
            }
            
            // Pantalla de Detalle
            composable(
                route = Screen.Detail.route,
                arguments = listOf(
                    navArgument("cryptoId") {
                        type = NavType.StringType
                    }
                )
            ) { backStackEntry ->
                val cryptoId = backStackEntry.arguments?.getString("cryptoId") ?: ""
                CryptoDetailScreen(
                    cryptoId = cryptoId,
                    viewModel = detailViewModel,
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
