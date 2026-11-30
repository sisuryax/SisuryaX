package com.sisuryax.data

import android.os.Build
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

data class LoginHistoryItem(
    val id: String = "",
    val timestamp: Long = 0L,
    val deviceBrand: String = "",
    val deviceModel: String = "",
    val androidVersion: String = "",
    val ipAddress: String = "",
    val country: String = "",
    val city: String = "",
    val isFirstLogin: Boolean = false
)

class LoginHistoryRepository {
    private val databaseUrl = "https://sisuryax-1f9cd-default-rtdb.firebaseio.com"

    private val database: FirebaseDatabase by lazy {
        try {
            FirebaseDatabase.getInstance(databaseUrl)
        } catch (_: Exception) {
            FirebaseDatabase.getInstance()
        }
    }

    /**
     * Catat riwayat login admin ke Firebase Realtime Database
     * Path: users/{uid}/login_history/{historyId}
     */
    suspend fun recordLoginHistory(adminUid: String) = withContext(Dispatchers.IO) {
        if (adminUid.isBlank()) return@withContext

        // Ambil IP & Lokasi secara async & non-blocking
        var ip = "127.0.0.1"
        var country = "Indonesia (ID)"
        var city = ""

        try {
            val url = URL("https://ipapi.co/json/")
            val conn = url.openConnection() as HttpURLConnection
            conn.connectTimeout = 4000
            conn.readTimeout = 4000
            conn.setRequestProperty("User-Agent", "SisuryaX-Admin")
            if (conn.responseCode == 200) {
                val resp = conn.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(resp)
                ip = json.optString("ip", ip)
                val cName = json.optString("country_name", "")
                val cCode = json.optString("country_code", "")
                if (cName.isNotEmpty()) {
                    country = "$cName ($cCode)"
                }
                city = json.optString("city", "")
            }
        } catch (_: Exception) {
            // Fallback default network info
            try {
                val url = URL("https://api.ipify.org")
                val conn = url.openConnection() as HttpURLConnection
                conn.connectTimeout = 3000
                conn.readTimeout = 3000
                if (conn.responseCode == 200) {
                    ip = conn.inputStream.bufferedReader().use { it.readText() }.trim()
                }
            } catch (_: Exception) {}
        }

        val brand = Build.MANUFACTURER.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
        val model = Build.MODEL
        val androidVer = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"
        val now = System.currentTimeMillis()

        try {
            val historyRef = database.getReference("users").child(adminUid).child("login_history")
            val newKey = historyRef.push().key ?: "${now}_${System.nanoTime()}"

            // Cek apakah ini login pertama menggunakan Firebase SDK
            val isFirst = kotlinx.coroutines.suspendCancellableCoroutine<Boolean> { cont ->
                historyRef.limitToFirst(1).addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        if (cont.isActive) {
                            cont.resume(snapshot.childrenCount == 0L, null)
                        }
                    }

                    override fun onCancelled(error: DatabaseError) {
                        if (cont.isActive) {
                            cont.resume(false, null)
                        }
                    }
                })
            }

            val dataMap = mapOf(
                "id" to newKey,
                "timestamp" to now,
                "deviceBrand" to brand,
                "deviceModel" to model,
                "androidVersion" to androidVer,
                "ipAddress" to ip,
                "country" to country,
                "city" to city,
                "isFirstLogin" to isFirst
            )

            // Simpan langsung via SDK
            historyRef.child(newKey).setValue(dataMap)

            // Jika first login, simpan juga first_login_timestamp permanen jika belum ada
            if (isFirst) {
                val firstLoginRef = database.getReference("users").child(adminUid).child("first_login_timestamp")
                firstLoginRef.setValue(now)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Ambil riwayat login pengguna secara realtime flow
     */
    fun observeLoginHistory(adminUid: String): Flow<List<LoginHistoryItem>> = callbackFlow {
        if (adminUid.isBlank()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        val historyRef = database.getReference("users").child(adminUid).child("login_history")

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<LoginHistoryItem>()
                for (child in snapshot.children) {
                    val id = child.child("id").getValue(String::class.java) ?: child.key.orEmpty()
                    val timestamp = child.child("timestamp").getValue(Long::class.java) ?: 0L
                    val deviceBrand = child.child("deviceBrand").getValue(String::class.java).orEmpty()
                    val deviceModel = child.child("deviceModel").getValue(String::class.java).orEmpty()
                    val androidVersion = child.child("androidVersion").getValue(String::class.java).orEmpty()
                    val ipAddress = child.child("ipAddress").getValue(String::class.java).orEmpty()
                    val country = child.child("country").getValue(String::class.java).orEmpty()
                    val city = child.child("city").getValue(String::class.java).orEmpty()
                    val isFirst = child.child("isFirstLogin").getValue(Boolean::class.java) ?: false

                    list.add(
                        LoginHistoryItem(
                            id = id,
                            timestamp = timestamp,
                            deviceBrand = deviceBrand,
                            deviceModel = deviceModel,
                            androidVersion = androidVersion,
                            ipAddress = ipAddress,
                            country = country,
                            city = city,
                            isFirstLogin = isFirst
                        )
                    )
                }

                // Urutkan riwayat dari yang paling baru ke lama
                val sorted = list.sortedByDescending { it.timestamp }
                trySend(sorted)
            }

            override fun onCancelled(error: DatabaseError) {
                trySend(emptyList())
            }
        }

        historyRef.addValueEventListener(listener)

        awaitClose {
            historyRef.removeEventListener(listener)
        }
    }
}
