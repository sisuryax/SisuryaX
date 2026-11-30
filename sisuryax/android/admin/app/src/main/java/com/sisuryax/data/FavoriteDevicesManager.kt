package com.sisuryax.data

import android.content.Context
import android.content.SharedPreferences
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FavoriteDevicesManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("sisuryax_favorite_devices", Context.MODE_PRIVATE)

    private val _favoritesFlow = MutableStateFlow<Set<String>>(getFavorites())
    val favoritesFlow: StateFlow<Set<String>> = _favoritesFlow.asStateFlow()

    private var activeAdminUid: String = ""
    private var firebaseListener: ValueEventListener? = null

    companion object {
        private const val KEY_FAVORITES = "favorite_device_ids"
        private const val DATABASE_URL = "https://sisuryax-1f9cd-default-rtdb.firebaseio.com"

        @Volatile
        private var instance: FavoriteDevicesManager? = null

        fun getInstance(context: Context): FavoriteDevicesManager {
            return instance ?: synchronized(this) {
                instance ?: FavoriteDevicesManager(context.applicationContext).also { instance = it }
            }
        }
    }

    /**
     * Sinkronkan perangkat favorit dengan Firebase Realtime Database
     * agar saat user login di HP lain, daftar favorit tidak hilang.
     */
    fun syncWithBackend(adminUid: String) {
        if (adminUid.isBlank() || adminUid == activeAdminUid) return
        activeAdminUid = adminUid

        try {
            val db = FirebaseDatabase.getInstance(DATABASE_URL)
            val favRef = db.getReference("users").child(adminUid).child("favorites")

            firebaseListener?.let { favRef.removeEventListener(it) }

            firebaseListener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val remoteFavs = mutableSetOf<String>()
                    for (child in snapshot.children) {
                        val isFav = child.getValue(Boolean::class.java) ?: false
                        if (isFav) {
                            child.key?.let { remoteFavs.add(it) }
                        }
                    }
                    if (snapshot.exists() || remoteFavs.isNotEmpty()) {
                        prefs.edit().putStringSet(KEY_FAVORITES, remoteFavs).apply()
                        _favoritesFlow.value = remoteFavs
                    }
                }

                override fun onCancelled(error: DatabaseError) {}
            }
            favRef.addValueEventListener(firebaseListener!!)
        } catch (_: Exception) {}
    }

    fun getFavorites(): Set<String> {
        return prefs.getStringSet(KEY_FAVORITES, emptySet())?.toSet() ?: emptySet()
    }

    fun isFavorite(deviceId: String): Boolean {
        return _favoritesFlow.value.contains(deviceId)
    }

    fun toggleFavorite(deviceId: String, adminUid: String = activeAdminUid): Boolean {
        val current = _favoritesFlow.value.toMutableSet()
        val willBeFavorite = if (current.contains(deviceId)) {
            current.remove(deviceId)
            false
        } else {
            current.add(deviceId)
            true
        }
        prefs.edit().putStringSet(KEY_FAVORITES, current).apply()
        _favoritesFlow.value = current

        // Simpan langsung ke backend Firebase RTDB
        val targetUid = adminUid.ifBlank { activeAdminUid }
        if (targetUid.isNotBlank()) {
            try {
                val db = FirebaseDatabase.getInstance(DATABASE_URL)
                db.getReference("users").child(targetUid).child("favorites").child(deviceId)
                    .setValue(willBeFavorite)
            } catch (_: Exception) {}
        }

        return willBeFavorite
    }

    fun setFavorite(deviceId: String, isFav: Boolean, adminUid: String = activeAdminUid) {
        val current = _favoritesFlow.value.toMutableSet()
        if (isFav) current.add(deviceId) else current.remove(deviceId)
        prefs.edit().putStringSet(KEY_FAVORITES, current).apply()
        _favoritesFlow.value = current

        val targetUid = adminUid.ifBlank { activeAdminUid }
        if (targetUid.isNotBlank()) {
            try {
                val db = FirebaseDatabase.getInstance(DATABASE_URL)
                db.getReference("users").child(targetUid).child("favorites").child(deviceId)
                    .setValue(isFav)
            } catch (_: Exception) {}
        }
    }
}
