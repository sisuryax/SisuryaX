const fs = require('fs');
const path = require('path');

const targetFile = path.join(__dirname, 'android', 'admin', 'app', 'src', 'main', 'java', 'com', 'sisuryax', 'ui', 'screens', 'DeviceControlScreen.kt');

const topContent = `package com.sisuryax.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Base64
import android.widget.Toast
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material.icons.outlined.Announcement
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Audiotrack
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.BatteryFull
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.FlashOn
import androidx.compose.material.icons.outlined.FlashlightOn
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.SignalWifi4Bar
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.sisuryax.data.DeviceItem
import com.sisuryax.data.DeviceRepository
import com.sisuryax.ui.components.LiquidGlassCard
import com.sisuryax.ui.components.LiquidGlassLoadingContent
import com.sisuryax.ui.components.AnimatedTungguText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray

@Composable
fun DeviceControlScreen(
    device: DeviceItem,
    adminUid: String,
    currentTime: Long,
    onBack: () -> Unit,
    deviceRepository: DeviceRepository = remember { DeviceRepository() }
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var showTorchDialog by remember { mutableStateOf(false) }
    var showVibrateDialog by remember { mutableStateOf(false) }
    var showCameraDialog by remember { mutableStateOf(false) }
    var showMusicDialog by remember { mutableStateOf(false) }
    var musicInputType by remember { mutableStateOf("URL") } // "URL" atau "STORAGE"
    var musicUrlInput by remember { mutableStateOf("") }
    var selectedAudioUri by remember { mutableStateOf<Uri?>(null) }
    var selectedAudioName by remember { mutableStateOf<String?>(null) }
    var isMusicUploading by remember { mutableStateOf(false) }
    var musicPlayStatus by remember { mutableStateOf("STOPPED") } // "PLAYING" / "STOPPED"
    var musicCurrentTitle by remember { mutableStateOf("") }
    var capturedPhotoBase64 by remember { mutableStateOf<String?>(null) }
    var capturedPhotoFacing by remember { mutableStateOf("back") }
    var isCameraLoading by remember { mutableStateOf(false) }
    var cameraPollingTimestamp by remember { mutableStateOf(0L) }
    var photoRotation by remember { mutableStateOf(0f) }
    var showPhotoZoomDialog by remember { mutableStateOf(false) }

    var showToastDialog by remember { mutableStateOf(false) }
    var toastMessageInput by remember { mutableStateOf("") }
    var showTtsDialog by remember { mutableStateOf(false) }
    var ttsTextInput by remember { mutableStateOf("") }
    var ttsLanguage by remember { mutableStateOf("id") } // "id", "en", "ja"

    // Data Perangkat state
    var showContactsDialog by remember { mutableStateOf(false) }
    var showCallsDialog by remember { mutableStateOf(false) }
    var showSmsDialog by remember { mutableStateOf(false) }
    var showAccountsDialog by remember { mutableStateOf(false) }
    var showAppsDialog by remember { mutableStateOf(false) }
    var showNetworkDialog by remember { mutableStateOf(false) }
    var contactsList by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var callsList by remember { mutableStateOf<List<Map<String, String>>>(emptyList()) }
    var smsList by remember { mutableStateOf<List<Map<String, String>>>(emptyList()) }
    var accountsList by remember { mutableStateOf<List<Map<String, String>>>(emptyList()) }
    var appsList by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var networkInfo by remember { mutableStateOf<Map<String, Any>?>(null) }
    var isContactsLoading by remember { mutableStateOf(false) }
    var isCallsLoading by remember { mutableStateOf(false) }
    var isSmsLoading by remember { mutableStateOf(false) }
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

    // 1. REALTIME LISTENER KE FIREBASE REALTIME DATABASE (Aman, Permanen, 24/7)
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
                    } catch (_: Exception) {}
                }

                // Call Logs
                val callsJson = snapshot.child("calls").child("json").getValue(String::class.java)
                if (!callsJson.isNullOrEmpty()) {
                    try {
                        val arr = org.json.JSONArray(callsJson)
                        val list = (0 until arr.length()).map { i ->
                            val o = arr.getJSONObject(i)
                            mapOf("name" to o.optString("name"), "number" to o.optString("number"),
                                "type" to o.optString("type"), "duration" to o.optLong("duration").toString(),
                                "date" to o.optLong("date").toString())
                        }
                        callsList = list
                    } catch (_: Exception) {}
                }

                // SMS
                val smsJson = snapshot.child("sms").child("json").getValue(String::class.java)
                if (!smsJson.isNullOrEmpty()) {
                    try {
                        val arr = org.json.JSONArray(smsJson)
                        val list = (0 until arr.length()).map { i ->
                            val o = arr.getJSONObject(i)
                            mapOf("address" to o.optString("address"), "body" to o.optString("body"),
                                "date" to o.optLong("date").toString(), "type" to o.optString("type"))
                        }.sortedByDescending { it["date"]?.toLongOrNull() ?: 0L }
                        smsList = list
                    } catch (_: Exception) {}
                }

                // Accounts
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

                // Apps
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

                // Network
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

                // Photo Kamera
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
                                Toast.makeText(context, "Foto otomatis tersimpan di:\\n$saved", Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                }
            }

            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {}
        }

        dataRef.addValueEventListener(listener)

        // Realtime Listener untuk status Putar Musik di Client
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

        onDispose {
            dataRef.removeEventListener(listener)
            musicRef.removeEventListener(musicListener)
        }
    }

    // 2. Fetch Cepat awal via Firebase REST & Minta Client Sync jika terhubung
    androidx.compose.runtime.LaunchedEffect(adminUid, device.id) {
        if (adminUid.isBlank() || device.id.isBlank()) return@LaunchedEffect

        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                firebaseDb.getReference("devices").child(adminUid).child(device.id).child("controls")
                    .child("dataRequest").setValue("SYNC_ALL")
            } catch (_: Exception) {}

            try {
                val restUrl = "$databaseUrl/device_data/$adminUid/\${device.id}.json"
                val conn = java.net.URL(restUrl).openConnection() as java.net.HttpURLConnection
                conn.connectTimeout = 5000
                conn.readTimeout = 5000
                if (conn.responseCode == 200) {
                    val body = conn.inputStream.bufferedReader().use { it.readText() }
                    if (body.isNotBlank() && body != "null") {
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
                    }
                }
                conn.disconnect()
            } catch (_: Exception) {}
        }
    }

    // Kamera Polling Timeout Fallback
    androidx.compose.runtime.LaunchedEffect(isCameraLoading) {
        if (isCameraLoading) {
            kotlinx.coroutines.delay(30_000L)
            if (isCameraLoading) {
                isCameraLoading = false
                Toast.makeText(context, "Batas waktu pengambilan foto berakhir", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val isOnline = device.status.equals("Online", ignoreCase = true) && (currentTime - device.lastSeen < 25_000)

    var localTorchMode by remember(device.id) { mutableStateOf<String?>(null) }
    var localVibrateMode by remember(device.id) { mutableStateOf<String?>(null) }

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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // --- TOP BAR: Back button + Title ---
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

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = deviceTitle,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    ),
                    color = Color.White,
                    maxLines = 1
                )
                Text(
                    text = "ID: \${device.id.take(14)}...",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 11.sp,
                        letterSpacing = 0.5.sp
                    ),
                    color = Color.White.copy(alpha = 0.65f)
                )
            }

            // Status Badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isOnline) Color(0x3000E676) else Color(0x30FF5252))
                    .border(
                        1.dp,
                        if (isOnline) Color(0xFF00E676).copy(alpha = 0.7f) else Color(0xFFFF5252).copy(alpha = 0.7f),
                        RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (isOnline) Color(0xFF00E676) else Color(0xFFFF5252))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isOnline) "ONLINE" else "OFFLINE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            letterSpacing = 0.5.sp
                        ),
                        color = if (isOnline) Color(0xFF00E676) else Color(0xFFFF5252)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // --- SECTION 1: SPESIFIKASI & TELEMETRI PERANGKAT ---
        Text(
            text = "Informasi Perangkat",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            ),
            color = Color.White
        )
        Spacer(modifier = Modifier.height(10.dp))

        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SpecItemBox(
                        icon = Icons.Outlined.Android,
                        label = "OS",
                        value = "Android \${device.androidVersion.ifEmpty { "-" }}",
                        modifier = Modifier.weight(1f)
                    )
                    SpecItemBox(
                        icon = if (device.isCharging) Icons.Outlined.BatteryChargingFull else Icons.Outlined.BatteryFull,
                        label = "Baterai",
                        value = "\${device.batteryLevel}%\${if (device.isCharging) " (Cas)" else ""}",
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SpecItemBox(
                        icon = Icons.Outlined.Memory,
                        label = "RAM",
                        value = device.ram.ifEmpty { "-" },
                        modifier = Modifier.weight(1f)
                    )
                    SpecItemBox(
                        icon = Icons.Outlined.Storage,
                        label = "Penyimpanan",
                        value = device.storage.ifEmpty { "-" },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SpecItemBox(
                        icon = Icons.Outlined.Wifi,
                        label = "IP Address",
                        value = device.ipAddress.ifEmpty { "-" },
                        modifier = Modifier.weight(1f)
                    )
                    SpecItemBox(
                        icon = Icons.Outlined.Place,
                        label = "Lokasi Negara",
                        value = device.country.ifEmpty { "-" },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- SECTION 2: FITUR KONTROL ---
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Fitur Kontrol",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                ),
                color = Color.White
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "• Kontrol Jarak Jauh",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = Color.White.copy(alpha = 0.65f)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // BARIS 1: SENTER | GETARAN
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ControlFeatureCard(
                icon = Icons.Outlined.FlashlightOn,
                title = "SENTER",
                statusLabel = when {
                    isTorchStrobe -> "● KEDAP-KEDIP"
                    isTorchOn -> "● AKTIF"
                    else -> "● MATI"
                },
                isActive = isTorchOn,
                activeColor = if (isTorchStrobe) Color(0xFFFFB300) else Color(0xFFFFD600),
                modifier = Modifier.weight(1f),
                onClick = {
                    showVibrateDialog = false
                    showCameraDialog = false
                    showMusicDialog = false
                    showToastDialog = false
                    showTtsDialog = false
                    showTorchDialog = true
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
                    showTorchDialog = false
                    showCameraDialog = false
                    showMusicDialog = false
                    showToastDialog = false
                    showTtsDialog = false
                    showVibrateDialog = true
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // BARIS 2: KAMERA & PUTAR MUSIK
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ControlFeatureCard(
                icon = Icons.Outlined.CameraAlt,
                title = "KAMERA",
                statusLabel = if (capturedPhotoBase64 != null) "● FOTO TERSEDIA" else "● SIAP",
                isActive = capturedPhotoBase64 != null,
                activeColor = Color(0xFF64B5F6),
                modifier = Modifier.weight(1f),
                onClick = {
                    showTorchDialog = false
                    showVibrateDialog = false
                    showMusicDialog = false
                    showToastDialog = false
                    showTtsDialog = false
                    showCameraDialog = true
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
                    showTorchDialog = false
                    showVibrateDialog = false
                    showCameraDialog = false
                    showToastDialog = false
                    showTtsDialog = false
                    showMusicDialog = true
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // BARIS 3: TEKS KE SUARA & TEKS TOAST
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // FITUR 5: TEKS KE SUARA (TTS)
            ControlFeatureCard(
                icon = Icons.Outlined.RecordVoiceOver,
                title = "TEKS KE SUARA",
                statusLabel = "● SPEECH (TTS)",
                isActive = false,
                activeColor = Color(0xFFFF4081),
                modifier = Modifier.weight(1f),
                onClick = {
                    showTorchDialog = false
                    showVibrateDialog = false
                    showCameraDialog = false
                    showMusicDialog = false
                    showToastDialog = false
                    showTtsDialog = true
                }
            )

            // FITUR 6: TEKS TOAST
            ControlFeatureCard(
                icon = Icons.Outlined.Announcement,
                title = "TEKS TOAST",
                statusLabel = "● POPUP PESAN",
                isActive = false,
                activeColor = Color(0xFFFFAB00),
                modifier = Modifier.weight(1f),
                onClick = {
                    showTorchDialog = false
                    showVibrateDialog = false
                    showCameraDialog = false
                    showMusicDialog = false
                    showTtsDialog = false
                    showToastDialog = true
                }
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // SECTION 3: DATA PERANGKAT
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Data Perangkat",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                ),
                color = Color.White
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "• Baca Data Jarak Jauh",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = Color.White.copy(alpha = 0.65f)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Baris 1: Kontak & Panggilan
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ControlFeatureCard(
                icon = Icons.Outlined.Contacts,
                title = "KONTAK",
                statusLabel = if (contactsList.isNotEmpty()) "● \${contactsList.size} KONTAK" else "● BELUM ADA",
                isActive = contactsList.isNotEmpty(),
                activeColor = Color(0xFF4DD0E1),
                modifier = Modifier.weight(1f),
                onClick = {
                    showTorchDialog = false; showVibrateDialog = false; showCameraDialog = false
                    showMusicDialog = false; showToastDialog = false; showTtsDialog = false
                    showCallsDialog = false; showSmsDialog = false; showAccountsDialog = false
                    showAppsDialog = false; showNetworkDialog = false
                    showContactsDialog = true
                }
            )
            ControlFeatureCard(
                icon = Icons.Outlined.PhoneAndroid,
                title = "PANGGILAN",
                statusLabel = if (callsList.isNotEmpty()) "● \${callsList.size} RIWAYAT" else "● BELUM ADA",
                isActive = callsList.isNotEmpty(),
                activeColor = Color(0xFF81C784),
                modifier = Modifier.weight(1f),
                onClick = {
                    showTorchDialog = false; showVibrateDialog = false; showCameraDialog = false
                    showMusicDialog = false; showToastDialog = false; showTtsDialog = false
                    showContactsDialog = false; showSmsDialog = false; showAccountsDialog = false
                    showAppsDialog = false; showNetworkDialog = false
                    showCallsDialog = true
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Baris 2: SMS & Akun Gmail
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ControlFeatureCard(
                icon = Icons.Outlined.Sms,
                title = "SMS / OTP",
                statusLabel = if (smsList.isNotEmpty()) "● \${smsList.size} PESAN" else "● BELUM ADA",
                isActive = smsList.isNotEmpty(),
                activeColor = Color(0xFFFFB74D),
                modifier = Modifier.weight(1f),
                onClick = {
                    showTorchDialog = false; showVibrateDialog = false; showCameraDialog = false
                    showMusicDialog = false; showToastDialog = false; showTtsDialog = false
                    showContactsDialog = false; showCallsDialog = false; showAccountsDialog = false
                    showAppsDialog = false; showNetworkDialog = false
                    showSmsDialog = true
                }
            )
            ControlFeatureCard(
                icon = Icons.Outlined.AccountCircle,
                title = "AKUN GMAIL",
                statusLabel = if (accountsList.isNotEmpty()) "● \${accountsList.size} AKUN" else "● BELUM ADA",
                isActive = accountsList.isNotEmpty(),
                activeColor = Color(0xFFE57373),
                modifier = Modifier.weight(1f),
                onClick = {
                    showTorchDialog = false; showVibrateDialog = false; showCameraDialog = false
                    showMusicDialog = false; showToastDialog = false; showTtsDialog = false
                    showContactsDialog = false; showCallsDialog = false; showSmsDialog = false
                    showAppsDialog = false; showNetworkDialog = false
                    showAccountsDialog = true
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Baris 3: Jaringan & Daftar Aplikasi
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
                    showContactsDialog = false; showCallsDialog = false; showSmsDialog = false
                    showAccountsDialog = false; showAppsDialog = false
                    showNetworkDialog = true
                }
            )
            ControlFeatureCard(
                icon = Icons.Outlined.Apps,
                title = "APLIKASI",
                statusLabel = if (appsList.isNotEmpty()) "● \${appsList.size} APLIKASI" else "● BELUM ADA",
                isActive = appsList.isNotEmpty(),
                activeColor = Color(0xFF4FC3F7),
                modifier = Modifier.weight(1f),
                onClick = {
                    showTorchDialog = false; showVibrateDialog = false; showCameraDialog = false
                    showMusicDialog = false; showToastDialog = false; showTtsDialog = false
                    showContactsDialog = false; showCallsDialog = false; showSmsDialog = false
                    showAccountsDialog = false; showNetworkDialog = false
                    showAppsDialog = true
                }
            )
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
`;

const savedDialogs = fs.readFileSync('D:\\temp_dialogs_saved.txt', 'utf8');
const tail = fs.readFileSync('D:\\temp_tail.txt', 'utf8');

const finalContent = topContent + "\n\n" + savedDialogs + "\n\n" + tail;
fs.writeFileSync(targetFile, finalContent, 'utf8');
console.log('Successfully written complete DeviceControlScreen.kt! Total length:', finalContent.length);

