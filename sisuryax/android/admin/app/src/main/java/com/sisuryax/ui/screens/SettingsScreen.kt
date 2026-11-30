package com.sisuryax.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.outlined.ArrowForwardIos
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.sisuryax.data.SessionGuard
import com.sisuryax.ui.components.AmbientLiquidBackground
import com.sisuryax.ui.components.LiquidGlassCard
import kotlinx.coroutines.launch

/**
 * Halaman Pengaturan bergaya menu iOS Settings dengan estetika Liquid Glass.
 */
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onNavigateToLoginHistory: () -> Unit,
    onNavigateToChangeBackground: () -> Unit
) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showPasswordDialog by remember { mutableStateOf(false) }
    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordMessage by remember { mutableStateOf<String?>(null) }
    var passwordBusy by remember { mutableStateOf(false) }

    val canChangePassword = remember { SessionGuard.canChangePassword(context) }
    val daysLeft = remember { SessionGuard.daysUntilPasswordAllowed(context) }

    AmbientLiquidBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(42.dp)
                            .background(Color(0x33FFFFFF), CircleShape)
                            .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column {
                        Text(
                            text = "Pengaturan",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 21.sp
                            ),
                            color = Color.White
                        )
                        Text(
                            text = "Preferensi akun & tampilan",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                            color = Color.White.copy(alpha = 0.75f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "AKUN",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        fontSize = 11.sp
                    ),
                    color = Color.White.copy(alpha = 0.65f),
                    modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
                )

                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        IosSettingsRowItem(
                            icon = Icons.Outlined.History,
                            iconColor = Color(0xFF64B5F6),
                            iconBg = Color(0x3064B5F6),
                            title = "Riwayat Login",
                            subtitle = "Merek HP, IP, negara & tanggal login",
                            onClick = onNavigateToLoginHistory
                        )

                        SettingsDivider()

                        IosSettingsRowItem(
                            icon = Icons.Outlined.Lock,
                            iconColor = Color(0xFF00E676),
                            iconBg = Color(0x3000E676),
                            title = "Ganti Password",
                            subtitle = if (canChangePassword) {
                                "Perbarui kata sandi akun"
                            } else {
                                "Tersedia dalam $daysLeft hari"
                            },
                            onClick = {
                                passwordMessage = null
                                showPasswordDialog = true
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                Text(
                    text = "TAMPILAN",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        fontSize = 11.sp
                    ),
                    color = Color.White.copy(alpha = 0.65f),
                    modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
                )

                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        IosSettingsRowItem(
                            icon = Icons.Outlined.Image,
                            iconColor = Color(0xFFBA68C8),
                            iconBg = Color(0x30BA68C8),
                            title = "Ubah Tampilan",
                            subtitle = "Ganti background & suasana profil",
                            onClick = onNavigateToChangeBackground
                        )
                    }
                }
            }
        }
    }

    if (showPasswordDialog) {
        AlertDialog(
            onDismissRequest = { if (!passwordBusy) showPasswordDialog = false },
            title = { Text("Ganti Password") },
            text = {
                Column {
                    if (!canChangePassword) {
                        Text(
                            text = "Perangkat ini baru terdeteksi. Password bisa diganti setelah $daysLeft hari.",
                            color = Color(0xFFFF8A80),
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    PasswordField("Password lama", oldPassword, enabled = canChangePassword && !passwordBusy) { oldPassword = it }
                    Spacer(modifier = Modifier.height(10.dp))
                    PasswordField("Password baru", newPassword, enabled = canChangePassword && !passwordBusy) { newPassword = it }
                    Spacer(modifier = Modifier.height(10.dp))
                    PasswordField("Ulangi password baru", confirmPassword, enabled = canChangePassword && !passwordBusy) { confirmPassword = it }

                    passwordMessage?.let { msg ->
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = msg, color = Color(0xFFFF8A80), fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = canChangePassword && !passwordBusy,
                    onClick = {
                        when {
                            newPassword.length < 6 -> passwordMessage = "Password baru minimal 6 karakter."
                            newPassword != confirmPassword -> passwordMessage = "Konfirmasi password tidak sama."
                            else -> {
                                passwordBusy = true
                                passwordMessage = null
                                scope.launch {
                                    val err = changePassword(oldPassword, newPassword)
                                    passwordBusy = false
                                    if (err == null) {
                                        passwordMessage = "Password berhasil diperbarui."
                                        oldPassword = ""
                                        newPassword = ""
                                        confirmPassword = ""
                                    } else {
                                        passwordMessage = err
                                    }
                                }
                            }
                        }
                    }
                ) {
                    Text(if (passwordBusy) "Menyimpan..." else "Simpan", color = Color(0xFF1D9BF0))
                }
            },
            dismissButton = {
                TextButton(enabled = !passwordBusy, onClick = { showPasswordDialog = false }) {
                    Text("Tutup", color = Color.White.copy(alpha = 0.7f))
                }
            }
        )
    }
}

private suspend fun changePassword(oldPassword: String, newPassword: String): String? {
    return try {
        val auth = FirebaseAuth.getInstance()
        val user = auth.currentUser ?: return "Sesi login tidak ditemukan."
        val email = user.email ?: return "Email akun tidak tersedia."

        val credential = EmailAuthProvider.getCredential(email, oldPassword)
        com.google.android.gms.tasks.Tasks.await(user.reauthenticate(credential))
        com.google.android.gms.tasks.Tasks.await(user.updatePassword(newPassword))
        null
    } catch (e: Exception) {
        e.localizedMessage ?: "Gagal mengganti password."
    }
}

@Composable
private fun PasswordField(
    placeholder: String,
    value: String,
    enabled: Boolean,
    onChange: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0x1FFFFFFF), RoundedCornerShape(12.dp))
            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        if (value.isEmpty()) {
            Text(text = placeholder, color = Color.White.copy(alpha = 0.4f), fontSize = 13.sp)
        }
        BasicTextField(
            value = value,
            onValueChange = onChange,
            enabled = enabled,
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White, fontSize = 13.sp),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun SettingsDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .padding(horizontal = 16.dp)
            .background(Color.White.copy(alpha = 0.1f))
    )
}

@Composable
private fun IosSettingsRowItem(
    icon: ImageVector,
    iconColor: Color,
    iconBg: Color,
    title: String,
    subtitle: String,
    showChevron: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(iconBg, RoundedCornerShape(12.dp))
                .border(1.dp, iconColor.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                ),
                color = Color.White
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = Color.White.copy(alpha = 0.65f)
            )
        }

        if (showChevron) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowForwardIos,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.45f),
                modifier = Modifier.size(14.dp)
            )
        }
    }
}
