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
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LabourListScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val laboursWithBalances by viewModel.labourWithBalances.collectAsState()
    val language by viewModel.language.collectAsState()
    val isHindi = language == "hi"

    var selectedSkill by remember { mutableStateOf<LabourSkill?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val filtered = remember(laboursWithBalances, selectedSkill, searchQuery) {
        laboursWithBalances.filter { item ->
            val matchesSkill = selectedSkill == null || item.labour.skill == selectedSkill
            val matchesSearch = searchQuery.isBlank() ||
                    item.labour.name.contains(searchQuery, ignoreCase = true) ||
                    item.labour.mobile.contains(searchQuery) ||
                    item.labour.labourCode.contains(searchQuery, ignoreCase = true)
            matchesSkill && matchesSearch
        }
    }

    val totalPayable = laboursWithBalances.sumOf { it.currentBalance }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.navigateTo(ScreenDestination.AddLabour) },
                containerColor = RoyalBlue600,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("add_labour_fab")
            ) {
                Icon(Icons.Default.PersonAdd, contentDescription = "Add Labour")
            }
        },
        containerColor = SleekBg,
        modifier = modifier
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .testTag("labour_list_screen"),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isHindi) "कारीगर व लेबर मास्टर (Labour Master)" else "Labour & Artisans Master",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Slate900
                    )
                    Text(
                        text = "${laboursWithBalances.size} Total Registered Labourers & Masons",
                        fontSize = 12.sp,
                        color = Slate500
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // Outstanding Payable Banner
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = androidx.compose.foundation.BorderStroke(1.dp, SleekBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (isHindi) "कुल लेबर बाकी (Total Wage Balance Owed)" else "Total Wage Balance Owed",
                                    fontSize = 11.sp,
                                    color = Slate500
                                )
                                Text(
                                    text = Formatters.formatCurrency(totalPayable),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RoseRed600
                                )
                            }
                            FilledTonalButton(
                                onClick = {
                                    val firstSite = 1L
                                    viewModel.navigateTo(ScreenDestination.SiteAttendance(firstSite))
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = RoyalBlue600,
                                    contentColor = Color.White
                                )
                            ) {
                                Text("Mark Attendance", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Search box
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Search mason name, skill or mobile...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Skill Filter Chips
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedSkill == null,
                                onClick = { selectedSkill = null },
                                label = { Text("All (${laboursWithBalances.size})") }
                            )
                        }
                        items(LabourSkill.values()) { skill ->
                            val count = laboursWithBalances.count { it.labour.skill == skill }
                            FilterChip(
                                selected = selectedSkill == skill,
                                onClick = { selectedSkill = skill },
                                label = { Text("${skill.displayName} ($count)") }
                            )
                        }
                    }
                }
            }

            items(filtered) { item ->
                LabourCard(
                    labourWithBalance = item,
                    isHindi = isHindi,
                    onClick = { viewModel.navigateTo(ScreenDestination.LabourDetail(item.labour.id)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
fun LabourCard(
    labourWithBalance: com.example.data.repository.LabourWithBalance,
    isHindi: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val labour = labourWithBalance.labour
    Card(
        modifier = modifier
            .testTag("labour_card_${labour.id}")
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(SlateNavy100),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = labour.name.take(2).uppercase(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = SlateNavy900
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = labour.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = SlateNavy900
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    StatusBadge(
                        text = labour.skill.displayName,
                        colorHex = 0xFF0284C7
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${labour.mobile} • Rate: ₹${Math.round(labour.defaultDailyRate)}/day",
                    fontSize = 11.sp,
                    color = SlateNavy700
                )
                if (labourWithBalance.todayAttendance != null) {
                    Text(
                        text = "Today: ${labourWithBalance.todayAttendance.status.displayName}",
                        fontSize = 11.sp,
                        color = EmeraldGreen600,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (isHindi) "देना बाकी" else "Balance Owed",
                    fontSize = 10.sp,
                    color = Color.Gray
                )
                Text(
                    text = Formatters.formatCurrency(labourWithBalance.currentBalance),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = if (labourWithBalance.currentBalance > 0) RoseRed600 else EmeraldGreen600
                )
            }
        }
    }
}

/**
 * Site Attendance Marking Screen - Fast Mobile-first daily attendance entry
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SiteAttendanceScreen(
    siteId: Long,
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val sitesWithStats by viewModel.sitesWithStats.collectAsState()
    val allLabours by viewModel.labourWithBalances.collectAsState()
    val attendances by viewModel.repository.getAttendanceForSiteAndDate(siteId, viewModel.todayTimestamp).collectAsState(initial = emptyList())
    val language by viewModel.language.collectAsState()
    val isHindi = language == "hi"

    var currentSiteId by remember { mutableStateOf(siteId) }
    val currentSite = sitesWithStats.find { it.site.id == currentSiteId }?.site

    val totalWageCost = attendances.sumOf { it.totalPayable }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Mark Daily Attendance", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Slate900)
                        Text(currentSite?.name ?: "Select Site", fontSize = 11.sp, color = Slate500)
                    }
                },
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
                .testTag("attendance_marking_screen"),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            // Site Switcher Strip
            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Select Construction Site",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SlateNavy900
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(sitesWithStats) { s ->
                            FilterChip(
                                selected = currentSiteId == s.site.id,
                                onClick = { currentSiteId = s.site.id },
                                label = { Text(s.site.name) }
                            )
                        }
                    }
                }
            }

            // Summary Bar & Bulk Actions
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = "Marked on Site", fontSize = 11.sp, color = Color.Gray)
                                Text(
                                    text = "${attendances.size} Labourers",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SlateNavy900
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(text = "Total Daily Wage Cost", fontSize = 11.sp, color = Color.Gray)
                                Text(
                                    text = Formatters.formatCurrency(totalWageCost),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldGreen600
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Divider()
                        Spacer(modifier = Modifier.height(8.dp))

                        // Bulk Action Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilledTonalButton(
                                onClick = {
                                    val unselected = allLabours.take(8).map { it.labour.id }
                                    viewModel.markBulkAttendance(currentSiteId, unselected, AttendanceStatus.FULL_DAY)
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(containerColor = EmeraldGreen100, contentColor = EmeraldGreen600)
                            ) {
                                Text("Mark 8 Full Day", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            FilledTonalButton(
                                onClick = {
                                    val unselected = allLabours.take(5).map { it.labour.id }
                                    viewModel.markBulkAttendance(currentSiteId, unselected, AttendanceStatus.HALF_DAY)
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(containerColor = AmberGold100, contentColor = AmberGold600)
                            ) {
                                Text("Mark Half Day", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
                SectionHeader(
                    title = "Labour Roster (${allLabours.size})",
                    subtitle = "Tap status (P, H, A, OT) to mark attendance"
                )
            }

            items(allLabours) { labourItem ->
                val att = attendances.find { it.labourId == labourItem.labour.id }
                AttendanceRow(
                    labour = labourItem.labour,
                    attendance = att,
                    onStatusSelect = { status ->
                        viewModel.markAttendance(
                            labourId = labourItem.labour.id,
                            siteId = currentSiteId,
                            status = status
                        )
                    },
                    onOvertimeChange = { otHours ->
                        viewModel.markAttendance(
                            labourId = labourItem.labour.id,
                            siteId = currentSiteId,
                            status = att?.status ?: AttendanceStatus.FULL_DAY,
                            overtimeHours = otHours
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
fun AttendanceRow(
    labour: Labour,
    attendance: LabourAttendance?,
    onStatusSelect: (AttendanceStatus) -> Unit,
    onOvertimeChange: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentStatus = attendance?.status ?: AttendanceStatus.ABSENT
    var showOtDialog by remember { mutableStateOf(false) }

    Card(
        modifier = modifier.testTag("attendance_row_${labour.id}"),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (attendance != null && currentStatus != AttendanceStatus.ABSENT) Color.White else Color(0xFFF9FAFB)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = labour.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = SlateNavy900
                    )
                    Text(
                        text = "${labour.skill.displayName} • Rate: ₹${Math.round(labour.defaultDailyRate)}/day",
                        fontSize = 11.sp,
                        color = SlateNavy700
                    )
                }

                if (attendance != null && attendance.totalPayable > 0) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = Formatters.formatCurrency(attendance.totalPayable),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = EmeraldGreen600
                        )
                        if (attendance.overtimeHours > 0) {
                            Text(
                                text = "+${attendance.overtimeHours}h OT",
                                fontSize = 10.sp,
                                color = AmberGold600
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Attendance Status Selector Buttons (P, H, A, OT)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Full Day (P)
                StatusSelectButton(
                    label = "P (Full)",
                    isSelected = currentStatus == AttendanceStatus.FULL_DAY,
                    selectedColor = EmeraldGreen600,
                    onClick = { onStatusSelect(AttendanceStatus.FULL_DAY) },
                    modifier = Modifier.weight(1f)
                )

                // Half Day (H)
                StatusSelectButton(
                    label = "H (Half)",
                    isSelected = currentStatus == AttendanceStatus.HALF_DAY,
                    selectedColor = AmberGold600,
                    onClick = { onStatusSelect(AttendanceStatus.HALF_DAY) },
                    modifier = Modifier.weight(1f)
                )

                // Overtime Dialog trigger
                StatusSelectButton(
                    label = if (attendance?.overtimeHours ?: 0.0 > 0) "${attendance?.overtimeHours}h OT" else "+ OT",
                    isSelected = (attendance?.overtimeHours ?: 0.0) > 0,
                    selectedColor = Color(0xFF0284C7),
                    onClick = { showOtDialog = true },
                    modifier = Modifier.weight(1f)
                )

                // Absent (A)
                StatusSelectButton(
                    label = "A (Absent)",
                    isSelected = currentStatus == AttendanceStatus.ABSENT,
                    selectedColor = RoseRed600,
                    onClick = { onStatusSelect(AttendanceStatus.ABSENT) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (showOtDialog) {
        var otHoursStr by remember { mutableStateOf(attendance?.overtimeHours?.toString() ?: "2.0") }
        AlertDialog(
            onDismissRequest = { showOtDialog = false },
            title = { Text("Record Overtime (OT)") },
            text = {
                Column {
                    Text(
                        text = "Labour: ${labour.name} (OT Rate: ₹${labour.overtimeRatePerHour}/hr)",
                        fontSize = 12.sp,
                        color = SlateNavy700
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = otHoursStr,
                        onValueChange = { otHoursStr = it },
                        label = { Text("Overtime Hours") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val hours = otHoursStr.toDoubleOrNull() ?: 0.0
                        onOvertimeChange(hours)
                        showOtDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue600, contentColor = Color.White)
                ) {
                    Text("Save OT")
                }
            },
            dismissButton = {
                TextButton(onClick = { showOtDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun StatusSelectButton(
    label: String,
    isSelected: Boolean,
    selectedColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(34.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(8.dp),
        color = if (isSelected) selectedColor else SlateNavy100,
        contentColor = if (isSelected) Color.White else SlateNavy900
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

/**
 * Labour Detail Screen with Financial Ledger & Payment/Advance Dialogs
 */
@Composable
fun LabourDetailScreen(
    labourId: Long,
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val labours by viewModel.labourWithBalances.collectAsState()
    val item = labours.find { it.labour.id == labourId }
    val transactions by viewModel.repository.getLabourTransactions(labourId).collectAsState(initial = emptyList())
    val attendanceHistory by viewModel.repository.getAttendanceForLabour(labourId).collectAsState(initial = emptyList())

    var showPaymentDialog by remember { mutableStateOf(false) }
    var isAdvanceDialog by remember { mutableStateOf(false) }

    if (item == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val labour = item.labour

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("labour_detail_screen"),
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
                            text = labour.skill.displayName,
                            colorHex = 0xFF3B82F6
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = labour.name,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${labour.labourCode} • Mobile: ${labour.mobile}",
                        color = RoyalBlue100,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "Daily Rate: ₹${Math.round(labour.defaultDailyRate)} • OT: ₹${Math.round(labour.overtimeRatePerHour)}/hr",
                        color = RoyalBlue100.copy(alpha = 0.9f),
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Outstanding Ledger Balance
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.15f))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "Current Balance Owed", color = Color.Gray, fontSize = 11.sp)
                            Text(
                                text = Formatters.formatCurrency(item.currentBalance),
                                color = if (item.currentBalance > 0) RoseRed600 else EmeraldGreen600,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(
                                onClick = {
                                    isAdvanceDialog = true
                                    showPaymentDialog = true
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AmberGold600),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("+ Advance", fontSize = 11.sp)
                            }

                            Button(
                                onClick = {
                                    isAdvanceDialog = false
                                    showPaymentDialog = true
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen600),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("Pay Wage", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        // Financial Ledger Entries
        item {
            SectionHeader(
                title = "Labour Khata / Ledger",
                subtitle = "Complete record of daily wages earned vs advances & payments made"
            )
        }

        if (transactions.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = SlateNavy50)
                ) {
                    Text(
                        text = "No payment or wage transactions logged yet.",
                        modifier = Modifier.padding(16.dp),
                        fontSize = 12.sp,
                        color = SlateNavy700
                    )
                }
            }
        } else {
            items(transactions) { tx ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${tx.type} • ${Formatters.formatDate(tx.date)}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = SlateNavy900
                            )
                            Text(
                                text = tx.notes.ifBlank { "Recorded by accountant" },
                                fontSize = 11.sp,
                                color = SlateNavy700
                            )
                            if (tx.paymentMode != null) {
                                Text(
                                    text = "Mode: ${tx.paymentMode.displayName} ${tx.referenceNo}",
                                    fontSize = 10.sp,
                                    color = Color.Gray
                                )
                            }
                        }

                        Text(
                            text = (if (tx.isPayableToLabour) "+" else "-") + Formatters.formatCurrency(tx.amount),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (tx.isPayableToLabour) EmeraldGreen600 else RoseRed600
                        )
                    }
                }
            }
        }
    }

    if (showPaymentDialog) {
        var amountStr by remember { mutableStateOf("") }
        var paymentMode by remember { mutableStateOf(PaymentMode.CASH) }
        var notes by remember { mutableStateOf(if (isAdvanceDialog) "Advance for family expense" else "Weekly wage payment") }
        var refNo by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showPaymentDialog = false },
            title = { Text(if (isAdvanceDialog) "Give Labour Advance" else "Make Labour Wage Payment") },
            text = {
                Column {
                    Text(
                        text = "Labour: ${labour.name} (Balance Owed: ${Formatters.formatCurrency(item.currentBalance)})",
                        fontSize = 12.sp,
                        color = SlateNavy700
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { amountStr = it },
                        label = { Text("Amount (₹) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Payment Mode", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(PaymentMode.values()) { mode ->
                            FilterChip(
                                selected = paymentMode == mode,
                                onClick = { paymentMode = mode },
                                label = { Text(mode.displayName) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notes / Purpose") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amount = amountStr.toDoubleOrNull() ?: 0.0
                        if (amount > 0) {
                            viewModel.addLabourAdvanceOrPayment(
                                labourId = labourId,
                                siteId = null,
                                amount = amount,
                                isAdvance = isAdvanceDialog,
                                paymentMode = paymentMode,
                                referenceNo = refNo,
                                notes = notes
                            )
                            showPaymentDialog = false
                        } else {
                            viewModel.showFeedback("Please enter valid amount")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue600, contentColor = Color.White)
                ) {
                    Text("Confirm Transaction")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPaymentDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

/**
 * Add Labour Screen
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddLabourScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var skill by remember { mutableStateOf(LabourSkill.MARBLE_MASON) }
    var dailyRateStr by remember { mutableStateOf("950") }
    var otRateStr by remember { mutableStateOf("120") }
    var notes by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add New Labourer / Artisan", fontWeight = FontWeight.Bold, color = Slate900) },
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Labour Name *") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                OutlinedTextField(
                    value = mobile,
                    onValueChange = { mobile = it },
                    label = { Text("Mobile Number *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Text(text = "Skill Category *", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(LabourSkill.values()) { s ->
                        FilterChip(
                            selected = skill == s,
                            onClick = {
                                skill = s
                                dailyRateStr = when (s) {
                                    LabourSkill.MARBLE_MASON -> "1100"
                                    LabourSkill.TILE_MASON -> "950"
                                    LabourSkill.GRANITE_FITTER -> "1000"
                                    LabourSkill.POLISHER -> "900"
                                    LabourSkill.CUTTER -> "850"
                                    LabourSkill.HELPER -> "550"
                                    LabourSkill.SUPERVISOR -> "1300"
                                    LabourSkill.OTHER -> "700"
                                }
                            },
                            label = { Text(s.displayName) }
                        )
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dailyRateStr,
                        onValueChange = { dailyRateStr = it },
                        label = { Text("Daily Wage Rate (₹) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = otRateStr,
                        onValueChange = { otRateStr = it },
                        label = { Text("Overtime Rate (₹/hr)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Home Address / Colony") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes / Specialization") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        val rate = dailyRateStr.toDoubleOrNull() ?: 900.0
                        val otRate = otRateStr.toDoubleOrNull() ?: 100.0
                        if (name.isNotBlank() && mobile.isNotBlank()) {
                            coroutineScope.launch {
                                val labour = Labour(
                                    labourCode = "LBR-${(10..99).random()}",
                                    name = name,
                                    mobile = mobile,
                                    address = address,
                                    skill = skill,
                                    joiningDate = System.currentTimeMillis(),
                                    defaultDailyRate = rate,
                                    halfDayRate = rate / 2.0,
                                    overtimeRatePerHour = otRate,
                                    notes = notes
                                )
                                viewModel.repository.insertLabour(labour)
                                viewModel.showFeedback("Labour '$name' added successfully")
                                viewModel.navigateBack()
                            }
                        } else {
                            viewModel.showFeedback("Please fill name and mobile number")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue600, contentColor = Color.White)
                ) {
                    Text("Save Labour Profile", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
