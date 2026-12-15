package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.GpsOff
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.PinDrop
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.location.GpsReading
import com.example.data.model.LocalSessionEvent
import com.example.data.model.ParkingSections
import com.example.data.model.SessionEventType
import com.example.data.preferences.OfficerConfig
import com.example.ui.MonitorUiState
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.DeepSlate950
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JetBrainsMono
import com.example.util.Formatters

@Composable
fun OfficerMenuScreen(
    config: OfficerConfig,
    gpsReading: GpsReading?,
    locationPermissionGranted: Boolean,
    monitorState: MonitorUiState,
    sessionEvents: List<LocalSessionEvent>,
    onSelectSection: (String) -> Unit,
    onRefreshMonitor: () -> Unit,
    onOpenScan: () -> Unit,
    onOpenMonitor: () -> Unit,
    onOpenLocation: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(Unit) {
        if (monitorState is MonitorUiState.Idle) {
            onRefreshMonitor()
        }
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
                .widthIn(max = 780.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Hero Card with Full-Bleed Futuristic Illustration Background
            item {
                OfficerHeroMenuCard(
                    config = config,
                    gpsReading = gpsReading,
                    locationPermissionGranted = locationPermissionGranted,
                    onOpenScan = onOpenScan
                )
            }

            // 2. Quick Section Selector Strip
            item {
                QuickSectionStrip(
                    activeSection = config.activeSection,
                    onSelectSection = onSelectSection
                )
            }

            // 3. Modern Bento Action Menu (Full-Bleed Image Backgrounds)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Menu Utama Petugas",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = ParkingSections.displayLabel(config.activeSection),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    PrimaryScanActionCard(onClick = onOpenScan)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MonitorBentoCard(
                            monitorState = monitorState,
                            onClick = onOpenMonitor,
                            modifier = Modifier.weight(1f)
                        )
                        LocationBentoCard(
                            config = config,
                            gpsReading = gpsReading,
                            locationPermissionGranted = locationPermissionGranted,
                            onClick = onOpenLocation,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OfficerProfileMenuCard(
                        config = config,
                        onClick = onOpenSettings
                    )
                }
            }

            // 4. Live Admin Snapshot Card
            item {
                LiveAdminSnapshotCard(
                    monitorState = monitorState,
                    onRefresh = onRefreshMonitor,
                    onOpenMonitor = onOpenMonitor
                )
            }

            // 5. Recent Officer Activity
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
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
                            text = "Aktivitas Terakhir (${sessionEvents.size})",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    if (sessionEvents.isNotEmpty()) {
                        TextButton(onClick = onOpenLocation) {
                            Text("Semua")
                        }
                    }
                }
            }

            if (sessionEvents.isEmpty()) {
                item {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                        tonalElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Column {
                                Text(
                                    text = "Siap Bertugas di ${config.lokasiPos}",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "Ketuk Pemindai QR Gerbang untuk memotong saldo parkir pelanggan secara real-time.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            } else {
                items(sessionEvents.take(3), key = { "MENU_${it.id}" }) { event ->
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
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
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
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

@Composable
private fun OfficerHeroMenuCard(
    config: OfficerConfig,
    gpsReading: GpsReading?,
    locationPermissionGranted: Boolean,
    onOpenScan: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = DeepSlate950),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 212.dp)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        CyanElectric.copy(alpha = 0.55f),
                        AmberWarning.copy(alpha = 0.35f)
                    )
                ),
                shape = RoundedCornerShape(28.dp)
            )
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Full-bleed background illustration (not a small icon)
            Image(
                painter = painterResource(id = R.drawable.decor_menu_futuristic),
                contentDescription = "Latar Menu Utama Petugas",
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopEnd,
                modifier = Modifier.matchParentSize()
            )
            // Gradient scrim for crisp foreground legibility while keeping illustration clear on the right
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            0.0f to DeepSlate950.copy(alpha = 0.94f),
                            0.58f to DeepSlate950.copy(alpha = 0.80f),
                            1.0f to DeepSlate950.copy(alpha = 0.22f)
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth(0.76f)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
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
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(EmeraldSuccess)
                        )
                        Text(
                            text = "${config.jabatan.uppercase()} • ${config.dutyStatus}",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldSuccess
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = config.namaPetugas,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${config.idPetugas} • ${config.lokasiPos}",
                        style = MaterialTheme.typography.bodySmall,
                        color = AmberWarning,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (gpsReading != null) Icons.Default.GpsFixed else Icons.Default.GpsOff,
                        contentDescription = "Status GPS",
                        tint = if (gpsReading != null) CyanElectric else AmberWarning,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = when {
                            gpsReading != null -> "GPS Terkunci (±${gpsReading.accuracyMeters.toInt()}m)"
                            !locationPermissionGranted -> "Izin GPS perlu diaktifkan"
                            else -> "Mencari sinyal GPS..."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = onOpenScan,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyanElectric,
                        contentColor = DeepSlate950
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("menu_hero_scan_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCodeScanner,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Scan QR Sekarang",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickSectionStrip(
    activeSection: String,
    onSelectSection: (String) -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Layers,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Section Tugas Aktif",
                        style = MaterialTheme.typography.titleSmall
                    )
                }
                Text(
                    text = "Pilih cepat per section",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val options = listOf(ParkingSections.ALL) + ParkingSections.SECTIONS
                options.forEach { sec ->
                    FilterChip(
                        selected = activeSection == sec,
                        onClick = { onSelectSection(sec) },
                        label = {
                            Text(if (sec == ParkingSections.ALL) "Otomatis" else sec)
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.testTag("menu_section_chip_$sec")
                    )
                }
            }
        }
    }
}

@Composable
private fun PrimaryScanActionCard(onClick: () -> Unit) {
    Card(
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = DeepSlate950),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("menu_scan_card")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.splash_bg_hexagon),
                contentDescription = "Latar Pemindai QR Gerbang",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                DeepSlate950.copy(alpha = 0.92f),
                                Color(0xFF083344).copy(alpha = 0.65f)
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = null,
                            tint = CyanElectric,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Pemindai QR Gerbang",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }
                    Text(
                        text = "Scan QR pelanggan, validasi HMAC & potong saldo otomatis",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.82f)
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = CyanElectric,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Buka Scanner QR",
                            tint = DeepSlate950,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MonitorBentoCard(
    monitorState: MonitorUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = modifier
            .height(176.dp)
            .clickable(onClick = onClick)
            .testTag("menu_monitor_card")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.decor_analytics_chart),
                contentDescription = "Latar Dasbor Admin",
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to DeepSlate950.copy(alpha = 0.14f),
                            0.48f to DeepSlate950.copy(alpha = 0.58f),
                            1.0f to DeepSlate950.copy(alpha = 0.95f)
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = DeepSlate950.copy(alpha = 0.72f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.QueryStats,
                                contentDescription = null,
                                tint = CyanElectric,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "ADMIN",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyanElectric
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Dasbor Admin",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White
                    )
                    val caption = when (monitorState) {
                        is MonitorUiState.Loaded ->
                            "${monitorState.data.summary?.totalAkunAktif ?: 0} akun • ${Formatters.rupiah(monitorState.data.summary?.saldoSisaBeredar)}"
                        MonitorUiState.Loading -> "Menyinkronkan data..."
                        is MonitorUiState.Error -> "Ketuk untuk muat ulang"
                        MonitorUiState.Idle -> "Lihat saldo 5 section"
                    }
                    Text(
                        text = caption,
                        style = MaterialTheme.typography.bodySmall,
                        color = AmberWarning,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun LocationBentoCard(
    config: OfficerConfig,
    gpsReading: GpsReading?,
    locationPermissionGranted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = DeepSlate950),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = modifier
            .height(176.dp)
            .clickable(onClick = onClick)
            .testTag("menu_location_card")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.mascot_petugas_tech),
                contentDescription = "Latar GPS Petugas",
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to DeepSlate950.copy(alpha = 0.14f),
                            0.48f to DeepSlate950.copy(alpha = 0.58f),
                            1.0f to DeepSlate950.copy(alpha = 0.95f)
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = DeepSlate950.copy(alpha = 0.72f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PinDrop,
                                contentDescription = null,
                                tint = EmeraldSuccess,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (gpsReading != null) "LIVE" else "GPS",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (gpsReading != null) EmeraldSuccess else AmberWarning
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "GPS & Pos Tugas",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White
                    )
                    val locText = when {
                        gpsReading != null -> Formatters.coordinates(gpsReading.latitude, gpsReading.longitude)
                        !locationPermissionGranted -> "Aktifkan izin GPS"
                        else -> "${config.lokasiPos} • Mencari..."
                    }
                    Text(
                        text = locText,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = if (gpsReading != null) JetBrainsMono else MaterialTheme.typography.bodySmall.fontFamily
                        ),
                        color = Color.White.copy(alpha = 0.86f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun OfficerProfileMenuCard(
    config: OfficerConfig,
    onClick: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = DeepSlate950),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 116.dp)
            .clickable(onClick = onClick)
            .testTag("menu_settings_card")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.decor_profile_studio),
                contentDescription = "Latar Profil Petugas",
                contentScale = ContentScale.Crop,
                alignment = Alignment.Center,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            0.0f to DeepSlate950.copy(alpha = 0.94f),
                            0.65f to DeepSlate950.copy(alpha = 0.78f),
                            1.0f to DeepSlate950.copy(alpha = 0.28f)
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ManageAccounts,
                            contentDescription = null,
                            tint = AmberWarning,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Profil & Identitas Petugas",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White
                        )
                    }
                    Text(
                        text = "${config.idPetugas} • ${config.namaPetugas} • ${config.lokasiPos}",
                        style = MaterialTheme.typography.bodySmall,
                        color = AmberWarning,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (config.profileSavedTimestamp.isNotBlank()) {
                            "Tersimpan permanen (${config.profileSavedTimestamp}) • Ketuk untuk ubah"
                        } else {
                            "Atur ID, nama petugas, pos & section tugas utama"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.80f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Buka Profil Petugas",
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
private fun LiveAdminSnapshotCard(
    monitorState: MonitorUiState,
    onRefresh: () -> Unit,
    onOpenMonitor: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ringkasan Saldo Admin",
                    style = MaterialTheme.typography.titleSmall
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = onRefresh,
                        modifier = Modifier.testTag("menu_sync_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Sinkronkan Data",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Sync")
                    }
                    TextButton(onClick = onOpenMonitor) {
                        Text("Detail")
                    }
                }
            }

            when (monitorState) {
                is MonitorUiState.Loaded -> {
                    val data = monitorState.data
                    val summary = data.summary
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SnapshotMetricPill(
                            label = "Pendapatan",
                            value = Formatters.rupiah(summary?.totalPendapatan),
                            accent = EmeraldSuccess,
                            modifier = Modifier.weight(1f)
                        )
                        SnapshotMetricPill(
                            label = "Saldo Aktif",
                            value = Formatters.rupiah(summary?.saldoSisaBeredar),
                            accent = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        SnapshotMetricPill(
                            label = "Arsip >30h",
                            value = "${data.totalDiarsipkan} akun",
                            accent = AmberWarning,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                MonitorUiState.Loading, MonitorUiState.Idle -> {
                    Text(
                        text = "Memuat ringkasan data dari Dasbor Admin & Monitoring...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                is MonitorUiState.Error -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Archive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = monitorState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SnapshotMetricPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = accent,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
