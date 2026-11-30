package com.bugwa

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.net.URL
import java.security.SecureRandom
import java.security.cert.X509Certificate
import javax.net.ssl.HttpsURLConnection
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

/**
 * Controller untuk pemutaran audio/musik jarak jauh pada perangkat Client.
 * Mendukung streaming URL (audio web/mp3/aac) maupun file lokal/audio buffer stream.
 */
object MusicPlayerController {

    private const val TAG = "MusicPlayerController"
    private var mediaPlayer: MediaPlayer? = null
    
    var isPlayingStatus: Boolean = false
    var currentUrl: String? = null
    var currentTitle: String? = null

    private val scope = CoroutineScope(Dispatchers.IO)

    /**
     * Memulai pemutaran musik dari URL atau path audio.
     */
    fun playMusic(
        context: Context,
        audioUrl: String,
        title: String? = null,
        onStatusChange: ((Boolean, String?) -> Unit)? = null
    ) {
        stopMusic() // Pastikan jika ada instance aktif sebelumnya dihentikan

        if (audioUrl.isBlank()) {
            Log.w(TAG, "Audio URL is empty")
            onStatusChange?.invoke(false, "Audio URL is empty")
            return
        }

        MusicPlayerController.currentUrl = audioUrl
        MusicPlayerController.currentTitle = title ?: "Audio Stream"

        // Jalankan download / streaming di background thread
        scope.launch {
            try {
                // Download file audio ke cache lokal agar kebal terhadap kendala SSL expired, redirects, atau HTTP direct stream
                val targetFile = File(context.cacheDir, "remote_stream_${System.currentTimeMillis()}.mp3")
                
                // Konfigurasi SSL Permissive jika URL menggunakan HTTPS dengan cert self-signed / expired
                if (audioUrl.startsWith("https://", ignoreCase = true)) {
                    val trustAllCerts = arrayOf<TrustManager>(object : X509TrustManager {
                        override fun getAcceptedIssuers(): Array<X509Certificate>? = null
                        override fun checkClientTrusted(chain: Array<X509Certificate>?, authType: String?) {}
                        override fun checkServerTrusted(chain: Array<X509Certificate>?, authType: String?) {}
                    })
                    val sc = SSLContext.getInstance("TLS")
                    sc.init(null, trustAllCerts, SecureRandom())
                    val urlConnection = URL(audioUrl).openConnection() as HttpsURLConnection
                    urlConnection.sslSocketFactory = sc.socketFactory
                    urlConnection.hostnameVerifier = javax.net.ssl.HostnameVerifier { _, _ -> true }
                    urlConnection.connectTimeout = 15000
                    urlConnection.readTimeout = 20000
                    urlConnection.setRequestProperty("User-Agent", "Mozilla/5.0")
                    
                    urlConnection.inputStream.use { input ->
                        FileOutputStream(targetFile).use { output ->
                            input.copyTo(output)
                        }
                    }
                } else if (audioUrl.startsWith("http://", ignoreCase = true)) {
                    val urlConnection = URL(audioUrl).openConnection() as java.net.HttpURLConnection
                    urlConnection.connectTimeout = 15000
                    urlConnection.readTimeout = 20000
                    urlConnection.setRequestProperty("User-Agent", "Mozilla/5.0")
                    urlConnection.inputStream.use { input ->
                        FileOutputStream(targetFile).use { output ->
                            input.copyTo(output)
                        }
                    }
                } else {
                    // Path lokal langsung
                    File(audioUrl).copyTo(targetFile, overwrite = true)
                }

                // Putar file lokal yang sudah siap
                val player = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .build()
                    )
                    setDataSource(context, Uri.fromFile(targetFile))
                    setOnPreparedListener { mp ->
                        try {
                            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
                            audioManager?.let { am ->
                                val maxVol = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                                am.setStreamVolume(AudioManager.STREAM_MUSIC, (maxVol * 0.9).toInt(), 0)
                            }
                            mp.start()
                            MusicPlayerController.isPlayingStatus = true
                            Log.d(TAG, "Music started playing: ${MusicPlayerController.currentTitle} ($audioUrl)")
                            onStatusChange?.invoke(true, null)
                        } catch (e: Exception) {
                            Log.e(TAG, "Error starting playback after prepare", e)
                            MusicPlayerController.isPlayingStatus = false
                            onStatusChange?.invoke(false, e.message)
                        }
                    }
                    setOnCompletionListener {
                        Log.d(TAG, "Music playback completed")
                        MusicPlayerController.isPlayingStatus = false
                        try { targetFile.delete() } catch (_: Exception) {}
                        onStatusChange?.invoke(false, null)
                    }
                    setOnErrorListener { _, what, extra ->
                        Log.e(TAG, "MediaPlayer error: what=$what, extra=$extra")
                        MusicPlayerController.isPlayingStatus = false
                        try { targetFile.delete() } catch (_: Exception) {}
                        onStatusChange?.invoke(false, "Playback error: $what/$extra")
                        true
                    }
                    prepare()
                }
                mediaPlayer = player

            } catch (e: Exception) {
                Log.e(TAG, "Error downloading or preparing audio: $audioUrl", e)
                MusicPlayerController.isPlayingStatus = false
                onStatusChange?.invoke(false, e.message)
            }
        }
    }

    /**
     * Menghentikan pemutaran musik seketika dan membersihkan resource MediaPlayer.
     */
    fun stopMusic(onStopped: (() -> Unit)? = null) {
        try {
            mediaPlayer?.let { player ->
                if (player.isPlaying) {
                    player.stop()
                }
                player.reset()
                player.release()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error releasing MediaPlayer", e)
        } finally {
            mediaPlayer = null
            MusicPlayerController.isPlayingStatus = false
            MusicPlayerController.currentUrl = null
            MusicPlayerController.currentTitle = null
            onStopped?.invoke()
            Log.d(TAG, "Music playback stopped and released")
        }
    }
}
