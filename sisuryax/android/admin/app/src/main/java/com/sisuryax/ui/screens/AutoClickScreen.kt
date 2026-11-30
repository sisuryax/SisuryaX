package com.sisuryax.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.sisuryax.data.DeviceItem
import com.sisuryax.data.DeviceRepository
import com.sisuryax.ui.components.AmbientLiquidBackground
import com.sisuryax.ui.components.LiquidGlassCard
import kotlinx.coroutines.launch
import java.util.UUID

data class AutoClickRule(
    val id: String = UUID.randomUUID().toString(),
    val keyword: String = "",
    val enabled: Boolean = true
)

@Composable
fun AutoClickScreen(
    device: DeviceItem,
    adminUid: String,
    deviceRepository: DeviceRepository,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var rules by remember { mutableStateOf(listOf<AutoClickRule>()) }
    var newKeyword by remember { mutableStateOf("") }

    val db = FirebaseDatabase.getInstance("https://sisuryax-1f9cd-default-rtdb.firebaseio.com")
    val rulesRef = remember {
        db.getReference("devices/$adminUid/${device.id}/controls/autoClick")
    }

    DisposableEffect(Unit) {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val loaded = mutableListOf<AutoClickRule>()
                for (child in snapshot.children) {
                    val id = child.child("id").getValue(String::class.java) ?: child.key ?: continue
                    val keyword = child.child("keyword").getValue(String::class.java) ?: continue
                    val enabled = child.child("enabled").getValue(Boolean::class.java) ?: true
                    loaded.add(AutoClickRule(id = id, keyword = keyword, enabled = enabled))
                }
                rules = loaded
            }
            override fun onCancelled(error: DatabaseError) {}
        }
        rulesRef.addValueEventListener(listener)
        onDispose { rulesRef.removeEventListener(listener) }
    }

    fun saveRules(updatedRules: List<AutoClickRule>) {
        scope.launch {
            val data = updatedRules.map {
                mapOf("id" to it.id, "keyword" to it.keyword, "enabled" to it.enabled)
            }
            deviceRepository.setAutoClickRules(adminUid, device.id, data)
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
                .padding(16.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlassCard(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onBack() },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Icon(
                    imageVector = Icons.Outlined.TouchApp,
                    contentDescription = null,
                    tint = Color(0xFF00E5FF),
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "AUTO KLIK",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Info card
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Cara Kerja",
                        color = Color(0xFF00E5FF),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tambahkan kata kunci. Jika layar target menampilkan tombol/teks yang mengandung kata tersebut, akan otomatis diklik.",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Input add rule
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newKeyword,
                        onValueChange = { newKeyword = it },
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        placeholder = {
                            Text(
                                "Masukan kata kunci",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Normal
                            )
                        },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = Color.Black.copy(alpha = 0.35f),
                            unfocusedContainerColor = Color.Black.copy(alpha = 0.25f),
                            focusedPlaceholderColor = Color.White.copy(alpha = 0.85f),
                            unfocusedPlaceholderColor = Color.White.copy(alpha = 0.85f),
                            focusedBorderColor = Color(0xFF00E5FF),
                            unfocusedBorderColor = Color.White.copy(alpha = 0.45f),
                            cursorColor = Color(0xFF00E5FF)
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = {
                            val kw = newKeyword.trim()
                            if (kw.isNotBlank()) {
                                val updated = rules + AutoClickRule(keyword = kw)
                                rules = updated
                                saveRules(updated)
                                newKeyword = ""
                            }
                        }),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            val kw = newKeyword.trim()
                            if (kw.isNotBlank()) {
                                val updated = rules + AutoClickRule(keyword = kw)
                                rules = updated
                                saveRules(updated)
                                newKeyword = ""
                            }
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF00E5FF).copy(alpha = 0.2f))
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Tambah", tint = Color(0xFF00E5FF))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Daftar Aksi (${rules.size})",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
            )

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(rules, key = { it.id }) { rule ->
                    LiquidGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = rule.keyword,
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = if (rule.enabled) "Aktif" else "Nonaktif",
                                    color = if (rule.enabled) Color(0xFF69FF47) else Color.White.copy(alpha = 0.4f),
                                    fontSize = 11.sp
                                )
                            }
                            Switch(
                                checked = rule.enabled,
                                onCheckedChange = { checked ->
                                    val updated = rules.map {
                                        if (it.id == rule.id) it.copy(enabled = checked) else it
                                    }
                                    rules = updated
                                    saveRules(updated)
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = Color(0xFF00E5FF),
                                    uncheckedThumbColor = Color.White.copy(alpha = 0.5f),
                                    uncheckedTrackColor = Color.White.copy(alpha = 0.15f)
                                )
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            IconButton(
                                onClick = {
                                    val updated = rules.filter { it.id != rule.id }
                                    rules = updated
                                    saveRules(updated)
                                }
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = "Hapus", tint = Color(0xFFFF4444).copy(alpha = 0.8f))
                            }
                        }
                    }
                }
                if (rules.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Belum ada aksi. Tambahkan kata kunci di atas.",
                                color = Color.White.copy(alpha = 0.4f),
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
