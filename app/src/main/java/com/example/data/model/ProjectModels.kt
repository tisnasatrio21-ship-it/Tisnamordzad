package com.example.data.model

enum class UserRole(val label: String, val description: String) {
    ADMIN_UTAMA("Admin Utama", "Kelola semua proyek, kelola user, monitoring seluruh Indonesia"),
    SUPERVISOR("Supervisor", "Input progres harian, upload foto lapangan, monitoring status alat"),
    OPERATOR_SURVEY("Operator Survey", "Input titik koordinat, upload file KML/DWG/CSV, kelola polygon"),
    DIREKSI("Direksi", "Dashboard monitoring direksi, statistika volume, view laporan real-time")
}

data class Project(
    val id: String,
    val name: String,
    val location: String,
    val client: String,
    val totalAreaM2: Double,
    val status: String, // Planning, In-Progress, Completed
    val targetVolumeCut: Double, // in m3
    val targetVolumeFill: Double, // in m3
    val currentVolumeCut: Double = 0.0,
    val currentVolumeFill: Double = 0.0,
    val codeName: String = "" // "IDM-01", "SBG-02", etc
)

data class GeoPoint(
    val latitude: Double,
    val longitude: Double,
    val elevation: Double = 0.0
)

data class PolygonArea(
    val id: String,
    val projectId: String,
    val name: String,
    val points: List<GeoPoint>,
    val areaM2: Double,
    val perimeterM: Double,
    val colorHex: String
)

enum class VolumeMethod(val label: String) {
    TIN_METHOD("TIN Method (Triangulated Irregular Network)"),
    GRID_METHOD("Grid Method"),
    CROSS_SECTION_METHOD("Cross Section Method")
}

data class CutFillResult(
    val id: String,
    val projectId: String,
    val areaName: String,
    val method: VolumeMethod,
    val fileSource: String,
    val fileType: String, // DWG, DXF, LandXML, CSV, etc.
    val cutVolume: Double,
    val fillVolume: Double,
    val netVolume: Double,
    val avgElevation: Double,
    val highestPoint: Double,
    val lowestPoint: Double,
    val timestamp: Long = System.currentTimeMillis()
)

enum class EquipmentType(val label: String) {
    EXCAVATOR("Excavator"),
    BULLDOZER("Bulldozer"),
    VIBRO("Vibro Roller"),
    DUMP_TRUCK("Dump Truck")
}

data class Equipment(
    val id: String,
    val name: String,
    val type: EquipmentType,
    val gpsLat: Double,
    val gpsLng: Double,
    val hourMeter: Double,
    val fuelLevel: Int, // percentage
    val productivity: Double, // m3 per hour
    val status: String, // "Active", "Idle", "Maintenance", "Offline"
    val locationLabel: String
)

data class PhotoRecord(
    val id: String,
    val projectId: String,
    val title: String,
    val imageBitmapHex: String? = null, // Custom generated visual string
    val latitude: Double,
    val longitude: Double,
    val elevation: Double,
    val timestamp: Long = System.currentTimeMillis(),
    val surveyorName: String,
    val isAfter: Boolean = false,
    val beforePhotoId: String? = null
)

data class DailyProgress(
    val id: String,
    val projectId: String,
    val date: String,
    val title: String,
    val description: String,
    val volumeCutAchieved: Double, // m3
    val volumeFillAchieved: Double, // m3
    val equipmentCount: Int,
    val operatorCount: Int,
    val costEstimate: Double, // IDR
    val surveyorName: String
)

data class DroneMapping(
    val id: String,
    val projectId: String,
    val filename: String,
    val type: String, // Orthomosaic, DEM Drone, Point Cloud
    val sourceDrone: String, // "DJI Phantom 4 RTK", "DJI Matrice 300 RTK"
    val volumeM3: Double,
    val areaM2: Double,
    val pointCount: Long = 0,
    val timestamp: Long = System.currentTimeMillis()
)

data class ProjectReport(
    val id: String,
    val projectId: String,
    val title: String,
    val type: String, // "Harian", "Mingguan", "Bulanan"
    val date: String,
    val status: String, // "Generated", "Pending Approval"
    val fileUrl: String
)

data class NotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val type: String, // "progress", "upload", "volume", "alert"
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

data class ChatMessage(
    val id: String,
    val sender: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isUser: Boolean
)
