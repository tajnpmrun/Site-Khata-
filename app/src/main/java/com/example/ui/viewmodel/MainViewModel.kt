package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.demo.DemoDataSeeder
import com.example.data.model.*
import com.example.data.repository.*
import com.example.service.Formatters
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class ScreenDestination {
    object Dashboard : ScreenDestination()
    object SitesList : ScreenDestination()
    data class SiteDetail(val siteId: Long) : ScreenDestination()
    data class DailySiteDashboard(val siteId: Long) : ScreenDestination()
    object AddSite : ScreenDestination()
    data class EditSite(val siteId: Long) : ScreenDestination()

    object LabourList : ScreenDestination()
    data class LabourDetail(val labourId: Long) : ScreenDestination()
    data class SiteAttendance(val siteId: Long) : ScreenDestination()
    object AddLabour : ScreenDestination()

    object AccountsDashboard : ScreenDestination()
    object PartiesList : ScreenDestination()
    data class PartyDetail(val partyId: Long) : ScreenDestination()
    object AddParty : ScreenDestination()

    object ToolsList : ScreenDestination()
    data class ToolDetail(val toolId: Long) : ScreenDestination()
    data class IssueTool(val toolId: Long? = null) : ScreenDestination()
    data class ReturnTool(val movementId: Long) : ScreenDestination()
    object ToolRepairs : ScreenDestination()
    object AddTool : ScreenDestination()

    object ExpensesList : ScreenDestination()
    data class AddExpense(val preselectedSiteId: Long? = null) : ScreenDestination()

    object QuotationsList : ScreenDestination()
    data class QuotationDetail(val quotationId: Long) : ScreenDestination()
    object AddQuotation : ScreenDestination()

    object BillsList : ScreenDestination()
    data class BillDetail(val billId: Long) : ScreenDestination()
    data class AddBill(val preselectedSiteId: Long? = null) : ScreenDestination()

    object ExtraWorkList : ScreenDestination()
    data class AddExtraWork(val preselectedSiteId: Long? = null) : ScreenDestination()

    object Reports : ScreenDestination()
    object AuditLogs : ScreenDestination()
    object Settings : ScreenDestination()
    object MoreMenu : ScreenDestination()
    object GlobalSearch : ScreenDestination()
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    val repository = SiteKhataRepository(db.siteKhataDao())

    private val _currentScreen = MutableStateFlow<ScreenDestination>(ScreenDestination.Dashboard)
    val currentScreen: StateFlow<ScreenDestination> = _currentScreen.asStateFlow()

    private val _screenStack = MutableStateFlow<List<ScreenDestination>>(listOf(ScreenDestination.Dashboard))

    // Active User / Role
    private val _currentUser = MutableStateFlow(
        User(1, "Ramesh Bhai Patel", "owner", "1234", UserRole.ADMIN, "+91 98765 43210")
    )
    val currentUser: StateFlow<User> = _currentUser.asStateFlow()

    // Configurable App Name
    private val _appName = MutableStateFlow("SiteKhata")
    val appName: StateFlow<String> = _appName.asStateFlow()

    // Language: "en" or "hi"
    private val _language = MutableStateFlow("en")
    val language: StateFlow<String> = _language.asStateFlow()

    // Global Search Query
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Toast/Snackbar Feedback
    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    val todayTimestamp = Formatters.getStartOfDay()

    // Repository flows
    val dashboardSummary = repository.getDashboardSummary(todayTimestamp)
        .stateIn(viewModelScope, SharingStarted.Lazily, null)

    val dashboardAlerts = repository.getDashboardAlerts()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val sitesWithStats = repository.getSitesWithStats(todayTimestamp)
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val labourWithBalances = repository.getLabourWithBalances(todayTimestamp)
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val partiesWithBalances = repository.partiesWithBalances
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val tools = repository.tools
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val toolMovements = repository.toolMovements
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val toolRepairs = repository.toolRepairs
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val expenses = repository.allExpenses
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val extraWork = repository.allExtraWork
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val quotations = repository.quotations
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val bills = repository.bills
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val auditLogs = repository.auditLogs
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val suppliers = repository.suppliers
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val materials = repository.materials
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val settings = repository.settings
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    init {
        viewModelScope.launch {
            DemoDataSeeder.seedAllDataIfEmpty(db.siteKhataDao())
            loadAppSettings()
        }
    }

    private suspend fun loadAppSettings() {
        val customName = repository.getSetting("app_name")
        if (!customName.isNullOrBlank()) {
            _appName.value = customName
        }
        val lang = repository.getSetting("language")
        if (!lang.isNullOrBlank()) {
            _language.value = lang
        }
    }

    // --- NAVIGATION ---
    fun navigateTo(destination: ScreenDestination) {
        val stack = _screenStack.value.toMutableList()
        stack.add(destination)
        _screenStack.value = stack
        _currentScreen.value = destination
    }

    fun navigateBack(): Boolean {
        val stack = _screenStack.value.toMutableList()
        if (stack.size > 1) {
            stack.removeAt(stack.lastIndex)
            _screenStack.value = stack
            _currentScreen.value = stack.last()
            return true
        }
        return false
    }

    fun switchTab(destination: ScreenDestination) {
        _screenStack.value = listOf(destination)
        _currentScreen.value = destination
    }

    // --- USER & ROLE MANAGEMENT ---
    fun switchRole(role: UserRole) {
        val name = when (role) {
            UserRole.ADMIN -> "Ramesh Patel (Owner)"
            UserRole.ACCOUNTANT -> "Hitesh Joshi (Accountant)"
            UserRole.SUPERVISOR -> "Mukesh Sharma (Supervisor)"
            UserRole.TOOL_MANAGER -> "Dinesh Prajapati (Store)"
        }
        _currentUser.value = _currentUser.value.copy(name = name, role = role)
        showFeedback("Switched to role: ${role.displayName}")
    }

    fun setLanguage(lang: String) {
        _language.value = lang
        viewModelScope.launch {
            repository.setSetting("language", lang)
        }
    }

    fun setAppName(name: String) {
        _appName.value = name
        viewModelScope.launch {
            repository.setSetting("app_name", name)
            repository.logAudit(
                _currentUser.value.name,
                _currentUser.value.role.displayName,
                "UPDATED",
                "SETTINGS",
                "Changed App Name to $name"
            )
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun showFeedback(msg: String) {
        _feedbackMessage.value = msg
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    // --- SITE ACTIONS ---
    fun addSite(
        name: String,
        code: String,
        partyId: Long,
        address: String,
        mapsUrl: String,
        contactPerson: String,
        contactNumber: String,
        contractType: ContractType,
        contractValue: Double,
        notes: String
    ) {
        viewModelScope.launch {
            val site = Site(
                name = name,
                code = if (code.isBlank()) "SK-${System.currentTimeMillis() % 1000}" else code,
                partyId = partyId,
                address = address,
                googleMapsUrl = mapsUrl,
                siteContactPerson = contactPerson,
                contactNumber = contactNumber,
                supervisorId = _currentUser.value.id,
                supervisorName = _currentUser.value.name,
                startDate = System.currentTimeMillis(),
                expectedCompletionDate = System.currentTimeMillis() + (30 * 24 * 60 * 60 * 1000L),
                status = SiteStatus.ACTIVE,
                contractType = contractType,
                estimatedContractValue = contractValue,
                notes = notes
            )
            val id = repository.insertSite(site)
            repository.logAudit(
                _currentUser.value.name,
                _currentUser.value.role.displayName,
                "CREATED",
                "SITES",
                "Added Site: $name (Val: ₹$contractValue)"
            )
            showFeedback("Site '$name' created successfully")
            navigateBack()
        }
    }

    fun updateSiteStatus(siteId: Long, newStatus: SiteStatus) {
        viewModelScope.launch {
            val sites = sitesWithStats.value
            val site = sites.find { it.site.id == siteId }?.site
            if (site != null) {
                // Validation: Warn if completing site while tools are still issued
                if (newStatus == SiteStatus.COMPLETED) {
                    val issuedTools = tools.value.filter { it.currentSiteId == siteId && it.status == ToolStatus.ISSUED }
                    if (issuedTools.isNotEmpty()) {
                        showFeedback("Warning: ${issuedTools.size} tool(s) still issued to this site! Please return them.")
                    }
                }
                repository.updateSite(site.copy(status = newStatus, actualCompletionDate = if (newStatus == SiteStatus.COMPLETED) System.currentTimeMillis() else null))
                repository.logAudit(
                    _currentUser.value.name,
                    _currentUser.value.role.displayName,
                    "UPDATED",
                    "SITES",
                    "Updated status of '${site.name}' to ${newStatus.displayName}"
                )
                showFeedback("Site status updated to ${newStatus.displayName}")
            }
        }
    }

    // --- ATTENDANCE ACTIONS ---
    fun markAttendance(
        labourId: Long,
        siteId: Long,
        status: AttendanceStatus,
        overtimeHours: Double = 0.0,
        extraAllowance: Double = 0.0,
        deduction: Double = 0.0,
        remarks: String = ""
    ) {
        viewModelScope.launch {
            val labours = labourWithBalances.value
            val labour = labours.find { it.labour.id == labourId }?.labour ?: return@launch
            val rate = labour.defaultDailyRate
            val otRate = labour.overtimeRatePerHour
            val otAmount = overtimeHours * otRate
            val payable = (rate * status.multiplier) + otAmount + extraAllowance - deduction

            val att = LabourAttendance(
                date = todayTimestamp,
                siteId = siteId,
                labourId = labourId,
                status = status,
                dailyRateSnapshot = rate,
                overtimeHours = overtimeHours,
                overtimeRateSnapshot = otRate,
                overtimeAmount = otAmount,
                extraAllowance = extraAllowance,
                deduction = deduction,
                totalPayable = payable,
                remarks = remarks,
                markedByUserId = _currentUser.value.id
            )
            repository.insertAttendance(att)

            // Also register daily wage transaction for ledger accuracy
            if (payable > 0) {
                repository.insertLabourTransaction(
                    LabourTransaction(
                        labourId = labourId,
                        siteId = siteId,
                        date = todayTimestamp,
                        type = "WAGE_EARNED",
                        amount = payable,
                        isPayableToLabour = true,
                        notes = "Daily wage (${status.displayName}) at Site #$siteId"
                    )
                )
            }
            showFeedback("Attendance marked for ${labour.name}: ${status.displayName}")
        }
    }

    fun markBulkAttendance(siteId: Long, labourIds: List<Long>, status: AttendanceStatus) {
        viewModelScope.launch {
            val labours = labourWithBalances.value
            val attList = mutableListOf<LabourAttendance>()
            val txList = mutableListOf<LabourTransaction>()

            labourIds.forEach { labourId ->
                val labour = labours.find { it.labour.id == labourId }?.labour
                if (labour != null) {
                    val payable = labour.defaultDailyRate * status.multiplier
                    attList.add(
                        LabourAttendance(
                            date = todayTimestamp,
                            siteId = siteId,
                            labourId = labourId,
                            status = status,
                            dailyRateSnapshot = labour.defaultDailyRate,
                            overtimeHours = 0.0,
                            overtimeRateSnapshot = labour.overtimeRatePerHour,
                            overtimeAmount = 0.0,
                            extraAllowance = 0.0,
                            deduction = 0.0,
                            totalPayable = payable,
                            remarks = "Bulk marked by ${_currentUser.value.name}",
                            markedByUserId = _currentUser.value.id
                        )
                    )
                    if (payable > 0) {
                        txList.add(
                            LabourTransaction(
                                labourId = labourId,
                                siteId = siteId,
                                date = todayTimestamp,
                                type = "WAGE_EARNED",
                                amount = payable,
                                isPayableToLabour = true,
                                notes = "Bulk attendance (${status.displayName})"
                            )
                        )
                    }
                }
            }

            repository.insertAttendanceList(attList)
            txList.forEach { repository.insertLabourTransaction(it) }
            repository.logAudit(
                _currentUser.value.name,
                _currentUser.value.role.displayName,
                "CREATED",
                "ATTENDANCE",
                "Marked bulk attendance for ${labourIds.size} labourers at Site #$siteId"
            )
            showFeedback("Marked attendance for ${labourIds.size} labourers")
        }
    }

    // --- DAILY SITE CLOSING ---
    fun closeDailySite(
        siteId: Long,
        labourCount: Int,
        totalLabourCost: Double,
        totalExpenses: Double,
        completedSummary: String,
        toolsSummary: String,
        remarks: String
    ) {
        viewModelScope.launch {
            val closing = DailySiteClosing(
                siteId = siteId,
                date = todayTimestamp,
                labourCount = labourCount,
                totalLabourCost = totalLabourCost,
                totalExpenses = totalExpenses,
                completedWorkSummary = completedSummary,
                toolsOnSiteSummary = toolsSummary,
                remarks = remarks,
                isClosed = true,
                closedByUserId = _currentUser.value.id,
                closedByUserName = _currentUser.value.name
            )
            repository.insertDailyClosing(closing)
            repository.logAudit(
                _currentUser.value.name,
                _currentUser.value.role.displayName,
                "CREATED",
                "DAILY_CLOSING",
                "Closed day for Site #$siteId: Labour ₹$totalLabourCost, Expenses ₹$totalExpenses"
            )
            showFeedback("Site Day Closed successfully and locked for editing")
        }
    }

    fun reopenDailySiteClosing(closing: DailySiteClosing, reason: String) {
        viewModelScope.launch {
            if (_currentUser.value.role != UserRole.ADMIN) {
                showFeedback("Only Owner/Admin can reopen closed site days!")
                return@launch
            }
            val updated = closing.copy(isClosed = false, isReopened = true, reopenedReason = reason)
            repository.updateDailyClosing(updated)
            repository.logAudit(
                _currentUser.value.name,
                _currentUser.value.role.displayName,
                "REOPENED",
                "DAILY_CLOSING",
                "Reopened Site Closing for Site #${closing.siteId}. Reason: $reason"
            )
            showFeedback("Site Day reopened for modifications")
        }
    }

    // --- LABOUR PAYMENTS & ADVANCES ---
    fun addLabourAdvanceOrPayment(
        labourId: Long,
        siteId: Long?,
        amount: Double,
        isAdvance: Boolean,
        paymentMode: PaymentMode,
        referenceNo: String,
        notes: String
    ) {
        viewModelScope.launch {
            val type = if (isAdvance) "ADVANCE" else "PAYMENT"
            val tx = LabourTransaction(
                labourId = labourId,
                siteId = siteId,
                date = System.currentTimeMillis(),
                type = type,
                amount = amount,
                isPayableToLabour = false, // Reduces what we owe labour
                paymentMode = paymentMode,
                referenceNo = referenceNo,
                notes = notes
            )
            repository.insertLabourTransaction(tx)
            repository.logAudit(
                _currentUser.value.name,
                _currentUser.value.role.displayName,
                "CREATED",
                "LABOUR_PAYMENT",
                "$type of ₹$amount to Labour #$labourId via ${paymentMode.displayName}"
            )
            showFeedback("$type of ${Formatters.formatCurrency(amount)} recorded")
        }
    }

    // --- PARTY PAYMENTS / RECEIPTS ---
    fun addPartyPaymentReceipt(
        partyId: Long,
        siteId: Long?,
        amount: Double,
        paymentMode: PaymentMode,
        referenceNo: String,
        notes: String
    ) {
        viewModelScope.launch {
            val tx = PartyTransaction(
                partyId = partyId,
                siteId = siteId,
                date = System.currentTimeMillis(),
                type = "PAYMENT_RECEIPT",
                amount = amount,
                isCredit = true, // Received money, reduces receivable
                paymentMode = paymentMode,
                referenceNo = referenceNo,
                notes = notes
            )
            repository.insertPartyTransaction(tx)
            repository.logAudit(
                _currentUser.value.name,
                _currentUser.value.role.displayName,
                "CREATED",
                "PARTY_RECEIPT",
                "Received ₹$amount from Party #$partyId via ${paymentMode.displayName}"
            )
            showFeedback("Payment receipt of ${Formatters.formatCurrency(amount)} saved")
        }
    }

    // --- EXPENSES ---
    fun addExpense(
        category: String,
        amount: Double,
        siteId: Long?,
        labourId: Long?,
        toolId: Long?,
        paymentMode: PaymentMode,
        description: String,
        billNo: String
    ) {
        viewModelScope.launch {
            val expense = Expense(
                date = System.currentTimeMillis(),
                category = category,
                amount = amount,
                siteId = siteId,
                labourId = labourId,
                toolId = toolId,
                paymentMode = paymentMode,
                description = description,
                billNumber = billNo,
                enteredByUserName = _currentUser.value.name
            )
            repository.insertExpense(expense)
            repository.logAudit(
                _currentUser.value.name,
                _currentUser.value.role.displayName,
                "CREATED",
                "EXPENSES",
                "Added Expense: $category ₹$amount ($description)"
            )
            showFeedback("Expense of ${Formatters.formatCurrency(amount)} added")
            navigateBack()
        }
    }

    fun voidExpense(expense: Expense, reason: String) {
        viewModelScope.launch {
            val updated = expense.copy(isVoided = true, voidReason = reason)
            repository.updateExpense(updated)
            repository.logAudit(
                _currentUser.value.name,
                _currentUser.value.role.displayName,
                "VOIDED",
                "EXPENSES",
                "Voided expense #${expense.id} (₹${expense.amount}). Reason: $reason"
            )
            showFeedback("Expense voided")
        }
    }

    // --- TOOLS ACTIONS ---
    fun issueTool(
        toolId: Long,
        siteId: Long,
        siteName: String,
        issuedToPerson: String,
        expectedReturnDays: Int,
        condition: String,
        remarks: String
    ) {
        viewModelScope.launch {
            val tool = tools.value.find { it.id == toolId } ?: return@launch
            if (tool.status == ToolStatus.ISSUED) {
                showFeedback("Error: Tool is already issued!")
                return@launch
            }

            val movement = ToolMovement(
                toolId = toolId,
                siteId = siteId,
                siteName = siteName,
                issuedToPerson = issuedToPerson,
                issueDate = System.currentTimeMillis(),
                expectedReturnDate = System.currentTimeMillis() + (expectedReturnDays * 24 * 60 * 60 * 1000L),
                issueCondition = condition,
                issueRemarks = remarks,
                isReturned = false,
                issuedByUserId = _currentUser.value.id
            )
            repository.insertToolMovement(movement)

            // Update Tool status
            repository.updateTool(
                tool.copy(
                    status = ToolStatus.ISSUED,
                    currentSiteId = siteId,
                    currentSiteName = siteName,
                    currentHolderName = issuedToPerson
                )
            )

            repository.logAudit(
                _currentUser.value.name,
                _currentUser.value.role.displayName,
                "CREATED",
                "TOOL_ISSUE",
                "Issued tool '${tool.name}' to $issuedToPerson at $siteName"
            )
            showFeedback("Tool '${tool.name}' issued successfully")
            navigateBack()
        }
    }

    fun returnTool(
        movementId: Long,
        returnCondition: String,
        damageFound: Boolean,
        damageDescription: String,
        remarks: String
    ) {
        viewModelScope.launch {
            val movement = toolMovements.value.find { it.id == movementId } ?: return@launch
            val tool = tools.value.find { it.id == movement.toolId } ?: return@launch

            val updatedMovement = movement.copy(
                returnDate = System.currentTimeMillis(),
                returnCondition = returnCondition,
                damageFound = damageFound,
                damageDescription = damageDescription,
                returnRemarks = remarks,
                isReturned = true,
                returnedByUserId = _currentUser.value.id
            )
            repository.updateToolMovement(updatedMovement)

            val newStatus = if (damageFound) ToolStatus.DAMAGED else ToolStatus.AVAILABLE
            repository.updateTool(
                tool.copy(
                    status = newStatus,
                    condition = returnCondition,
                    currentSiteId = null,
                    currentSiteName = "",
                    currentHolderName = "",
                    storageLocation = "Main Warehouse"
                )
            )

            repository.logAudit(
                _currentUser.value.name,
                _currentUser.value.role.displayName,
                "UPDATED",
                "TOOL_RETURN",
                "Returned tool '${tool.name}'. Damage: $damageFound"
            )
            showFeedback("Tool '${tool.name}' returned to store")
            navigateBack()
        }
    }

    fun addToolRepair(
        toolId: Long,
        toolName: String,
        complaint: String,
        vendor: String,
        estCost: Double,
        expectedDays: Int,
        linkedSiteId: Long?
    ) {
        viewModelScope.launch {
            val repair = ToolRepair(
                repairJobNo = "REP-${System.currentTimeMillis() % 10000}",
                toolId = toolId,
                toolName = toolName,
                complaint = complaint,
                repairVendor = vendor,
                sentDate = System.currentTimeMillis(),
                estimatedCost = estCost,
                expectedReturnDate = System.currentTimeMillis() + (expectedDays * 24 * 60 * 60 * 1000L),
                repairStatus = "Sent for Repair",
                linkedSiteId = linkedSiteId
            )
            repository.insertToolRepair(repair)

            // Update Tool status
            val tool = tools.value.find { it.id == toolId }
            if (tool != null) {
                repository.updateTool(tool.copy(status = ToolStatus.UNDER_REPAIR))
            }

            showFeedback("Tool repair job created")
        }
    }

    // --- EXTRA WORK ACTIONS ---
    fun addExtraWork(
        siteId: Long,
        description: String,
        location: String,
        quantity: Double,
        unit: WorkUnit,
        rate: Double,
        requestedBy: String
    ) {
        viewModelScope.launch {
            val ew = ExtraWork(
                siteId = siteId,
                date = System.currentTimeMillis(),
                description = description,
                location = location,
                quantity = quantity,
                unit = unit,
                rate = rate,
                amount = quantity * rate,
                requestedBy = requestedBy,
                status = ExtraWorkStatus.SUBMITTED
            )
            repository.insertExtraWork(ew)
            showFeedback("Extra work entry submitted")
            navigateBack()
        }
    }

    fun updateExtraWorkStatus(extraWorkId: Long, newStatus: ExtraWorkStatus, notes: String = "") {
        viewModelScope.launch {
            val ew = extraWork.value.find { it.id == extraWorkId } ?: return@launch
            val updated = ew.copy(
                status = newStatus,
                approvalDate = if (newStatus == ExtraWorkStatus.APPROVED) System.currentTimeMillis() else ew.approvalDate,
                approvalNotes = notes
            )
            repository.updateExtraWork(updated)
            repository.logAudit(
                _currentUser.value.name,
                _currentUser.value.role.displayName,
                "UPDATED",
                "EXTRA_WORK",
                "Updated extra work #${ew.id} status to ${newStatus.displayName}"
            )
            showFeedback("Extra work marked as ${newStatus.displayName}")
        }
    }

    // --- RESET DEMO DATA ---
    fun resetDemoData() {
        viewModelScope.launch {
            repository.setSetting("demo_data_seeded", "false")
            DemoDataSeeder.seedAllDataIfEmpty(db.siteKhataDao())
            loadAppSettings()
            showFeedback("Database reset with fresh demo data!")
            switchTab(ScreenDestination.Dashboard)
        }
    }
}
