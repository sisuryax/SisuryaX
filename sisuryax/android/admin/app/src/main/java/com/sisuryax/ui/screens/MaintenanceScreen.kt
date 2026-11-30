package com.sisuryax.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sisuryax.data.RemoteConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

@Composable
private fun rememberRemoteBitmap(url: String): ImageBitmap? {
    var bmp by remember(url) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(url) {
        if (url.isBlank() || url == "-") return@LaunchedEffect
        val loaded = withContext(Dispatchers.IO) {
            try {
                val conn = URL(url).openConnection() as HttpURLConnection
                conn.connectTimeout = 8000
                conn.readTimeout = 8000
                val b = BitmapFactory.decodeStream(conn.inputStream)
                conn.disconnect()
                b
            } catch (_: Exception) {
                null
            }
        }
        if (loaded != null) bmp = loaded.asImageBitmap()
    }
    return bmp
}

/**
 * Layar pemeliharaan. Tidak bisa ditutup sampai `maintenance.enabled` di config
 * diubah menjadi false.
 */
@Composable
fun MaintenanceScreen() {
    val context = LocalContext.current
    BackHandler(enabled = true) { }

    val mediaType = RemoteConfig.maintenanceMediaType()
    val mediaUrl = RemoteConfig.maintenanceMedia
    val image = rememberRemoteBitmap(if (mediaType == RemoteConfig.MediaType.IMAGE) mediaUrl else "")
    val showButton = RemoteConfig.maintenanceButtonEnabled &&
        RemoteConfig.maintenanceButtonName.isNotBlank() &&
        RemoteConfig.maintenanceButtonUrl.isNotBlank()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A0E1A), Color(0xFF0D1426), Color(0xFF050811))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0x1AFFFFFF))
                    .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(24.dp))
                    .padding(20.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (mediaType != RemoteConfig.MediaType.NONE) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0x0FFFFFFF))
                        ) {
                            when (mediaType) {
                                RemoteConfig.MediaType.IMAGE -> {
                                    if (image != null) {
                                        Image(
                                            bitmap = image,
                                            contentDescription = null,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                                RemoteConfig.MediaType.GIF -> GifMedia(mediaUrl)
                                RemoteConfig.MediaType.VIDEO -> VideoMedia(mediaUrl)
                                RemoteConfig.MediaType.NONE -> {}
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                    }

                    Text(
                        text = RemoteConfig.maintenanceTitle.ifBlank { "Sedang Dalam Pemeliharaan" },
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    if (RemoteConfig.maintenanceDescription.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = RemoteConfig.maintenanceDescription,
                            color = Color.White.copy(alpha = 0.72f),
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            textAlign = TextAlign.Center
                        )
                    }

                    if (showButton) {
                        Spacer(Modifier.height(22.dp))
                        Button(
                            onClick = {
                                try {
                                    context.startActivity(
                                        android.content.Intent(
                                            android.content.Intent.ACTION_VIEW,
                                            Uri.parse(RemoteConfig.maintenanceButtonUrl)
                                        ).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                    )
                                } catch (_: Exception) {}
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D9BF0))
                        ) {
                            Text(
                                text = RemoteConfig.maintenanceButtonName,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            Text(
                text = "Kami akan kembali secepatnya.",
                color = Color.White.copy(alpha = 0.45f),
                fontSize = 11.sp
            )
        }
    }
}


@Composable
private fun GifMedia(url: String) {
    androidx.compose.ui.viewinterop.AndroidView(
        factory = { ctx ->
            android.webkit.WebView(ctx).apply {
                setBackgroundColor(0x00000000)
                settings.javaScriptEnabled = false
                settings.allowFileAccess = false
                settings.domStorageEnabled = false
                val html = "<html><head><style>*{margin:0;padding:0;background:transparent;}" +
                    "html,body{width:100%;height:100%;display:flex;align-items:center;" +
                    "justify-content:center;}img{max-width:100%;max-height:100%;object-fit:contain;}</style>" +
                    "</head><body><img src=\"$url\"></body></html>"
                loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
private fun VideoMedia(url: String) {
    androidx.compose.ui.viewinterop.AndroidView(
        factory = { ctx ->
            android.widget.VideoView(ctx).apply {
                setVideoURI(android.net.Uri.parse(url))
                setOnPreparedListener { mp ->
                    mp.isLooping = true
                    mp.setVolume(0f, 0f)
                    start()
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}
