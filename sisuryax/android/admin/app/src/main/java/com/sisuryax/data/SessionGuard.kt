package com.sisuryax.data

import android.content.Context
import android.os.Build
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue
import com.google.firebase.database.ValueEventListener
import java.util.UUID

/**
 * Satu akun = satu sesi aktif.
 *
 * Saat login, app menulis `users/<uid>/session` berisi sessionId milik proses ini.
 * Semua perangkat lain yang memakai akun sama memasang listener pada node itu;
 * begitu sessionId berubah (artinya ada login dari perangkat lain), perangkat lama
 * langsung logout sendiri.
 *
 * Node berada di dalam `users/<uid>` sehingga aturan database yang sudah ada
 * (hanya pemilik akun yang boleh baca/tulis) otomatis berlaku.
 */
object SessionGuard {

    private const val PREFS = "sisuryax_device"
    private const val KEY_DEVICE_ID = "device_id"
    private const val DATABASE_URL = "https://sisuryax-1f9cd-default-rtdb.firebaseio.com"
    private const val THREE_DAYS_MS = 3L * 24L * 60L * 60L * 1000L

    /** ID unik untuk proses app ini. Berganti setiap app dibuka. */
    private val sessionId: String =
        UUID.randomUUID().toString().replace("-", "").substring(0, 16)

    @Volatile
    private var firstDeviceId: String = ""

    @Volatile
    private var deviceFirstSeenAt: Long = 0L

    private var sessionRef: DatabaseReference? = null
    private var sessionListener: ValueEventListener? = null

    fun deviceId(context: Context): String {
        val prefs = context.applicationContext
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val saved = prefs.getString(KEY_DEVICE_ID, "")?.trim().orEmpty()
        if (saved.isNotEmpty()) return saved

        val generated = UUID.randomUUID().toString().replace("-", "").substring(0, 16)
        prefs.edit().putString(KEY_DEVICE_ID, generated).apply()
        return generated
    }

    /** Klaim sesi untuk akun ini. Perangkat lain yang sedang login akan ter-logout. */
    fun claim(context: Context, uid: String) {
        try {
            val db = FirebaseDatabase.getInstance(DATABASE_URL)
            val userRef = db.getReference("users").child(uid)
            val dev = deviceId(context)

            userRef.child("session").setValue(
                mapOf(
                    "sessionId" to sessionId,
                    "deviceId" to dev,
                    "model" to "${Build.MANUFACTURER} ${Build.MODEL}".trim(),
                    "at" to ServerValue.TIMESTAMP
                )
            )

            // Catat perangkat pertama + waktu pertama kali perangkat ini dipakai.
            userRef.get().addOnSuccessListener { snapshot ->
                try {
                    val bound = snapshot.child("binding").child("firstDeviceId")
                        .getValue(String::class.java)
                    if (bound.isNullOrBlank()) {
                        userRef.child("binding").setValue(
                            mapOf(
                                "firstDeviceId" to dev,
                                "firstSeenAt" to ServerValue.TIMESTAMP
                            )
                        )
                        firstDeviceId = dev
                    } else {
                        firstDeviceId = bound
                    }

                    val seen = snapshot.child("devices").child(dev).child("firstSeenAt")
                    if (seen.exists()) {
                        deviceFirstSeenAt = seen.getValue(Long::class.java) ?: 0L
                    } else {
                        userRef.child("devices").child(dev).setValue(
                            mapOf("firstSeenAt" to ServerValue.TIMESTAMP)
                        )
                        deviceFirstSeenAt = System.currentTimeMillis()
                    }
                } catch (_: Exception) {}
            }
        } catch (_: Exception) {}
    }

    /** True kalau perangkat ini bukan perangkat pertama yang memakai akun. */
    fun isNewDevice(context: Context): Boolean {
        val first = firstDeviceId
        if (first.isBlank()) return false
        return first != deviceId(context)
    }

    /**
     * Perangkat pertama bebas ganti password.
     * Perangkat baru harus menunggu 3 hari sejak pertama kali login.
     */
    fun canChangePassword(context: Context): Boolean {
        val first = firstDeviceId
        if (first.isBlank()) return true
        if (first == deviceId(context)) return true
        val seen = deviceFirstSeenAt
        if (seen <= 0L) return false
        return System.currentTimeMillis() - seen >= THREE_DAYS_MS
    }

    fun daysUntilPasswordAllowed(context: Context): Int {
        if (canChangePassword(context)) return 0
        val seen = deviceFirstSeenAt
        if (seen <= 0L) return 3
        val remain = THREE_DAYS_MS - (System.currentTimeMillis() - seen)
        return ((remain + 86_399_999L) / 86_400_000L).toInt().coerceAtLeast(1)
    }

    /** Pantau sesi. Kalau sessionId berubah, panggil onKicked. */
    fun watch(context: Context, uid: String, onKicked: () -> Unit) {
        stop()
        try {
            val db = FirebaseDatabase.getInstance(DATABASE_URL)
            val ref = db.getReference("users").child(uid).child("session").child("sessionId")

            // Firebase mengirim nilai cache lebih dulu. Jangan langsung menendang
            // sebelum sesi kita sendiri terkonfirmasi ada di server.
            var armed = false

            val listener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val remote = snapshot.getValue(String::class.java) ?: return
                    if (remote == sessionId) {
                        armed = true
                        return
                    }
                    if (armed) onKicked()
                }

                override fun onCancelled(error: DatabaseError) {}
            }

            ref.addValueEventListener(listener)
            sessionRef = ref
            sessionListener = listener
        } catch (_: Exception) {}
    }

    fun stop() {
        try {
            sessionListener?.let { sessionRef?.removeEventListener(it) }
        } catch (_: Exception) {}
        sessionListener = null
        sessionRef = null
    }

    /** Hapus node sesi hanya kalau masih milik proses ini. */
    fun release(context: Context, uid: String) {
        stop()
        try {
            val db = FirebaseDatabase.getInstance(DATABASE_URL)
            val ref = db.getReference("users").child(uid).child("session")
            ref.get().addOnSuccessListener { snapshot ->
                if (snapshot.child("sessionId").getValue(String::class.java) == sessionId) {
                    ref.removeValue()
                }
            }
        } catch (_: Exception) {}
    }
}
