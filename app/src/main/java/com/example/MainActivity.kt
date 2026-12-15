package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.GpsOff
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PinDrop
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.SpaceDashboard
import androidx.compose.material.icons.outlined.ManageAccounts
import androidx.compose.material.icons.outlined.PinDrop
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.QueryStats
import androidx.compose.material.icons.outlined.SpaceDashboard
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.location.GpsReading
import com.example.data.model.ParkingSections
import com.example.data.preferences.OfficerConfig
import com.example.ui.ParkQrViewModel
import com.example.ui.screens.LocationScreen
import com.example.ui.screens.MonitorScreen
import com.example.ui.screens.OfficerMenuScreen
import com.example.ui.screens.ScanScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.DeepSlate950
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.ParkQrTheme
import com.example.util.Formatters
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
data object MenuRoute

@Serializable
data object ScanRoute

@Serializable
data object MonitorRoute

@Serializable
data object LocationRoute

@Serializable
data object SettingsRoute

private data class TopLevelDestination(
    val route: Any,
    val label: String,
    val drawerTitle: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ParkQrTheme {
                var showSplash by rememberSaveable { mutableStateOf(true) }

                AnimatedContent(
                    targetState = showSplash,
                    transitionSpec = {
                        fadeIn(tween(350)) togetherWith fadeOut(tween(350))
                    },
                    label = "splash_to_main"
                ) { isSplashVisible ->
                    if (isSplashVisible) {
                        SplashScreen(
                            onFinished = { showSplash = false }
                        )
                    } else {
                        ParkQrOfficerApp()
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParkQrOfficerApp(
    viewModel: ParkQrViewModel = viewModel()
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    val config by viewModel.config.collectAsStateWithLifecycle()
    val gpsReading by viewModel.gpsReading.collectAsStateWithLifecycle()
    val locationPermissionGranted by viewModel.locationPermissionGranted.collectAsStateWithLifecycle()
    val cameraPermissionGranted by viewModel.cameraPermissionGranted.collectAsStateWithLifecycle()
    val scanState by viewModel.scanState.collectAsStateWithLifecycle()
    val monitorState by viewModel.monitorState.collectAsStateWithLifecycle()
    val selectedSection by viewModel.selectedSection.collectAsStateWithLifecycle()
    val monitorSearchQuery by viewModel.monitorSearchQuery.collectAsStateWithLifecycle()
    val isSendingGps by viewModel.isSendingGps.collectAsStateWithLifecycle()
    val lastGpsSyncMessage by viewModel.lastGpsSyncMessage.collectAsStateWithLifecycle()
    val sessionEvents by viewModel.sessionEvents.collectAsStateWithLifecycle()
    val settingsSavedMessage by viewModel.settingsSavedMessage.collectAsStateWithLifecycle()

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val granted = results[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            results[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        viewModel.onLocationPermissionResult(granted)
    }

    LaunchedEffect(Unit) {
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (fineGranted || coarseGranted) {
            viewModel.onLocationPermissionResult(true)
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    val destinations = listOf(
        TopLevelDestination(
            route = MenuRoute,
            label = "Beranda",
            drawerTitle = "Menu Utama Petugas",
            selectedIcon = Icons.Filled.SpaceDashboard,
            unselectedIcon = Icons.Outlined.SpaceDashboard,
            testTag = "nav_menu"
        ),
        TopLevelDestination(
            route = ScanRoute,
            label = "Scan QR",
            drawerTitle = "Pemindai QR Gerbang",
            selectedIcon = Icons.Filled.QrCodeScanner,
            unselectedIcon = Icons.Outlined.QrCodeScanner,
            testTag = "nav_scan"
        ),
        TopLevelDestination(
            route = MonitorRoute,
            label = "Statistik",
            drawerTitle = "Dasbor Admin & Saldo",
            selectedIcon = Icons.Filled.QueryStats,
            unselectedIcon = Icons.Outlined.QueryStats,
            testTag = "nav_monitor"
        ),
        TopLevelDestination(
            route = LocationRoute,
            label = "Lokasi",
            drawerTitle = "Koordinat GPS & Pos",
            selectedIcon = Icons.Filled.PinDrop,
            unselectedIcon = Icons.Outlined.PinDrop,
            testTag = "nav_location"
        ),
        TopLevelDestination(
            route = SettingsRoute,
            label = "Profil",
            drawerTitle = "Profil Petugas Lapangan",
            selectedIcon = Icons.Filled.ManageAccounts,
            unselectedIcon = Icons.Outlined.ManageAccounts,
            testTag = "nav_settings"
        )
    )

    fun navigateTo(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val requestLocationPermissions: () -> Unit = {
        locationPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    val activeDestination = destinations.find { currentDestination?.hasRoute(it.route::class) == true }
    val isOnScanScreen = currentDestination?.hasRoute(ScanRoute::class) == true

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 840.dp

        val mainScaffold: @Composable () -> Unit = {
            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                containerColor = MaterialTheme.colorScheme.background,
                topBar = {
                    if (!isOnScanScreen) {
                        TopAppBar(
                            navigationIcon = {
                                if (!isWideScreen) {
                                    IconButton(
                                        onClick = {
                                            coroutineScope.launch { drawerState.open() }
                                        },
                                        modifier = Modifier.testTag("open_side_panel_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Menu,
                                            contentDescription = "Buka Panel Bilah Samping"
                                        )
                                    }
                                }
                            },
                            title = {
                                Column {
                                    Text(
                                        text = activeDestination?.drawerTitle ?: "ParkQR Petugas",
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${config.namaPetugas} (${config.idPetugas}) • ${config.lokasiPos}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            },
                            actions = {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier
                                        .padding(end = 12.dp)
                                        .clickable { navigateTo(SettingsRoute) }
                                        .testTag("topbar_officer_profile_chip")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.ManageAccounts,
                                            contentDescription = "Profil Petugas Tersimpan",
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = config.idPetugas,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
                            )
                        )
                    }
                },
                bottomBar = {
                    if (!isWideScreen) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                            tonalElevation = 6.dp
                        ) {
                            destinations.forEach { dest ->
                                val selected = currentDestination?.hasRoute(dest.route::class) == true
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTo(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = { Text(dest.label, maxLines = 1) },
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = MenuRoute
                    ) {
                        composable<MenuRoute> {
                            OfficerMenuScreen(
                                config = config,
                                gpsReading = gpsReading,
                                locationPermissionGranted = locationPermissionGranted,
                                monitorState = monitorState,
                                sessionEvents = sessionEvents,
                                onSelectSection = viewModel::updateActiveSection,
                                onRefreshMonitor = { viewModel.refreshMonitorDashboard(silent = false) },
                                onOpenScan = { navigateTo(ScanRoute) },
                                onOpenMonitor = { navigateTo(MonitorRoute) },
                                onOpenLocation = { navigateTo(LocationRoute) },
                                onOpenSettings = { navigateTo(SettingsRoute) }
                            )
                        }

                        composable<ScanRoute> {
                            ScanScreen(
                                config = config,
                                gpsReading = gpsReading,
                                cameraPermissionGranted = cameraPermissionGranted,
                                locationPermissionGranted = locationPermissionGranted,
                                scanState = scanState,
                                onCameraPermissionResult = viewModel::onCameraPermissionResult,
                                onRequestLocationPermission = requestLocationPermissions,
                                onSelectSection = viewModel::updateActiveSection,
                                onQrDetected = viewModel::onQrDetected,
                                onManualSubmit = viewModel::submitQrScan,
                                onResetScan = viewModel::resetScanState,
                                onOpenSettings = { navigateTo(SettingsRoute) },
                                onOpenSidePanel = {
                                    coroutineScope.launch { drawerState.open() }
                                }
                            )
                        }

                        composable<MonitorRoute> {
                            MonitorScreen(
                                monitorState = monitorState,
                                activeSection = config.activeSection,
                                searchQuery = monitorSearchQuery,
                                selectedSection = selectedSection,
                                onSelectActiveSection = viewModel::updateActiveSection,
                                onSearchQueryChange = viewModel::updateMonitorSearchQuery,
                                onRefreshMonitor = { viewModel.refreshMonitorDashboard(silent = false) },
                                onSelectSection = viewModel::selectSection
                            )
                        }

                        composable<LocationRoute> {
                            LocationScreen(
                                config = config,
                                gpsReading = gpsReading,
                                locationPermissionGranted = locationPermissionGranted,
                                isSendingGps = isSendingGps,
                                lastGpsSyncMessage = lastGpsSyncMessage,
                                sessionEvents = sessionEvents,
                                onRequestLocationPermission = requestLocationPermissions,
                                onRefreshLocalGps = viewModel::refreshCurrentLocationOnly,
                                onSendLocationNow = viewModel::sendOfficerLocationNow,
                                onSelectActiveSection = viewModel::updateActiveSection,
                                onUpdateDutyProfile = viewModel::updateDutyProfile,
                                onUpdateAutoGps = viewModel::updateGpsTelemetrySettings
                            )
                        }

                        composable<SettingsRoute> {
                            SettingsScreen(
                                config = config,
                                monitorState = monitorState,
                                settingsSavedMessage = settingsSavedMessage,
                                onSaveProfile = { id, nama, pos, section, jabatan, dutyStatus ->
                                    viewModel.saveOfficerProfile(
                                        idPetugas = id,
                                        namaPetugas = nama,
                                        lokasiPos = pos,
                                        activeSection = section,
                                        jabatan = jabatan,
                                        dutyStatus = dutyStatus
                                    )
                                },
                                onTestMonitorConnection = { viewModel.refreshMonitorDashboard(silent = false) },
                                onClearSavedMessage = viewModel::clearSettingsMessage
                            )
                        }
                    }
                }
            }
        }

        if (isWideScreen) {
            PermanentNavigationDrawer(
                drawerContent = {
                    PermanentDrawerSheet(
                        modifier = Modifier.width(300.dp)
                    ) {
                        OfficerSidePanelContent(
                            config = config,
                            gpsReading = gpsReading,
                            destinations = destinations,
                            currentDestination = currentDestination,
                            onNavigate = { route -> navigateTo(route) }
                        )
                    }
                }
            ) {
                mainScaffold()
            }
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        modifier = Modifier.width(310.dp)
                    ) {
                        OfficerSidePanelContent(
                            config = config,
                            gpsReading = gpsReading,
                            destinations = destinations,
                            currentDestination = currentDestination,
                            onNavigate = { route ->
                                coroutineScope.launch { drawerState.close() }
                                navigateTo(route)
                            }
                        )
                    }
                }
            ) {
                mainScaffold()
            }
        }
    }
}

@Composable
private fun OfficerSidePanelContent(
    config: OfficerConfig,
    gpsReading: GpsReading?,
    destinations: List<TopLevelDestination>,
    currentDestination: androidx.navigation.NavDestination?,
    onNavigate: (Any) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Side Panel Header with Full-Bleed Background Illustration
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(216.dp)
                .clickable { onNavigate(SettingsRoute) }
                .testTag("side_panel_profile_header")
        ) {
            Image(
                painter = painterResource(id = R.drawable.decor_profile_studio),
                contentDescription = "Latar Profil Panel Samping",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                DeepSlate950.copy(alpha = 0.28f),
                                DeepSlate950.copy(alpha = 0.78f),
                                DeepSlate950.copy(alpha = 0.96f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = EmeraldSuccess.copy(alpha = 0.22f),
                        modifier = Modifier.border(
                            1.dp,
                            EmeraldSuccess.copy(alpha = 0.6f),
                            RoundedCornerShape(999.dp)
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
                                text = config.dutyStatus,
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldSuccess
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = DeepSlate950.copy(alpha = 0.72f)
                    ) {
                        Text(
                            text = config.idPetugas,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold
                            ),
                            color = CyanElectric,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = config.namaPetugas,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${config.jabatan} • ${config.lokasiPos}",
                        style = MaterialTheme.typography.bodySmall,
                        color = AmberWarning,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Layers,
                            contentDescription = null,
                            tint = CyanElectric,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = ParkingSections.displayLabel(config.activeSection),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    if (config.profileSavedTimestamp.isNotBlank()) {
                        Text(
                            text = "Tersimpan: ${config.profileSavedTimestamp}",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldSuccess
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "NAVIGASI PETUGAS",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
        )

        destinations.forEach { dest ->
            val selected = currentDestination?.hasRoute(dest.route::class) == true
            NavigationDrawerItem(
                selected = selected,
                onClick = { onNavigate(dest.route) },
                icon = {
                    Icon(
                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                        contentDescription = dest.drawerTitle
                    )
                },
                label = { Text(dest.drawerTitle) },
                modifier = Modifier
                    .padding(NavigationDrawerItemDefaults.ItemPadding)
                    .testTag("drawer_${dest.testTag}")
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
        Spacer(modifier = Modifier.height(12.dp))

        // Side Panel Live GPS Info Card with Background Image
        Box(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .clickable { onNavigate(LocationRoute) }
        ) {
            Image(
                painter = painterResource(id = R.drawable.mascot_petugas_tech),
                contentDescription = "Latar Status GPS",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                DeepSlate950.copy(alpha = 0.92f),
                                DeepSlate950.copy(alpha = 0.65f)
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = if (gpsReading != null) Icons.Default.GpsFixed else Icons.Default.GpsOff,
                    contentDescription = "Status GPS",
                    tint = if (gpsReading != null) EmeraldSuccess else AmberWarning
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (gpsReading != null) "GPS Aktif" else "GPS Standby",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White
                    )
                    Text(
                        text = Formatters.coordinates(gpsReading?.latitude, gpsReading?.longitude),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                        color = Color.White.copy(alpha = 0.80f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}
