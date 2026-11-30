package com.sisuryax.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.DesktopWindows
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.sisuryax.data.DeviceItem
import com.sisuryax.data.DeviceRepository
import com.sisuryax.ui.components.LiquidGlassCard
import kotlinx.coroutines.launch

/**
 * Halaman Hard Lock (Fake Error) untuk perangkat target.
 *
 * Mode ini mengunci perangkat secara keras:
 * - Back / Home / Recents / Menu / Assist diblokir.
 * - Panel notifikasi, panel kontrol, dan menu power (restart/matikan) ditutup paksa.
 * - Status disimpan di perangkat target, sehingga tetap aktif setelah reboot.
 * - Satu-satunya jalur membuka adalah tombol "Buka Kunci (Admin)" di halaman ini.
 *   Tidak ada PIN, tidak ada gesture, tidak ada tombol lokal di perangkat target.
 */
@Composable
fun FakeErrorScreen(
    device: DeviceItem,
    adminUid: String,
    deviceRepository: DeviceRepository,
    onBack: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    var fakeErrorStatus by remember(device.id) { mutableStateOf("OFF") }
    var selectedVariant by remember(device.id) { mutableStateOf("TV_STATIC") }
    var errorTextInput by remember(device.id) { mutableStateOf("CRITICAL HARDWARE FAILURE: IO ERROR") }

    // Realtime Listener dari Firebase
    DisposableEffect(device.id) {
        val db = FirebaseDatabase.getInstance("https://sisuryax-1f9cd-default-rtdb.firebaseio.com")
        val devRef = db.getReference("devices").child(adminUid).child(device.id)

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                // Sumber utama: node kontrol (hanya ditulis admin), fallback ke status yang dilaporkan perangkat
                val controlEnabled = snapshot.child("controls").child("fakeError").child("enabled").value
                val statusVal = snapshot.child("fakeErrorStatus").value

                fakeErrorStatus = when (controlEnabled) {
                    is Boolean -> if (controlEnabled) "ON" else "OFF"
                    is String -> if (controlEnabled.equals("true", ignoreCase = true) || controlEnabled.equals("ON", ignoreCase = true)) "ON" else "OFF"
                    else -> when (statusVal) {
                        is Boolean -> if (statusVal) "ON" else "OFF"
                        is String -> if (statusVal.equals("true", ignoreCase = true) || statusVal.equals("ON", ignoreCase = true)) "ON" else "OFF"
                        else -> "OFF"
                    }
                }

                snapshot.child("controls").child("fakeError").child("variant").getValue(String::class.java)?.let {
                    selectedVariant = it
                }
                snapshot.child("controls").child("fakeError").child("text").getValue(String::class.java)?.let {
                    if (it.isNotBlank()) errorTextInput = it
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        }

        devRef.addValueEventListener(listener)
        onDispose { devRef.removeEventListener(listener) }
    }

    val isActive = fakeErrorStatus == "ON"

    val variantsList = listOf(
        FakeErrorVariant(
            id = "TV_STATIC",
            title = "Noise TV Rusak",
            description = "Sinyal analog statis hitam-putih acak + audio kresek frekuensi tinggi.",
            icon = Icons.Outlined.Tv,
            accentColor = Color(0xFFB0BEC5)
        ),
        FakeErrorVariant(
            id = "GLITCH_LINES",
            title = "Glitch Garis Turun",
            description = "Baris-baris RGB digital berfrekuensi tinggi mengalir vertikal menutupi layar.",
            icon = Icons.Outlined.ReportProblem,
            accentColor = Color(0xFFE040FB)
        ),
        FakeErrorVariant(
            id = "BSOD",
            title = "Blue Screen (BSOD)",
            description = "Tampilan fatal crash Windows dengan parameter dump error dan reboot loop.",
            icon = Icons.Outlined.DesktopWindows,
            accentColor = Color(0xFF29B6F6)
        ),
        FakeErrorVariant(
            id = "RED_ALERT",
            title = "Red Alert Warning",
            description = "Peringatan darurat merah kedip intens dengan perimeter bahaya kuning.",
            icon = Icons.Outlined.Security,
            accentColor = Color(0xFFFF1744)
        ),
        FakeErrorVariant(
            id = "MATRIX",
            title = "Matrix Code Rain",
            description = "Aliran kode biner dan karakter hijau neon jatuh terus-menerus.",
            icon = Icons.Outlined.Code,
            accentColor = Color(0xFF00E676)
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0A0E1A),
                        Color(0xFF0D1426),
                        Color(0xFF050811)
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(14.dp))

            // HEADER BAR
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color(0x20FFFFFF))
                        .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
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
                        text = "Hard Lock Screen",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        ),
                        color = Color.White
                    )
                    Text(
                        text = "Target: ${device.model.ifEmpty { device.id }}",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = Color.White.copy(alpha = 0.65f)
                    )
                }

                // Status Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isActive) Color(0x35FF1744) else Color(0x20FFFFFF))
                        .border(1.dp, if (isActive) Color(0xFFFF1744) else Color.White.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (isActive) "ACTIVE" else "STANDBY",
                        color = if (isActive) Color(0xFFFF5252) else Color.White.copy(alpha = 0.7f),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // MAIN POWER TOGGLE CARD
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (isActive) Color(0x35FF1744) else Color(0x20FFFFFF), CircleShape)
                                .border(1.5.dp, if (isActive) Color(0xFFFF1744) else Color.White.copy(alpha = 0.3f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isActive) Icons.Outlined.Warning else Icons.Outlined.PowerSettingsNew,
                                contentDescription = null,
                                tint = if (isActive) Color(0xFFFF5252) else Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column {
                            Text(
                                text = "Hard Lock & Blokir Sistem",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isActive) "Terkunci penuh — hanya bisa dibuka dari aplikasi ini" else "Hanya bisa dibuka dari aplikasi SisuryaX",
                                color = if (isActive) Color(0xFFFF8A80) else Color.White.copy(alpha = 0.65f),
                                fontSize = 11.sp
                            )
                        }
                    }

                    Switch(
                        checked = isActive,
                        onCheckedChange = { isChecked ->
                            fakeErrorStatus = if (isChecked) "ON" else "OFF"
                            coroutineScope.launch {
                                deviceRepository.setFakeError(
                                    adminUid = adminUid,
                                    deviceId = device.id,
                                    enabled = isChecked,
                                    variant = selectedVariant,
                                    text = errorTextInput.ifBlank { "CRITICAL HARDWARE FAILURE: IO ERROR" }
                                )
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFFFF1744),
                            uncheckedThumbColor = Color(0xFFCCCCCC),
                            uncheckedTrackColor = Color(0x33FFFFFF)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // INFO HARD LOCK
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0x1AFF1744))
                    .border(1.dp, Color(0x66FF1744), RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Security,
                            contentDescription = null,
                            tint = Color(0xFFFF5252),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Mode Kunci Keras",
                            color = Color(0xFFFF8A80),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Back, Home, Recents, panel notifikasi, panel kontrol, dan menu power (restart/matikan) diblokir. Status tersimpan di perangkat, jadi tetap terkunci setelah reboot. Tanpa PIN — hanya tombol Buka Kunci di aplikasi ini yang bisa melepas.",
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // SECTION TITLE: PILIH VARIAN
            Text(
                text = "Preset Varian Tampilan",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                ),
                color = Color.White
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Pilih modul kerusakan grafis yang akan dirender fullscreen di perangkat target.",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = Color.White.copy(alpha = 0.65f)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // LIST VARIAN
            variantsList.forEach { variant ->
                val isSelected = selectedVariant == variant.id
                val cardBorderColor = if (isSelected) variant.accentColor else Color.White.copy(alpha = 0.15f)
                val cardBgColor = if (isSelected) variant.accentColor.copy(alpha = 0.22f) else Color(0x18FFFFFF)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(cardBgColor)
                        .border(1.5.dp, cardBorderColor, RoundedCornerShape(18.dp))
                        .clickable {
                            selectedVariant = variant.id
                            if (isActive) {
                                coroutineScope.launch {
                                    deviceRepository.setFakeError(
                                        adminUid = adminUid,
                                        deviceId = device.id,
                                        enabled = true,
                                        variant = variant.id,
                                        text = errorTextInput.ifBlank { "CRITICAL HARDWARE FAILURE: IO ERROR" }
                                    )
                                }
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(variant.accentColor.copy(alpha = 0.25f))
                                .border(1.dp, variant.accentColor.copy(alpha = 0.8f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = variant.icon,
                                contentDescription = null,
                                tint = variant.accentColor,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = variant.title,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = variant.description,
                                color = Color.White.copy(alpha = 0.65f),
                                fontSize = 11.sp,
                                lineHeight = 15.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = variant.accentColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // CUSTOM ERROR TEXT SECTION
            Text(
                text = "Pesan Peringatan Kustom",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                ),
                color = Color.White
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Teks ini akan ditampilkan di tengah layar error perangkat korban.",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = Color.White.copy(alpha = 0.65f)
            )

            Spacer(modifier = Modifier.height(12.dp))

            BasicTextField(
                value = errorTextInput,
                onValueChange = { errorTextInput = it },
                textStyle = TextStyle(
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0x20FFFFFF))
                    .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                    .padding(16.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ACTION CONTROLS BUTTONS
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            deviceRepository.setFakeError(
                                adminUid = adminUid,
                                deviceId = device.id,
                                enabled = true,
                                variant = selectedVariant,
                                text = errorTextInput.ifBlank { "CRITICAL HARDWARE FAILURE: IO ERROR" }
                            )
                            fakeErrorStatus = "ON"
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF1744))
                ) {
                    Icon(Icons.Outlined.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Kunci Permanen", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                Button(
                    onClick = {
                        coroutineScope.launch {
                            deviceRepository.setFakeError(
                                adminUid = adminUid,
                                deviceId = device.id,
                                enabled = false,
                                variant = selectedVariant,
                                text = errorTextInput
                            )
                            fakeErrorStatus = "OFF"
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0x33FFFFFF)),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
                ) {
                    Icon(Icons.Outlined.Stop, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Buka Kunci (Admin)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

private data class FakeErrorVariant(
    val id: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val accentColor: Color
)

