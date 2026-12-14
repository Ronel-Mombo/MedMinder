package com.example.medminder.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.medminder.model.DoseStatus
import com.example.medminder.ui.MedViewModel
import com.example.medminder.ui.screens.AddMedicationScreen
import com.example.medminder.ui.screens.HistoryScreen
import com.example.medminder.ui.screens.MedicationsScreen
import com.example.medminder.ui.screens.SettingsScreen
import com.example.medminder.ui.screens.TodayScreen

/** Route names in one place so they can't be mistyped. */
object Routes {
    const val TODAY = "today"
    const val MEDICATIONS = "medications"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
    const val ADD_MEDICATION = "add_medication"
}

/** One tab in the bottom navigation bar. */
private data class BottomTab(val route: String, val label: String, val icon: ImageVector)

private val bottomTabs = listOf(
    BottomTab(Routes.TODAY, "Today", Icons.Default.Home),
    BottomTab(Routes.MEDICATIONS, "Medications", Icons.Default.MedicalServices),
    BottomTab(Routes.HISTORY, "History", Icons.Default.History),
    BottomTab(Routes.SETTINGS, "Settings", Icons.Default.Settings)
)

/** Root composable: the bottom bar plus the NavHost that swaps screens. */
@Composable
fun MedMinderApp(viewModel: MedViewModel, userEmail: String, onSignOut: () -> Unit) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    // Collect the ViewModel's data so screens redraw when it changes
    val medications by viewModel.medications.collectAsState()
    val doses by viewModel.doses.collectAsState()

    // Hide the bottom bar on the Add Medication form
    val showBottomBar = currentRoute != Routes.ADD_MEDICATION

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomTabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                if (currentRoute != tab.route) {
                                    navController.navigate(tab.route) {
                                        // Return to the start screen first so the back stack doesn't pile up
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        // Only the bottom padding is used here, because each screen has its own top bar
        NavHost(
            navController = navController,
            startDestination = Routes.TODAY,
            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            composable(Routes.TODAY) {
                TodayScreen(
                    doses = doses,
                    onTaken = { viewModel.markDose(it, DoseStatus.TAKEN) },
                    onSkip = { viewModel.markDose(it, DoseStatus.SKIPPED) }
                )
            }
            composable(Routes.MEDICATIONS) {
                MedicationsScreen(
                    medications = medications,
                    onAddClick = { navController.navigate(Routes.ADD_MEDICATION) },
                    onDelete = { viewModel.deleteMedication(it) }
                )
            }
            composable(Routes.HISTORY) {
                HistoryScreen(doses = doses)
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(email = userEmail, onSignOut = onSignOut)
            }
            composable(Routes.ADD_MEDICATION) {
                AddMedicationScreen(
                    onSave = {
                        viewModel.addMedication(it)
                        navController.popBackStack()
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}
