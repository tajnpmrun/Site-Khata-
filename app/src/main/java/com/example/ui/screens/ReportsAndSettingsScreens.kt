package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AuditLog
import com.example.service.Formatters
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.ScreenDestination

@Composable
fun ReportsScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val sitesWithStats by viewModel.sitesWithStats.collectAsState()
    val summary by viewModel.dashboardSummary.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("reports_screen"),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Contractor Business Intelligence",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Slate900
                )
                Text(
                    text = "Site Profitability, Receivables & Balance Sheet",
                    fontSize = 12.sp,
                    color = Slate500
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Overall Financial Performance Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = RoyalBlue600)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Overall Business Net Profit",
                            color = RoyalBlue100,
                            fontSize = 11.sp
                        )
                        val totalNetProfit = sitesWithStats.sumOf { it.estimatedProfit }
                        Text(
                            text = Formatters.formatCurrency(totalNetProfit),
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Party Receivable: ${Formatters.formatCurrency(summary?.totalPartyReceivable ?: 0.0)}",
                                color = RoyalBlue100,
                                fontSize = 11.sp
                            )
                            Text(
                                text = "Labour Payable: ${Formatters.formatCurrency(summary?.totalLabourPayable ?: 0.0)}",
                                color = Color(0xFFFFD1D1),
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "Site-Wise Profitability Breakdown",
                subtitle = "Calculated strictly from Contract / RA Bills minus Labour & Expenses"
            )
        }

        items(sitesWithStats) { siteStat ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, SleekBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = siteStat.site.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Slate900,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${Math.round(siteStat.profitPercentage)}% Margin",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (siteStat.profitPercentage >= 15) EmeraldGreen600 else AmberGold600
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Revenue: ${Formatters.formatCurrency(siteStat.totalRevenue)}",
                            fontSize = 11.sp,
                            color = Slate500
                        )
                        Text(
                            text = "Cost: ${Formatters.formatCurrency(siteStat.totalLabourCost + siteStat.totalExpenses)}",
                            fontSize = 11.sp,
                            color = RoseRed600
                        )
                        Text(
                            text = "Profit: ${Formatters.formatCurrency(siteStat.estimatedProfit)}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (siteStat.estimatedProfit >= 0) EmeraldGreen600 else RoseRed600
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AuditLogsScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val auditLogs by viewModel.auditLogs.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("audit_logs_screen"),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "System Audit Trail & Security Logs",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Slate900
                )
                Text(
                    text = "Immutable tracking for voids, reopens, role actions and accounting entries",
                    fontSize = 12.sp,
                    color = Slate500
                )
            }
        }

        items(auditLogs) { log ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, SleekBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(
                                when (log.action) {
                                    "CREATED" -> EmeraldGreen100
                                    "VOIDED" -> RoseRed100
                                    "REOPENED" -> AmberGold100
                                    else -> Slate100
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = log.action.take(1),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = when (log.action) {
                                "CREATED" -> EmeraldGreen600
                                "VOIDED" -> RoseRed600
                                "REOPENED" -> AmberGold600
                                else -> Slate700
                            }
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${log.module} • ${log.action}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Slate900
                            )
                            Text(
                                text = Formatters.formatDateTime(log.timestamp),
                                fontSize = 10.sp,
                                color = Slate400
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = log.recordSummary,
                            fontSize = 11.sp,
                            color = Slate500
                        )
                        Text(
                            text = "By: ${log.userName} (${log.userRole})",
                            fontSize = 10.sp,
                            color = Slate400
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val appName by viewModel.appName.collectAsState()
    var editAppName by remember(appName) { mutableStateOf(appName) }
    var showResetDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("settings_screen"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Application & Business Settings",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Slate900
            )
            Text(
                text = "Configure app branding, company details and preferences",
                fontSize = 12.sp,
                color = Slate500
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, SleekBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "App Display Name",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Slate900
                    )
                    Text(
                        text = "Change according to your contractor firm name (Prompt Requirement)",
                        fontSize = 11.sp,
                        color = Slate500
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editAppName,
                        onValueChange = { editAppName = it },
                        modifier = Modifier.fillMaxWidth(),
                        trailingIcon = {
                            Button(
                                onClick = {
                                    if (editAppName.isNotBlank()) {
                                        viewModel.setAppName(editAppName)
                                        viewModel.showFeedback("App Name updated to '$editAppName'")
                                    }
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue600, contentColor = Color.White)
                            ) {
                                Text("Update")
                            }
                        }
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, SleekBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Business Profile",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Slate900
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Firm: Shree Ganesh Tiles & Marble Works", fontSize = 12.sp, color = Slate500)
                    Text(text = "GSTIN: 24AAACG1234F1Z5", fontSize = 12.sp, color = Slate500)
                    Text(text = "Phone: +91 98765 43210", fontSize = 12.sp, color = Slate500)
                    Text(text = "Address: Ring Road Marble Market, Surat, Gujarat", fontSize = 12.sp, color = Slate500)
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, SleekBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Demo Data & Reset",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Slate900
                    )
                    Text(
                        text = "Reload full contractor dataset (5 Parties, 8 Sites, 25 Labourers, 30 Tools)",
                        fontSize = 11.sp,
                        color = Slate500
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { showResetDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue600, contentColor = Color.White)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reset / Reload Demo Data")
                    }
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset Database") },
            text = { Text("Are you sure you want to reload default demo contractor data?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetDemoData()
                        showResetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseRed600)
                ) {
                    Text("Reset Now")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun MoreMenuScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        Pair("Quotations & Estimates", ScreenDestination.QuotationsList),
        Pair("Running & Final Bills", ScreenDestination.BillsList),
        Pair("Profitability & Reports", ScreenDestination.Reports),
        Pair("Tools & Machinery", ScreenDestination.ToolsList),
        Pair("Tool Repairs Tracking", ScreenDestination.ToolRepairs),
        Pair("Extra Work Ledger", ScreenDestination.ExtraWorkList),
        Pair("System Audit Trail", ScreenDestination.AuditLogs),
        Pair("App Settings", ScreenDestination.Settings)
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("more_menu_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                text = "More Modules & ERP Features",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Slate900
            )
            Text(
                text = "Quick navigation to all business modules",
                fontSize = 12.sp,
                color = Slate500
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        items(items) { (title, destination) ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.navigateTo(destination) },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, SleekBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = Slate900
                    )
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = Slate400
                    )
                }
            }
        }
    }
}

@Composable
fun GlobalSearchScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    val sites by viewModel.sitesWithStats.collectAsState()
    val labours by viewModel.labourWithBalances.collectAsState()
    val parties by viewModel.partiesWithBalances.collectAsState()
    val tools by viewModel.tools.collectAsState()

    val filteredSites = sites.filter { query.isNotBlank() && it.site.name.contains(query, ignoreCase = true) }
    val filteredLabours = labours.filter { query.isNotBlank() && (it.labour.name.contains(query, ignoreCase = true) || it.labour.mobile.contains(query)) }
    val filteredParties = parties.filter { query.isNotBlank() && (it.party.name.contains(query, ignoreCase = true) || it.party.contactPerson.contains(query, ignoreCase = true)) }
    val filteredTools = tools.filter { query.isNotBlank() && (it.name.contains(query, ignoreCase = true) || it.toolCode.contains(query, ignoreCase = true)) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("global_search_screen")
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { viewModel.navigateBack() }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search sites, masons, clients, tools...") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (filteredSites.isNotEmpty()) {
                item { Text("Sites (${filteredSites.size})", fontWeight = FontWeight.Bold, color = AmberGold600) }
                items(filteredSites) { s ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.navigateTo(ScreenDestination.DailySiteDashboard(s.site.id)) },
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Text(s.site.name, modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (filteredLabours.isNotEmpty()) {
                item { Text("Labourers & Masons (${filteredLabours.size})", fontWeight = FontWeight.Bold, color = Color(0xFF0284C7)) }
                items(filteredLabours) { l ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.navigateTo(ScreenDestination.LabourDetail(l.labour.id)) },
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Text("${l.labour.name} (${l.labour.skill.displayName})", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (filteredParties.isNotEmpty()) {
                item { Text("Parties & Clients (${filteredParties.size})", fontWeight = FontWeight.Bold, color = EmeraldGreen600) }
                items(filteredParties) { p ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.navigateTo(ScreenDestination.PartyDetail(p.party.id)) },
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Text(p.party.name, modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (filteredTools.isNotEmpty()) {
                item { Text("Tools (${filteredTools.size})", fontWeight = FontWeight.Bold, color = SlateNavy900) }
                items(filteredTools) { t ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.navigateTo(ScreenDestination.ToolsList) },
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Text("${t.name} (${t.toolCode})", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
