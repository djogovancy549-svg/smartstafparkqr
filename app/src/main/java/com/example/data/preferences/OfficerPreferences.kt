package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.ParkingSections
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.officerDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "parkqr_officer_prefs"
)

data class OfficerConfig(
    val idPetugas: String = "PTG-01",
    val namaPetugas: String = "Petugas Lapangan",
    val jabatan: String = "Petugas Gerbang",
    val lokasiPos: String = "Gerbang Utama",
    val activeSection: String = ParkingSections.ALL,
    val dutyStatus: String = "ONLINE",
    val autoGpsEnabled: Boolean = true,
    val gpsIntervalSeconds: Int = 30,
    val profileSavedTimestamp: String = ""
)

class OfficerPreferencesRepository internal constructor(
    private val dataStore: DataStore<Preferences>
) {
    constructor(context: Context) : this(context.officerDataStore)

    private object Keys {
        val ID_PETUGAS = stringPreferencesKey("id_petugas")
        val NAMA_PETUGAS = stringPreferencesKey("nama_petugas")
        val JABATAN = stringPreferencesKey("jabatan")
        val LOKASI_POS = stringPreferencesKey("lokasi_pos")
        val ACTIVE_SECTION = stringPreferencesKey("active_section")
        val DUTY_STATUS = stringPreferencesKey("duty_status")
        val AUTO_GPS_ENABLED = booleanPreferencesKey("auto_gps_enabled")
        val GPS_INTERVAL_SECONDS = intPreferencesKey("gps_interval_seconds")
        val PROFILE_SAVED_TIMESTAMP = stringPreferencesKey("profile_saved_timestamp")
    }

    val configFlow: Flow<OfficerConfig> = dataStore.data.map { prefs ->
        OfficerConfig(
            idPetugas = prefs[Keys.ID_PETUGAS] ?: "PTG-01",
            namaPetugas = prefs[Keys.NAMA_PETUGAS] ?: "Petugas Lapangan",
            jabatan = prefs[Keys.JABATAN] ?: "Petugas Gerbang",
            lokasiPos = prefs[Keys.LOKASI_POS] ?: "Gerbang Utama",
            activeSection = prefs[Keys.ACTIVE_SECTION] ?: ParkingSections.ALL,
            dutyStatus = prefs[Keys.DUTY_STATUS] ?: "ONLINE",
            autoGpsEnabled = prefs[Keys.AUTO_GPS_ENABLED] ?: true,
            gpsIntervalSeconds = prefs[Keys.GPS_INTERVAL_SECONDS] ?: 30,
            profileSavedTimestamp = prefs[Keys.PROFILE_SAVED_TIMESTAMP] ?: ""
        )
    }

    suspend fun saveOfficerProfile(
        idPetugas: String,
        namaPetugas: String,
        lokasiPos: String,
        activeSection: String? = null,
        jabatan: String? = null,
        dutyStatus: String? = null,
        savedTimestamp: String = ""
    ) {
        dataStore.edit { prefs ->
            prefs[Keys.ID_PETUGAS] = idPetugas.trim().ifEmpty { "PTG-01" }
            prefs[Keys.NAMA_PETUGAS] = namaPetugas.trim().ifEmpty { "Petugas Lapangan" }
            prefs[Keys.LOKASI_POS] = lokasiPos.trim().ifEmpty { "Gerbang Utama" }
            if (jabatan != null) {
                prefs[Keys.JABATAN] = jabatan.trim().ifEmpty { "Petugas Gerbang" }
            }
            if (dutyStatus != null) {
                prefs[Keys.DUTY_STATUS] = dutyStatus.trim().ifEmpty { "ONLINE" }
            }
            if (activeSection != null) {
                prefs[Keys.ACTIVE_SECTION] = normalizeSection(activeSection)
            }
            if (savedTimestamp.isNotBlank()) {
                prefs[Keys.PROFILE_SAVED_TIMESTAMP] = savedTimestamp
            }
        }
    }

    suspend fun updateActiveSection(section: String) {
        dataStore.edit { prefs ->
            prefs[Keys.ACTIVE_SECTION] = normalizeSection(section)
        }
    }

    suspend fun updateDutyProfile(lokasiPos: String, dutyStatus: String) {
        dataStore.edit { prefs ->
            prefs[Keys.LOKASI_POS] = lokasiPos.trim().ifEmpty { "Gerbang Utama" }
            prefs[Keys.DUTY_STATUS] = dutyStatus.trim().ifEmpty { "ONLINE" }
        }
    }

    suspend fun updateGpsTelemetrySettings(autoEnabled: Boolean, intervalSeconds: Int) {
        dataStore.edit { prefs ->
            prefs[Keys.AUTO_GPS_ENABLED] = autoEnabled
            prefs[Keys.GPS_INTERVAL_SECONDS] = intervalSeconds.coerceIn(10, 300)
        }
    }

    private fun normalizeSection(section: String): String {
        val trimmed = section.trim()
        return if (trimmed in ParkingSections.SECTIONS) trimmed else ParkingSections.ALL
    }
}
