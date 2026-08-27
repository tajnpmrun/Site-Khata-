package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.ScreenDestination

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SiteKhataTheme {
                val currentScreen by viewModel.currentScreen.collectAsState()
                val feedbackMessage by viewModel.feedbackMessage.collectAsState()
                val snackbarHostState = remember { SnackbarHostState() }

                LaunchedEffect(feedbackMessage) {
                    if (feedbackMessage != null) {
                        snackbarHostState.showSnackbar(feedbackMessage!!)
                        viewModel.clearFeedback()
                    }
                }

                BackHandler(enabled = currentScreen != ScreenDestination.Dashboard) {
                    viewModel.navigateBack()
                }

                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        val isRootTab = currentScreen is ScreenDestination.Dashboard ||
                                currentScreen is ScreenDestination.SitesList ||
                                currentScreen is ScreenDestination.LabourList ||
                                currentScreen is ScreenDestination.PartiesList ||
                                currentScreen is ScreenDestination.MoreMenu

                        if (isRootTab) {
                            Surface(
                                color = Color.White,
                                border = androidx.compose.foundation.BorderStroke(1.dp, SleekBorder),
                                shadowElevation = 8.dp
                            ) {
                                NavigationBar(
                                    containerColor = Color.White,
                                    contentColor = Slate900,
                                    tonalElevation = 0.dp,
                                    modifier = Modifier
                                        .height(68.dp)
                                        .testTag("bottom_nav_bar")
                                ) {
                                    NavigationBarItem(
                                        selected = currentScreen is ScreenDestination.Dashboard,
                                        onClick = { viewModel.switchTab(ScreenDestination.Dashboard) },
                                        icon = { Icon(Icons.Default.GridView, contentDescription = "Dashboard", modifier = Modifier.size(22.dp)) },
                                        label = { Text("Home", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = RoyalBlue600,
                                            selectedTextColor = RoyalBlue600,
                                            unselectedIconColor = Slate400,
                                            unselectedTextColor = Slate400,
                                            indicatorColor = RoyalBlue50
                                        )
                                    )

                                    NavigationBarItem(
                                        selected = currentScreen is ScreenDestination.SitesList,
                                        onClick = { viewModel.switchTab(ScreenDestination.SitesList) },
                                        icon = { Icon(Icons.Default.LocationCity, contentDescription = "Sites", modifier = Modifier.size(22.dp)) },
                                        label = { Text("Sites", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = RoyalBlue600,
                                            selectedTextColor = RoyalBlue600,
                                            unselectedIconColor = Slate400,
                                            unselectedTextColor = Slate400,
                                            indicatorColor = RoyalBlue50
                                        )
                                    )

                                    NavigationBarItem(
                                        selected = currentScreen is ScreenDestination.LabourList,
                                        onClick = { viewModel.switchTab(ScreenDestination.LabourList) },
                                        icon = { Icon(Icons.Default.Groups, contentDescription = "Labour", modifier = Modifier.size(22.dp)) },
                                        label = { Text("Labour", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = RoyalBlue600,
                                            selectedTextColor = RoyalBlue600,
                                            unselectedIconColor = Slate400,
                                            unselectedTextColor = Slate400,
                                            indicatorColor = RoyalBlue50
                                        )
                                    )

                                    NavigationBarItem(
                                        selected = currentScreen is ScreenDestination.PartiesList,
                                        onClick = { viewModel.switchTab(ScreenDestination.PartiesList) },
                                        icon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = "Accounts", modifier = Modifier.size(22.dp)) },
                                        label = { Text("Accounts", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = RoyalBlue600,
                                            selectedTextColor = RoyalBlue600,
                                            unselectedIconColor = Slate400,
                                            unselectedTextColor = Slate400,
                                            indicatorColor = RoyalBlue50
                                        )
                                    )

                                    NavigationBarItem(
                                        selected = currentScreen is ScreenDestination.MoreMenu,
                                        onClick = { viewModel.switchTab(ScreenDestination.MoreMenu) },
                                        icon = { Icon(Icons.Default.Menu, contentDescription = "More", modifier = Modifier.size(22.dp)) },
                                        label = { Text("More", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = RoyalBlue600,
                                            selectedTextColor = RoyalBlue600,
                                            unselectedIconColor = Slate400,
                                            unselectedTextColor = Slate400,
                                            indicatorColor = RoyalBlue50
                                        )
                                    )
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (val dest = currentScreen) {
                            is ScreenDestination.Dashboard -> DashboardScreen(viewModel = viewModel)
                            is ScreenDestination.SitesList -> SitesListScreen(viewModel = viewModel)
                            is ScreenDestination.DailySiteDashboard -> DailySiteDashboardScreen(siteId = dest.siteId, viewModel = viewModel)
                            is ScreenDestination.SiteDetail -> SiteDetailScreen(siteId = dest.siteId, viewModel = viewModel)
                            is ScreenDestination.AddSite -> AddSiteScreen(viewModel = viewModel)
                            is ScreenDestination.EditSite -> AddSiteScreen(viewModel = viewModel)

                            is ScreenDestination.LabourList -> LabourListScreen(viewModel = viewModel)
                            is ScreenDestination.LabourDetail -> LabourDetailScreen(labourId = dest.labourId, viewModel = viewModel)
                            is ScreenDestination.SiteAttendance -> SiteAttendanceScreen(siteId = dest.siteId, viewModel = viewModel)
                            is ScreenDestination.AddLabour -> AddLabourScreen(viewModel = viewModel)

                            is ScreenDestination.PartiesList -> PartiesListScreen(viewModel = viewModel)
                            is ScreenDestination.PartyDetail -> PartyDetailScreen(partyId = dest.partyId, viewModel = viewModel)
                            is ScreenDestination.AddParty -> AddPartyScreen(viewModel = viewModel)

                            is ScreenDestination.ToolsList -> ToolsListScreen(viewModel = viewModel)
                            is ScreenDestination.IssueTool -> IssueToolScreen(preselectedToolId = dest.toolId, viewModel = viewModel)
                            is ScreenDestination.ReturnTool -> ReturnToolScreen(movementId = dest.movementId, viewModel = viewModel)
                            is ScreenDestination.ToolRepairs -> ToolRepairsScreen(viewModel = viewModel)
                            is ScreenDestination.AddTool -> AddToolScreen(viewModel = viewModel)

                            is ScreenDestination.ExpensesList -> ExpensesListScreen(viewModel = viewModel)
                            is ScreenDestination.AddExpense -> AddExpenseScreen(preselectedSiteId = dest.preselectedSiteId, viewModel = viewModel)

                            is ScreenDestination.QuotationsList -> QuotationsListScreen(viewModel = viewModel)
                            is ScreenDestination.BillsList -> BillsListScreen(viewModel = viewModel)

                            is ScreenDestination.Reports -> ReportsScreen(viewModel = viewModel)
                            is ScreenDestination.AuditLogs -> AuditLogsScreen(viewModel = viewModel)
                            is ScreenDestination.Settings -> SettingsScreen(viewModel = viewModel)
                            is ScreenDestination.MoreMenu -> MoreMenuScreen(viewModel = viewModel)
                            is ScreenDestination.GlobalSearch -> GlobalSearchScreen(viewModel = viewModel)

                            else -> DashboardScreen(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}
