package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.VillageViewModel
import com.example.ui.theme.VillageGreen
import com.example.ui.theme.VillageLightGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VillageApp(
    viewModel: VillageViewModel,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) }
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val usersList by viewModel.users.collectAsStateWithLifecycle()

    var showProfileDropdown by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("village_app_shell"),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Desa Digital",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Sukamaju Mandiri",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                actions = {
                    // Profile Sim Switcher (Section 3 & Section 29 RBAC)
                    Box {
                        Button(
                            onClick = { showProfileDropdown = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VillageLightGreen,
                                contentColor = VillageGreen
                            ),
                            shape = CircleShape,
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .testTag("role_switcher_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = "Switch Profile",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = currentUser?.role ?: "Guest",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = showProfileDropdown,
                            onDismissRequest = { showProfileDropdown = false }
                        ) {
                            Text(
                                text = "Simulasi Login (Pilih Role):",
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Divider()
                            usersList.forEach { user ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(user.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text(user.role, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                        }
                                    },
                                    onClick = {
                                        viewModel.selectProfile(user)
                                        showProfileDropdown = false
                                    }
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                    label = { Text("Dashboard", fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.People, contentDescription = "Penduduk") },
                    label = { Text("Penduduk", fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Mail, contentDescription = "Persuratan") },
                    label = { Text("Surat", fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.AccountBalance, contentDescription = "Keuangan") },
                    label = { Text("Keuangan", fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                )
                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = { Icon(Icons.Default.TouchApp, contentDescription = "Interaktif") },
                    label = { Text("Posko Info", fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                )
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "ScreenTransition"
            ) { tab ->
                when (tab) {
                    0 -> VillageDashboard(
                        viewModel = viewModel,
                        onNavigateToSection = { section ->
                            selectedTab = when (section) {
                                "penduduk" -> 1
                                "surat" -> 2
                                "keuangan" -> 3
                                "interaktif" -> 4
                                else -> 0
                            }
                        }
                    )
                    1 -> VillagePenduduk(viewModel = viewModel)
                    2 -> VillageSurat(viewModel = viewModel)
                    3 -> VillageKeuangan(viewModel = viewModel)
                    4 -> VillageInteractive(viewModel = viewModel)
                }
            }
        }
    }
}
