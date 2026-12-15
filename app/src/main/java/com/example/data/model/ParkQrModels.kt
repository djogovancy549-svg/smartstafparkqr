package com.example.data.model

import com.squareup.moshi.JsonClass

// ============================================================================
// REQUEST MODELS (Monitor Google Apps Script doPost)
// ============================================================================

object ParkingSections {
    const val ALL = "ALL"
    val SECTIONS = listOf("Section_1", "Section_2", "Section_3", "Section_4", "Section_5")

    fun sectionNumberOrNull(section: String?): Int? {
        if (section.isNullOrBlank() || section == ALL) return null
        return section.removePrefix("Section_").toIntOrNull()?.takeIf { it in 1..5 }
    }

    fun inferFromToken(qrToken: String): String? {
        val match = Regex("^PRK-S([1-5])-", RegexOption.IGNORE_CASE).find(qrToken.trim())
        val number = match?.groupValues?.getOrNull(1)?.toIntOrNull() ?: return null
        return "Section_$number"
    }

    fun displayLabel(section: String?): String {
        return if (section.isNullOrBlank() || section == ALL) "Semua / Otomatis" else section
    }
}

@JsonClass(generateAdapter = true)
data class ScanQrRequest(
    val action: String = "scanQrParkir",
    val qrToken: String,
    val idPetugas: String,
    val namaPetugas: String,
    val latitude: Double?,
    val longitude: Double?,
    val akurasi: Float?,
    val lokasiPos: String,
    val section: String? = null,
    val sectionNumber: Int? = null
)

@JsonClass(generateAdapter = true)
data class UpdateLocationRequest(
    val action: String = "updateLokasiPetugas",
    val idPetugas: String,
    val namaPetugas: String,
    val latitude: Double,
    val longitude: Double,
    val akurasi: Float,
    val lokasiPos: String,
    val status: String,
    val section: String? = null
)

@JsonClass(generateAdapter = true)
data class GetMonitorDataRequest(
    val action: String = "getMonitorData",
    val section: String? = null,
    val sectionNumber: Int? = null
)

@JsonClass(generateAdapter = true)
data class GetAdminDashboardRequest(
    val action: String = "getDashboardData",
    val pin: String = ""
)

@JsonClass(generateAdapter = true)
data class TapGateParkirRequest(
    val action: String = "prosesTapGateParkir",
    val qrToken: String
)

// ============================================================================
// RESPONSE MODELS (Monitor & Admin Google Apps Script)
// ============================================================================

@JsonClass(generateAdapter = true)
data class ScanQrResponse(
    val success: Boolean = false,
    val status: String = "",
    val logId: String? = null,
    val idTransaksi: String? = null,
    val section: String? = null,
    val kategori: String? = null,
    val tarifDipotong: Long? = null,
    val saldoSebelumnya: Long? = null,
    val sisaSaldo: Long? = null,
    val sisaEstimasiTap: Int? = null,
    val newQrToken: String? = null,
    val waktu: String? = null,
    val message: String = "",
    val needTopup: Boolean? = null,
    val archived: Boolean? = null,
    val tarif: Long? = null
)

@JsonClass(generateAdapter = true)
data class UpdateLocationResponse(
    val success: Boolean = false,
    val status: String = "error",
    val message: String = ""
)

@JsonClass(generateAdapter = true)
data class AdminDashboardResponse(
    val status: String = "error",
    val message: String? = null,
    val unlocked: Boolean = false,
    val kpi: AdminKpi? = null,
    val transaksi: List<AdminTransaksiItem> = emptyList(),
    val arsip: List<AdminArsipItem> = emptyList()
)

@JsonClass(generateAdapter = true)
data class AdminKpi(
    val totalPendapatan: Long = 0L,
    val totalTransaksi: Int = 0,
    val totalMaxKapasitas: Int = 5000,
    val totalSaldoAktifBeredar: Long = 0L,
    val totalDiarsipkan: Int = 0,
    val kategoriStats: Map<String, AdminKategoriStat> = emptyMap(),
    val sectionStats: List<AdminSectionStat> = emptyList()
)

@JsonClass(generateAdapter = true)
data class AdminKategoriStat(
    val trx: Int = 0,
    val pendapatan: Long = 0L
)

@JsonClass(generateAdapter = true)
data class AdminSectionStat(
    val name: String = "",
    val used: Int = 0,
    val max: Int = 1000,
    val percent: Int = 0
)

@JsonClass(generateAdapter = true)
data class AdminTransaksiItem(
    val section: String = "",
    val id: String = "",
    val waktu: String = "",
    val nama: String = "",
    val plat: String = "",
    val maskedPlat: String = "",
    val email: String = "",
    val alamat: String = "",
    val kategori: String = "",
    val topupBaru: Long = 0L,
    val rolloverLama: Long = 0L,
    val totalSaldoAktif: Long = 0L,
    val estimasiTap: Int = 0,
    val sisaHariAktif: Int = 30,
    val qrPayload: String = "",
    val status: String = "AKTIF"
)

@JsonClass(generateAdapter = true)
data class AdminArsipItem(
    val id: String = "",
    val nama: String = "",
    val plat: String = "",
    val maskedPlat: String = "",
    val email: String = "",
    val kategori: String = "",
    val saldoMengendap: Long = 0L,
    val tglArsip: String = "",
    val sectionAsal: String = ""
)

@JsonClass(generateAdapter = true)
data class MonitorDashboardResponse(
    val status: String = "error",
    val message: String? = null,
    val summary: MonitorSummary? = null,
    val sections: List<MonitorSectionDetail> = emptyList(),
    val recentTaps: List<RecentTapLog> = emptyList(),
    val petugasGps: List<OfficerGpsRecord> = emptyList(),
    val archivedItems: List<AdminArsipItem> = emptyList(),
    val totalDiarsipkan: Int = 0,
    val isAdminSource: Boolean = false
)

@JsonClass(generateAdapter = true)
data class MonitorSummary(
    val totalPendapatan: Long = 0L,
    val saldoTerjual: Long = 0L,
    val saldoTerpakai: Long = 0L,
    val saldoSisaBeredar: Long = 0L,
    val tingkatPenggunaanPersen: Double = 0.0,
    val totalTapQrPetugas: Int = 0,
    val totalAkunAktif: Int = 0,
    val kendaraan: VehicleSummary? = null
)

@JsonClass(generateAdapter = true)
data class VehicleSummary(
    val roda2: Int = 0,
    val roda4Total: Int = 0,
    val roda4Mpv: Int = 0,
    val roda4Bus: Int = 0,
    val detail: VehicleCategoryStatsMap? = null
)

@JsonClass(generateAdapter = true)
data class VehicleCategoryStatsMap(
    val roda2: VehicleCategoryDetail? = null,
    val roda4Mpv: VehicleCategoryDetail? = null,
    val roda4Bus: VehicleCategoryDetail? = null
)

@JsonClass(generateAdapter = true)
data class VehicleCategoryDetail(
    val label: String = "",
    val trx: Int = 0,
    val tapCount: Int = 0,
    val pendapatan: Long = 0L,
    val saldoTerpakai: Long = 0L
)

@JsonClass(generateAdapter = true)
data class MonitorSectionDetail(
    val sectionNumber: Int = 0,
    val name: String = "",
    val akunAktif: Int = 0,
    val kapasitasMax: Int = 1000,
    val saldoTerjual: Long = 0L,
    val saldoRollover: Long = 0L,
    val saldoTerpakai: Long = 0L,
    val saldoSisa: Long = 0L,
    val tingkatPenggunaan: Int = 0,
    val rincianKendaraan: SectionVehicleCounts? = null,
    val items: List<SectionVoucherItem> = emptyList()
)

@JsonClass(generateAdapter = true)
data class SectionVehicleCounts(
    val motor: Int = 0,
    val mpv: Int = 0,
    val busTruck: Int = 0
)

@JsonClass(generateAdapter = true)
data class SectionVoucherItem(
    val id: String = "",
    val waktu: String = "",
    val kategori: String = "",
    val topupBaru: Long = 0L,
    val rolloverLama: Long = 0L,
    val sisaSaldo: Long = 0L,
    val terpakai: Long = 0L,
    val status: String = "",
    val nama: String = "",
    val plat: String = "",
    val maskedPlat: String = "",
    val estimasiTap: Int = 0,
    val sisaHariAktif: Int? = null
)

@JsonClass(generateAdapter = true)
data class RecentTapLog(
    val logId: String = "",
    val waktu: String = "",
    val idTransaksi: String = "",
    val section: String = "",
    val kategori: String = "",
    val tarif: Long = 0L,
    val sisaSaldo: Long = 0L,
    val idPetugas: String = "",
    val namaPetugas: String = "",
    val lat: Double? = null,
    val lng: Double? = null,
    val lokasiPos: String = "-"
)

@JsonClass(generateAdapter = true)
data class OfficerGpsRecord(
    val idPetugas: String = "",
    val namaPetugas: String = "",
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val akurasi: Double = 0.0,
    val lokasiPos: String = "-",
    val status: String = "ONLINE",
    val lastUpdate: String = "",
    val totalScan: Int = 0
)

// ============================================================================
// LOCAL SESSION HISTORY ITEM
// ============================================================================

data class LocalSessionEvent(
    val id: String,
    val timestamp: String,
    val type: SessionEventType,
    val title: String,
    val subtitle: String,
    val isSuccess: Boolean
)

enum class SessionEventType {
    QR_SCAN,
    GPS_PING
}
