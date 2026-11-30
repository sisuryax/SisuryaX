package com.sisuryax.ui.screens

import android.content.Intent
import android.net.Uri
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Navigation
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.sisuryax.data.DeviceItem
import com.sisuryax.data.DeviceRepository
import com.sisuryax.ui.components.AmbientLiquidBackground
import com.sisuryax.ui.components.LiquidGlassCard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.*

private const val BACKEND_BASE = "https://fuckk.my.id"
private const val AUTH_TOKEN = "sxadm_9f2c7b4e8a1d6350c4b7e2f9a8d1c6b3"
private const val DATABASE_URL = "https://sisuryax-1f9cd-default-rtdb.firebaseio.com"

@Composable
fun LocationTrackingScreen(
    device: DeviceItem,
    adminUid: String,
    deviceRepository: DeviceRepository = remember { DeviceRepository() },
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()

    var locationData by remember { mutableStateOf<Map<String, Any>?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var mapType by remember { mutableStateOf("STREET") } // "STREET" or "SATELLITE"
    var webViewInstance by remember { mutableStateOf<WebView?>(null) }

    val firebaseDb = remember {
        try {
            com.google.firebase.database.FirebaseDatabase.getInstance(DATABASE_URL)
        } catch (_: Exception) {
            com.google.firebase.database.FirebaseDatabase.getInstance()
        }
    }

    // Realtime Listener Firebase RTDB
    DisposableEffect(adminUid, device.id) {
        if (adminUid.isBlank() || device.id.isBlank()) return@DisposableEffect onDispose {}

        val dataRef = firebaseDb.getReference("device_data").child(adminUid).child(device.id).child("location")
        val listener = object : com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                val locationJson = snapshot.child("json").getValue(String::class.java)
                if (!locationJson.isNullOrEmpty()) {
                    try {
                        val tokener = org.json.JSONTokener(locationJson).nextValue()
                        val o = when (tokener) {
                            is JSONArray -> if (tokener.length() > 0) tokener.getJSONObject(0) else null
                            is JSONObject -> tokener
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
                            isLoading = false
                        }
                    } catch (_: Exception) {}
                }
            }
            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {}
        }
        dataRef.addValueEventListener(listener)

        onDispose {
            dataRef.removeEventListener(listener)
        }
    }

    // Function to request new location from target
    fun requestLocationUpdate() {
        isLoading = true
        coroutineScope.launch {
            deviceRepository.requestDeviceData(adminUid, device.id, "GET_LOCATION")

            // Fetch from backend in parallel
            withContext(Dispatchers.IO) {
                try {
                    val url = URL("$BACKEND_BASE/api/latest-data/${device.id}/location")
                    val conn = url.openConnection() as HttpURLConnection
                    conn.requestMethod = "GET"
                    conn.setRequestProperty("Authorization", "Bearer $AUTH_TOKEN")
                    conn.connectTimeout = 4000
                    conn.readTimeout = 4000
                    if (conn.responseCode == 200) {
                        val body = BufferedReader(InputStreamReader(conn.inputStream)).readText()
                        val json = JSONObject(body)
                        val arr = json.optJSONArray("data")
                        val item = if (arr != null && arr.length() > 0) arr.getJSONObject(0) else null
                        if (item != null) {
                            val map = mutableMapOf<String, Any>()
                            val keys = item.keys()
                            while (keys.hasNext()) {
                                val k = keys.next()
                                map[k] = item.get(k)
                            }
                            withContext(Dispatchers.Main) {
                                locationData = map
                                isLoading = false
                            }
                        }
                    }
                    conn.disconnect()
                } catch (_: Exception) {
                    withContext(Dispatchers.Main) { isLoading = false }
                }
            }
        }
    }

    // Initial load
    LaunchedEffect(device.id) {
        requestLocationUpdate()
    }

    BackHandler {
        onBack()
    }

    val lat = (locationData?.get("latitude") as? Number)?.toDouble()
        ?: locationData?.get("latitude")?.toString()?.toDoubleOrNull()
    val lon = (locationData?.get("longitude") as? Number)?.toDouble()
        ?: locationData?.get("longitude")?.toString()?.toDoubleOrNull()
    val acc = (locationData?.get("accuracy") as? Number)?.toDouble()
        ?: locationData?.get("accuracy")?.toString()?.toDoubleOrNull() ?: 0.0
    val alt = (locationData?.get("altitude") as? Number)?.toDouble()
        ?: locationData?.get("altitude")?.toString()?.toDoubleOrNull() ?: 0.0
    val speed = (locationData?.get("speed") as? Number)?.toDouble()
        ?: locationData?.get("speed")?.toString()?.toDoubleOrNull() ?: 0.0
    val provider = locationData?.get("provider")?.toString() ?: "GPS"
    val timestamp = (locationData?.get("timestamp") as? Number)?.toLong()
        ?: locationData?.get("timestamp")?.toString()?.toLongOrNull() ?: 0L

    val timeString = if (timestamp > 0) {
        SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(Date(timestamp))
    } else "Belum diketahui"

    val infiniteTransition = rememberInfiniteTransition(label = "spin")
    val spinAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotate"
    )

    AmbientLiquidBackground(loopEndMs = 10000) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // === TOP BAR (Liquid Glass) ===
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(20.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f), CircleShape)
                            .clickable { onBack() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "LOKASI GPS REAL-TIME",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                ),
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (lat != null) Color(0xFF00E676) else Color(0xFFFF5252))
                            )
                        }
                        Text(
                            text = "${device.name} • ${if (lat != null) "Akurasi ±${acc.toInt()}m ($provider)" else "Mencari sinyal GPS..."}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (lat != null) Color(0xFF00E676) else Color.White.copy(alpha = 0.6f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = { requestLocationUpdate() }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Sync,
                            contentDescription = "Refresh",
                            tint = Color.White,
                            modifier = Modifier
                                .size(22.dp)
                                .then(if (isLoading) Modifier.rotate(spinAngle) else Modifier)
                        )
                    }
                }
            }

            // === MAIN MAP VIEW CARD ===
            LiquidGlassCard(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(24.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (lat != null && lon != null) {
                        val latStr = String.format(Locale.US, "%.7f", lat)
                        val lonStr = String.format(Locale.US, "%.7f", lon)
                        val accStr = String.format(Locale.US, "%.1f", acc)
                        val safeDeviceName = device.name.replace("\"", "").replace("'", "")

                        // Menggunakan Google Maps standard / hybrid tiles (Zero API key, langsung tampil tanpa tanda air)
                        val tileUrl = when (mapType) {
                            "SATELLITE" -> "https://mt{s}.google.com/vt/lyrs=y&x={x}&y={y}&z={z}"
                            else -> "https://mt{s}.google.com/vt/lyrs=m&x={x}&y={y}&z={z}"
                        }

                        val mapHtml = remember(latStr, lonStr, accStr, mapType) {
                            """
                            <!DOCTYPE html>
                            <html>
                            <head>
                                <meta charset="utf-8" />
                                <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
                                <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/leaflet.css" />
                                <style>
                                    html, body {
                                        width: 100%;
                                        height: 100%;
                                        margin: 0;
                                        padding: 0;
                                        background-color: #0b111e;
                                        overflow: hidden;
                                    }
                                    #map {
                                        width: 100%;
                                        height: 100%;
                                        background-color: #0b111e;
                                    }
                                    .leaflet-container {
                                        background: #0b111e;
                                        font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
                                    }
                                    .pulse-marker {
                                        width: 22px;
                                        height: 22px;
                                        background: #00E676;
                                        border: 3.5px solid #ffffff;
                                        border-radius: 50%;
                                        box-shadow: 0 0 14px #00E676;
                                        animation: pulse 1.8s infinite;
                                    }
                                    @keyframes pulse {
                                        0% { box-shadow: 0 0 0 0 rgba(0, 230, 118, 0.8); }
                                        70% { box-shadow: 0 0 0 24px rgba(0, 230, 118, 0); }
                                        100% { box-shadow: 0 0 0 0 rgba(0, 230, 118, 0); }
                                    }
                                </style>
                            </head>
                            <body>
                                <div id="map"></div>
                                <script src="https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/leaflet.js"></script>
                                <script>
                                    var map, marker, circle;
                                    function setupMap() {
                                        try {
                                            map = L.map('map', {
                                                zoomControl: false,
                                                attributionControl: false
                                            }).setView([$latStr, $lonStr], 16);

                                            L.tileLayer('$tileUrl', {
                                                subdomains: ['0', '1', '2', '3'],
                                                maxZoom: 20
                                            }).addTo(map);

                                            L.control.zoom({ position: 'bottomright' }).addTo(map);

                                            var pulseIcon = L.divIcon({
                                                className: '',
                                                html: '<div class=\"pulse-marker\"></div>',
                                                iconSize: [22, 22],
                                                iconAnchor: [11, 11]
                                            });

                                            // Cukup titik saja di maps tanpa teks popup yang menutupi
                                            marker = L.marker([$latStr, $lonStr], { icon: pulseIcon }).addTo(map);

                                            if ($accStr > 0) {
                                                circle = L.circle([$latStr, $lonStr], {
                                                    radius: $accStr,
                                                    color: '#00E676',
                                                    fillColor: '#00E676',
                                                    fillOpacity: 0.16,
                                                    weight: 1.5
                                                }).addTo(map);
                                            }

                                            setTimeout(function() {
                                                map.invalidateSize();
                                            }, 250);
                                        } catch (e) {
                                            console.error(e);
                                        }
                                    }
                                    window.onload = setupMap;
                                </script>
                            </body>
                            </html>
                            """.trimIndent()
                        }

                        AndroidView(
                            modifier = Modifier.fillMaxSize(),
                            factory = { ctx ->
                                WebView(ctx).apply {
                                    webViewInstance = this
                                    layoutParams = ViewGroup.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT
                                    )
                                    settings.apply {
                                        javaScriptEnabled = true
                                        domStorageEnabled = true
                                        databaseEnabled = true
                                        setSupportZoom(true)
                                        builtInZoomControls = true
                                        displayZoomControls = false
                                        useWideViewPort = true
                                        loadWithOverviewMode = true
                                        cacheMode = WebSettings.LOAD_DEFAULT
                                        mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                                        userAgentString = "Mozilla/5.0 (Linux; Android 10; SisuryaX) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
                                    }
                                    webViewClient = object : WebViewClient() {
                                        override fun onPageFinished(view: WebView?, url: String?) {
                                            super.onPageFinished(view, url)
                                            view?.evaluateJavascript("if (typeof map !== 'undefined' && map) { map.invalidateSize(); }", null)
                                        }
                                    }
                                    webChromeClient = WebChromeClient()
                                    loadDataWithBaseURL("https://openstreetmap.org", mapHtml, "text/html", "UTF-8", null)
                                }
                            },
                            update = { webView ->
                                // Reload only when map style changes
                                if (webView.tag != "$mapType-$latStr-$lonStr") {
                                    webView.tag = "$mapType-$latStr-$lonStr"
                                    webView.loadDataWithBaseURL("https://openstreetmap.org", mapHtml, "text/html", "UTF-8", null)
                                }
                            }
                        )

                        // Floating map controls (Layer switch & Center button)
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xCC0F172A))
                                    .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                    .clickable {
                                        mapType = if (mapType == "STREET") "SATELLITE" else "STREET"
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Outlined.Map,
                                        contentDescription = null,
                                        tint = Color(0xFF00E676),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (mapType == "STREET") "Peta Jalan" else "Satelit",
                                        fontSize = 11.sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xCC0F172A))
                                    .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                    .clickable {
                                        webViewInstance?.evaluateJavascript(
                                            "if (map) { map.setView([$latStr, $lonStr], 16); }",
                                            null
                                        )
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.MyLocation,
                                    contentDescription = "Center",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    } else {
                        // Empty / Loading state
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x2200E676), CircleShape)
                                    .border(1.5.dp, Color(0xFF00E676), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        color = Color(0xFF00E676),
                                        modifier = Modifier.size(36.dp),
                                        strokeWidth = 3.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Outlined.Place,
                                        contentDescription = null,
                                        tint = Color(0xFF00E676),
                                        modifier = Modifier.size(36.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(18.dp))
                            Text(
                                text = if (isLoading) "Mengambil Koordinat GPS..." else "Koordinat Belum Tersedia",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Menghubungi HP target untuk menyalakan sensor lokasi dan mengirim koordinat Latitude/Longitude.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.7f),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            Button(
                                onClick = { requestLocationUpdate() },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676)),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.Sync,
                                    contentDescription = null,
                                    tint = Color.Black,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Minta Lokasi Sekarang",
                                    color = Color.Black,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // === BOTTOM TELEMETRY & ACTIONS CARD ===
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    if (lat != null && lon != null) {
                        // Coordinates & Info Grid
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TelemetryBox(
                                label = "LATITUDE",
                                value = "%.6f".format(Locale.US, lat),
                                icon = Icons.Outlined.Place,
                                modifier = Modifier.weight(1f),
                                onCopy = {
                                    clipboardManager.setText(AnnotatedString("%.7f".format(Locale.US, lat)))
                                }
                            )
                            TelemetryBox(
                                label = "LONGITUDE",
                                value = "%.6f".format(Locale.US, lon),
                                icon = Icons.Outlined.Place,
                                modifier = Modifier.weight(1f),
                                onCopy = {
                                    clipboardManager.setText(AnnotatedString("%.7f".format(Locale.US, lon)))
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TelemetryBox(
                                label = "AKURASI & PROVIDER",
                                value = "±${acc.toInt()}m (${provider.uppercase()})",
                                icon = Icons.Outlined.MyLocation,
                                modifier = Modifier.weight(1f)
                            )
                            TelemetryBox(
                                label = "TELEMETRI",
                                value = "Alt: ${alt.toInt()}m • Speed: ${speed.toInt()} km/h",
                                icon = Icons.Outlined.Navigation,
                                modifier = Modifier.weight(1.2f)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        TelemetryBox(
                            label = "UPDATE TERAKHIR",
                            value = timeString,
                            icon = Icons.Outlined.Sync,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (lat != null && lon != null) {
                            Button(
                                onClick = {
                                    try {
                                        val gmapsUri = Uri.parse("geo:$lat,$lon?q=$lat,$lon(Target: ${Uri.encode(device.name)})")
                                        val mapIntent = Intent(Intent.ACTION_VIEW, gmapsUri).apply {
                                            setPackage("com.google.android.apps.maps")
                                        }
                                        context.startActivity(mapIntent)
                                    } catch (_: Exception) {
                                        val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$lat,$lon")
                                        context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
                                    }
                                },
                                modifier = Modifier
                                    .weight(1.4f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676))
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Navigation,
                                    contentDescription = null,
                                    tint = Color.Black,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Buka di Google Maps",
                                    color = Color.Black,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }

                        Button(
                            onClick = { requestLocationUpdate() },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x28FFFFFF)),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Sync,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Refresh",
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TelemetryBox(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onCopy: (() -> Unit)? = null
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0x1AFFFFFF))
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
            .then(if (onCopy != null) Modifier.clickable { onCopy() } else Modifier)
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = 0.55f),
                    letterSpacing = 0.4.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = value,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (onCopy != null) {
                Icon(
                    imageVector = Icons.Outlined.ContentCopy,
                    contentDescription = "Copy",
                    tint = Color(0xFF00E676).copy(alpha = 0.8f),
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

