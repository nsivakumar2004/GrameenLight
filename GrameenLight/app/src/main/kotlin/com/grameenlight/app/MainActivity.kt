package com.grameenlight.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.grameenlight.app.navigation.AppNavHost
import com.grameenlight.app.navigation.Screen
import com.grameenlight.app.ui.components.StatsBar
import com.grameenlight.app.ui.theme.GrameenLightTheme
import com.grameenlight.app.viewmodel.PoleViewModel
import dagger.hilt.android.AndroidEntryPoint

/**
 * Main entry point activity.
 * Hosts the bottom navigation, top header, and nav host.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: PoleViewModel = hiltViewModel()
            val isDark by viewModel.isDarkTheme.collectAsState()

            GrameenLightTheme(darkTheme = isDark) {
                GrameenLightScaffold(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GrameenLightScaffold(viewModel: PoleViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val poles by viewModel.poles.collectAsState()
    val isDark by viewModel.isDarkTheme.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val toastMessage by viewModel.toastMessage.collectAsState()

    val tabs = listOf(
        NavTab(Screen.PoleMap.route, "Pole Map",  Icons.Default.Map),
        NavTab(Screen.Tracker.route, "Tracker",   Icons.Default.Build),
        NavTab(Screen.Energy.route,  "Energy",    Icons.Default.Bolt)
    )

    Scaffold(
        topBar = {
            Column {
                // ── App Header ────────────────────────────────────────────────
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "🌿", fontSize = 26.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Grameen-Light",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "CITIZEN STREETLIGHT AUDIT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        // Theme toggle
                        TextButton(onClick = { viewModel.toggleTheme() }) {
                            Text(
                                text = if (isDark) "☀️ Day" else "🌙 Night",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                // ── Stats Bar ─────────────────────────────────────────────────
                StatsBar(
                    working    = poles.count { it.status.name == "WORKING" },
                    fused      = poles.count { it.status.name == "FUSED" },
                    burningDay = poles.count { it.status.name == "BURNING_DAY" },
                    total      = poles.size
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = currentRoute == tab.route,
                        onClick = {
                            navController.navigate(tab.route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = {
                            Text(
                                tab.label,
                                fontWeight = if (currentRoute == tab.route) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }
        },
        snackbarHost = {
            toastMessage?.let { msg ->
                LaunchedEffect(msg) {
                    kotlinx.coroutines.delay(2500)
                    viewModel.clearToast()
                }
                Snackbar(
                    modifier = Modifier.padding(16.dp),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ) {
                    Text(msg, fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            if (isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else {
                AppNavHost(navController = navController, viewModel = viewModel)
            }
        }
    }
}

private data class NavTab(val route: String, val label: String, val icon: ImageVector)
