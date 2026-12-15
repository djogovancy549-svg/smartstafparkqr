package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AdminArsipItem
import com.example.data.model.MonitorSectionDetail
import com.example.data.model.MonitorSummary
import com.example.data.model.OfficerGpsRecord
import com.example.data.model.ParkingSections
import com.example.data.model.RecentTapLog
import com.example.data.model.SectionVoucherItem
import com.example.ui.MonitorUiState
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.DeepSlate950
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JetBrainsMono
import com.example.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonitorScreen(
    monitorState: MonitorUiState,
    activeSection: String,
    searchQuery: String,
    selectedSection: MonitorSectionDetail?,
    onSelectActiveSection: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onRefreshMonitor: () -> Unit,
    onSelectSection: (MonitorSectionDetail?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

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
            item {
                Card(
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(containerColor = DeepSlate950),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 148.dp)
                        .border(
                            width = 1.dp,
                            brush = Brush.linearGradient(
                                listOf(
                                    CyanElectric.copy(alpha = 0.45f),
                                    AmberWarning.copy(alpha = 0.35f)
                                )
                            ),
                            shape = MaterialTheme.shapes.extraLarge
                        )
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        // Full-bleed background illustration (not a small icon)
                        Image(
                            painter = painterResource(id = R.drawable.decor_analytics_chart),
                            contentDescription = "Latar Statistik Dasbor Admin",
                            contentScale = ContentScale.Crop,
                            alignment = Alignment.TopEnd,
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
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = CyanElectric.copy(alpha = 0.18f)
                                ) {
                                    Text(
                                        text = "ADMIN & MONITORING",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyanElectric,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = "Data Dasbor Admin",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                                Text(
                                    text = "Saldo 5 section, kendaraan & arsip (>30 hari)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.84f)
                                )
                            }
                            Button(
                                onClick = onRefreshMonitor,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("refresh_monitor_button")
                            ) {
                                Icon(
                                    Icons.Default.Refresh,
                                    contentDescription = "Muat Ulang Monitoring",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Sync")
                            }
                        }
                    }
                }
            }

            // Filter Section & Search Card
            item {
                SectionFilterAndSearchCard(
                    activeSection = activeSection,
                    searchQuery = searchQuery,
                    onSelectActiveSection = onSelectActiveSection,
                    onSearchQueryChange = onSearchQueryChange
                )
            }

            when (monitorState) {
                is MonitorUiState.Idle, is MonitorUiState.Loading -> {
                    item {
                        Card(
                            shape = MaterialTheme.shapes.large,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(24.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(32.dp))
                                Text(
                                    text = "Mengambil data saldo per section & posisi petugas...",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }

                is MonitorUiState.Error -> {
                    item {
                        Card(
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Gagal Memuat Data Monitoring",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Text(
                                    text = monitorState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Button(
                                    onClick = onRefreshMonitor,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("monitor_retry_button")
                                ) {
                                    Text("Coba Lagi")
                                }
                            }
                        }
                    }
                }

                is MonitorUiState.Loaded -> {
                    val data = monitorState.data
                    val summary = data.summary
                    val query = searchQuery.trim()
                    val isSingleSection = activeSection != ParkingSections.ALL
                    val focusedSection = if (isSingleSection) {
                        data.sections.find { it.name.equals(activeSection, ignoreCase = true) }
                    } else {
                        null
                    }

                    val filteredTaps = data.recentTaps.filter { tap ->
                        val matchesSection = !isSingleSection ||
                            tap.section.equals(activeSection, ignoreCase = true)
                        val matchesQuery = query.isEmpty() ||
                            tap.idTransaksi.contains(query, ignoreCase = true) ||
                            tap.kategori.contains(query, ignoreCase = true) ||
                            tap.namaPetugas.contains(query, ignoreCase = true) ||
                            tap.lokasiPos.contains(query, ignoreCase = true) ||
                            tap.section.contains(query, ignoreCase = true)
                        matchesSection && matchesQuery
                    }

                    val filteredOfficers = if (query.isEmpty()) {
                        data.petugasGps
                    } else {
                        data.petugasGps.filter { ptg ->
                            ptg.namaPetugas.contains(query, ignoreCase = true) ||
                                ptg.idPetugas.contains(query, ignoreCase = true) ||
                                ptg.lokasiPos.contains(query, ignoreCase = true) ||
                                ptg.status.contains(query, ignoreCase = true)
                        }
                    }

                    val filteredArchived = data.archivedItems.filter { item ->
                        val matchesSection = !isSingleSection ||
                            item.sectionAsal.equals(activeSection, ignoreCase = true)
                        val matchesQuery = query.isEmpty() ||
                            item.id.contains(query, ignoreCase = true) ||
                            item.plat.contains(query, ignoreCase = true) ||
                            item.maskedPlat.contains(query, ignoreCase = true) ||
                            item.nama.contains(query, ignoreCase = true) ||
                            item.kategori.contains(query, ignoreCase = true) ||
                            item.sectionAsal.contains(query, ignoreCase = true)
                        matchesSection && matchesQuery
                    }

                    if (focusedSection != null) {
                        item {
                            FocusedSectionSummaryBlock(
                                section = focusedSection,
                                onShowAllSections = { onSelectActiveSection(ParkingSections.ALL) }
                            )
                        }

                        focusedSection.rincianKendaraan?.let { veh ->
                            item {
                                VehicleBreakdownRow(
                                    roda2 = veh.motor,
                                    roda2Tap = filteredTaps.count { it.kategori.contains("Motor", ignoreCase = true) },
                                    mpv = veh.mpv,
                                    mpvTap = filteredTaps.count { it.kategori.contains("MPV", ignoreCase = true) },
                                    bus = veh.busTruck,
                                    busTap = filteredTaps.count {
                                        it.kategori.contains("Bus", ignoreCase = true) ||
                                            it.kategori.contains("Truck", ignoreCase = true)
                                    }
                                )
                            }
                        }

                        val filteredVouchers = focusedSection.items.filter { item ->
                            query.isEmpty() ||
                                item.id.contains(query, ignoreCase = true) ||
                                item.plat.contains(query, ignoreCase = true) ||
                                item.maskedPlat.contains(query, ignoreCase = true) ||
                                item.nama.contains(query, ignoreCase = true) ||
                                item.kategori.contains(query, ignoreCase = true) ||
                                item.status.contains(query, ignoreCase = true) ||
                                item.waktu.contains(query, ignoreCase = true)
                        }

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
                                        Icons.Default.FilterList,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Data ${focusedSection.name} (${filteredVouchers.size}/${focusedSection.items.size})",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            }
                        }

                        if (filteredVouchers.isEmpty()) {
                            item {
                                EmptyMonitorCard(
                                    if (query.isNotEmpty()) {
                                        "Tidak ada transaksi di ${focusedSection.name} yang cocok dengan \"$query\"."
                                    } else {
                                        "Belum ada data voucher pada ${focusedSection.name}."
                                    }
                                )
                            }
                        } else {
                            items(filteredVouchers, key = { "${focusedSection.sectionNumber}_${it.id}" }) { voucher ->
                                SectionVoucherRowCard(voucher = voucher)
                            }
                        }
                    } else {
                        if (summary != null) {
                            item {
                                SummaryKpiBlock(summary = summary)
                            }
                            summary.kendaraan?.let { veh ->
                                item {
                                    VehicleBreakdownRow(
                                        roda2 = veh.roda2,
                                        roda2Tap = veh.detail?.roda2?.tapCount ?: 0,
                                        mpv = veh.roda4Mpv,
                                        mpvTap = veh.detail?.roda4Mpv?.tapCount ?: 0,
                                        bus = veh.roda4Bus,
                                        busTap = veh.detail?.roda4Bus?.tapCount ?: 0
                                    )
                                }
                            }
                        }

                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                            Icons.Default.Layers,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "Data Saldo Per Section",
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                    }
                                    Text(
                                        text = "Ketuk kartu untuk rincian",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(data.sections, key = { it.sectionNumber }) { section ->
                                        SectionBalanceCard(
                                            section = section,
                                            isSelected = section.name.equals(activeSection, ignoreCase = true),
                                            onClick = { onSelectSection(section) }
                                        )
                                    }
                                }
                            }
                        }

                        if (data.isAdminSource) {
                            val allSectionVouchers = data.sections.flatMap { sec ->
                                sec.items.map { sec.name to it }
                            }.filter { (secName, item) ->
                                query.isEmpty() ||
                                    secName.contains(query, ignoreCase = true) ||
                                    item.id.contains(query, ignoreCase = true) ||
                                    item.plat.contains(query, ignoreCase = true) ||
                                    item.maskedPlat.contains(query, ignoreCase = true) ||
                                    item.nama.contains(query, ignoreCase = true) ||
                                    item.kategori.contains(query, ignoreCase = true) ||
                                    item.status.contains(query, ignoreCase = true)
                            }
                            val visibleVouchers = if (query.isEmpty()) {
                                allSectionVouchers.take(15)
                            } else {
                                allSectionVouchers
                            }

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
                                            Icons.Default.ReceiptLong,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = if (query.isEmpty()) {
                                                "Transaksi Aktif Terbaru (${allSectionVouchers.size})"
                                            } else {
                                                "Hasil Pencarian (${allSectionVouchers.size})"
                                            },
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                    }
                                }
                            }

                            if (visibleVouchers.isEmpty()) {
                                item {
                                    EmptyMonitorCard(
                                        if (query.isNotEmpty()) {
                                            "Tidak ditemukan voucher yang cocok dengan \"$query\"."
                                        } else {
                                            "Belum ada transaksi aktif di dasbor Admin."
                                        }
                                    )
                                }
                            } else {
                                items(
                                    visibleVouchers,
                                    key = { (secName, item) -> "${secName}_${item.id}" }
                                ) { (secName, voucher) ->
                                    SectionVoucherRowCard(voucher = voucher, sectionLabel = secName)
                                }
                            }
                        }
                    }

                    if (!data.isAdminSource || filteredArchived.isNotEmpty() || data.totalDiarsipkan > 0) {
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.Archive,
                                    contentDescription = null,
                                    tint = AmberWarning
                                )
                                Text(
                                    text = "Arsip Sementara >30 Hari (${filteredArchived.size})",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }

                        if (filteredArchived.isEmpty()) {
                            item {
                                EmptyMonitorCard(
                                    if (query.isNotEmpty() || isSingleSection) {
                                        "Tidak ada akun arsip yang cocok dengan filter saat ini."
                                    } else {
                                        "Tidak ada akun nonaktif (>30 hari) di Arsip Sementara."
                                    }
                                )
                            }
                        } else {
                            items(filteredArchived, key = { "ARC_${it.id}" }) { archived ->
                                ArchivedVoucherCard(archived = archived)
                            }
                        }
                    }

                    if (!data.isAdminSource || data.petugasGps.isNotEmpty()) {
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = EmeraldSuccess
                                )
                                Text(
                                    text = "Titik Koordinat Petugas (${filteredOfficers.size})",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }

                        if (filteredOfficers.isEmpty()) {
                            item {
                                EmptyMonitorCard(
                                    if (query.isNotEmpty()) {
                                        "Tidak ada petugas yang cocok dengan pencarian \"$query\"."
                                    } else {
                                        "Belum ada titik koordinat petugas yang masuk ke Monitoring."
                                    }
                                )
                            }
                        } else {
                            items(filteredOfficers, key = { it.idPetugas }) { officer ->
                                OfficerGpsCard(
                                    officer = officer,
                                    onOpenMap = {
                                        val uri = Uri.parse(
                                            "geo:${officer.lat},${officer.lng}?q=${officer.lat},${officer.lng}(${Uri.encode(officer.namaPetugas)})"
                                        )
                                        val intent = Intent(Intent.ACTION_VIEW, uri)
                                        runCatching { context.startActivity(intent) }
                                    }
                                )
                            }
                        }
                    }

                    if (!data.isAdminSource || data.recentTaps.isNotEmpty()) {
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.ReceiptLong,
                                    contentDescription = null,
                                    tint = AmberWarning
                                )
                                val tapLabel = if (isSingleSection) {
                                    "Log Tap QR ${activeSection} (${filteredTaps.size})"
                                } else {
                                    "Log Tap QR Petugas Terbaru (${filteredTaps.size})"
                                }
                                Text(
                                    text = tapLabel,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }

                        if (filteredTaps.isEmpty()) {
                            item {
                                EmptyMonitorCard(
                                    if (isSingleSection || query.isNotEmpty()) {
                                        "Belum ada log tap QR untuk filter/section yang dipilih."
                                    } else {
                                        "Belum ada riwayat pemindaian QR oleh petugas."
                                    }
                                )
                            }
                        } else {
                            items(filteredTaps, key = { it.logId }) { tap ->
                                RecentTapCard(tap = tap)
                            }
                        }
                    }
                }
            }
        }
    }

    if (selectedSection != null) {
        ModalBottomSheet(
            onDismissRequest = { onSelectSection(null) },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            SectionDetailSheetContent(
                section = selectedSection,
                onFocusSection = {
                    onSelectActiveSection(selectedSection.name)
                    onSelectSection(null)
                },
                onClose = { onSelectSection(null) }
            )
        }
    }
}

@Composable
private fun SectionFilterAndSearchCard(
    activeSection: String,
    searchQuery: String,
    onSelectActiveSection: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                        text = "Pilih Section Data",
                        style = MaterialTheme.typography.titleSmall
                    )
                }
                Text(
                    text = if (activeSection == ParkingSections.ALL) "Semua (5 Section)" else activeSection,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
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
                        onClick = { onSelectActiveSection(sec) },
                        label = {
                            Text(if (sec == ParkingSections.ALL) "Semua" else sec)
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.testTag("monitor_section_chip_$sec")
                    )
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text("Cari ID transaksi, kategori, status, atau petugas...")
                },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "Cari data")
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchQueryChange("") },
                            modifier = Modifier.testTag("clear_monitor_search_button")
                        ) {
                            Icon(Icons.Default.Clear, contentDescription = "Hapus pencarian")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("monitor_search_field")
            )
        }
    }
}

@Composable
private fun FocusedSectionSummaryBlock(
    section: MonitorSectionDetail,
    onShowAllSections: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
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
                Column {
                    Text(
                        text = "${section.name} • Fokus Data",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Kapasitas terisi: ${section.akunAktif}/${section.kapasitasMax} baris",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(
                    onClick = onShowAllSections,
                    modifier = Modifier.testTag("reset_all_sections_button")
                ) {
                    Text("Semua Section")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KpiCard(
                    title = "Saldo Terjual",
                    value = Formatters.rupiah(section.saldoTerjual),
                    subtitle = "Rollover: ${Formatters.rupiah(section.saldoRollover)}",
                    accent = EmeraldSuccess,
                    modifier = Modifier.weight(1f)
                )
                KpiCard(
                    title = "Sisa Saldo Aktif",
                    value = Formatters.rupiah(section.saldoSisa),
                    subtitle = "Terpakai: ${Formatters.rupiah(section.saldoTerpakai)}",
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Pemakaian QR ${section.name}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${section.tingkatPenggunaan}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
                LinearProgressIndicator(
                    progress = { (section.tingkatPenggunaan / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            }
        }
    }
}

@Composable
private fun SectionVoucherRowCard(
    voucher: SectionVoucherItem,
    sectionLabel: String? = null
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("voucher_row_${voucher.id}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = voucher.id,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!sectionLabel.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = sectionLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
                val plateDisplay = voucher.maskedPlat.ifBlank { voucher.plat }
                if (plateDisplay.isNotBlank() || voucher.nama.isNotBlank()) {
                    Text(
                        text = listOf(plateDisplay, voucher.nama)
                            .filter { it.isNotBlank() }
                            .joinToString(" • "),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                }
                Text(
                    text = "${voucher.kategori} • ${voucher.waktu}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Top-Up: ${Formatters.rupiah(voucher.topupBaru)} • Terpakai: ${Formatters.rupiah(voucher.terpakai)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = Formatters.rupiah(voucher.sisaSaldo),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                if (voucher.estimasiTap > 0) {
                    Text(
                        text = "${voucher.estimasiTap}x tap",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                voucher.sisaHariAktif?.let { days ->
                    Text(
                        text = "Sisa $days hari",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (days <= 7) AmberWarning else EmeraldSuccess
                    )
                }
                Text(
                    text = voucher.status,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (voucher.status == "AKTIF") EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ArchivedVoucherCard(archived: AdminArsipItem) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("archived_row_${archived.id}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = archived.id,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = AmberWarning.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = archived.sectionAsal.ifBlank { "ARSIP" },
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberWarning,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                }
                val plateDisplay = archived.maskedPlat.ifBlank { archived.plat }
                Text(
                    text = listOf(plateDisplay, archived.nama, archived.kategori)
                        .filter { it.isNotBlank() }
                        .joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "Diarsipkan: ${archived.tglArsip} • Arahkan ke Kantor Pusat",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = Formatters.rupiah(archived.saldoMengendap),
                    style = MaterialTheme.typography.titleSmall,
                    color = AmberWarning
                )
                Text(
                    text = "NONAKTIF",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun SummaryKpiBlock(summary: MonitorSummary) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            KpiCard(
                title = "Total Pendapatan",
                value = Formatters.rupiah(summary.totalPendapatan),
                subtitle = "${summary.totalAkunAktif} akun aktif",
                accent = EmeraldSuccess,
                modifier = Modifier.weight(1f)
            )
            KpiCard(
                title = "Saldo Beredar",
                value = Formatters.rupiah(summary.saldoSisaBeredar),
                subtitle = "Terjual: ${Formatters.rupiah(summary.saldoTerjual)}",
                accent = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
        }

        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Saldo Terpakai (Tap QR)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = Formatters.rupiah(summary.saldoTerpakai),
                            style = MaterialTheme.typography.titleLarge,
                            color = AmberWarning
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Penggunaan E-Parkir",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${summary.tingkatPenggunaanPersen}% • ${summary.totalTapQrPetugas}x Tap",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = { (summary.tingkatPenggunaanPersen.toFloat() / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            }
        }
    }
}

@Composable
private fun KpiCard(
    title: String,
    value: String,
    subtitle: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun VehicleBreakdownRow(
    roda2: Int,
    roda2Tap: Int,
    mpv: Int,
    mpvTap: Int,
    bus: Int,
    busTap: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        VehicleStatPill(
            icon = Icons.Default.TwoWheeler,
            label = "Motor",
            count = "$roda2 unit",
            tap = "${roda2Tap}x tap",
            modifier = Modifier.weight(1f)
        )
        VehicleStatPill(
            icon = Icons.Default.DirectionsCar,
            label = "MPV",
            count = "$mpv unit",
            tap = "${mpvTap}x tap",
            modifier = Modifier.weight(1f)
        )
        VehicleStatPill(
            icon = Icons.Default.DirectionsBus,
            label = "Bus/Truck",
            count = "$bus unit",
            tap = "${busTap}x tap",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun VehicleStatPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    count: String,
    tap: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text(count, style = MaterialTheme.typography.titleSmall)
            Text(
                tap,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SectionBalanceCard(
    section: MonitorSectionDetail,
    isSelected: Boolean = false,
    onClick: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .width(195.dp)
            .clickable(onClick = onClick)
            .testTag("section_card_${section.sectionNumber}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = section.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "${section.akunAktif}/${section.kapasitasMax}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Text(
                text = "Sisa: ${Formatters.rupiah(section.saldoSisa)}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Terjual: ${Formatters.rupiah(section.saldoTerjual)}",
                style = MaterialTheme.typography.bodySmall,
                color = EmeraldSuccess
            )
            Text(
                text = "Terpakai: ${Formatters.rupiah(section.saldoTerpakai)}",
                style = MaterialTheme.typography.bodySmall,
                color = AmberWarning
            )
            LinearProgressIndicator(
                progress = { (section.tingkatPenggunaan / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    Icons.Default.Visibility,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "Detail (${section.tingkatPenggunaan}%)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun OfficerGpsCard(
    officer: OfficerGpsRecord,
    onOpenMap: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = officer.namaPetugas,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = EmeraldSuccess.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = officer.status,
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldSuccess,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = "${officer.idPetugas} • ${officer.lokasiPos} • ${officer.totalScan}x scan",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${Formatters.coordinates(officer.lat, officer.lng)} (±${officer.akurasi.toInt()}m)",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Update: ${officer.lastUpdate}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            OutlinedButton(
                onClick = onOpenMap,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("open_officer_map_${officer.idPetugas}")
            ) {
                Icon(Icons.Default.Map, contentDescription = "Buka di Peta", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Peta")
            }
        }
    }
}

@Composable
private fun RecentTapCard(tap: RecentTapLog) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(tap.kategori, style = MaterialTheme.typography.titleSmall)
                    Text(
                        "• ${tap.section}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = tap.idTransaksi,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono)
                )
                Text(
                    text = "${tap.namaPetugas} (${tap.lokasiPos}) • ${tap.waktu}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "- ${Formatters.rupiah(tap.tarif)}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.error
                )
                Text(
                    text = "Sisa: ${Formatters.rupiah(tap.sisaSaldo)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = EmeraldSuccess
                )
            }
        }
    }
}

@Composable
private fun SectionDetailSheetContent(
    section: MonitorSectionDetail,
    onFocusSection: () -> Unit,
    onClose: () -> Unit
) {
    var sheetQuery by remember(section.sectionNumber) { mutableStateOf("") }
    val filteredItems = remember(section.items, sheetQuery) {
        val q = sheetQuery.trim()
        if (q.isEmpty()) {
            section.items
        } else {
            section.items.filter { item ->
                item.id.contains(q, ignoreCase = true) ||
                    item.plat.contains(q, ignoreCase = true) ||
                    item.maskedPlat.contains(q, ignoreCase = true) ||
                    item.nama.contains(q, ignoreCase = true) ||
                    item.kategori.contains(q, ignoreCase = true) ||
                    item.status.contains(q, ignoreCase = true) ||
                    item.waktu.contains(q, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${section.name} • Detail Saldo",
                    style = MaterialTheme.typography.headlineSmall
                )
                section.rincianKendaraan?.let { r ->
                    Text(
                        text = "Motor: ${r.motor} • MPV: ${r.mpv} • Bus/Truck: ${r.busTruck}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Row {
                TextButton(
                    onClick = onFocusSection,
                    modifier = Modifier.testTag("focus_section_sheet_button")
                ) {
                    Text("Fokus")
                }
                TextButton(onClick = onClose) { Text("Tutup") }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            KpiCard(
                title = "Terjual",
                value = Formatters.rupiah(section.saldoTerjual),
                subtitle = "Rollover: ${Formatters.rupiah(section.saldoRollover)}",
                accent = EmeraldSuccess,
                modifier = Modifier.weight(1f)
            )
            KpiCard(
                title = "Sisa Aktif",
                value = Formatters.rupiah(section.saldoSisa),
                subtitle = "Terpakai: ${Formatters.rupiah(section.saldoTerpakai)}",
                accent = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = sheetQuery,
            onValueChange = { sheetQuery = it },
            placeholder = { Text("Cari ID / kategori di ${section.name}...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari di section") },
            trailingIcon = {
                if (sheetQuery.isNotEmpty()) {
                    IconButton(onClick = { sheetQuery = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Hapus")
                    }
                }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("section_sheet_search_field")
        )

        HorizontalDivider()

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (filteredItems.isEmpty()) {
                item {
                    EmptyMonitorCard(
                        if (sheetQuery.isNotBlank()) {
                            "Tidak ditemukan data yang cocok di ${section.name}."
                        } else {
                            "Belum ada transaksi voucher pada ${section.name}."
                        }
                    )
                }
            } else {
                items(filteredItems, key = { it.id }) { voucher ->
                    SectionVoucherRowCard(voucher = voucher)
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun EmptyMonitorCard(message: String) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.QrCode2,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
