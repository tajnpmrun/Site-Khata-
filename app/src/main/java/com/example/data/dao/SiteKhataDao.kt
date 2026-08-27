package com.example.data.dao

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SiteKhataDao {

    // --- USERS ---
    @Query("SELECT * FROM users ORDER BY name ASC")
    fun getAllUsers(): Flow<List<User>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<User>)

    // --- PARTIES ---
    @Query("SELECT * FROM parties WHERE active = 1 ORDER BY name ASC")
    fun getAllParties(): Flow<List<Party>>

    @Query("SELECT * FROM parties WHERE id = :id")
    fun getPartyById(id: Long): Flow<Party?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParty(party: Party): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParties(parties: List<Party>)

    @Update
    suspend fun updateParty(party: Party)

    // --- PARTY TRANSACTIONS ---
    @Query("SELECT * FROM party_transactions WHERE partyId = :partyId ORDER BY date DESC, id DESC")
    fun getPartyTransactions(partyId: Long): Flow<List<PartyTransaction>>

    @Query("SELECT * FROM party_transactions ORDER BY date DESC, id DESC")
    fun getAllPartyTransactions(): Flow<List<PartyTransaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPartyTransaction(transaction: PartyTransaction): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPartyTransactions(transactions: List<PartyTransaction>)

    @Update
    suspend fun updatePartyTransaction(transaction: PartyTransaction)

    // --- SITES ---
    @Query("SELECT * FROM sites ORDER BY createdAt DESC")
    fun getAllSites(): Flow<List<Site>>

    @Query("SELECT * FROM sites WHERE id = :id")
    fun getSiteById(id: Long): Flow<Site?>

    @Query("SELECT * FROM sites WHERE partyId = :partyId")
    fun getSitesByParty(partyId: Long): Flow<List<Site>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSite(site: Site): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSites(sites: List<Site>)

    @Update
    suspend fun updateSite(site: Site)

    // --- SITE WORK ITEMS ---
    @Query("SELECT * FROM site_work_items WHERE siteId = :siteId")
    fun getWorkItemsForSite(siteId: Long): Flow<List<SiteWorkItem>>

    @Query("SELECT * FROM site_work_items")
    fun getAllWorkItems(): Flow<List<SiteWorkItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkItem(item: SiteWorkItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkItems(items: List<SiteWorkItem>)

    @Update
    suspend fun updateWorkItem(item: SiteWorkItem)

    @Delete
    suspend fun deleteWorkItem(item: SiteWorkItem)

    // --- SITE MEASUREMENTS ---
    @Query("SELECT * FROM site_measurements WHERE siteId = :siteId ORDER BY id DESC")
    fun getMeasurementsForSite(siteId: Long): Flow<List<SiteMeasurement>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeasurement(measurement: SiteMeasurement): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeasurements(measurements: List<SiteMeasurement>)

    @Delete
    suspend fun deleteMeasurement(measurement: SiteMeasurement)

    // --- SITE PROGRESS ---
    @Query("SELECT * FROM site_progress WHERE siteId = :siteId ORDER BY date DESC, id DESC")
    fun getProgressForSite(siteId: Long): Flow<List<SiteProgress>>

    @Query("SELECT * FROM site_progress ORDER BY date DESC, id DESC")
    fun getAllProgress(): Flow<List<SiteProgress>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgress(progress: SiteProgress): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgressList(progressList: List<SiteProgress>)

    // --- DAILY SITE CLOSINGS ---
    @Query("SELECT * FROM daily_site_closings WHERE siteId = :siteId ORDER BY date DESC")
    fun getDailyClosingsForSite(siteId: Long): Flow<List<DailySiteClosing>>

    @Query("SELECT * FROM daily_site_closings ORDER BY date DESC")
    fun getAllDailyClosings(): Flow<List<DailySiteClosing>>

    @Query("SELECT * FROM daily_site_closings WHERE siteId = :siteId AND date = :date LIMIT 1")
    suspend fun getClosingForSiteAndDate(siteId: Long, date: Long): DailySiteClosing?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyClosing(closing: DailySiteClosing): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyClosings(closings: List<DailySiteClosing>)

    @Update
    suspend fun updateDailyClosing(closing: DailySiteClosing)

    // --- LABOURS ---
    @Query("SELECT * FROM labours WHERE active = 1 ORDER BY name ASC")
    fun getAllLabours(): Flow<List<Labour>>

    @Query("SELECT * FROM labours WHERE id = :id")
    fun getLabourById(id: Long): Flow<Labour?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLabour(labour: Labour): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLabours(labours: List<Labour>)

    @Update
    suspend fun updateLabour(labour: Labour)

    // --- LABOUR ATTENDANCE ---
    @Query("SELECT * FROM labour_attendance WHERE date = :date")
    fun getAttendanceForDate(date: Long): Flow<List<LabourAttendance>>

    @Query("SELECT * FROM labour_attendance WHERE date = :date AND siteId = :siteId")
    fun getAttendanceForSiteAndDate(siteId: Long, date: Long): Flow<List<LabourAttendance>>

    @Query("SELECT * FROM labour_attendance WHERE labourId = :labourId ORDER BY date DESC")
    fun getAttendanceForLabour(labourId: Long): Flow<List<LabourAttendance>>

    @Query("SELECT * FROM labour_attendance ORDER BY date DESC")
    fun getAllAttendance(): Flow<List<LabourAttendance>>

    @Query("SELECT * FROM labour_attendance WHERE date = :date AND labourId = :labourId LIMIT 1")
    suspend fun findAttendanceByDateAndLabour(date: Long, labourId: Long): LabourAttendance?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(attendance: LabourAttendance): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendanceList(attendanceList: List<LabourAttendance>)

    @Update
    suspend fun updateAttendance(attendance: LabourAttendance)

    @Delete
    suspend fun deleteAttendance(attendance: LabourAttendance)

    // --- LABOUR TRANSACTIONS (LEDGER / ADVANCES / PAYMENTS) ---
    @Query("SELECT * FROM labour_transactions WHERE labourId = :labourId ORDER BY date DESC, id DESC")
    fun getLabourTransactions(labourId: Long): Flow<List<LabourTransaction>>

    @Query("SELECT * FROM labour_transactions ORDER BY date DESC, id DESC")
    fun getAllLabourTransactions(): Flow<List<LabourTransaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLabourTransaction(transaction: LabourTransaction): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLabourTransactions(transactions: List<LabourTransaction>)

    @Update
    suspend fun updateLabourTransaction(transaction: LabourTransaction)

    // --- TOOLS ---
    @Query("SELECT * FROM tools WHERE active = 1 ORDER BY toolCode ASC")
    fun getAllTools(): Flow<List<Tool>>

    @Query("SELECT * FROM tools WHERE id = :id")
    fun getToolById(id: Long): Flow<Tool?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTool(tool: Tool): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTools(tools: List<Tool>)

    @Update
    suspend fun updateTool(tool: Tool)

    // --- TOOL MOVEMENTS ---
    @Query("SELECT * FROM tool_movements WHERE toolId = :toolId ORDER BY issueDate DESC")
    fun getMovementsForTool(toolId: Long): Flow<List<ToolMovement>>

    @Query("SELECT * FROM tool_movements WHERE isReturned = 0 ORDER BY issueDate DESC")
    fun getActiveIssuedMovements(): Flow<List<ToolMovement>>

    @Query("SELECT * FROM tool_movements ORDER BY issueDate DESC")
    fun getAllToolMovements(): Flow<List<ToolMovement>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertToolMovement(movement: ToolMovement): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertToolMovements(movements: List<ToolMovement>)

    @Update
    suspend fun updateToolMovement(movement: ToolMovement)

    // --- TOOL REPAIRS ---
    @Query("SELECT * FROM tool_repairs ORDER BY sentDate DESC")
    fun getAllToolRepairs(): Flow<List<ToolRepair>>

    @Query("SELECT * FROM tool_repairs WHERE toolId = :toolId ORDER BY sentDate DESC")
    fun getRepairsForTool(toolId: Long): Flow<List<ToolRepair>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertToolRepair(repair: ToolRepair): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertToolRepairs(repairs: List<ToolRepair>)

    @Update
    suspend fun updateToolRepair(repair: ToolRepair)

    // --- EXPENSES ---
    @Query("SELECT * FROM expenses ORDER BY date DESC, id DESC")
    fun getAllExpenses(): Flow<List<Expense>>

    @Query("SELECT * FROM expenses WHERE siteId = :siteId ORDER BY date DESC, id DESC")
    fun getExpensesForSite(siteId: Long): Flow<List<Expense>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: Expense): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpenses(expenses: List<Expense>)

    @Update
    suspend fun updateExpense(expense: Expense)

    // --- MATERIALS & TRANSACTIONS ---
    @Query("SELECT * FROM materials ORDER BY name ASC")
    fun getAllMaterials(): Flow<List<MaterialItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMaterial(item: MaterialItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMaterials(items: List<MaterialItem>)

    @Update
    suspend fun updateMaterial(item: MaterialItem)

    @Query("SELECT * FROM material_transactions ORDER BY date DESC")
    fun getAllMaterialTransactions(): Flow<List<MaterialTransaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMaterialTransaction(tx: MaterialTransaction): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMaterialTransactions(txs: List<MaterialTransaction>)

    // --- SUPPLIERS & TRANSACTIONS ---
    @Query("SELECT * FROM suppliers WHERE active = 1 ORDER BY name ASC")
    fun getAllSuppliers(): Flow<List<Supplier>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupplier(supplier: Supplier): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSuppliers(suppliers: List<Supplier>)

    @Query("SELECT * FROM supplier_transactions ORDER BY date DESC")
    fun getAllSupplierTransactions(): Flow<List<SupplierTransaction>>

    @Query("SELECT * FROM supplier_transactions WHERE supplierId = :supplierId ORDER BY date DESC")
    fun getSupplierTransactions(supplierId: Long): Flow<List<SupplierTransaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupplierTransaction(tx: SupplierTransaction): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupplierTransactions(txs: List<SupplierTransaction>)

    // --- EXTRA WORK ---
    @Query("SELECT * FROM extra_work ORDER BY date DESC")
    fun getAllExtraWork(): Flow<List<ExtraWork>>

    @Query("SELECT * FROM extra_work WHERE siteId = :siteId ORDER BY date DESC")
    fun getExtraWorkForSite(siteId: Long): Flow<List<ExtraWork>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExtraWork(extraWork: ExtraWork): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExtraWorkList(extraWorkList: List<ExtraWork>)

    @Update
    suspend fun updateExtraWork(extraWork: ExtraWork)

    // --- QUOTATIONS & ITEMS ---
    @Query("SELECT * FROM quotations ORDER BY date DESC")
    fun getAllQuotations(): Flow<List<Quotation>>

    @Query("SELECT * FROM quotation_items WHERE quotationId = :quotationId")
    fun getQuotationItems(quotationId: Long): Flow<List<QuotationItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuotation(quotation: Quotation): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuotations(quotations: List<Quotation>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuotationItems(items: List<QuotationItem>)

    @Update
    suspend fun updateQuotation(quotation: Quotation)

    // --- BILLS & ITEMS ---
    @Query("SELECT * FROM bills ORDER BY date DESC")
    fun getAllBills(): Flow<List<Bill>>

    @Query("SELECT * FROM bills WHERE siteId = :siteId ORDER BY date DESC")
    fun getBillsForSite(siteId: Long): Flow<List<Bill>>

    @Query("SELECT * FROM bill_items WHERE billId = :billId")
    fun getBillItems(billId: Long): Flow<List<BillItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBill(bill: Bill): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBills(bills: List<Bill>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBillItems(items: List<BillItem>)

    @Update
    suspend fun updateBill(bill: Bill)

    // --- AUDIT LOGS ---
    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC LIMIT 200")
    fun getAllAuditLogs(): Flow<List<AuditLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: AuditLog): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLogs(logs: List<AuditLog>)

    // --- APP SETTINGS ---
    @Query("SELECT * FROM app_settings")
    fun getAllSettings(): Flow<List<AppSetting>>

    @Query("SELECT value FROM app_settings WHERE `key` = :key LIMIT 1")
    suspend fun getSetting(key: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setSetting(setting: AppSetting)

    // --- CLEAR / RESET ---
    @Query("DELETE FROM users") suspend fun clearUsers()
    @Query("DELETE FROM parties") suspend fun clearParties()
    @Query("DELETE FROM party_transactions") suspend fun clearPartyTransactions()
    @Query("DELETE FROM sites") suspend fun clearSites()
    @Query("DELETE FROM site_work_items") suspend fun clearWorkItems()
    @Query("DELETE FROM site_measurements") suspend fun clearMeasurements()
    @Query("DELETE FROM site_progress") suspend fun clearProgress()
    @Query("DELETE FROM daily_site_closings") suspend fun clearDailyClosings()
    @Query("DELETE FROM labours") suspend fun clearLabours()
    @Query("DELETE FROM labour_attendance") suspend fun clearAttendance()
    @Query("DELETE FROM labour_transactions") suspend fun clearLabourTransactions()
    @Query("DELETE FROM tools") suspend fun clearTools()
    @Query("DELETE FROM tool_movements") suspend fun clearToolMovements()
    @Query("DELETE FROM tool_repairs") suspend fun clearToolRepairs()
    @Query("DELETE FROM expenses") suspend fun clearExpenses()
    @Query("DELETE FROM materials") suspend fun clearMaterials()
    @Query("DELETE FROM material_transactions") suspend fun clearMaterialTransactions()
    @Query("DELETE FROM suppliers") suspend fun clearSuppliers()
    @Query("DELETE FROM supplier_transactions") suspend fun clearSupplierTransactions()
    @Query("DELETE FROM extra_work") suspend fun clearExtraWork()
    @Query("DELETE FROM quotations") suspend fun clearQuotations()
    @Query("DELETE FROM quotation_items") suspend fun clearQuotationItems()
    @Query("DELETE FROM bills") suspend fun clearBills()
    @Query("DELETE FROM bill_items") suspend fun clearBillItems()
    @Query("DELETE FROM audit_logs") suspend fun clearAuditLogs()
}
