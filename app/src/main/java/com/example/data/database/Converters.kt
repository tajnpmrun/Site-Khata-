package com.example.data.database

import androidx.room.TypeConverter
import com.example.data.model.*

class Converters {
    @TypeConverter
    fun fromUserRole(value: UserRole?): String? = value?.name

    @TypeConverter
    fun toUserRole(value: String?): UserRole? = value?.let { enumValueOf<UserRole>(it) }

    @TypeConverter
    fun fromSiteStatus(value: SiteStatus?): String? = value?.name

    @TypeConverter
    fun toSiteStatus(value: String?): SiteStatus? = value?.let { enumValueOf<SiteStatus>(it) }

    @TypeConverter
    fun fromContractType(value: ContractType?): String? = value?.name

    @TypeConverter
    fun toContractType(value: String?): ContractType? = value?.let { enumValueOf<ContractType>(it) }

    @TypeConverter
    fun fromWorkCategory(value: WorkCategory?): String? = value?.name

    @TypeConverter
    fun toWorkCategory(value: String?): WorkCategory? = value?.let { enumValueOf<WorkCategory>(it) }

    @TypeConverter
    fun fromWorkUnit(value: WorkUnit?): String? = value?.name

    @TypeConverter
    fun toWorkUnit(value: String?): WorkUnit? = value?.let { enumValueOf<WorkUnit>(it) }

    @TypeConverter
    fun fromAttendanceStatus(value: AttendanceStatus?): String? = value?.name

    @TypeConverter
    fun toAttendanceStatus(value: String?): AttendanceStatus? = value?.let { enumValueOf<AttendanceStatus>(it) }

    @TypeConverter
    fun fromLabourSkill(value: LabourSkill?): String? = value?.name

    @TypeConverter
    fun toLabourSkill(value: String?): LabourSkill? = value?.let { enumValueOf<LabourSkill>(it) }

    @TypeConverter
    fun fromToolStatus(value: ToolStatus?): String? = value?.name

    @TypeConverter
    fun toToolStatus(value: String?): ToolStatus? = value?.let { enumValueOf<ToolStatus>(it) }

    @TypeConverter
    fun fromPaymentMode(value: PaymentMode?): String? = value?.name

    @TypeConverter
    fun toPaymentMode(value: String?): PaymentMode? = value?.let { enumValueOf<PaymentMode>(it) }

    @TypeConverter
    fun fromExtraWorkStatus(value: ExtraWorkStatus?): String? = value?.name

    @TypeConverter
    fun toExtraWorkStatus(value: String?): ExtraWorkStatus? = value?.let { enumValueOf<ExtraWorkStatus>(it) }

    @TypeConverter
    fun fromQuotationStatus(value: QuotationStatus?): String? = value?.name

    @TypeConverter
    fun toQuotationStatus(value: String?): QuotationStatus? = value?.let { enumValueOf<QuotationStatus>(it) }

    @TypeConverter
    fun fromBillStatus(value: BillStatus?): String? = value?.name

    @TypeConverter
    fun toBillStatus(value: String?): BillStatus? = value?.let { enumValueOf<BillStatus>(it) }
}
