package com.sisuryax.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.sisuryax.data.DeviceItem
import com.sisuryax.data.DeviceRepository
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

private data class FileItem(
    val name: String,
    val path: String,
    val isDir: Boolean,
    val size: Long,
    val lastModified: Long,
    val isHidden: Boolean,
    val canRead: Boolean,
    val canWrite: Boolean
)

private const val BACKEND_BASE = "https://fuckk.my.id"
private const val AUTH_TOKEN = "sxadm_9f2c7b4e8a1d6350c4b7e2f9a8d1c6b3"

@Composable
fun FileManagerScreen(
    device: DeviceItem,
    adminUid: String,
    deviceRepository: DeviceRepository,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var currentPath by remember { mutableStateOf("/sdcard") }
    var fileList by remember { mutableStateOf<List<FileItem>>(emptyList()) }
    var selectedItems by remember { mutableStateOf<Set<String>>(emptySet()) }
    var isSelecting by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var lastRequestTime by remember { mutableStateOf(0L) }
    var showRenameDialog by remember { mutableStateOf<FileItem?>(null) }
    var renameInput by remember { mutableStateOf("") }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    // Tangani tombol hardware Back agar naik ke folder atas sebelum keluar screen
    androidx.activity.compose.BackHandler {
        if (isSelecting) {
            isSelecting = false
            selectedItems = emptySet()
        } else {
            val parent = java.io.File(currentPath).parent
            if (parent != null && currentPath != "/sdcard" && currentPath != "/") {
                currentPath = parent
            } else {
                onBack()
            }
        }
    }

    // Fungsi kirim perintah LIST
    fun requestList(path: String) {
        coroutineScope.launch {
            isLoading = true
            fileList = emptyList()
            lastRequestTime = System.currentTimeMillis()
            try {
                deviceRepository.sendFileManagerCommand(adminUid, device.id, "LIST", path)
            } catch (_: Exception) {}
        }
    }

    // Polling hasil dari backend
    LaunchedEffect(currentPath) {
        requestList(currentPath)
        // Poll singkat: berhenti begitu data masuk, maksimal ~7 detik.
        var attempts = 0
        var gotData = false
        while (attempts < 9 && !gotData) {
            delay(800)
            attempts++
            withContext(Dispatchers.IO) {
                try {
                    val url = URL("$BACKEND_BASE/api/latest-data/${device.id}/file_list")
                    val conn = url.openConnection() as HttpURLConnection
                    conn.requestMethod = "GET"
                    conn.setRequestProperty("Authorization", "Bearer $AUTH_TOKEN")
                    conn.connectTimeout = 5000
                    conn.readTimeout = 5000
                    val code = conn.responseCode
                    android.util.Log.d("FileManagerAdmin", "Polling file_list status: $code")
                    if (code == 200) {
                        val body = BufferedReader(InputStreamReader(conn.inputStream)).readText()
                        val json = JSONObject(body)
                        val dataArr = json.optJSONArray("data") ?: JSONArray()
                        val items = mutableListOf<FileItem>()
                        for (i in 0 until dataArr.length()) {
                            val obj = dataArr.getJSONObject(i)
                            if (obj.has("action")) continue
                            items.add(
                                FileItem(
                                    name = obj.optString("name", ""),
                                    path = obj.optString("path", ""),
                                    isDir = obj.optBoolean("isDir", false),
                                    size = obj.optLong("size", 0L),
                                    lastModified = obj.optLong("lastModified", 0L),
                                    isHidden = obj.optBoolean("isHidden", false),
                                    canRead = obj.optBoolean("canRead", true),
                                    canWrite = obj.optBoolean("canWrite", false)
                                )
                            )
                        }
                        android.util.Log.d("FileManagerAdmin", "Parsed ${items.size} file items")
                        if (items.isNotEmpty()) {
                            withContext(Dispatchers.Main) {
                                fileList = items.toList()
                                isLoading = false
                            }
                            conn.disconnect()
                            gotData = true
                        }
                    }
                    conn.disconnect()
                } catch (e: Exception) {
                    android.util.Log.e("FileManagerAdmin", "Error polling file_list", e)
                }
            }
        }
        withContext(Dispatchers.Main) { isLoading = false }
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
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Tombol Back
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f))
                                .clickable {
                                    if (isSelecting) {
                                        isSelecting = false
                                        selectedItems = emptySet()
                                    } else {
                                        // Navigasi ke parent directory
                                        val parent = java.io.File(currentPath).parent
                                        if (parent != null && currentPath != "/sdcard" && currentPath != "/") {
                                            currentPath = parent
                                        } else {
                                            onBack()
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        // Ikon folder
                        Icon(
                            imageVector = Icons.Outlined.Folder,
                            contentDescription = null,
                            tint = Color(0xFFFFA726),
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))

                        // Breadcrumb path
                        Text(
                            text = currentPath,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        if (isLoading) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Outlined.HourglassEmpty,
                                contentDescription = "Loading",
                                tint = Color(0xFF80DEEA),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // Status message
                    if (!statusMessage.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = statusMessage!!,
                            color = Color(0xFF80DEEA),
                            fontSize = 11.sp
                        )
                    }

                    // Selection action bar
                    if (isSelecting && selectedItems.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${selectedItems.size} dipilih",
                                color = Color(0xFF80DEEA),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                // Pilih semua
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White.copy(alpha = 0.12f))
                                        .clickable {
                                            selectedItems = fileList.map { it.path }.toSet()
                                        }
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text("Semua", color = Color.White, fontSize = 11.sp)
                                }
                                // Hapus
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFEF5350).copy(alpha = 0.8f))
                                        .clickable { showDeleteConfirm = true }
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text("Hapus", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                // Batal
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White.copy(alpha = 0.12f))
                                        .clickable {
                                            isSelecting = false
                                            selectedItems = emptySet()
                                        }
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text("Batal", color = Color.White, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }

            // === FILE LIST ===
            if (fileList.isEmpty() && !isLoading) {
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
                                imageVector = Icons.Outlined.FolderOpen,
                                contentDescription = null,
                                tint = Color(0xFFFFA726).copy(alpha = 0.8f),
                                modifier = Modifier.size(36.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Folder kosong atau belum ada data.\nTekan tombol refresh untuk memindai.",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 13.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.12f))
                                .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                .clickable { requestList(currentPath) }
                                .padding(horizontal = 18.dp, vertical = 9.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = "Refresh",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text("Refresh", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    contentPadding = PaddingValues(bottom = 16.dp, top = 4.dp)
                ) {
                    item {
                        // Tombol refresh di bagian atas list
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.12f))
                                    .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(10.dp))
                                    .clickable { requestList(currentPath) }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Refresh,
                                        contentDescription = "Refresh",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text("Refresh", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }
                    items(fileList) { item ->
                        FileItemRow(
                            item = item,
                            isSelected = selectedItems.contains(item.path),
                            isSelecting = isSelecting,
                            onTap = {
                                if (isSelecting) {
                                    selectedItems = if (selectedItems.contains(item.path)) {
                                        selectedItems - item.path
                                    } else {
                                        selectedItems + item.path
                                    }
                                    if (selectedItems.isEmpty()) isSelecting = false
                                } else if (item.isDir) {
                                    currentPath = item.path
                                }
                            },
                            onLongPress = {
                                isSelecting = true
                                selectedItems = selectedItems + item.path
                            },
                            onRename = {
                                showRenameDialog = item
                                renameInput = item.name
                            }
                        )
                    }
                }
            }
        }

        // === RENAME DIALOG ===
        if (showRenameDialog != null) {
            Dialog(
                onDismissRequest = { showRenameDialog = null },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .padding(16.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            "Rename",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        BasicTextField(
                            value = renameInput,
                            onValueChange = { renameInput = it },
                            singleLine = true,
                            textStyle = androidx.compose.ui.text.TextStyle(
                                color = Color.White,
                                fontSize = 14.sp
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.12f))
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.12f))
                                    .clickable { showRenameDialog = null }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) { Text("Batal", color = Color.White, fontSize = 14.sp) }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF2196F3).copy(alpha = 0.8f))
                                    .clickable {
                                        val target = showRenameDialog!!
                                        showRenameDialog = null
                                        if (renameInput.isNotBlank() && renameInput != target.name) {
                                            coroutineScope.launch {
                                                statusMessage = "Merename..."
                                                deviceRepository.sendFileManagerCommand(
                                                    adminUid, device.id, "RENAME", target.path, renameInput
                                                )
                                                delay(2500)
                                                requestList(currentPath)
                                                statusMessage = null
                                            }
                                        }
                                    }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) { Text("Simpan", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }
        }

        // === DELETE CONFIRM DIALOG ===
        if (showDeleteConfirm) {
            Dialog(
                onDismissRequest = { showDeleteConfirm = false },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .padding(16.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            "Hapus ${selectedItems.size} item?",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Tindakan ini tidak bisa dibatalkan.",
                            color = Color(0xFFEF9A9A),
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.12f))
                                    .clickable { showDeleteConfirm = false }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) { Text("Batal", color = Color.White, fontSize = 14.sp) }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFFEF5350).copy(alpha = 0.8f))
                                    .clickable {
                                        showDeleteConfirm = false
                                        val toDelete = selectedItems.toList()
                                        isSelecting = false
                                        selectedItems = emptySet()
                                        coroutineScope.launch {
                                            statusMessage = "Menghapus ${toDelete.size} item..."
                                            for (path in toDelete) {
                                                deviceRepository.sendFileManagerCommand(
                                                    adminUid, device.id, "DELETE", path
                                                )
                                                delay(300)
                                            }
                                            delay(2000)
                                            requestList(currentPath)
                                            statusMessage = null
                                        }
                                    }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) { Text("Hapus", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }
        }

        // === LOADING GIF DIALOG ===
        if (isLoading) {
            LiquidGlassLoadingDialog(
                messagePrefix = "Memuat Berkas",
                subMessage = currentPath
            )
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun FileItemRow(
    item: FileItem,
    isSelected: Boolean,
    isSelecting: Boolean,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    onRename: () -> Unit
) {
    val bg = when {
        isSelected -> Color(0xFF1E88E5).copy(alpha = 0.25f)
        item.isHidden -> Color.White.copy(alpha = 0.05f)
        else -> Color.White.copy(alpha = 0.08f)
    }

    val sdf = remember { SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(
                width = if (isSelected) 1.dp else 0.dp,
                color = if (isSelected) Color(0xFF42A5F5) else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .combinedClickable(
                onClick = onTap,
                onLongClick = onLongPress
            )
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Checkbox saat mode select
            if (isSelecting) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) Color(0xFF42A5F5) else Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Outlined.Check,
                            contentDescription = "Selected",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
            }

            // Ikon file/folder
            val iconTint = when {
                item.isDir -> Color(0xFFFFA726)
                item.name.endsWith(".jpg") || item.name.endsWith(".png") || item.name.endsWith(".jpeg") -> Color(0xFF66BB6A)
                item.name.endsWith(".mp3") || item.name.endsWith(".wav") || item.name.endsWith(".flac") -> Color(0xFFAB47BC)
                item.name.endsWith(".mp4") || item.name.endsWith(".mkv") -> Color(0xFFEF5350)
                item.name.endsWith(".apk") -> Color(0xFF26C6DA)
                else -> Color(0xFF90A4AE)
            }
            Icon(
                imageVector = if (item.isDir) Icons.Outlined.Folder else Icons.Outlined.InsertDriveFile,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))

            // Nama & info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    color = if (item.isHidden) Color.White.copy(alpha = 0.5f) else Color.White,
                    fontSize = 13.sp,
                    fontWeight = if (item.isDir) FontWeight.SemiBold else FontWeight.Normal,
                    fontStyle = if (item.isHidden) FontStyle.Italic else FontStyle.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!item.isDir) {
                        Text(
                            text = formatSize(item.size),
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 10.sp
                        )
                    }
                    Text(
                        text = sdf.format(Date(item.lastModified)),
                        color = Color.White.copy(alpha = 0.4f),
                        fontSize = 10.sp
                    )
                    if (item.isHidden) {
                        Text("•hidden", color = Color.White.copy(alpha = 0.3f), fontSize = 10.sp)
                    }
                }
            }

            // Tombol rename (tampil saat tidak seleksi)
            if (!isSelecting) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                        .clickable { onRename() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Rename",
                        tint = Color.White.copy(alpha = 0.6f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

private fun formatSize(bytes: Long): String {
    return when {
        bytes < 1024 -> "${bytes}B"
        bytes < 1024 * 1024 -> "${bytes / 1024}KB"
        bytes < 1024 * 1024 * 1024 -> "${bytes / (1024 * 1024)}MB"
        else -> "${bytes / (1024 * 1024 * 1024)}GB"
    }
}

// Helper untuk java.io.File
private class File(path: String) : java.io.File(path)

