package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.data.dao.SiteKhataDao
import com.example.data.model.*

@Database(
    entities = [
        User::class,
        Party::class,
        PartyTransaction::class,
        Site::class,
        SiteWorkItem::class,
        SiteMeasurement::class,
        SiteProgress::class,
        DailySiteClosing::class,
        Labour::class,
        LabourAttendance::class,
        LabourTransaction::class,
        Tool::class,
        ToolMovement::class,
        ToolRepair::class,
        Expense::class,
        MaterialItem::class,
        MaterialTransaction::class,
        Supplier::class,
        SupplierTransaction::class,
        ExtraWork::class,
        Quotation::class,
        QuotationItem::class,
        Bill::class,
        BillItem::class,
        AuditLog::class,
        AppSetting::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun siteKhataDao(): SiteKhataDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sitekhata_database.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
