package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import com.example.data.*
import com.example.ui.LegalAidViewModel
import com.example.ui.LegalAidViewModelFactory
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.util.TranslationHelper

class MainActivity : androidx.fragment.app.FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Core Room components initialization
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = LegalAidRepository(database)
        val factory = LegalAidViewModelFactory(repository)
        val viewModel = ViewModelProvider(this, factory)[LegalAidViewModel::class.java]

        setContent {
            val darkModeActive by viewModel.darkMode.collectAsState()

            MyApplicationTheme(darkTheme = darkModeActive) {
                val currentScreen by viewModel.currentScreen.collectAsState()
                val loggedUser by viewModel.currentUser.collectAsState()
                val lang by viewModel.language.collectAsState()

                if (loggedUser == null) {
                    // Force Authentication display if not logged in
                    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                        Box(modifier = Modifier.padding(innerPadding)) {
                            AuthScreen(viewModel)
                        }
                    }
                } else {
                    // Fully Authenticated Dashboard Frame with Bottom/Rail Navigation
                    Scaffold(
                        topBar = {
                            OptInExpressTopAppBar(
                                title = TranslationHelper.get("app_name", lang),
                                userLabel = loggedUser?.fullName ?: "Counsel",
                                onLogout = { viewModel.logout() }
                            )
                        },
                        bottomBar = {
                            BottomNavigationFrame(
                                currentScreen = currentScreen,
                                onNavigate = { viewModel.setScreen(it) },
                                lang = lang,
                                user = loggedUser
                            )
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            val u = loggedUser
                            val activeScreen = if (u != null) {
                                when {
                                    u.isHqUser && currentScreen != "beneficiaries" -> "beneficiaries"
                                    u.isParalegalUser && currentScreen != "cases" -> "cases"
                                    u.isPromoterUser && currentScreen != "cases" -> "cases"
                                    u.isRegionsLawyer && (currentScreen == "reports" || currentScreen == "settings") -> "dashboard"
                                    else -> currentScreen
                                }
                            } else currentScreen

                            when (activeScreen) {
                                "dashboard" -> DashboardScreen(viewModel)
                                "beneficiaries" -> BeneficiaryScreen(viewModel)
                                "cases" -> CaseScreen(viewModel)
                                "appointments" -> AppointmentScreen(viewModel)
                                "reports" -> ReportScreen(viewModel)
                                "settings" -> SettingsScreen(viewModel)
                                else -> DashboardScreen(viewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OptInExpressTopAppBar(
    title: String,
    userLabel: String,
    onLogout: () -> Unit
) {
    TopAppBar(
        title = {
            Column {
                Text(
                    text = "SOLLA ADMIN",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.sp
                )
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        actions = {
            val initials = if (userLabel.contains(" ")) {
                userLabel.split(" ").map { it.take(1) }.take(2).joinToString("").uppercase()
            } else {
                userLabel.take(2).uppercase()
            }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (initials.isBlank()) "CO" else initials,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
            Spacer(modifier = Modifier.width(6.dp))

            IconButton(
                onClick = onLogout,
                modifier = Modifier.testTag("appbar_logout_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Logout,
                    tint = MaterialTheme.colorScheme.onSurface,
                    contentDescription = "Logout safely"
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            actionIconContentColor = MaterialTheme.colorScheme.onSurface
        )
    )
}

@Composable
fun BottomNavigationFrame(
    currentScreen: String,
    onNavigate: (String) -> Unit,
    lang: String,
    user: User?
) {
    val navItems = when {
        user == null -> emptyList()
        user.isHqUser -> listOf(
            NavigationItem("beneficiaries", if (lang == "Somali") "Diiwaan-geli Macmiilka" else "Register Client", Icons.Default.PersonAdd)
        )
        user.isParalegalUser -> listOf(
            NavigationItem("cases", if (lang == "Somali") "Dacwadaha" else "Cases", Icons.Default.Folder)
        )
        user.isPromoterUser -> listOf(
            NavigationItem("cases", if (lang == "Somali") "Fur Dacwad" else "Register Case", Icons.Default.PostAdd)
        )
        user.isRegionsLawyer -> listOf(
            NavigationItem("dashboard", TranslationHelper.get("dashboard", lang), Icons.Default.TrendingUp),
            NavigationItem("beneficiaries", TranslationHelper.get("beneficiaries", lang), Icons.Default.People),
            NavigationItem("cases", TranslationHelper.get("cases", lang), Icons.Default.Folder),
            NavigationItem("appointments", TranslationHelper.get("appointments", lang), Icons.Default.CalendarToday)
        )
        else -> listOf(
            NavigationItem("dashboard", TranslationHelper.get("dashboard", lang), Icons.Default.TrendingUp),
            NavigationItem("beneficiaries", TranslationHelper.get("beneficiaries", lang), Icons.Default.People),
            NavigationItem("cases", TranslationHelper.get("cases", lang), Icons.Default.Folder),
            NavigationItem("appointments", TranslationHelper.get("appointments", lang), Icons.Default.CalendarToday),
            NavigationItem("reports", TranslationHelper.get("reports", lang), Icons.Default.Analytics),
            NavigationItem("settings", TranslationHelper.get("settings", lang), Icons.Default.Settings)
        )
    }

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        for (item in navItems) {
            val selected = currentScreen == item.key

            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(item.key) },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.testTag("nav_btn_${item.key}")
            )
        }
    }
}

data class NavigationItem(
    val key: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)
