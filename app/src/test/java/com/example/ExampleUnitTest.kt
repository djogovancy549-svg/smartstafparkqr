package com.example

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.example.data.model.AdminDashboardResponse
import com.example.data.model.GetAdminDashboardRequest
import com.example.data.model.MonitorDashboardResponse
import com.example.data.model.ParkingSections
import com.example.data.model.ScanQrRequest
import com.example.data.model.ScanQrResponse
import com.example.data.model.TapGateParkirRequest
import com.example.data.model.UpdateLocationRequest
import com.example.data.network.AdminDashboardMapper
import com.example.data.network.AppsScriptClient
import com.example.data.preferences.OfficerPreferencesRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.File
import java.nio.file.Files
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    @Test
    fun parkingSectionsHelper_infersAndParsesCorrectly() {
        assertEquals("Section_3", ParkingSections.inferFromToken("PRK-S3-20261213-8079.A1B2C3"))
        assertNull(ParkingSections.inferFromToken("INVALID-TOKEN"))
        assertEquals(4, ParkingSections.sectionNumberOrNull("Section_4"))
        assertNull(ParkingSections.sectionNumberOrNull(ParkingSections.ALL))
        assertEquals("Semua / Otomatis", ParkingSections.displayLabel(ParkingSections.ALL))
    }

    @Test
    fun scanQrRequestAndResponse_matchAppsScriptContract() {
        val req = ScanQrRequest(
            qrToken = "PRK-S1-20261213-8079.A1B2C3D4E5F67890",
            idPetugas = "PTG-01",
            namaPetugas = "Budi Petugas",
            latitude = -8.6705,
            longitude = 121.3125,
            akurasi = 8.5f,
            lokasiPos = "Gerbang Utama",
            section = "Section_1",
            sectionNumber = 1
        )
        val json = moshi.adapter(ScanQrRequest::class.java).toJson(req)
        assertTrue(json.contains("\"action\":\"scanQrParkir\""))
        assertTrue(json.contains("\"qrToken\":\"PRK-S1-20261213-8079.A1B2C3D4E5F67890\""))
        assertTrue(json.contains("\"section\":\"Section_1\""))
        assertTrue(json.contains("\"sectionNumber\":1"))

        val sampleResponse = """
            {
              "success": true,
              "status": "success",
              "logId": "TAP-20261214102030-123",
              "idTransaksi": "PRK-S1-20261213-8079",
              "section": "Section_1",
              "kategori": "MPV/Wagon",
              "tarifDipotong": 5000,
              "saldoSebelumnya": 50000,
              "sisaSaldo": 45000,
              "sisaEstimasiTap": 9,
              "newQrToken": "PRK-S1-20261213-8079.F0E1D2C3B4A59687",
              "waktu": "14/12/2026 10:20:30",
              "message": "Berhasil! Saldo terpotong Rp 5.000. Sisa saldo: Rp 45.000."
            }
        """.trimIndent()

        val parsed = moshi.adapter(ScanQrResponse::class.java).fromJson(sampleResponse)
        assertNotNull(parsed)
        assertTrue(parsed!!.success)
        assertEquals("Section_1", parsed.section)
        assertEquals(5000L, parsed.tarifDipotong)
        assertEquals(45000L, parsed.sisaSaldo)
        assertEquals(9, parsed.sisaEstimasiTap)
    }

    @Test
    fun updateLocationAndMonitorDashboard_deserializeCorrectly() {
        val locReq = UpdateLocationRequest(
            idPetugas = "PTG-02",
            namaPetugas = "Andi",
            latitude = -8.671234,
            longitude = 121.314567,
            akurasi = 12f,
            lokasiPos = "Pos Keluar",
            status = "ONLINE"
        )
        val locJson = moshi.adapter(UpdateLocationRequest::class.java).toJson(locReq)
        assertTrue(locJson.contains("\"action\":\"updateLokasiPetugas\""))

        val monitorJson = """
            {
              "status": "success",
              "summary": {
                "totalPendapatan": 150000,
                "saldoTerjual": 150000,
                "saldoTerpakai": 25000,
                "saldoSisaBeredar": 125000,
                "tingkatPenggunaanPersen": 16.7,
                "totalTapQrPetugas": 5,
                "totalAkunAktif": 3,
                "kendaraan": {
                  "roda2": 2,
                  "roda4Total": 1,
                  "roda4Mpv": 1,
                  "roda4Bus": 0
                }
              },
              "sections": [
                {
                  "sectionNumber": 1,
                  "name": "Section_1",
                  "akunAktif": 3,
                  "kapasitasMax": 1000,
                  "saldoTerjual": 150000,
                  "saldoRollover": 0,
                  "saldoTerpakai": 25000,
                  "saldoSisa": 125000,
                  "tingkatPenggunaan": 17,
                  "items": []
                }
              ],
              "recentTaps": [],
              "petugasGps": [
                {
                  "idPetugas": "PTG-02",
                  "namaPetugas": "Andi",
                  "lat": -8.671234,
                  "lng": 121.314567,
                  "akurasi": 12,
                  "lokasiPos": "Pos Keluar",
                  "status": "ONLINE",
                  "lastUpdate": "14/12/2026 10:25:00",
                  "totalScan": 5
                }
              ]
            }
        """.trimIndent()

        val monitor = moshi.adapter(MonitorDashboardResponse::class.java).fromJson(monitorJson)
        assertNotNull(monitor)
        assertEquals("success", monitor!!.status)
        assertEquals(150000L, monitor.summary?.totalPendapatan)
        assertEquals(1, monitor.sections.size)
        assertEquals(1, monitor.petugasGps.size)
        assertEquals("Pos Keluar", monitor.petugasGps.first().lokasiPos)
    }

    @Test
    fun adminDashboardData_deserializesAndMapsToMonitorDashboard() {
        val reqJson = moshi.adapter(GetAdminDashboardRequest::class.java)
            .toJson(GetAdminDashboardRequest())
        assertTrue(reqJson.contains("\"action\":\"getDashboardData\""))

        val adminJson = """
            {
              "status": "success",
              "unlocked": false,
              "kpi": {
                "totalPendapatan": 100000,
                "totalTransaksi": 2,
                "totalMaxKapasitas": 5000,
                "totalSaldoAktifBeredar": 85000,
                "totalDiarsipkan": 1,
                "kategoriStats": {
                  "Motor": { "trx": 1, "pendapatan": 50000 },
                  "MPV/Wagon": { "trx": 1, "pendapatan": 50000 },
                  "Truck/Tronton/Bus": { "trx": 0, "pendapatan": 0 }
                },
                "sectionStats": [
                  { "name": "Section_1", "used": 2, "max": 1000, "percent": 0 },
                  { "name": "Section_2", "used": 0, "max": 1000, "percent": 0 }
                ]
              },
              "transaksi": [
                {
                  "section": "Section_1",
                  "id": "PRK-S1-20261215-1001",
                  "waktu": "15/12/2026 07:10",
                  "nama": "Bu***i",
                  "plat": "AB 1234 CD",
                  "maskedPlat": "AB***CD",
                  "email": "bu***@mail.com",
                  "alamat": "Jl. Me*** (Terenkripsi)",
                  "kategori": "MPV/Wagon",
                  "topupBaru": 50000,
                  "rolloverLama": 40000,
                  "totalSaldoAktif": 85000,
                  "estimasiTap": 17,
                  "sisaHariAktif": 29,
                  "qrPayload": "PRK-S1-20261215-1001.ABCDEF1234567890",
                  "status": "AKTIF"
                },
                {
                  "section": "Section_1",
                  "id": "PRK-S1-20261201-1000",
                  "waktu": "01/12/2026 09:00",
                  "nama": "Bu***i",
                  "plat": "AB 1234 CD",
                  "maskedPlat": "AB***CD",
                  "email": "bu***@mail.com",
                  "alamat": "Jl. Me*** (Terenkripsi)",
                  "kategori": "MPV/Wagon",
                  "topupBaru": 50000,
                  "rolloverLama": 0,
                  "totalSaldoAktif": 0,
                  "estimasiTap": 0,
                  "sisaHariAktif": 15,
                  "qrPayload": "PRK-S1-20261201-1000.0000",
                  "status": "DIGABUNG_ROLLOVER"
                }
              ],
              "arsip": [
                {
                  "id": "PRK-S2-20261001-9999",
                  "nama": "An***i",
                  "plat": "B 9999 ZZ",
                  "maskedPlat": "B ***ZZ",
                  "email": "an***@mail.com",
                  "kategori": "Motor",
                  "saldoMengendap": 12000,
                  "tglArsip": "10/12/2026 08:00",
                  "sectionAsal": "Section_2"
                }
              ]
            }
        """.trimIndent()

        val adminRes = moshi.adapter(AdminDashboardResponse::class.java).fromJson(adminJson)
        assertNotNull(adminRes)
        assertEquals("success", adminRes!!.status)

        val mapped = AdminDashboardMapper.toMonitorDashboard(adminRes)
        assertTrue(mapped.isAdminSource)
        assertEquals("success", mapped.status)
        assertEquals(100000L, mapped.summary?.totalPendapatan)
        assertEquals(85000L, mapped.summary?.saldoSisaBeredar)
        assertEquals(15000L, mapped.summary?.saldoTerpakai)
        assertEquals(5, mapped.sections.size)
        val sec1 = mapped.sections.first()
        assertEquals(2, sec1.akunAktif)
        assertEquals(85000L, sec1.saldoSisa)
        assertEquals(5000L, sec1.saldoTerpakai)
        assertEquals(1, mapped.archivedItems.size)
        assertEquals("Section_2", mapped.archivedItems.first().sectionAsal)
    }

    @Test
    fun adminProsesTapGateParkir_parsesAndNormalizesMissingFields() {
        val tapReqJson = moshi.adapter(TapGateParkirRequest::class.java)
            .toJson(TapGateParkirRequest(qrToken = "PRK-S2-20261215-4321.CAFEBABE"))
        assertTrue(tapReqJson.contains("\"action\":\"prosesTapGateParkir\""))

        val client = AppsScriptClient()
        val scanReq = ScanQrRequest(
            qrToken = "PRK-S2-20261215-4321.CAFEBABE",
            idPetugas = "PTG-01",
            namaPetugas = "Budi",
            latitude = null,
            longitude = null,
            akurasi = null,
            lokasiPos = "Gerbang"
        )

        val successJson = """
            {
              "success": true,
              "kategori": "Motor",
              "tarifDipotong": 1000,
              "sisaSaldo": 19000,
              "newQrToken": "PRK-S2-20261215-4321.DEAD1234",
              "message": "Silakan Masuk! Saldo dipotong & masa aktif diperpanjang 30 hari."
            }
        """.trimIndent()
        val rawSuccess = moshi.adapter(ScanQrResponse::class.java).fromJson(successJson)!!
        val normalized = client.normalizeScanResponse(rawSuccess, scanReq)
        assertTrue(normalized.success)
        assertEquals("success", normalized.status)
        assertEquals("PRK-S2-20261215-4321", normalized.idTransaksi)
        assertEquals("Section_2", normalized.section)
        assertEquals(19, normalized.sisaEstimasiTap)

        val archivedJson = """
            {
              "success": false,
              "archived": true,
              "message": "AKUN NONAKTIF: Saldo tidak digunakan selama > 30 hari."
            }
        """.trimIndent()
        val rawArchived = moshi.adapter(ScanQrResponse::class.java).fromJson(archivedJson)!!
        val normalizedArchived = client.normalizeScanResponse(rawArchived, scanReq)
        assertFalse(normalizedArchived.success)
        assertEquals("archived", normalizedArchived.status)
    }

    @Test
    fun officerProfile_persistsOnDiskAcrossAppRestart() = runTest {
        val tempDir = Files.createTempDirectory("parkqr_prefs_test").toFile()
        val prefsFile = File(tempDir, "parkqr_officer_prefs.preferences_pb")

        val scope1 = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val ds1 = PreferenceDataStoreFactory.create(
            scope = scope1,
            produceFile = { prefsFile }
        )
        val repo1 = OfficerPreferencesRepository(ds1)
        repo1.saveOfficerProfile(
            idPetugas = "PTG-09",
            namaPetugas = "Rina Wijaya",
            lokasiPos = "Pos Keluar Barat",
            activeSection = "Section_3",
            jabatan = "Koordinator Shift",
            dutyStatus = "AKTIF_SCAN",
            savedTimestamp = "15 Des 2026 08:15"
        )
        scope1.cancel()

        // Reopen with a brand-new DataStore & Repository reading the same persisted file
        val scope2 = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val ds2 = PreferenceDataStoreFactory.create(
            scope = scope2,
            produceFile = { prefsFile }
        )
        val reloaded = OfficerPreferencesRepository(ds2).configFlow.first()
        scope2.cancel()
        tempDir.deleteRecursively()

        assertEquals("PTG-09", reloaded.idPetugas)
        assertEquals("Rina Wijaya", reloaded.namaPetugas)
        assertEquals("Pos Keluar Barat", reloaded.lokasiPos)
        assertEquals("Section_3", reloaded.activeSection)
        assertEquals("Koordinator Shift", reloaded.jabatan)
        assertEquals("AKTIF_SCAN", reloaded.dutyStatus)
        assertEquals("15 Des 2026 08:15", reloaded.profileSavedTimestamp)
    }
}
