package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.camera.view.CameraController.COORDINATE_SYSTEM_VIEW_REFERENCED
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.GpsOff
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.location.GpsReading
import com.example.data.model.ParkingSections
import com.example.data.model.ScanQrResponse
import com.example.data.preferences.OfficerConfig
import com.example.ui.ScanUiState
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JetBrainsMono
import com.example.util.Formatters
import com.example.util.QrBitmapGenerator
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScanScreen(
    config: OfficerConfig,
    gpsReading: GpsReading?,
    cameraPermissionGranted: Boolean,
    locationPermissionGranted: Boolean,
    scanState: ScanUiState,
    onCameraPermissionResult: (Boolean) -> Unit,
    onRequestLocationPermission: () -> Unit,
    onSelectSection: (String) -> Unit,
    onQrDetected: (String) -> Unit,
    onManualSubmit: (String, String?) -> Unit,
    onResetScan: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSidePanel: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var torchEnabled by remember { mutableStateOf(false) }
    var showManualDialog by remember { mutableStateOf(false) }
    var manualTokenInput by remember { mutableStateOf("") }
    var manualSection by remember(config.activeSection) { mutableStateOf(config.activeSection) }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        onCameraPermissionResult(granted)
    }

    LaunchedEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        onCameraPermissionResult(granted)
    }

    LaunchedEffect(scanState) {
        when (scanState) {
            is ScanUiState.Success -> haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            is ScanUiState.Rejected, is ScanUiState.Error -> haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            else -> Unit
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (cameraPermissionGranted) {
            CameraQrPreview(
                torchEnabled = torchEnabled,
                isScanningActive = scanState is ScanUiState.Ready,
                onQrDetected = onQrDetected,
                modifier = Modifier.fillMaxSize()
            )
            ScannerViewfinderOverlay(
                isScanningActive = scanState is ScanUiState.Ready,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            CameraPermissionFallback(
                onRequestCamera = { cameraLauncher.launch(Manifest.permission.CAMERA) },
                onOpenManual = { showManualDialog = true },
                modifier = Modifier.fillMaxSize()
            )
        }

        // Top Telemetry Bar (Officer ID, Zone, GPS Status, Section Picker)
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OfficerTelemetryBanner(
                config = config,
                gpsReading = gpsReading,
                locationPermissionGranted = locationPermissionGranted,
                onOpenSidePanel = onOpenSidePanel,
                onRequestLocation = onRequestLocationPermission,
                onOpenSettings = onOpenSettings
            )
            ScanSectionSelectorBar(
                activeSection = config.activeSection,
                onSelectSection = onSelectSection
            )
        }

        // Bottom Controls when Ready
        if (scanState is ScanUiState.Ready) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (cameraPermissionGranted) {
                    FilledTonalIconButton(
                        onClick = { torchEnabled = !torchEnabled },
                        modifier = Modifier
                            .size(52.dp)
                            .testTag("toggle_torch_button")
                    ) {
                        Icon(
                            imageVector = if (torchEnabled) Icons.Default.FlashlightOn else Icons.Default.FlashlightOff,
                            contentDescription = if (torchEnabled) "Matikan senter" else "Nyalakan senter"
                        )
                    }
                }

                FilledTonalButton(
                    onClick = { showManualDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("manual_qr_input_button"),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(
                        imageVector = Icons.Default.Keyboard,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Input Token QR Manual")
                }
            }
        }

        // Scan Result Overlay Card
        AnimatedVisibility(
            visible = scanState !is ScanUiState.Ready,
            enter = fadeIn(tween(200)) + slideInVertically { it / 3 },
            exit = fadeOut(tween(150)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(16.dp)
        ) {
            ScanResultCard(
                scanState = scanState,
                onResetScan = onResetScan
            )
        }
    }

    if (showManualDialog) {
        AlertDialog(
            onDismissRequest = { showManualDialog = false },
            icon = { Icon(Icons.Default.QrCodeScanner, contentDescription = null) },
            title = { Text("Input Token QR Parkir") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Pilih Section agar pencarian data lebih cepat tanpa menumpuk di semua sheet, lalu masukkan token QR.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Target Section",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val allOptions = listOf(ParkingSections.ALL) + ParkingSections.SECTIONS
                        allOptions.forEach { sec ->
                            FilterChip(
                                selected = manualSection == sec,
                                onClick = { manualSection = sec },
                                label = {
                                    Text(if (sec == ParkingSections.ALL) "Otomatis" else sec)
                                },
                                modifier = Modifier.testTag("manual_section_chip_$sec")
                            )
                        }
                    }
                    OutlinedTextField(
                        value = manualTokenInput,
                        onValueChange = { manualTokenInput = it },
                        label = { Text("Token QR") },
                        placeholder = { Text("PRK-S1-20261213-8079.A1B2C3D4...") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("manual_qr_token_field")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showManualDialog = false
                        onManualSubmit(manualTokenInput, manualSection)
                    },
                    enabled = manualTokenInput.isNotBlank(),
                    modifier = Modifier.testTag("submit_manual_qr_button")
                ) {
                    Text("Proses Scan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showManualDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun ScanSectionSelectorBar(
    activeSection: String,
    onSelectSection: (String) -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        tonalElevation = 3.dp,
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Layers,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Section Aktif",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                Text(
                    text = ParkingSections.displayLabel(activeSection),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val options = listOf(ParkingSections.ALL) + ParkingSections.SECTIONS
                options.forEach { sec ->
                    val isSelected = activeSection == sec
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectSection(sec) },
                        label = {
                            Text(
                                text = if (sec == ParkingSections.ALL) "Otomatis" else sec,
                                maxLines = 1
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.testTag("scan_section_chip_$sec")
                    )
                }
            }
        }
    }
}

@Composable
private fun CameraQrPreview(
    torchEnabled: Boolean,
    isScanningActive: Boolean,
    onQrDetected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraController = remember {
        LifecycleCameraController(context).apply {
            cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
        }
    }

    val barcodeScanner = remember {
        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build()
        BarcodeScanning.getClient(options)
    }

    LaunchedEffect(torchEnabled) {
        cameraController.enableTorch(torchEnabled)
    }

    LaunchedEffect(isScanningActive) {
        if (isScanningActive) {
            val mainExecutor = ContextCompat.getMainExecutor(context)
            cameraController.setImageAnalysisAnalyzer(
                mainExecutor,
                MlKitAnalyzer(
                    listOf(barcodeScanner),
                    COORDINATE_SYSTEM_VIEW_REFERENCED,
                    mainExecutor
                ) { result ->
                    val barcodes = result?.getValue(barcodeScanner)
                    val qrValue = barcodes?.firstOrNull()?.rawValue
                    if (!qrValue.isNullOrBlank()) {
                        onQrDetected(qrValue)
                    }
                }
            )
        } else {
            cameraController.clearImageAnalysisAnalyzer()
        }
    }

    DisposableEffect(lifecycleOwner) {
        cameraController.bindToLifecycle(lifecycleOwner)
        onDispose {
            cameraController.clearImageAnalysisAnalyzer()
            cameraController.unbind()
            barcodeScanner.close()
        }
    }

    AndroidView(
        factory = { ctx ->
            PreviewView(ctx).apply {
                controller = cameraController
                scaleType = PreviewView.ScaleType.FILL_CENTER
            }
        },
        modifier = modifier
    )
}

@Composable
private fun ScannerViewfinderOverlay(
    isScanningActive: Boolean,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val infiniteTransition = rememberInfiniteTransition(label = "laser_transition")
    val laserProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser_progress"
    )

    Canvas(
        modifier = modifier.graphicsLayer {
            compositingStrategy = CompositingStrategy.Offscreen
        }
    ) {
        val boxSide = (size.minDimension * 0.66f).coerceAtMost(720f)
        val left = (size.width - boxSide) / 2f
        val top = (size.height - boxSide) / 2f

        drawRect(color = Color.Black.copy(alpha = 0.56f))

        drawRoundRect(
            color = Color.Transparent,
            topLeft = Offset(left, top),
            size = Size(boxSide, boxSide),
            cornerRadius = CornerRadius(32f, 32f),
            blendMode = BlendMode.Clear
        )

        drawRoundRect(
            color = primaryColor.copy(alpha = 0.85f),
            topLeft = Offset(left, top),
            size = Size(boxSide, boxSide),
            cornerRadius = CornerRadius(32f, 32f),
            style = Stroke(width = 6f)
        )

        if (isScanningActive) {
            val y = top + 24f + (boxSide - 48f) * laserProgress
            drawLine(
                color = primaryColor,
                start = Offset(left + 24f, y),
                end = Offset(left + boxSide - 24f, y),
                strokeWidth = 5f
            )
        }
    }
}

@Composable
private fun OfficerTelemetryBanner(
    config: OfficerConfig,
    gpsReading: GpsReading?,
    locationPermissionGranted: Boolean,
    onOpenSidePanel: () -> Unit,
    onRequestLocation: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        tonalElevation = 4.dp,
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                FilledTonalIconButton(
                    onClick = onOpenSidePanel,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("scan_open_side_panel_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Buka Panel Bilah Samping"
                    )
                }
                Column {
                    Text(
                        text = "${config.namaPetugas} (${config.idPetugas})",
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (gpsReading != null) Icons.Default.GpsFixed else Icons.Default.GpsOff,
                            contentDescription = "Status GPS",
                            tint = if (gpsReading != null) EmeraldSuccess else AmberWarning,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (gpsReading != null) {
                                "${config.lokasiPos} • ±${gpsReading.accuracyMeters.toInt()}m"
                            } else if (!locationPermissionGranted) {
                                "Ketuk untuk aktifkan GPS"
                            } else {
                                "${config.lokasiPos} • Mencari GPS..."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (!locationPermissionGranted) {
                TextButton(
                    onClick = onRequestLocation,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("banner_enable_gps_button")
                ) {
                    Text("GPS")
                }
            } else {
                FilledTonalIconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("banner_settings_icon_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Profil Petugas"
                    )
                }
            }
        }
    }
}

@Composable
private fun CameraPermissionFallback(
    onRequestCamera: () -> Unit,
    onOpenManual: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(84.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = "Izin Kamera",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(40.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Izin Kamera Diperlukan",
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Aktifkan kamera untuk memindai QR Code Parkir secara otomatis, atau gunakan input token manual.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 360.dp)
        )
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = onRequestCamera,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 300.dp)
                .height(48.dp)
                .testTag("grant_camera_permission_button")
        ) {
            Icon(Icons.Default.CameraAlt, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Izinkan Akses Kamera")
        }
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(
            onClick = onOpenManual,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 300.dp)
                .height(48.dp)
                .testTag("fallback_manual_qr_button")
        ) {
            Icon(Icons.Default.Keyboard, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Input Token Manual")
        }
    }
}

@Composable
private fun ScanResultCard(
    scanState: ScanUiState,
    onResetScan: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
    ) {
        when (scanState) {
            is ScanUiState.Processing -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(36.dp))
                    Column {
                        Text(
                            text = "Memvalidasi Token QR...",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Memeriksa tanda tangan HMAC & memotong saldo di Server Monitoring",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            is ScanUiState.Success -> {
                SuccessResultContent(
                    response = scanState.response,
                    onResetScan = onResetScan
                )
            }

            is ScanUiState.Rejected -> {
                RejectedResultContent(
                    response = scanState.response,
                    onResetScan = onResetScan
                )
            }

            is ScanUiState.Error -> {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Error,
                            contentDescription = "Error",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(32.dp)
                        )
                        Column {
                            Text(
                                text = "Gagal Memproses QR",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = scanState.message,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                    Button(
                        onClick = onResetScan,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("scan_again_error_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Scan Ulang")
                    }
                }
            }

            ScanUiState.Ready -> Unit
        }
    }
}

@Composable
private fun SuccessResultContent(
    response: ScanQrResponse,
    onResetScan: () -> Unit
) {
    val qrBitmap = remember(response.newQrToken) {
        response.newQrToken?.let { QrBitmapGenerator.generate(it, 260) }
    }

    val vehicleIcon = when (response.kategori) {
        "Motor" -> Icons.Default.TwoWheeler
        "Truck/Tronton/Bus" -> Icons.Default.DirectionsBus
        else -> Icons.Default.DirectionsCar
    }

    Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(EmeraldSuccess.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Scan Berhasil",
                    tint = EmeraldSuccess,
                    modifier = Modifier.size(28.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "TAP BERHASIL • ${response.section ?: "AKTIF"}",
                    style = MaterialTheme.typography.labelMedium,
                    color = EmeraldSuccess
                )
                Text(
                    text = response.kategori ?: "Kendaraan",
                    style = MaterialTheme.typography.titleLarge
                )
            }
            Icon(
                imageVector = vehicleIcon,
                contentDescription = response.kategori,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
        }

        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Tarif Dipotong",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "- ${Formatters.rupiah(response.tarifDipotong)}",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Sisa Saldo (${response.sisaEstimasiTap ?: 0}x Tap)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = Formatters.rupiah(response.sisaSaldo),
                        style = MaterialTheme.typography.titleLarge,
                        color = EmeraldSuccess,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            InfoLine("ID Transaksi", response.idTransaksi ?: "-", mono = true)
            InfoLine("ID Log", response.logId ?: "-", mono = true)
            InfoLine("Waktu Server", response.waktu ?: "-")
        }

        if (qrBitmap != null) {
            HorizontalDivider()
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    modifier = Modifier
                        .size(84.dp)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                        .padding(6.dp)
                ) {
                    Image(
                        bitmap = qrBitmap.asImageBitmap(),
                        contentDescription = "QR Token Terbaru",
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCode2,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Token QR Baru (HMAC)",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                    Text(
                        text = response.newQrToken.orEmpty(),
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Button(
            onClick = onResetScan,
            colors = ButtonDefaults.buttonColors(
                containerColor = EmeraldSuccess,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("scan_next_qr_button")
        ) {
            Icon(Icons.Default.QrCodeScanner, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Siap Scan Kendaraan Berikutnya")
        }
    }
}

@Composable
private fun RejectedResultContent(
    response: ScanQrResponse,
    onResetScan: () -> Unit
) {
    val isArchived = response.status == "archived" || response.archived == true
    val isInsufficient = response.status == "insufficient" || response.needTopup == true

    val accentColor = when {
        isArchived -> AmberWarning
        else -> MaterialTheme.colorScheme.error
    }

    val title = when {
        isArchived -> "Akun Nonaktif (> 30 Hari)"
        isInsufficient -> "Saldo Tidak Mencukupi"
        else -> "QR Code Tidak Valid"
    }

    Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isArchived) Icons.Default.Archive else Icons.Default.Warning,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(26.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = accentColor
                )
                Text(
                    text = response.message,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        if (isInsufficient) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Sisa: ${Formatters.rupiah(response.sisaSaldo)}",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "Tarif ${response.kategori ?: ""}: ${Formatters.rupiah(response.tarif)}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        Button(
            onClick = onResetScan,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("scan_again_rejected_button")
        ) {
            Icon(Icons.Default.Refresh, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Scan Ulang")
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String, mono: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = if (mono) {
                MaterialTheme.typography.bodySmall.copy(
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold
                )
            } else {
                MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
            }
        )
    }
}
