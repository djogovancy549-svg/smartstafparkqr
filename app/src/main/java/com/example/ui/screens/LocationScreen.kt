package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.GpsOff
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.location.GpsReading
import com.example.data.model.LocalSessionEvent
import com.example.data.model.ParkingSections
import com.example.data.model.SessionEventType
import com.example.data.preferences.OfficerConfig
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.DeepSlate950
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JetBrainsMono
import com.example.util.Formatters

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LocationScreen(
    config: OfficerConfig,
    gpsReading: GpsReading?,
    locationPermissionGranted: Boolean,
    isSendingGps: Boolean,
    lastGpsSyncMessage: String?,
    sessionEvents: List<LocalSessionEvent>,
    onRequestLocationPermission: () -> Unit,
    onRefreshLocalGps: () -> Unit,
    onSendLocationNow: () -> Unit,
    onSelectActiveSection: (String) -> Unit,
    onUpdateDutyProfile: (lokasiPos: String, dutyStatus: String) -> Unit,
    onUpdateAutoGps: (enabled: Boolean, intervalSeconds: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var zoneDraft by remember { mutableStateOf(config.lokasiPos) }
    LaunchedEffect(config.lokasiPos) {
        zoneDraft = config.lokasiPos
    }

    val zonePresets = remember {
        listOf("Gerbang Utama", "Pos Masuk Motor", "Pos Masuk Mobil", "Pos Keluar", "Area Parkir Timur")
    }
    val statusOptions = remember {
        listOf("ONLINE", "AKTIF_SCAN", "ISTIRAHAT")
    }
    val intervalOptions = remember {
        listOf(15, 30, 60)
    }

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
            item {
                Column {
                    Text(
                        text = "Koordinat GPS & Pos Tugas",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "Lokasi petugas terkirim ke sheet Koordinat_Petugas di Web Monitoring",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Live GPS Telemetry Hero Card with Full-Bleed Background Header
            item {
                Card(
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 142.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.mascot_petugas_tech),
                                contentDescription = "Latar Telemetri GPS Petugas",
                                contentScale = ContentScale.Crop,
                                alignment = Alignment.CenterEnd,
                                modifier = Modifier.matchParentSize()
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            0.0f to DeepSlate950.copy(alpha = 0.94f),
                                            0.62f to DeepSlate950.copy(alpha = 0.78f),
                                            1.0f to DeepSlate950.copy(alpha = 0.24f)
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
                                    color = if (gpsReading != null) {
                                        EmeraldSuccess.copy(alpha = 0.22f)
                                    } else {
                                        AmberWarning.copy(alpha = 0.22f)
                                    },
                                    modifier = Modifier.border(
                                        width = 1.dp,
                                        color = if (gpsReading != null) {
                                            EmeraldSuccess.copy(alpha = 0.6f)
                                        } else {
                                            AmberWarning.copy(alpha = 0.6f)
                                        },
                                        shape = RoundedCornerShape(999.dp)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (gpsReading != null) Icons.Default.GpsFixed else Icons.Default.GpsOff,
                                            contentDescription = "Status GPS",
                                            tint = if (gpsReading != null) EmeraldSuccess else AmberWarning,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = if (gpsReading != null) {
                                                "GPS TERKUNCI • ±${gpsReading.accuracyMeters.toInt()}m"
                                            } else if (!locationPermissionGranted) {
                                                "IZIN GPS BELUM AKTIF"
                                            } else {
                                                "MENCARI SINYAL GPS"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (gpsReading != null) EmeraldSuccess else AmberWarning
                                        )
                                    }
                                }

                                Text(
                                    text = "${config.namaPetugas} (${config.idPetugas})",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                                Text(
                                    text = "${config.jabatan} • ${config.lokasiPos} • ${config.dutyStatus}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyanElectric
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {

                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "TITIK KOORDINAT SAAT INI",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = Formatters.coordinates(
                                        gpsReading?.latitude,
                                        gpsReading?.longitude
                                    ),
                                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMono),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (lastGpsSyncMessage != null) {
                                    Text(
                                        text = lastGpsSyncMessage,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = EmeraldSuccess
                                    )
                                }
                            }
                        }

                        if (!locationPermissionGranted) {
                            Button(
                                onClick = onRequestLocationPermission,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("grant_gps_permission_button")
                            ) {
                                Icon(Icons.Default.LocationOn, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Aktifkan Izin Lokasi GPS")
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onRefreshLocalGps,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("refresh_local_gps_button")
                                ) {
                                    Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Cek GPS")
                                }
                                OutlinedButton(
                                    onClick = {
                                        gpsReading?.let { g ->
                                            val uri = Uri.parse(
                                                "geo:${g.latitude},${g.longitude}?q=${g.latitude},${g.longitude}(${Uri.encode(config.namaPetugas)})"
                                            )
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                                            }
                                        }
                                    },
                                    enabled = gpsReading != null,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("view_my_location_map_button")
                                ) {
                                    Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Lihat Peta")
                                }
                            }

                            Button(
                                onClick = onSendLocationNow,
                                enabled = !isSendingGps,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("send_location_now_button")
                            ) {
                                if (isSendingGps) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Mengirim ke Monitoring...")
                                } else {
                                    Icon(Icons.Default.Send, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Kirim Koordinat ke Monitoring")
                                }
                            }
                        }
                        }
                    }
                }
            }

            // Duty Zone & Status Card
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
                        Text(
                            text = "Zona Tugas & Status",
                            style = MaterialTheme.typography.titleMedium
                        )

                        OutlinedTextField(
                            value = zoneDraft,
                            onValueChange = { zoneDraft = it },
                            label = { Text("Lokasi Pos / Zona") },
                            singleLine = true,
                            trailingIcon = {
                                if (zoneDraft.trim() != config.lokasiPos && zoneDraft.isNotBlank()) {
                                    IconButton(
                                        onClick = { onUpdateDutyProfile(zoneDraft, config.dutyStatus) },
                                        modifier = Modifier.testTag("save_duty_zone_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Simpan Lokasi Pos",
                                            tint = EmeraldSuccess
                                        )
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("duty_zone_input")
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            zonePresets.forEach { preset ->
                                FilterChip(
                                    selected = config.lokasiPos == preset,
                                    onClick = {
                                        zoneDraft = preset
                                        onUpdateDutyProfile(preset, config.dutyStatus)
                                    },
                                    label = { Text(preset) }
                                )
                            }
                        }

                        Text(
                            text = "Section Tugas Aktif",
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
                                    selected = config.activeSection == sec,
                                    onClick = { onSelectActiveSection(sec) },
                                    label = {
                                        Text(if (sec == ParkingSections.ALL) "Semua / Otomatis" else sec)
                                    },
                                    modifier = Modifier.testTag("location_section_chip_$sec")
                                )
                            }
                        }

                        Text(
                            text = "Status Petugas",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            statusOptions.forEach { status ->
                                FilterChip(
                                    selected = config.dutyStatus == status,
                                    onClick = { onUpdateDutyProfile(config.lokasiPos, status) },
                                    label = { Text(status) }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Auto-Kirim Koordinat Berkala",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "Kirim posisi otomatis saat aplikasi aktif bertugas",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = config.autoGpsEnabled,
                                onCheckedChange = { enabled ->
                                    onUpdateAutoGps(enabled, config.gpsIntervalSeconds)
                                },
                                modifier = Modifier.testTag("auto_gps_switch")
                            )
                        }

                        if (config.autoGpsEnabled) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Interval:",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                intervalOptions.forEach { sec ->
                                    FilterChip(
                                        selected = config.gpsIntervalSeconds == sec,
                                        onClick = { onUpdateAutoGps(true, sec) },
                                        label = { Text("${sec} dtk") }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Session History
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Riwayat Sesi Perangkat (${sessionEvents.size})",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            if (sessionEvents.isEmpty()) {
                item {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Belum ada aktivitas scan QR atau pengiriman GPS pada sesi ini.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(sessionEvents, key = { it.id }) { event ->
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = when {
                                    !event.isSuccess -> Icons.Default.Error
                                    event.type == SessionEventType.QR_SCAN -> Icons.Default.QrCodeScanner
                                    else -> Icons.Default.CheckCircle
                                },
                                contentDescription = null,
                                tint = if (event.isSuccess) EmeraldSuccess else MaterialTheme.colorScheme.error
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(event.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = event.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = event.timestamp,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
