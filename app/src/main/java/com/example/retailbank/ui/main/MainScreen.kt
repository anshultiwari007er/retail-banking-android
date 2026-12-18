package com.example.retailbank.ui.main

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.retailbank.R
import com.example.retailbank.ui.home.HomeScreen
import com.example.retailbank.ui.profile.ProfileScreen

private object TabRoutes {
    const val HOME = "home"
    const val PAYMENTS = "payments"
    const val CARDS = "cards"
    const val PROFILE = "profile"
}

private data class Tab(val route: String, @StringRes val label: Int, val icon: ImageVector)

private val tabs = listOf(
    Tab(TabRoutes.HOME, R.string.tab_home, Icons.Filled.Home),
    Tab(TabRoutes.PAYMENTS, R.string.tab_payments, Icons.Filled.Payments),
    Tab(TabRoutes.CARDS, R.string.tab_cards, Icons.Filled.CreditCard),
    Tab(TabRoutes.PROFILE, R.string.tab_profile, Icons.Filled.Person),
)

@Composable
fun MainScreen(onLoggedOut: () -> Unit) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEach { tab ->
                    val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(tab.route) {
                                // Single Home entry at the bottom; keep each tab's state and ViewModel
                                // so switching tabs neither recreates screens nor repeats API calls.
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = null) },
                        label = { Text(stringResource(tab.label)) },
                    )
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = TabRoutes.HOME,
            modifier = Modifier.padding(padding),
        ) {
            composable(TabRoutes.HOME) { HomeScreen() }
            composable(TabRoutes.PAYMENTS) { PlaceholderScreen(stringResource(R.string.payments_placeholder)) }
            composable(TabRoutes.CARDS) { PlaceholderScreen(stringResource(R.string.cards_placeholder)) }
            composable(TabRoutes.PROFILE) { ProfileScreen(onLoggedOut = onLoggedOut) }
        }
    }
}

@Composable
private fun PlaceholderScreen(message: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(message, style = MaterialTheme.typography.bodyLarge)
    }
}
