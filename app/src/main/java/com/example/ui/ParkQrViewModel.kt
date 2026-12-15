package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.location.GpsReading
import com.example.data.location.LocationTracker
import com.example.data.model.GetMonitorDataRequest
import com.example.data.model.LocalSessionEvent
import com.example.data.model.MonitorDashboardResponse
import com.example.data.model.MonitorSectionDetail
import com.example.data.model.ParkingSections
import com.example.data.model.ScanQrRequest
import com.example.data.model.ScanQrResponse
import com.example.data.model.SessionEventType
import com.example.data.model.UpdateLocationRequest
import com.example.data.network.AppsScriptClient
import com.example.data.preferences.OfficerConfig
import com.example.data.preferences.OfficerPreferencesRepository
import com.example.util.Formatters
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

sealed interface ScanUiState {
    data object Ready : ScanUiState
    data class Processing(val qrToken: String) : ScanUiState
    data class Success(val response: ScanQrResponse, val qrToken: String) : ScanUiState
    data class Rejected(val response: ScanQrResponse, val qrToken: String) : ScanUiState
    data class Error(val message: String, val qrToken: String? = null) : ScanUiState
}

sealed interface MonitorUiState {
    data object Idle : MonitorUiState
    data object Loading : MonitorUiState
    data class Loaded(val data: MonitorDashboardResponse) : MonitorUiState
    data class Error(val message: String) : MonitorUiState
}

class ParkQrViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = OfficerPreferencesRepository(application)
    private val apiClient = AppsScriptClient()
    private val locationTracker = LocationTracker(application)

    val config: StateFlow<OfficerConfig> = prefsRepo.configFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, OfficerConfig())

    private val _gpsReading = MutableStateFlow<GpsReading?>(null)
    val gpsReading: StateFlow<GpsReading?> = _gpsReading.asStateFlow()

    private val _locationPermissionGranted = MutableStateFlow(false)
    val locationPermissionGranted: StateFlow<Boolean> = _locationPermissionGranted.asStateFlow()

    private val _cameraPermissionGranted = MutableStateFlow(false)
    val cameraPermissionGranted: StateFlow<Boolean> = _cameraPermissionGranted.asStateFlow()

    private val _scanState = MutableStateFlow<ScanUiState>(ScanUiState.Ready)
    val scanState: StateFlow<ScanUiState> = _scanState.asStateFlow()

    private val _monitorState = MutableStateFlow<MonitorUiState>(MonitorUiState.Idle)
    val monitorState: StateFlow<MonitorUiState> = _monitorState.asStateFlow()

    private val _selectedSection = MutableStateFlow<MonitorSectionDetail?>(null)
    val selectedSection: StateFlow<MonitorSectionDetail?> = _selectedSection.asStateFlow()

    private val _monitorSearchQuery = MutableStateFlow("")
    val monitorSearchQuery: StateFlow<String> = _monitorSearchQuery.asStateFlow()

    private val _isSendingGps = MutableStateFlow(false)
    val isSendingGps: StateFlow<Boolean> = _isSendingGps.asStateFlow()

    private val _lastGpsSyncMessage = MutableStateFlow<String?>(null)
    val lastGpsSyncMessage: StateFlow<String?> = _lastGpsSyncMessage.asStateFlow()

    private val _sessionEvents = MutableStateFlow<List<LocalSessionEvent>>(emptyList())
    val sessionEvents: StateFlow<List<LocalSessionEvent>> = _sessionEvents.asStateFlow()

    private val _settingsSavedMessage = MutableStateFlow<String?>(null)
    val settingsSavedMessage: StateFlow<String?> = _settingsSavedMessage.asStateFlow()

    private var locationStreamJob: Job? = null
    private var autoGpsJob: Job? = null
    private var lastProcessedToken: String? = null
    private var lastProcessedTimeMillis: Long = 0L

    init {
        startAutoGpsLoop()
    }

    fun onLocationPermissionResult(granted: Boolean) {
        _locationPermissionGranted.value = granted
        if (granted) {
            startLocationStream()
            refreshCurrentLocationOnly()
        }
    }

    fun onCameraPermissionResult(granted: Boolean) {
        _cameraPermissionGranted.value = granted
    }

    private fun startLocationStream() {
        locationStreamJob?.cancel()
        locationStreamJob = viewModelScope.launch {
            locationTracker.observeLocationUpdates(intervalMillis = 8_000L)
                .catch { /* Ignore transient location provider errors */ }
                .collectLatest { reading ->
                    _gpsReading.value = reading
                }
        }
    }

    fun refreshCurrentLocationOnly() {
        if (!_locationPermissionGranted.value) return
        viewModelScope.launch {
            locationTracker.fetchCurrentLocation()?.let { reading ->
                _gpsReading.value = reading
            }
        }
    }

    private fun startAutoGpsLoop() {
        autoGpsJob?.cancel()
        autoGpsJob = viewModelScope.launch {
            while (isActive) {
                val cfg = config.value
                val intervalMs = (cfg.gpsIntervalSeconds.coerceIn(10, 300)) * 1000L
                delay(intervalMs)
                if (cfg.autoGpsEnabled && _locationPermissionGranted.value) {
                    sendOfficerLocationInternal(isAuto = true)
                }
            }
        }
    }

    fun sendOfficerLocationNow() {
        viewModelScope.launch {
            sendOfficerLocationInternal(isAuto = false)
        }
    }

    private suspend fun sendOfficerLocationInternal(isAuto: Boolean) {
        val cfg = config.value
        if (!_locationPermissionGranted.value) {
            if (!isAuto) {
                _lastGpsSyncMessage.value = "Izin lokasi GPS belum diberikan."
            }
            return
        }

        _isSendingGps.value = true
        val latest = locationTracker.fetchCurrentLocation() ?: _gpsReading.value
        if (latest == null) {
            _isSendingGps.value = false
            if (!isAuto) {
                _lastGpsSyncMessage.value = "Sinyal GPS belum tersedia. Pastikan GPS perangkat aktif."
            }
            return
        }
        _gpsReading.value = latest

        val activeSectionHint = cfg.activeSection.takeIf { it != ParkingSections.ALL }
        val request = UpdateLocationRequest(
            idPetugas = cfg.idPetugas,
            namaPetugas = cfg.namaPetugas,
            latitude = latest.latitude,
            longitude = latest.longitude,
            akurasi = latest.accuracyMeters,
            lokasiPos = cfg.lokasiPos,
            status = cfg.dutyStatus,
            section = activeSectionHint
        )

        val result = apiClient.updateLokasiPetugas(request)
        _isSendingGps.value = false

        result.onSuccess { res ->
            val timeStr = Formatters.time(System.currentTimeMillis())
            if (res.success) {
                _lastGpsSyncMessage.value = "Terkirim ke Server ($timeStr)"
                prependSessionEvent(
                    LocalSessionEvent(
                        id = "GPS-${System.currentTimeMillis()}",
                        timestamp = timeStr,
                        type = SessionEventType.GPS_PING,
                        title = "${cfg.lokasiPos} (${cfg.dutyStatus})",
                        subtitle = "${Formatters.coordinates(latest.latitude, latest.longitude)} • ±${latest.accuracyMeters.toInt()}m",
                        isSuccess = true
                    )
                )
            } else if (res.status == "unsupported") {
                if (!isAuto) {
                    _lastGpsSyncMessage.value = "GPS perangkat aktif ($timeStr) • Terpantau lokal"
                    prependSessionEvent(
                        LocalSessionEvent(
                            id = "GPS-${System.currentTimeMillis()}",
                            timestamp = timeStr,
                            type = SessionEventType.GPS_PING,
                            title = "${cfg.lokasiPos} (${cfg.dutyStatus})",
                            subtitle = "${Formatters.coordinates(latest.latitude, latest.longitude)} • ±${latest.accuracyMeters.toInt()}m",
                            isSuccess = true
                        )
                    )
                }
            } else {
                _lastGpsSyncMessage.value = res.message.ifBlank { "Gagal memperbarui koordinat." }
            }
        }.onFailure { err ->
            if (!isAuto) {
                _lastGpsSyncMessage.value = err.message ?: "Koneksi gagal saat mengirim koordinat."
            }
        }
    }

    fun onQrDetected(rawValue: String) {
        val token = rawValue.trim()
        if (token.isEmpty()) return

        val now = System.currentTimeMillis()
        if (_scanState.value is ScanUiState.Processing) return
        if (token == lastProcessedToken && (now - lastProcessedTimeMillis) < 4_000L) return
        if (_scanState.value !is ScanUiState.Ready) return

        submitQrScan(token)
    }

    fun submitQrScan(rawToken: String, overrideSection: String? = null) {
        val token = rawToken.trim()
        if (token.isEmpty()) {
            _scanState.value = ScanUiState.Error("Token QR tidak boleh kosong.")
            return
        }

        val cfg = config.value
        val explicitSection = (overrideSection ?: cfg.activeSection)
            .takeIf { it != ParkingSections.ALL }
        val resolvedSection = explicitSection ?: ParkingSections.inferFromToken(token)
        val resolvedSectionNumber = ParkingSections.sectionNumberOrNull(resolvedSection)

        lastProcessedToken = token
        lastProcessedTimeMillis = System.currentTimeMillis()
        _scanState.value = ScanUiState.Processing(token)

        viewModelScope.launch {
            val latestGps = if (_locationPermissionGranted.value) {
                locationTracker.fetchCurrentLocation() ?: _gpsReading.value
            } else {
                _gpsReading.value
            }
            if (latestGps != null) _gpsReading.value = latestGps

            val request = ScanQrRequest(
                qrToken = token,
                idPetugas = cfg.idPetugas,
                namaPetugas = cfg.namaPetugas,
                latitude = latestGps?.latitude,
                longitude = latestGps?.longitude,
                akurasi = latestGps?.accuracyMeters,
                lokasiPos = cfg.lokasiPos,
                section = resolvedSection,
                sectionNumber = resolvedSectionNumber
            )

            val result = apiClient.scanQrParkir(request)
            val timeStr = Formatters.time(System.currentTimeMillis())

            result.onSuccess { res ->
                if (res.success) {
                    _scanState.value = ScanUiState.Success(res, token)
                    prependSessionEvent(
                        LocalSessionEvent(
                            id = res.logId ?: "SCAN-${System.currentTimeMillis()}",
                            timestamp = res.waktu ?: timeStr,
                            type = SessionEventType.QR_SCAN,
                            title = "${res.kategori ?: "Kendaraan"} • -${Formatters.rupiah(res.tarifDipotong)}",
                            subtitle = "ID: ${res.idTransaksi ?: "-"} • Sisa: ${Formatters.rupiah(res.sisaSaldo)}",
                            isSuccess = true
                        )
                    )
                    if (_monitorState.value is MonitorUiState.Loaded) {
                        refreshMonitorDashboard(silent = true)
                    }
                } else {
                    _scanState.value = ScanUiState.Rejected(res, token)
                    prependSessionEvent(
                        LocalSessionEvent(
                            id = "REJ-${System.currentTimeMillis()}",
                            timestamp = timeStr,
                            type = SessionEventType.QR_SCAN,
                            title = "Ditolak (${res.status.uppercase()})",
                            subtitle = res.message,
                            isSuccess = false
                        )
                    )
                }
            }.onFailure { err ->
                _scanState.value = ScanUiState.Error(
                    message = err.message ?: "Gagal terhubung ke server Monitor.",
                    qrToken = token
                )
            }
        }
    }

    fun resetScanState() {
        _scanState.value = ScanUiState.Ready
    }

    fun refreshMonitorDashboard(silent: Boolean = false) {
        if (!silent || _monitorState.value !is MonitorUiState.Loaded) {
            _monitorState.value = MonitorUiState.Loading
        }

        viewModelScope.launch {
            apiClient.getMonitorData()
                .onSuccess { data ->
                    if (data.status == "success") {
                        _monitorState.value = MonitorUiState.Loaded(data)
                        val activeSelected = _selectedSection.value
                        if (activeSelected != null) {
                            _selectedSection.value = data.sections.find {
                                it.sectionNumber == activeSelected.sectionNumber
                            }
                        }
                    } else {
                        _monitorState.value = MonitorUiState.Error(
                            data.message ?: "Server Monitoring mengembalikan status error."
                        )
                    }
                }
                .onFailure { err ->
                    _monitorState.value = MonitorUiState.Error(
                        err.message ?: "Gagal mengambil data Monitoring."
                    )
                }
        }
    }

    fun selectSection(section: MonitorSectionDetail?) {
        _selectedSection.value = section
    }

    fun updateActiveSection(section: String) {
        viewModelScope.launch {
            prefsRepo.updateActiveSection(section)
        }
    }

    fun updateMonitorSearchQuery(query: String) {
        _monitorSearchQuery.value = query
    }

    fun saveOfficerProfile(
        idPetugas: String,
        namaPetugas: String,
        lokasiPos: String,
        activeSection: String? = null,
        jabatan: String? = null,
        dutyStatus: String? = null
    ) {
        viewModelScope.launch {
            val savedTime = Formatters.dateTime(System.currentTimeMillis())
            prefsRepo.saveOfficerProfile(
                idPetugas = idPetugas,
                namaPetugas = namaPetugas,
                lokasiPos = lokasiPos,
                activeSection = activeSection,
                jabatan = jabatan,
                dutyStatus = dutyStatus,
                savedTimestamp = savedTime
            )
            _settingsSavedMessage.value = "Profil petugas tersimpan permanen ($savedTime)."
        }
    }

    fun clearSettingsMessage() {
        _settingsSavedMessage.value = null
    }

    fun updateDutyProfile(lokasiPos: String, dutyStatus: String) {
        viewModelScope.launch {
            prefsRepo.updateDutyProfile(lokasiPos, dutyStatus)
        }
    }

    fun updateGpsTelemetrySettings(autoEnabled: Boolean, intervalSeconds: Int) {
        viewModelScope.launch {
            prefsRepo.updateGpsTelemetrySettings(autoEnabled, intervalSeconds)
        }
    }

    private fun prependSessionEvent(event: LocalSessionEvent) {
        _sessionEvents.update { current ->
            (listOf(event) + current).take(40)
        }
    }
}
