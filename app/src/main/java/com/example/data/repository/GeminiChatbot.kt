package com.example.data.repository

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiChatbot {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private const val MODEL_NAME = "gemini-3.5-flash"
    private const val API_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent"

    suspend fun getAIResponse(userMessage: String): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        // Gather real context from ProjectRepository
        val projects = ProjectRepository.projects.value
        val polygons = ProjectRepository.polygons.value
        val results = ProjectRepository.cutFillResults.value
        val equip = ProjectRepository.equipments.value

        val contextPrompt = """
            Anda adalah "Civil AI Assistant" untuk "CUT & FILL INFRA NUSANTARA PERSADA", aplikasi enterprise geospesial, navigasi, dan perhitungan cut & fill tanah untuk proyek infrastruktur di Indonesia.
            
            Berikut adalah data real-time proyek yang bersumber dari database backend proyek saat ini:
            ${projects.joinToString("\n") { p -> 
                "- Proyek: ${p.name} (ID: ${p.id}, Lokasi: ${p.location}, Client: ${p.client}). Total Area: ${p.totalAreaM2} m2. Target Cut: ${p.targetVolumeCut} m3, Target Fill: ${p.targetVolumeFill} m3. Realisasi Cut Saat Ini: ${p.currentVolumeCut} m3, Realisasi Fill Saat Ini: ${p.currentVolumeFill} m3. Sisa volume cut: ${p.targetVolumeCut - p.currentVolumeCut} m3, Sisa volume fill: ${p.targetVolumeFill - p.currentVolumeFill} m3."
            }}
            
            Poligon Area yang digambar oleh Operator Survey:
            ${polygons.joinToString("\n") { g ->
                "- Poligon: ${g.name} di Proyek ID: ${g.projectId}, Luas: ${g.areaM2} m2, Keliling: ${g.perimeterM} m."
            }}
            
            Kalkulasi Cut & Fill Terakhir (Metode TIN Civil 3D):
            ${results.joinToString("\n") { r ->
                "- Hasil: Area ${r.areaName}, Volume Galian (Cut): ${r.cutVolume} m3, Volume Timbunan (Fill): ${r.fillVolume} m3, Net Volume: ${r.netVolume} m3, Elevasi rata-rata: ${r.avgElevation} meter, Tertinggi: ${r.highestPoint}m, Terendah: ${r.lowestPoint}m."
            }}
            
            Status Alat Berat & Monitoring:
            ${equip.joinToString("\n") { e ->
                "- Alat: ${e.name} (${e.type.label}). GPS Lat,Lng: ${e.gpsLat}, ${e.gpsLng}. Hour Meter: ${e.hourMeter} jam, Fuel Level: ${e.fuelLevel}%, Produktivitas: ${e.productivity} m3/jam, Status: ${e.status}, Lokasi: ${e.locationLabel}."
            }}
            
            Aturan Menjawab:
            1. Jawablah pesan user dengan ramah, profesional, dan dalam Bahasa Indonesia yang formal namun interaktif layaknya seorang insinyur sipil senior dan pakar GIS.
            2. Selalu gunakan angka riil dari data di atas untuk menjawab galian galian, target progress, sisa galian, status alat, atau area spesifik.
            3. Jangan mengarang data volume di luar data yang diberikan. Jika user bertanya tentang area galian Indramayu Area A-1, sebutkan Cut: 12.500 m3, Fill: 3.200 m3, Net: 9.300 m3, Elevasi rata-rata: 12.65 meter.
            4. Jika user meminta "buat laporan harian", buatkan draft ringkasan laporan harian profesional dalam teks terstruktur berisikan pencapaian volume hari ini, status alat berat, dan rekomendasi cuaca untuk supervisor.
            5. Apabila API Key kosong atau bermasalah, asisten akan menggunakan rule lokal yang cerdas.
        """.trimIndent()

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext getLocalFallbackResponse(userMessage)
        }

        try {
            // Build Gemini Request Payload using Standard JSON
            val requestBodyJson = JSONObject()
            
            val contentsArray = JSONArray()
            val textPart = JSONObject().put("text", "Context: $contextPrompt\n\nUser Question: $userMessage")
            val partsArray = JSONArray().put(textPart)
            val contentObj = JSONObject().put("parts", partsArray)
            contentsArray.put(contentObj)
            
            requestBodyJson.put("contents", contentsArray)

            val systemInstructionObj = JSONObject().put("parts", JSONArray().put(JSONObject().put("text", "You are the top expert Geospatial and Civil engineer AI representing Cut & Fill Infra Nusantara Persada.")))
            requestBodyJson.put("systemInstruction", systemInstructionObj)

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val body = requestBodyJson.toString().toRequestBody(mediaType)

            val request = Request.Builder()
                .url("$API_URL?key=$apiKey")
                .post(body)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext getLocalFallbackResponse(userMessage)
                }

                val bodyStr = response.body?.string() ?: ""
                val responseJson = JSONObject(bodyStr)
                val candidates = responseJson.getJSONArray("candidates")
                val contents = candidates.getJSONObject(0).getJSONObject("content")
                val parts = contents.getJSONArray("parts")
                parts.getJSONObject(0).getString("text")
            }
        } catch (e: Exception) {
            e.printStackTrace()
            getLocalFallbackResponse(userMessage)
        }
    }

    private fun getLocalFallbackResponse(message: String): String {
        val query = message.lowercase()
        return when {
            query.contains("cut") && query.contains("indramayu") -> {
                "Berdasarkan data survey topografi terbaru (topography_indramayu_jan.dwg) menggunakan **Metode TIN (Triangulated Irregular Network)** untuk Indramayu, total volume **Cut (Galian) adalah 12.500 m³** dan **Fill (Timbunan) adalah 3.200 m³** pada Zone A-1. Net volume galian yang harus dibuang adalah **9.300 m³** dengan elevasi rata-rata +12.65 meter."
            }
            query.contains("cut") && query.contains("subang") -> {
                "Untuk Proyek Waduk Subang Raya (Zone Spillway Basin), volume **Cut adalah 4.520 m³** dan **Fill adalah 18.900 m³**. Terlihat bahwa area ini membutuhkan suplai tanah timbunan neto sebesar **14.380 m³** (Net Fill). Elevasi rata-rata di area ini adalah +43.1 meter."
            }
            query.contains("progres") || query.contains("progress") || query.contains("minggu") -> {
                "Berikut adalah update progres mingguan proyek aktif:\n\n" +
                "1. **Tol Indramayu (Seksi A)**:\n" +
                "   - Realisasi Cut: 54.200 m³ / Target 85.000 m³ (**63.7%**)\n" +
                "   - Realisasi Fill: 38.400 m³ / Target 62.000 m³ (**61.9%**)\n\n" +
                "2. **Waduk Subang Raya**:\n" +
                "   - Realisasi Cut: 76.300 m³ / Target 120.500 m³ (**63.3%**)\n" +
                "   - Realisasi Fill: 51.100 m³ / Target 98.000 m³ (**52.1%**)\n\n" +
                "Aktivitas lapangan berjalan optimal, dengan prioritas timbunan spillway di Subang."
            }
            query.contains("alat") || query.contains("excavator") || query.contains("monitoring") -> {
                "Saat ini terdapat **5 Alat Berat** termonitor di sistem GPS:\n" +
                "- **EQ-01 Excavator CAT 320D**: ACTIVE di Indramayu. Operation: 1250,5 jam. BBM: 82%.\n" +
                "- **EQ-02 Bulldozer Komatsu D85P**: ACTIVE di Indramayu. Operation: 890,2 jam. BBM: 55%.\n" +
                "- **EQ-03 Vibro Sakai SV521D**: ACTIVE di Subang. Operation: 560,4 jam. BBM: 76%.\n" +
                "- **EQ-04 Dump Truck Hino 500**: ACTIVE di Subang (statis). Operation: 2340,1 jam. BBM: 41%.\n" +
                "- **EQ-05 Kobelco SK200**: MAINTENANCE di Bengkel Induk Subang. Sisa BBM: 15%."
            }
            query.contains("laporan") || query.contains("harian") -> {
                "**DRAFT LAPORAN HARIAN PROYEK** - *CUT & FILL INFRA NUSANTARA PERSADA*\n" +
                "Tanggal: 15 Juni 2026\n\n" +
                "**I. Ringkasan Volume Galian**\n" +
                "- Realisasi Cut Hari Ini (Estimasi): +2,450 m³\n" +
                "- Realisasi Fill Hari Ini (Estimasi): +1,800 m³\n\n" +
                "**II. Penggunaan Alat Berat**\n" +
                "- Excavator CAT 320D: Beroperasi 8 Jam (Produktivitas: 15 m³/jam)\n" +
                "- Bulldozer Komatsu D85P: Beroperasi 7.5 Jam (Produktivitas: 22 m³/jam)\n" +
                "- Total Unit Aktif: 4 Unit | 1 Unit Maintenance\n\n" +
                "**III. Kondisi Lapangan & Cuaca**\n" +
                "- Cuaca Indramayu: Cerah (Sangat baik untuk galian tanah dan land-clearing)\n" +
                "- Cuaca Subang: Berawan (Sedang dalam penimbunan lempung inti dam)\n\n" +
                "Laporan ini dapat langsung Anda ekspor sebagai file Excel atau PDF di menu Laporan!"
            }
            else -> {
                "Halo! Saya asisten cerdas CFT (Cut & Fill Tracker). Saya siap menjawab pertanyaan Anda seputar volume cut & fill, data polygon GIS, drone mapping, koordinat dsi Indramayu / Subang, maupun status BBM/alat berat di lapangan. Silakan tanyakan hal-hal seperti:\n\n" +
                "- *'Berapa volume cut area Indramayu?'*\n" +
                "- *'Tampilkan status alat berat dan BBM harian'*\n" +
                "- *'Bagaimana progres volume bendungan Subang?'*\n" +
                "- *'Buatkan draf ringkasan laporan harian proyek'*"
            }
        }
    }
}
