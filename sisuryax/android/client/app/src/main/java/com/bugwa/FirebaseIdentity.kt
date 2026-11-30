package com.bugwa

import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import java.util.concurrent.TimeUnit

/**
 * Identitas Firebase untuk client.
 *
 * Client tidak lagi menulis ke RTDB sebagai tamu. Setiap instalasi login
 * anonim, lalu mengikat dirinya ke node perangkat lewat `authUid`.
 * Aturan database hanya mengizinkan device menulis ke node miliknya sendiri.
 */
object FirebaseIdentity {

    @Volatile
    private var lastError: String? = null

    fun ensureSignedIn() {
        if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) return
        val auth = FirebaseAuth.getInstance()
        if (auth.currentUser != null) return
        try {
            Tasks.await(auth.signInAnonymously(), 20, TimeUnit.SECONDS)
            lastError = null
            android.util.Log.w("FirebaseIdentity", "signed in uid=" + (auth.currentUser?.uid ?: "null"))
        } catch (e: Exception) {
            lastError = e.message
            android.util.Log.e("FirebaseIdentity", "sign-in failed: " + e.message)
        }
    }

    fun uid(): String? = FirebaseAuth.getInstance().currentUser?.uid

    fun token(forceRefresh: Boolean = false): String? {
        if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) return null
        val user = FirebaseAuth.getInstance().currentUser ?: return null
        return try {
            Tasks.await(user.getIdToken(forceRefresh), 15, TimeUnit.SECONDS).token
        } catch (_: Exception) {
            null
        }
    }

    /** Tambahkan ?auth=<ID token> ke URL RTDB REST. */
    fun appendAuth(url: String): String {
        val t = token() ?: return url
        return if (url.contains('?')) "$url&auth=$t" else "$url?auth=$t"
    }
}
