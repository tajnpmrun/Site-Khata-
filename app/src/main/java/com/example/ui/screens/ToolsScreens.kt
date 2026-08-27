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
fun ToolsListScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val tools by viewModel.tools.collectAsState()
    val toolMovements by viewModel.toolMovements.collectAsState()
    val language by viewModel.language.collectAsState()
    val isHindi = language == "hi"

    var selectedStatus by remember { mutableStateOf<ToolStatus?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredTools = remember(tools, selectedStatus, searchQuery) {
        tools.filter { item ->
            val matchesStatus = selectedStatus == null || item.status == selectedStatus
            val matchesSearch = searchQuery.isBlank() ||
                    item.name.contains(searchQuery, ignoreCase = true) ||
                    item.toolCode.contains(searchQuery, ignoreCase = true) ||
                    item.category.contains(searchQuery, ignoreCase = true) ||
                    item.currentSiteName.contains(searchQuery, ignoreCase = true)
            matchesStatus && matchesSearch
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.navigateTo(ScreenDestination.AddTool) },
                containerColor = RoyalBlue600,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("add_tool_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Tool")
            }
        },
        containerColor = SleekBg,
        modifier = modifier
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .testTag("tools_list_screen"),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isHindi) "औजार व मशीनरी (Tools & Machinery)" else "Tools & Machinery Inventory",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Slate900
                    )
                    Text(
                        text = "${tools.size} Total Assets • Cutters, Polishers & Levels",
                        fontSize = 12.sp,
                        color = Slate500
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Quick Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.navigateTo(ScreenDestination.IssueTool()) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue600, contentColor = Color.White)
                        ) {
                            Icon(Icons.Default.Outbox, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Issue Tool to Site", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }

                        OutlinedButton(
                            onClick = { viewModel.navigateTo(ScreenDestination.ToolRepairs) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Slate700),
                            border = androidx.compose.foundation.BorderStroke(1.dp, SleekBorderMedium)
                        ) {
                            Icon(Icons.Default.Handyman, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Repairs & Service", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Search input
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Search tool name, code, brand or site...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Filter Chips
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedStatus == null,
                                onClick = { selectedStatus = null },
                                label = { Text("All (${tools.size})") }
                            )
                        }
                        items(ToolStatus.values()) { status ->
                            val count = tools.count { it.status == status }
                            FilterChip(
                                selected = selectedStatus == status,
                                onClick = { selectedStatus = status },
                                label = { Text("${status.displayName} ($count)") }
                            )
                        }
                    }
                }
            }

            items(filteredTools) { tool ->
                val activeMovement = toolMovements.find { it.toolId == tool.id && !it.isReturned }
                ToolCard(
                    tool = tool,
                    activeMovement = activeMovement,
                    onIssueClick = { viewModel.navigateTo(ScreenDestination.IssueTool(tool.id)) },
                    onReturnClick = {
                        if (activeMovement != null) {
                            viewModel.navigateTo(ScreenDestination.ReturnTool(activeMovement.id))
                        }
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
fun ToolCard(
    tool: Tool,
    activeMovement: ToolMovement?,
    onIssueClick: () -> Unit,
    onReturnClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.testTag("tool_card_${tool.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                when (tool.status) {
                                    ToolStatus.AVAILABLE -> EmeraldGreen100
                                    ToolStatus.ISSUED -> Color(0xFFE0F2FE)
                                    ToolStatus.UNDER_REPAIR -> AmberGold100
                                    ToolStatus.DAMAGED, ToolStatus.LOST -> RoseRed100
                                    ToolStatus.SCRAP -> SlateNavy100
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Construction,
                            contentDescription = null,
                            tint = when (tool.status) {
                                ToolStatus.AVAILABLE -> EmeraldGreen600
                                ToolStatus.ISSUED -> Color(0xFF0284C7)
                                ToolStatus.UNDER_REPAIR -> AmberGold600
                                ToolStatus.DAMAGED, ToolStatus.LOST -> RoseRed600
                                ToolStatus.SCRAP -> SlateNavy700
                            },
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = tool.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = SlateNavy900
                        )
                        Text(
                            text = "${tool.toolCode} • ${tool.brand} ${tool.model}",
                            fontSize = 11.sp,
                            color = SlateNavy700
                        )
                    }
                }
                StatusBadge(text = tool.status.displayName, colorHex = tool.status.colorHex)
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Location & Holder info
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(SlateNavy50)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Location / Site", fontSize = 10.sp, color = Color.Gray)
                    Text(
                        text = if (tool.status == ToolStatus.ISSUED) tool.currentSiteName else tool.storageLocation,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SlateNavy900
                    )
                }

                if (tool.status == ToolStatus.ISSUED && tool.currentHolderName.isNotBlank()) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = "Issued To", fontSize = 10.sp, color = Color.Gray)
                        Text(
                            text = tool.currentHolderName,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF0284C7)
                        )
                    }
                }
            }

            // Action Buttons
            if (tool.status == ToolStatus.AVAILABLE) {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onIssueClick,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue600, contentColor = Color.White),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    Text("Issue to Site", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            } else if (tool.status == ToolStatus.ISSUED) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onReturnClick,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldGreen600),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    Text("Return to Store / Main Warehouse", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * Issue Tool to Site Screen
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IssueToolScreen(
    preselectedToolId: Long?,
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val tools by viewModel.tools.collectAsState()
    val availableTools = tools.filter { it.status == ToolStatus.AVAILABLE || it.id == preselectedToolId }
    val sites by viewModel.sitesWithStats.collectAsState()
    val labours by viewModel.labourWithBalances.collectAsState()

    var selectedToolId by remember { mutableStateOf(preselectedToolId ?: availableTools.firstOrNull()?.id ?: 1L) }
    var selectedSiteId by remember { mutableStateOf(sites.firstOrNull()?.site?.id ?: 1L) }
    var issuedToPerson by remember { mutableStateOf(labours.firstOrNull()?.labour?.name ?: "Mukesh Sharma (Supervisor)") }
    var expectedDaysStr by remember { mutableStateOf("15") }
    var condition by remember { mutableStateOf("Good Working Condition") }
    var remarks by remember { mutableStateOf("") }

    var toolDropdownExpanded by remember { mutableStateOf(false) }
    var siteDropdownExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Issue Tool to Site", fontWeight = FontWeight.Bold, color = Slate900) },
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
            // Tool selection
            item {
                ExposedDropdownMenuBox(
                    expanded = toolDropdownExpanded,
                    onExpandedChange = { toolDropdownExpanded = !toolDropdownExpanded }
                ) {
                    val currentTool = availableTools.find { it.id == selectedToolId }
                    OutlinedTextField(
                        value = if (currentTool != null) "${currentTool.toolCode} - ${currentTool.name}" else "Select Tool",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Tool / Equipment to Issue *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = toolDropdownExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = toolDropdownExpanded,
                        onDismissRequest = { toolDropdownExpanded = false }
                    ) {
                        availableTools.forEach { t ->
                            DropdownMenuItem(
                                text = { Text("${t.toolCode} - ${t.name} (${t.brand})") },
                                onClick = {
                                    selectedToolId = t.id
                                    toolDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Site selection
            item {
                ExposedDropdownMenuBox(
                    expanded = siteDropdownExpanded,
                    onExpandedChange = { siteDropdownExpanded = !siteDropdownExpanded }
                ) {
                    val currentSite = sites.find { it.site.id == selectedSiteId }?.site?.name ?: "Select Site"
                    OutlinedTextField(
                        value = currentSite,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Destination Site *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = siteDropdownExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = siteDropdownExpanded,
                        onDismissRequest = { siteDropdownExpanded = false }
                    ) {
                        sites.forEach { s ->
                            DropdownMenuItem(
                                text = { Text("${s.site.name} (${s.site.code})") },
                                onClick = {
                                    selectedSiteId = s.site.id
                                    siteDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = issuedToPerson,
                    onValueChange = { issuedToPerson = it },
                    label = { Text("Issued To (Mason / Supervisor Name) *") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                OutlinedTextField(
                    value = expectedDaysStr,
                    onValueChange = { expectedDaysStr = it },
                    label = { Text("Expected Return (Days) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                OutlinedTextField(
                    value = condition,
                    onValueChange = { condition = it },
                    label = { Text("Tool Condition at Handover") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                OutlinedTextField(
                    value = remarks,
                    onValueChange = { remarks = it },
                    label = { Text("Purpose / Work Remarks") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        val site = sites.find { it.site.id == selectedSiteId }?.site
                        val days = expectedDaysStr.toIntOrNull() ?: 15
                        if (site != null && issuedToPerson.isNotBlank()) {
                            viewModel.issueTool(
                                toolId = selectedToolId,
                                siteId = selectedSiteId,
                                siteName = site.name,
                                issuedToPerson = issuedToPerson,
                                expectedReturnDays = days,
                                condition = condition,
                                remarks = remarks
                            )
                        } else {
                            viewModel.showFeedback("Please select valid site and person")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue600, contentColor = Color.White)
                ) {
                    Text("Confirm Tool Issue", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * Return Tool to Store Screen
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReturnToolScreen(
    movementId: Long,
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val movements by viewModel.toolMovements.collectAsState()
    val tools by viewModel.tools.collectAsState()
    val movement = movements.find { it.id == movementId }
    val tool = tools.find { it.id == movement?.toolId }

    var returnCondition by remember { mutableStateOf("Good Working Condition") }
    var damageFound by remember { mutableStateOf(false) }
    var damageDescription by remember { mutableStateOf("") }
    var remarks by remember { mutableStateOf("") }

    if (movement == null || tool == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Return Tool to Warehouse", fontWeight = FontWeight.Bold, color = Slate900) },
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
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SlateNavy50)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(text = "Tool: ${tool.name} (${tool.toolCode})", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = SlateNavy900)
                        Text(text = "Returning from: ${movement.siteName}", fontSize = 12.sp, color = SlateNavy700)
                        Text(text = "Issued to: ${movement.issuedToPerson} on ${Formatters.formatDate(movement.issueDate)}", fontSize = 11.sp, color = Color.Gray)
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = returnCondition,
                    onValueChange = { returnCondition = it },
                    label = { Text("Physical Condition on Return *") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = damageFound,
                        onCheckedChange = { damageFound = it }
                    )
                    Text(
                        text = "Tool Damage / Defect Found",
                        fontWeight = FontWeight.Bold,
                        color = if (damageFound) RoseRed600 else SlateNavy900
                    )
                }
            }

            if (damageFound) {
                item {
                    OutlinedTextField(
                        value = damageDescription,
                        onValueChange = { damageDescription = it },
                        label = { Text("Damage Description (e.g. blade guard broken, bearing noise)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = remarks,
                    onValueChange = { remarks = it },
                    label = { Text("Return Remarks / Handover Notes") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        viewModel.returnTool(
                            movementId = movementId,
                            returnCondition = returnCondition,
                            damageFound = damageFound,
                            damageDescription = damageDescription,
                            remarks = remarks
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = if (damageFound) RoseRed600 else SlateNavy900)
                ) {
                    Text("Confirm Return to Warehouse", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * Tool Repairs & Service Tracking Screen
 */
@Composable
fun ToolRepairsScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val repairs by viewModel.toolRepairs.collectAsState()
    val tools by viewModel.tools.collectAsState()
    var showAddRepairDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddRepairDialog = true },
                containerColor = RoyalBlue600,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Repair")
            }
        },
        containerColor = SleekBg,
        modifier = modifier
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .testTag("tool_repairs_screen"),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { viewModel.navigateBack() }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                        Text(
                            text = "Tool Repairs & Maintenance",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = SlateNavy900
                        )
                        Spacer(modifier = Modifier.width(32.dp))
                    }
                }
            }

            items(repairs) { repair ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = repair.toolName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = SlateNavy900
                            )
                            StatusBadge(text = repair.repairStatus, colorHex = 0xFFD97706)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Complaint: ${repair.complaint}",
                            fontSize = 12.sp,
                            color = SlateNavy700
                        )
                        Text(
                            text = "Vendor: ${repair.repairVendor} • Est. Cost: ${Formatters.formatCurrency(repair.estimatedCost)}",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }
            }
        }
    }

    if (showAddRepairDialog) {
        var selectedToolId by remember { mutableStateOf(tools.firstOrNull()?.id ?: 1L) }
        var complaint by remember { mutableStateOf("") }
        var vendor by remember { mutableStateOf("Surat Power Tools Repair") }
        var estCostStr by remember { mutableStateOf("1500") }

        AlertDialog(
            onDismissRequest = { showAddRepairDialog = false },
            title = { Text("Send Tool for Repair") },
            text = {
                Column {
                    Text(text = "Select Tool", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(tools) { t ->
                            FilterChip(
                                selected = selectedToolId == t.id,
                                onClick = { selectedToolId = t.id },
                                label = { Text(t.name) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = complaint,
                        onValueChange = { complaint = it },
                        label = { Text("Defect / Problem *") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = vendor,
                        onValueChange = { vendor = it },
                        label = { Text("Repair Service Center / Vendor") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = estCostStr,
                        onValueChange = { estCostStr = it },
                        label = { Text("Estimated Repair Cost (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val tool = tools.find { it.id == selectedToolId }
                        if (tool != null && complaint.isNotBlank()) {
                            viewModel.addToolRepair(
                                toolId = tool.id,
                                toolName = tool.name,
                                complaint = complaint,
                                vendor = vendor,
                                estCost = estCostStr.toDoubleOrNull() ?: 0.0,
                                expectedDays = 5,
                                linkedSiteId = null
                            )
                            showAddRepairDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SlateNavy900)
                ) {
                    Text("Submit Repair Job")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddRepairDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

/**
 * Add Tool Screen
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddToolScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Tile Cutter") }
    var brand by remember { mutableStateOf("Bosch") }
    var modelNo by remember { mutableStateOf("") }
    var serialNo by remember { mutableStateOf("") }
    var purchasePriceStr by remember { mutableStateOf("") }

    val categories = listOf("Tile Cutter", "Marble Cutter", "Grinder", "Polishing Machine", "Laser Level", "Tile Vibrator", "Drill", "Vacuum Cups")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Tool / Machinery Asset", fontWeight = FontWeight.Bold, color = Slate900) },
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
                    label = { Text("Tool Name (e.g. 1200mm Tile Cutter Heavy) *") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Text(text = "Category", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) }
                        )
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = brand,
                        onValueChange = { brand = it },
                        label = { Text("Brand / Make") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = modelNo,
                        onValueChange = { modelNo = it },
                        label = { Text("Model Number") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = serialNo,
                        onValueChange = { serialNo = it },
                        label = { Text("Serial No / Tag") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = purchasePriceStr,
                        onValueChange = { purchasePriceStr = it },
                        label = { Text("Purchase Price (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        val cost = purchasePriceStr.toDoubleOrNull() ?: 0.0
                        if (name.isNotBlank()) {
                            coroutineScope.launch {
                                val tool = Tool(
                                    toolCode = "TL-${(100..999).random()}",
                                    name = name,
                                    category = category,
                                    brand = brand,
                                    model = modelNo,
                                    serialNumber = serialNo,
                                    purchaseDate = System.currentTimeMillis(),
                                    purchasePrice = cost,
                                    supplierName = "Tool Store Surat",
                                    status = ToolStatus.AVAILABLE,
                                    condition = "Good",
                                    storageLocation = "Main Warehouse"
                                )
                                viewModel.repository.insertTool(tool)
                                viewModel.showFeedback("Tool '$name' registered")
                                viewModel.navigateBack()
                            }
                        } else {
                            viewModel.showFeedback("Please enter tool name")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue600, contentColor = Color.White)
                ) {
                    Text("Register Tool Asset", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
