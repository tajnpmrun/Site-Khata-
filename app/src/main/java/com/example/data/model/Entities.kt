package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// --- ENUMS ---

enum class UserRole(val displayName: String, val hindiName: String) {
    ADMIN("Owner / Admin", "मालिक / एडमिन"),
    ACCOUNTANT("Accountant", "मुनीम / अकाउंटेंट"),
    SUPERVISOR("Site Supervisor", "साइट सुपरवाइजर"),
    TOOL_MANAGER("Tool / Store Manager", "टूल / स्टोर मैनेजर")
}

enum class SiteStatus(val displayName: String, val colorHex: Long) {
    UPCOMING("Upcoming", 0xFF64748B),
    ACTIVE("Active", 0xFF0284C7),
    ON_HOLD("On Hold", 0xFFD97706),
    COMPLETED("Completed", 0xFF16A34A),
    CANCELLED("Cancelled", 0xFFDC2626)
}

enum class ContractType(val displayName: String) {
    LABOUR_CONTRACT("Labour Contract"),
    LABOUR_MATERIAL_CONTRACT("Labour + Material Contract"),
    FIXED_CONTRACT("Fixed Contract"),
    RATE_CONTRACT("Rate Contract")
}

enum class WorkCategory(val displayName: String) {
    TILE_INSTALLATION("Tile Installation"),
    MARBLE_INSTALLATION("Marble Installation"),
    GRANITE("Granite Fitting"),
    KOTA_STONE("Kota Stone"),
    FLOORING("Flooring"),
    WALL_TILES("Wall Tiles"),
    ELEVATION("Elevation Tiles"),
    STAIRCASS("Staircase"),
    SKIRTING("Skirting"),
    POLISHING("Polishing / Diamond Polish"),
    CUTTING("Groove Cutting & Moulding"),
    BATHROOM("Bathroom Tiling"),
    KITCHEN("Kitchen Platform & Dado"),
    OTHER("Other Masonry Work")
}

enum class WorkUnit(val symbol: String, val displayName: String) {
    SQ_FT("sq.ft", "Square Feet"),
    SQ_M("sq.m", "Square Meter"),
    RUNNING_FT("r.ft", "Running Feet"),
    RUNNING_M("r.m", "Running Meter"),
    NOS("nos", "Numbers/Pieces"),
    DAY("day", "Per Day"),
    JOB("job", "Lump sum Job")
}

enum class AttendanceStatus(val symbol: String, val displayName: String, val multiplier: Double) {
    FULL_DAY("P", "Full Day", 1.0),
    HALF_DAY("HD", "Half Day", 0.5),
    ABSENT("A", "Absent", 0.0),
    LEAVE("L", "Leave", 0.0),
    OVERTIME("OT", "Overtime Day", 1.0)
}

enum class LabourSkill(val displayName: String, val defaultRate: Double) {
    TILE_MASON("Tile Mason (कारीगर)", 950.0),
    MARBLE_MASON("Marble Mason (कारीगर)", 1050.0),
    GRANITE_FITTER("Granite Fitter", 1000.0),
    HELPER("Helper (मजदूर/हेल्पर)", 550.0),
    POLISHER("Polisher (घिसाई वाला)", 900.0),
    CUTTER("Cutter / Grinder", 850.0),
    SUPERVISOR("Site Supervisor", 1200.0),
    OTHER("Other Specialist", 700.0)
}

enum class ToolStatus(val displayName: String, val colorHex: Long) {
    AVAILABLE("Available in Store", 0xFF16A34A),
    ISSUED("Issued on Site", 0xFF0284C7),
    UNDER_REPAIR("Under Repair", 0xFFD97706),
    DAMAGED("Damaged", 0xFFDC2626),
    LOST("Lost", 0xFF991B1B),
    SCRAP("Scrap / Discarded", 0xFF64748B)
}

enum class PaymentMode(val displayName: String) {
    CASH("Cash (नकद)"),
    UPI("UPI / GPay / PhonePe"),
    BANK_TRANSFER("Bank Transfer / NEFT"),
    CHEQUE("Cheque"),
    OTHER("Other")
}

enum class ExtraWorkStatus(val displayName: String, val colorHex: Long) {
    DRAFT("Draft", 0xFF64748B),
    SUBMITTED("Submitted to Client", 0xFF0284C7),
    APPROVED("Approved", 0xFF16A34A),
    REJECTED("Rejected", 0xFFDC2626),
    BILLED("Billed in Invoice", 0xFF7C3AED)
}

enum class QuotationStatus(val displayName: String, val colorHex: Long) {
    DRAFT("Draft", 0xFF64748B),
    SENT("Sent to Client", 0xFF0284C7),
    APPROVED("Approved", 0xFF16A34A),
    REJECTED("Rejected", 0xFFDC2626),
    EXPIRED("Expired", 0xFF991B1B),
    CONVERTED("Converted to Site", 0xFF059669)
}

enum class BillStatus(val displayName: String, val colorHex: Long) {
    DRAFT("Draft", 0xFF64748B),
    SUBMITTED("Submitted", 0xFF0284C7),
    PARTIALLY_PAID("Partially Paid", 0xFFD97706),
    PAID("Fully Paid", 0xFF16A34A),
    OVERDUE("Overdue", 0xFFDC2626)
}

// --- DATABASE ENTITIES ---

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val username: String,
    val pin: String = "1234",
    val role: UserRole,
    val mobile: String = "",
    val assignedSiteId: Long? = null,
    val active: Boolean = true
)

@Entity(tableName = "parties")
data class Party(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val contactPerson: String = "",
    val mobile: String,
    val alternateMobile: String = "",
    val whatsapp: String = "",
    val email: String = "",
    val address: String = "",
    val gstNumber: String = "",
    val panNumber: String = "",
    val openingBalance: Double = 0.0,
    val creditLimit: Double = 0.0,
    val notes: String = "",
    val active: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "party_transactions")
data class PartyTransaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val partyId: Long,
    val siteId: Long? = null,
    val date: Long,
    val type: String, // "OPENING", "INVOICE", "EXTRA_WORK", "PAYMENT_RECEIPT", "CREDIT_NOTE", "DEBIT_NOTE", "ADJUSTMENT"
    val amount: Double,
    val isCredit: Boolean, // true = payment received (reduces receivable), false = billing/charge (increases receivable)
    val paymentMode: PaymentMode? = null,
    val referenceNo: String = "",
    val billId: Long? = null,
    val notes: String = "",
    val isVoided: Boolean = false,
    val voidReason: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "sites")
data class Site(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val code: String, // e.g. SK-SITE-101
    val partyId: Long,
    val address: String,
    val googleMapsUrl: String = "",
    val siteContactPerson: String = "",
    val contactNumber: String = "",
    val supervisorId: Long? = null,
    val supervisorName: String = "",
    val startDate: Long,
    val expectedCompletionDate: Long,
    val actualCompletionDate: Long? = null,
    val status: SiteStatus = SiteStatus.ACTIVE,
    val contractType: ContractType = ContractType.LABOUR_CONTRACT,
    val estimatedContractValue: Double = 0.0,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "site_work_items")
data class SiteWorkItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val siteId: Long,
    val description: String,
    val category: WorkCategory,
    val location: String = "", // e.g. "Master Bed Flooring"
    val quantity: Double,
    val unit: WorkUnit,
    val rate: Double,
    val amount: Double, // quantity * rate
    val taxRate: Double = 0.0,
    val completedQuantity: Double = 0.0,
    val notes: String = ""
)

@Entity(tableName = "site_measurements")
data class SiteMeasurement(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val siteId: Long,
    val workItemId: Long? = null,
    val areaName: String, // e.g. "Living Room Floor", "Bathroom 1 Wall"
    val length: Double,
    val width: Double,
    val height: Double = 0.0,
    val deductionLength: Double = 0.0,
    val deductionWidth: Double = 0.0,
    val calculatedArea: Double,
    val unit: WorkUnit = WorkUnit.SQ_FT,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "site_progress")
data class SiteProgress(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val siteId: Long,
    val date: Long,
    val floor: String = "",
    val roomArea: String = "",
    val category: WorkCategory,
    val workItemId: Long? = null,
    val completedQuantity: Double,
    val unit: WorkUnit,
    val description: String = "",
    val remarks: String = "",
    val photosCount: Int = 0,
    val photosUris: String = "", // Comma separated or photo indicator
    val supervisorId: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_site_closings")
data class DailySiteClosing(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val siteId: Long,
    val date: Long, // Start of day timestamp
    val labourCount: Int,
    val totalLabourCost: Double,
    val totalExpenses: Double,
    val completedWorkSummary: String,
    val toolsOnSiteSummary: String,
    val remarks: String,
    val isClosed: Boolean = true,
    val closedByUserId: Long,
    val closedByUserName: String,
    val closedAt: Long = System.currentTimeMillis(),
    val isReopened: Boolean = false,
    val reopenedReason: String = ""
)

@Entity(tableName = "labours")
data class Labour(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val labourCode: String, // e.g. LBR-01
    val name: String,
    val photoUri: String = "",
    val mobile: String,
    val alternateMobile: String = "",
    val address: String = "",
    val skill: LabourSkill,
    val joiningDate: Long = System.currentTimeMillis(),
    val employmentType: String = "Direct Labour", // Direct Labour, Contractor Labour, Monthly Staff
    val defaultDailyRate: Double,
    val halfDayRate: Double = defaultDailyRate / 2,
    val overtimeRatePerHour: Double = defaultDailyRate / 8,
    val openingBalance: Double = 0.0, // Positive = we owe them, Negative = advance owed to us
    val notes: String = "",
    val active: Boolean = true
)

@Entity(tableName = "labour_attendance")
data class LabourAttendance(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: Long, // Start of day timestamp
    val siteId: Long,
    val labourId: Long,
    val status: AttendanceStatus,
    val dailyRateSnapshot: Double,
    val overtimeHours: Double = 0.0,
    val overtimeRateSnapshot: Double = 0.0,
    val overtimeAmount: Double = 0.0,
    val extraAllowance: Double = 0.0,
    val deduction: Double = 0.0,
    val totalPayable: Double, // (dailyRateSnapshot * multiplier) + overtimeAmount + extraAllowance - deduction
    val remarks: String = "",
    val markedByUserId: Long = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "labour_transactions")
data class LabourTransaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val labourId: Long,
    val siteId: Long? = null,
    val date: Long,
    val type: String, // "OPENING", "WAGE_EARNED", "OVERTIME", "BONUS", "ALLOWANCE", "ADVANCE", "PAYMENT", "DEDUCTION", "ADJUSTMENT"
    val amount: Double,
    val isPayableToLabour: Boolean, // true = increases our debt to labour (wage/overtime/allowance), false = payment/advance made (reduces debt)
    val paymentMode: PaymentMode? = null,
    val referenceNo: String = "",
    val notes: String = "",
    val isVoided: Boolean = false,
    val voidReason: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tools")
data class Tool(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val toolCode: String, // e.g. TL-101
    val name: String,
    val category: String, // e.g. "Tile Cutter", "Marble Cutter", "Polishing Machine", "Grinder", "Laser Level", "Drill"
    val brand: String = "",
    val model: String = "",
    val serialNumber: String = "",
    val purchaseDate: Long = System.currentTimeMillis(),
    val purchasePrice: Double = 0.0,
    val supplierName: String = "",
    val warrantyExpiry: Long? = null,
    val maintenanceIntervalDays: Int = 60,
    val status: ToolStatus = ToolStatus.AVAILABLE,
    val condition: String = "Good", // Good, Needs Service, Fair, Damaged
    val storageLocation: String = "Main Warehouse",
    val currentSiteId: Long? = null,
    val currentSiteName: String = "",
    val currentHolderName: String = "",
    val lastServiceDate: Long? = null,
    val nextServiceDate: Long? = null,
    val notes: String = "",
    val active: Boolean = true
)

@Entity(tableName = "tool_movements")
data class ToolMovement(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val toolId: Long,
    val siteId: Long,
    val siteName: String,
    val issuedToPerson: String,
    val issueDate: Long,
    val expectedReturnDate: Long,
    val issueCondition: String = "Good",
    val issueRemarks: String = "",
    val returnDate: Long? = null,
    val returnCondition: String? = null,
    val damageFound: Boolean = false,
    val damageDescription: String = "",
    val returnRemarks: String = "",
    val isReturned: Boolean = false,
    val issuedByUserId: Long = 0,
    val returnedByUserId: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tool_repairs")
data class ToolRepair(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val repairJobNo: String, // e.g. REP-2026-01
    val toolId: Long,
    val toolName: String,
    val complaint: String,
    val problemDescription: String = "",
    val repairVendor: String,
    val sentDate: Long,
    val estimatedCost: Double = 0.0,
    val actualCost: Double = 0.0,
    val partsChanged: String = "",
    val warrantyAfterRepair: String = "",
    val expectedReturnDate: Long,
    val receivedDate: Long? = null,
    val repairStatus: String = "Sent for Repair", // Reported, Sent for Repair, Repairing, Ready, Received, Cannot Repair
    val linkedSiteId: Long? = null, // If repair cost charged to site
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: Long,
    val category: String, // Labour, Transport, Petrol, Diesel, Loading, Food, Tool Repair, Consumables, Material, Rent, Site Expense, Office, Misc
    val amount: Double,
    val siteId: Long? = null,
    val labourId: Long? = null,
    val toolId: Long? = null,
    val supplierId: Long? = null,
    val paymentMode: PaymentMode = PaymentMode.CASH,
    val description: String,
    val billNumber: String = "",
    val enteredByUserName: String = "Admin",
    val isVoided: Boolean = false,
    val voidReason: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "materials")
data class MaterialItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String, // Tile Adhesive, Cement, Epoxy, Spacer, Waterproofing, Cutting Blade, Polishing Pad
    val unit: String, // Bag, Kg, Pcs, Box, Ltr
    val supplierName: String = "",
    val currentStock: Double = 0.0,
    val avgPurchasePrice: Double = 0.0,
    val minAlertStock: Double = 5.0
)

@Entity(tableName = "material_transactions")
data class MaterialTransaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val materialId: Long,
    val siteId: Long? = null,
    val date: Long,
    val type: String, // "PURCHASE", "SITE_DELIVERY", "USED_AT_SITE", "RETURN_TO_STORE", "WASTAGE"
    val quantity: Double,
    val unitPrice: Double = 0.0,
    val totalAmount: Double = 0.0,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "suppliers")
data class Supplier(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val contactPerson: String = "",
    val mobile: String,
    val address: String = "",
    val gstNumber: String = "",
    val openingBalance: Double = 0.0, // Positive = we owe supplier
    val notes: String = "",
    val active: Boolean = true
)

@Entity(tableName = "supplier_transactions")
data class SupplierTransaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val supplierId: Long,
    val siteId: Long? = null,
    val date: Long,
    val type: String, // "PURCHASE", "PAYMENT", "RETURN", "DEBIT_ADJUSTMENT", "CREDIT_ADJUSTMENT"
    val amount: Double,
    val isPayableToSupplier: Boolean, // true = bill received (we owe more), false = payment made (we owe less)
    val paymentMode: PaymentMode? = null,
    val invoiceNo: String = "",
    val notes: String = "",
    val isVoided: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "extra_work")
data class ExtraWork(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val siteId: Long,
    val date: Long,
    val description: String,
    val location: String = "",
    val quantity: Double,
    val unit: WorkUnit,
    val rate: Double,
    val amount: Double, // quantity * rate
    val requestedBy: String = "Client / Site Engineer",
    val status: ExtraWorkStatus = ExtraWorkStatus.DRAFT,
    val approvalDate: Long? = null,
    val approvalNotes: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quotations")
data class Quotation(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val quotationNo: String, // e.g. QT-2026-001
    val partyId: Long,
    val partyName: String,
    val siteName: String = "",
    val date: Long,
    val validUntilDate: Long,
    val subtotal: Double,
    val discount: Double = 0.0,
    val taxGst: Double = 0.0,
    val totalAmount: Double,
    val termsAndConditions: String = "1. 50% Advance with work order.\n2. Running payment as per measurement.\n3. Tile/Marble breakage responsibility by client if supplied by client.",
    val status: QuotationStatus = QuotationStatus.DRAFT,
    val notes: String = "",
    val convertedSiteId: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quotation_items")
data class QuotationItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val quotationId: Long,
    val description: String,
    val category: WorkCategory,
    val areaLocation: String = "",
    val quantity: Double,
    val unit: WorkUnit,
    val rate: Double,
    val amount: Double
)

@Entity(tableName = "bills")
data class Bill(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val billNo: String, // e.g. INV-2026-001 or RA-01
    val siteId: Long,
    val siteName: String,
    val partyId: Long,
    val partyName: String,
    val billType: String = "RUNNING_BILL", // RUNNING_BILL, FINAL_BILL, TAX_INVOICE
    val billingPeriod: String = "March 2026",
    val date: Long,
    val dueDate: Long,
    val subtotalCurrent: Double,
    val previousBilledAmount: Double = 0.0,
    val approvedExtraWorkAmount: Double = 0.0,
    val retentionAmount: Double = 0.0, // e.g. 5% retention
    val tdsAmount: Double = 0.0,
    val gstAmount: Double = 0.0,
    val advanceAdjusted: Double = 0.0,
    val netBillAmount: Double,
    val amountPaid: Double = 0.0,
    val status: BillStatus = BillStatus.DRAFT,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "bill_items")
data class BillItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val billId: Long,
    val workItemId: Long? = null,
    val description: String,
    val category: WorkCategory,
    val contractedQuantity: Double,
    val previousQuantity: Double,
    val currentQuantity: Double,
    val totalCompletedQuantity: Double,
    val unit: WorkUnit,
    val rate: Double,
    val currentAmount: Double
)

@Entity(tableName = "audit_logs")
data class AuditLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val userName: String,
    val userRole: String,
    val action: String, // "CREATED", "UPDATED", "VOIDED", "REOPENED", "DELETED"
    val module: String, // "ATTENDANCE", "LABOUR_PAYMENT", "PARTY_RECEIPT", "DAILY_CLOSING", "TOOL_ISSUE", "BILLING"
    val recordSummary: String,
    val oldValue: String = "",
    val newValue: String = ""
)

@Entity(tableName = "app_settings")
data class AppSetting(
    @PrimaryKey val key: String,
    val value: String
)
