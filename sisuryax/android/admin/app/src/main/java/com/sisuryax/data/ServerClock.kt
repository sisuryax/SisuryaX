package com.sisuryax.data

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

/**
 * Waktu server Firebase.
 *
 * Status online/offline tidak boleh dibandingkan dengan jam lokal HP admin,
 * karena jam antar perangkat bisa selisih menit. Nilai offset dari
 * `.info/serverTimeOffset` dipakai supaya perbandingan `lastSeen` konsisten.
 */
object ServerClock {

    @Volatile
    private var offsetMs: Long = 0L

    @Volatile
    private var started = false

    fun now(): Long = System.currentTimeMillis() + offsetMs

    fun start(db: FirebaseDatabase) {
        if (started) return
        started = true
        try {
            db.getReference(".info/serverTimeOffset")
                .addValueEventListener(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        offsetMs = (snapshot.value as? Number)?.toLong() ?: 0L
                    }

                    override fun onCancelled(error: DatabaseError) {}
                })
        } catch (_: Exception) {}
    }
}
