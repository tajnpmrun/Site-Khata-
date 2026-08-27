package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserRole
import com.example.service.Formatters
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.ScreenDestination

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val summary by viewModel.dashboardSummary.collectAsState()
    val alerts by viewModel.dashboardAlerts.collectAsState()
    val sitesWithStats by viewModel.sitesWithStats.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val language by viewModel.language.collectAsState()
    val isHindi = language == "hi"

    var showRolePicker by remember { mutableStateOf(false) }
    var showAlertsSheet by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SleekBg)
            .testTag("dashboard_screen"),
        contentPadding = PaddingValues(bottom = 88.dp)
    ) {
        // 1. ERP Top Header
        item {
            val appName by viewModel.appName.collectAsState()
            ERPHeader(
                appName = appName,
                currentUserRole = currentUser.role,
                onRoleClick = { showRolePicker = true },
                onSearchClick = { viewModel.navigateTo(ScreenDestination.GlobalSearch) },
                onNotificationClick = { showAlertsSheet = true },
                isHindi = isHindi,
                onLanguageToggle = { viewModel.setLanguage(if (isHindi) "en" else "hi") }
            )
        }

        // 2. Actionable Alerts Bar (if any)
        if (alerts.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable { showAlertsSheet = true },
                    shape = RoundedCornerShape(14.dp),
                    color = AmberGold50,
                    border = BorderStroke(1.dp, AmberGold100)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.WarningAmber,
                            contentDescription = null,
                            tint = AmberGold600,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = alerts.first().title,
                            color = Slate900,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                            maxLines = 1
                        )
                        Surface(
                            shape = CircleShape,
                            color = AmberGold600
                        ) {
                            Text(
                                text = "${alerts.size}",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }
        }

        // 3. Today Overview Section
        item {
            Spacer(modifier = Modifier.height(12.dp))
            SectionHeader(
                title = if (isHindi) "आज का हाल" else "Today Overview",
                badgeText = Formatters.formatDate(viewModel.todayTimestamp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Active Sites Card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { viewModel.switchTab(ScreenDestination.SitesList) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, SleekBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Apartment,
                                contentDescription = null,
                                tint = RoyalBlue500,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isHindi) "सक्रिय साइट्स" else "ACTIVE SITES",
                                color = Slate500,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.8.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = String.format("%02d", summary?.activeSitesCount ?: sitesWithStats.count { it.site.status == com.example.data.model.SiteStatus.ACTIVE }),
                            color = Slate900,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-0.5).sp
                        )
                    }
                }

                // Labour Present Card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { viewModel.switchTab(ScreenDestination.LabourList) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, SleekBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Groups,
                                contentDescription = null,
                                tint = EmeraldGreen500,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isHindi) "लेबर उपस्थिति" else "LABOUR",
                                color = Slate500,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.8.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "${summary?.labourPresentToday ?: 0}",
                                color = EmeraldGreen600,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = (-0.5).sp
                            )
                            Text(
                                text = " / ${summary?.totalLabourersCount ?: 0}",
                                color = Slate400,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(bottom = 2.dp, start = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // 4. Hero Total Party Receivable Card
        item {
            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.switchTab(ScreenDestination.PartiesList) },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = RoyalBlue600),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        // Decorative glow circle
                        Box(
                            modifier = Modifier
                                .size(96.dp)
                                .offset(x = 220.dp, y = (-20).dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.08f))
                        )

                        Column {
                            Text(
                                text = if (isHindi) "कुल पार्टी लेना (पेंडिंग)" else "TOTAL PARTY RECEIVABLE",
                                color = RoyalBlue100,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 1.2.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = Formatters.formatCurrency(summary?.totalPartyReceivable ?: 1240500.0),
                                color = Color.White,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.5).sp
                            )

                            Spacer(modifier = Modifier.height(16.dp))
                            Divider(
                                color = Color.White.copy(alpha = 0.2f),
                                thickness = 1.dp
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = if (isHindi) "लेबर देना" else "LABOUR PAYABLE",
                                        color = RoyalBlue100.copy(alpha = 0.8f),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Medium,
                                        letterSpacing = 0.8.sp
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = Formatters.formatCurrency(summary?.totalLabourPayable ?: 215400.0),
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = if (isHindi) "सप्लायर देना" else "SUPPLIERS",
                                        color = RoyalBlue100.copy(alpha = 0.8f),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Medium,
                                        letterSpacing = 0.8.sp
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = Formatters.formatCurrency(summary?.totalSupplierPayable ?: 84200.0),
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Quick Actions Section
        item {
            Spacer(modifier = Modifier.height(16.dp))
            SectionHeader(
                title = if (isHindi) "त्वरित कार्य" else "Quick Actions"
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                QuickActionButton(
                    label = if (isHindi) "हाजिरी" else "Attendance",
                    icon = Icons.Default.HowToReg,
                    iconTint = RoyalBlue600,
                    onClick = {
                        val firstActive = sitesWithStats.firstOrNull()?.site?.id ?: 1L
                        viewModel.navigateTo(ScreenDestination.SiteAttendance(firstActive))
                    }
                )
                QuickActionButton(
                    label = if (isHindi) "खर्चा" else "Expenses",
                    icon = Icons.Default.ReceiptLong,
                    iconTint = OrangeAccent500,
                    onClick = { viewModel.navigateTo(ScreenDestination.AddExpense()) }
                )
                QuickActionButton(
                    label = if (isHindi) "औजार" else "Tools",
                    icon = Icons.Default.Construction,
                    iconTint = IndigoAccent500,
                    onClick = { viewModel.navigateTo(ScreenDestination.ToolsList) }
                )
                QuickActionButton(
                    label = if (isHindi) "प्रगति" else "Progress",
                    icon = Icons.Default.AddTask,
                    iconTint = RoseRed500,
                    onClick = {
                        val firstActive = sitesWithStats.firstOrNull()?.site?.id ?: 1L
                        viewModel.navigateTo(ScreenDestination.DailySiteDashboard(firstActive))
                    }
                )
            }
        }

        // 6. Tools & Machinery Live Status Card
        item {
            Spacer(modifier = Modifier.height(16.dp))
            SectionHeader(
                title = if (isHindi) "औजार व मशीनें" else "Tools & Machinery",
                subtitle = "${summary?.totalToolsCount ?: 30} Cutters, Polishers & Equipment",
                actionLabel = if (isHindi) "प्रबंधन करें" else "Manage",
                onActionClick = { viewModel.navigateTo(ScreenDestination.ToolsList) }
            )
            Spacer(modifier = Modifier.height(6.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SleekBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { viewModel.navigateTo(ScreenDestination.ToolsList) }
                    ) {
                        Text(
                            text = "${summary?.availableToolsCount ?: 16}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldGreen600
                        )
                        Text(
                            text = if (isHindi) "स्टोर में" else "Available",
                            fontSize = 10.sp,
                            color = Slate500,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Divider(
                        modifier = Modifier
                            .height(28.dp)
                            .width(1.dp),
                        color = SleekBorder
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { viewModel.navigateTo(ScreenDestination.ToolsList) }
                    ) {
                        Text(
                            text = "${summary?.issuedToolsCount ?: 12}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RoyalBlue600
                        )
                        Text(
                            text = if (isHindi) "साइट पर" else "On Sites",
                            fontSize = 10.sp,
                            color = Slate500,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Divider(
                        modifier = Modifier
                            .height(28.dp)
                            .width(1.dp),
                        color = SleekBorder
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { viewModel.navigateTo(ScreenDestination.ToolRepairs) }
                    ) {
                        Text(
                            text = "${summary?.underRepairToolsCount ?: 1}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AmberGold600
                        )
                        Text(
                            text = if (isHindi) "रिपेयर" else "In Repair",
                            fontSize = 10.sp,
                            color = Slate500,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Divider(
                        modifier = Modifier
                            .height(28.dp)
                            .width(1.dp),
                        color = SleekBorder
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { viewModel.navigateTo(ScreenDestination.ToolsList) }
                    ) {
                        Text(
                            text = "${summary?.damagedOrLostToolsCount ?: 1}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RoseRed600
                        )
                        Text(
                            text = if (isHindi) "खराब" else "Damaged",
                            fontSize = 10.sp,
                            color = Slate500,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // 7. Active Sites Progress List
        item {
            Spacer(modifier = Modifier.height(16.dp))
            SectionHeader(
                title = if (isHindi) "सक्रिय साइटें" else "Active Sites",
                actionLabel = if (isHindi) "सभी देखें" else "View All",
                onActionClick = { viewModel.switchTab(ScreenDestination.SitesList) }
            )
            Spacer(modifier = Modifier.height(4.dp))
        }

        items(sitesWithStats.filter { it.site.status == com.example.data.model.SiteStatus.ACTIVE }) { siteStat ->
            SiteOverviewCard(
                siteStat = siteStat,
                isHindi = isHindi,
                onClick = { viewModel.navigateTo(ScreenDestination.DailySiteDashboard(siteStat.site.id)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }
    }

    // Role Switcher Modal Bottom Sheet
    if (showRolePicker) {
        ModalBottomSheet(
            onDismissRequest = { showRolePicker = false },
            containerColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Switch User Role",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Slate900
                )
                Text(
                    text = "Test Role-Based Access Control (RBAC) permissions",
                    fontSize = 12.sp,
                    color = Slate500
                )
                Spacer(modifier = Modifier.height(16.dp))

                UserRole.values().forEach { role ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable {
                                viewModel.switchRole(role)
                                showRolePicker = false
                            },
                        shape = RoundedCornerShape(12.dp),
                        color = if (currentUser.role == role) RoyalBlue50 else Slate50,
                        border = BorderStroke(1.dp, if (currentUser.role == role) RoyalBlue100 else SleekBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = currentUser.role == role,
                                onClick = {
                                    viewModel.switchRole(role)
                                    showRolePicker = false
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = RoyalBlue600)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = role.displayName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = if (currentUser.role == role) RoyalBlue700 else Slate900
                                )
                                Text(
                                    text = when (role) {
                                        UserRole.ADMIN -> "Full access to all modules, settings & re-open logs"
                                        UserRole.ACCOUNTANT -> "Ledgers, invoices, payments, expenses & financial reports"
                                        UserRole.SUPERVISOR -> "Attendance, progress, site expenses, tools & daily closing"
                                        UserRole.TOOL_MANAGER -> "Tool inventory, issue/return & repair tracking"
                                    },
                                    fontSize = 11.sp,
                                    color = Slate500
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Alerts Modal Bottom Sheet
    if (showAlertsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAlertsSheet = false },
            containerColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Actionable ERP Alerts",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Slate900
                    )
                    Surface(
                        shape = CircleShape,
                        color = RoseRed600
                    ) {
                        Text(
                            text = "${alerts.size} Pending",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                alerts.forEach { alert ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = Slate50,
                        border = BorderStroke(1.dp, SleekBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when (alert.type) {
                                            "REPAIR" -> AmberGold100
                                            "TOOL" -> RoseRed100
                                            "PAYMENT" -> EmeraldGreen100
                                            else -> RoyalBlue50
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when (alert.type) {
                                        "REPAIR" -> Icons.Default.Handyman
                                        "TOOL" -> Icons.Default.Construction
                                        "PAYMENT" -> Icons.Default.CurrencyRupee
                                        else -> Icons.Default.Notifications
                                    },
                                    contentDescription = null,
                                    tint = when (alert.type) {
                                        "REPAIR" -> AmberGold600
                                        "TOOL" -> RoseRed600
                                        "PAYMENT" -> EmeraldGreen600
                                        else -> RoyalBlue600
                                    },
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = alert.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Slate900
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = alert.description,
                                    fontSize = 11.sp,
                                    color = Slate600
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun SiteOverviewCard(
    siteStat: com.example.data.repository.SiteWithStats,
    isHindi: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .testTag("site_card_${siteStat.site.id}")
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, SleekBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Rounded square icon container
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Slate50),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (siteStat.overallProgressPercent >= 60) Icons.Default.HomeWork else Icons.Default.Apartment,
                    contentDescription = null,
                    tint = Slate500,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = siteStat.site.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Slate800,
                    maxLines = 1
                )
                Text(
                    text = "${siteStat.partyName} • ${siteStat.site.contractType.displayName}",
                    fontSize = 11.sp,
                    color = Slate500,
                    maxLines = 1
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${siteStat.overallProgressPercent}%",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Slate800
                )
                Spacer(modifier = Modifier.height(4.dp))
                // Sleek rounded mini progress bar
                Box(
                    modifier = Modifier
                        .width(64.dp)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Slate100)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fraction = (siteStat.overallProgressPercent / 100f).coerceIn(0f, 1f))
                            .clip(RoundedCornerShape(3.dp))
                            .background(
                                if (siteStat.overallProgressPercent >= 70) RoyalBlue500
                                else if (siteStat.overallProgressPercent >= 40) AmberGold500
                                else OrangeAccent500
                            )
                    )
                }
            }
        }
    }
}

