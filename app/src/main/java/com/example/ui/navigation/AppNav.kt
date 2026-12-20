package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.example.ui.ai.AiAssistantScreen
import com.example.ui.ai.AiProviderSettingsScreen
import com.example.ui.comparison.ComparisonScreen
import com.example.ui.dashboard.DashboardScreen
import com.example.ui.products.ProductsScreen
import com.example.ui.settings.SettingsScreen
import com.example.ui.suppliers.SuppliersScreen
import com.example.ui.tenders.TendersScreen
import com.example.viewmodel.MainViewModel

sealed class Screen(val route: String, val titleAr: String, val titleEn: String, val icon: ImageVector) {
    object Dashboard : Screen("dashboard", "الرئيسية", "Dashboard", Icons.Default.Home)
    object Products : Screen("products", "الأصناف", "Products", Icons.Default.Medication)
    object Suppliers : Screen("suppliers", "الموردون", "Suppliers", Icons.Default.Business)
    object Tenders : Screen("tenders", "المناقصات", "Tenders", Icons.Default.Assignment)
    object Comparison : Screen("comparison", "مقارنة الأسعار", "Compare", Icons.Default.CompareArrows)
    object AiAssistant : Screen("ai", "المساعد الذكي", "AI Assistant", Icons.Default.SmartToy)
    object AiSettings : Screen("ai_settings", "إعدادات الذكاء الاصطناعي", "AI Settings", Icons.Default.Tune)
    object Settings : Screen("settings", "الإعدادات", "Settings", Icons.Default.Settings)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNav(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Dashboard.route

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp
            ) {
                val bottomItems = listOf(
                    Screen.Dashboard,
                    Screen.Products,
                    Screen.Suppliers,
                    Screen.Tenders,
                    Screen.Settings
                )
                bottomItems.forEach { screen ->
                    val selected = currentRoute == screen.route
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.titleEn) },
                        label = { Text(screen.titleAr) },
                        selected = selected,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        onClick = {
                            if (currentRoute != screen.route) {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(navController = navController, startDestination = Screen.Dashboard.route) {
                composable(Screen.Dashboard.route) {
                    DashboardScreen(
                        viewModel = viewModel,
                        onNavigateToProducts = { navController.navigate(Screen.Products.route) },
                        onNavigateToSuppliers = { navController.navigate(Screen.Suppliers.route) },
                        onNavigateToTenders = { navController.navigate(Screen.Tenders.route) },
                        onNavigateToComparison = { navController.navigate(Screen.Comparison.route) },
                        onNavigateToAi = { navController.navigate(Screen.AiAssistant.route) }
                    )
                }
                composable(Screen.Products.route) {
                    ProductsScreen(viewModel = viewModel)
                }
                composable(Screen.Suppliers.route) {
                    SuppliersScreen(viewModel = viewModel)
                }
                composable(Screen.Tenders.route) {
                    TendersScreen(viewModel = viewModel)
                }
                composable(Screen.Comparison.route) {
                    ComparisonScreen(viewModel = viewModel)
                }
                composable(Screen.AiAssistant.route) {
                    AiAssistantScreen(
                        viewModel = viewModel,
                        onNavigateToAiSettings = { navController.navigate(Screen.AiSettings.route) }
                    )
                }
                composable(Screen.AiSettings.route) {
                    AiProviderSettingsScreen(viewModel = viewModel)
                }
                composable(Screen.Settings.route) {
                    SettingsScreen(
                        viewModel = viewModel,
                        onNavigateToAiSettings = { navController.navigate(Screen.AiSettings.route) }
                    )
                }
            }
        }
    }
}
