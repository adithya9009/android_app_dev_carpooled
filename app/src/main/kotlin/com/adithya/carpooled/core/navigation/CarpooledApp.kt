package com.adithya.carpooled.core.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.adithya.carpooled.feature.discover.DiscoverScreen
import com.adithya.carpooled.feature.myjourneys.MyJourneysScreen
import com.adithya.carpooled.feature.profile.ProfileScreen
import com.adithya.carpooled.feature.publish.PublishScreen

@Composable
fun CarpooledApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                TopLevelDestination.entries.forEach { destination ->
                    NavigationBarItem(
                        selected = currentRoute == destination.route,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = destination.icon,
                                contentDescription = destination.label
                            )
                        },
                        label = { Text(destination.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = TopLevelDestination.Discover.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(TopLevelDestination.Discover.route) {
                DiscoverScreen()
            }
            composable(TopLevelDestination.Publish.route) {
                PublishScreen()
            }
            composable(TopLevelDestination.MyJourneys.route) {
                MyJourneysScreen()
            }
            composable(TopLevelDestination.Profile.route) {
                ProfileScreen()
            }
        }
    }
}
