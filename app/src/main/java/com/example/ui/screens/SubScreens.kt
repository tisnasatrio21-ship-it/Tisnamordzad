package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.data.repository.GeminiChatbot
import com.example.data.repository.ProjectRepository
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.ui.graphics.RectangleShape
import kotlin.math.*
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.ui.viewinterop.AndroidView


// ==========================================
// 1. DASHBOARD SCREEN
// ==========================================
@Composable
fun DashboardScreen(
    projects: List<Project>,
    equipments: List<Equipment>,
    onNavigateToMenu: (Int) -> Unit
) {
    // Collect calculations real-time state
    val cutFillResults = remember { ProjectRepository.cutFillResults.value }
    
    // Interactive controllers state
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatusFilter by remember { mutableStateOf("Semua") }
    var expandedProjectId by remember { mutableStateOf<String?>(null) }

    // Filter projects dynamically
    val filteredProjects = remember(projects, searchQuery, selectedStatusFilter) {
        projects.filter { prj ->
            val matchesSearch = prj.name.contains(searchQuery, ignoreCase = true) ||
                    prj.location.contains(searchQuery, ignoreCase = true) ||
                    prj.client.contains(searchQuery, ignoreCase = true) ||
                    prj.codeName.contains(searchQuery, ignoreCase = true)
            val matchesStatus = when (selectedStatusFilter) {
                "Semua" -> true
                "In-Progress" -> prj.status == "In-Progress"
                "Planning" -> prj.status == "Planning"
                "Completed" -> prj.status == "Completed"
                else -> true
            }
            matchesSearch && matchesStatus
        }
    }

    // Engineering stats compiled from filtered projects
    val totalCut = filteredProjects.sumOf { it.currentVolumeCut }
    val totalFill = filteredProjects.sumOf { it.currentVolumeFill }
    val targetCut = filteredProjects.sumOf { it.targetVolumeCut }
    val targetFill = filteredProjects.sumOf { it.targetVolumeFill }

    val activeAlat = equipments.count { it.status == "Active" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Welcoming High-Polish Branding Banner
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "INFRA NUSANTARA PERSADA",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Sistem Analisis Volume Cut & Fill Digital",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.1f),
                            shape = CircleShape,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                Icon(
                                    imageVector = Icons.Default.Dashboard,
                                    contentDescription = "Logo",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "STATUS LIVE: MONITORING UTAMA",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "Juni 2026",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        // 2. Interactive Search & Status Filters Toolbar
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Cari Berdasarkan Nama, Lokasi, Klien...", style = MaterialTheme.typography.bodyMedium) },
                    leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = MaterialTheme.colorScheme.primary) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(32.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Semua", "In-Progress", "Planning", "Completed").forEach { status ->
                        val isSelected = selectedStatusFilter == status
                        Surface(
                            modifier = Modifier
                                .clickable { selectedStatusFilter = status }
                                .height(34.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isSelected) Color.Transparent else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                            )
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            ) {
                                Text(
                                    text = status,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Compact Stats Cards Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        title = "Volume Galian (Cut)",
                        value = "%,.0f m³".format(totalCut),
                        icon = Icons.Default.TrendingDown,
                        color = CutColorRed,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Volume Timbunan (Fill)",
                        value = "%,.0f m³".format(totalFill),
                        icon = Icons.Default.TrendingUp,
                        color = FillColorBlue,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        title = "Proyek Aktif",
                        value = "${filteredProjects.size} Proyek",
                        icon = Icons.Default.Construction,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Alat Berat Aktif",
                        value = "$activeAlat/${equipments.size} Unit",
                        icon = Icons.Default.Agriculture,
                        color = IndustrialYellow,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 4. Engineering Soil Volume Balance Analyzer widget
        item {
            val netVolume = totalCut - totalFill
            val isSurplus = netVolume > 0
            val balanceColor = if (isSurplus) NetVolumeGreen else if (netVolume < 0) CutColorRed else MaterialTheme.colorScheme.onSurface
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, balanceColor.copy(alpha = 0.25f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CompareArrows,
                                contentDescription = "Soil Balance",
                                tint = balanceColor,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Neraca Volume Tanah Lapangan",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        
                        Surface(
                            color = balanceColor.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = if (isSurplus) "SURPLUS GALIAN" else if (netVolume < 0) "DEFISIT TIMBUNAN" else "SEIMBANG",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = balanceColor,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = "Net Balance:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateGrey
                        )
                        Text(
                            text = "${if (isSurplus) "+" else ""}${"%,.0f".format(netVolume)} m³",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = balanceColor
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.08f))
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    Text(
                        text = if (isSurplus) {
                            "Strategi Logistik: Terdapat kelebihan material tanah sebesar %,.0f m³. Manfaatkan material sisa galian ini sebagai urugan di seksi lain untuk mereduksi kebutuhan pengadaan tanah dari borrow pit luar."
                        } else if (netVolume < 0) {
                            "Kebutuhan Material: Proyek kekurangan %,.0f m³ material timbunan. Direkomendasikan melakukan kerjasama dropship tanah urug bersertifikat atau optimasi galian tebing pendukung."
                        } else {
                            "Kondisi Optimum: Volume galian dan timbunan di wilayah pantauan tercatat seimbang. Distribusi material tanah internal berjalan efisien."
                        }.format(abs(netVolume)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // 5. Active Cut & Fill Projects List
        item {
            Text(
                text = "Progres Konstruksi per Wilayah Proyek",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        if (filteredProjects.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Tidak ada proyek yang sesuai dengan pencarian / filter.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateGrey
                    )
                }
            }
        } else {
            items(filteredProjects) { prj ->
                val isExpanded = expandedProjectId == prj.id
                val pctCut = ((prj.currentVolumeCut / prj.targetVolumeCut) * 100).coerceIn(0.0, 100.0)
                val pctFill = ((prj.currentVolumeFill / prj.targetVolumeFill) * 100).coerceIn(0.0, 100.0)
                
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expandedProjectId = if (isExpanded) null else prj.id }
                        .animateContentSize(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isExpanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        // Title row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = prj.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${prj.codeName} | ${prj.location}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateGrey
                                )
                            }
                            
                            // Badge Status
                            val statusColor = when (prj.status) {
                                "In-Progress" -> IndustrialYellow
                                "Completed" -> NetVolumeGreen
                                "Planning" -> SlateGrey
                                else -> MaterialTheme.colorScheme.primary
                            }
                            Surface(
                                color = statusColor.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = prj.status.uppercase(),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = statusColor,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(14.dp))
                        
                        // Volume Cut Progress
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Galian (Cut)",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.width(90.dp),
                                fontWeight = FontWeight.Medium
                            )
                            LinearProgressIndicator(
                                progress = { (pctCut / 100f).toFloat() },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = CutColorRed,
                                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${"%.1f".format(pctCut)}%",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(36.dp),
                                textAlign = TextAlign.End
                            )
                        }
                        Text(
                            text = "Realisasi: ${"%,.0f".format(prj.currentVolumeCut)} m³ dari target ${"%,.0f".format(prj.targetVolumeCut)} m³",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateGrey,
                            modifier = Modifier.padding(start = 90.dp, bottom = 8.dp)
                        )
                        
                        // Volume Fill Progress
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Timbunan (Fill)",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.width(90.dp),
                                fontWeight = FontWeight.Medium
                            )
                            LinearProgressIndicator(
                                progress = { (pctFill / 100f).toFloat() },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = FillColorBlue,
                                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${"%.1f".format(pctFill)}%",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(36.dp),
                                textAlign = TextAlign.End
                            )
                        }
                        Text(
                            text = "Realisasi: ${"%,.0f".format(prj.currentVolumeFill)} m³ dari target ${"%,.0f".format(prj.targetVolumeFill)} m³",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateGrey,
                            modifier = Modifier.padding(start = 90.dp, bottom = 4.dp)
                        )
                        
                        // Expand Indicator Arrow
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = if (isExpanded) "Sembunyikan detail" else "Tampilkan detail",
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        
                        // Expanded Section detail
                        AnimatedVisibility(
                            visible = isExpanded,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp)
                            ) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.08f))
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                // Details Row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(text = "KLIEN PROYEK", style = MaterialTheme.typography.labelSmall, color = SlateGrey, fontWeight = FontWeight.Bold)
                                        Text(text = prj.client, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(text = "CAKUPAN AREA", style = MaterialTheme.typography.labelSmall, color = SlateGrey, fontWeight = FontWeight.Bold)
                                        Text(text = "${"%,.1f".format(prj.totalAreaM2 / 10000.0)} Hektar", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                // Local Project Soil Balance
                                val prjNet = prj.currentVolumeCut - prj.currentVolumeFill
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Neraca Internal Seksi:",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "${if (prjNet > 0) "Surplus " else if (prjNet < 0) "Defisit " else "Seimbang "}${ "%,.0f".format(abs(prjNet)) } m³",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (prjNet > 0) NetVolumeGreen else if (prjNet < 0) CutColorRed else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                // Assigned Equipments checklist
                                val siteKeyword = if (prj.id == "PRJ-01") "Indramayu" else "Subang"
                                val mappedEquipments = equipments.filter {
                                    it.name.contains(siteKeyword, ignoreCase = true) ||
                                            it.locationLabel.contains(siteKeyword, ignoreCase = true)
                                }
                                
                                Text(
                                    text = "ALAT BERAT DI LOKASI (${mappedEquipments.size} UNIT):",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SlateGrey,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                
                                if (mappedEquipments.isEmpty()) {
                                    Text(
                                        text = "Tidak ada alat berat terdeteksi GPS di lokasi seksi ini.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SlateGrey
                                    )
                                } else {
                                    mappedEquipments.forEach { eq ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 3.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .background(
                                                            color = if (eq.status == "Active") NetVolumeGreen else IndustrialYellow,
                                                            shape = CircleShape
                                                        )
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = eq.name.substringBefore(" -"),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    maxLines = 1,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                            Text(
                                                text = "${eq.productivity} m³/jam | ${eq.status}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SlateGrey
                                            )
                                        }
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(16.dp))
                                
                                // Direct Navigation Engineering button
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { onNavigateToMenu(1) }, // GIS map
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(vertical = 12.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Map, contentDescription = "Peta")
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Peta GIS", style = MaterialTheme.typography.labelLarge)
                                    }
                                    Button(
                                        onClick = { onNavigateToMenu(2) }, // Calculator
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(vertical = 12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                    ) {
                                        Icon(imageVector = Icons.Default.Calculate, contentDescription = "Kalkulator")
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Kalkulasi TIN", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. Recent Topographic Volume Computations Feed
        item {
            Text(
                text = "Kalkulasi Volume Terakhir (CAD / Drone Uploads)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        if (cutFillResults.isEmpty()) {
            item {
                Text(
                    text = "Belum ada riwayat unggah berkas CAD / LandXML topography.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateGrey,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }
        } else {
            items(cutFillResults.take(3)) { res ->
                val associatedPrj = projects.find { it.id == res.projectId }
                Card(
                    modifier = Modifier
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = res.areaName,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = associatedPrj?.codeName ?: "",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Metode: ${res.method.label} | Berkas: ${res.fileSource} (${res.fileType})",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateGrey
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(text = "GALIAN (CUT)", style = MaterialTheme.typography.labelSmall, color = CutColorRed, fontWeight = FontWeight.Bold)
                                Text(text = "%,.0f m³".format(res.cutVolume), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                            Column {
                                Text(text = "TIMBUNAN (FILL)", style = MaterialTheme.typography.labelSmall, color = FillColorBlue, fontWeight = FontWeight.Bold)
                                Text(text = "%,.0f m³".format(res.fillVolume), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(text = "NET VOLUME", style = MaterialTheme.typography.labelSmall, color = if (res.netVolume > 0) NetVolumeGreen else CutColorRed, fontWeight = FontWeight.Bold)
                                Text(text = "${if (res.netVolume > 0) "+" else ""}${"%,.0f".format(res.netVolume)} m³", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // 7. Navigation Quick Action buttons
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Aksi Cepat Menu Lapangan",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        QuickActionButton(text = "Peta GIS", icon = Icons.Default.Map, onClick = { onNavigateToMenu(1) })
                        QuickActionButton(text = "Kalkulator", icon = Icons.Default.Calculate, onClick = { onNavigateToMenu(2) })
                        QuickActionButton(text = "Kamera HP", icon = Icons.Default.PhotoCamera, onClick = { onNavigateToMenu(4) })
                        QuickActionButton(text = "AI Tanya", icon = Icons.Default.SmartToy, onClick = { onNavigateToMenu(7) })
                    }
                }
            }
        }
    }
}

@Composable
fun StatCard(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = icon, contentDescription = title, tint = color, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = title, style = MaterialTheme.typography.labelSmall, color = SlateGrey, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

@Composable
fun LegendRow(color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(text = text, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun QuickActionButton(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .padding(8.dp)
    ) {
        Icon(imageVector = icon, contentDescription = text, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = text, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium)
    }
}


// ==========================================
// 2. PETA GIS SCREEN (WITH POLYGON DRAWING & CALCULATION)
// ==========================================
@Composable
fun MapScreen(
    polygons: List<PolygonArea>,
    selectedProject: Project,
    onAddPolygon: (String, List<GeoPoint>, String) -> Unit,
    onDeletePolygon: (String) -> Unit
) {
    var mapStyle by remember { mutableStateOf("SATELLITE") } // SATELLITE, TERRAIN, HYBRID
    var searchTxt by remember { mutableStateOf("") }
    var zoomLevel by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    // Navigation GPS states
    var mockGpsLat by remember { mutableDoubleStateOf(-6.3456) }
    var mockGpsLng by remember { mutableDoubleStateOf(108.3248) }
    var elevationCursor by remember { mutableDoubleStateOf(12.3) }
    var compassCourse by remember { mutableFloatStateOf(45f) }

    // Drawing Polygon modes
    var isDrawingMode by remember { mutableStateOf(false) }
    val drawnPoints = remember { mutableStateListOf<GeoPoint>() }
    var drawnPolyName by remember { mutableStateOf("Area Galian Tambahan") }

    LaunchedEffect(zoomLevel, panOffset) {
        // Adjust simulated GPS slightly for animation feeling
        mockGpsLat = -6.3456 + (panOffset.y.toDouble() * 0.00001)
        mockGpsLng = 108.3248 + (panOffset.x.toDouble() * 0.00001)
        elevationCursor = 12.3 + (zoomLevel.toDouble() * 1.5) - (panOffset.y.toDouble() * 0.01)
        compassCourse = (compassCourse + 3) % 360
    }

    Box(modifier = Modifier.fillMaxSize().background(SlateBlack)) {
        // Fullbleed Simulated Vector Canvas Map
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { offset ->
                            if (isDrawingMode) {
                                // Translate screen tap offset into relative GPS simulation coordinate
                                val baseLatVal = if (selectedProject.id == "PRJ-01") -6.3452 else -6.5682
                                val simulatedLat = baseLatVal + ((offset.y - size.height / 2f).toDouble() * 0.00001 / zoomLevel.toDouble())

                                val baseLngVal = if (selectedProject.id == "PRJ-01") 108.3241 else 107.7584
                                val simulatedLng = baseLngVal + ((offset.x - size.width / 2f).toDouble() * 0.00001 / zoomLevel.toDouble())

                                val computedElev = 10.0 + (offset.x % 50).toDouble() + (offset.y % 15).toDouble() / 5.0
                                drawnPoints.add(GeoPoint(simulatedLat, simulatedLng, computedElev))
                            }
                        }
                    )
                }
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        panOffset = Offset(panOffset.x + dragAmount.x, panOffset.y + dragAmount.y)
                    }
                }
        ) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val baseLat = if (selectedProject.id == "PRJ-01") -6.3452 else -6.5682
            val baseLng = if (selectedProject.id == "PRJ-01") 108.3241 else 107.7584

            // 1. Draw Map Background grid based on view mode style
            val gridColor = when (mapStyle) {
                "SATELLITE" -> Color(0xFF15181C)
                "TERRAIN" -> Color(0xFF2B3A22)
                else -> Color(0xFF1C2D37)
            }
            drawRect(color = gridColor)

            // Draw topography grid loops representing contours/terrain lines
            val borderBrush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.08f), Color.Transparent),
                center = center + panOffset,
                radius = 1200f * zoomLevel
            )
            drawCircle(brush = borderBrush, radius = 800f * zoomLevel, center = center + panOffset)

            // Dynamic grid lines representing terrain topography curves
            for (i in -10..10) {
                val x = center.x + panOffset.x + (i * 120f * zoomLevel)
                val y = center.y + panOffset.y + (i * 120f * zoomLevel)
                
                drawLine(
                    color = Color.White.copy(alpha = 0.04f),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1.dp.toPx()
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.04f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )

                // Visual topographical contour circles (terrain view)
                if (mapStyle == "TERRAIN" || mapStyle == "HYBRID") {
                    drawCircle(
                        color = Color(0xFF8F7B56).copy(alpha = 0.2f),
                        radius = abs(i) * 90f * zoomLevel,
                        center = center + panOffset + Offset(30f, 60f),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
            }

            // Draw historical polygons saved in repository
            polygons.forEach { poly ->
                if (poly.projectId == selectedProject.id && poly.points.size >= 3) {
                    val polyPoints = poly.points.map { pt ->
                        val dx = (pt.longitude - baseLng) * 111139.0
                        val dy = (pt.latitude - baseLat) * 111194.0
                        center + panOffset + Offset(
                            (dx * 180f * zoomLevel).toFloat(),
                            (dy * 180f * zoomLevel).toFloat()
                        )
                    }

                    // Render lines connecting vertices
                    for (i in polyPoints.indices) {
                        val next = (i + 1) % polyPoints.size
                        drawLine(
                            color = Color(android.graphics.Color.parseColor(poly.colorHex)),
                            start = polyPoints[i],
                            end = polyPoints[next],
                            strokeWidth = 3.dp.toPx()
                        )
                    }

                    // Draw filled surface transparently
                    drawCircle(
                        color = Color(android.graphics.Color.parseColor(poly.colorHex)).copy(alpha = 0.15f),
                        radius = 40f * zoomLevel,
                        center = polyPoints[0]
                    )
                }
            }

            // Draw current active drawing points
            if (isDrawingMode && drawnPoints.isNotEmpty()) {
                val screenPts = drawnPoints.map { pt ->
                    val dx = (pt.longitude - baseLng) * 111139.0
                    val dy = (pt.latitude - baseLat) * 111194.0
                    center + panOffset + Offset(
                        (dx * 180f * zoomLevel).toFloat(),
                        (dy * 180f * zoomLevel).toFloat()
                    )
                }

                // Draw circles for vertices
                screenPts.forEach { pt ->
                    drawCircle(color = IndustrialYellow, radius = 6.dp.toPx(), center = pt)
                }

                // Connect active points
                for (i in 0 until screenPts.size - 1) {
                    drawLine(
                        color = IndustrialYellow,
                        start = screenPts[i],
                        end = screenPts[i + 1],
                        strokeWidth = 2.dp.toPx()
                    )
                }
                if (screenPts.size >= 3) {
                    drawLine(
                        color = IndustrialYellow,
                        start = screenPts.last(),
                        end = screenPts.first(),
                        strokeWidth = 2.dp.toPx()
                    )
                }
            }

            // Draw simulated active machinery locations (heavy instruments tracking)
            drawCircle(
                color = SafetyOrange,
                radius = 12.dp.toPx(),
                center = center + panOffset + Offset(50f * zoomLevel, -100f * zoomLevel)
            )
            drawCircle(
                color = SafetyGreen,
                radius = 10.dp.toPx(),
                center = center + panOffset + Offset(-150f * zoomLevel, 200f * zoomLevel)
            )
        }

        // Search Bar at Top of GIS screen
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .align(Alignment.TopCenter),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = Icons.Default.Search, contentDescription = "Search GIS", tint = SlateGrey)
                Spacer(modifier = Modifier.width(10.dp))
                TextField(
                    value = searchTxt,
                    onValueChange = { searchTxt = it },
                    placeholder = { Text("Cari koordinat / nomor zona proyek...") },
                    modifier = Modifier.weight(1f),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    singleLine = true
                )
                IconButton(onClick = { mapStyle = when(mapStyle) {
                    "SATELLITE" -> "TERRAIN"
                    "TERRAIN" -> "HYBRID"
                    else -> "SATELLITE"
                }}) {
                    Icon(imageVector = Icons.Default.Layers, contentDescription = "Layers", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // Compass, Zoom Controls and Layer overlay
        Column(
            modifier = Modifier
                .padding(16.dp)
                .align(Alignment.CenterEnd),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IconButton(
                onClick = { zoomLevel = (zoomLevel + 0.2f).coerceAtMost(3f) },
                modifier = Modifier.background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp))
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Zoom In", tint = MaterialTheme.colorScheme.onSurface)
            }
            IconButton(
                onClick = { zoomLevel = (zoomLevel - 0.2f).coerceAtLeast(0.5f) },
                modifier = Modifier.background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp))
            ) {
                Icon(imageVector = Icons.Default.Remove, contentDescription = "Zoom Out", tint = MaterialTheme.colorScheme.onSurface)
            }
            IconButton(
                onClick = { panOffset = Offset.Zero; zoomLevel = 1.0f },
                modifier = Modifier.background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp))
            ) {
                Icon(imageVector = Icons.Default.MyLocation, contentDescription = "Recenter", tint = MaterialTheme.colorScheme.primary)
            }

            // Custom rotatable kompas widget
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(SlateCarbon)
                    .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowUpward,
                    contentDescription = "Compass",
                    tint = Color.Red,
                    modifier = Modifier
                        .size(24.dp)
                        .rotate(compassCourse)
                )
                Text(
                    text = "U",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 2.dp)
                )
            }
        }

        // Live cursor data stream (bottom metadata bar)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .align(Alignment.BottomCenter),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "MONITORING GIS INDONESIA", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Text(text = "Lat: ${"%.5f".format(mockGpsLat)} | Lng: ${"%.5f".format(mockGpsLng)}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        Text(text = "Estimasi Elevasi: ${"%.1f".format(elevationCursor)} mdpl (WGS84)", style = MaterialTheme.typography.bodySmall, color = SlateGrey)
                    }

                    // Start/Stop layout drawing control trigger
                    Button(
                        onClick = {
                            if (isDrawingMode) {
                                // Save drawn points if size valid
                                if (drawnPoints.size >= 3) {
                                    onAddPolygon(drawnPolyName, drawnPoints.toList(), "#FFE53935")
                                }
                                isDrawingMode = false
                                drawnPoints.clear()
                            } else {
                                isDrawingMode = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isDrawingMode) Color.Red else MaterialTheme.colorScheme.primary
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(
                            imageVector = if (isDrawingMode) Icons.Default.Save else Icons.Default.Gesture,
                            contentDescription = "State"
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = if (isDrawingMode) "Selesai" else "Mulai Gambar")
                    }
                }

                // If currently drawing, show coordinates table & actions
                if (isDrawingMode) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "Gambar Poligon Area: Ketuk layar map untuk menambahkan simpul galian.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    OutlinedTextField(
                        value = drawnPolyName,
                        onValueChange = { drawnPolyName = it },
                        label = { Text("Nama Klaster Area") },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        textStyle = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Simpul saat ini: ${drawnPoints.size} titik", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }

                // List existing polygons and export options
                if (polygons.any { it.projectId == selectedProject.id }) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "Poligon Terdaftar: ", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        polygons.filter { it.projectId == selectedProject.id }.forEach { poly ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = SlateCarbon),
                                border = BorderStroke(1.dp, SlateMedium)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(text = poly.name, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.White)
                                        Text(text = "Luas: ${"%,.0f".format(poly.areaM2)} m² | Keliling: ${"%.1f m".format(poly.perimeterM)}", style = MaterialTheme.typography.bodySmall, color = SlateLight)
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    // Export dropdown simulate
                                    var exportMenuExpanded by remember { mutableStateOf(false) }
                                    Box {
                                        IconButton(onClick = { exportMenuExpanded = true }, modifier = Modifier.size(24.dp)) {
                                            Icon(imageVector = Icons.Default.Share, contentDescription = "Export GIS", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                        }
                                        DropdownMenu(expanded = exportMenuExpanded, onDismissRequest = { exportMenuExpanded = false }) {
                                            DropdownMenuItem(text = { Text("Export KML") }, onClick = { exportMenuExpanded = false })
                                            DropdownMenuItem(text = { Text("Export GeoJSON") }, onClick = { exportMenuExpanded = false })
                                            DropdownMenuItem(text = { Text("Export Shapefile (SHP)") }, onClick = { exportMenuExpanded = false })
                                        }
                                    }
                                    IconButton(onClick = { onDeletePolygon(poly.id) }, modifier = Modifier.size(24.dp)) {
                                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


// ==========================================
// 3. MODE 3D SCREEN
// ==========================================
@Composable
fun ThreeJsTerrainViewer(selectedProject: Project, elevationScale: Float, isScanning: Boolean, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val webView = remember {
        WebView(context).apply {
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                allowFileAccess = true
                useWideViewPort = true
                loadWithOverviewMode = true
                mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            }
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    view?.evaluateJavascript("window.updateTerrainProject('${selectedProject.id}', $elevationScale)", null)
                }
            }
            loadUrl("file:///android_asset/terrain_viewer.html")
        }
    }

    LaunchedEffect(selectedProject) {
        webView.evaluateJavascript("window.updateTerrainProject('${selectedProject.id}', $elevationScale)", null)
    }

    LaunchedEffect(elevationScale) {
        webView.evaluateJavascript("window.updateElevationScale($elevationScale)", null)
    }

    LaunchedEffect(isScanning) {
        webView.evaluateJavascript("window.toggleDroneAnimation($isScanning)", null)
    }

    AndroidView(
        factory = { webView },
        modifier = modifier
    )
}
@Composable
fun Mode3DScreen(selectedProject: Project) {
    var angleX by remember { mutableFloatStateOf(60f) }
    var angleZ by remember { mutableFloatStateOf(45f) }
    var tiltLevel by remember { mutableFloatStateOf(30f) }
    var isFlyThroughRunning by remember { mutableStateOf(false) }
    var flyStep by remember { mutableStateOf(0f) }
    var selectedEngine by remember { mutableStateOf("Three.js") } // "Three.js" or "Canvas"

    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(isFlyThroughRunning) {
        if (isFlyThroughRunning) {
            while (isFlyThroughRunning) {
                flyStep = (flyStep + 0.05f) % 3.1415f
                angleZ = (angleZ + 0.5f) % 360f
                angleX = 45f + (sin(flyStep) * 15f)
                delay(33)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateBlack)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SlateCarbon)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "MODEL TERRAIN 3D PROYEK", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = IndustrialYellow)
                    Text(text = "Metode TIN AutoCAD Civil 3D & Google Terrain Mapbox", style = MaterialTheme.typography.bodySmall, color = SlateLight)
                }
                Surface(
                    color = if (isFlyThroughRunning) CutColorRed else SafetyGreen,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = if (isFlyThroughRunning) "FLY-THROUGH ON" else "READY",
                        modifier = Modifier.padding(4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // engine selector tab control bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SlateCarbon, RoundedCornerShape(8.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf("Three.js WebGL", "Canvas Native").forEach { engine ->
                val isSelected = (engine == "Three.js WebGL" && selectedEngine == "Three.js") ||
                        (engine == "Canvas Native" && selectedEngine == "Canvas")
                
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedEngine = if (engine.startsWith("Three")) "Three.js" else "Canvas" },
                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        Text(
                            text = engine,
                            color = if (isSelected) Color.White else SlateLight,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Vector Rotating 3D Mesh Terrain Box / Three.js interactive terrain layout
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .background(Color.Black)
                .border(1.dp, SlateMedium),
            contentAlignment = Alignment.Center
        ) {
            if (selectedEngine == "Three.js") {
                ThreeJsTerrainViewer(
                    selectedProject = selectedProject,
                    elevationScale = tiltLevel / 20f,
                    isScanning = isFlyThroughRunning,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val scale = 8f * (zoomAndScale(tiltLevel))

                    // Draw bounding model cube base borders
                    // Rotated points calculated using dynamic trig vectors
                    val radZ = Math.toRadians(angleZ.toDouble())
                    val cosZ = cos(radZ).toFloat()
                    val sinZ = sin(radZ).toFloat()

                    // Generate simulated grid vertices
                    val gridSize = 10
                    val points3D = mutableListOf<Triple<Float, Float, Float>>()
                    for (x in -gridSize/2..gridSize/2) {
                        for (y in -gridSize/2..gridSize/2) {
                            // elevation height Z calculated using an engineering saddle formula representing galian/timbunan
                            val r = sqrt((x*x + y*y).toDouble())
                            val elevZ = if (selectedProject.id == "PRJ-01") {
                                (cos(r * 0.8) * 12.0) + (sin(x.toDouble() * 0.5) * 5.0)
                            } else {
                                (sin(r * 0.5) * -18.0) + (cos(y.toDouble() * 0.6) * 8.0)
                            }
                            points3D.add(Triple(x * 30f, y * 30f, (elevZ * 3.0).toFloat()))
                        }
                    }

                    // Project 3D points [X, Y, Z] onto 2D viewport [screenX, screenY]
                    val projectedPts = points3D.map { (ptX, ptY, ptZ) ->
                        // Z rotation
                        val rotX = ptX * cosZ - ptY * sinZ
                        val rotY = ptX * sinZ + ptY * cosZ
                        
                        // X tilt pitch
                        val pitchRad = Math.toRadians(angleX.toDouble())
                        val finalX = rotX
                        val finalY = rotY * cos(pitchRad).toFloat() - ptZ * sin(pitchRad).toFloat()

                        center + Offset(finalX * scale, finalY * scale)
                    }

                    // Draw wireframe grid networks
                    for (i in 0 until gridSize) {
                        for (j in 0 until gridSize) {
                            val idx = i * (gridSize + 1) + j
                            if (idx < projectedPts.size) {
                                // connect horizontal line
                                if (j < gridSize && idx + 1 < projectedPts.size) {
                                    val elev = points3D[idx].third
                                    val lineColor = if (elev > 0) CutColorRed.copy(alpha = 0.5f) else FillColorBlue.copy(alpha = 0.5f)
                                    drawLine(color = lineColor, start = projectedPts[idx], end = projectedPts[idx + 1], strokeWidth = 1.dp.toPx())
                                }
                                // connect vertical line
                                if (i < gridSize && idx + (gridSize + 1) < projectedPts.size) {
                                    val elev = points3D[idx].third
                                    val lineColor = if (elev > 0) CutColorRed.copy(alpha = 0.5f) else FillColorBlue.copy(alpha = 0.5f)
                                    drawLine(color = lineColor, start = projectedPts[idx], end = projectedPts[idx + (gridSize + 1)], strokeWidth = 1.dp.toPx())
                                }
                            }
                        }
                    }

                    // Draw beautiful central crosshairs for elevations lock
                    drawLine(color = Color.White.copy(alpha = 0.3f), start = Offset(center.x - 20f, center.y), end = Offset(center.x + 20f, center.y))
                    drawLine(color = Color.White.copy(alpha = 0.3f), start = Offset(center.x, center.y - 20f), end = Offset(center.x, center.y + 20f))
                }

                // HUD Overlays
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                ) {
                    Text(text = "Rotasi Z: ${"%.0f°".format(angleZ)}", style = MaterialTheme.typography.labelSmall, color = Color.White)
                    Text(text = "Sudut Tilt: ${"%.0f°".format(angleX)}", style = MaterialTheme.typography.labelSmall, color = Color.White)
                    Text(text = "Skala Multiplier: ${"%.1fx".format(tiltLevel / 10)}", style = MaterialTheme.typography.labelSmall, color = Color.White)
                }
            }
        }

        // Camera control interactions
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SlateCarbon)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Gimbal Kamera & Simulasi", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.RotateLeft, contentDescription = "Rotasi", tint = SlateLight)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Rotasi Orbit (Z)", modifier = Modifier.width(100.dp), color = SlateLight, fontSize = 11.sp)
                    Slider(
                        value = angleZ,
                        onValueChange = { angleZ = it },
                        valueRange = 0f..360f,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Height, contentDescription = "Tilt", tint = SlateLight)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Kemiringan (X)", modifier = Modifier.width(100.dp), color = SlateLight, fontSize = 11.sp)
                    Slider(
                        value = angleX,
                        onValueChange = { angleX = it },
                        valueRange = 20f..85f,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.ZoomIn, contentDescription = "Skala", tint = SlateLight)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Zoom 3D Model", modifier = Modifier.width(100.dp), color = SlateLight, fontSize = 11.sp)
                    Slider(
                        value = tiltLevel,
                        onValueChange = { tiltLevel = it },
                        valueRange = 10f..50f,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(
                        onClick = { isFlyThroughRunning = !isFlyThroughRunning },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isFlyThroughRunning) CutColorRed else SafetyGreen
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(imageVector = if (isFlyThroughRunning) Icons.Default.VideocamOff else Icons.Default.PlayArrow, contentDescription = "Fly")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = if (isFlyThroughRunning) "Stop Fly Through" else "Mulai Fly Through")
                    }
                }
            }
        }
    }
}

private fun zoomAndScale(tilt: Float): Float {
    return tilt / 20f
}


// ==========================================
// 4. CUT & FILL CALCULATOR (AI AUTO INTEGRATION)
// ==========================================
@Composable
fun CutFillCalculatorScreen(
    selectedProject: Project,
    onCalculate: (String, List<GeoPoint>, Double, String, String) -> Unit
) {
    var areaName by remember { mutableStateOf("Sektor Tambahan Baru") }
    var referenceDatum by remember { mutableStateOf("12.5") }
    var fileSelectedName by remember { mutableStateOf("") }
    var fileSelectedType by remember { mutableStateOf("") } // DWG, CSV, LandXML
    var runningAnalysis by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    // Mock GeoPoints loaded from files
    val fileGeoPoints = listOf(
        GeoPoint(-6.3450, 108.3240, 15.2),
        GeoPoint(-6.3465, 108.3242, 13.8),
        GeoPoint(-6.3462, 108.3258, 12.1),
        GeoPoint(-6.3448, 108.3255, 11.5)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "CALCULATOR VOLUME & MODEL TIN",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Upload file galian (KML/DWG/CSV) dan hitung galian otomatis.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateGrey
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text = "1. Parameter Konstruksi", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)

                Text(text = "Proyek Terpilih: ${selectedProject.name}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)

                OutlinedTextField(
                    value = areaName,
                    onValueChange = { areaName = it },
                    label = { Text("Nama Klaster Galian / Sektor") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = referenceDatum,
                    onValueChange = { referenceDatum = it },
                    label = { Text("Elevasi Datum Rencana / Base Level (meter)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // File uploader container
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "2. Sumber File Koordinat / Grid Topografi", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .background(SlateCarbon, RoundedCornerShape(12.dp))
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .clickable {
                            // Trigger file select simulator
                            fileSelectedName = "topo_survei_rtk_" + System.currentTimeMillis() % 10000 + ".dwg"
                            fileSelectedType = "DWG"
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                        Icon(
                            imageVector = Icons.Default.FileUpload,
                            contentDescription = "Upload",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (fileSelectedName.isNotEmpty()) "File Siap: $fileSelectedName ($fileSelectedType)" else "Ketuk untuk upload file (DWG, LandXML, CSV, KML)",
                            color = if (fileSelectedName.isNotEmpty()) Color.Green else SlateLight,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelMedium
                        )
                        Text(
                            text = "Mendukung metode TIN AutoCAD Civil 3D",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateGrey,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }

                if (fileSelectedName.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { fileSelectedName = ""; fileSelectedType = "" },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray)
                    ) {
                        Text(text = "Ganti File", color = Color.White)
                    }
                }
            }
        }

        // Run AI analysis
        Button(
            onClick = {
                if (fileSelectedName.isEmpty()) return@Button
                coroutineScope.launch {
                    runningAnalysis = true
                    delay(2000) // Simulate TIN calculations
                    runningAnalysis = false
                    val datum = referenceDatum.toDoubleOrNull() ?: 12.5
                    onCalculate(areaName, fileGeoPoints, datum, fileSelectedName, fileSelectedType)
                }
            },
            enabled = fileSelectedName.isNotEmpty() && !runningAnalysis,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            shape = RoundedCornerShape(8.dp)
        ) {
            if (runningAnalysis) {
                CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(text = "Menghitung TIN Mesh Volume...")
            } else {
                Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "AI")
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Hitung TIN Volume (Otomatis)")
            }
        }
    }
}


// ==========================================
// 5. AI TERRAIN ANALYSIS SCREEN
// ==========================================
@Composable
fun TerrainAnalysisScreen(selectedProject: Project) {
    var minSlopeAngle by remember { mutableFloatStateOf(10f) }
    var runningDranage by remember { mutableStateOf(false) }
    var showLongsorHeatmap by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateBlack)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SlateCarbon)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "AI GEOTECHNICAL & SLOPE ANALYSIS",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = IndustrialOrange
                )
                Text(
                    text = "Analisa otomatis rawan longsor, zonasi kemiringan lereng & arah drainase",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateLight
                )
            }
        }

        // Sliders controlling parameter triggers
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SlateCarbon)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Pendeteksi Batas Toleransi Lereng (Kemiringan)", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Min Slope: ${"%.0f°".format(minSlopeAngle)}", modifier = Modifier.width(110.dp), color = SlateLight, fontSize = 11.sp)
                    Slider(
                        value = minSlopeAngle,
                        onValueChange = { minSlopeAngle = it },
                        valueRange = 5f..45f,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Live Vector Visualizer (Slope Heatmap)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.Black)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Visualisasi Heatmap Bahaya Longsor & Drainase", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White)
                    IconButton(onClick = { showLongsorHeatmap = !showLongsorHeatmap }) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = "Reload", tint = MaterialTheme.colorScheme.primary)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .background(Color(0xFF0D0D11)),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height

                        // Draw background contour profile
                        val gradient = Brush.linearGradient(
                            colors = listOf(Color(0xFF1E1E2F), Color(0xFF0F0F14)),
                            start = Offset.Zero,
                            end = Offset(w, h)
                        )
                        drawRect(brush = gradient)

                        // Draw Simulated Slope heat points based on tilt slider value
                        val dangerRadius = 24.dp.toPx() + (minSlopeAngle * 1.5f)
                        
                        // Zone 1: Danger Red (Longsor)
                        drawCircle(
                            color = Color.Red.copy(alpha = if (showLongsorHeatmap) 0.45f else 0.25f),
                            radius = dangerRadius,
                            center = Offset(w * 0.35f, h * 0.4f)
                        )
                        drawCircle(
                            color = Color.Red.copy(alpha = 0.6f),
                            radius = 10f,
                            center = Offset(w * 0.35f, h * 0.4f)
                        )

                        // Zone 2: Warning Amber
                        drawCircle(
                            color = Color.Yellow.copy(alpha = 0.2f),
                            radius = dangerRadius * 1.3f,
                            center = Offset(w * 0.65f, h * 0.65f)
                        )

                        // Draw overlaying natural drainage arrows representing terrain runoff flows
                        for (i in 1..4) {
                            val startX = w * 0.25f * i - 20f
                            val startY = h * 0.2f + (i * 20f)
                            drawLine(
                                color = Color.Cyan.copy(alpha = 0.7f),
                                start = Offset(startX, startY),
                                end = Offset(startX + 25f, startY + 30f),
                                strokeWidth = 2.dp.toPx()
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                    ) {
                        Text(text = "● Zona Bahaya Longsor (> ${"%.0f°".format(minSlopeAngle)})", style = MaterialTheme.typography.bodySmall, color = Color.Red)
                        Text(text = "● Jalur Drainase Alami (Air)", style = MaterialTheme.typography.bodySmall, color = Color.Cyan)
                    }
                }
            }
        }

        // Quick AI Diagnostic Reports
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SlateCarbon)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = "Rekomendasi Teknik Sipil & AI", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = IndustrialYellow)

                Text(
                    text = "● **Zonasi Indramayu Sektor 2**: Risiko rendah, drainase terkendali. Profil miring 14°. Aman untuk operasional dump truck.\n" +
                    "● **Zonasi Subang Spillway Utama**: REKOMENDASI TERASERING. Terdeteksi kemiringan kritis 36° di koordinat sisi tebing kanan. Potensi longsor tinggi jika akumulasi curah hujan tinggi.\n" +
                    "● **Sistem Drainase Rencana**: Buat saluran pengalih (natural drainage diversion) sepanjang 120 meter di tebing atas.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { /* Generate PDF report */ },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Default.Description, contentDescription = "PDF")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Export Laporan Analisa PDF")
                }
            }
        }
    }
}


// ==========================================
// 6. CAMERA LAPANGAN (WITH WATERMARK)
// ==========================================
@Composable
fun CameraScreen(
    photos: List<PhotoRecord>,
    selectedProject: Project,
    onTakePhoto: (String, Double, Double, Double, String) -> Unit
) {
    var photoTitle by remember { mutableStateOf("Progress Galian Tebing A") }
    var mockLat by remember { mutableDoubleStateOf(-6.3453) }
    var mockLng by remember { mutableDoubleStateOf(108.3242) }
    var mockElev by remember { mutableDoubleStateOf(12.3) }
    var capturesSuccessfulTxt by remember { mutableStateOf("") }
    var showBeforeAfterMode by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "KAMERA HP WATERMARK SEKTOR",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Ambil foto bukti otentik dengan watermark otomatis (Koordinat, Elevasi, Tanggal, Surveyor)",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateGrey
                )
            }
        }

        // Live high-tech camera viewport simulation
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .background(Color.Black, RoundedCornerShape(12.dp))
                .border(2.dp, MaterialTheme.colorScheme.secondary, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            // Camera grid backdrop simulated via Canvas lines
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                // Grid lines standard
                drawLine(color = Color.White.copy(alpha = 0.2f), start = Offset(w/3f, 0f), end = Offset(w/3f, h))
                drawLine(color = Color.White.copy(alpha = 0.2f), start = Offset(2*w/3f, 0f), end = Offset(2*w/3f, h))
                drawLine(color = Color.White.copy(alpha = 0.2f), start = Offset(0f, h/3f), end = Offset(w, h/3f))
                drawLine(color = Color.White.copy(alpha = 0.2f), start = Offset(0f, 2*h/3f), end = Offset(w, 2*h/3f))

                // Camera focal bracket indicators
                drawRect(
                    color = IndustrialOrange,
                    topLeft = Offset(w/2f - 40f, h/2f - 45f),
                    size = Size(80f, 90f),
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            // High-Tech Digital Watermark overlays (Coordinates, elevation, current date and project owner)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
                    .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                    .padding(8.dp)
            ) {
                Text(text = "PROYEK: ${selectedProject.name.uppercase()}", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                Text(text = "KOORDINAT: ${"%.5f".format(mockLat)}, ${"%.5f".format(mockLng)}", style = MaterialTheme.typography.labelSmall, color = Color.White)
                Text(text = "ELEVASI: ${"%.1f".format(mockElev)}m (WGS84 Elev)", style = MaterialTheme.typography.labelSmall, color = Color.Yellow, fontWeight = FontWeight.Bold)
                Text(text = "SURVEYOR: S. Setiawan | CFT Tracker", style = MaterialTheme.typography.labelSmall, color = Color.White)
                Text(text = "TANGGAL: 15 Jun 2026 09:09 UTC+7", style = MaterialTheme.typography.labelSmall, color = Color.White)
            }

            // Crosshair dot
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(Color.Red, CircleShape)
            )
        }

        // Tweak coordinates inputs (supervisor simulator)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = "Simulasi Sensor Lokasi HP", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                
                OutlinedTextField(
                    value = photoTitle,
                    onValueChange = { photoTitle = it },
                    label = { Text("Judul Foto Progress") }
                )

                Row {
                    OutlinedTextField(
                        value = "%.4f".format(mockLat),
                        onValueChange = {},
                        label = { Text("Mock Lat") },
                        modifier = Modifier.weight(1f).padding(end = 4.dp),
                        readOnly = true
                    )
                    OutlinedTextField(
                        value = "%.4f".format(mockLng),
                        onValueChange = {},
                        label = { Text("Mock Lng") },
                        modifier = Modifier.weight(1f).padding(start = 4.dp),
                        readOnly = true
                    )
                }

                Button(
                    onClick = {
                        onTakePhoto(photoTitle, mockLat, mockLng, mockElev, "S. Setiawan")
                        capturesSuccessfulTxt = "Foto watermark berhasil disimpan ke Galeri Sipil!"
                        coroutineScope.launch {
                            delay(2500)
                            capturesSuccessfulTxt = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(imageVector = Icons.Default.CameraAlt, contentDescription = "Capture")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Ambil Foto Berwatermark")
                }

                if (capturesSuccessfulTxt.isNotEmpty()) {
                    Text(text = capturesSuccessfulTxt, style = MaterialTheme.typography.bodySmall, color = Color.Green, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Gallery & Before After
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Koleksi Galeri Foto Sektor", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    TextButton(onClick = { showBeforeAfterMode = !showBeforeAfterMode }) {
                        Text(text = if (showBeforeAfterMode) "Show Galeri" else "Mode Before-After")
                    }
                }

                if (showBeforeAfterMode) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "Perbandingan Sektor Proyek (Galian):", style = MaterialTheme.typography.bodySmall, color = SlateGrey)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Card(modifier = Modifier.weight(1f).height(120.dp), colors = CardDefaults.cardColors(containerColor = SlateCarbon)) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawRect(color = Color.DarkGray)
                                    // Simulated high contours represents Before
                                    drawCircle(color = Color.Yellow.copy(0.2f), radius = 100f, center = Offset(size.width/2, size.height/2))
                                }
                                Text("BEFORE (Tebing A)", style = MaterialTheme.typography.bodySmall, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                        Card(modifier = Modifier.weight(1f).height(120.dp), colors = CardDefaults.cardColors(containerColor = SlateCarbon)) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawRect(color = Color.DarkGray)
                                    // Flattened area represents After excavation
                                    drawLine(color = Color.Green, start = Offset(10f, size.height - 20f), end = Offset(size.width - 10f, size.height - 20f))
                                }
                                Text("AFTER (Galian Rata)", style = MaterialTheme.typography.bodySmall, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyColumn(modifier = Modifier.height(150.dp)) {
                        items(photos) { p ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .background(MaterialTheme.colorScheme.background)
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = p.title, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                    Text(text = "LAT: ${p.latitude} LNG: ${p.longitude} Elev: ${p.elevation}m", style = MaterialTheme.typography.labelSmall, color = SlateGrey)
                                }
                                Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Ready", tint = SafetyGreen)
                            }
                        }
                    }
                }
            }
        }
    }
}


// ==========================================
// 7. DRONE MAPPING SCREEN
// ==========================================
@Composable
fun DroneMappingScreen(selectedProject: Project) {
    var droneMethod by remember { mutableStateOf("ORTHOPHOTO") } // ORTHOPHOTO, DEM, POINTCLOUD

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateBlack)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SlateCarbon)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "DRONE RTK MAPPING INTERACTION",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = IndustrialYellow
                )
                Text(
                    text = "Import Orthomosaic, Digital Elevation Model (DEM), dan Point Cloud dari DJI RTK",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateLight
                )
            }
        }

        // Mode Toggles
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SlateCarbon)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                FilterChip(selected = droneMethod == "ORTHOPHOTO", onClick = { droneMethod = "ORTHOPHOTO" }, label = { Text("Orthomosaic") })
                FilterChip(selected = droneMethod == "DEM", onClick = { droneMethod = "DEM" }, label = { Text("DEM Drone") })
                FilterChip(selected = droneMethod == "POINTCLOUD", onClick = { droneMethod = "POINTCLOUD" }, label = { Text("Point Cloud") })
            }
        }

        // Vector Graphic Drone Visual
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.Black)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(text = "Preview Data Drone Model", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .background(Color(0xFF0F1115)),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        
                        when (droneMethod) {
                            "ORTHOPHOTO" -> {
                                // Draw pixelated overlay representing photogrammetry maps
                                for (x in 2..8) {
                                    for (y in 2..6) {
                                        val color = if ((x + y) % 3 == 0) Color(0xFF3F5520) else Color(0xFF283A14)
                                        drawRect(color = color, topLeft = Offset(x * w/10f, y * h/8f), size = Size(w/11f, h/9f))
                                    }
                                }
                            }
                            "DEM" -> {
                                // Elevation colors spectrum
                                for (i in 0..100 step 10) {
                                    val r = h * 0.4f + (i * 0.8f)
                                    val color = Brush.sweepGradient(colors = listOf(Color.Blue, Color.Cyan, Color.Yellow, Color.Red))
                                    drawCircle(brush = color, radius = r, style = Stroke(2.dp.toPx()))
                                }
                            }
                            "POINTCLOUD" -> {
                                // Random point cluster representing LAS/LAZ drone files
                                for (p in 1..250) {
                                    val rndX = (153 + (p * 51) % 521).toFloat() % w
                                    val rndY = (242 + (p * 79) % 321).toFloat() % h
                                    val color = if (p % 2 == 0) Color.Green else Color.Cyan
                                    drawCircle(color = color, radius = 2f, center = Offset(rndX, rndY))
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                            .background(Color.Black.copy(0.7f))
                    ) {
                        Text(text = "Drone: DJI Phantom 4 RTK", style = MaterialTheme.typography.labelSmall, color = Color.White)
                        Text(text = "Ketelitian Posisi: < 3.2 cm", style = MaterialTheme.typography.labelSmall, color = Color.Green)
                    }
                }
            }
        }

        // Drone Mapping stats card integration
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SlateCarbon)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Analisa Volume Kubatur Drone", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Luas Coverage Area:", style = MaterialTheme.typography.bodySmall, color = SlateLight)
                    Text(text = "48,000 m²", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Estimasi Galian dari Drone:", style = MaterialTheme.typography.bodySmall, color = SlateLight)
                    Text(text = "14,300 m³ (TIN Method)", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = IndustrialYellow)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = { /* Import Drone */ },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Default.CloudDownload, contentDescription = "Import DJI")
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(text = "Import Data Drone RTK (.LAS/.TIF)")
                }
            }
        }
    }
}


// ==========================================
// 8. MONITORING ALAT BERAT SCREEN
// ==========================================
@Composable
fun EquipmentScreen(equipments: List<Equipment>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "MONITORING ALAT BERAT & BBM",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Statistik Jam Operasional, Produktivitas, dan Level BBM Real-time",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateGrey
                    )
                }
            }
        }

        items(equipments) { eq ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, if (eq.status == "Active") SafetyGreen.copy(0.3f) else Color.Transparent)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val icon = when(eq.type) {
                                EquipmentType.EXCAVATOR -> Icons.Default.Agriculture
                                EquipmentType.BULLDOZER -> Icons.Default.Handyman
                                EquipmentType.VIBRO -> Icons.Default.Hardware
                                EquipmentType.DUMP_TRUCK -> Icons.Default.LocalShipping
                            }
                            Icon(
                                imageVector = icon,
                                contentDescription = eq.type.label,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(text = eq.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text(text = eq.type.label, style = MaterialTheme.typography.labelSmall, color = SlateGrey)
                            }
                        }

                        // Status pill indicator
                        val statusColor = when(eq.status) {
                            "Active" -> SafetyGreen
                            "Maintenance" -> SafetyOrange
                            else -> SlateGrey
                        }
                        Surface(
                            color = statusColor.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = eq.status.uppercase(),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = statusColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "Lokasi Kerja: ${eq.locationLabel}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    Text(text = "GPS: Lat: ${eq.gpsLat} Lng: ${eq.gpsLng}", style = MaterialTheme.typography.labelSmall, color = SlateGrey)

                    Spacer(modifier = Modifier.height(10.dp))

                    // Progress-like visual indicators for Fuel level
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.LocalGasStation, contentDescription = "Fuel", tint = SafetyOrange, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "BBM", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(36.dp))
                        LinearProgressIndicator(
                            progress = { eq.fuelLevel / 100f },
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(CircleShape),
                            color = if (eq.fuelLevel < 20) Color.Red else SafetyGreen,
                            trackColor = SlateLight
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(text = "${eq.fuelLevel}%", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = if (eq.fuelLevel < 20) Color.Red else MaterialTheme.colorScheme.onSurface)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "Jam Kerja Terakumulasi", style = MaterialTheme.typography.labelSmall, color = SlateGrey)
                            Text(text = "${"%,.1f".format(eq.hourMeter)} Jam (HM)", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(text = "Produktivitas", style = MaterialTheme.typography.labelSmall, color = SlateGrey)
                            Text(text = "${eq.productivity} m³/jam", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}


// ==========================================
// 9. LAPORAN WORKSPACE SCREEN
// ==========================================
@Composable
fun ReportsScreen(
    reports: List<ProjectReport>,
    progressLogs: List<DailyProgress>
) {
    var reportFormatType by remember { mutableStateOf("PDF") } // PDF, EXCEL, WORD
    var triggerDownloadText by remember { mutableStateOf("") }
    var runningBuildReport by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "LAPORAN & REKAP KUBATUR",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Ekspor data progres harian, analisis slope & drone jadi format PDF/Excel resmi",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateGrey
                )
            }
        }

        // Export Actions Panel
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = "1. Konfigurasi Ekspor Dokumen", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    FilterChip(selected = reportFormatType == "PDF", onClick = { reportFormatType = "PDF" }, label = { Text("Dokumen PDF") })
                    FilterChip(selected = reportFormatType == "EXCEL", onClick = { reportFormatType = "EXCEL" }, label = { Text("Spreadsheet Excel") })
                    FilterChip(selected = reportFormatType == "WORD", onClick = { reportFormatType = "WORD" }, label = { Text("Microsoft Word") })
                }

                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        coroutineScope.launch {
                            runningBuildReport = true
                            delay(1800)
                            runningBuildReport = false
                            triggerDownloadText = "Laporan berhasil diformulasikan ke format *$reportFormatType*! Menunggu download..."
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    if (runningBuildReport) {
                        CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(24.dp))
                    } else {
                        Icon(imageVector = Icons.Default.Print, contentDescription = "Export")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Export Laporan Progres ($reportFormatType)")
                    }
                }

                if (triggerDownloadText.isNotEmpty()) {
                    Text(text = triggerDownloadText, style = MaterialTheme.typography.bodySmall, color = SafetyGreen, fontWeight = FontWeight.Bold)
                }
            }
        }

        // List generated logs
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "2. Rekap Log Harian Supervisor", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))

                progressLogs.forEach { log ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = log.title, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            Text(text = log.date, style = MaterialTheme.typography.labelSmall, color = SlateGrey)
                        }
                        Text(text = log.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(text = "Cut Achieved: ${log.volumeCutAchieved} m³", style = MaterialTheme.typography.labelSmall, color = CutColorRed, fontWeight = FontWeight.Bold)
                            Text(text = "Fill Achieved: ${log.volumeFillAchieved} m³", style = MaterialTheme.typography.labelSmall, color = FillColorBlue, fontWeight = FontWeight.Bold)
                            Text(text = "OP Count: ${log.operatorCount} operator", style = MaterialTheme.typography.labelSmall, color = SlateGrey)
                        }
                        HorizontalDivider(modifier = Modifier.padding(top = 8.dp))
                    }
                }
            }
        }
    }
}


// ==========================================
// 10. AI ASSISTANT CHATBOT SCREEN
// ==========================================
@Composable
fun ChatbotScreen(
    messages: List<ChatMessage>,
    onSendMessage: (String) -> Unit
) {
    var chatTxt by remember { mutableStateOf("") }
    var botLoading by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateBlack)
    ) {
        // Chat Header with high-tech details
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SlateCarbon),
            shape = RectangleShape
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(IndustrialYellow.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.SmartToy, contentDescription = "AI", tint = IndustrialYellow)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = "AI ASISTEN GEOMETRIS LAPANGAN", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(text = "Online | Model: gemini-3.5-flash", style = MaterialTheme.typography.labelSmall, color = Color.Green)
                }
            }
        }

        // Messages list scroll viewport
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            items(messages) { msg ->
                val align = if (msg.isUser) Alignment.End else Alignment.Start
                val bubbleColor = if (msg.isUser) MaterialTheme.colorScheme.primary else SlateCarbon
                val textColor = if (msg.isUser) Color.Black else Color.White

                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = align) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = bubbleColor),
                        shape = RoundedCornerShape(
                            topStart = 12.dp,
                            topEnd = 12.dp,
                            bottomStart = if (msg.isUser) 12.dp else 0.dp,
                            bottomEnd = if (msg.isUser) 0.dp else 12.dp
                        ),
                        modifier = Modifier.widthIn(max = 280.dp)
                    ) {
                        Text(
                            text = msg.text,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp),
                            color = textColor
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(msg.timestamp)),
                        style = MaterialTheme.typography.labelSmall,
                        color = SlateGrey,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }

            if (botLoading) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(color = IndustrialYellow, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "AI Asisten sedang menganalisa volume...", style = MaterialTheme.typography.bodySmall, color = SlateLight)
                    }
                }
            }
        }

        // Standard questions chips shortcuts
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SlateCarbon)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(selected = false, onClick = { chatTxt = "Berapa volume cut area Indramayu?" }, label = { Text("Volume Cut Indramayu") })
            FilterChip(selected = false, onClick = { chatTxt = "Tampilkan status alat berat dan BBM" }, label = { Text("Status BBM Alat") })
            FilterChip(selected = false, onClick = { chatTxt = "Bagaimana progres bendungan Subang?" }, label = { Text("Progres Subang") })
            FilterChip(selected = false, onClick = { chatTxt = "Buat laporan harian" }, label = { Text("Draft Laporan Harian") })
        }

        // Input bottom bar
        Card(
            modifier = Modifier
                .fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SlateCarbon),
            shape = RectangleShape
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .navigationBarsPadding(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = chatTxt,
                    onValueChange = { chatTxt = it },
                    placeholder = { Text("Tanyakan volume, status alat, progres tebing...", color = SlateLight) },
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = SlateMedium
                    ),
                    shape = RoundedCornerShape(24.dp),
                    maxLines = 3
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (chatTxt.isEmpty()) return@IconButton
                        val userMsg = chatTxt
                        chatTxt = ""
                        onSendMessage(userMsg)

                        coroutineScope.launch {
                            botLoading = true
                            val aiReply = GeminiChatbot.getAIResponse(userMsg)
                            botLoading = false
                            ProjectRepository.addChatMessage(aiReply, isUser = false)
                        }
                    },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                ) {
                    Icon(imageVector = Icons.Default.Send, contentDescription = "Send", tint = Color.Black)
                }
            }
        }
    }
}
