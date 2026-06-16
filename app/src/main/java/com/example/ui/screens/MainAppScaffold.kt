package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.*
import com.example.data.repository.ProjectRepository
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScaffold() {
    // Collect Reactive state streams from Repository
    val projects by ProjectRepository.projects.collectAsStateWithLifecycle()
    val polygons by ProjectRepository.polygons.collectAsStateWithLifecycle()
    val cutFillResults by ProjectRepository.cutFillResults.collectAsStateWithLifecycle()
    val equipments by ProjectRepository.equipments.collectAsStateWithLifecycle()
    val photos by ProjectRepository.photos.collectAsStateWithLifecycle()
    val progressLogs by ProjectRepository.progressLogs.collectAsStateWithLifecycle()
    val reports by ProjectRepository.reports.collectAsStateWithLifecycle()
    val chatMessages by ProjectRepository.chatMessages.collectAsStateWithLifecycle()
    val currentUserRole by ProjectRepository.currentUserRole.collectAsStateWithLifecycle()
    val syncState by ProjectRepository.syncState.collectAsStateWithLifecycle()

    var selectedProjectIndex by remember { mutableIntStateOf(0) }
    val activeProject = projects.getOrNull(selectedProjectIndex) ?: projects.first()

    // Scaffolding Navigation Indexes
    // Menu requested: Dashboard, Peta GIS, Cut & Fill, Progress, Foto Lapangan, Monitoring Alat, Laporan, AI Assistant, Profil
    val menuItems = listOf(
        NavigationMenuItem("Dashboard", Icons.Default.Dashboard, Icons.Outlined.Dashboard),
        NavigationMenuItem("Peta GIS", Icons.Default.Map, Icons.Outlined.Map),
        NavigationMenuItem("Cut & Fill", Icons.Default.Calculate, Icons.Outlined.Calculate),
        NavigationMenuItem("Progress (AI)", Icons.Default.Analytics, Icons.Outlined.Analytics),
        NavigationMenuItem("Foto Lapangan", Icons.Default.PhotoCamera, Icons.Outlined.PhotoCamera),
        NavigationMenuItem("Monitoring Alat", Icons.Default.Agriculture, Icons.Outlined.Agriculture),
        NavigationMenuItem("Laporan", Icons.Default.Assessment, Icons.Outlined.Assessment),
        NavigationMenuItem("AI Assistant", Icons.Default.SmartToy, Icons.Outlined.SmartToy),
        NavigationMenuItem("Profil", Icons.Default.Person, Icons.Outlined.Person)
    )

    var currentMenuIndex by remember { mutableIntStateOf(0) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    // Backup cloud dialog
    var showSyncDialog by remember { mutableStateOf(false) }
    var syncPartnerSelected by remember { mutableStateOf("Google Drive") }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.width(300.dp),
                drawerContainerColor = MaterialTheme.colorScheme.surface
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primary)
                        .padding(24.dp)
                ) {
                    Column {
                        Text(
                            text = "CF INFRA",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary,
                            letterSpacing = 2.sp
                        )
                        Text(
                            text = "INFRA NUSANTARA PERSADA",
                            style = MaterialTheme.typography.titleSmall,
                            letterSpacing = 1.sp,
                            color = MaterialTheme.colorScheme.onPrimary.copy(0.7f)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "ROLE: ${currentUserRole.label.uppercase()}",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                // Side Navigation drawer list
                menuItems.forEachIndexed { index, item ->
                    NavigationDrawerItem(
                        icon = { Icon(imageVector = if (currentMenuIndex == index) item.selectedIcon else item.unselectedIcon, contentDescription = item.label) },
                        label = { Text(text = item.label) },
                        selected = currentMenuIndex == index,
                        onClick = {
                            currentMenuIndex = index
                            coroutineScope.launch { drawerState.close() }
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))
                HorizontalDivider()
                // Synchronize widget
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showSyncDialog = true }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.CloudSync, contentDescription = "Sync", tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = "Backup & Cloud Sync", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        Text(text = "Status: $syncState", style = MaterialTheme.typography.labelSmall, color = SlateGrey)
                    }
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            // Project dropdown selector (Switches Indramayu & Subang)
                            var projectDropdownExpanded by remember { mutableStateOf(false) }
                            Row(
                                modifier = Modifier.clickable { projectDropdownExpanded = true },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = activeProject.codeName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Switch", tint = MaterialTheme.colorScheme.primary)
                            }
                            DropdownMenu(expanded = projectDropdownExpanded, onDismissRequest = { projectDropdownExpanded = false }) {
                                projects.forEachIndexed { index, prj ->
                                    DropdownMenuItem(
                                        text = { Text(prj.name, style = MaterialTheme.typography.bodySmall) },
                                        onClick = {
                                            selectedProjectIndex = index
                                            projectDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                            Text(text = menuItems[currentMenuIndex].label, style = MaterialTheme.typography.labelSmall, color = SlateGrey)
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { coroutineScope.launch { drawerState.open() } }) {
                            Icon(imageVector = Icons.Default.Menu, contentDescription = "Menu Drawer", tint = MaterialTheme.colorScheme.onSurface)
                        }
                    },
                    actions = {
                        // Cloud sync quick status action button
                        IconButton(onClick = { showSyncDialog = true }) {
                            Icon(
                                imageVector = if (syncState == "Tersinkronisasi") Icons.Default.CloudDone else Icons.Default.CloudSync,
                                contentDescription = "Sync Indicator",
                                tint = if (syncState == "Tersinkronisasi") SafetyGreen else MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            },
            bottomBar = {
                // Bottom bar maps the top 5 primary tabs for convenience
                val bottomBarTabs = listOf(0, 1, 2, 7, 8) // Dashboard, GIS Map, Calc, AI Chat, Profile
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp
                ) {
                    bottomBarTabs.forEach { idx ->
                        val item = menuItems[idx]
                        NavigationBarItem(
                            icon = { Icon(imageVector = if (currentMenuIndex == idx) item.selectedIcon else item.unselectedIcon, contentDescription = item.label) },
                            label = { Text(text = item.label, fontSize = 10.sp) },
                            selected = currentMenuIndex == idx,
                            onClick = { currentMenuIndex = idx }
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Role Privilege Notice bar to secure and guide users
                RolePermissionWarningNotice(role = currentUserRole, activeMenuIndex = currentMenuIndex)

                // Sub views router switcher based on index
                val subPadding = Modifier.padding(top = if (needsRoleNotice(currentUserRole, currentMenuIndex)) 40.dp else 0.dp)
                Box(modifier = subPadding) {
                    when (currentMenuIndex) {
                        0 -> DashboardScreen(
                            projects = projects,
                            equipments = equipments,
                            onNavigateToMenu = { currentMenuIndex = it }
                        )
                        1 -> MapScreen(
                            polygons = polygons,
                            selectedProject = activeProject,
                            onAddPolygon = { name, pts, color ->
                                ProjectRepository.addPolygon(activeProject.id, name, pts, color)
                            },
                            onDeletePolygon = { ProjectRepository.deletePolygon(it) }
                        )
                        2 -> CutFillCalculatorScreen(
                            selectedProject = activeProject,
                            onCalculate = { area, pts, datum, file, type ->
                                ProjectRepository.calculateTINVolume(activeProject.id, area, pts, datum, file, type)
                            }
                        )
                        3 -> TerrainAnalysisScreen(selectedProject = activeProject)
                        4 -> CameraScreen(
                            photos = photos.filter { it.projectId == activeProject.id },
                            selectedProject = activeProject,
                            onTakePhoto = { title, lat, lng, elev, surveyor ->
                                ProjectRepository.addFieldPhoto(activeProject.id, title, lat, lng, elev, surveyor)
                            }
                        )
                        5 -> EquipmentScreen(equipments = equipments)
                        6 -> ReportsScreen(
                            reports = reports.filter { it.projectId == activeProject.id },
                            progressLogs = progressLogs.filter { it.projectId == activeProject.id }
                        )
                        7 -> ChatbotScreen(
                            messages = chatMessages,
                            onSendMessage = { txt ->
                                ProjectRepository.addChatMessage(txt, isUser = true)
                            }
                        )
                        8 -> ProfileScreen(
                            currentRole = currentUserRole,
                            onRoleChange = { ProjectRepository.setRole(it) }
                        )
                    }
                }
            }
        }
    }

    // Modal sync backup dialog
    if (showSyncDialog) {
        AlertDialog(
            onDismissRequest = { showSyncDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.CloudSync, contentDescription = "", tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Auto Backup & Cloud Sync")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Cadangkan data survey, koordinat galian, dan foto dari Indramayu / Subang langsung ke cloud storage.")
                    Text("Pilih Server Target Sinkronisasi:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = syncPartnerSelected == "Google Drive",
                            onClick = { syncPartnerSelected = "Google Drive" },
                            label = { Text("Google Drive") }
                        )
                        FilterChip(
                            selected = syncPartnerSelected == "OneDrive",
                            onClick = { syncPartnerSelected = "OneDrive" },
                            label = { Text("Microsoft OneDrive") }
                        )
                        FilterChip(
                            selected = syncPartnerSelected == "Internal Server",
                            onClick = { syncPartnerSelected = "Internal Server" },
                            label = { Text("Server Internal") }
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Sinkronisasi offline didukung secara otomatis saat mendeteksi koneksi seluler.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateGrey
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSyncDialog = false
                        coroutineScope.launch {
                            ProjectRepository.syncWithServer(syncPartnerSelected)
                        }
                    }
                ) {
                    Text("Cadangkan Sekarang")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSyncDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

// User Profile Screen implementation for completeness and role settings.
@Composable
fun ProfileScreen(
    currentRole: UserRole,
    onRoleChange: (UserRole) -> Unit
) {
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
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(MaterialTheme.colorScheme.primary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.Person, contentDescription = "", modifier = Modifier.size(36.dp), tint = Color.Black)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = "Setyo Setiawan, S.T.", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(text = "Surveyor & GIS Architect Utama", style = MaterialTheme.typography.bodyMedium, color = SlateGrey)
                Text(text = "NIP: 202615093744", style = MaterialTheme.typography.labelSmall, color = SlateGrey)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text = "Peralihan Hak Akses (Role Switcher)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text(text = "Simulasikan modul kerja sesuai jabatan user di bawah ini:", style = MaterialTheme.typography.bodySmall, color = SlateGrey)

                UserRole.values().forEach { role ->
                    val isSelected = currentRole == role
                    Surface(
                        color = if (isSelected) MaterialTheme.colorScheme.primary.copy(0.15f) else SlateMedium.copy(0.3f),
                        border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onRoleChange(role) }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = isSelected, onClick = { onRoleChange(role) })
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(text = role.label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                                Text(text = role.description, style = MaterialTheme.typography.labelSmall, color = SlateGrey)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RolePermissionWarningNotice(role: UserRole, activeMenuIndex: Int) {
    if (needsRoleNotice(role, activeMenuIndex)) {
        val message = when(role) {
            UserRole.SUPERVISOR -> "Supervisor Mode: Penggambaran polygon koordinat dibatasi untuk Operator."
            UserRole.OPERATOR_SURVEY -> "Operator Mode: Menu Laporan & monitoring biaya dikunci oleh Direksi."
            UserRole.DIREKSI -> "Direksi Mode: Input progres harian dikunci (View Only)."
            else -> ""
        }

        if (message.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(35.dp)
                    .background(Color(0xFFFFF3CD)) // Warning yellowish bar
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Warning, contentDescription = "", tint = Color(0xFF856404), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = message, style = MaterialTheme.typography.bodySmall, color = Color(0xFF856404), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private fun needsRoleNotice(role: UserRole, menuIndex: Int): Boolean {
    if (role == UserRole.ADMIN_UTAMA) return false
    if (role == UserRole.SUPERVISOR && menuIndex == 1) return true // GIS drawing
    if (role == UserRole.OPERATOR_SURVEY && menuIndex == 6) return true // Laporan rekap
    if (role == UserRole.DIREKSI && menuIndex == 4) return true // Camera input
    return false
}

data class NavigationMenuItem(
    val label: String,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector
)
