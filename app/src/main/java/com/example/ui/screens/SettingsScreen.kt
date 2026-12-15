package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ParkingSections
import com.example.data.preferences.OfficerConfig
import com.example.ui.MonitorUiState
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.DeepSlate950
import com.example.ui.theme.EmeraldSuccess

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    config: OfficerConfig,
    monitorState: MonitorUiState,
    settingsSavedMessage: String?,
    onSaveProfile: (
        idPetugas: String,
        namaPetugas: String,
        lokasiPos: String,
        activeSection: String,
        jabatan: String,
        dutyStatus: String
    ) -> Unit,
    onTestMonitorConnection: () -> Unit,
    onClearSavedMessage: () -> Unit,
    modifier: Modifier = Modifier
) {
    var idPetugas by remember { mutableStateOf(config.idPetugas) }
    var namaPetugas by remember { mutableStateOf(config.namaPetugas) }
    var jabatan by remember { mutableStateOf(config.jabatan) }
    var lokasiPos by remember { mutableStateOf(config.lokasiPos) }
    var dutyStatus by remember { mutableStateOf(config.dutyStatus) }
    var selectedSection by remember { mutableStateOf(config.activeSection) }

    LaunchedEffect(
        config.idPetugas,
        config.namaPetugas,
        config.jabatan,
        config.lokasiPos,
        config.dutyStatus,
        config.activeSection
    ) {
        idPetugas = config.idPetugas
        namaPetugas = config.namaPetugas
        jabatan = config.jabatan
        lokasiPos = config.lokasiPos
        dutyStatus = config.dutyStatus
        selectedSection = config.activeSection
    }

    LaunchedEffect(settingsSavedMessage) {
        if (settingsSavedMessage != null) {
            kotlinx.coroutines.delay(3500)
            onClearSavedMessage()
        }
    }

    val statusOptions = remember { listOf("ONLINE", "AKTIF_SCAN", "ISTIRAHAT") }

    Box(modifier = modifier.fillMaxSize()) {
        // Ambient full-screen background image
        Image(
            painter = painterResource(id = R.drawable.splash_bg_hexagon),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.14f,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background.copy(alpha = 0.86f))
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Full-bleed Profile Studio Banner displaying the persisted officer identity
            item {
                Card(
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(containerColor = DeepSlate950),
                    elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 172.dp)
                        .border(
                            width = 1.dp,
                            brush = Brush.linearGradient(
                                listOf(
                                    AmberWarning.copy(alpha = 0.55f),
                                    CyanElectric.copy(alpha = 0.45f)
                                )
                            ),
                            shape = MaterialTheme.shapes.extraLarge
                        )
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.decor_profile_studio),
                            contentDescription = "Latar Profil Petugas Lapangan",
                            contentScale = ContentScale.Crop,
                            alignment = Alignment.TopEnd,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.horizontalGradient(
                                        0.0f to DeepSlate950.copy(alpha = 0.95f),
                                        0.64f to DeepSlate950.copy(alpha = 0.80f),
                                        1.0f to DeepSlate950.copy(alpha = 0.25f)
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth(0.80f)
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = EmeraldSuccess.copy(alpha = 0.20f),
                                modifier = Modifier.border(
                                    width = 1.dp,
                                    color = EmeraldSuccess.copy(alpha = 0.55f),
                                    shape = RoundedCornerShape(999.dp)
                                )
                            ) {
                                Text(
                                    text = if (config.profileSavedTimestamp.isNotBlank()) {
                                        "TERSIMPAN PERMANEN • ${config.profileSavedTimestamp}"
                                    } else {
                                        "PROFIL PETUGAS AKTIF"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldSuccess,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }

                            Text(
                                text = config.namaPetugas,
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${config.idPetugas} • ${config.jabatan}",
                                style = MaterialTheme.typography.bodySmall,
                                color = AmberWarning
                            )
                            Text(
                                text = "${config.lokasiPos} • Status ${config.dutyStatus} • ${ParkingSections.displayLabel(config.activeSection)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = CyanElectric
                            )
                        }
                    }
                }
            }

            if (settingsSavedMessage != null) {
                item {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = EmeraldSuccess.copy(alpha = 0.16f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_saved_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldSuccess)
                            Text(
                                text = settingsSavedMessage,
                                style = MaterialTheme.typography.titleSmall,
                                color = EmeraldSuccess
                            )
                        }
                    }
                }
            }

            // Officer Identity Form Card
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Badge, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("Pengaturan Profil Petugas", style = MaterialTheme.typography.titleMedium)
                        }

                        Text(
                            text = "Data yang disimpan bersifat tetap di perangkat meskipun aplikasi ditutup, dan otomatis tampil kembali saat dibuka.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedTextField(
                            value = idPetugas,
                            onValueChange = { idPetugas = it },
                            label = { Text("ID Petugas") },
                            placeholder = { Text("PTG-01") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("officer_id_input")
                        )

                        OutlinedTextField(
                            value = namaPetugas,
                            onValueChange = { namaPetugas = it },
                            label = { Text("Nama Petugas") },
                            placeholder = { Text("Petugas Lapangan") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("officer_name_input")
                        )

                        OutlinedTextField(
                            value = jabatan,
                            onValueChange = { jabatan = it },
                            label = { Text("Jabatan / Peran") },
                            placeholder = { Text("Petugas Gerbang") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("officer_role_input")
                        )

                        OutlinedTextField(
                            value = lokasiPos,
                            onValueChange = { lokasiPos = it },
                            label = { Text("Lokasi Pos / Zona") },
                            placeholder = { Text("Gerbang Utama") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("officer_zone_input")
                        )

                        Text(
                            text = "Status Dinas Petugas",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            statusOptions.forEach { status ->
                                FilterChip(
                                    selected = dutyStatus == status,
                                    onClick = { dutyStatus = status },
                                    label = { Text(status) },
                                    modifier = Modifier.testTag("settings_status_chip_$status")
                                )
                            }
                        }

                        Text(
                            text = "Pilih Section Data Utama",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val sectionOptions = listOf(ParkingSections.ALL) + ParkingSections.SECTIONS
                            sectionOptions.forEach { sec ->
                                FilterChip(
                                    selected = selectedSection == sec,
                                    onClick = { selectedSection = sec },
                                    label = {
                                        Text(if (sec == ParkingSections.ALL) "Semua / Otomatis" else sec)
                                    },
                                    modifier = Modifier.testTag("settings_section_chip_$sec")
                                )
                            }
                        }
                    }
                }
            }

            // Save & Connection Test Actions
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onSaveProfile(
                                idPetugas,
                                namaPetugas,
                                lokasiPos,
                                selectedSection,
                                jabatan,
                                dutyStatus
                            )
                            onTestMonitorConnection()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("test_connection_button")
                    ) {
                        Icon(Icons.Default.CloudDone, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Uji Server")
                    }

                    Button(
                        onClick = {
                            onSaveProfile(
                                idPetugas,
                                namaPetugas,
                                lokasiPos,
                                selectedSection,
                                jabatan,
                                dutyStatus
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("save_settings_button")
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Simpan Profil")
                    }
                }
            }

            // Connection Status Feedback (no URL exposed)
            item {
                val statusText = when (monitorState) {
                    MonitorUiState.Idle -> "Status Koneksi: Siap digunakan"
                    MonitorUiState.Loading -> "Status Koneksi: Menghubungi server..."
                    is MonitorUiState.Loaded ->
                        "Terhubung! ${monitorState.data.summary?.totalAkunAktif ?: 0} akun aktif, ${monitorState.data.petugasGps.size} petugas terpantau."
                    is MonitorUiState.Error -> "Koneksi bermasalah: ${monitorState.message}"
                }
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}

