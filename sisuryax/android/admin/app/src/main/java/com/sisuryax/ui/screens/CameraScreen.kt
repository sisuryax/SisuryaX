package com.sisuryax.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Environment
import android.util.Base64
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.geometry.Offset
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.sisuryax.data.DeviceItem
import com.sisuryax.data.DeviceRepository
import com.sisuryax.ui.components.AmbientLiquidBackground
import com.sisuryax.ui.components.GifImage
import com.sisuryax.ui.components.LiquidGlassCard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SavedPhotoItem(
    val file: File,
    val name: String,
    val facing: String,
    val dateFormatted: String,
    val sizeFormatted: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraScreen(
    device: DeviceItem,
    adminUid: String,
    deviceRepository: DeviceRepository,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Tab Index: 0 = "Memotret", 1 = "Hasil Kamera"
    var selectedTab by remember { mutableIntStateOf(0) }

    var isCapturing by remember { mutableStateOf(false) }
    var captureStatusMessage by remember { mutableStateOf<String?>(null) }
    var latestPhotoBase64 by remember { mutableStateOf<String?>(null) }
    var latestPhotoFacing by remember { mutableStateOf("BACK") }
    var photoRotation by remember { mutableFloatStateOf(0f) }
    var cameraPollingTs by remember { mutableStateOf(0L) }

    // List File Hasil Foto di Storage
    var savedPhotos by remember { mutableStateOf<List<SavedPhotoItem>>(emptyList()) }
    var selectedPhotoForDetail by remember { mutableStateOf<SavedPhotoItem?>(null) }
    var zoomBitmap by remember { mutableStateOf<Bitmap?>(null) }

    // Helper untuk scan folder storage hasil kamera
    fun refreshSavedPhotos() {
        val safeName = device.name.replace(Regex("[^a-zA-Z0-9 _-]"), "").trim().replace(" ", "_").take(40)
        val dir1 = File(Environment.getExternalStorageDirectory(), "0/surxrat/kamera-reslut/$safeName")
        val dir2 = File("/sdcard/0/surxrat/kamera-reslut/$safeName")
        val targetDir = if (dir1.exists()) dir1 else dir2

        if (targetDir.exists()) {
            val files = targetDir.listFiles { f ->
                f.isFile && (f.extension.equals("jpg", ignoreCase = true) || f.extension.equals("png", ignoreCase = true))
            }?.sortedByDescending { it.lastModified() } ?: emptyList()

            val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
            savedPhotos = files.map { file ->
                val facingLabel = if (file.name.contains("FRONT", ignoreCase = true)) "Kamera Depan" else "Kamera Belakang"
                val sizeKb = (file.length() / 1024.0).toInt()
                val sizeStr = if (sizeKb > 1024) String.format(Locale.US, "%.1f MB", sizeKb / 1024.0) else "$sizeKb KB"
                SavedPhotoItem(
                    file = file,
                    name = file.name,
                    facing = facingLabel,
                    dateFormatted = sdf.format(Date(file.lastModified())),
                    sizeFormatted = sizeStr
                )
            }
        } else {
            savedPhotos = emptyList()
        }
    }

    LaunchedEffect(selectedTab) {
        if (selectedTab == 1) {
            refreshSavedPhotos()
        }
    }

    // Listener Realtime ke Node Firebase Device Data (Captured Photo: "photo" & "capturedPhoto")
    DisposableEffect(device.id) {
        val database = FirebaseDatabase.getInstance("https://sisuryax-1f9cd-default-rtdb.firebaseio.com")
        val photoRef = database.getReference("device_data").child(adminUid).child(device.id).child("photo")

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val b64 = snapshot.child("base64").getValue(String::class.java)
                val facing = snapshot.child("facing").getValue(String::class.java) ?: "BACK"
                val ts = snapshot.child("timestamp").getValue(Long::class.java) ?: 0L

                if (!b64.isNullOrEmpty() && (b64 != latestPhotoBase64 || ts > cameraPollingTs)) {
                    latestPhotoBase64 = b64
                    latestPhotoFacing = facing
                    if (isCapturing) {
                        isCapturing = false
                        captureStatusMessage = "Foto berhasil diterima!"
                        coroutineScope.launch {
                            saveCapturedPhotoToStorage(context, b64, facing, device.name)
                            refreshSavedPhotos()
                        }
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        }

        photoRef.addValueEventListener(listener)
        onDispose {
            photoRef.removeEventListener(listener)
        }
    }

    AmbientLiquidBackground(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Header Bar
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(22.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0x25FFFFFF))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Kamera Jarak Jauh",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = Color.White
                        )
                        Text(
                            text = device.name,
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.65f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0x3064B5F6)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoCamera,
                            contentDescription = null,
                            tint = Color(0xFF64B5F6),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Tab Selector Liquid Glass (Kiri: Memotret | Kanan: Hasil Kamera)
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Tab 0: Memotret
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selectedTab == 0) Color(0x3564B5F6) else Color.Transparent)
                            .clickable { selectedTab = 0 },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.CameraAlt,
                                contentDescription = null,
                                tint = if (selectedTab == 0) Color(0xFF64B5F6) else Color.White.copy(alpha = 0.6f),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Memotret",
                                fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 13.sp,
                                color = if (selectedTab == 0) Color.White else Color.White.copy(alpha = 0.6f)
                            )
                        }
                    }

                    // Tab 1: Hasil Kamera
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selectedTab == 1) Color(0x3564B5F6) else Color.Transparent)
                            .clickable { selectedTab = 1 },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.PhotoLibrary,
                                contentDescription = null,
                                tint = if (selectedTab == 1) Color(0xFF64B5F6) else Color.White.copy(alpha = 0.6f),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Hasil Kamera",
                                fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 13.sp,
                                color = if (selectedTab == 1) Color.White else Color.White.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Body Konten Berdasarkan Tab
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    if (targetState > initialState) {
                        slideInHorizontally { width -> width } + fadeIn() togetherWith
                                slideOutHorizontally { width -> -width } + fadeOut()
                    } else {
                        slideInHorizontally { width -> -width } + fadeIn() togetherWith
                                slideOutHorizontally { width -> width } + fadeOut()
                    }.using(SizeTransform(clip = false))
                },
                label = "CameraTabs"
            ) { tabIndex ->
                if (tabIndex == 0) {
                    // ==========================================
                    // TAB KIRI: FITUR TEMPAT MEMOTRET
                    // ==========================================
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Card Kontrol Tombol Potret Depan / Belakang
                        LiquidGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Pilih Lensa Kamera Target",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(14.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    // Tombol Potret Kamera Depan
                                    Button(
                                        onClick = {
                                            isCapturing = true
                                            captureStatusMessage = "Mengirim perintah potret depan..."
                                            cameraPollingTs = System.currentTimeMillis()
                                            coroutineScope.launch {
                                                deviceRepository.setCameraCommand(adminUid, device.id, "FRONT")
                                            }
                                        },
                                        enabled = !isCapturing,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(50.dp),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x3564B5F6)),
                                        border = BorderStroke(1.dp, Color(0xFF64B5F6).copy(alpha = 0.5f))
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.CameraFront,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Kamera Depan", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
                                    }

                                    // Tombol Potret Kamera Belakang
                                    Button(
                                        onClick = {
                                            isCapturing = true
                                            captureStatusMessage = "Mengirim perintah potret belakang..."
                                            cameraPollingTs = System.currentTimeMillis()
                                            coroutineScope.launch {
                                                deviceRepository.setCameraCommand(adminUid, device.id, "BACK")
                                            }
                                        },
                                        enabled = !isCapturing,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(50.dp),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x3564B5F6)),
                                        border = BorderStroke(1.dp, Color(0xFF64B5F6).copy(alpha = 0.5f))
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.CameraRear,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Kamera Belakang", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Status Loading / Status Pesan dengan Animasi GIF Khas Liquid Glass
                        if (isCapturing) {
                            LiquidGlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(22.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(RoundedCornerShape(12.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        GifImage(
                                            modifier = Modifier.size(44.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column {
                                        Text(
                                            text = captureStatusMessage ?: "Menunggu respon target...",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "Memotret & memproses gambar...",
                                            fontSize = 11.sp,
                                            color = Color.White.copy(alpha = 0.6f)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                        }

                        // Preview Foto yang Baru Diterima
                        val bmp = remember(latestPhotoBase64) {
                            if (!latestPhotoBase64.isNullOrEmpty()) {
                                try {
                                    val bytes = Base64.decode(latestPhotoBase64, Base64.DEFAULT)
                                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                                } catch (_: Exception) { null }
                            } else null
                        }

                        if (bmp != null) {
                            LiquidGlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f, fill = false),
                                shape = RoundedCornerShape(24.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Preview Terbaru ($latestPhotoFacing)",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "Ketuk untuk perbesar",
                                            fontSize = 11.sp,
                                            color = Color(0xFF64B5F6)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(260.dp)
                                            .clip(RoundedCornerShape(18.dp))
                                            .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                                            .clickable { zoomBitmap = bmp },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Image(
                                            bitmap = bmp.asImageBitmap(),
                                            contentDescription = null,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .graphicsLayer(rotationZ = photoRotation)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .padding(8.dp)
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .background(Color(0x88000000)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.ZoomIn,
                                                contentDescription = "Zoom",
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Tools: Putar Kiri, Putar Kanan, Simpan Ulang
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IconButton(
                                            onClick = { photoRotation -= 90f },
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(CircleShape)
                                                .background(Color(0x25FFFFFF))
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.RotateLeft,
                                                contentDescription = "Putar Kiri",
                                                tint = Color.White,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }

                                        IconButton(
                                            onClick = { photoRotation += 90f },
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(CircleShape)
                                                .background(Color(0x25FFFFFF))
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.RotateRight,
                                                contentDescription = "Putar Kanan",
                                                tint = Color.White,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }

                                        IconButton(
                                            onClick = {
                                                coroutineScope.launch {
                                                    val saved = saveCapturedPhotoToStorage(
                                                        context,
                                                        latestPhotoBase64!!,
                                                        latestPhotoFacing,
                                                        device.name
                                                    )
                                                    if (saved != null) {
                                                        refreshSavedPhotos()
                                                    } else {
                                                    }
                                                }
                                            },
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(CircleShape)
                                                .background(Color(0x3564B5F6))
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Download,
                                                contentDescription = "Simpan",
                                                tint = Color(0xFF64B5F6),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        } else if (!isCapturing) {
                            // Kosong / Belum ada foto
                            LiquidGlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(24.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(32.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.AddAPhoto,
                                        contentDescription = null,
                                        tint = Color.White.copy(alpha = 0.4f),
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "Belum Ada Foto Terpotret",
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White.copy(alpha = 0.85f),
                                        fontSize = 14.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Pilih tombol Kamera Depan atau Belakang di atas untuk memotret target secara realtime.",
                                        fontSize = 12.sp,
                                        color = Color.White.copy(alpha = 0.55f),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // ==========================================
                    // TAB KANAN: DAFTAR HASIL DISIMPAN DI STORAGE
                    // ==========================================
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Penyimpanan: (${savedPhotos.size} Foto)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )

                            IconButton(
                                onClick = { refreshSavedPhotos() },
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x20FFFFFF))
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = "Refresh",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        if (savedPhotos.isEmpty()) {
                            LiquidGlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(24.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(36.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.FolderOpen,
                                        contentDescription = null,
                                        tint = Color.White.copy(alpha = 0.35f),
                                        modifier = Modifier.size(46.dp)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "Folder Penyimpanan Kosong",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color.White.copy(alpha = 0.8f)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Foto yang Anda potret akan otomatis tersimpan di:\nsdcard/0/surxrat/kamera-reslut/${device.name}/",
                                        fontSize = 11.sp,
                                        color = Color.White.copy(alpha = 0.5f),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        } else {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                contentPadding = PaddingValues(bottom = 24.dp)
                            ) {
                                items(savedPhotos, key = { it.file.absolutePath }) { item ->
                                    val thumbnail = remember(item.file.absolutePath) {
                                        try {
                                            BitmapFactory.decodeFile(item.file.absolutePath)
                                        } catch (_: Exception) { null }
                                    }

                                    LiquidGlassCard(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(18.dp))
                                            .clickable { selectedPhotoForDetail = item },
                                        shape = RoundedCornerShape(18.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(8.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(130.dp)
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(Color(0x33000000)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (thumbnail != null) {
                                                    Image(
                                                        bitmap = thumbnail.asImageBitmap(),
                                                        contentDescription = null,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                } else {
                                                    Icon(
                                                        imageVector = Icons.Outlined.BrokenImage,
                                                        contentDescription = null,
                                                        tint = Color.White.copy(alpha = 0.4f),
                                                        modifier = Modifier.size(32.dp)
                                                    )
                                                }

                                                // Badge Facing
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.TopStart)
                                                        .padding(6.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(Color(0x99000000))
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = if (item.facing.contains("Depan")) "Depan" else "Belakang",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFF64B5F6)
                                                    )
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(6.dp))

                                            Text(
                                                text = item.dateFormatted,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = item.sizeFormatted,
                                                fontSize = 10.sp,
                                                color = Color.White.copy(alpha = 0.5f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // ==========================================
        // DIALOG DETAIL FOTO DARI STORAGE
        // ==========================================
        selectedPhotoForDetail?.let { photo ->
            Dialog(onDismissRequest = { selectedPhotoForDetail = null }) {
                val detailBitmap = remember(photo.file.absolutePath) {
                    try {
                        BitmapFactory.decodeFile(photo.file.absolutePath)
                    } catch (_: Exception) { null }
                }

                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = photo.facing,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color.White
                            )
                            IconButton(
                                onClick = { selectedPhotoForDetail = null },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(Icons.Outlined.Close, contentDescription = "Tutup", tint = Color.White)
                            }
                        }

                        Text(
                            text = "${photo.dateFormatted} • ${photo.sizeFormatted}",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.6f),
                            modifier = Modifier.align(Alignment.Start)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                                .clickable {
                                    zoomBitmap = detailBitmap
                                    selectedPhotoForDetail = null
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (detailBitmap != null) {
                                Image(
                                    bitmap = detailBitmap.asImageBitmap(),
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    try {
                                        if (photo.file.delete()) {
                                            selectedPhotoForDetail = null
                                            refreshSavedPhotos()
                                        }
                                    } catch (_: Exception) {}
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0x35E53935)),
                                border = BorderStroke(1.dp, Color(0xFFE53935).copy(alpha = 0.4f))
                            ) {
                                Icon(Icons.Outlined.Delete, contentDescription = null, tint = Color(0xFFFF5252), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Hapus", color = Color(0xFFFF5252), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }

                            Button(
                                onClick = {
                                    zoomBitmap = detailBitmap
                                    selectedPhotoForDetail = null
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0x3564B5F6)),
                                border = BorderStroke(1.dp, Color(0xFF64B5F6).copy(alpha = 0.4f))
                            ) {
                                Icon(Icons.Outlined.ZoomIn, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Perbesar", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        // ==========================================
        // DIALOG ZOOM FOTO FULLSCREEN DENGAN LIQUID GLASS & GESTURE PINCH ZOOM
        // ==========================================
        zoomBitmap?.let { bmp ->
            Dialog(
                onDismissRequest = { zoomBitmap = null },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                var zoomScale by remember { mutableFloatStateOf(1f) }
                var zoomOffset by remember { mutableStateOf(Offset.Zero) }
                var zoomRotation by remember { mutableFloatStateOf(0f) }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xD00A0D14))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Header Bar Zoom dengan Liquid Glass
                        LiquidGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(Color(0x3064B5F6)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.ZoomIn,
                                            contentDescription = null,
                                            tint = Color(0xFF64B5F6),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "Perbesar Foto",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "Cubit layar untuk zoom & geser",
                                            fontSize = 11.sp,
                                            color = Color.White.copy(alpha = 0.6f)
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = { zoomBitmap = null },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x25FFFFFF))
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "Tutup",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Frame Kontainer Gambar Liquid Glass
                        LiquidGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            shape = RoundedCornerShape(28.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(28.dp))
                                    .pointerInput(Unit) {
                                        detectTransformGestures { _, pan, zoom, _ ->
                                            zoomScale = (zoomScale * zoom).coerceIn(0.8f, 5f)
                                            val maxOffset = 500f * zoomScale
                                            zoomOffset = Offset(
                                                x = (zoomOffset.x + pan.x).coerceIn(-maxOffset, maxOffset),
                                                y = (zoomOffset.y + pan.y).coerceIn(-maxOffset, maxOffset)
                                            )
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "Zoomed Image",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer(
                                            scaleX = zoomScale,
                                            scaleY = zoomScale,
                                            translationX = zoomOffset.x,
                                            translationY = zoomOffset.y,
                                            rotationZ = zoomRotation
                                        )
                                )

                                // Indikator Level Zoom di Pojok Bawah
                                if (zoomScale > 1.05f) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(14.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color(0x99000000))
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = String.format(Locale.US, "%.1fx", zoomScale),
                                            color = Color(0xFF64B5F6),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Controls Bar Bawah Liquid Glass: Putar Kiri, Reset, Putar Kanan
                        LiquidGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { zoomRotation -= 90f },
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x25FFFFFF))
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.RotateLeft,
                                        contentDescription = "Putar Kiri",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Button(
                                    onClick = {
                                        zoomScale = 1f
                                        zoomOffset = Offset.Zero
                                        zoomRotation = 0f
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0x3564B5F6)),
                                    border = BorderStroke(1.dp, Color(0xFF64B5F6).copy(alpha = 0.4f)),
                                    modifier = Modifier.height(42.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.RestartAlt,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Reset",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }

                                IconButton(
                                    onClick = { zoomRotation += 90f },
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x25FFFFFF))
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.RotateRight,
                                        contentDescription = "Putar Kanan",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private suspend fun saveCapturedPhotoToStorage(
    context: Context,
    base64: String,
    facing: String,
    deviceName: String
): String? = withContext(Dispatchers.IO) {
    try {
        val bytes = Base64.decode(base64, Base64.DEFAULT)
        val safeName = deviceName.replace(Regex("[^a-zA-Z0-9 _-]"), "").trim().replace(" ", "_").take(40)
        val dateStr = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val fileName = "${facing}_${dateStr}.jpg"
        val dir = File(Environment.getExternalStorageDirectory(), "0/surxrat/kamera-reslut/$safeName")
        if (!dir.exists()) dir.mkdirs()
        if (!dir.exists()) {
            val fallbackDir = File("/sdcard/0/surxrat/kamera-reslut/$safeName")
            if (!fallbackDir.exists()) fallbackDir.mkdirs()
            val outFile = File(fallbackDir, fileName)
            outFile.writeBytes(bytes)
            outFile.absolutePath
        } else {
            val outFile = File(dir, fileName)
            outFile.writeBytes(bytes)
            outFile.absolutePath
        }
    } catch (_: Exception) {
        null
    }
}

