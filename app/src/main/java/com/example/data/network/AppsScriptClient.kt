package com.example.data.network

import com.example.data.model.AdminDashboardResponse
import com.example.data.model.GetAdminDashboardRequest
import com.example.data.model.GetMonitorDataRequest
import com.example.data.model.MonitorDashboardResponse
import com.example.data.model.MonitorSectionDetail
import com.example.data.model.MonitorSummary
import com.example.data.model.ParkingSections
import com.example.data.model.ScanQrRequest
import com.example.data.model.ScanQrResponse
import com.example.data.model.SectionVehicleCounts
import com.example.data.model.SectionVoucherItem
import com.example.data.model.TapGateParkirRequest
import com.example.data.model.UpdateLocationRequest
import com.example.data.model.UpdateLocationResponse
import com.example.data.model.VehicleCategoryDetail
import com.example.data.model.VehicleCategoryStatsMap
import com.example.data.model.VehicleSummary
import com.example.util.Formatters
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

class AppsScriptClient {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(25, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.NONE
            }
        )
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun scanQrParkir(
        request: ScanQrRequest
    ): Result<ScanQrResponse> {
        val primary = postJson(
            url = AppsScriptEndpoints.MONITOR_WEB_APP_URL,
            payload = moshi.adapter(ScanQrRequest::class.java).toJson(request),
            parseResponse = { body ->
                moshi.adapter(ScanQrResponse::class.java).fromJson(body)
                    ?: throw IOException("Respon scan QR kosong dari server.")
            }
        )

        val primaryRes = primary.getOrNull()
        if (primaryRes != null && (primaryRes.success || !isUnknownAction(primaryRes.message))) {
            return Result.success(normalizeScanResponse(primaryRes, request))
        }

        // Coba endpoint prosesTapGateParkir di URL deployment utama
        val primaryAdminTap = postJson(
            url = AppsScriptEndpoints.MONITOR_WEB_APP_URL,
            payload = moshi.adapter(TapGateParkirRequest::class.java)
                .toJson(TapGateParkirRequest(qrToken = request.qrToken)),
            parseResponse = { body ->
                moshi.adapter(ScanQrResponse::class.java).fromJson(body)
                    ?: throw IOException("Respon tap gate kosong dari server.")
            }
        )
        val primaryAdminTapRes = primaryAdminTap.getOrNull()
        if (primaryAdminTapRes != null && (primaryAdminTapRes.success || !isUnknownAction(primaryAdminTapRes.message))) {
            return Result.success(normalizeScanResponse(primaryAdminTapRes, request))
        }

        // Fallback ke URL Admin SmartPark jika deployment utama tidak mendukung tap gate
        if (AppsScriptEndpoints.ADMIN_WEB_APP_URL != AppsScriptEndpoints.MONITOR_WEB_APP_URL) {
            val adminFallback = postJson(
                url = AppsScriptEndpoints.ADMIN_WEB_APP_URL,
                payload = moshi.adapter(TapGateParkirRequest::class.java)
                    .toJson(TapGateParkirRequest(qrToken = request.qrToken)),
                parseResponse = { body ->
                    moshi.adapter(ScanQrResponse::class.java).fromJson(body)
                        ?: throw IOException("Respon tap gate Admin kosong dari server.")
                }
            )
            if (adminFallback.isSuccess) {
                return adminFallback.map { normalizeScanResponse(it, request) }
            }
        }

        return primaryAdminTap.map { normalizeScanResponse(it, request) }
    }

    suspend fun updateLokasiPetugas(
        request: UpdateLocationRequest
    ): Result<UpdateLocationResponse> {
        val result = postJson(
            url = AppsScriptEndpoints.MONITOR_WEB_APP_URL,
            payload = moshi.adapter(UpdateLocationRequest::class.java).toJson(request),
            parseResponse = { body ->
                moshi.adapter(UpdateLocationResponse::class.java).fromJson(body)
                    ?: throw IOException("Respon pembaruan lokasi kosong dari server.")
            }
        )
        return result.map { res ->
            if (!res.success && isUnknownAction(res.message)) {
                UpdateLocationResponse(
                    success = false,
                    status = "unsupported",
                    message = "Koordinat tersimpan lokal (endpoint GPS Monitor belum terpasang di server ini)."
                )
            } else {
                res
            }
        }
    }

    suspend fun getMonitorData(
        request: GetMonitorDataRequest = GetMonitorDataRequest()
    ): Result<MonitorDashboardResponse> = coroutineScope {
        val monitorDeferred = async {
            postJson(
                url = AppsScriptEndpoints.MONITOR_WEB_APP_URL,
                payload = moshi.adapter(GetMonitorDataRequest::class.java).toJson(request),
                parseResponse = { body ->
                    moshi.adapter(MonitorDashboardResponse::class.java).fromJson(body)
                        ?: throw IOException("Respon data monitoring kosong dari server.")
                }
            )
        }

        val adminDeferred = async {
            getAdminDashboardDataFromUrl(AppsScriptEndpoints.ADMIN_WEB_APP_URL)
        }

        val monitorResult = monitorDeferred.await()
        val adminResult = adminDeferred.await()

        val monitorData = monitorResult.getOrNull()
        val adminData = adminResult.getOrNull()

        when {
            adminData != null && adminData.status == "success" &&
                monitorData != null && monitorData.status == "success" -> {
                val mergedSummary = mergeSummaries(adminData.summary, monitorData.summary)
                Result.success(
                    adminData.copy(
                        summary = mergedSummary,
                        recentTaps = monitorData.recentTaps,
                        petugasGps = monitorData.petugasGps
                    )
                )
            }
            adminData != null && adminData.status == "success" -> {
                Result.success(adminData)
            }
            monitorData != null && monitorData.status == "success" -> {
                Result.success(monitorData)
            }
            monitorData != null && isUnknownAction(monitorData.message) -> {
                val fallback = getAdminDashboardDataFromUrl(AppsScriptEndpoints.MONITOR_WEB_APP_URL)
                if (fallback.isSuccess) fallback else adminResult
            }
            adminResult.isSuccess -> adminResult
            monitorResult.isSuccess -> monitorResult
            else -> adminResult
        }
    }

    private fun mergeSummaries(
        adminSummary: MonitorSummary?,
        monitorSummary: MonitorSummary?
    ): MonitorSummary? {
        if (adminSummary == null) return monitorSummary
        if (monitorSummary == null) return adminSummary

        val monitorKendaraan = monitorSummary.kendaraan
        val adminKendaraan = adminSummary.kendaraan
        val mergedKendaraan = if (adminKendaraan != null && monitorKendaraan?.detail != null) {
            adminKendaraan.copy(
                detail = adminKendaraan.detail?.copy(
                    roda2 = adminKendaraan.detail.roda2?.copy(
                        tapCount = monitorKendaraan.detail.roda2?.tapCount
                            ?: adminKendaraan.detail.roda2.tapCount
                    ),
                    roda4Mpv = adminKendaraan.detail.roda4Mpv?.copy(
                        tapCount = monitorKendaraan.detail.roda4Mpv?.tapCount
                            ?: adminKendaraan.detail.roda4Mpv.tapCount
                    ),
                    roda4Bus = adminKendaraan.detail.roda4Bus?.copy(
                        tapCount = monitorKendaraan.detail.roda4Bus?.tapCount
                            ?: adminKendaraan.detail.roda4Bus.tapCount
                    )
                )
            )
        } else {
            adminKendaraan ?: monitorKendaraan
        }

        return adminSummary.copy(
            totalTapQrPetugas = if (monitorSummary.totalTapQrPetugas > 0) {
                monitorSummary.totalTapQrPetugas
            } else {
                adminSummary.totalTapQrPetugas
            },
            kendaraan = mergedKendaraan
        )
    }

    suspend fun getAdminDashboardData(): Result<MonitorDashboardResponse> {
        val primary = getAdminDashboardDataFromUrl(AppsScriptEndpoints.MONITOR_WEB_APP_URL)
        val primaryData = primary.getOrNull()
        if (primaryData != null && primaryData.status == "success") {
            return primary
        }
        if (AppsScriptEndpoints.ADMIN_WEB_APP_URL != AppsScriptEndpoints.MONITOR_WEB_APP_URL) {
            val adminFallback = getAdminDashboardDataFromUrl(AppsScriptEndpoints.ADMIN_WEB_APP_URL)
            if (adminFallback.isSuccess) return adminFallback
        }
        return primary
    }

    private suspend fun getAdminDashboardDataFromUrl(
        targetUrl: String
    ): Result<MonitorDashboardResponse> {
        val postResult = postJson(
            url = targetUrl,
            payload = moshi.adapter(GetAdminDashboardRequest::class.java)
                .toJson(GetAdminDashboardRequest()),
            parseResponse = { body ->
                val adminRes = moshi.adapter(AdminDashboardResponse::class.java).fromJson(body)
                    ?: throw IOException("Respon dasbor Admin kosong dari server.")
                AdminDashboardMapper.toMonitorDashboard(adminRes)
            }
        )

        if (postResult.isSuccess) {
            return postResult
        }

        // Fallback ke GET ?action=getDashboardData jika redirect POST Apps Script bermasalah
        return getJson(
            url = targetUrl,
            queryParams = mapOf("action" to "getDashboardData"),
            parseResponse = { body ->
                val adminRes = moshi.adapter(AdminDashboardResponse::class.java).fromJson(body)
                    ?: throw IOException("Respon dasbor Admin kosong dari server.")
                AdminDashboardMapper.toMonitorDashboard(adminRes)
            }
        )
    }

    private suspend fun <T> postJson(
        url: String,
        payload: String,
        parseResponse: (String) -> T
    ): Result<T> = withContext(Dispatchers.IO) {
        try {
            val httpUrl = url.trim().toHttpUrlOrNull()
                ?: return@withContext Result.failure(
                    IllegalStateException("Konfigurasi server tidak valid.")
                )

            val body = payload.toRequestBody(jsonMediaType)
            val request = Request.Builder()
                .url(httpUrl)
                .post(body)
                .header("Accept", "application/json")
                .build()

            okHttpClient.newCall(request).execute().use { response ->
                val responseBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        IOException("Server menolak permintaan (HTTP ${response.code}).")
                    )
                }
                validateJsonPayload(responseBody)
                Result.success(parseResponse(responseBody))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun <T> getJson(
        url: String,
        queryParams: Map<String, String>,
        parseResponse: (String) -> T
    ): Result<T> = withContext(Dispatchers.IO) {
        try {
            val baseUrl = url.trim().toHttpUrlOrNull()
                ?: return@withContext Result.failure(
                    IllegalStateException("Konfigurasi server tidak valid.")
                )

            val urlBuilder = baseUrl.newBuilder()
            queryParams.forEach { (k, v) -> urlBuilder.addQueryParameter(k, v) }

            val request = Request.Builder()
                .url(urlBuilder.build())
                .get()
                .header("Accept", "application/json")
                .build()

            okHttpClient.newCall(request).execute().use { response ->
                val responseBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        IOException("Server menolak permintaan (HTTP ${response.code}).")
                    )
                }
                validateJsonPayload(responseBody)
                Result.success(parseResponse(responseBody))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun validateJsonPayload(rawBody: String) {
        val trimmed = rawBody.trimStart()
        if (trimmed.startsWith("<") || trimmed.contains("<!DOCTYPE html", ignoreCase = true)) {
            throw IOException(
                "Server mengembalikan halaman non-JSON. Pastikan layanan Admin/Monitoring aktif untuk akses publik."
            )
        }
        if (trimmed.isEmpty()) {
            throw IOException("Respon server kosong.")
        }
    }

    private fun isUnknownAction(message: String?): Boolean {
        if (message.isNullOrBlank()) return false
        return message.contains("Aksi tidak dikenali", ignoreCase = true) ||
            message.contains("unknown action", ignoreCase = true)
    }

    internal fun normalizeScanResponse(raw: ScanQrResponse, request: ScanQrRequest): ScanQrResponse {
        val resolvedStatus = raw.status.ifBlank {
            when {
                raw.success -> "success"
                raw.archived == true -> "archived"
                raw.needTopup == true -> "insufficient"
                else -> "error"
            }
        }
        val resolvedId = raw.idTransaksi
            ?: request.qrToken.substringBefore('.').trim().takeIf { it.isNotEmpty() }
        val resolvedSection = raw.section
            ?: request.section
            ?: ParkingSections.inferFromToken(request.qrToken)
        val resolvedEstTap = raw.sisaEstimasiTap ?: run {
            val tarif = raw.tarifDipotong ?: 0L
            val sisa = raw.sisaSaldo
            if (tarif > 0L && sisa != null) (sisa / tarif).toInt() else null
        }
        val resolvedWaktu = raw.waktu ?: Formatters.dateTime(System.currentTimeMillis())

        return raw.copy(
            status = resolvedStatus,
            idTransaksi = resolvedId,
            section = resolvedSection,
            sisaEstimasiTap = resolvedEstTap,
            waktu = resolvedWaktu
        )
    }
}

internal object AdminDashboardMapper {

    fun toMonitorDashboard(admin: AdminDashboardResponse): MonitorDashboardResponse {
        if (admin.status != "success") {
            return MonitorDashboardResponse(
                status = admin.status,
                message = admin.message,
                isAdminSource = true
            )
        }

        val kpi = admin.kpi
        val groupedBySection = admin.transaksi.groupBy { tx ->
            tx.section.ifBlank { ParkingSections.inferFromToken(tx.id) ?: "Section_1" }
        }

        val sections = (1..5).map { secNum ->
            val secName = "Section_$secNum"
            val stat = kpi?.sectionStats?.find { it.name.equals(secName, ignoreCase = true) }
            val txList = groupedBySection[secName].orEmpty()

            val items = txList.map { tx ->
                val usedAmount = if (tx.status == "AKTIF") {
                    (tx.topupBaru + tx.rolloverLama - tx.totalSaldoAktif).coerceAtLeast(0L)
                } else {
                    0L
                }
                SectionVoucherItem(
                    id = tx.id,
                    waktu = tx.waktu,
                    kategori = tx.kategori,
                    topupBaru = tx.topupBaru,
                    rolloverLama = tx.rolloverLama,
                    sisaSaldo = tx.totalSaldoAktif,
                    terpakai = usedAmount,
                    status = tx.status,
                    nama = tx.nama,
                    plat = tx.plat,
                    maskedPlat = tx.maskedPlat.ifBlank { tx.plat },
                    estimasiTap = tx.estimasiTap,
                    sisaHariAktif = tx.sisaHariAktif
                )
            }

            val saldoTerjual = txList.sumOf { it.topupBaru }
            val saldoRollover = txList.sumOf { it.rolloverLama }
            val saldoSisa = txList.filter { it.status == "AKTIF" }.sumOf { it.totalSaldoAktif }
            val saldoTerpakai = items.sumOf { it.terpakai }
            val baseSaldo = (saldoSisa + saldoTerpakai).coerceAtLeast(saldoTerjual)
            val usagePct = if (baseSaldo > 0L) {
                ((saldoTerpakai.toDouble() / baseSaldo) * 100.0).roundToInt().coerceIn(0, 100)
            } else {
                0
            }

            val motorCount = txList.count { it.kategori.equals("Motor", ignoreCase = true) }
            val mpvCount = txList.count { it.kategori.contains("MPV", ignoreCase = true) }
            val busCount = txList.count {
                it.kategori.contains("Bus", ignoreCase = true) ||
                    it.kategori.contains("Truck", ignoreCase = true)
            }

            MonitorSectionDetail(
                sectionNumber = secNum,
                name = secName,
                akunAktif = stat?.used ?: txList.size,
                kapasitasMax = stat?.max ?: 1000,
                saldoTerjual = saldoTerjual,
                saldoRollover = saldoRollover,
                saldoTerpakai = saldoTerpakai,
                saldoSisa = saldoSisa,
                tingkatPenggunaan = usagePct,
                rincianKendaraan = SectionVehicleCounts(
                    motor = motorCount,
                    mpv = mpvCount,
                    busTruck = busCount
                ),
                items = items
            )
        }

        val totalPendapatan = kpi?.totalPendapatan ?: sections.sumOf { it.saldoTerjual }
        val saldoSisaBeredar = kpi?.totalSaldoAktifBeredar ?: sections.sumOf { it.saldoSisa }
        val saldoTerpakai = (totalPendapatan - saldoSisaBeredar).coerceAtLeast(0L)
        val usagePercent = if (totalPendapatan > 0L) {
            ((saldoTerpakai.toDouble() / totalPendapatan) * 1000.0).roundToInt() / 10.0
        } else {
            0.0
        }

        val motorStat = kpi?.kategoriStats?.get("Motor")
        val mpvStat = kpi?.kategoriStats?.get("MPV/Wagon")
        val busStat = kpi?.kategoriStats?.get("Truck/Tronton/Bus")

        val motorTrx = motorStat?.trx ?: admin.transaksi.count { it.kategori.equals("Motor", ignoreCase = true) }
        val mpvTrx = mpvStat?.trx ?: admin.transaksi.count { it.kategori.contains("MPV", ignoreCase = true) }
        val busTrx = busStat?.trx ?: admin.transaksi.count {
            it.kategori.contains("Bus", ignoreCase = true) ||
                it.kategori.contains("Truck", ignoreCase = true)
        }

        val motorUsed = sections.flatMap { it.items }
            .filter { it.kategori.equals("Motor", ignoreCase = true) }
            .sumOf { it.terpakai }
        val mpvUsed = sections.flatMap { it.items }
            .filter { it.kategori.contains("MPV", ignoreCase = true) }
            .sumOf { it.terpakai }
        val busUsed = sections.flatMap { it.items }
            .filter {
                it.kategori.contains("Bus", ignoreCase = true) ||
                    it.kategori.contains("Truck", ignoreCase = true)
            }
            .sumOf { it.terpakai }

        val motorTaps = (motorUsed / 1000L).toInt()
        val mpvTaps = (mpvUsed / 5000L).toInt()
        val busTaps = (busUsed / 5500L).toInt()

        val summary = MonitorSummary(
            totalPendapatan = totalPendapatan,
            saldoTerjual = totalPendapatan,
            saldoTerpakai = saldoTerpakai,
            saldoSisaBeredar = saldoSisaBeredar,
            tingkatPenggunaanPersen = usagePercent,
            totalTapQrPetugas = motorTaps + mpvTaps + busTaps,
            totalAkunAktif = kpi?.totalTransaksi ?: admin.transaksi.size,
            kendaraan = VehicleSummary(
                roda2 = motorTrx,
                roda4Total = mpvTrx + busTrx,
                roda4Mpv = mpvTrx,
                roda4Bus = busTrx,
                detail = VehicleCategoryStatsMap(
                    roda2 = VehicleCategoryDetail(
                        label = "Motor",
                        trx = motorTrx,
                        tapCount = motorTaps,
                        pendapatan = motorStat?.pendapatan ?: 0L,
                        saldoTerpakai = motorUsed
                    ),
                    roda4Mpv = VehicleCategoryDetail(
                        label = "MPV/Wagon",
                        trx = mpvTrx,
                        tapCount = mpvTaps,
                        pendapatan = mpvStat?.pendapatan ?: 0L,
                        saldoTerpakai = mpvUsed
                    ),
                    roda4Bus = VehicleCategoryDetail(
                        label = "Truck/Tronton/Bus",
                        trx = busTrx,
                        tapCount = busTaps,
                        pendapatan = busStat?.pendapatan ?: 0L,
                        saldoTerpakai = busUsed
                    )
                )
            )
        )

        return MonitorDashboardResponse(
            status = "success",
            summary = summary,
            sections = sections,
            recentTaps = emptyList(),
            petugasGps = emptyList(),
            archivedItems = admin.arsip,
            totalDiarsipkan = kpi?.totalDiarsipkan ?: admin.arsip.size,
            isAdminSource = true
        )
    }
}
