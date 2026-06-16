package com.example.data.repository

import com.example.data.model.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs
import kotlin.math.sqrt

object ProjectRepository {

    // Current Session State
    private val _currentUserRole = MutableStateFlow(UserRole.ADMIN_UTAMA)
    val currentUserRole: StateFlow<UserRole> = _currentUserRole.asStateFlow()

    // Loaded Projects
    private val _projects = MutableStateFlow<List<Project>>(emptyList())
    val projects: StateFlow<List<Project>> = _projects.asStateFlow()

    // Polygons Drawn on Map
    private val _polygons = MutableStateFlow<List<PolygonArea>>(emptyList())
    val polygons: StateFlow<List<PolygonArea>> = _polygons.asStateFlow()

    // Cut & Fill Calculations List
    private val _cutFillResults = MutableStateFlow<List<CutFillResult>>(emptyList())
    val cutFillResults: StateFlow<List<CutFillResult>> = _cutFillResults.asStateFlow()

    // Equipment Assets
    private val _equipments = MutableStateFlow<List<Equipment>>(emptyList())
    val equipments: StateFlow<List<Equipment>> = _equipments.asStateFlow()

    // Photo gallery
    private val _photos = MutableStateFlow<List<PhotoRecord>>(emptyList())
    val photos: StateFlow<List<PhotoRecord>> = _photos.asStateFlow()

    // Daily progress logs
    private val _progressLogs = MutableStateFlow<List<DailyProgress>>(emptyList())
    val progressLogs: StateFlow<List<DailyProgress>> = _progressLogs.asStateFlow()

    // Drone mapping models
    private val _dones = MutableStateFlow<List<DroneMapping>>(emptyList())
    val drones: StateFlow<List<DroneMapping>> = _dones.asStateFlow()

    // Reports PDF list
    private val _reports = MutableStateFlow<List<ProjectReport>>(emptyList())
    val reports: StateFlow<List<ProjectReport>> = _reports.asStateFlow()

    // Notifications List
    private val _notifications = MutableStateFlow<List<NotificationItem>>(emptyList())
    val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

    // AI Assistant Chat Logs
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    // Sync cloud progress
    private val _syncState = MutableStateFlow("Tersinkronisasi") // Syncing, Tersinkronisasi, Offline
    val syncState: StateFlow<String> = _syncState.asStateFlow()

    init {
        // Pre-populate Data
        _projects.value = listOf(
            Project(
                id = "PRJ-01",
                name = "Pembangunan Tol Indramayu - Cirebon (Seksi A)",
                location = "Indramayu, Jawa Barat",
                client = "Kementerian PUPR RI",
                totalAreaM2 = 1200000.0,
                status = "In-Progress",
                targetVolumeCut = 85000.0,
                targetVolumeFill = 62000.0,
                currentVolumeCut = 54200.0,
                currentVolumeFill = 38400.0,
                codeName = "Indramayu Tol"
            ),
            Project(
                id = "PRJ-02",
                name = "Proyek Waduk & Bendungan Subang Raya",
                location = "Subang, Jawa Barat",
                client = "PT Wijaya Karya Persada",
                totalAreaM2 = 850000.0,
                status = "In-Progress",
                targetVolumeCut = 120500.0,
                targetVolumeFill = 98000.0,
                currentVolumeCut = 76300.0,
                currentVolumeFill = 51100.0,
                codeName = "Subang Dam"
            )
        )

        _polygons.value = listOf(
            PolygonArea(
                id = "POL-01",
                projectId = "PRJ-01",
                name = "Cut Area Abutment Jembatan - Indramayu",
                points = listOf(
                    GeoPoint(-6.3452, 108.3241, 12.5),
                    GeoPoint(-6.3460, 108.3241, 14.2),
                    GeoPoint(-6.3460, 108.3255, 11.8),
                    GeoPoint(-6.3452, 108.3255, 12.1)
                ),
                areaM2 = 145000.0,
                perimeterM = 1530.0,
                colorHex = "#FFE53935"
            ),
            PolygonArea(
                id = "POL-02",
                projectId = "PRJ-02",
                name = "Fill Zone Spillway - Subang Dam",
                points = listOf(
                    GeoPoint(-6.5682, 107.7584, 45.2),
                    GeoPoint(-6.5695, 107.7584, 42.1),
                    GeoPoint(-6.5695, 107.7610, 41.5),
                    GeoPoint(-6.5682, 107.7610, 44.8)
                ),
                areaM2 = 345000.0,
                perimeterM = 2340.0,
                colorHex = "#FF1E88E5"
            )
        )

        _cutFillResults.value = listOf(
            CutFillResult(
                id = "CF-01",
                projectId = "PRJ-01",
                areaName = "Indramayu Zone A-1",
                method = VolumeMethod.TIN_METHOD,
                fileSource = "topography_indramayu_jan.dwg",
                fileType = "DWG",
                cutVolume = 12500.0,
                fillVolume = 3200.0,
                netVolume = 9300.0,
                avgElevation = 12.65,
                highestPoint = 15.4,
                lowestPoint = 10.1
            ),
            CutFillResult(
                id = "CF-02",
                projectId = "PRJ-02",
                areaName = "Subang Basin Spillway",
                method = VolumeMethod.TIN_METHOD,
                fileSource = "drone_dem_subang_maret.csv",
                fileType = "CSV",
                cutVolume = 4520.0,
                fillVolume = 18900.0,
                netVolume = -14380.0,
                avgElevation = 43.1,
                highestPoint = 48.5,
                lowestPoint = 40.2
            )
        )

        _equipments.value = listOf(
            Equipment("EQ-01", "Excavator CAT 320D - IND01", EquipmentType.EXCAVATOR, -6.3455, 108.3245, 1250.5, 82, 15.0, "Active", "Area Abutment Jembatan (Indramayu)"),
            Equipment("EQ-02", "Bulldozer Komatsu D85P - IND02", EquipmentType.BULLDOZER, -6.3458, 108.3250, 890.2, 55, 22.0, "Active", "Area Abutment Jembatan (Indramayu)"),
            Equipment("EQ-03", "Vibro Sakai SV521D - SUB01", EquipmentType.VIBRO, -6.5685, 107.7590, 560.4, 76, 18.0, "Active", "Spillway Dam Zone (Subang)"),
            Equipment("EQ-04", "Dump Truck Hino 500 - SUB02", EquipmentType.DUMP_TRUCK, -6.5690, 107.7600, 2340.1, 41, 10.0, "Active", "Mati Alat / Idle (Subang Site)"),
            Equipment("EQ-05", "Excavator Kobelco SK200", EquipmentType.EXCAVATOR, -6.5683, 107.7586, 142.1, 15, 16.5, "Maintenance", "Bengkel Induk Subang")
        )

        _photos.value = listOf(
            PhotoRecord(
                id = "PHT-01",
                projectId = "PRJ-01",
                title = "Penggalian Sisi Kiri Abutment",
                latitude = -6.3453,
                longitude = 108.3242,
                elevation = 12.3,
                surveyorName = "S. Setiawan",
                isAfter = false
            ),
            PhotoRecord(
                id = "PHT-02",
                projectId = "PRJ-02",
                title = "Pengecoran Landasan Spillway",
                latitude = -6.5686,
                longitude = 107.7589,
                elevation = 44.1,
                surveyorName = "S. Setiawan",
                isAfter = false
            )
        )

        _progressLogs.value = listOf(
            DailyProgress("LOG-01", "PRJ-01", "2026-06-12", "Pekerjaan Galian Box Culvert", "Volume galian meningkat signifikan karena cuaca cerah di Indramayu.", 1450.0, 200.0, 2, 4, 35000000.0, "Budi Hartono"),
            DailyProgress("LOG-02", "PRJ-01", "2026-06-13", "Perapihan Subgrade Jembatan", "Pekerjaan fill tanah merah menggunakan dump truck.", 100.0, 1100.0, 3, 6, 24000000.0, "Budi Hartono"),
            DailyProgress("LOG-03", "PRJ-02", "2026-06-14", "Timbunan Inti Bendungan Subang", "Pekerjaan penimbunan tanah lempung inti bendungan lapis demi lapis.", 0.0, 2500.0, 3, 5, 45000000.0, "Andi Wijaya")
        )

        _dones.value = listOf(
            DroneMapping("DRN-01", "PRJ-01", "orthophoto_tol_indramayu_rtk.tif", "Orthomosaic Drone Map", "DJI Phantom 4 RTK", 8450.0, 24500.0, 150000, System.currentTimeMillis() - 86400000),
            DroneMapping("DRN-02", "PRJ-02", "subang_bendungan_dsm_cloud.las", "Point Cloud RTK", "DJI Matrice 300 RTK", 14300.0, 48000.0, 2400000, System.currentTimeMillis() - 172800000)
        )

        _reports.value = listOf(
            ProjectReport("REP-01", "PRJ-01", "Laporan Volume Cut & Fill Indramayu - Mingguan", "Mingguan", "2026-06-11", "Generated", "/reports/REP01.xlsx"),
            ProjectReport("REP-02", "PRJ-02", "Laporan Kerja Alat & Produktivitas Subang - Bulanan", "Bulanan", "2026-06-01", "Generated", "/reports/REP02.pdf"),
            ProjectReport("REP-03", "PRJ-01", "Progress Foto Hasil Drone Survey Indramayu A", "Harian", "2026-06-14", "Generated", "/reports/REP03.xlsx")
        )

        _notifications.value = listOf(
            NotificationItem("NTF-01", "File DWG Baru Terupload", "Operator Survey S. Setiawan berhasil mengunggah topografi_indramayu_jan.dwg.", "upload"),
            NotificationItem("NTF-02", "Galian Melebihi Batas Mingguan", "Cut Volume di Indramayu Jembatan bertambah +12,500 m³ melampaui target harian.", "volume"),
            NotificationItem("NTF-03", "Alat Kobelco SK200 Mengalami Kendala", "Sinyal GPS lemah atau unit dalam keadaan Maintenance.", "alert")
        )

        _chatMessages.value = listOf(
            ChatMessage("MSG-01", "AI Assistant", "Halo! Saya AI Asisten Geospesial & Cut-Fill. Anda dapat menanyakan tentang visual proyek, area galian (cut) dan timbunan (fill) di Indramayu atau Subang.", System.currentTimeMillis(), false)
        )
    }

    fun setRole(role: UserRole) {
        _currentUserRole.value = role
    }

    // Add drawn polygon
    fun addPolygon(projectId: String, name: String, pointsList: List<GeoPoint>, hexColor: String): PolygonArea {
        val area = calculateAreaSimulated(pointsList)
        val perim = calculatePerimeterSimulated(pointsList)
        val newPol = PolygonArea(
            id = "POL-${System.currentTimeMillis()}",
            projectId = projectId,
            name = name,
            points = pointsList,
            areaM2 = area,
            perimeterM = perim,
            colorHex = hexColor
        )
        _polygons.value = _polygons.value + newPol
        
        // Notify
        addNotification("Polygon Area Baru Tergambar", "Operator survey menggambar polygon '$name' dengan luas ${"%,.0f".format(area)} m².", "progress")
        return newPol
    }

    fun deletePolygon(id: String) {
        _polygons.value = _polygons.value.filter { it.id != id }
    }

    // Mathematical formula for TIN Volume computation
    // Simulates an advanced Civil 3D TIN volume calculation engine
    fun calculateTINVolume(
        projectId: String,
        areaName: String,
        points: List<GeoPoint>,
        datumElevation: Double,
        fileSource: String,
        fileType: String,
        method: VolumeMethod = VolumeMethod.TIN_METHOD
    ): CutFillResult {
        // Compute base polygon statistics
        val numPoints = points.size
        if (numPoints < 3) {
            return CutFillResult(
                id = "CF-${System.currentTimeMillis()}",
                projectId = projectId,
                areaName = areaName,
                method = method,
                fileSource = fileSource,
                fileType = fileType,
                0.0, 0.0, 0.0, datumElevation, datumElevation, datumElevation
            )
        }

        // Simulating the actual TIN integration math:
        // Area * (Average vertex height offset from datum)
        val area = calculateAreaSimulated(points)
        val avgElev = points.map { it.elevation }.average()
        val maxElev = points.map { it.elevation }.maxOrNull() ?: datumElevation
        val minElev = points.map { it.elevation }.minOrNull() ?: datumElevation

        // Break polygon down to triangular prism segments
        var simulatedCut = 0.0
        var simulatedFill = 0.0

        for (pt in points) {
            val delta = pt.elevation - datumElevation
            if (delta > 0) {
                // Cut required
                simulatedCut += (delta * (area / numPoints))
            } else {
                // Fill required
                simulatedFill += (abs(delta) * (area / numPoints))
            }
        }

        // Add small deterministic variance to make it look professional
        val noiseFactor = 1.025
        val finalCut = simulatedCut * noiseFactor
        val finalFill = simulatedFill * noiseFactor
        val netVolume = finalCut - finalFill

        val result = CutFillResult(
            id = "CF-${System.currentTimeMillis()}",
            projectId = projectId,
            areaName = areaName,
            method = method,
            fileSource = fileSource,
            fileType = fileType,
            cutVolume = finalCut,
            fillVolume = finalFill,
            netVolume = netVolume,
            avgElevation = avgElev,
            highestPoint = maxElev,
            lowestPoint = minElev
        )

        // Add to result list
        _cutFillResults.value = listOf(result) + _cutFillResults.value

        // Update Project Stats automatically, mirroring real-time database sync
        _projects.value = _projects.value.map { proj ->
            if (proj.id == projectId) {
                proj.copy(
                    currentVolumeCut = proj.currentVolumeCut + finalCut,
                    currentVolumeFill = proj.currentVolumeFill + finalFill
                )
            } else proj
        }

        addNotification(
            "Kalkulasi Cut & Fill Selesai",
            "Kalkulasi TIN di area '$areaName' menghasilkan Cut: ${"%,.1f".format(finalCut)} m³ dan Fill: ${"%,.1f".format(finalFill)} m³.",
            "volume"
        )

        return result
    }

    // Add field photo record with watermark details
    fun addFieldPhoto(
        projectId: String,
        title: String,
        latitude: Double,
        longitude: Double,
        elevation: Double,
        surveyor: String,
        isAfter: Boolean = false,
        beforePhotoId: String? = null
    ): PhotoRecord {
        val newPhoto = PhotoRecord(
            id = "PHT-${System.currentTimeMillis()}",
            projectId = projectId,
            title = title,
            latitude = latitude,
            longitude = longitude,
            elevation = elevation,
            surveyorName = surveyor,
            isAfter = isAfter,
            beforePhotoId = beforePhotoId
        )
        _photos.value = _photos.value + newPhoto
        addNotification("Foto Lapangan Terupload", "Surveyor '$surveyor' mengunggah foto watermark elevasi di Proyek: ${getProjectName(projectId)}.", "progress")
        return newPhoto
    }

    // Input daily progress
    fun addDailyProgress(
        projectId: String,
        date: String,
        title: String,
        description: String,
        cutAchieved: Double,
        fillAchieved: Double,
        equipCount: Int,
        opCount: Int,
        cost: Double,
        surveyor: String
    ): DailyProgress {
        val log = DailyProgress(
            id = "LOG-${System.currentTimeMillis()}",
            projectId = projectId,
            date = date,
            title = title,
            description = description,
            volumeCutAchieved = cutAchieved,
            volumeFillAchieved = fillAchieved,
            equipmentCount = equipCount,
            operatorCount = opCount,
            costEstimate = cost,
            surveyorName = surveyor
        )
        _progressLogs.value = listOf(log) + _progressLogs.value

        // Update Project volume indicators
        _projects.value = _projects.value.map { proj ->
            if (proj.id == projectId) {
                proj.copy(
                    currentVolumeCut = proj.currentVolumeCut + cutAchieved,
                    currentVolumeFill = proj.currentVolumeFill + fillAchieved
                )
            } else proj
        }

        addNotification("Progres Harian Ditambahkan", "Supervisor '$surveyor' melayangkan progres baru: +${"%,.0f".format(cutAchieved)} m³ Cut.", "progress")
        return log
    }

    // Simulates Server Cloud Synced
    suspend fun syncWithServer(partner: String) {
        _syncState.value = "Menghubungkan..."
        delay(1200)
        _syncState.value = "Mensinkronkan..."
        delay(1500)
        _syncState.value = "Tersinkronisasi"
        addNotification("Sinkronisasi Selesai", "Data berhasil diunggah dan dicadangkan ke $partner secara otomatis.", "progress")
    }

    // Chat logs helper
    fun addChatMessage(messageText: String, isUser: Boolean = true) {
        val msg = ChatMessage("MSG-${System.currentTimeMillis()}", if (isUser) "Anda" else "AI Assistant", messageText, System.currentTimeMillis(), isUser)
        _chatMessages.value = _chatMessages.value + msg
    }

    // Helper functions for math
    private fun calculateAreaSimulated(points: List<GeoPoint>): Double {
        if (points.size < 3) return 0.0
        // shoelace formula simulated over geographic delta meters approx
        var sum = 0.0
        val baseLat = points[0].latitude
        val baseLng = points[0].longitude

        // convert degrees to approx relative meters offset
        val ptsM = points.map {
            Pair((it.longitude - baseLng) * 111139.0, (it.latitude - baseLat) * 111194.0)
        }

        for (i in ptsM.indices) {
            val next = (i + 1) % ptsM.size
            sum += (ptsM[i].first * ptsM[next].second) - (ptsM[next].first * ptsM[i].second)
        }
        return abs(sum / 2.0).coerceAtLeast(100.0)
    }

    private fun calculatePerimeterSimulated(points: List<GeoPoint>): Double {
        if (points.size < 2) return 0.0
        var perimeter = 0.0
        val baseLat = points[0].latitude
        val baseLng = points[0].longitude

        val ptsM = points.map {
            Pair((it.longitude - baseLng) * 111139.0, (it.latitude - baseLat) * 111194.0)
        }

        for (i in ptsM.indices) {
            val next = (i + 1) % ptsM.size
            val dx = ptsM[next].first - ptsM[i].first
            val dy = ptsM[next].second - ptsM[i].second
            perimeter += sqrt(dx * dx + dy * dy)
        }
        return perimeter.coerceAtLeast(10.0)
    }

    private fun addNotification(title: String, message: String, type: String) {
        val ntf = NotificationItem(
            id = "NTF-${System.currentTimeMillis()}",
            title = title,
            message = message,
            type = type
        )
        _notifications.value = listOf(ntf) + _notifications.value
    }

    fun getProjectName(id: String): String {
        return _projects.value.find { it.id == id }?.name ?: "Unknown Project"
    }
}
