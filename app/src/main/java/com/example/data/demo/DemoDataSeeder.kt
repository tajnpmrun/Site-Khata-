package com.example.data.demo

import com.example.data.dao.SiteKhataDao
import com.example.data.model.*
import com.example.service.Formatters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object DemoDataSeeder {

    suspend fun seedAllDataIfEmpty(dao: SiteKhataDao) = withContext(Dispatchers.IO) {
        // Check if settings or parties already seeded
        val existingSetting = dao.getSetting("demo_data_seeded")
        if (existingSetting == "true") return@withContext

        dao.clearUsers()
        dao.clearParties()
        dao.clearPartyTransactions()
        dao.clearSites()
        dao.clearWorkItems()
        dao.clearMeasurements()
        dao.clearProgress()
        dao.clearDailyClosings()
        dao.clearLabours()
        dao.clearAttendance()
        dao.clearLabourTransactions()
        dao.clearTools()
        dao.clearToolMovements()
        dao.clearToolRepairs()
        dao.clearExpenses()
        dao.clearMaterials()
        dao.clearMaterialTransactions()
        dao.clearSuppliers()
        dao.clearSupplierTransactions()
        dao.clearExtraWork()
        dao.clearQuotations()
        dao.clearQuotationItems()
        dao.clearBills()
        dao.clearBillItems()
        dao.clearAuditLogs()

        val now = System.currentTimeMillis()
        val today = Formatters.getStartOfDay(now)
        val oneDay = 24 * 60 * 60 * 1000L

        // 1. App Settings
        dao.setSetting(AppSetting("app_name", "SiteKhata"))
        dao.setSetting(AppSetting("company_name", "Shree Ganesh Tiles & Marble Works"))
        dao.setSetting(AppSetting("company_address", "Plot No. 42, Marble Market, Ring Road, Surat, Gujarat"))
        dao.setSetting(AppSetting("company_mobile", "+91 98765 43210"))
        dao.setSetting(AppSetting("company_gst", "24AAACG1234F1Z5"))
        dao.setSetting(AppSetting("currency_symbol", "₹"))
        dao.setSetting(AppSetting("enable_gst", "true"))
        dao.setSetting(AppSetting("enable_materials", "true"))
        dao.setSetting(AppSetting("enable_suppliers", "true"))
        dao.setSetting(AppSetting("enable_measurements", "true"))
        dao.setSetting(AppSetting("enable_extra_work", "true"))
        dao.setSetting(AppSetting("language", "en"))
        dao.setSetting(AppSetting("demo_data_seeded", "true"))

        // 2. Users / Roles
        val users = listOf(
            User(1, "Ramesh Bhai Patel", "owner", "1234", UserRole.ADMIN, "+91 98765 43210"),
            User(2, "Hitesh Joshi", "accountant", "1234", UserRole.ACCOUNTANT, "+91 98251 11223"),
            User(3, "Mukesh Sharma (Supervisor)", "supervisor", "1234", UserRole.SUPERVISOR, "+91 94280 44556", assignedSiteId = 1),
            User(4, "Dinesh Prajapati (Store)", "tools", "1234", UserRole.TOOL_MANAGER, "+91 97240 77889")
        )
        dao.insertUsers(users)

        // 3. 5 Parties / Clients
        val parties = listOf(
            Party(1, "Royal Heights Developers", "Vikram Shah (Project Head)", "+91 98250 12345", "+91 98250 12346", "+91 98250 12345", "vikram@royalheights.com", "Near Iscon Mall, SG Highway, Ahmedabad", "24AABCR1234P1Z2", "AABCR1234P", 150000.0, 5000000.0, "Premium luxury residential towers"),
            Party(2, "Oberoi Realty & Villas", "Rajesh Oberoi", "+91 98980 23456", "", "+91 98980 23456", "rajesh@oberoivillas.in", "Bungalow #14, Royal Greens, VIP Road, Surat", "24AAOBO5678Q1Z1", "AAOBO5678Q", 0.0, 3000000.0, "High-end bespoke Italian marble projects"),
            Party(3, "Mehta Luxury Interiors", "Ar. Sneha Mehta", "+91 97123 34567", "", "+91 97123 34567", "sneha@mehtainteriors.com", "402 Design Hub, Althan, Surat", "", "", 45000.0, 1500000.0, "Architectural interior finishing & dado"),
            Party(4, "Sai Heritage Infrastructure", "Pravin Bhai Desai", "+91 94261 45678", "+91 94261 45679", "+91 94261 45678", "pravin@saiheritage.com", "Sai Square, Katargam, Surat", "24AABCS9988D1Z9", "AABCS9988D", 220000.0, 4000000.0, "Commercial showrooms and banquet halls"),
            Party(5, "Patel Commercial Hub", "Kirit Patel", "+91 98244 56789", "", "+91 98244 56789", "kirit@patelhub.in", "Ring Road Textile Market Area, Surat", "24AABCP4455K1Z4", "AABCP4455K", 80000.0, 2000000.0, "Shopping complex flooring & staircases")
        )
        dao.insertParties(parties)

        // 4. 8 Sites
        val sites = listOf(
            Site(1, "Godrej Emerald Penthouse (Italian Marble)", "SK-SITE-101", 1, "Tower A, 18th Floor, Godrej Emerald, Dumas Road, Surat", "https://maps.google.com/?q=21.15,72.78", "Suresh Bhai (Site Eng.)", "+91 98251 99001", 3, "Mukesh Sharma (Supervisor)", today - (45 * oneDay), today + (30 * oneDay), null, SiteStatus.ACTIVE, ContractType.LABOUR_CONTRACT, 680000.0, "Dyna Classico Italian marble book match installation"),
            Site(2, "Oberoi Prestige Villa 12 (Bespoke Tile & Marble)", "SK-SITE-102", 2, "Plot 12, Royal Palm Villas, Dumas Road, Surat", "https://maps.google.com/?q=21.14,72.77", "Rajesh Oberoi", "+91 98980 23456", 3, "Mukesh Sharma (Supervisor)", today - (30 * oneDay), today + (20 * oneDay), null, SiteStatus.ACTIVE, ContractType.LABOUR_MATERIAL_CONTRACT, 1250000.0, "Full villa 4BHK flooring, elevation stone and bathrooms"),
            Site(3, "Phoenix Food Court & Common Corridor", "SK-SITE-103", 4, "Phoenix Central Mall, VIP Road, Surat", "", "Jitendra (Mall Admin)", "+91 98255 33221", 3, "Mukesh Sharma", today - (15 * oneDay), today + (15 * oneDay), null, SiteStatus.ACTIVE, ContractType.RATE_CONTRACT, 890000.0, "Heavy duty 600x1200 full body vitrified tiles"),
            Site(4, "Mehta Designer Flat 401 (G+2 Duplex)", "SK-SITE-104", 3, "Aakash residency, Citylight, Surat", "", "Sneha Mehta", "+91 97123 34567", 3, "Mukesh Sharma", today - (60 * oneDay), today - (5 * oneDay), today - (5 * oneDay), SiteStatus.COMPLETED, ContractType.LABOUR_CONTRACT, 340000.0, "Wooden look tiles + Moroccan bathroom tiling"),
            Site(5, "Grand Hyatt Banquet Lobby (Granite & Inlay)", "SK-SITE-105", 4, "Opp. Airport, Dumas Road, Surat", "", "Mohan Lal", "+91 98250 88776", 3, "Mukesh Sharma", today - (20 * oneDay), today + (45 * oneDay), null, SiteStatus.ACTIVE, ContractType.FIXED_CONTRACT, 1550000.0, "Black Galaxy granite + waterjet marble pattern lobby"),
            Site(6, "Sai Heritage 8 Showroom Staircases", "SK-SITE-106", 4, "Sai Square, Katargam, Surat", "", "Bhavin", "+91 94261 45678", 3, "Mukesh Sharma", today - (10 * oneDay), today + (25 * oneDay), null, SiteStatus.ACTIVE, ContractType.RATE_CONTRACT, 420000.0, "Moulded granite steps with brass strips and riser"),
            Site(7, "Patel Textile Hub Basement & Ramp (Kota Stone)", "SK-SITE-107", 5, "Ring Road, Surat", "", "Dharmesh", "+91 98244 56789", 3, "Mukesh Sharma", today - (5 * oneDay), today + (40 * oneDay), null, SiteStatus.ACTIVE, ContractType.LABOUR_CONTRACT, 510000.0, "Mirror polished green kota stone flooring"),
            Site(8, "Dream City 3BHK Sample Flat", "SK-SITE-108", 1, "Dream City, Khajod, Surat", "", "Naveen", "+91 98250 12345", 3, "Mukesh Sharma", today + (10 * oneDay), today + (35 * oneDay), null, SiteStatus.UPCOMING, ContractType.LABOUR_CONTRACT, 180000.0, "Fast-track sample flat work")
        )
        dao.insertSites(sites)

        // 5. Site Work Items (Detailed contractor scope)
        val workItems = listOf(
            SiteWorkItem(1, 1, "Italian Marble Flooring with Paper Joint & Mirror Polish", WorkCategory.MARBLE_INSTALLATION, "Drawing Room & Living Area", 2400.0, WorkUnit.SQ_FT, 140.0, 336000.0, 0.0, 1850.0, "Dyna Italian marble with epoxy filling"),
            SiteWorkItem(2, 1, "Italian Marble Staircase with Half Round Moulding", WorkCategory.STAIRCASS, "Internal Duplex Staircase", 380.0, WorkUnit.RUNNING_FT, 220.0, 83600.0, 0.0, 300.0, "Full bullnose moulding with groove"),
            SiteWorkItem(3, 1, "Bathroom Wall Cladding (800x1600mm GVT Tiles)", WorkCategory.BATHROOM, "Master + 3 Guest Bathrooms", 1850.0, WorkUnit.SQ_FT, 65.0, 120250.0, 0.0, 1400.0, "Mitered 45 degree corner joints"),
            SiteWorkItem(4, 1, "Italian Marble Diamond Polishing (8-Cut System)", WorkCategory.POLISHING, "All Living & Passage Floors", 2400.0, WorkUnit.SQ_FT, 45.0, 108000.0, 0.0, 1200.0, "Silicate densifier & crystal polish"),
            SiteWorkItem(5, 2, "Full Body Slab Flooring 1200x2400mm", WorkCategory.FLOORING, "Ground & First Floor Living", 4500.0, WorkUnit.SQ_FT, 85.0, 382500.0, 0.0, 3200.0, "2mm spacer with epoxy grout"),
            SiteWorkItem(6, 2, "Exterior Elevation Stone Cladding (Dry Cladding)", WorkCategory.ELEVATION, "Front Facade & Main Porch", 1600.0, WorkUnit.SQ_FT, 190.0, 304000.0, 0.0, 1100.0, "SS clamps and anchor bolts"),
            SiteWorkItem(7, 3, "Vitrified Tile Flooring 600x1200mm", WorkCategory.FLOORING, "Food Court Hall", 6800.0, WorkUnit.SQ_FT, 42.0, 285600.0, 0.0, 4900.0, "High traffic adhesive")
        )
        dao.insertWorkItems(workItems)

        // 6. 25 Labourers (Realistic Indian construction names, skills, rates)
        val labours = listOf(
            Labour(1, "LBR-01", "Salim Khan", "", "+91 98790 11001", "", "Katargam, Surat", LabourSkill.MARBLE_MASON, today - (180 * oneDay), "Direct Labour", 1100.0, 550.0, 150.0, 4500.0, "Master craftsman for Italian marble"),
            Labour(2, "LBR-02", "Irfan Mansoori", "", "+91 98790 11002", "", "Katargam, Surat", LabourSkill.MARBLE_MASON, today - (180 * oneDay), "Direct Labour", 1050.0, 525.0, 140.0, 3200.0, "Italian marble book-match specialist"),
            Labour(3, "LBR-03", "Raju Prajapati", "", "+91 98790 11003", "", "Limbayat, Surat", LabourSkill.TILE_MASON, today - (120 * oneDay), "Direct Labour", 950.0, 475.0, 125.0, 2800.0, "Big slab 1200x2400 specialist"),
            Labour(4, "LBR-04", "Dinesh Kumar (Mistri)", "", "+91 98790 11004", "", "Amroli, Surat", LabourSkill.TILE_MASON, today - (150 * oneDay), "Direct Labour", 950.0, 475.0, 125.0, 1900.0, "Bathroom wall tile miter expert"),
            Labour(5, "LBR-05", "Mukesh Bhati", "", "+91 98790 11005", "", "Dindoli, Surat", LabourSkill.GRANITE_FITTER, today - (90 * oneDay), "Direct Labour", 1000.0, 500.0, 130.0, 5200.0, "Kitchen counter & staircase moulding"),
            Labour(6, "LBR-06", "Bablu Yadav", "", "+91 98790 11006", "", "Pandeshara, Surat", LabourSkill.POLISHER, today - (200 * oneDay), "Direct Labour", 900.0, 450.0, 120.0, 3500.0, "Italian marble diamond polishing master"),
            Labour(7, "LBR-07", "Rameshwar Sen", "", "+91 98790 11007", "", "Pandeshara, Surat", LabourSkill.POLISHER, today - (160 * oneDay), "Direct Labour", 850.0, 425.0, 110.0, 2100.0, "Kota & granite polishing"),
            Labour(8, "LBR-08", "Santosh Nishad", "", "+91 98790 11008", "", "Sachin, Surat", LabourSkill.CUTTER, today - (100 * oneDay), "Direct Labour", 850.0, 425.0, 110.0, 1500.0, "Chamfer cutting & bullnose moulding"),
            Labour(9, "LBR-09", "Chhotu Lal", "", "+91 98790 11009", "", "Udhna, Surat", LabourSkill.HELPER, today - (60 * oneDay), "Direct Labour", 550.0, 275.0, 70.0, 800.0, "Slurry mixing and tile handling"),
            Labour(10, "LBR-10", "Ram Kumar Paswan", "", "+91 98790 11010", "", "Udhna, Surat", LabourSkill.HELPER, today - (60 * oneDay), "Direct Labour", 550.0, 275.0, 70.0, 1100.0, "Heavy slab carrying & cleaning"),
            Labour(11, "LBR-11", "Sonu Vishwakarma", "", "+91 98790 11011", "", "Katargam, Surat", LabourSkill.TILE_MASON, today - (90 * oneDay), "Direct Labour", 950.0, 475.0, 125.0, 3100.0, "Elevation tiles & adhesive fitting"),
            Labour(12, "LBR-12", "Mohd. Shakeel", "", "+91 98790 11012", "", "Rander, Surat", LabourSkill.MARBLE_MASON, today - (140 * oneDay), "Direct Labour", 1050.0, 525.0, 140.0, 4800.0, "Staircase and risers specialist"),
            Labour(13, "LBR-13", "Arun Maurya", "", "+91 98790 11013", "", "Limbayat, Surat", LabourSkill.HELPER, today - (45 * oneDay), "Direct Labour", 550.0, 275.0, 70.0, 600.0, "Epoxy grouting helper"),
            Labour(14, "LBR-14", "Deepak Solanki", "", "+91 98790 11014", "", "Godadara, Surat", LabourSkill.CUTTER, today - (80 * oneDay), "Direct Labour", 850.0, 425.0, 110.0, 2400.0, "45-degree bevel cutter"),
            Labour(15, "LBR-15", "Vinod Chauhan", "", "+91 98790 11015", "", "Dindoli, Surat", LabourSkill.TILE_MASON, today - (110 * oneDay), "Direct Labour", 950.0, 475.0, 125.0, 1900.0, "Moroccan & pattern tiling"),
            Labour(16, "LBR-16", "Sunil Gaund", "", "+91 98790 11016", "", "Sachin, Surat", LabourSkill.HELPER, today - (50 * oneDay), "Direct Labour", 550.0, 275.0, 70.0, 950.0, "Material unloading & shifting"),
            Labour(17, "LBR-17", "Gopal Sharma", "", "+91 98790 11017", "", "Katargam, Surat", LabourSkill.GRANITE_FITTER, today - (130 * oneDay), "Direct Labour", 1000.0, 500.0, 130.0, 4100.0, "Counter top waterfall edges"),
            Labour(18, "LBR-18", "Naresh Rawal", "", "+91 98790 11018", "", "Amroli, Surat", LabourSkill.POLISHER, today - (75 * oneDay), "Direct Labour", 900.0, 450.0, 120.0, 2700.0, "Wall marble polishing"),
            Labour(19, "LBR-19", "Pappu Mandal", "", "+91 98790 11019", "", "Pandeshara, Surat", LabourSkill.HELPER, today - (40 * oneDay), "Direct Labour", 550.0, 275.0, 70.0, 500.0, "Helper"),
            Labour(20, "LBR-20", "Abdul Razzaq", "", "+91 98790 11020", "", "Rander, Surat", LabourSkill.MARBLE_MASON, today - (95 * oneDay), "Direct Labour", 1050.0, 525.0, 140.0, 3900.0, "Inlay work & border strips"),
            Labour(21, "LBR-21", "Manoj Kewat", "", "+91 98790 11021", "", "Limbayat, Surat", LabourSkill.HELPER, today - (30 * oneDay), "Direct Labour", 550.0, 275.0, 70.0, 750.0, "Helper"),
            Labour(22, "LBR-22", "Rupesh Suthar", "", "+91 98790 11022", "", "Citylight, Surat", LabourSkill.SUPERVISOR, today - (250 * oneDay), "Monthly Staff", 1300.0, 650.0, 160.0, 6000.0, "Senior layout supervisor"),
            Labour(23, "LBR-23", "Shyam Sundar", "", "+91 98790 11023", "", "Katargam, Surat", LabourSkill.TILE_MASON, today - (70 * oneDay), "Direct Labour", 950.0, 475.0, 125.0, 2200.0, "Subway and mosaic tiles"),
            Labour(24, "LBR-24", "Javed Ansari", "", "+91 98790 11024", "", "Udhna, Surat", LabourSkill.CUTTER, today - (85 * oneDay), "Direct Labour", 850.0, 425.0, 110.0, 1800.0, "Precision water cutting"),
            Labour(25, "LBR-25", "Vikas Bharati", "", "+91 98790 11025", "", "Dindoli, Surat", LabourSkill.HELPER, today - (20 * oneDay), "Direct Labour", 550.0, 275.0, 70.0, 400.0, "General helper")
        )
        dao.insertLabours(labours)

        // 7. Today's and Yesterday's Attendance
        val attendances = mutableListOf<LabourAttendance>()
        val todayActiveLabours = listOf(
            Pair(1L, 1L), Pair(2L, 1L), Pair(6L, 1L), Pair(8L, 1L), Pair(9L, 1L), Pair(10L, 1L), // Site 1 (Godrej Emerald)
            Pair(3L, 2L), Pair(4L, 2L), Pair(11L, 2L), Pair(13L, 2L), Pair(14L, 2L), // Site 2 (Oberoi Villa)
            Pair(5L, 3L), Pair(7L, 3L), Pair(15L, 3L), Pair(16L, 3L), Pair(17L, 3L)  // Site 3 (Phoenix Mall)
        )

        todayActiveLabours.forEach { (labourId, siteId) ->
            val labour = labours.first { it.id == labourId }
            attendances.add(
                LabourAttendance(
                    date = today,
                    siteId = siteId,
                    labourId = labourId,
                    status = AttendanceStatus.FULL_DAY,
                    dailyRateSnapshot = labour.defaultDailyRate,
                    overtimeHours = if (labourId == 1L || labourId == 3L) 2.0 else 0.0,
                    overtimeRateSnapshot = labour.overtimeRatePerHour,
                    overtimeAmount = if (labourId == 1L || labourId == 3L) 2.0 * labour.overtimeRatePerHour else 0.0,
                    extraAllowance = if (labourId == 1L) 100.0 else 0.0,
                    deduction = 0.0,
                    totalPayable = labour.defaultDailyRate + (if (labourId == 1L || labourId == 3L) 2.0 * labour.overtimeRatePerHour else 0.0) + (if (labourId == 1L) 100.0 else 0.0),
                    remarks = "Marked by Supervisor Mukesh"
                )
            )
        }
        dao.insertAttendanceList(attendances)

        // 8. 30 Tools & Machinery (Contractor inventory)
        val tools = listOf(
            Tool(1, "TL-101", "Sigma 128cm Tile Cutter (Manual)", "Tile Cutter", "Sigma", "3D4M Series 4", "SG-8841", today - (120 * oneDay), 38500.0, "Apex Tools Surat", today + (240 * oneDay), 90, ToolStatus.ISSUED, "Good", "Site 1", 1, "Godrej Emerald Penthouse", "Salim Khan"),
            Tool(2, "TL-102", "Rubi TZ-1300 Tile Cutter Heavy", "Tile Cutter", "Rubi", "TZ-1300 Pro", "RB-9921", today - (200 * oneDay), 48000.0, "Apex Tools Surat", today + (160 * oneDay), 90, ToolStatus.ISSUED, "Good", "Site 2", 2, "Oberoi Prestige Villa 12", "Raju Prajapati"),
            Tool(3, "TL-103", "Bosch GDC 120 Marble Cutter 4-inch", "Marble Cutter", "Bosch", "GDC 120 Professional", "BS-1102", today - (90 * oneDay), 3200.0, "Surat Power Tools", today + (270 * oneDay), 60, ToolStatus.ISSUED, "Good", "Site 1", 1, "Godrej Emerald Penthouse", "Irfan Mansoori"),
            Tool(4, "TL-104", "Bosch GDC 120 Marble Cutter 4-inch", "Marble Cutter", "Bosch", "GDC 120 Professional", "BS-1103", today - (90 * oneDay), 3200.0, "Surat Power Tools", today + (270 * oneDay), 60, ToolStatus.AVAILABLE, "Good", "Main Warehouse"),
            Tool(5, "TL-105", "Makita 5-inch Angle Grinder (9558HN)", "Grinder", "Makita", "9558HN", "MK-4421", today - (140 * oneDay), 4200.0, "Surat Power Tools", today + (220 * oneDay), 60, ToolStatus.ISSUED, "Good", "Site 3", 3, "Phoenix Food Court", "Santosh Nishad"),
            Tool(6, "TL-106", "DeWalt 4-inch Heavy Angle Grinder", "Grinder", "DeWalt", "DW801", "DW-5510", today - (150 * oneDay), 4400.0, "National Machinery", today + (210 * oneDay), 60, ToolStatus.AVAILABLE, "Good", "Main Warehouse"),
            Tool(7, "TL-107", "Klindex Floor Polishing Machine (Single Disc)", "Polishing Machine", "Klindex", "Levighetor 640", "KL-9901", today - (300 * oneDay), 145000.0, "Stone Care India", today + (60 * oneDay), 30, ToolStatus.ISSUED, "Good", "Site 1", 1, "Godrej Emerald Penthouse", "Bablu Yadav"),
            Tool(8, "TL-108", "Surie Polex Diamond Floor Polisher", "Polishing Machine", "Surie Polex", "SP-450", "SP-2281", today - (180 * oneDay), 85000.0, "Stone Care India", today + (180 * oneDay), 45, ToolStatus.UNDER_REPAIR, "Bearing noise", "Sai Rewinding & Repair", notes = "Sent for motor armature rewinding"),
            Tool(9, "TL-109", "Huepar 4D 16-Line Green Laser Level", "Laser Level", "Huepar", "904DG 360", "HP-7711", today - (80 * oneDay), 12500.0, "Apex Tools Surat", today + (280 * oneDay), 90, ToolStatus.ISSUED, "Good", "Site 1", 1, "Godrej Emerald Penthouse", "Mukesh Sharma"),
            Tool(10, "TL-110", "Bosch GLL 3-80 Professional Laser Level", "Laser Level", "Bosch", "GLL 3-80 G", "BS-8832", today - (160 * oneDay), 22000.0, "Surat Power Tools", today + (200 * oneDay), 90, ToolStatus.ISSUED, "Good", "Site 2", 2, "Oberoi Prestige Villa 12", "Rupesh Suthar"),
            Tool(11, "TL-111", "Bosch GBH 2-26 DRE Rotary Hammer Drill", "Drill", "Bosch", "GBH 2-26 DRE", "BS-3341", today - (110 * oneDay), 8800.0, "Surat Power Tools", today + (250 * oneDay), 90, ToolStatus.AVAILABLE, "Good", "Main Warehouse"),
            Tool(12, "TL-112", "Tile Vibration Machine with Suction 21V", "Tile Vibrator", "DongCheng", "DFF-21V", "DC-6612", today - (60 * oneDay), 5800.0, "Surat Power Tools", today + (300 * oneDay), 60, ToolStatus.ISSUED, "Good", "Site 2", 2, "Oberoi Prestige Villa 12", "Raju Prajapati"),
            Tool(13, "TL-113", "Tile Vibration Machine with Suction 21V", "Tile Vibrator", "DongCheng", "DFF-21V", "DC-6613", today - (60 * oneDay), 5800.0, "Surat Power Tools", today + (300 * oneDay), 60, ToolStatus.AVAILABLE, "Good", "Main Warehouse"),
            Tool(14, "TL-114", "Heavy Duty Double Vacuum Suction Cups (Pair)", "Handling", "Raimondi", "Double-Cup-120", "RM-101", today - (90 * oneDay), 7500.0, "Apex Tools Surat", null, 180, ToolStatus.ISSUED, "Good", "Site 1", 1, "Godrej Emerald Penthouse", "Ram Kumar Paswan"),
            Tool(15, "TL-115", "Heavy Duty Double Vacuum Suction Cups (Pair)", "Handling", "Raimondi", "Double-Cup-120", "RM-102", today - (90 * oneDay), 7500.0, "Apex Tools Surat", null, 180, ToolStatus.AVAILABLE, "Good", "Main Warehouse"),
            Tool(16, "TL-116", "45-Degree Tile Chamfer Cutting Bracket", "Cutter Accessory", "Apex", "CH-45 Pro", "AP-451", today - (45 * oneDay), 2800.0, "Apex Tools Surat", null, 180, ToolStatus.ISSUED, "Good", "Site 1", 1, "Godrej Emerald Penthouse", "Deepak Solanki"),
            Tool(17, "TL-117", "Heavy 3-Core Extension Cable Reel 50 Meter", "Electrical", "Havells", "50M-16A", "HV-501", today - (100 * oneDay), 3500.0, "Laxmi Electricals", null, 180, ToolStatus.ISSUED, "Good", "Site 1", 1, "Godrej Emerald Penthouse", "Mukesh Sharma"),
            Tool(18, "TL-118", "Heavy 3-Core Extension Cable Reel 50 Meter", "Electrical", "Havells", "50M-16A", "HV-502", today - (100 * oneDay), 3500.0, "Laxmi Electricals", null, 180, ToolStatus.ISSUED, "Good", "Site 2", 2, "Oberoi Prestige Villa 12", "Rupesh Suthar"),
            Tool(19, "TL-119", "Industrial Vacuum Cleaner Wet & Dry (30L)", "Cleaning", "Karcher", "WD 3 Premium", "KC-301", today - (130 * oneDay), 9500.0, "National Machinery", today + (230 * oneDay), 60, ToolStatus.AVAILABLE, "Good", "Main Warehouse"),
            Tool(20, "TL-120", "Aluminium Straight Edge Ruler Box Section 3M", "Measuring", "Stabila", "300cm Pro", "ST-301", today - (70 * oneDay), 4200.0, "Apex Tools Surat", null, 365, ToolStatus.ISSUED, "Good", "Site 1", 1, "Godrej Emerald Penthouse", "Salim Khan"),
            Tool(21, "TL-121", "Aluminium Straight Edge Ruler Box Section 2M", "Measuring", "Stabila", "200cm Pro", "ST-201", today - (70 * oneDay), 3100.0, "Apex Tools Surat", null, 365, ToolStatus.AVAILABLE, "Good", "Main Warehouse"),
            Tool(22, "TL-122", "DeWalt Variable Speed Polisher / Buffer", "Polishing Machine", "DeWalt", "DWP849X", "DW-8491", today - (150 * oneDay), 11500.0, "Surat Power Tools", today + (210 * oneDay), 60, ToolStatus.ISSUED, "Good", "Site 2", 2, "Oberoi Prestige Villa 12", "Rameshwar Sen"),
            Tool(23, "TL-123", "Electric Mortar / Adhesive Mixer 1600W", "Mixer", "Stanley", "SDR1400", "ST-1401", today - (110 * oneDay), 6200.0, "Surat Power Tools", today + (250 * oneDay), 90, ToolStatus.ISSUED, "Good", "Site 3", 3, "Phoenix Food Court", "Arun Maurya"),
            Tool(24, "TL-124", "Portable Air Compressor 2HP 24L", "Compressor", "Elgi / Kirloskar", "2HP-24L", "EG-241", today - (250 * oneDay), 14000.0, "National Machinery", today + (110 * oneDay), 90, ToolStatus.AVAILABLE, "Good", "Main Warehouse"),
            Tool(25, "TL-125", "Waterjet Tile Hole Saw Diamond Core Bit Kit", "Accessories", "Rubi", "Drygres 6-68mm", "RB-771", today - (40 * oneDay), 6500.0, "Apex Tools Surat", null, 180, ToolStatus.ISSUED, "Good", "Site 1", 1, "Godrej Emerald Penthouse", "Irfan Mansoori"),
            Tool(26, "TL-126", "Electric Wall Chaser 5-Blade Groove Cutter", "Cutter", "DongCheng", "DZR-125", "DC-1251", today - (120 * oneDay), 8200.0, "Surat Power Tools", today + (240 * oneDay), 90, ToolStatus.AVAILABLE, "Good", "Main Warehouse"),
            Tool(27, "TL-127", "Heavy Cast Iron Hand Roller for Tile Bedding", "Hand Tool", "Custom", "50kg Roller", "CT-501", today - (300 * oneDay), 4500.0, "Local Workshop", null, 365, ToolStatus.AVAILABLE, "Good", "Main Warehouse"),
            Tool(28, "TL-128", "Electric Marble Edge Chamfer & Moulding Router", "Router", "Raizi", "Phoenix-30", "RZ-301", today - (80 * oneDay), 18500.0, "Apex Tools Surat", today + (280 * oneDay), 60, ToolStatus.ISSUED, "Good", "Site 1", 1, "Godrej Emerald Penthouse", "Mukesh Bhati"),
            Tool(29, "TL-129", "Bosch 4-inch Grinder (Armature Damaged)", "Grinder", "Bosch", "GWS 600", "BS-6009", today - (220 * oneDay), 2800.0, "Surat Power Tools", null, 60, ToolStatus.DAMAGED, "Motor burnt", "Main Warehouse", notes = "Armature coil burnt due to low voltage"),
            Tool(30, "TL-130", "Digital Angle Finder & Protractor Ruler", "Measuring", "Bosch", "GAM 220 MF", "BS-2201", today - (100 * oneDay), 11000.0, "Surat Power Tools", today + (260 * oneDay), 180, ToolStatus.AVAILABLE, "Good", "Main Warehouse")
        )
        dao.insertTools(tools)

        // 9. Tool Movements (Active & History)
        val toolMovements = listOf(
            ToolMovement(1, 1, 1, "Godrej Emerald Penthouse", "Salim Khan", today - (20 * oneDay), today + (10 * oneDay), "Good", "Issued for master bedroom marble cutting"),
            ToolMovement(2, 2, 2, "Oberoi Prestige Villa 12", "Raju Prajapati", today - (15 * oneDay), today + (15 * oneDay), "Good", "Big slab installation"),
            ToolMovement(3, 7, 1, "Godrej Emerald Penthouse", "Bablu Yadav", today - (10 * oneDay), today + (5 * oneDay), "Good", "Italian marble floor polishing"),
            ToolMovement(4, 9, 1, "Godrej Emerald Penthouse", "Mukesh Sharma", today - (25 * oneDay), today + (10 * oneDay), "Good", "Laser level for flooring level check"),
            ToolMovement(5, 5, 3, "Phoenix Food Court", "Santosh Nishad", today - (8 * oneDay), today + (7 * oneDay), "Good", "Corridor tile cutting")
        )
        dao.insertToolMovements(toolMovements)

        // 10. Tool Repairs
        val toolRepairs = listOf(
            ToolRepair(1, "REP-2026-001", 8, "Surie Polex Diamond Floor Polisher", "Heavy vibration and motor bearing screeching", "Worn out front bearing & carbon brush", "Sai Rewinding & Repair Works", today - (4 * oneDay), 3500.0, 3200.0, "Bearing #6204 replaced, new carbon brushes", "3 Months on replaced bearing", today + (1 * oneDay), null, "Ready", 1, "Urgent machine needed for Italian floor"),
            ToolRepair(2, "REP-2026-002", 29, "Bosch 4-inch Grinder (GWS 600)", "Smoke emitted from motor during marble cutting", "Armature coil burnt", "National Power Tool Service", today - (12 * oneDay), 1200.0, 1100.0, "Armature rewound", "1 Month", today - (6 * oneDay), today - (6 * oneDay), "Received", null, "Repaired and returned to store")
        )
        dao.insertToolRepairs(toolRepairs)

        // 11. Labour Advances & Payments
        val labourTransactions = listOf(
            LabourTransaction(1, 1, 1, today - (14 * oneDay), "OPENING", 4500.0, true, null, "", "Opening balance brought forward"),
            LabourTransaction(2, 1, 1, today - (7 * oneDay), "ADVANCE", 2000.0, false, PaymentMode.UPI, "UPI/2608149921", "Advance for family emergency"),
            LabourTransaction(3, 1, 1, today - (1 * oneDay), "PAYMENT", 4000.0, false, PaymentMode.CASH, "CASH-PAY-01", "Weekly wage cash payment"),
            LabourTransaction(4, 3, 2, today - (10 * oneDay), "OPENING", 2800.0, true, null, "", "Opening balance"),
            LabourTransaction(5, 3, 2, today - (3 * oneDay), "ADVANCE", 1500.0, false, PaymentMode.UPI, "UPI/2608194411", "Advance for petrol/food"),
            LabourTransaction(6, 5, 3, today - (14 * oneDay), "OPENING", 5200.0, true, null, "", "Opening balance"),
            LabourTransaction(7, 5, 3, today - (5 * oneDay), "PAYMENT", 5000.0, false, PaymentMode.BANK_TRANSFER, "NEFT/SBIN88412", "Direct bank transfer payment")
        )
        dao.insertLabourTransactions(labourTransactions)

        // 12. Party Transactions (Billing, Receipts, Advances)
        val partyTransactions = listOf(
            PartyTransaction(1, 1, 1, today - (40 * oneDay), "OPENING", 150000.0, false, null, "", null, "Opening ledger balance"),
            PartyTransaction(2, 1, 1, today - (30 * oneDay), "PAYMENT_RECEIPT", 200000.0, true, PaymentMode.BANK_TRANSFER, "NEFT/HDFC22919", null, "Project mobilization advance received"),
            PartyTransaction(3, 1, 1, today - (15 * oneDay), "INVOICE", 280000.0, false, null, "RA-01", 1, "First Running Bill for living room marble"),
            PartyTransaction(4, 1, 1, today - (10 * oneDay), "PAYMENT_RECEIPT", 150000.0, true, PaymentMode.CHEQUE, "CHQ-449102", null, "Payment received against RA-01"),
            PartyTransaction(5, 2, 2, today - (25 * oneDay), "PAYMENT_RECEIPT", 350000.0, true, PaymentMode.BANK_TRANSFER, "RTGS/KKBK11902", null, "Villa contract advance 30%"),
            PartyTransaction(6, 4, 3, today - (20 * oneDay), "OPENING", 220000.0, false, null, "", null, "Opening receivable balance"),
            PartyTransaction(7, 4, 3, today - (5 * oneDay), "PAYMENT_RECEIPT", 100000.0, true, PaymentMode.UPI, "UPI/2608993120", null, "Part payment for commercial flooring")
        )
        dao.insertPartyTransactions(partyTransactions)

        // 13. Site Expenses
        val expenses = listOf(
            Expense(1, today, "Food", 350.0, 1, null, null, null, PaymentMode.CASH, "Morning and evening tea/snacks for 6 masons at Godrej Emerald", "", "Mukesh Sharma"),
            Expense(2, today, "Transport", 800.0, 1, null, null, null, PaymentMode.CASH, "Chhota Hathi tempo fare for moving 1200mm tile cutter and polishing pads", "TMP-881", "Mukesh Sharma"),
            Expense(3, today - (1 * oneDay), "Consumables", 1650.0, 1, null, null, null, PaymentMode.CASH, "Diamond cutting blades (4-inch) 3 pcs + 2 boxes tile spacers 2mm", "BILL-901", "Mukesh Sharma"),
            Expense(4, today - (2 * oneDay), "Tool Repair", 1100.0, null, null, 29, null, PaymentMode.UPI, "Grinder armature repair at National Tools", "REP-02", "Hitesh Joshi"),
            Expense(5, today - (3 * oneDay), "Petrol", 400.0, 2, null, null, null, PaymentMode.CASH, "Petrol for site supervisor site visits", "", "Mukesh Sharma"),
            Expense(6, today - (4 * oneDay), "Loading", 1200.0, 2, null, null, null, PaymentMode.CASH, "Unloading and carrying 40 boxes of 1200x2400 GVT slabs to 1st floor", "", "Mukesh Sharma")
        )
        dao.insertExpenses(expenses)

        // 14. Extra Work items
        val extraWork = listOf(
            ExtraWork(1, 1, today - (8 * oneDay), "Mirror polished marble groove border around dining niche", "Dining Hall Niche", 120.0, WorkUnit.RUNNING_FT, 90.0, 10800.0, "Client Ar. Vikram Shah", ExtraWorkStatus.APPROVED, today - (6 * oneDay), "Approved on WhatsApp by client", "Extra design change requested during execution"),
            ExtraWork(2, 1, today - (2 * oneDay), "Niche box ledge tiling in master bathroom", "Master Bathroom Shower Area", 45.0, WorkUnit.SQ_FT, 110.0, 4950.0, "Site Engineer Suresh", ExtraWorkStatus.SUBMITTED, null, "", "Awaiting formal written approval"),
            ExtraWork(3, 2, today - (5 * oneDay), "Balcony waterfall edge stone moulding", "First Floor Front Balcony", 85.0, WorkUnit.RUNNING_FT, 130.0, 11050.0, "Rajesh Oberoi", ExtraWorkStatus.APPROVED, today - (4 * oneDay), "Approved in site inspection", "Extra granite edge polish")
        )
        dao.insertExtraWorkList(extraWork)

        // 15. Quotations
        val quotation = Quotation(
            1, "QT-2026-042", 1, "Royal Heights Developers", "Tower C Penthouse Flooring", today - (12 * oneDay), today + (18 * oneDay),
            485000.0, 15000.0, 0.0, 470000.0,
            "1. 50% Advance with work order.\n2. Running bills after every 1000 sq.ft.\n3. Water and 3-phase power to be provided by client.\n4. Miter cutting included in quoted rate.",
            QuotationStatus.APPROVED, "Approved by Vikram Shah. Conversion to active site pending."
        )
        val quotationItems = listOf(
            QuotationItem(1, 1, "Boticcino Italian Marble installation with epoxy grout", WorkCategory.MARBLE_INSTALLATION, "Living & Drawing Area", 2200.0, WorkUnit.SQ_FT, 145.0, 319000.0),
            QuotationItem(2, 1, "Mirror polish with Italian diamond pads", WorkCategory.POLISHING, "All Marble Areas", 2200.0, WorkUnit.SQ_FT, 45.0, 99000.0),
            QuotationItem(3, 1, "Bathroom wall tile 800x1600mm", WorkCategory.BATHROOM, "3 Bathrooms", 1200.0, WorkUnit.SQ_FT, 56.0, 67000.0)
        )
        dao.insertQuotation(quotation)
        dao.insertQuotationItems(quotationItems)

        // 16. Running Bills
        val bill = Bill(
            1, "RA-01", 1, "Godrej Emerald Penthouse (Italian Marble)", 1, "Royal Heights Developers", "RUNNING_BILL", "Period: 1st Feb - 15th Feb 2026",
            today - (15 * oneDay), today - (1 * oneDay), 280000.0, 0.0, 0.0, 14000.0, 5600.0, 0.0, 50000.0, 210400.0, 150000.0,
            BillStatus.PARTIALLY_PAID, "Running Account Bill No. 1 approved by site engineer"
        )
        val billItems = listOf(
            BillItem(1, 1, 1, "Italian Marble Flooring with Paper Joint & Mirror Polish", WorkCategory.MARBLE_INSTALLATION, 2400.0, 0.0, 1500.0, 1500.0, WorkUnit.SQ_FT, 140.0, 210000.0),
            BillItem(2, 1, 3, "Bathroom Wall Cladding (800x1600mm GVT Tiles)", WorkCategory.BATHROOM, 1850.0, 0.0, 1000.0, 1000.0, WorkUnit.SQ_FT, 65.0, 65000.0),
            BillItem(3, 1, 2, "Italian Marble Staircase with Half Round Moulding", WorkCategory.STAIRCASS, 380.0, 0.0, 50.0, 50.0, WorkUnit.RUNNING_FT, 100.0, 5000.0)
        )
        dao.insertBill(bill)
        dao.insertBillItems(billItems)

        // 17. Materials & Suppliers
        val suppliers = listOf(
            Supplier(1, "Jay Ambe Tile Adhesive & Chemical", "Mukesh Bhai", "+91 98254 77112", "Ring Road, Surat", "24AABCS8811K1Z2", 45000.0, "Authorized MYK Laticrete & Roff dealer"),
            Supplier(2, "Apex Diamond Tools & Abrasives", "Ketan Shah", "+91 97140 22334", "GIDC Katargam, Surat", "24AAECP9922L1Z9", 22400.0, "Diamond blades, polishing pads, epoxy pads"),
            Supplier(3, "Surat Marble & Kota Depo", "Harish Patel", "+91 98250 66554", "Marble Market, Surat", "24AAJCS1122D1Z0", 18000.0, "Kota stone slabs and rough granite")
        )
        dao.insertSuppliers(suppliers)

        val materials = listOf(
            MaterialItem(1, "Laticrete 307 Tile Adhesive (Grey)", "Tile Adhesive", "Bag (20kg)", "Jay Ambe Tile Adhesive", 45.0, 480.0, 10.0),
            MaterialItem(2, "Roff Powerflex Tile Adhesive (White)", "Tile Adhesive", "Bag (20kg)", "Jay Ambe Tile Adhesive", 28.0, 650.0, 8.0),
            MaterialItem(3, "Laticrete Epoxy Grout SpectraLOCK (Ivory)", "Epoxy", "Kit (5kg)", "Jay Ambe Tile Adhesive", 12.0, 1850.0, 3.0),
            MaterialItem(4, "Tile Spacers 2mm Plus Shape", "Spacer", "Packet (1000 pcs)", "Apex Diamond Tools", 18.0, 120.0, 5.0),
            MaterialItem(5, "Apex 4-inch Turbo Diamond Cutting Blade", "Cutting Blade", "Pcs", "Apex Diamond Tools", 22.0, 380.0, 6.0),
            MaterialItem(6, "Surie Polex Diamond Resin Polishing Pads (Set 50 to 3000)", "Polishing Pad", "Set", "Apex Diamond Tools", 6.0, 2400.0, 2.0)
        )
        dao.insertMaterials(materials)

        // 18. Site Progress
        val siteProgressList = listOf(
            SiteProgress(1, 1, today, "18th Floor", "Master Bedroom & Walk-in Closet", WorkCategory.MARBLE_INSTALLATION, 1, 180.0, WorkUnit.SQ_FT, "Book match Italian marble laying with high grade adhesive", "Work executed smoothly, laser level checked", 2, "photo1,photo2", 3),
            SiteProgress(2, 1, today - (1 * oneDay), "18th Floor", "Living Room Niche", WorkCategory.MARBLE_INSTALLATION, 1, 240.0, WorkUnit.SQ_FT, "Paper joint Italian marble laying completed", "Joint leveling verified with 2m straight edge", 3, "photo3,photo4", 3),
            SiteProgress(3, 2, today, "Ground Floor", "Living Hall", WorkCategory.FLOORING, 5, 320.0, WorkUnit.SQ_FT, "1200x2400 large slab laying using suction cups and 2mm spacers", "No lippage found", 4, "photo5", 3)
        )
        dao.insertProgressList(siteProgressList)

        // 19. Initial Audit Log
        dao.insertAuditLog(
            AuditLog(
                userName = "System",
                userRole = "Owner / Admin",
                action = "CREATED",
                module = "SYSTEM",
                recordSummary = "SiteKhata ERP initialized with full contractor master data, 5 parties, 8 sites, 25 labourers, 30 tools and ledgers."
            )
        )
    }
}
