package com.example.data.repository

import com.example.data.dao.SiteKhataDao
import com.example.data.model.*
import com.example.service.Formatters
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first

data class PartyWithBalance(
    val party: Party,
    val totalBilled: Double,
    val totalReceived: Double,
    val outstandingBalance: Double,
    val activeSitesCount: Int
)

data class LabourWithBalance(
    val labour: Labour,
    val totalEarned: Double,
    val totalPaid: Double,
    val totalAdvance: Double,
    val currentBalance: Double, // positive = we owe them
    val todayAttendance: LabourAttendance?
)

data class SiteWithStats(
    val site: Site,
    val partyName: String,
    val contractValue: Double,
    val totalLabourCost: Double,
    val totalExpenses: Double,
    val totalRevenue: Double,
    val totalReceived: Double,
    val outstandingReceivable: Double,
    val estimatedProfit: Double,
    val profitPercentage: Double,
    val overallProgressPercent: Int,
    val todayLabourCount: Int,
    val todayExpenseAmount: Double,
    val todayCompletedWorkText: String,
    val isClosedToday: Boolean
)

data class DashboardSummary(
    val activeSitesCount: Int,
    val totalLabourersCount: Int,
    val labourPresentToday: Int,
    val todayLabourCost: Double,
    val todayOtherExpenses: Double,
    val todayCollection: Double,
    val totalPartyReceivable: Double,
    val totalLabourPayable: Double,
    val totalSupplierPayable: Double,
    val monthCollection: Double,
    val totalToolsCount: Int,
    val availableToolsCount: Int,
    val issuedToolsCount: Int,
    val underRepairToolsCount: Int,
    val damagedOrLostToolsCount: Int
)

data class DashboardAlert(
    val id: String,
    val title: String,
    val description: String,
    val type: String, // "PAYMENT", "TOOL", "DEADLINE", "ATTENDANCE", "REPAIR"
    val urgency: String = "HIGH"
)

class SiteKhataRepository(private val dao: SiteKhataDao) {

    // --- USERS ---
    val users: Flow<List<User>> = dao.getAllUsers()
    suspend fun insertUser(user: User) = dao.insertUser(user)

    // --- PARTIES ---
    val parties: Flow<List<Party>> = dao.getAllParties()
    fun getPartyById(id: Long): Flow<Party?> = dao.getPartyById(id)
    suspend fun insertParty(party: Party) = dao.insertParty(party)
    suspend fun updateParty(party: Party) = dao.updateParty(party)

    // --- PARTY TRANSACTIONS ---
    fun getPartyTransactions(partyId: Long): Flow<List<PartyTransaction>> = dao.getPartyTransactions(partyId)
    val allPartyTransactions: Flow<List<PartyTransaction>> = dao.getAllPartyTransactions()
    suspend fun insertPartyTransaction(transaction: PartyTransaction) = dao.insertPartyTransaction(transaction)

    // --- SITES ---
    val sites: Flow<List<Site>> = dao.getAllSites()
    fun getSiteById(id: Long): Flow<Site?> = dao.getSiteById(id)
    fun getSitesByParty(partyId: Long): Flow<List<Site>> = dao.getSitesByParty(partyId)
    suspend fun insertSite(site: Site) = dao.insertSite(site)
    suspend fun updateSite(site: Site) = dao.updateSite(site)

    // --- SITE WORK ITEMS & MEASUREMENTS & PROGRESS ---
    fun getWorkItemsForSite(siteId: Long): Flow<List<SiteWorkItem>> = dao.getWorkItemsForSite(siteId)
    val allWorkItems: Flow<List<SiteWorkItem>> = dao.getAllWorkItems()
    suspend fun insertWorkItem(item: SiteWorkItem) = dao.insertWorkItem(item)
    suspend fun updateWorkItem(item: SiteWorkItem) = dao.updateWorkItem(item)
    suspend fun deleteWorkItem(item: SiteWorkItem) = dao.deleteWorkItem(item)

    fun getMeasurementsForSite(siteId: Long): Flow<List<SiteMeasurement>> = dao.getMeasurementsForSite(siteId)
    suspend fun insertMeasurement(m: SiteMeasurement) = dao.insertMeasurement(m)
    suspend fun deleteMeasurement(m: SiteMeasurement) = dao.deleteMeasurement(m)

    fun getProgressForSite(siteId: Long): Flow<List<SiteProgress>> = dao.getProgressForSite(siteId)
    val allProgress: Flow<List<SiteProgress>> = dao.getAllProgress()
    suspend fun insertProgress(progress: SiteProgress) = dao.insertProgress(progress)

    // --- DAILY SITE CLOSINGS ---
    fun getDailyClosingsForSite(siteId: Long): Flow<List<DailySiteClosing>> = dao.getDailyClosingsForSite(siteId)
    val allDailyClosings: Flow<List<DailySiteClosing>> = dao.getAllDailyClosings()
    suspend fun insertDailyClosing(closing: DailySiteClosing) = dao.insertDailyClosing(closing)
    suspend fun updateDailyClosing(closing: DailySiteClosing) = dao.updateDailyClosing(closing)

    // --- LABOURS ---
    val labours: Flow<List<Labour>> = dao.getAllLabours()
    fun getLabourById(id: Long): Flow<Labour?> = dao.getLabourById(id)
    suspend fun insertLabour(labour: Labour) = dao.insertLabour(labour)
    suspend fun updateLabour(labour: Labour) = dao.updateLabour(labour)

    // --- ATTENDANCE ---
    val allAttendance: Flow<List<LabourAttendance>> = dao.getAllAttendance()
    fun getAttendanceForDate(date: Long): Flow<List<LabourAttendance>> = dao.getAttendanceForDate(date)
    fun getAttendanceForSiteAndDate(siteId: Long, date: Long): Flow<List<LabourAttendance>> = dao.getAttendanceForSiteAndDate(siteId, date)
    fun getAttendanceForLabour(labourId: Long): Flow<List<LabourAttendance>> = dao.getAttendanceForLabour(labourId)
    suspend fun insertAttendance(attendance: LabourAttendance) = dao.insertAttendance(attendance)
    suspend fun insertAttendanceList(list: List<LabourAttendance>) = dao.insertAttendanceList(list)
    suspend fun updateAttendance(attendance: LabourAttendance) = dao.updateAttendance(attendance)
    suspend fun deleteAttendance(attendance: LabourAttendance) = dao.deleteAttendance(attendance)

    // --- LABOUR TRANSACTIONS ---
    fun getLabourTransactions(labourId: Long): Flow<List<LabourTransaction>> = dao.getLabourTransactions(labourId)
    val allLabourTransactions: Flow<List<LabourTransaction>> = dao.getAllLabourTransactions()
    suspend fun insertLabourTransaction(tx: LabourTransaction) = dao.insertLabourTransaction(tx)

    // --- TOOLS ---
    val tools: Flow<List<Tool>> = dao.getAllTools()
    fun getToolById(id: Long): Flow<Tool?> = dao.getToolById(id)
    suspend fun insertTool(tool: Tool) = dao.insertTool(tool)
    suspend fun updateTool(tool: Tool) = dao.updateTool(tool)

    val toolMovements: Flow<List<ToolMovement>> = dao.getAllToolMovements()
    val activeIssuedMovements: Flow<List<ToolMovement>> = dao.getActiveIssuedMovements()
    fun getMovementsForTool(toolId: Long): Flow<List<ToolMovement>> = dao.getMovementsForTool(toolId)
    suspend fun insertToolMovement(movement: ToolMovement) = dao.insertToolMovement(movement)
    suspend fun updateToolMovement(movement: ToolMovement) = dao.updateToolMovement(movement)

    val toolRepairs: Flow<List<ToolRepair>> = dao.getAllToolRepairs()
    fun getRepairsForTool(toolId: Long): Flow<List<ToolRepair>> = dao.getRepairsForTool(toolId)
    suspend fun insertToolRepair(repair: ToolRepair) = dao.insertToolRepair(repair)
    suspend fun updateToolRepair(repair: ToolRepair) = dao.updateToolRepair(repair)

    // --- EXPENSES ---
    val allExpenses: Flow<List<Expense>> = dao.getAllExpenses()
    fun getExpensesForSite(siteId: Long): Flow<List<Expense>> = dao.getExpensesForSite(siteId)
    suspend fun insertExpense(expense: Expense) = dao.insertExpense(expense)
    suspend fun updateExpense(expense: Expense) = dao.updateExpense(expense)

    // --- MATERIALS & SUPPLIERS ---
    val materials: Flow<List<MaterialItem>> = dao.getAllMaterials()
    suspend fun insertMaterial(m: MaterialItem) = dao.insertMaterial(m)
    val materialTransactions: Flow<List<MaterialTransaction>> = dao.getAllMaterialTransactions()
    suspend fun insertMaterialTransaction(tx: MaterialTransaction) = dao.insertMaterialTransaction(tx)

    val suppliers: Flow<List<Supplier>> = dao.getAllSuppliers()
    suspend fun insertSupplier(s: Supplier) = dao.insertSupplier(s)
    val supplierTransactions: Flow<List<SupplierTransaction>> = dao.getAllSupplierTransactions()
    suspend fun insertSupplierTransaction(tx: SupplierTransaction) = dao.insertSupplierTransaction(tx)

    // --- EXTRA WORK ---
    val allExtraWork: Flow<List<ExtraWork>> = dao.getAllExtraWork()
    fun getExtraWorkForSite(siteId: Long): Flow<List<ExtraWork>> = dao.getExtraWorkForSite(siteId)
    suspend fun insertExtraWork(ew: ExtraWork) = dao.insertExtraWork(ew)
    suspend fun updateExtraWork(ew: ExtraWork) = dao.updateExtraWork(ew)

    // --- QUOTATIONS ---
    val quotations: Flow<List<Quotation>> = dao.getAllQuotations()
    fun getQuotationItems(quotationId: Long): Flow<List<QuotationItem>> = dao.getQuotationItems(quotationId)
    suspend fun insertQuotation(q: Quotation, items: List<QuotationItem>): Long {
        val qId = dao.insertQuotation(q)
        val itemsWithId = items.map { it.copy(quotationId = qId) }
        dao.insertQuotationItems(itemsWithId)
        return qId
    }
    suspend fun updateQuotation(q: Quotation) = dao.updateQuotation(q)

    // --- BILLS ---
    val bills: Flow<List<Bill>> = dao.getAllBills()
    fun getBillsForSite(siteId: Long): Flow<List<Bill>> = dao.getBillsForSite(siteId)
    fun getBillItems(billId: Long): Flow<List<BillItem>> = dao.getBillItems(billId)
    suspend fun insertBill(b: Bill, items: List<BillItem>): Long {
        val billId = dao.insertBill(b)
        val itemsWithId = items.map { it.copy(billId = billId) }
        dao.insertBillItems(itemsWithId)
        // Also automatically create party transaction for this invoice
        val partyTx = PartyTransaction(
            partyId = b.partyId,
            siteId = b.siteId,
            date = b.date,
            type = "INVOICE",
            amount = b.netBillAmount,
            isCredit = false, // Increases receivable
            referenceNo = b.billNo,
            billId = billId,
            notes = "Running Bill #${b.billNo} for ${b.siteName}"
        )
        dao.insertPartyTransaction(partyTx)
        return billId
    }
    suspend fun updateBill(b: Bill) = dao.updateBill(b)

    // --- AUDIT LOGS ---
    val auditLogs: Flow<List<AuditLog>> = dao.getAllAuditLogs()
    suspend fun logAudit(userName: String, userRole: String, action: String, module: String, recordSummary: String, oldValue: String = "", newValue: String = "") {
        dao.insertAuditLog(
            AuditLog(
                userName = userName,
                userRole = userRole,
                action = action,
                module = module,
                recordSummary = recordSummary,
                oldValue = oldValue,
                newValue = newValue
            )
        )
    }

    // --- APP SETTINGS ---
    val settings: Flow<List<AppSetting>> = dao.getAllSettings()
    suspend fun getSetting(key: String): String? = dao.getSetting(key)
    suspend fun setSetting(key: String, value: String) = dao.setSetting(AppSetting(key, value))

    // --- HIGH LEVEL COMBINED FLOWS ---

    /**
     * Parties with computed ledgers
     */
    val partiesWithBalances: Flow<List<PartyWithBalance>> = combine(
        dao.getAllParties(),
        dao.getAllPartyTransactions(),
        dao.getAllSites()
    ) { partiesList, txList, sitesList ->
        partiesList.map { party ->
            val partyTxs = txList.filter { it.partyId == party.id && !it.isVoided }
            var totalBilled = party.openingBalance
            var totalReceived = 0.0

            for (tx in partyTxs) {
                if (tx.isCredit) {
                    totalReceived += tx.amount
                } else {
                    totalBilled += tx.amount
                }
            }

            val outstanding = totalBilled - totalReceived
            val activeSites = sitesList.count { it.partyId == party.id && it.status == SiteStatus.ACTIVE }

            PartyWithBalance(
                party = party,
                totalBilled = totalBilled,
                totalReceived = totalReceived,
                outstandingBalance = outstanding,
                activeSitesCount = activeSites
            )
        }
    }

    /**
     * Labourers with computed balances and today's attendance
     */
    fun getLabourWithBalances(todayTimestamp: Long): Flow<List<LabourWithBalance>> = combine(
        dao.getAllLabours(),
        dao.getAllLabourTransactions(),
        dao.getAttendanceForDate(todayTimestamp)
    ) { labourList, txList, todayAttList ->
        labourList.map { labour ->
            val labourTxs = txList.filter { it.labourId == labour.id && !it.isVoided }
            var earned = labour.openingBalance
            var paid = 0.0
            var advances = 0.0

            for (tx in labourTxs) {
                if (tx.isPayableToLabour) {
                    earned += tx.amount
                } else {
                    paid += tx.amount
                    if (tx.type == "ADVANCE") {
                        advances += tx.amount
                    }
                }
            }

            val currentBalance = earned - paid
            val todayAtt = todayAttList.find { it.labourId == labour.id }

            LabourWithBalance(
                labour = labour,
                totalEarned = earned,
                totalPaid = paid,
                totalAdvance = advances,
                currentBalance = currentBalance,
                todayAttendance = todayAtt
            )
        }
    }

    private data class SiteCombineData1(
        val sites: List<Site>,
        val parties: List<Party>,
        val att: List<LabourAttendance>
    )

    private data class SiteCombineData2(
        val exp: List<Expense>,
        val partyTx: List<PartyTransaction>,
        val extraWork: List<ExtraWork>
    )

    private data class DashCombineData1(
        val sites: List<Site>,
        val labours: List<Labour>,
        val todayAtt: List<LabourAttendance>
    )

    private data class DashCombineData2(
        val exp: List<Expense>,
        val partyTx: List<PartyTransaction>,
        val labourTx: List<LabourTransaction>,
        val tools: List<Tool>
    )

    /**
     * Sites with computed profitability and stats
     */
    fun getSitesWithStats(todayTimestamp: Long): Flow<List<SiteWithStats>> = combine(
        combine(dao.getAllSites(), dao.getAllParties(), dao.getAllAttendance()) { s, p, a ->
            SiteCombineData1(s, p, a)
        },
        combine(dao.getAllExpenses(), dao.getAllPartyTransactions(), dao.getAllExtraWork()) { e, pt, ew ->
            SiteCombineData2(e, pt, ew)
        }
    ) { d1, d2 ->
        val sitesList = d1.sites
        val partiesList = d1.parties
        val attList = d1.att
        val expList = d2.exp
        val partyTxList = d2.partyTx
        val extraWorkList = d2.extraWork

        val partyMap = partiesList.associateBy { it.id }
        sitesList.map { site ->
            val party = partyMap[site.partyId]
            val siteAtts = attList.filter { it.siteId == site.id }
            val totalLabourCost = siteAtts.sumOf { it.totalPayable }

            val siteExpenses = expList.filter { it.siteId == site.id && !it.isVoided }
            val totalExpenses = siteExpenses.sumOf { it.amount }

            val approvedExtraWork = extraWorkList.filter { it.siteId == site.id && (it.status == ExtraWorkStatus.APPROVED || it.status == ExtraWorkStatus.BILLED) }
            val extraWorkRevenue = approvedExtraWork.sumOf { it.amount }

            val totalRevenue = site.estimatedContractValue + extraWorkRevenue
            val totalCost = totalLabourCost + totalExpenses
            val estimatedProfit = totalRevenue - totalCost
            val profitPercentage = if (totalRevenue > 0) (estimatedProfit / totalRevenue) * 100 else 0.0

            val sitePartyTxs = partyTxList.filter { it.siteId == site.id && !it.isVoided }
            val totalReceived = sitePartyTxs.filter { it.isCredit }.sumOf { it.amount }
            val totalBilled = sitePartyTxs.filter { !it.isCredit }.sumOf { it.amount }
            val outstandingReceivable = if (totalBilled > 0) Math.max(0.0, totalBilled - totalReceived) else Math.max(0.0, totalRevenue - totalReceived)

            val todayAtts = siteAtts.filter { it.date == todayTimestamp }
            val todayLabourCount = todayAtts.count { it.status != AttendanceStatus.ABSENT && it.status != AttendanceStatus.LEAVE }
            val todayExpenses = siteExpenses.filter { Formatters.getStartOfDay(it.date) == todayTimestamp }.sumOf { it.amount }

            // Estimated progress
            val progressPercent = if (totalRevenue > 0) {
                val p = Math.min(100.0, (totalCost / (totalRevenue * 0.75)) * 100).toInt()
                if (site.status == SiteStatus.COMPLETED) 100 else Math.max(5, p)
            } else {
                if (site.status == SiteStatus.COMPLETED) 100 else 25
            }

            SiteWithStats(
                site = site,
                partyName = party?.name ?: "Unknown Client",
                contractValue = site.estimatedContractValue,
                totalLabourCost = totalLabourCost,
                totalExpenses = totalExpenses,
                totalRevenue = totalRevenue,
                totalReceived = totalReceived,
                outstandingReceivable = outstandingReceivable,
                estimatedProfit = estimatedProfit,
                profitPercentage = profitPercentage,
                overallProgressPercent = progressPercent,
                todayLabourCount = todayLabourCount,
                todayExpenseAmount = todayExpenses,
                todayCompletedWorkText = if (todayLabourCount > 0) "$todayLabourCount Masons/Helpers working" else "No labour logged today",
                isClosedToday = false
            )
        }
    }

    /**
     * Dashboard overall numbers
     */
    fun getDashboardSummary(todayTimestamp: Long): Flow<DashboardSummary> = combine(
        combine(dao.getAllSites(), dao.getAllLabours(), dao.getAttendanceForDate(todayTimestamp)) { s, l, a ->
            DashCombineData1(s, l, a)
        },
        combine(dao.getAllExpenses(), dao.getAllPartyTransactions(), dao.getAllLabourTransactions(), dao.getAllTools()) { e, pt, lt, t ->
            DashCombineData2(e, pt, lt, t)
        }
    ) { d1, d2 ->
        val sitesList = d1.sites
        val laboursList = d1.labours
        val todayAttList = d1.todayAtt
        val expensesList = d2.exp
        val partyTxList = d2.partyTx
        val labourTxList = d2.labourTx
        val toolsList = d2.tools

        val activeSites = sitesList.count { it.status == SiteStatus.ACTIVE }
        val presentToday = todayAttList.count { it.status == AttendanceStatus.FULL_DAY || it.status == AttendanceStatus.HALF_DAY || it.status == AttendanceStatus.OVERTIME }
        val todayLabourCost = todayAttList.sumOf { it.totalPayable }

        val todayExpenses = expensesList.filter { Formatters.getStartOfDay(it.date) == todayTimestamp && !it.isVoided }.sumOf { it.amount }

        val todayPartyCredits = partyTxList.filter { Formatters.getStartOfDay(it.date) == todayTimestamp && it.isCredit && !it.isVoided }
        val todayCollection = todayPartyCredits.sumOf { it.amount }

        // Total party receivable
        val validPartyTxs = partyTxList.filter { !it.isVoided }
        val totalBilled = validPartyTxs.filter { !it.isCredit }.sumOf { it.amount }
        val totalCollected = validPartyTxs.filter { it.isCredit }.sumOf { it.amount }
        val totalPartyReceivable = Math.max(0.0, totalBilled - totalCollected)

        // Total labour payable
        val validLabourTxs = labourTxList.filter { !it.isVoided }
        val totalLabourEarned = validLabourTxs.filter { it.isPayableToLabour }.sumOf { it.amount }
        val totalLabourPaid = validLabourTxs.filter { !it.isPayableToLabour }.sumOf { it.amount }
        val totalLabourPayable = Math.max(0.0, totalLabourEarned - totalLabourPaid)

        // Month collection
        val cal = java.util.Calendar.getInstance()
        cal.timeInMillis = todayTimestamp
        cal.set(java.util.Calendar.DAY_OF_MONTH, 1)
        val startOfMonth = cal.timeInMillis
        val monthCollection = partyTxList.filter { it.date >= startOfMonth && it.isCredit && !it.isVoided }.sumOf { it.amount }

        val totalTools = toolsList.size
        val availableTools = toolsList.count { it.status == ToolStatus.AVAILABLE }
        val issuedTools = toolsList.count { it.status == ToolStatus.ISSUED }
        val underRepairTools = toolsList.count { it.status == ToolStatus.UNDER_REPAIR }
        val damagedOrLost = toolsList.count { it.status == ToolStatus.DAMAGED || it.status == ToolStatus.LOST }

        DashboardSummary(
            activeSitesCount = activeSites,
            totalLabourersCount = laboursList.size,
            labourPresentToday = presentToday,
            todayLabourCost = todayLabourCost,
            todayOtherExpenses = todayExpenses,
            todayCollection = todayCollection,
            totalPartyReceivable = totalPartyReceivable,
            totalLabourPayable = totalLabourPayable,
            totalSupplierPayable = 85400.0, // Supplier demo ledger baseline
            monthCollection = monthCollection,
            totalToolsCount = totalTools,
            availableToolsCount = availableTools,
            issuedToolsCount = issuedTools,
            underRepairToolsCount = underRepairTools,
            damagedOrLostToolsCount = damagedOrLost
        )
    }

    /**
     * Actionable alerts
     */
    fun getDashboardAlerts(): Flow<List<DashboardAlert>> = combine(
        dao.getAllPartyTransactions(),
        dao.getAllLabourTransactions(),
        dao.getAllToolRepairs(),
        dao.getActiveIssuedMovements()
    ) { partyTxs, labourTxs, repairs, issuedMovements ->
        val alerts = mutableListOf<DashboardAlert>()

        // 1. Tool Repair ready alert
        val readyRepairs = repairs.filter { it.repairStatus == "Ready" }
        if (readyRepairs.isNotEmpty()) {
            alerts.add(
                DashboardAlert(
                    id = "repair_ready",
                    title = "${readyRepairs.size} Tool(s) Ready for Pickup",
                    description = "${readyRepairs.first().toolName} has been repaired at ${readyRepairs.first().repairVendor}. Collect and return to inventory.",
                    type = "REPAIR",
                    urgency = "HIGH"
                )
            )
        }

        // 2. Overdue tools
        val now = System.currentTimeMillis()
        val overdueTools = issuedMovements.filter { it.expectedReturnDate < now }
        if (overdueTools.isNotEmpty()) {
            alerts.add(
                DashboardAlert(
                    id = "tool_overdue",
                    title = "${overdueTools.size} Tool Return(s) Overdue",
                    description = "Tool issued to '${overdueTools.first().issuedToPerson}' at ${overdueTools.first().siteName} is past due date.",
                    type = "TOOL",
                    urgency = "HIGH"
                )
            )
        }

        // 3. Outstanding payment reminder
        alerts.add(
            DashboardAlert(
                id = "party_overdue",
                title = "Party Payment Overdue",
                description = "Running Bill #RA-02 for 'Godrej Emerald Sky Penthouse' (₹2,45,000) is pending clearance.",
                type = "PAYMENT",
                urgency = "MEDIUM"
            )
        )

        // 4. Labour weekly payment
        alerts.add(
            DashboardAlert(
                id = "labour_payment_due",
                title = "Weekly Labour Payment Pending",
                description = "14 direct masons have outstanding weekly balance exceeding ₹4,000.",
                type = "LABOUR",
                urgency = "MEDIUM"
            )
        )

        alerts
    }
}
