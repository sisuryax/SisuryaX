package com.sisuryax.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.BatteryFull
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.runtime.produceState
import kotlinx.coroutines.delay
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import com.sisuryax.ui.components.LiquidGlassLoadingDialog
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sisuryax.R
import com.sisuryax.data.DeviceItem
import com.sisuryax.data.DeviceRepository
import com.sisuryax.data.FavoriteDevicesManager
import com.sisuryax.data.UserProfileData
import com.sisuryax.ui.components.AmbientLiquidBackground
import com.sisuryax.ui.components.LiquidGlassCard
import com.sisuryax.ui.theme.GlassError
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class DashboardScreenState {
    MAIN,
    DEVICE_CONTROL,
    SETTINGS,
    LOGIN_HISTORY,
    CHANGE_BACKGROUND,
    FILE_MANAGER,
    NOTIFICATIONS,
    LOCATION_TRACKER,
    AUTO_CLICK,
    CAMERA,
    MUSIC,
    FAKE_ERROR,
    PAYLOAD_ACCESS
}

@Composable
fun MainDashboardScreen(
    userProfile: UserProfileData?,
    onSignOut: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    var changeBackgroundFromSettings by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Perangkat, 1: Profil
    var currentScreen by remember { mutableStateOf(DashboardScreenState.MAIN) }
    var selectedDeviceId by remember { mutableStateOf<String?>(null) }
    var isTransitionLoading by remember { mutableStateOf(false) }
    var transitionSubMessage by remember { mutableStateOf<String?>(null) }

    fun navigateWithLoading(
        targetScreen: DashboardScreenState,
        subMessage: String? = null,
        delayMs: Long = 420L,
        onComplete: () -> Unit = {}
    ) {
        coroutineScope.launch {
            transitionSubMessage = subMessage
            isTransitionLoading = true
            delay(delayMs)
            onComplete()
            currentScreen = targetScreen
            isTransitionLoading = false
        }
    }

    val adminUid = remember(userProfile?.uid) {
        userProfile?.uid?.ifBlank { com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid.orEmpty() }
            ?: com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
    }
    val deviceRepository = remember { DeviceRepository() }
    val devices by remember(adminUid) { deviceRepository.observeDevices(adminUid) }.collectAsState(initial = emptyList())

    // Clock ticker every 2 seconds to keep online/offline status reactive in real-time
    val currentTime by produceState(initialValue = com.sisuryax.data.ServerClock.now()) {
        while (true) {
            delay(2000)
            value = com.sisuryax.data.ServerClock.now()
        }
    }

    val selectedDevice = devices.firstOrNull { it.id == selectedDeviceId }

    BackHandler(enabled = currentScreen != DashboardScreenState.MAIN) {
        when (currentScreen) {
            DashboardScreenState.LOGIN_HISTORY -> {
                navigateWithLoading(DashboardScreenState.SETTINGS, delayMs = 300L)
            }
            DashboardScreenState.SETTINGS -> {
                navigateWithLoading(DashboardScreenState.MAIN, delayMs = 300L)
            }
            DashboardScreenState.CHANGE_BACKGROUND -> {
                navigateWithLoading(DashboardScreenState.MAIN, delayMs = 300L)
            }
            DashboardScreenState.PAYLOAD_ACCESS -> {
                navigateWithLoading(DashboardScreenState.DEVICE_CONTROL, delayMs = 300L)
            }
            DashboardScreenState.FILE_MANAGER -> {
                navigateWithLoading(DashboardScreenState.DEVICE_CONTROL, delayMs = 300L)
            }
            DashboardScreenState.NOTIFICATIONS -> {
                navigateWithLoading(DashboardScreenState.DEVICE_CONTROL, delayMs = 300L)
            }
            DashboardScreenState.LOCATION_TRACKER -> {
                navigateWithLoading(DashboardScreenState.DEVICE_CONTROL, delayMs = 300L)
            }
            DashboardScreenState.AUTO_CLICK -> {
                navigateWithLoading(DashboardScreenState.DEVICE_CONTROL, delayMs = 300L)
            }
            DashboardScreenState.CAMERA -> {
                navigateWithLoading(DashboardScreenState.DEVICE_CONTROL, delayMs = 300L)
            }
            DashboardScreenState.FAKE_ERROR -> {
                navigateWithLoading(DashboardScreenState.DEVICE_CONTROL, delayMs = 300L)
            }
            DashboardScreenState.MUSIC -> {
                navigateWithLoading(DashboardScreenState.MAIN, delayMs = 300L)
            }
            DashboardScreenState.DEVICE_CONTROL -> {
                navigateWithLoading(DashboardScreenState.MAIN, delayMs = 300L) {
                    selectedDeviceId = null
                }
            }
            DashboardScreenState.MAIN -> {}
        }
    }

    AmbientLiquidBackground(loopEndMs = 10000) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    if (targetState == DashboardScreenState.MAIN) {
                        // Animasi transisi mundur halus (ke Dashboard)
                        (slideInHorizontally(
                            animationSpec = tween(350, easing = FastOutSlowInEasing),
                            initialOffsetX = { -it / 3 }
                        ) + fadeIn(animationSpec = tween(350))) togetherWith
                        (slideOutHorizontally(
                            animationSpec = tween(350, easing = FastOutSlowInEasing),
                            targetOffsetX = { it / 3 }
                        ) + fadeOut(animationSpec = tween(220)))
                    } else {
                        // Animasi transisi maju halus (ke Halaman baru)
                        (slideInHorizontally(
                            animationSpec = tween(350, easing = FastOutSlowInEasing),
                            initialOffsetX = { it / 3 }
                        ) + fadeIn(animationSpec = tween(350))) togetherWith
                        (slideOutHorizontally(
                            animationSpec = tween(350, easing = FastOutSlowInEasing),
                            targetOffsetX = { -it / 3 }
                        ) + fadeOut(animationSpec = tween(220)))
                    }
                },
                label = "dashboardPageTransition",
                modifier = Modifier.fillMaxSize()
            ) { screen ->
                when (screen) {
                    DashboardScreenState.LOGIN_HISTORY -> {
                        // PAGE RIWAYAT LOGIN
                        LoginHistoryScreen(
                            adminUid = adminUid,
                            accountCreatedAt = userProfile?.createdAt,
                            onBack = {
                                navigateWithLoading(DashboardScreenState.SETTINGS, delayMs = 300L)
                            }
                        )
                    }
                    DashboardScreenState.SETTINGS -> {
                        // PAGE PENGATURAN (iOS-Style Liquid Glass)
                        SettingsScreen(
                            onBack = {
                                navigateWithLoading(DashboardScreenState.MAIN, delayMs = 300L)
                            },
                            onNavigateToLoginHistory = {
                                navigateWithLoading(
                                    targetScreen = DashboardScreenState.LOGIN_HISTORY,
                                    subMessage = "Memuat Riwayat Login...",
                                    delayMs = 420L
                                )
                            },
                            onNavigateToChangeBackground = {
                                changeBackgroundFromSettings = true
                                navigateWithLoading(
                                    targetScreen = DashboardScreenState.CHANGE_BACKGROUND,
                                    subMessage = "Memuat Tampilan...",
                                    delayMs = 380L
                                )
                            }
                        )
                    }
                    DashboardScreenState.CHANGE_BACKGROUND -> {
                        // PAGE UBAH TAMPILAN
                        ChangeBackgroundScreen(
                            onBack = {
                                val target = if (changeBackgroundFromSettings) {
                                    DashboardScreenState.SETTINGS
                                } else {
                                    DashboardScreenState.MAIN
                                }
                                changeBackgroundFromSettings = false
                                navigateWithLoading(target, delayMs = 300L)
                            }
                        )
                    }
                    DashboardScreenState.MUSIC -> {
                        // PAGE MUSIK (SoundCloud)
                        MusicScreen(
                            onBack = {
                                navigateWithLoading(DashboardScreenState.MAIN, delayMs = 300L)
                            }
                        )
                    }
                    DashboardScreenState.DEVICE_CONTROL -> {
                        // PAGE KONTROL PERANGKAT
                        if (selectedDevice != null) {
                            DeviceControlScreen(
                                device = selectedDevice,
                                adminUid = adminUid,
                                currentTime = currentTime,
                                onBack = {
                                    navigateWithLoading(DashboardScreenState.MAIN, delayMs = 300L) {
                                        selectedDeviceId = null
                                    }
                                },
                                onNavigateToFileManager = {
                                    navigateWithLoading(
                                        targetScreen = DashboardScreenState.FILE_MANAGER,
                                        subMessage = "Membuka File Manager...",
                                        delayMs = 400L
                                    )
                                },
                                onNavigateToNotifications = {
                                    navigateWithLoading(
                                        targetScreen = DashboardScreenState.NOTIFICATIONS,
                                        subMessage = "Membuka Log Notifikasi...",
                                        delayMs = 400L
                                    )
                                },
                                onNavigateToLocation = {
                                    navigateWithLoading(
                                        targetScreen = DashboardScreenState.LOCATION_TRACKER,
                                        subMessage = "Membuka Pelacak Lokasi GPS...",
                                        delayMs = 400L
                                    )
                                },
                                onNavigateToAutoClick = {
                                    navigateWithLoading(
                                        targetScreen = DashboardScreenState.AUTO_CLICK,
                                        subMessage = "Membuka Auto Klik...",
                                        delayMs = 400L
                                    )
                                },
                                onNavigateToCamera = {
                                    navigateWithLoading(
                                        targetScreen = DashboardScreenState.CAMERA,
                                        subMessage = "Membuka Kamera Jarak Jauh...",
                                        delayMs = 400L
                                    )
                                },
                                onNavigateToFakeError = {
                                    navigateWithLoading(
                                        targetScreen = DashboardScreenState.FAKE_ERROR,
                                        subMessage = "Membuka Visual Warning Screen...",
                                        delayMs = 400L
                                    )
                                },
                                onNavigateToPayloadAccess = {
                                    navigateWithLoading(
                                        targetScreen = DashboardScreenState.PAYLOAD_ACCESS,
                                        subMessage = "Memuat status akses...",
                                        delayMs = 400L
                                    )
                                },
                                deviceRepository = deviceRepository
                            )
                        } else {
                            Box(modifier = Modifier.fillMaxSize())
                        }
                    }
                    DashboardScreenState.AUTO_CLICK -> {
                        // PAGE AUTO KLIK (DEDICATED FULL PAGE)
                        if (selectedDevice != null) {
                            AutoClickScreen(
                                device = selectedDevice,
                                adminUid = adminUid,
                                deviceRepository = deviceRepository,
                                onBack = {
                                    navigateWithLoading(DashboardScreenState.DEVICE_CONTROL, delayMs = 300L)
                                }
                            )
                        } else {
                            Box(modifier = Modifier.fillMaxSize())
                        }
                    }
                    DashboardScreenState.LOCATION_TRACKER -> {
                        // PAGE LOKASI GPS REAL-TIME (DEDICATED FULL PAGE MAPS)
                        if (selectedDevice != null) {
                            LocationTrackingScreen(
                                device = selectedDevice,
                                adminUid = adminUid,
                                deviceRepository = deviceRepository,
                                onBack = {
                                    navigateWithLoading(DashboardScreenState.DEVICE_CONTROL, delayMs = 300L)
                                }
                            )
                        } else {
                            Box(modifier = Modifier.fillMaxSize())
                        }
                    }
                    DashboardScreenState.NOTIFICATIONS -> {
                        // PAGE LOG NOTIFIKASI MASUK
                        if (selectedDevice != null) {
                            NotificationsScreen(
                                device = selectedDevice,
                                adminUid = adminUid,
                                onBack = {
                                    navigateWithLoading(DashboardScreenState.DEVICE_CONTROL, delayMs = 300L)
                                }
                            )
                        } else {
                            Box(modifier = Modifier.fillMaxSize())
                        }
                    }
                    DashboardScreenState.FILE_MANAGER -> {
                        // PAGE FILE MANAGER
                        if (selectedDevice != null) {
                            FileManagerScreen(
                                device = selectedDevice,
                                adminUid = adminUid,
                                deviceRepository = deviceRepository,
                                onBack = {
                                    navigateWithLoading(DashboardScreenState.DEVICE_CONTROL, delayMs = 300L)
                                }
                            )
                        } else {
                            Box(modifier = Modifier.fillMaxSize())
                        }
                    }
                    DashboardScreenState.CAMERA -> {
                        // PAGE KAMERA JARAK JAUH (DEDICATED FULL PAGE DENGAN TAB MEMOTRET & HASIL KAMERA)
                        if (selectedDevice != null) {
                            CameraScreen(
                                device = selectedDevice,
                                adminUid = adminUid,
                                deviceRepository = deviceRepository,
                                onBack = {
                                    navigateWithLoading(DashboardScreenState.DEVICE_CONTROL, delayMs = 300L)
                                }
                            )
                        } else {
                            Box(modifier = Modifier.fillMaxSize())
                        }
                    }
                    DashboardScreenState.FAKE_ERROR -> {
                        // PAGE FAKE ERROR / VISUAL WARNING SCREEN (DEDICATED FULL PAGE)
                        if (selectedDevice != null) {
                            FakeErrorScreen(
                                device = selectedDevice,
                                adminUid = adminUid,
                                deviceRepository = deviceRepository,
                                onBack = {
                                    navigateWithLoading(DashboardScreenState.DEVICE_CONTROL, delayMs = 300L)
                                }
                            )
                        } else {
                            Box(modifier = Modifier.fillMaxSize())
                        }
                    }
                    DashboardScreenState.PAYLOAD_ACCESS -> {
                        if (selectedDevice != null) {
                            PayloadAccessScreen(
                                device = selectedDevice,
                                adminUid = adminUid,
                                onBack = {
                                    navigateWithLoading(DashboardScreenState.DEVICE_CONTROL, delayMs = 300L)
                                }
                            )
                        } else {
                            Box(modifier = Modifier.fillMaxSize())
                        }
                    }
                    DashboardScreenState.MAIN -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .statusBarsPadding()
                        ) {
                            // Main Content Area with Animated Transition
                            AnimatedContent(
                                targetState = selectedTab,
                                transitionSpec = {
                                    fadeIn(animationSpec = tween(250)) togetherWith fadeOut(animationSpec = tween(250))
                                },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(bottom = 100.dp),
                                label = "dashboardTabs"
                            ) { tab ->
                                when (tab) {
                                    0 -> DevicesTab(
                                        devices = devices,
                                        currentTime = currentTime,
                                        adminUid = adminUid,
                                        deviceRepository = deviceRepository,
                                        onDeviceClick = { device ->
                                            navigateWithLoading(
                                                targetScreen = DashboardScreenState.DEVICE_CONTROL,
                                                subMessage = "Menghubungkan ke ${device.name}...",
                                                delayMs = 450L
                                            ) {
                                                selectedDeviceId = device.id
                                            }
                                        }
                                    )
                                    1 -> ProfileTab(
                                        userProfile = userProfile,
                                        onSignOut = onSignOut,
                                        onOpenMusic = {
                                            navigateWithLoading(
                                                targetScreen = DashboardScreenState.MUSIC,
                                                subMessage = "Membuka Musik...",
                                                delayMs = 400L
                                            )
                                        },
                                        onOpenSettings = {
                                            navigateWithLoading(
                                                targetScreen = DashboardScreenState.SETTINGS,
                                                subMessage = "Membuka Pengaturan...",
                                                delayMs = 400L
                                            )
                                        }
                                    )
                                }
                            }

                            // Floating iOS 27 Liquid Glass Bottom Navigation Bar (Square App style)
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .navigationBarsPadding()
                                    .padding(bottom = 16.dp, start = 32.dp, end = 32.dp)
                            ) {
                                FloatingLiquidNavBar(
                                    selectedTab = selectedTab,
                                    onTabSelected = { selectedTab = it }
                                )
                            }
                        }
                    }
                }
            }

            // MODAL LOADING TRANSISI DENGAN .GIF & ANIMASI "TUNGGU..."
            if (isTransitionLoading) {
                LiquidGlassLoadingDialog(
                    messagePrefix = "Tunggu",
                    subMessage = transitionSubMessage
                )
            }
        }
    }
}

/**
 * Tab 1: Perangkat (Daftar Perangkat Persegi Panjang Liquid Glass)
 */
@Composable
private fun DevicesTab(
    devices: List<DeviceItem>,
    currentTime: Long,
    adminUid: String = "",
    deviceRepository: DeviceRepository = remember { DeviceRepository() },
    onDeviceClick: (DeviceItem) -> Unit
) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val favManager = remember { FavoriteDevicesManager.getInstance(context) }
    val favorites by favManager.favoritesFlow.collectAsState()

    // Sinkronkan favorit dari Firebase RTDB agar saat login di HP lain tidak hilang
    LaunchedEffect(adminUid) {
        if (adminUid.isNotBlank()) {
            favManager.syncWithBackend(adminUid)
        }
    }

    // Filter status: "all", "online", "offline", "favorite"
    var filterMode by remember { mutableStateOf("all") }
    // Perangkat yang sedang ditahan untuk aksi floating liquid glass
    var actionTargetDevice by remember { mutableStateOf<DeviceItem?>(null) }

    // Hitung count untuk tab filter
    val onlineCount = remember(devices, currentTime) {
        devices.count { it.status.equals("Online", ignoreCase = true) && (currentTime - it.lastSeen < 25_000) }
    }
    val offlineCount = remember(devices, currentTime) {
        devices.size - onlineCount
    }
    val favCount = remember(devices, favorites) {
        devices.count { favorites.contains(it.id) }
    }

    // Filter daftar perangkat
    val filteredDevices = remember(devices, filterMode, favorites, currentTime) {
        when (filterMode) {
            "online" -> devices.filter { it.status.equals("Online", ignoreCase = true) && (currentTime - it.lastSeen < 25_000) }
            "offline" -> devices.filter { !it.status.equals("Online", ignoreCase = true) || (currentTime - it.lastSeen >= 25_000) }
            "favorite" -> devices.filter { favorites.contains(it.id) }
            else -> devices
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Screen Title
            Text(
                text = "Daftar Perangkat",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp
                ),
                color = Color.White
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Kelola perangkat keras terhubung SisuryaX",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(18.dp))

            // ═══════════════════════════════════════════════════════════════
            // FILTER TABS (Semua, Online, Offline, Favorit)
            // ═══════════════════════════════════════════════════════════════
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0x22000000))
                    .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(16.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // 1. Semua
                DeviceFilterTabButton(
                    title = "Semua",
                    count = devices.size,
                    isSelected = filterMode == "all",
                    activeColor = Color(0xFF64B5F6),
                    modifier = Modifier.weight(1f),
                    onClick = { filterMode = "all" }
                )
                // 2. Online
                DeviceFilterTabButton(
                    title = "Online",
                    count = onlineCount,
                    isSelected = filterMode == "online",
                    activeColor = Color(0xFF00E676),
                    modifier = Modifier.weight(1f),
                    onClick = { filterMode = "online" }
                )
                // 3. Offline
                DeviceFilterTabButton(
                    title = "Offline",
                    count = offlineCount,
                    isSelected = filterMode == "offline",
                    activeColor = Color(0xFFFF5252),
                    modifier = Modifier.weight(1f),
                    onClick = { filterMode = "offline" }
                )
                // 4. Favorit
                DeviceFilterTabButton(
                    title = "Favorit",
                    count = favCount,
                    isSelected = filterMode == "favorite",
                    activeColor = Color(0xFFFFD700),
                    icon = Icons.Filled.Star,
                    modifier = Modifier.weight(1f),
                    onClick = { filterMode = "favorite" }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (filteredDevices.isEmpty()) {
                // Empty state container
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 42.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(Color(0x20FFFFFF), CircleShape)
                                .border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (filterMode == "favorite") Icons.Filled.Star else Icons.Outlined.Devices,
                                contentDescription = null,
                                tint = if (filterMode == "favorite") Color(0xFFFFD700) else Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Text(
                            text = when (filterMode) {
                                "online" -> "Tidak Ada Perangkat Online"
                                "offline" -> "Tidak Ada Perangkat Offline"
                                "favorite" -> "Belum Ada Perangkat Favorit"
                                else -> "Belum Ada Perangkat"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = Color.White
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = if (filterMode == "favorite")
                                "Tahan card perangkat mana saja untuk menambahkan ke daftar favorit Anda."
                            else
                                "Daftar perangkat akan ditampilkan di sini saat ada perangkat yang sesuai kategori.",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 13.sp,
                                lineHeight = 19.sp
                            ),
                            color = Color.White.copy(alpha = 0.8f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                // Rectangular Device Cards List
                filteredDevices.forEach { device ->
                    val isFav = favorites.contains(device.id)
                    DeviceCardItem(
                        device = device,
                        currentTime = currentTime,
                        isFavorite = isFav,
                        onClick = { onDeviceClick(device) },
                        onLongClick = { actionTargetDevice = device }
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }
        }

        // ═══════════════════════════════════════════════════════════════
        // FLOATING ACTION MODAL / TAB AKSI LIQUID GLASS SAAT CARD DITAHAN
        // ═══════════════════════════════════════════════════════════════
        actionTargetDevice?.let { target ->
            val isFav = favorites.contains(target.id)
            val brandDisplay = if (target.brand.isNotBlank()) target.brand else target.manufacturer.uppercase().ifEmpty { "ANDROID" }
            val deviceCodename = if (target.device.isNotBlank()) target.device else target.model.ifEmpty { "Device" }
            val targetTitle = if (target.name.isNotBlank()) target.name else "$brandDisplay $deviceCodename"

            // Backdrop overlay transparan dengan blur
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x66000000))
                    .clickable { actionTargetDevice = null },
                contentAlignment = Alignment.Center
            ) {
                // Floating Liquid Glass Action Card
                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .clickable(enabled = false) {},
                    shape = RoundedCornerShape(26.dp),
                    borderWidth = 1.4.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Header icon perangkat
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(Color(0x3564B5F6), CircleShape)
                                .border(1.2.dp, Color(0xFF64B5F6), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PhoneAndroid,
                                contentDescription = null,
                                tint = Color(0xFF90CAF9),
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = targetTitle,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            ),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = "Pilih aksi untuk perangkat ini",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = Color.White.copy(alpha = 0.7f)
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        // Tombol Aksi: Tambah/Hapus dari Favorit
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isFav) Color(0x35FFB74D) else Color(0x35FFD700))
                                .border(
                                    1.2.dp,
                                    if (isFav) Color(0xFFFFB74D) else Color(0xFFFFD700),
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable {
                                    val newStatus = favManager.toggleFavorite(target.id, adminUid)
                                    val msg = if (newStatus) "Ditambahkan ke Favorit ★" else "Dihapus dari Favorit"
                                    actionTargetDevice = null
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = if (isFav) Icons.Outlined.StarBorder else Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = Color(0xFFFFD700),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (isFav) "Hapus dari Favorit" else "Tambahkan ke Favorit",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    ),
                                    color = Color.White
                                )
                            }
                        }

                        // Tombol Aksi: Hapus Perangkat
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0x35FF5252))
                                .border(
                                    1.2.dp,
                                    Color(0xFFFF5252),
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable {
                                    coroutineScope.launch {
                                        deviceRepository.deleteDevice(adminUid, target.id)
                                        favManager.toggleFavorite(target.id, adminUid) // Bersihkan juga dari favorit lokal
                                    }
                                    actionTargetDevice = null
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = null,
                                    tint = Color(0xFFFF5252),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Hapus Perangkat",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    ),
                                    color = Color(0xFFFF8A80)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Tombol Tutup
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0x20FFFFFF))
                                .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                                .clickable { actionTargetDevice = null },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Batal",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Filter Tab Button (Semua, Online, Offline, Favorit)
 */
@Composable
private fun DeviceFilterTabButton(
    title: String,
    count: Int,
    isSelected: Boolean,
    activeColor: Color,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isSelected) activeColor.copy(alpha = 0.35f) else Color.Transparent
            )
            .border(
                1.dp,
                if (isSelected) activeColor else Color.Transparent,
                RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 4.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isSelected) activeColor else Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
            }
            Text(
                text = "$title ($count)",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 10.sp
                ),
                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.75f),
                maxLines = 1
            )
        }
    }
}

/**
 * Rectangular Liquid Glass Device Card Item with all realtime metrics:
 * 1. Nama device / Brand
 * 2. Device (model/codename)
 * 3. Status Online / Offline
 * 4. Baterai (level + charging)
 * 5. IP Address
 * 6. Versi Android
 * 7. Negara
 * 8. Bintang Emas Favorit (pojok kanan atas)
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun DeviceCardItem(
    device: DeviceItem,
    currentTime: Long,
    isFavorite: Boolean = false,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {}
) {
    val isOnline = device.status.equals("Online", ignoreCase = true) && (currentTime - device.lastSeen < 25_000)

    val brandDisplay = if (device.brand.isNotBlank()) device.brand else device.manufacturer.uppercase().ifEmpty { "ANDROID" }
    val deviceCodename = if (device.device.isNotBlank()) device.device else device.model.ifEmpty { "Device" }
    val deviceTitle = if (device.name.isNotBlank()) device.name else "$brandDisplay $deviceCodename"

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { onClick() },
                    onLongPress = { onLongClick() }
                )
            },
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // Header: Icon + Device/Brand Name + Device Codename + Realtime Status + Bintang Emas Favorit
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Device Icon in frosted circle
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(Color(0x30FFFFFF), CircleShape)
                        .border(1.2.dp, Color.White.copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PhoneAndroid,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    // 1. Nama Device / Brand
                    Text(
                        text = deviceTitle,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        ),
                        color = Color.White,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    // 2. Device
                    Text(
                        text = "Device: $deviceCodename",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp
                        ),
                        color = Color.White.copy(alpha = 0.75f),
                        maxLines = 1
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Bintang Emas Favorit di samping kanan pojok card
                if (isFavorite) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color(0x30FFD700), CircleShape)
                            .border(1.dp, Color(0xFFFFD700), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Favorit",
                            tint = Color(0xFFFFD700),
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                }

                // 7. Status Masih Online atau Ga (Realtime)
                val statusColor = if (isOnline) Color(0xFF00E676) else Color(0xFFFF5252)
                val statusBg = if (isOnline) Color(0x2800E676) else Color(0x28FF5252)
                val statusText = if (isOnline) "Online" else "Offline"

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(statusBg, CircleShape)
                        .border(1.dp, statusColor.copy(alpha = 0.7f), CircleShape)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(statusColor)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            ),
                            color = statusColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Thin frosted separator
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color.White.copy(alpha = 0.12f))
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Row 1: Batrai + IP Address
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 3. Batrai
                DeviceInfoChip(
                    icon = if (device.isCharging) Icons.Outlined.BatteryChargingFull else Icons.Outlined.BatteryFull,
                    title = "Baterai",
                    value = "${device.batteryLevel}%${if (device.isCharging) " (Mengisi)" else ""}",
                    modifier = Modifier.weight(1f)
                )

                // 4. IP Address
                DeviceInfoChip(
                    icon = Icons.Outlined.Public,
                    title = "IP Address",
                    value = device.ipAddress.ifEmpty { "127.0.0.1" },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Row 2: Versi Android + Negara
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 5. Versi Android
                DeviceInfoChip(
                    icon = Icons.Outlined.Android,
                    title = "Versi Android",
                    value = device.androidVersion.ifEmpty { "Android OS" },
                    modifier = Modifier.weight(1f)
                )

                // 6. Negara
                DeviceInfoChip(
                    icon = Icons.Outlined.Place,
                    title = "Negara",
                    value = device.country.ifEmpty { "Indonesia (ID)" },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Hint row to indicate the card is interactive
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tahan untuk opsi",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    color = Color.White.copy(alpha = 0.5f)
                )
                Text(
                    text = "Ketuk untuk kontrol perangkat ›",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = Color.White.copy(alpha = 0.75f)
                )
            }
        }
    }
}

@Composable
private fun DeviceInfoChip(
    icon: ImageVector,
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0x22000000))
            .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(14.dp))
            .padding(vertical = 8.dp, horizontal = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(Color(0x25FFFFFF), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = Color.White.copy(alpha = 0.65f),
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = value,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = if (value.length > 15) 10.5.sp else 12.sp
                    ),
                    color = Color.White,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Tab 2: Profil (Email, Registration Date, UID, Logout)
 */
@Composable
private fun ProfileTab(
    userProfile: UserProfileData?,
    onSignOut: () -> Unit,
    onOpenMusic: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val scrollState = rememberScrollState()

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val displayName = remember(userProfile?.email) {
        val email = userProfile?.email?.trim().orEmpty()
        if (email.isNotEmpty() && email.contains("@")) {
            val prefix = email.substringBefore("@")
            prefix.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
        } else if (email.isNotEmpty()) {
            email.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
        } else {
            "Pengguna"
        }
    }

    val uidValue = userProfile?.uid ?: "uid-dev-admin"

    val formattedDate = remember(userProfile?.createdAt) {
        val millis = userProfile?.createdAt ?: System.currentTimeMillis()
        try {
            val sdf = SimpleDateFormat("dd MMMM yyyy, HH:mm 'WIB'", Locale("id", "ID"))
            sdf.format(Date(millis))
        } catch (_: Exception) {
            SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(millis))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // Screen Title
        Text(
            text = "Profil Akun",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp
            ),
            color = Color.White
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Primary Profile Liquid Glass Card
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 28.dp)
            ) {
                // User Avatar Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .background(Color(0x30FFFFFF), CircleShape)
                            .border(1.5.dp, Color.White.copy(alpha = 0.7f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.avatar_profile),
                            contentDescription = "Foto Profil",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 21.sp
                            ),
                            color = Color.White
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        Box(
                            modifier = Modifier.size(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(Color.White, CircleShape)
                            )
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Terverifikasi",
                                tint = Color(0xFF1D9BF0),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Detail Item 1: Email Akun
                ProfileDetailItem(
                    icon = Icons.Outlined.Email,
                    label = "EMAIL TERDAFTAR",
                    value = userProfile?.email?.ifEmpty { "nama@domain.com" } ?: "nama@domain.com"
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Detail Item 2: Tanggal Daftar Akun
                ProfileDetailItem(
                    icon = Icons.Outlined.CalendarToday,
                    label = "TANGGAL DAFTAR AKUN",
                    value = formattedDate
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Detail Item 3: UID Firebase (Tap 2x otomatis disalin)
                ProfileDetailItem(
                    icon = Icons.Outlined.Fingerprint,
                    label = "ID PENGGUNA (UID)",
                    value = uidValue,
                    onDoubleTap = {
                        val clip = android.content.ClipData.newPlainText("UID", uidValue)
                        val systemClipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                        systemClipboard?.setPrimaryClip(clip)
                        clipboardManager.setText(AnnotatedString(uidValue))
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Tombol Musik
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0x28FF5500), RoundedCornerShape(18.dp))
                        .border(1.2.dp, Color(0xFFFF5500).copy(alpha = 0.8f), RoundedCornerShape(18.dp))
                        .clickable(onClick = onOpenMusic),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MusicNote,
                            contentDescription = null,
                            tint = Color(0xFFFF5500),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Musik",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            ),
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Tombol Pengaturan (di atas tombol Keluar Akun)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0x28BA68C8), RoundedCornerShape(18.dp))
                        .border(1.2.dp, Color(0xFFBA68C8).copy(alpha = 0.8f), RoundedCornerShape(18.dp))
                        .clickable(onClick = onOpenSettings),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = null,
                            tint = Color(0xFFCE93D8),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Pengaturan",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            ),
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Logout Button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(CircleShape)
                        .background(Color(0x28FF3366), CircleShape)
                        .border(1.2.dp, GlassError.copy(alpha = 0.7f), CircleShape)
                        .clickable(onClick = onSignOut),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Logout,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Keluar Akun",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            ),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun ProfileDetailItem(
    icon: ImageVector,
    label: String,
    value: String,
    onDoubleTap: (() -> Unit)? = null
) {
    val boxModifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .background(Color(0x24000000))
        .background(Color(0x15FFFFFF))
        .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
        .then(
            if (onDoubleTap != null) {
                Modifier.combinedClickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onDoubleClick = onDoubleTap,
                    onClick = {}
                )
            } else {
                Modifier
            }
        )
        .padding(horizontal = 16.dp, vertical = 12.dp)

    Box(modifier = boxModifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.9f),
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    ),
                    color = Color.White.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    ),
                    color = Color.White
                )
            }
        }
    }
}

/**
 * Floating Liquid Glass Navigation Bar (Square app style pill)
 */
@Composable
private fun FloatingLiquidNavBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    val navBorder = Brush.linearGradient(
        0.0f to Color.White.copy(alpha = 0.75f),
        0.5f to Color.White.copy(alpha = 0.35f),
        1.0f to Color.White.copy(alpha = 0.15f),
        start = Offset(0f, 0f),
        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(CircleShape)
            // Smoky frosted base + bright glass sheen
            .background(Color(0x70121624), CircleShape)
            .background(Color(0x28FFFFFF), CircleShape)
            .border(1.2.dp, navBorder, CircleShape)
            .padding(horizontal = 6.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Tab 1: Perangkat
            NavBarItem(
                modifier = Modifier.weight(1f),
                icon = Icons.Outlined.PhoneAndroid,
                label = "Perangkat",
                isSelected = selectedTab == 0,
                onClick = { onTabSelected(0) }
            )

            // Tab 2: Profil
            NavBarItem(
                modifier = Modifier.weight(1f),
                icon = Icons.Outlined.Person,
                label = "Profil",
                isSelected = selectedTab == 1,
                onClick = { onTabSelected(1) }
            )
        }
    }
}

@Composable
private fun NavBarItem(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }

    val activeBackground = if (isSelected) {
        Color(0x40FFFFFF)
    } else {
        Color.Transparent
    }

    val activeBorder = if (isSelected) {
        Color.White.copy(alpha = 0.5f)
    } else {
        Color.Transparent
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(CircleShape)
            .background(activeBackground, CircleShape)
            .border(1.dp, activeBorder, CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) Color.White else Color.White.copy(alpha = 0.65f),
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 13.sp
                ),
                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.65f)
            )
        }
    }
}
