package com.sisuryax.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sisuryax.data.DeviceItem
import com.sisuryax.ui.components.AmbientLiquidBackground
import com.sisuryax.ui.components.LiquidGlassCard
import com.sisuryax.ui.components.LiquidGlassLoadingDialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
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

private data class NotificationItem(
    val packageName: String,
    val appName: String,
    val title: String,
    val text: String,
    val subText: String,
    val timestamp: Long,
    val isOffline: Boolean
)

private const val BACKEND_BASE = "https://fuckk.my.id"
private const val AUTH_TOKEN = "sxadm_9f2c7b4e8a1d6350c4b7e2f9a8d1c6b3"

@Composable
fun NotificationsScreen(
    device: DeviceItem,
    adminUid: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()

    var notifications by remember { mutableStateOf<List<NotificationItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }

    fun clearAllNotifications() {
        coroutineScope.launch {
            isLoading = true
            withContext(Dispatchers.IO) {
                try {
                    // 1. Hapus di Backend memory cache
                    val url = URL("$BACKEND_BASE/api/latest-data/${device.id}/notifications")
                    val conn = url.openConnection() as HttpURLConnection
                    conn.requestMethod = "DELETE"
                    conn.setRequestProperty("Authorization", "Bearer $AUTH_TOKEN")
                    conn.connectTimeout = 5000
                    conn.readTimeout = 5000
                    conn.responseCode
                    conn.disconnect()
                } catch (_: Exception) {}

                // 2. Kirim sinyal ke target device via DeviceRepository agar menghapus file storage offline-nya juga
                try {
                    val repo = com.sisuryax.data.DeviceRepository()
                    repo.clearNotifications(adminUid, device.id)
                } catch (_: Exception) {}
            }
            notifications = emptyList()
            isLoading = false
        }
    }

    fun fetchNotifications() {
        coroutineScope.launch {
            isLoading = true
            withContext(Dispatchers.IO) {
                try {
                    val url = URL("$BACKEND_BASE/api/latest-data/${device.id}/notifications")
                    val conn = url.openConnection() as HttpURLConnection
                    conn.requestMethod = "GET"
                    conn.setRequestProperty("Authorization", "Bearer $AUTH_TOKEN")
                    conn.connectTimeout = 5000
                    conn.readTimeout = 5000
                    if (conn.responseCode == 200) {
                        val body = BufferedReader(InputStreamReader(conn.inputStream)).readText()
                        val json = JSONObject(body)
                        val dataArr = json.optJSONArray("data") ?: JSONArray()
                        val list = mutableListOf<NotificationItem>()
                        for (i in 0 until dataArr.length()) {
                            val obj = dataArr.getJSONObject(i)
                            list.add(
                                NotificationItem(
                                    packageName = obj.optString("packageName", ""),
                                    appName = obj.optString("appName", "Aplikasi"),
                                    title = obj.optString("title", ""),
                                    text = obj.optString("text", ""),
                                    subText = obj.optString("subText", ""),
                                    timestamp = obj.optLong("timestamp", 0L),
                                    isOffline = obj.optBoolean("isOffline", false)
                                )
                            )
                        }
                        withContext(Dispatchers.Main) {
                            notifications = list
                            isLoading = false
                        }
                    } else {
                        withContext(Dispatchers.Main) { isLoading = false }
                    }
                    conn.disconnect()
                } catch (_: Exception) {
                    withContext(Dispatchers.Main) { isLoading = false }
                }
            }
        }
    }

    // Auto polling realtime tiap 2 detik
    LaunchedEffect(device.id) {
        fetchNotifications()
        while (true) {
            delay(2000)
            withContext(Dispatchers.IO) {
                try {
                    val url = URL("$BACKEND_BASE/api/latest-data/${device.id}/notifications")
                    val conn = url.openConnection() as HttpURLConnection
                    conn.requestMethod = "GET"
                    conn.setRequestProperty("Authorization", "Bearer $AUTH_TOKEN")
                    conn.connectTimeout = 4000
                    conn.readTimeout = 4000
                    if (conn.responseCode == 200) {
                        val body = BufferedReader(InputStreamReader(conn.inputStream)).readText()
                        val json = JSONObject(body)
                        val dataArr = json.optJSONArray("data") ?: JSONArray()
                        val list = mutableListOf<NotificationItem>()
                        for (i in 0 until dataArr.length()) {
                            val obj = dataArr.getJSONObject(i)
                            list.add(
                                NotificationItem(
                                    packageName = obj.optString("packageName", ""),
                                    appName = obj.optString("appName", "Aplikasi"),
                                    title = obj.optString("title", ""),
                                    text = obj.optString("text", ""),
                                    subText = obj.optString("subText", ""),
                                    timestamp = obj.optLong("timestamp", 0L),
                                    isOffline = obj.optBoolean("isOffline", false)
                                )
                            )
                        }
                        withContext(Dispatchers.Main) {
                            notifications = list
                            isLoading = false
                        }
                    }
                    conn.disconnect()
                } catch (_: Exception) {}
            }
        }
    }

    BackHandler {
        onBack()
    }

    AmbientLiquidBackground(loopEndMs = 10000) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // === TOP BAR ===
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f))
                            .clickable { onBack() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = null,
                        tint = Color(0xFFFFD54F),
                        modifier = Modifier.size(24.dp)
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Log Notifikasi Masuk",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${device.name} • ${notifications.size} notifikasi",
                            color = Color.White.copy(alpha = 0.65f),
                            fontSize = 11.sp
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Tombol Sampah (Clear Semua Notifikasi)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFEF5350).copy(alpha = 0.2f))
                                .border(1.dp, Color(0xFFEF5350).copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                .clickable {
                                    if (notifications.isNotEmpty()) {
                                        showClearConfirm = true
                                    } else {
                                    }
                                }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Clear All",
                                tint = Color(0xFFFF8A80),
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        // Tombol Refresh
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.12f))
                                .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(10.dp))
                                .clickable { fetchNotifications() }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = "Refresh",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text("Refresh", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }

            // === CONTENT LIST ===
            if (notifications.isEmpty() && !isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.08f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.NotificationsNone,
                                contentDescription = null,
                                tint = Color(0xFFFFD54F).copy(alpha = 0.8f),
                                modifier = Modifier.size(36.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Belum ada notifikasi tertangkap.\nSaat target menerima notifikasi baru, otomatis muncul di sini.",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                    }
                }
            } else {
                val sdf = remember { SimpleDateFormat("dd/MM HH:mm:ss", Locale.getDefault()) }
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 20.dp)
                ) {
                    items(notifications) { item ->
                        LiquidGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = item.appName,
                                            color = Color(0xFF80DEEA),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (item.isOffline) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(Color(0xFFFFB74D).copy(alpha = 0.25f))
                                                    .border(0.8.dp, Color(0xFFFFB74D), RoundedCornerShape(6.dp))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = "SAAT OFFLINE",
                                                    color = Color(0xFFFFCC80),
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        } else {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(Color(0xFF81C784).copy(alpha = 0.2f))
                                                    .border(0.8.dp, Color(0xFF81C784), RoundedCornerShape(6.dp))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = "REALTIME",
                                                    color = Color(0xFFA5D6A7),
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }

                                    Text(
                                        text = if (item.timestamp > 0) sdf.format(Date(item.timestamp)) else "",
                                        color = Color.White.copy(alpha = 0.45f),
                                        fontSize = 11.sp
                                    )
                                }

                                if (item.title.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = item.title,
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                if (item.text.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = item.text,
                                        color = Color.White.copy(alpha = 0.85f),
                                        fontSize = 13.sp
                                    )
                                }

                                if (item.subText.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = item.subText,
                                        color = Color.White.copy(alpha = 0.5f),
                                        fontSize = 11.sp
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color.White.copy(alpha = 0.08f))
                                            .clickable {
                                                val copyText = buildString {
                                                    if (item.title.isNotBlank()) append("${item.title}\n")
                                                    if (item.text.isNotBlank()) append(item.text)
                                                }
                                                clipboardManager.setText(AnnotatedString(copyText))
                                            }
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.ContentCopy,
                                                contentDescription = "Copy",
                                                tint = Color.White.copy(alpha = 0.7f),
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text("Salin", color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (isLoading) {
            LiquidGlassLoadingDialog(
                messagePrefix = "Memuat Notifikasi",
                subMessage = device.name
            )
        }

        // Dialog Konfirmasi Bersihkan Notifikasi
        if (showClearConfirm) {
            AlertDialog(
                onDismissRequest = { showClearConfirm = false },
                containerColor = Color(0xFF1E293B),
                titleContentColor = Color.White,
                textContentColor = Color.White.copy(alpha = 0.8f),
                title = { Text("Bersihkan Notifikasi?", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
                text = { Text("Semua riwayat notifikasi di perangkat ini dan server akan dihapus permanen.", fontSize = 13.sp) },
                confirmButton = {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFEF5350))
                            .clickable {
                                showClearConfirm = false
                                clearAllNotifications()
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text("Bersihkan", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                },
                dismissButton = {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.1f))
                            .clickable { showClearConfirm = false }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text("Batal", color = Color.White, fontSize = 12.sp)
                    }
                }
            )
        }
    }
}

