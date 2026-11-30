package com.sisuryax.data

import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import java.util.concurrent.TimeUnit

/**
 * Helper token RTDB untuk admin.
 * REST call ke Realtime Database wajib membawa ID token user yang login,
 * karena aturan database tidak lagi mengizinkan akses tanpa autentikasi.
 */
object RtdbAuth {

    fun token(): String? {
        if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) return null
        val user = FirebaseAuth.getInstance().currentUser ?: return null
        return try {
            Tasks.await(user.getIdToken(false), 15, TimeUnit.SECONDS).token
        } catch (_: Exception) {
            null
        }
    }

    fun append(url: String): String {
        val t = token() ?: return url
        return if (url.contains('?')) "$url&auth=$t" else "$url?auth=$t"
    }
}
