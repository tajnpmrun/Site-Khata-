package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.service.Formatters
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.ScreenDestination

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SitesListScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val sitesWithStats by viewModel.sitesWithStats.collectAsState()
    val language by viewModel.language.collectAsState()
    val isHindi = language == "hi"

    var selectedStatus by remember { mutableStateOf<SiteStatus?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredSites = remember(sitesWithStats, selectedStatus, searchQuery) {
        sitesWithStats.filter { item ->
            val matchesStatus = selectedStatus == null || item.site.status == selectedStatus
            val matchesSearch = searchQuery.isBlank() ||
                    item.site.name.contains(searchQuery, ignoreCase = true) ||
                    item.site.code.contains(searchQuery, ignoreCase = true) ||
                    item.partyName.contains(searchQuery, ignoreCase = true)
            matchesStatus && matchesSearch
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.navigateTo(ScreenDestination.AddSite) },
                containerColor = RoyalBlue600,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("add_site_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Site")
            }
        },
        containerColor = SleekBg,
        modifier = modifier
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .testTag("sites_list_screen"),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isHindi) "साइट प्रबंधन (Sites & Projects)" else "Sites & Projects",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Slate900
                    )
                    Text(
                        text = "${sitesWithStats.size} Total Construction Sites",
                        fontSize = 12.sp,
                        color = Slate500
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Search input
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("site_search_input"),
                        placeholder = { Text("Search site name, code or client...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Slate400) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear", tint = Slate500)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalBlue600,
                            unfocusedBorderColor = SleekBorderMedium,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Filter Chips
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedStatus == null,
                                onClick = { selectedStatus = null },
                                label = { Text("All (${sitesWithStats.size})") }
                            )
                        }
                        items(SiteStatus.values()) { status ->
                            val count = sitesWithStats.count { it.site.status == status }
                            FilterChip(
                                selected = selectedStatus == status,
                                onClick = { selectedStatus = status },
                                label = { Text("${status.displayName} ($count)") }
                            )
                        }
                    }
                }
            }

            if (filteredSites.isEmpty()) {
                item {
                    EmptyState(
                        message = "No sites match the selected criteria",
                        icon = Icons.Default.Apartment,
                        buttonText = "+ Create New Site",
                        onButtonClick = { viewModel.navigateTo(ScreenDestination.AddSite) }
                    )
                }
            } else {
                items(filteredSites) { siteStat ->
                    SiteCardDetailed(
                        siteStat = siteStat,
                        isHindi = isHindi,
                        onDailyDashboardClick = { viewModel.navigateTo(ScreenDestination.DailySiteDashboard(siteStat.site.id)) },
                        onDetailsClick = { viewModel.navigateTo(ScreenDestination.SiteDetail(siteStat.site.id)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SiteCardDetailed(
    siteStat: com.example.data.repository.SiteWithStats,
    isHindi: Boolean,
    onDailyDashboardClick: () -> Unit,
    onDetailsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .testTag("site_item_${siteStat.site.id}")
            .clickable { onDailyDashboardClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, SleekBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = siteStat.site.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Slate900
                    )
                    Text(
                        text = "${siteStat.site.code} • ${siteStat.partyName}",
                        fontSize = 12.sp,
                        color = Slate500
                    )
                }
                StatusBadge(
                    text = siteStat.site.status.displayName,
                    colorHex = siteStat.site.status.colorHex
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Contract Info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = siteStat.site.contractType.displayName,
                    fontSize = 11.sp,
                    color = Slate500
                )
                Text(
                    text = "Contract: ${Formatters.formatCurrency(siteStat.contractValue)}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Slate900
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Profitability preview strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Slate50)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Total Cost", fontSize = 10.sp, color = Slate500)
                    Text(
                        text = Formatters.formatCurrency(siteStat.totalLabourCost + siteStat.totalExpenses),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoseRed600
                    )
                }
                Column {
                    Text(text = "Profit (${Math.round(siteStat.profitPercentage)}%)", fontSize = 10.sp, color = Slate500)
                    Text(
                        text = Formatters.formatCurrency(siteStat.estimatedProfit),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (siteStat.estimatedProfit >= 0) EmeraldGreen600 else RoseRed600
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "Receivable", fontSize = 10.sp, color = Slate500)
                    Text(
                        text = Formatters.formatCurrency(siteStat.outstandingReceivable),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = AmberGold600
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onDailyDashboardClick,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue600, contentColor = Color.White)
                ) {
                    Icon(
                        imageVector = Icons.Default.Dashboard,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isHindi) "दैनिक साइट हब" else "Daily Site Hub",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                OutlinedButton(
                    onClick = onDetailsClick,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Slate700),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SleekBorderMedium)
                ) {
                    Text(text = "Details", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

/**
 * Daily Site Dashboard - Primary Supervisor workflow for morning, day, evening operations
 */
@Composable
fun DailySiteDashboardScreen(
    siteId: Long,
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val sitesWithStats by viewModel.sitesWithStats.collectAsState()
    val siteStat = sitesWithStats.find { it.site.id == siteId }
    val currentUser by viewModel.currentUser.collectAsState()
    val language by viewModel.language.collectAsState()
    val isHindi = language == "hi"

    val attendances by viewModel.repository.getAttendanceForSiteAndDate(siteId, viewModel.todayTimestamp).collectAsState(initial = emptyList())
    val toolsOnSite by viewModel.tools.collectAsState()
    val siteTools = toolsOnSite.filter { it.currentSiteId == siteId && it.status == ToolStatus.ISSUED }
    val siteExpenses by viewModel.repository.getExpensesForSite(siteId).collectAsState(initial = emptyList())
    val todayExpenses = siteExpenses.filter { Formatters.getStartOfDay(it.date) == viewModel.todayTimestamp && !it.isVoided }
    val siteProgress by viewModel.repository.getProgressForSite(siteId).collectAsState(initial = emptyList())
    val todayProgress = siteProgress.filter { Formatters.getStartOfDay(it.date) == viewModel.todayTimestamp }
    val dailyClosings by viewModel.repository.getDailyClosingsForSite(siteId).collectAsState(initial = emptyList())
    val todayClosing = dailyClosings.find { it.date == viewModel.todayTimestamp }

    var showClosingDialog by remember { mutableStateOf(false) }
    var showReopenDialog by remember { mutableStateOf(false) }

    if (siteStat == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val totalDayLabourCost = attendances.sumOf { it.totalPayable }
    val totalDayExpenseAmount = todayExpenses.sumOf { it.amount }
    val totalDayCost = totalDayLabourCost + totalDayExpenseAmount
    val isLocked = todayClosing?.isClosed == true

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("daily_site_dashboard"),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item {
            // Top Banner Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = RoyalBlue600)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { viewModel.navigateBack() },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                        StatusBadge(
                            text = if (isLocked) "Day Closed & Locked" else "Day Open (In Progress)",
                            colorHex = if (isLocked) 0xFF10B981 else 0xFF3B82F6
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = siteStat.site.name,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${siteStat.site.code} • Supervisor: ${siteStat.site.supervisorName}",
                        color = RoyalBlue100,
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Daily Total Cost Highlight
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(RoyalBlue700)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Today's Total Site Cost",
                                color = RoyalBlue100,
                                fontSize = 11.sp
                            )
                            Text(
                                text = Formatters.formatCurrency(totalDayCost),
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "${attendances.size} Labourers • ${todayExpenses.size} Expenses",
                            color = RoyalBlue100,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // Supervisor Daily Workflow Steps
        item {
            SectionHeader(
                title = if (isHindi) "दैनिक कार्य प्रवाह (Daily Workflow)" else "Supervisor Daily Workflow",
                subtitle = "Morning to evening site tracking sequence"
            )

            // Step 1: Labour Attendance
            DailyWorkflowStepCard(
                stepNumber = "1",
                stepTitle = if (isHindi) "लेबर हाजिरी (Labour Attendance)" else "Labour Attendance (Morning)",
                statusText = "${attendances.size} Marked (Cost: ${Formatters.formatCurrency(totalDayLabourCost)})",
                buttonText = if (isLocked) "View Attendance" else "Mark / Edit Attendance",
                icon = Icons.Default.FactCheck,
                isCompleted = attendances.isNotEmpty(),
                onClick = { viewModel.navigateTo(ScreenDestination.SiteAttendance(siteId)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            )

            // Step 2: Tools Check & Issue
            DailyWorkflowStepCard(
                stepNumber = "2",
                stepTitle = if (isHindi) "साइट औजार व मशीनें (Tools on Site)" else "Tools & Machinery on Site",
                statusText = "${siteTools.size} Tools currently active on site",
                buttonText = "Issue / Manage Tools",
                icon = Icons.Default.Build,
                isCompleted = siteTools.isNotEmpty(),
                onClick = { viewModel.navigateTo(ScreenDestination.IssueTool(null)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            )

            // Step 3: Site Expenses
            DailyWorkflowStepCard(
                stepNumber = "3",
                stepTitle = if (isHindi) "साइट खर्चे (Daily Site Expenses)" else "Site Expenses (Tea, Transport, Blades)",
                statusText = "${todayExpenses.size} Bills (${Formatters.formatCurrency(totalDayExpenseAmount)})",
                buttonText = if (isLocked) "View Expenses" else "+ Add Expense",
                icon = Icons.Default.ReceiptLong,
                isCompleted = todayExpenses.isNotEmpty(),
                onClick = { viewModel.navigateTo(ScreenDestination.AddExpense(siteId)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            )

            // Step 4: Daily Progress & Work Quantity
            DailyWorkflowStepCard(
                stepNumber = "4",
                stepTitle = if (isHindi) "काम की प्रगति (Daily Progress)" else "Daily Progress & Completed Quantity",
                statusText = "${todayProgress.size} Work entries recorded today",
                buttonText = "+ Record Progress",
                icon = Icons.Default.TrendingUp,
                isCompleted = todayProgress.isNotEmpty(),
                onClick = { viewModel.navigateTo(ScreenDestination.SiteDetail(siteId)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            )

            // Step 5: Evening Daily Closing
            DailyWorkflowStepCard(
                stepNumber = "5",
                stepTitle = if (isHindi) "दिन की क्लोजिंग (Daily Site Closing)" else "Daily Site Closing (Evening)",
                statusText = if (isLocked) "Closed by ${todayClosing.closedByUserName}" else "Pending Evening Submission",
                buttonText = if (isLocked) (if (currentUser.role == UserRole.ADMIN) "Reopen Day (Admin)" else "Locked") else "Review & Close Day",
                icon = Icons.Default.Lock,
                isCompleted = isLocked,
                onClick = {
                    if (isLocked) {
                        if (currentUser.role == UserRole.ADMIN) {
                            showReopenDialog = true
                        } else {
                            viewModel.showFeedback("Day is locked. Contact Admin to reopen.")
                        }
                    } else {
                        showClosingDialog = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }

        // Tools Currently at Site
        item {
            Spacer(modifier = Modifier.height(12.dp))
            SectionHeader(
                title = "Tools Currently at Site (${siteTools.size})",
                subtitle = "Cutters, laser levels & polishers allocated to this site"
            )
        }

        if (siteTools.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = SlateNavy50)
                ) {
                    Text(
                        text = "No tools currently registered at this site.",
                        modifier = Modifier.padding(16.dp),
                        fontSize = 12.sp,
                        color = SlateNavy700
                    )
                }
            }
        } else {
            items(siteTools) { tool ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Construction,
                                contentDescription = null,
                                tint = Color(0xFF0284C7),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = tool.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = SlateNavy900
                                )
                                Text(
                                    text = "Holder: ${tool.currentHolderName.ifBlank { "Site Team" }} • Condition: ${tool.condition}",
                                    fontSize = 11.sp,
                                    color = SlateNavy700
                                )
                            }
                        }
                        StatusBadge(text = tool.toolCode, colorHex = 0xFF0284C7)
                    }
                }
            }
        }
    }

    // Daily Closing Dialog
    if (showClosingDialog) {
        var remarks by remember { mutableStateOf("") }
        var completedSummary by remember { mutableStateOf("Tiling & marble installation progressed as per schedule.") }

        AlertDialog(
            onDismissRequest = { showClosingDialog = false },
            title = { Text("Daily Site Closing") },
            text = {
                Column {
                    Text(
                        text = "Closing the day locks attendance and expenses for supervisors to prevent tampering.",
                        fontSize = 12.sp,
                        color = SlateNavy700
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SlateNavy50),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(text = "Labour Count: ${attendances.size}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(text = "Total Labour Cost: ${Formatters.formatCurrency(totalDayLabourCost)}", fontSize = 12.sp)
                            Text(text = "Total Site Expenses: ${Formatters.formatCurrency(totalDayExpenseAmount)}", fontSize = 12.sp)
                            Text(text = "Total Day Cost: ${Formatters.formatCurrency(totalDayCost)}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AmberGold600)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = completedSummary,
                        onValueChange = { completedSummary = it },
                        label = { Text("Work Completed Summary") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = remarks,
                        onValueChange = { remarks = it },
                        label = { Text("Closing Remarks") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.closeDailySite(
                            siteId = siteId,
                            labourCount = attendances.size,
                            totalLabourCost = totalDayLabourCost,
                            totalExpenses = totalDayExpenseAmount,
                            completedSummary = completedSummary,
                            toolsSummary = "${siteTools.size} Tools Active",
                            remarks = remarks
                        )
                        showClosingDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue600, contentColor = Color.White)
                ) {
                    Text("Confirm & Close Day")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClosingDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Reopen Dialog for Admin
    if (showReopenDialog && todayClosing != null) {
        var reason by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showReopenDialog = false },
            title = { Text("Reopen Site Day (Admin Audit)") },
            text = {
                Column {
                    Text(
                        text = "As Admin, you can unlock this closed day for adjustments. An audit trail entry will be recorded.",
                        fontSize = 12.sp,
                        color = SlateNavy700
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("Reason for Reopening *") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (reason.isNotBlank()) {
                            viewModel.reopenDailySiteClosing(todayClosing, reason)
                            showReopenDialog = false
                        } else {
                            viewModel.showFeedback("Please provide reason for reopening")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseRed600)
                ) {
                    Text("Reopen Day")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReopenDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun DailyWorkflowStepCard(
    stepNumber: String,
    stepTitle: String,
    statusText: String,
    buttonText: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isCompleted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCompleted) Color.White else Color(0xFFFAFBFD)
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, if (isCompleted) SleekBorder else Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(if (isCompleted) EmeraldGreen100 else RoyalBlue50),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stepNumber,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = if (isCompleted) EmeraldGreen600 else RoyalBlue600
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stepTitle,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Slate900
                )
                Text(
                    text = statusText,
                    fontSize = 11.sp,
                    color = if (isCompleted) EmeraldGreen600 else Slate500
                )
            }
            FilledTonalButton(
                onClick = onClick,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = RoyalBlue600,
                    contentColor = Color.White
                )
            ) {
                Text(text = buttonText, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

/**
 * Site Detail Screen with Work Items, Extra Work, Measurements, Profitability
 */
@Composable
fun SiteDetailScreen(
    siteId: Long,
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val sitesWithStats by viewModel.sitesWithStats.collectAsState()
    val siteStat = sitesWithStats.find { it.site.id == siteId }
    val workItems by viewModel.repository.getWorkItemsForSite(siteId).collectAsState(initial = emptyList())
    val measurements by viewModel.repository.getMeasurementsForSite(siteId).collectAsState(initial = emptyList())
    val extraWorkList by viewModel.repository.getExtraWorkForSite(siteId).collectAsState(initial = emptyList())
    val bills by viewModel.repository.getBillsForSite(siteId).collectAsState(initial = emptyList())

    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Work Scope", "Extra Work", "Measurements", "Bills & Ledger")

    if (siteStat == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("site_detail_screen"),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = RoyalBlue600)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { viewModel.navigateBack() },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                        StatusBadge(
                            text = siteStat.site.status.displayName,
                            colorHex = siteStat.site.status.colorHex
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = siteStat.site.name,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${siteStat.site.code} • Client: ${siteStat.partyName}",
                        color = RoyalBlue100,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "Address: ${siteStat.site.address}",
                        color = RoyalBlue100.copy(alpha = 0.8f),
                        fontSize = 11.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Profitability Dashboard Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(RoyalBlue700)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "Revenue", color = RoyalBlue100, fontSize = 10.sp)
                            Text(
                                text = Formatters.formatCurrency(siteStat.totalRevenue),
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column {
                            Text(text = "Cost", color = RoyalBlue100, fontSize = 10.sp)
                            Text(
                                text = Formatters.formatCurrency(siteStat.totalLabourCost + siteStat.totalExpenses),
                                color = RoseRed100,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column {
                            Text(text = "Net Profit", color = RoyalBlue100, fontSize = 10.sp)
                            Text(
                                text = Formatters.formatCurrency(siteStat.estimatedProfit),
                                color = EmeraldGreen100,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(text = "Margin", color = RoyalBlue100, fontSize = 10.sp)
                            Text(
                                text = "${Math.round(siteStat.profitPercentage)}%",
                                color = AmberGold100,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Tabs
        item {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = SlateNavy900,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, fontSize = 12.sp, fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        when (selectedTab) {
            0 -> {
                // Work Scope Items
                items(workItems) { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = item.description,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = SlateNavy900,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = Formatters.formatCurrency(item.amount),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = SlateNavy900
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${item.quantity} ${item.unit.symbol} @ ₹${item.rate}/${item.unit.symbol} • ${item.category.displayName}",
                                fontSize = 11.sp,
                                color = SlateNavy700
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Completed: ${item.completedQuantity} ${item.unit.symbol}",
                                    fontSize = 11.sp,
                                    color = EmeraldGreen600,
                                    fontWeight = FontWeight.SemiBold
                                )
                                val compPercent = if (item.quantity > 0) Math.min(100, (item.completedQuantity / item.quantity * 100).toInt()) else 0
                                Text(text = "$compPercent%", fontSize = 11.sp, color = SlateNavy700)
                            }
                        }
                    }
                }
            }
            1 -> {
                // Extra Work
                item {
                    Button(
                        onClick = { viewModel.navigateTo(ScreenDestination.AddExtraWork(siteId)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue600, contentColor = Color.White)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("+ Record Extra Work", fontWeight = FontWeight.SemiBold)
                    }
                }
                items(extraWorkList) { ew ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = ew.description,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = SlateNavy900,
                                    modifier = Modifier.weight(1f)
                                )
                                StatusBadge(text = ew.status.displayName, colorHex = ew.status.colorHex)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${ew.quantity} ${ew.unit.symbol} @ ₹${ew.rate} = ${Formatters.formatCurrency(ew.amount)}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = AmberGold600
                            )
                            Text(
                                text = "Requested by: ${ew.requestedBy} • ${Formatters.formatDate(ew.date)}",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                            if (ew.status == ExtraWorkStatus.SUBMITTED) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { viewModel.updateExtraWorkStatus(ew.id, ExtraWorkStatus.APPROVED) },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen600),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text("Approve Work", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            2 -> {
                // Measurements Sheet
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SlateNavy50)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Site Measurement Formula",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = SlateNavy900
                            )
                            Text(
                                text = "Area = Length × Width (Minus deductions for doors/openings)",
                                fontSize = 11.sp,
                                color = SlateNavy700
                            )
                        }
                    }
                }
            }
            3 -> {
                // Bills & Invoices
                items(bills) { bill ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Bill #${bill.billNo} (${bill.billingPeriod})",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = SlateNavy900
                                )
                                StatusBadge(text = bill.status.displayName, colorHex = bill.status.colorHex)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Gross Amount: ${Formatters.formatCurrency(bill.subtotalCurrent)} • Net Payable: ${Formatters.formatCurrency(bill.netBillAmount)}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = AmberGold600
                            )
                            Text(
                                text = "Paid: ${Formatters.formatCurrency(bill.amountPaid)} • Balance: ${Formatters.formatCurrency(bill.netBillAmount - bill.amountPaid)}",
                                fontSize = 11.sp,
                                color = SlateNavy700
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Add New Site Screen
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSiteScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val parties by viewModel.partiesWithBalances.collectAsState()

    var name by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("SK-SITE-${(100..999).random()}") }
    var selectedPartyId by remember { mutableStateOf(parties.firstOrNull()?.party?.id ?: 1L) }
    var address by remember { mutableStateOf("") }
    var mapsUrl by remember { mutableStateOf("") }
    var contactPerson by remember { mutableStateOf("") }
    var contactNumber by remember { mutableStateOf("") }
    var contractType by remember { mutableStateOf(ContractType.LABOUR_CONTRACT) }
    var contractValueStr by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    var partyDropdownExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add New Construction Site", fontWeight = FontWeight.Bold, color = Slate900) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateBack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Slate700)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = Slate900,
                    navigationIconContentColor = Slate700
                )
            )
        },
        containerColor = SleekBg,
        modifier = modifier
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .testTag("add_site_form"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Site Name (e.g. Godrej Emerald Penthouse) *") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("site_name_input")
                )
            }

            item {
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text("Site Code *") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Party Selection Dropdown
            item {
                ExposedDropdownMenuBox(
                    expanded = partyDropdownExpanded,
                    onExpandedChange = { partyDropdownExpanded = !partyDropdownExpanded }
                ) {
                    val currentParty = parties.find { it.party.id == selectedPartyId }?.party?.name ?: "Select Client / Party"
                    OutlinedTextField(
                        value = currentParty,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Party / Client *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = partyDropdownExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = partyDropdownExpanded,
                        onDismissRequest = { partyDropdownExpanded = false }
                    ) {
                        parties.forEach { p ->
                            DropdownMenuItem(
                                text = { Text(p.party.name) },
                                onClick = {
                                    selectedPartyId = p.party.id
                                    partyDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Site Address & Landmark *") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = contactPerson,
                        onValueChange = { contactPerson = it },
                        label = { Text("Site Contact Person") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = contactNumber,
                        onValueChange = { contactNumber = it },
                        label = { Text("Contact Mobile") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Text(
                    text = "Contract Type",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SlateNavy900
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ContractType.values()) { type ->
                        FilterChip(
                            selected = contractType == type,
                            onClick = { contractType = type },
                            label = { Text(type.displayName) }
                        )
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = contractValueStr,
                    onValueChange = { contractValueStr = it },
                    label = { Text("Estimated Contract Value (₹) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("contract_value_input")
                )
            }

            item {
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Work Scope / Special Instructions") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        val valDouble = contractValueStr.toDoubleOrNull() ?: 0.0
                        if (name.isNotBlank() && address.isNotBlank()) {
                            viewModel.addSite(
                                name = name,
                                code = code,
                                partyId = selectedPartyId,
                                address = address,
                                mapsUrl = mapsUrl,
                                contactPerson = contactPerson,
                                contactNumber = contactNumber,
                                contractType = contractType,
                                contractValue = valDouble,
                                notes = notes
                            )
                        } else {
                            viewModel.showFeedback("Please fill site name and address")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("save_site_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue600, contentColor = Color.White)
                ) {
                    Text("Save & Create Site", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
