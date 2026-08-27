package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.ui.platform.LocalContext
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
fun PartiesListScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val partiesWithBalances by viewModel.partiesWithBalances.collectAsState()
    val language by viewModel.language.collectAsState()
    val isHindi = language == "hi"

    var searchQuery by remember { mutableStateOf("") }
    val filtered = remember(partiesWithBalances, searchQuery) {
        partiesWithBalances.filter { item ->
            searchQuery.isBlank() ||
                    item.party.name.contains(searchQuery, ignoreCase = true) ||
                    item.party.contactPerson.contains(searchQuery, ignoreCase = true) ||
                    item.party.mobile.contains(searchQuery)
        }
    }

    val totalReceivable = partiesWithBalances.sumOf { it.outstandingBalance }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.navigateTo(ScreenDestination.AddParty) },
                containerColor = RoyalBlue600,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("add_party_fab")
            ) {
                Icon(Icons.Default.PersonAdd, contentDescription = "Add Party")
            }
        },
        containerColor = SleekBg,
        modifier = modifier
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .testTag("parties_list_screen"),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isHindi) "पार्टी व ग्राहक खाता (Party Ledgers)" else "Client & Party Master",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Slate900
                    )
                    Text(
                        text = "${partiesWithBalances.size} Total Registered Clients & Builders",
                        fontSize = 12.sp,
                        color = Slate500
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Outstanding Receivable Card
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
                                    text = if (isHindi) "कुल पार्टी से लेना (Total Receivable)" else "Total Party Receivable",
                                    fontSize = 11.sp,
                                    color = Slate500
                                )
                                Text(
                                    text = Formatters.formatCurrency(totalReceivable),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldGreen600
                                )
                            }
                            Text(
                                text = "From ${partiesWithBalances.count { it.outstandingBalance > 0 }} parties",
                                fontSize = 11.sp,
                                color = SlateNavy700
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Search input
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Search builder name, contact or mobile...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            items(filtered) { item ->
                PartyCard(
                    partyWithBalance = item,
                    isHindi = isHindi,
                    onClick = { viewModel.navigateTo(ScreenDestination.PartyDetail(item.party.id)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
fun PartyCard(
    partyWithBalance: com.example.data.repository.PartyWithBalance,
    isHindi: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val party = partyWithBalance.party
    Card(
        modifier = modifier
            .testTag("party_card_${party.id}")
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
                    .background(AmberGold100),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = party.name.take(2).uppercase(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = AmberGold600
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = party.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = SlateNavy900
                )
                Text(
                    text = "${party.contactPerson} • ${party.mobile}",
                    fontSize = 11.sp,
                    color = SlateNavy700
                )
                if (party.gstNumber.isNotBlank()) {
                    Text(
                        text = "GST: ${party.gstNumber}",
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (isHindi) "लेना बाकी" else "Receivable",
                    fontSize = 10.sp,
                    color = Color.Gray
                )
                Text(
                    text = Formatters.formatCurrency(partyWithBalance.outstandingBalance),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = if (partyWithBalance.outstandingBalance > 0) EmeraldGreen600 else SlateNavy900
                )
            }
        }
    }
}

/**
 * Party Detail Screen with Party Ledger & Payment Receipt dialog
 */
@Composable
fun PartyDetailScreen(
    partyId: Long,
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val parties by viewModel.partiesWithBalances.collectAsState()
    val partyItem = parties.find { it.party.id == partyId }
    val transactions by viewModel.repository.getPartyTransactions(partyId).collectAsState(initial = emptyList())
    val context = LocalContext.current

    var showReceiveDialog by remember { mutableStateOf(false) }

    if (partyItem == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val party = partyItem.party

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("party_detail_screen"),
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
                        IconButton(
                            onClick = {
                                val statement = "Statement for ${party.name}:\nOutstanding Receivable: ${Formatters.formatCurrency(partyItem.outstandingBalance)}\nContact: Shree Ganesh Tiles"
                                val sendIntent: Intent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_TEXT, statement)
                                    type = "text/plain"
                                }
                                val shareIntent = Intent.createChooser(sendIntent, "Share Ledger Statement")
                                context.startActivity(shareIntent)
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Share", tint = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = party.name,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Contact: ${party.contactPerson} (${party.mobile})",
                        color = RoyalBlue100,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "Address: ${party.address}",
                        color = RoyalBlue100.copy(alpha = 0.85f),
                        fontSize = 11.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Outstanding Balance Strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(SlateNavy800)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "Total Receivable Balance", color = Color.Gray, fontSize = 11.sp)
                            Text(
                                text = Formatters.formatCurrency(partyItem.outstandingBalance),
                                color = AmberGold500,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Button(
                            onClick = { showReceiveDialog = true },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen600)
                        ) {
                            Text("+ Receive Payment", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Ledger Transactions
        item {
            SectionHeader(
                title = "Party Ledger / Account Statement",
                subtitle = "Invoices, Running Bills and Bank/UPI receipts"
            )
        }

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
                            text = tx.notes.ifBlank { "Recorded in ledger" },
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
                        text = (if (tx.isCredit) "-" else "+") + Formatters.formatCurrency(tx.amount),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (tx.isCredit) EmeraldGreen600 else SlateNavy900
                    )
                }
            }
        }
    }

    if (showReceiveDialog) {
        var amountStr by remember { mutableStateOf("") }
        var paymentMode by remember { mutableStateOf(PaymentMode.BANK_TRANSFER) }
        var refNo by remember { mutableStateOf("NEFT/UPI-") }
        var notes by remember { mutableStateOf("Running bill payment received") }

        AlertDialog(
            onDismissRequest = { showReceiveDialog = false },
            title = { Text("Receive Client Payment") },
            text = {
                Column {
                    Text(
                        text = "Client: ${party.name} (Receivable: ${Formatters.formatCurrency(partyItem.outstandingBalance)})",
                        fontSize = 12.sp,
                        color = SlateNavy700
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { amountStr = it },
                        label = { Text("Amount Received (₹) *") },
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
                        value = refNo,
                        onValueChange = { refNo = it },
                        label = { Text("UTR / Cheque / Ref Number") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Receipt Notes") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amount = amountStr.toDoubleOrNull() ?: 0.0
                        if (amount > 0) {
                            viewModel.addPartyPaymentReceipt(
                                partyId = partyId,
                                siteId = null,
                                amount = amount,
                                paymentMode = paymentMode,
                                referenceNo = refNo,
                                notes = notes
                            )
                            showReceiveDialog = false
                        } else {
                            viewModel.showFeedback("Please enter valid amount")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue600, contentColor = Color.White)
                ) {
                    Text("Save Payment Receipt")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReceiveDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

/**
 * Add Party Screen
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPartyScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    var name by remember { mutableStateOf("") }
    var contactPerson by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var billingAddress by remember { mutableStateOf("") }
    var gstNo by remember { mutableStateOf("") }
    var panNo by remember { mutableStateOf("") }
    var openingBalStr by remember { mutableStateOf("0") }
    var notes by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Client / Party Master", fontWeight = FontWeight.Bold, color = Slate900) },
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
                    label = { Text("Company / Party Name *") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = contactPerson,
                        onValueChange = { contactPerson = it },
                        label = { Text("Contact Person") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = mobile,
                        onValueChange = { mobile = it },
                        label = { Text("Mobile *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = billingAddress,
                    onValueChange = { billingAddress = it },
                    label = { Text("Billing Address") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = gstNo,
                        onValueChange = { gstNo = it },
                        label = { Text("GSTIN") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = panNo,
                        onValueChange = { panNo = it },
                        label = { Text("PAN Number") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = openingBalStr,
                    onValueChange = { openingBalStr = it },
                    label = { Text("Opening Balance Receivable (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes / Terms") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        val openingBal = openingBalStr.toDoubleOrNull() ?: 0.0
                        if (name.isNotBlank() && mobile.isNotBlank()) {
                            coroutineScope.launch {
                                val party = Party(
                                    name = name,
                                    contactPerson = contactPerson,
                                    mobile = mobile,
                                    address = billingAddress,
                                    gstNumber = gstNo,
                                    panNumber = panNo,
                                    openingBalance = openingBal,
                                    notes = notes
                                )
                                val id = viewModel.repository.insertParty(party)
                                if (openingBal > 0) {
                                    viewModel.repository.insertPartyTransaction(
                                        PartyTransaction(
                                            partyId = id,
                                            siteId = null,
                                            date = System.currentTimeMillis(),
                                            type = "OPENING",
                                            amount = openingBal,
                                            isCredit = false,
                                            notes = "Opening balance"
                                        )
                                    )
                                }
                                viewModel.showFeedback("Party '$name' added")
                                viewModel.navigateBack()
                            }
                        } else {
                            viewModel.showFeedback("Please enter party name and mobile")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue600, contentColor = Color.White)
                ) {
                    Text("Save Client / Party", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * Expenses List Screen with Voiding support
 */
@Composable
fun ExpensesListScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val expenses by viewModel.expenses.collectAsState()
    val sites by viewModel.sitesWithStats.collectAsState()

    var showVoidDialog by remember { mutableStateOf<Expense?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.navigateTo(ScreenDestination.AddExpense()) },
                containerColor = RoyalBlue600,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("add_expense_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Expense")
            }
        },
        containerColor = SleekBg,
        modifier = modifier
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .testTag("expenses_list_screen"),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Site & Business Expenses",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Slate900
                    )
                    Text(
                        text = "Tea, Transport, Blades, Spacers, Petrol & Maintenance",
                        fontSize = 12.sp,
                        color = Slate500
                    )
                }
            }

            items(expenses) { exp ->
                val siteName = sites.find { it.site.id == exp.siteId }?.site?.name ?: "General Workshop"
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (exp.isVoided) Color(0xFFF3F4F6) else Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                StatusBadge(text = exp.category, colorHex = 0xFFD97706)
                                Spacer(modifier = Modifier.width(6.dp))
                                if (exp.isVoided) {
                                    StatusBadge(text = "VOIDED", colorHex = 0xFFDC2626)
                                }
                            }
                            Text(
                                text = Formatters.formatCurrency(exp.amount),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = if (exp.isVoided) Color.Gray else RoseRed600
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = exp.description,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SlateNavy900
                        )
                        Text(
                            text = "Site: $siteName • Mode: ${exp.paymentMode.displayName} • By: ${exp.enteredByUserName}",
                            fontSize = 11.sp,
                            color = SlateNavy700
                        )
                        if (!exp.isVoided) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                TextButton(
                                    onClick = { showVoidDialog = exp },
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text("Void Expense", fontSize = 11.sp, color = RoseRed600)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showVoidDialog != null) {
        val exp = showVoidDialog!!
        var voidReason by remember { mutableStateOf("Duplicate entry entered by mistake") }
        AlertDialog(
            onDismissRequest = { showVoidDialog = null },
            title = { Text("Void Expense (Audit Log)") },
            text = {
                Column {
                    Text(text = "Voiding reverses the expense from site costing with audit trail.", fontSize = 12.sp, color = SlateNavy700)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = voidReason,
                        onValueChange = { voidReason = it },
                        label = { Text("Reason for Voiding *") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.voidExpense(exp, voidReason)
                        showVoidDialog = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseRed600)
                ) {
                    Text("Confirm Void")
                }
            },
            dismissButton = {
                TextButton(onClick = { showVoidDialog = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

/**
 * Add Expense Screen
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseScreen(
    preselectedSiteId: Long?,
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val sites by viewModel.sitesWithStats.collectAsState()
    var category by remember { mutableStateOf("Consumables (Blades/Spacers)") }
    var amountStr by remember { mutableStateOf("") }
    var selectedSiteId by remember { mutableStateOf<Long?>(preselectedSiteId ?: sites.firstOrNull()?.site?.id) }
    var paymentMode by remember { mutableStateOf(PaymentMode.CASH) }
    var description by remember { mutableStateOf("") }
    var billNo by remember { mutableStateOf("") }

    val categories = listOf("Consumables (Blades/Spacers)", "Food & Tea", "Transport & Tempo", "Tool Repair", "Petrol / Fuel", "Loading / Unloading", "Safety & Gear", "Other")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Record Expense", fontWeight = FontWeight.Bold, color = Slate900) },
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
                Text(text = "Expense Category", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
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
                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = { Text("Amount (₹) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Text(text = "Linked Site", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(
                            selected = selectedSiteId == null,
                            onClick = { selectedSiteId = null },
                            label = { Text("General Workshop") }
                        )
                    }
                    items(sites) { s ->
                        FilterChip(
                            selected = selectedSiteId == s.site.id,
                            onClick = { selectedSiteId = s.site.id },
                            label = { Text(s.site.name) }
                        )
                    }
                }
            }

            item {
                Text(text = "Payment Mode", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(PaymentMode.values()) { mode ->
                        FilterChip(
                            selected = paymentMode == mode,
                            onClick = { paymentMode = mode },
                            label = { Text(mode.displayName) }
                        )
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description / Items Purchased *") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                OutlinedTextField(
                    value = billNo,
                    onValueChange = { billNo = it },
                    label = { Text("Bill / Voucher Number") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        val amount = amountStr.toDoubleOrNull() ?: 0.0
                        if (amount > 0 && description.isNotBlank()) {
                            viewModel.addExpense(
                                category = category,
                                amount = amount,
                                siteId = selectedSiteId,
                                labourId = null,
                                toolId = null,
                                paymentMode = paymentMode,
                                description = description,
                                billNo = billNo
                            )
                        } else {
                            viewModel.showFeedback("Please enter amount and description")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue600, contentColor = Color.White)
                ) {
                    Text("Save Expense", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
