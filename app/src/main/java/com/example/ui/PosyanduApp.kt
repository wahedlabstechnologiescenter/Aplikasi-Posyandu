package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Child
import com.example.data.PosyanduLog
import com.example.data.PosyanduStandards
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PosyanduApp(
    viewModel: PosyanduViewModel,
    modifier: Modifier = Modifier
) {
    val children by viewModel.children.collectAsStateWithLifecycle()
    val selectedChild by viewModel.selectedChild.collectAsStateWithLifecycle()
    val logs by viewModel.selectedChildLogs.collectAsStateWithLifecycle()

    var showAddChildDialog by remember { mutableStateOf(false) }
    var showAddLogDialog by remember { mutableStateOf(false) }
    var activeTab by remember { mutableIntStateOf(0) } // 0: Riwayat, 1: Grafik BB/TB, 2: Grafik TB/U

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Home,
                                contentDescription = "Posyandu",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "POSYANDU PRIMA",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 2.sp
                                    )
                                )
                                Text(
                                    text = "SiPosyandu",
                                    fontWeight = FontWeight.ExtraBold,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color(0xFF0F172A)
                                )
                            }
                        }
                        
                        // Active Sync Tag
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .background(Color(0xFFF0FDF4), RoundedCornerShape(100.dp))
                                .border(1.dp, Color(0xFFDCFCE7), RoundedCornerShape(100.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(Color(0xFF10B981), CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "SYNC ACTIVE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF15803D),
                                    fontSize = 9.sp,
                                    letterSpacing = 0.5.sp
                                )
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        floatingActionButton = {
            if (selectedChild != null && activeTab == 0) {
                ExtendedFloatingActionButton(
                    onClick = { showAddLogDialog = true },
                    icon = { Icon(Icons.Default.Add, "Tambah Data") },
                    text = { Text("Entri Pengukuran") },
                    modifier = Modifier.testTag("add_log_fab")
                )
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Master Pane (Left panel 35% on wide screen / collapsible on small is simplified using responsive Column logic)
            // To be adaptive, let's use a BoxWithConstraints to easily fit layouts for compact vs wide screens!
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWide = maxWidth > 650.dp
                if (isWide) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        // Left Column: Boys/Girls List
                        Column(
                            modifier = Modifier
                                .weight(4f)
                                .fillMaxHeight()
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.95f))
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                .padding(16.dp)
                        ) {
                            ChildrenHeaderSection(onAddRequested = { showAddChildDialog = true })
                            Spacer(modifier = Modifier.height(12.dp))
                            ChildrenListSection(
                                children = children,
                                selectedChild = selectedChild,
                                onSelect = { viewModel.selectChild(it) },
                                onDelete = { viewModel.deleteChild(it) }
                            )
                        }

                        // Right Column: Details & Chart
                        Column(
                            modifier = Modifier
                                .weight(6f)
                                .fillMaxHeight()
                                .padding(16.dp)
                        ) {
                            if (selectedChild == null) {
                                EmptyDetailState()
                            } else {
                                ChildDetailSection(
                                    child = selectedChild!!,
                                    logs = logs,
                                    activeTab = activeTab,
                                    onTabSelected = { activeTab = it },
                                    onDeleteLog = { viewModel.deleteLog(it) }
                                )
                            }
                        }
                    }
                } else {
                    // Mobile Portrait Stack
                    Column(modifier = Modifier.fillMaxSize()) {
                        if (selectedChild == null) {
                            Column(
                                modifier = Modifier
                                        .weight(1f)
                                        .padding(16.dp)
                            ) {
                                ChildrenHeaderSection(onAddRequested = { showAddChildDialog = true })
                                Spacer(modifier = Modifier.height(12.dp))
                                ChildrenListSection(
                                    children = children,
                                    selectedChild = selectedChild,
                                    onSelect = { viewModel.selectChild(it) },
                                    onDelete = { viewModel.deleteChild(it) }
                                )
                            }
                        } else {
                            // Back button to return to child select
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.selectChild(null) }
                                    .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f))
                                    .padding(vertical = 12.dp, horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ArrowBack,
                                    contentDescription = "Kembali ke Daftar",
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Kembali ke Daftar Anak",
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(16.dp)
                            ) {
                                ChildDetailSection(
                                    child = selectedChild!!,
                                    logs = logs,
                                    activeTab = activeTab,
                                    onTabSelected = { activeTab = it },
                                    onDeleteLog = { viewModel.deleteLog(it) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog for Adding Child Card
    if (showAddChildDialog) {
        AddChildDialog(
            onDismiss = { showAddChildDialog = false },
            onSave = { name, dob, gender, parent, phone, birthW, birthH, notes ->
                viewModel.saveChild(
                    name = name,
                    birthDate = dob,
                    gender = gender,
                    parentName = parent,
                    contactNo = phone,
                    birthWeight = birthW,
                    birthHeight = birthH,
                    notes = notes
                )
                showAddChildDialog = false
            }
        )
    }

    // Dialog for Adding Measurement
    if (showAddLogDialog && selectedChild != null) {
        val currChild = selectedChild!!
        AddLogDialog(
            child = currChild,
            onDismiss = { showAddLogDialog = false },
            onSave = { date, weight, height, age, notes ->
                viewModel.saveLog(
                    childId = currChild.id,
                    date = date,
                    weight = weight,
                    height = height,
                    ageInMonths = age,
                    notes = notes
                )
                showAddLogDialog = false
            }
        )
    }
}

@Composable
fun ChildrenHeaderSection(onAddRequested: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Daftar Anak",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        IconButton(
            onClick = onAddRequested,
            modifier = Modifier
                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                .testTag("add_child_button")
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Tambah Anak",
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
fun ChildrenListSection(
    children: List<Child>,
    selectedChild: Child?,
    onSelect: (Child) -> Unit,
    onDelete: (Child) -> Unit
) {
    if (children.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant,
                    RoundedCornerShape(12.dp)
                )
                .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.outline
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Belum Ada Data Anak",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Ketuk tombol '+' di samping kanan untuk mendaftarkan anak baru.",
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(children) { child ->
                val isSelected = selectedChild?.id == child.id
                val isMale = child.gender.startsWith("Lak", ignoreCase = true)
                val avatarBg = if (isMale) Color(0xFFEFF6FF) else Color(0xFFFDF2F8)
                val avatarText = if (isMale) Color(0xFF2563EB) else Color(0xFFDB2777)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("child_item_${child.id}")
                        .clickable { onSelect(child) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) Color(0xFFF8FAFC) else Color.White
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = if (isSelected) 3.dp else 1.dp
                    ),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFFF1F5F9)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left accent bar indicator inside selected item
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(36.dp)
                                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(2.dp))
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        }

                        // Avatar
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .background(avatarBg, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = child.name.take(1).uppercase(Locale.getDefault()),
                                fontWeight = FontWeight.Bold,
                                color = avatarText,
                                fontSize = 16.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))

                        // Details
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = child.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFF0F172A)
                            )
                            Text(
                                text = "Lahir: ${child.birthDate} (${child.gender})",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF64748B)
                            )
                        }

                        // Actions
                        IconButton(
                            onClick = { onDelete(child) },
                            modifier = Modifier.testTag("delete_child_${child.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Hapus",
                                tint = Color(0xFFEF4444).copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyDetailState() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .border(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant,
                RoundedCornerShape(16.dp)
            )
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Pilih Anak Terlebih Dahulu",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Klik salah satu profil anak di sebelah kiri untuk melihat rekam pengukuran dan diagram pertumbuhan gizi (BB/TB & TB/U).",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ChildDetailSection(
    child: Child,
    logs: List<PosyanduLog>,
    activeTab: Int,
    onTabSelected: (Int) -> Unit,
    onDeleteLog: (PosyanduLog) -> Unit
) {
    val latestLog = remember(logs) { logs.sortedBy { it.ageInMonths }.lastOrNull() }
    val displayWeight = latestLog?.weight ?: child.birthWeight
    val displayHeight = latestLog?.height ?: child.birthHeight
    
    // Calculate current age in months
    val currentAgeMonths = remember(child.birthDate, latestLog) {
        try {
            val dobParts = child.birthDate.split("-")
            if (dobParts.size == 3) {
                val dobYear = dobParts[0].toInt()
                val dobMonth = dobParts[1].toInt()
                val dobDay = dobParts[2].toInt()

                val nowCal = Calendar.getInstance()
                val currentYear = nowCal.get(Calendar.YEAR)
                val currentMonth = nowCal.get(Calendar.MONTH) + 1
                val currentDay = nowCal.get(Calendar.DAY_OF_MONTH)

                var monthsDiff = (currentYear - dobYear) * 12 + (currentMonth - dobMonth)
                if (currentDay < dobDay) {
                    monthsDiff--
                }
                if (monthsDiff < 0) 0 else monthsDiff
            } else {
                latestLog?.ageInMonths ?: 0
            }
        } catch (e: Exception) {
            latestLog?.ageInMonths ?: 0
        }
    }

    // Bio header matching custom CSS background #F2F4F8 and modern rounded-2xl padding
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                val isBoy = child.gender.startsWith("Lak", ignoreCase = true)
                val accentColor = if (isBoy) Color(0xFFE0E7FF) else Color(0xFFFCE7F3)
                val labelColor = if (isBoy) Color(0xFF4338CA) else Color(0xFFBE185D)
                
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(accentColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = child.name.take(2).uppercase(Locale.getDefault()),
                        fontWeight = FontWeight.Bold,
                        color = labelColor,
                        fontSize = 16.sp,
                        letterSpacing = 0.5.sp
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = child.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF1E293B)
                    )
                    Text(
                        text = "${child.gender} • ${currentAgeMonths} bln (Lahir ${child.birthWeight}kg, ${child.birthHeight}cm)",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF64748B)
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // High Density Performance Metric Grid with beautiful layout arrangement
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Weight Card
        Card(
            modifier = Modifier.weight(1f),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, Color(0xFFF1F5F9))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp, horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "BERAT (KG)",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color(0xFF94A3B8),
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp,
                        fontSize = 10.sp
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "%.1f".format(displayWeight),
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Black,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                    )
                )
            }
        }

        // Height Card
        Card(
            modifier = Modifier.weight(1f),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, Color(0xFFF1F5F9))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp, horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "TINGGI (CM)",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color(0xFF94A3B8),
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp,
                        fontSize = 10.sp
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "%.1f".format(displayHeight),
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Black,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                    )
                )
            }
        }

        // Lila / age Card
        Card(
            modifier = Modifier.weight(1f),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, Color(0xFFF1F5F9))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp, horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "UMUR (BLN)",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color(0xFF94A3B8),
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp,
                        fontSize = 10.sp
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "$currentAgeMonths",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Black,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                    )
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Navigation Tabs for Details
    TabRow(
        selectedTabIndex = activeTab,
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.primary,
        divider = { HorizontalDivider(color = Color(0xFFF1F5F9)) }
    ) {
        Tab(
            selected = activeTab == 0,
            onClick = { onTabSelected(0) },
            text = { Text("Riwayat", fontWeight = FontWeight.Bold) }
        )
        Tab(
            selected = activeTab == 1,
            onClick = { onTabSelected(1) },
            text = { Text("Grafik BB/TB", fontWeight = FontWeight.Bold) }
        )
        Tab(
            selected = activeTab == 2,
            onClick = { onTabSelected(2) },
            text = { Text("Grafik TB/U", fontWeight = FontWeight.Bold) }
        )
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Selected View Contents
    Box(modifier = Modifier.fillMaxSize()) {
        when (activeTab) {
            0 -> LogHistoryList(logs, child, onDeleteLog)
            1 -> BbTbChartView(logs, child)
            2 -> TbUChartView(logs, child)
        }
    }
}

@Composable
fun LogHistoryList(
    logs: List<PosyanduLog>,
    child: Child,
    onDeleteLog: (PosyanduLog) -> Unit
) {
    if (logs.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.outline
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Belum Ada Pengukuran",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Tambahkan data penimbangan bulanan menggunakan tombol 'Entri Pengukuran' di pojok kanan bawah.",
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(logs) { log ->
                val statusBbtb = PosyanduStandards.interpretasiBbtb(child.gender, log.height, log.weight)
                val statusTbu = PosyanduStandards.interpretasiTbu(child.gender, log.ageInMonths, log.height)
                
                val isBbtbNormal = statusBbtb.contains("gizi baik", true) || statusBbtb.contains("normal", true)
                val isTbuNormal = statusTbu.contains("normal", true)

                val bbtbBadgeBg = if (isBbtbNormal) Color(0xFFECFDF5) else Color(0xFFFEF2F2)
                val bbtbBadgeText = if (isBbtbNormal) Color(0xFF047857) else Color(0xFFB91C1C)

                val tbuBadgeBg = if (isTbuNormal) Color(0xFFECFDF5) else Color(0xFFFEF2F2)
                val tbuBadgeText = if (isTbuNormal) Color(0xFF047857) else Color(0xFFB91C1C)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("log_item_${log.id}"),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color(0xFFF1F5F9))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Umur: ${log.ageInMonths} Bulan",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF4F46E5)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFFF1F5F9), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = log.date,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = Color(0xFF64748B),
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("BERAT", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8), fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text("${log.weight} kg", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("TINGGI", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8), fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text("${log.height} cm", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("STATUS BB/TB", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8), fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .background(bbtbBadgeBg, RoundedCornerShape(6.dp))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = statusBbtb,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = bbtbBadgeText
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("STATUS TB/U", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8), fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .background(tbuBadgeBg, RoundedCornerShape(6.dp))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = statusTbu,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = tbuBadgeText
                                        )
                                    }
                                }
                            }
                            if (log.notes.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Catatan: ${log.notes}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF64748B)
                                )
                            }
                        }

                        IconButton(onClick = { onDeleteLog(log) }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Hapus Log",
                                tint = Color(0xFFEF4444).copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ---------------- CHARTS VISUALIZATIONS (CUSTOM HIGH FIDELITY COMPOSE CANVAS) ----------------

@Composable
fun BbTbChartView(logs: List<PosyanduLog>, child: Child) {
    val standard = if (child.gender.contains("perempuan", ignoreCase = true)) PosyanduStandards.bbTbGirls else PosyanduStandards.bbTbBoys
    
    // Convert logs into offsets relative to standard coordinate ranges (X: Height 50-110 cm, Y: Weight 2-24 kg)
    val points = logs.map { log -> Offset(log.height.toFloat(), log.weight.toFloat()) }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(8.dp)
    ) {
        Text(
            text = "Grafik Berat Badan / Tinggi Badan (BB/TB)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Berdasarkan rujukan standard WHO (Laki-laki/Perempuan). Wilayah arsiran melambangkan rentang sehat/normal (-2 SD s/d +2 SD).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))
        
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(350.dp)
                .background(Color.White, RoundedCornerShape(12.dp))
                .border(1.dp, Color.LightGray, RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            GrowthCanvasChart(
                xMin = 50f,
                xMax = 110f,
                yMin = 2f,
                yMax = 24f,
                standardCurves = standard,
                childPoints = points,
                genderName = child.gender,
                xAxisUnits = "cm",
                yAxisUnits = "kg"
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        LegendBox()
    }
}

@Composable
fun TbUChartView(logs: List<PosyanduLog>, child: Child) {
    val standard = if (child.gender.contains("perempuan", ignoreCase = true)) PosyanduStandards.tbUGirls else PosyanduStandards.tbUBoys
    
    // Map logs to X: Age (0-36 Months), Y: Height (40-110 cm)
    val points = logs.map { log -> Offset(log.ageInMonths.toFloat(), log.height.toFloat()) }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(8.dp)
    ) {
        Text(
            text = "Grafik Tinggi Badan / Umur (TB/U)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Memantau risiko stunting bagi Balita (rentang umur 0 - 36 bulan). Hijau adalah median, kuning batasan stunting (-2 SD).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))
        
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(350.dp)
                .background(Color.White, RoundedCornerShape(12.dp))
                .border(1.dp, Color.LightGray, RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            GrowthCanvasChart(
                xMin = 0f,
                xMax = 36f,
                yMin = 40f,
                yMax = 110f,
                standardCurves = standard,
                childPoints = points,
                genderName = child.gender,
                xAxisUnits = "bln",
                yAxisUnits = "cm"
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        LegendBox()
    }
}

@Composable
fun LegendBox() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(16.dp, 3.dp).background(Color(0xFFE53935)))
                Spacer(modifier = Modifier.width(6.dp))
                Text("-2 SD (Batas Bawah)", style = MaterialTheme.typography.bodySmall)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(16.dp, 3.dp).background(Color(0xFF4CAF50)))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Median (Sehat)", style = MaterialTheme.typography.bodySmall)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(16.dp, 3.dp).background(Color(0xFF1E88E5)))
                Spacer(modifier = Modifier.width(6.dp))
                Text("+2 SD (Batas Atas)", style = MaterialTheme.typography.bodySmall)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(8.dp).background(MaterialTheme.colorScheme.primary, CircleShape))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Anak", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun GrowthCanvasChart(
    xMin: Float,
    xMax: Float,
    yMin: Float,
    yMax: Float,
    standardCurves: List<PosyanduStandards.GrowthPoint>,
    childPoints: List<Offset>,
    genderName: String,
    xAxisUnits: String,
    yAxisUnits: String
) {
    val density = LocalDensity.current
    val strokeS2M = remember { Stroke(width = with(density) { 2.2.dp.toPx() }) }
    val strokeMed = remember { Stroke(width = with(density) { 3.dp.toPx() }) }
    val strokeP = remember { Stroke(width = with(density) { 4.dp.toPx() }) }
    
    val pointColor = if (genderName.contains("perempuan", ignoreCase = true)) Color(0xFFE91E63) else Color(0xFF1976D2)

    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val marginX = 45f
        val marginY = 40f
        
        val chartW = w - marginX * 2
        val chartH = h - marginY * 2

        // Helper mapper to screen coordinates
        fun toPxX(dataX: Float): Float {
            return marginX + ((dataX - xMin) / (xMax - xMin)) * chartW
        }

        fun toPxY(dataY: Float): Float {
            return h - marginY - ((dataY - yMin) / (yMax - yMin)) * chartH
        }

        // 1. Draw Axis bounds & grid lines
        val axisPaint = android.graphics.Paint().apply {
            color = android.graphics.Color.LTGRAY
            strokeWidth = 1f
            style = android.graphics.Paint.Style.STROKE
        }
        val textPaint = android.graphics.Paint().apply {
            color = android.graphics.Color.BLACK
            textSize = 24f
            textAlign = android.graphics.Paint.Align.RIGHT
        }
        
        // Horizontal grids & axis marks for Y (Weight / Height)
        val yStep = (yMax - yMin) / 5
        for (i in 0..5) {
            val currY = yMin + i * yStep
            val py = toPxY(currY)
            drawContext.canvas.nativeCanvas.drawLine(marginX, py, w - marginX, py, axisPaint)
            drawContext.canvas.nativeCanvas.drawText("%.1f".format(currY), marginX - 10f, py + 8f, textPaint)
        }
        
        // Vertical grids & axis marks for X (Age / Height)
        val xStep = (xMax - xMin) / 6
        val textPaintX = android.graphics.Paint().apply {
            color = android.graphics.Color.BLACK
            textSize = 24f
            textAlign = android.graphics.Paint.Align.CENTER
        }
        for (i in 0..6) {
            val currX = xMin + i * xStep
            val px = toPxX(currX)
            drawContext.canvas.nativeCanvas.drawLine(px, marginY, px, h - marginY, axisPaint)
            drawContext.canvas.nativeCanvas.drawText("%.0f".format(currX), px, h - marginY + 28f, textPaintX)
        }

        // Draw labels
        val titlePaint = android.graphics.Paint().apply {
            color = android.graphics.Color.DKGRAY
            textSize = 22f
            isAntiAlias = true
        }
        drawContext.canvas.nativeCanvas.drawText(yAxisUnits, marginX - 15f, marginY - 15f, titlePaint)
        drawContext.canvas.nativeCanvas.drawText(xAxisUnits, w - marginX + 10f, h - marginY + 28f, titlePaint)

        // 2. Plot reference standard curves: S2 Minus, Median, S2 Plus
        val pathS2Minus = Path()
        val pathMedian = Path()
        val pathS2Plus = Path()

        standardCurves.forEachIndexed { index, point ->
            val px = toPxX(point.x.toFloat())
            val pyMinus = toPxY(point.s2Minus.toFloat())
            val pyMedian = toPxY(point.median.toFloat())
            val pyPlus = toPxY(point.s2Plus.toFloat())

            if (index == 0) {
                pathS2Minus.moveTo(px, pyMinus)
                pathMedian.moveTo(px, pyMedian)
                pathS2Plus.moveTo(px, pyPlus)
            } else {
                pathS2Minus.lineTo(px, pyMinus)
                pathMedian.lineTo(px, pyMedian)
                pathS2Plus.lineTo(px, pyPlus)
            }
        }

        // Draw Paths beautifully
        drawPath(pathS2Minus, Color(0xFFE53935), style = strokeS2M) // -2 SD (Warning Red)
        drawPath(pathMedian, Color(0xFF4CAF50), style = strokeMed)   // Median (Perfect Green)
        drawPath(pathS2Plus, Color(0xFF1E88E5), style = strokeS2M)  // +2 SD (Upper blue)

        // 3. Draw child's actual plotted points
        if (childPoints.isNotEmpty()) {
            val childLinePath = Path()
            childPoints.forEachIndexed { index, point ->
                val px = toPxX(point.x)
                val py = toPxY(point.y)
                
                // Draw connecting line
                if (index == 0) {
                    childLinePath.moveTo(px, py)
                } else {
                    childLinePath.lineTo(px, py)
                }
                
                // Draw glowing node
                drawCircle(color = pointColor, radius = 7f, center = Offset(px, py))
                drawCircle(color = Color.White, radius = 3.5f, center = Offset(px, py))
            }
            drawPath(childLinePath, pointColor.copy(alpha = 0.8f), style = Stroke(width = 4f))
        }
    }
}

// ---------------- DIALOGS (INPUT FORMS & VALIDATORS) ----------------

@Composable
fun AddChildDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, Double, Double, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("2025-01-01") }
    var gender by remember { mutableStateOf("Laki-laki") }
    var parentName by remember { mutableStateOf("") }
    var contactNo by remember { mutableStateOf("") }
    var birthWeight by remember { mutableStateOf("") }
    var birthHeight by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    var errorText by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .testTag("add_child_dialog_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Tambah Profil Anak",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Lengkap Anak") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_child_name")
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = dob,
                    onValueChange = { dob = it },
                    label = { Text("Tanggal Lahir (Format: YYYY-MM-DD)") },
                    singleLine = true,
                    placeholder = { Text("Contoh: 2025-04-12") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_child_dob")
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Gender Segment Toggle
                Text("Jenis Kelamin:", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.align(Alignment.Start))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val op1 = "Laki-laki"
                    val op2 = "Perempuan"
                    
                    OutlinedButton(
                        onClick = { gender = op1 },
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (gender == op1) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("gender_male_btn")
                    ) {
                        Text(op1, fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(
                        onClick = { gender = op2 },
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (gender == op2) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("gender_female_btn")
                    ) {
                        Text(op2, fontWeight = FontWeight.SemiBold)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = parentName,
                    onValueChange = { parentName = it },
                    label = { Text("Nama Ibu / Ayah") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_child_parent")
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = contactNo,
                    onValueChange = { contactNo = it },
                    label = { Text("No. Kontak / WA Orang Tua") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_child_phone")
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = birthWeight,
                        onValueChange = { birthWeight = it },
                        label = { Text("BB Lahir (kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_child_birth_weight")
                    )
                    OutlinedTextField(
                        value = birthHeight,
                        onValueChange = { birthHeight = it },
                        label = { Text("TB Lahir (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_child_birth_height")
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Catatan / Riwayat Bayi") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_child_notes")
                )

                if (errorText.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = errorText, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Batal")
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = {
                            if (name.trim().isEmpty() || dob.trim().isEmpty() || parentName.trim().isEmpty()) {
                                errorText = "Nama, Tanggal Lahir, & Orang tua wajib diisi!"
                                return@Button
                            }
                            // Safe Date input regex verification (YYYY-MM-DD)
                            if (!dob.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))) {
                                errorText = "Format Tanggal Lahir salah! Gunakan YYYY-MM-DD (Contoh: 2025-04-12)"
                                return@Button
                            }

                            val bw = birthWeight.toDoubleOrNull() ?: 0.0
                            val bh = birthHeight.toDoubleOrNull() ?: 0.0

                            onSave(name.trim(), dob.trim(), gender, parentName.trim(), contactNo.trim(), bw, bh, notes.trim())
                        },
                        modifier = Modifier.testTag("save_child_btn")
                    ) {
                        Text("Simpan")
                    }
                }
            }
        }
    }
}

@Composable
fun AddLogDialog(
    child: Child,
    onDismiss: () -> Unit,
    onSave: (String, Double, Double, Int, String) -> Unit
) {
    var date by remember { mutableStateOf("") }
    var weightStr by remember { mutableStateOf("") }
    var heightStr by remember { mutableStateOf("") }
    var ageStr by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    var errorText by remember { mutableStateOf("") }

    // On setup, set default timestamp
    LaunchedEffect(Unit) {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val todayStr = sdf.format(Date())
        date = todayStr
        
        // Auto calculate age in months based on Child birthDate and current timestamp
        try {
            val dobParts = child.birthDate.split("-")
            if (dobParts.size == 3) {
                val dobYear = dobParts[0].toInt()
                val dobMonth = dobParts[1].toInt()
                val dobDay = dobParts[2].toInt()

                val nowCal = Calendar.getInstance()
                val currentYear = nowCal.get(Calendar.YEAR)
                val currentMonth = nowCal.get(Calendar.MONTH) + 1
                val currentDay = nowCal.get(Calendar.DAY_OF_MONTH)

                var monthsDiff = (currentYear - dobYear) * 12 + (currentMonth - dobMonth)
                if (currentDay < dobDay) {
                    monthsDiff--
                }
                ageStr = if (monthsDiff < 0) "0" else monthsDiff.toString()
            }
        } catch (e: Exception) {
            ageStr = "0"
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .testTag("add_log_dialog_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Entri Pengukuran",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Input data penimbangan untuk: ${child.name}",
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Tanggal Timbang (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_log_date")
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = ageStr,
                    onValueChange = { ageStr = it },
                    label = { Text("Umur Anak (Bulan)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_log_age")
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = weightStr,
                    onValueChange = { weightStr = it },
                    label = { Text("Berat Badan (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    placeholder = { Text("Misal: 8.5") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_log_weight")
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = heightStr,
                    onValueChange = { heightStr = it },
                    label = { Text("Tinggi Badan (cm)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    placeholder = { Text("Misal: 72.3") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_log_height")
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Catatan / Keterangan Tambahan") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_log_notes")
                )

                // Live status preview for feedback
                val w = weightStr.toDoubleOrNull()
                val h = heightStr.toDoubleOrNull()
                val ageMonths = ageStr.toIntOrNull()
                
                if (w != null && h != null && ageMonths != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Estimasi Status Hasil:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            val statusBbtb = PosyanduStandards.interpretasiBbtb(child.gender, h, w)
                            val statusTbu = PosyanduStandards.interpretasiTbu(child.gender, ageMonths, h)
                            Text("BB/TB: $statusBbtb", style = MaterialTheme.typography.bodySmall)
                            Text("TB/U: $statusTbu", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                if (errorText.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = errorText, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Batal")
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = {
                            val wVal = weightStr.toDoubleOrNull()
                            val hVal = heightStr.toDoubleOrNull()
                            val ageVal = ageStr.toIntOrNull()

                            if (date.trim().isEmpty() || wVal == null || hVal == null || ageVal == null) {
                                errorText = "Semua isian angka wajib valid dan terisi!"
                                return@Button
                            }
                            if (!date.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))) {
                                errorText = "Format Tanggal salah! Gunakan YYYY-MM-DD"
                                return@Button
                            }

                            onSave(date.trim(), wVal, hVal, ageVal, notes.trim())
                        },
                        modifier = Modifier.testTag("save_log_btn")
                    ) {
                        Text("Simpan Data")
                    }
                }
            }
        }
    }
}
