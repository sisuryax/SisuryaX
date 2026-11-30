package com.sisuryax

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.sisuryax.data.RemoteConfig
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sisuryax.ui.screens.LoginScreen
import com.sisuryax.ui.screens.LoginViewModel
import com.sisuryax.ui.screens.MaintenanceScreen
import com.sisuryax.ui.screens.MainDashboardScreen
import com.sisuryax.ui.screens.SplashScreen
import com.sisuryax.ui.theme.DeepSpaceBlack
import com.sisuryax.ui.theme.SisuryaXAdminTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        TamperGuard.enforce(this)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SisuryaXAdminTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = DeepSpaceBlack
                ) {
                    SisuryaXAdminApp()
                }
            }
        }
    }
}

@Composable
fun SisuryaXAdminApp(
    viewModel: LoginViewModel = viewModel()
) {
    var isSplashActive by remember { mutableStateOf(true) }
    val loginState by viewModel.uiState.collectAsState()

    if (!isSplashActive && loginState.maintenance) {
        MaintenanceScreen()
        return
    }

    Crossfade(
        targetState = isSplashActive,
        animationSpec = tween(durationMillis = 500),
        label = "splashToMain"
    ) { showSplash ->
        if (showSplash) {
            SplashScreen(
                onAnimationComplete = {
                    isSplashActive = false
                }
            )
        } else {
            Crossfade(
                targetState = loginState.isSuccess,
                animationSpec = tween(durationMillis = 400),
                label = "loginToDashboard"
            ) { isSuccess ->
                if (isSuccess) {
                    MainDashboardScreen(
                        userProfile = loginState.userProfile,
                        onSignOut = viewModel::signOut
                    )
                } else {
                    LoginScreen(
                        viewModel = viewModel
                    )
                }
            }

            if (loginState.showKickedDialog) {
                AlertDialog(
                    onDismissRequest = { },
                    title = { Text("Sesi berakhir") },
                    text = {
                        Text("Akun ini baru saja login di perangkat lain. Untuk keamanan, sesi di perangkat ini dihentikan.")
                    },
                    confirmButton = {
                        TextButton(onClick = { viewModel.confirmKicked() }) {
                            Text("Keluar", color = Color(0xFF1D9BF0))
                        }
                    }
                )
            }

            if (loginState.licenseBlocked) {
                val ctx = LocalContext.current
                AlertDialog(
                    onDismissRequest = { viewModel.dismissLicenseBlocked() },
                    title = { Text("Lisensi belum aktif") },
                    text = {
                        Text(
                            "Akun ini belum memiliki lisensi.\n\n" +
                                "Beli license untuk mengaktifkan akses.\n" +
                                "Hubungi Telegram: " +
                                loginState.telegramUser.ifBlank { "@sisuryaofficialkuu" }
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            try {
                                ctx.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(com.sisuryax.data.RemoteConfig.telegramUrl()))
                                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                )
                            } catch (_: Exception) {}
                        }) {
                            Text("Beli License", color = Color(0xFF1D9BF0))
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { viewModel.dismissLicenseBlocked() }) {
                            Text("Tutup", color = Color.White.copy(alpha = 0.7f))
                        }
                    }
                )
            }

            if (loginState.newDeviceNotice) {
                AlertDialog(
                    onDismissRequest = { viewModel.dismissNewDeviceNotice() },
                    title = { Text("Login berhasil") },
                    text = {
                        Text("Perangkat baru terdeteksi pada akun ini. Password tidak dapat diubah selama 3 hari sejak login pertama di perangkat ini.")
                    },
                    confirmButton = {
                        TextButton(onClick = { viewModel.dismissNewDeviceNotice() }) {
                            Text("Mengerti", color = Color(0xFF1D9BF0))
                        }
                    }
                )
            }
        }
    }
}
