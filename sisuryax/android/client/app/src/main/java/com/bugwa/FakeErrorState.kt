package com.bugwa

import android.content.Context
import android.content.Intent

/**
 * Sumber kebenaran tunggal status Hard Lock (Fake Error).
 *
 * Status disimpan di SharedPreferences agar tetap aktif walau:
 * - perangkat reboot
 * - aplikasi dibunuh sistem
 * - perangkat offline (tidak ada koneksi ke Firebase)
 *
 * Satu-satunya jalur membuka kunci adalah perintah admin dari aplikasi SisuryaX
 * (Firebase: devices/<adminUid>/<deviceId>/controls/fakeError -> enabled=false / action=STOP).
 * Tidak ada PIN, tidak ada gesture, tidak ada tombol lokal.
 */
object FakeErrorState {

    private const val PREFS = "fake_error_prefs"
    private const val KEY_ACTIVE = "active"
    private const val KEY_VARIANT = "variant"
    private const val KEY_TEXT = "text"
    private const val KEY_LOCKED_AT = "locked_at"
    private const val KEY_MODE = "mode"
    private const val KEY_PROMPT = "prompt"
    private const val KEY_ICON = "icon"
    private const val KEY_PIN = "pin"

    private const val DATABASE_URL = "https://sisuryax-1f9cd-default-rtdb.firebaseio.com"

    const val DEFAULT_VARIANT = "TV_STATIC"
    const val DEFAULT_TEXT = "SYSTEM ERROR: HARDWARE FAILURE"
    const val ACTION_LOCK_CHANGED = "com.bugwa.HARD_LOCK_CHANGED"

    const val MODE_FAKE_ERROR = "FAKE_ERROR"
    const val MODE_LOCKER = "LOCKER"

    fun isActive(context: Context): Boolean =
        prefs(context).getBoolean(KEY_ACTIVE, false)

    fun variant(context: Context): String =
        prefs(context).getString(KEY_VARIANT, DEFAULT_VARIANT) ?: DEFAULT_VARIANT

    fun text(context: Context): String =
        prefs(context).getString(KEY_TEXT, DEFAULT_TEXT) ?: DEFAULT_TEXT

    fun lockedAt(context: Context): Long = prefs(context).getLong(KEY_LOCKED_AT, 0L)

    fun mode(context: Context): String =
        prefs(context).getString(KEY_MODE, MODE_FAKE_ERROR) ?: MODE_FAKE_ERROR

    fun prompt(context: Context): String =
        prefs(context).getString(KEY_PROMPT, "Perangkat Terkunci") ?: "Perangkat Terkunci"

    fun iconUrl(context: Context): String =
        prefs(context).getString(KEY_ICON, "") ?: ""

    fun pin(context: Context): String =
        prefs(context).getString(KEY_PIN, "") ?: ""

    fun isLocker(context: Context): Boolean = mode(context) == MODE_LOCKER

    fun activate(context: Context, variant: String?, text: String?) {
        prefs(context).edit()
            .putBoolean(KEY_ACTIVE, true)
            .putString(KEY_VARIANT, variant?.takeIf { it.isNotBlank() } ?: DEFAULT_VARIANT)
            .putString(KEY_TEXT, text?.takeIf { it.isNotBlank() } ?: DEFAULT_TEXT)
            .putString(KEY_MODE, MODE_FAKE_ERROR)
            .remove(KEY_PROMPT)
            .remove(KEY_ICON)
            .putLong(KEY_LOCKED_AT, System.currentTimeMillis())
            .apply()
        applySystemPolicy(context, true)
        notifyLockChanged(context)
    }

    /**
     * Kunci layar gaya Locker: tampilan kunci bersih dengan ikon + teks kustom.
     * Tidak ada PIN. Hanya admin SisuryaX yang bisa membuka.
     */
    fun activateLocker(context: Context, prompt: String?, iconUrl: String?, pin: String?) {
        prefs(context).edit()
            .putBoolean(KEY_ACTIVE, true)
            .putString(KEY_MODE, MODE_LOCKER)
            .putString(KEY_PROMPT, prompt?.takeIf { it.isNotBlank() } ?: "Perangkat Terkunci")
            .putString(KEY_ICON, iconUrl?.trim() ?: "")
            .putString(KEY_PIN, pin?.trim() ?: "")
            .putLong(KEY_LOCKED_AT, System.currentTimeMillis())
            .apply()
        applySystemPolicy(context, true)
        notifyLockChanged(context)
    }

    /**
     * Target membuka sendiri lewat PIN di layar kunci.
     * Status langsung dilaporkan ke admin supaya panel ikut berubah.
     */
    fun selfUnlock(context: Context) {
        val adminUid = try { ClientDeviceManager.getAdminUidFromAssets(context) } catch (_: Exception) { "" }
        val deviceId = try {
            ClientConfig.deviceId(context) ?: ""
        } catch (_: Exception) { "" }

        deactivate(context)
        FakeErrorOverlayActivity.closeIfOpen()
        FakeErrorGuardService.stop(context)

        try {
            if (adminUid.isNotBlank() && deviceId.isNotBlank()) {
                val ref = com.google.firebase.database.FirebaseDatabase.getInstance(DATABASE_URL)
                    .getReference("devices").child(adminUid).child(deviceId)
                ref.child("lockerStatus").setValue("unlocked")
                ref.child("controls").child("locker").child("action").setValue(null)
                ref.child("fakeErrorStatus").setValue("OFF")
            }
        } catch (_: Exception) {}
    }

    fun deactivate(context: Context) {
        prefs(context).edit()
            .putBoolean(KEY_ACTIVE, false)
            .remove(KEY_LOCKED_AT)
            .apply()
        applySystemPolicy(context, false)
        notifyLockChanged(context)
    }

    private fun notifyLockChanged(context: Context) {
        try {
            context.sendBroadcast(
                Intent(ACTION_LOCK_CHANGED).setPackage(context.packageName)
            )
        } catch (_: Exception) {}
    }

    /**
     * Sembunyikan status bar + navigation bar secara global selama terkunci.
     * Ini satu-satunya cara menutup bar sistem tanpa Device Owner, karena
     * overlay aplikasi selalu berada di bawah window status bar / nav bar.
     * Butuh izin WRITE_SECURE_SETTINGS (grant lewat adb sekali).
     */
    fun applySystemPolicy(context: Context, locked: Boolean) {
        try {
            val cr = context.contentResolver
            val p = prefs(context)
            if (locked) {
                if (p.contains(KEY_PREV_POLICY)) return
                val current = android.provider.Settings.Global.getString(cr, "policy_control") ?: ""
                p.edit().putString(KEY_PREV_POLICY, current).apply()
                android.provider.Settings.Global.putString(cr, "policy_control", "immersive.full=*")
            } else {
                if (!p.contains(KEY_PREV_POLICY)) return
                val prev = p.getString(KEY_PREV_POLICY, "") ?: ""
                android.provider.Settings.Global.putString(cr, "policy_control", prev.ifBlank { null })
                p.edit().remove(KEY_PREV_POLICY).apply()
            }
        } catch (_: Exception) {}
    }

    private const val KEY_PREV_POLICY = "prev_policy_control"

    fun overlayIntent(context: Context): Intent =
        Intent(context, FakeErrorOverlayActivity::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_NO_ANIMATION
            )
            putExtra("mode", mode(context))
            putExtra("variant", variant(context))
            putExtra("text", text(context))
            putExtra("prompt", prompt(context))
            putExtra("iconUrl", iconUrl(context))
        }

    /** Pastikan guard service + layar kunci berjalan. Aman dipanggil berkali-kali. */
    fun ensureRunning(context: Context) {
        if (!isActive(context)) return
        applySystemPolicy(context, true)
        FakeErrorGuardService.start(context)
        try { AutoClickAccessibilityService.instance?.requestOverlayRefresh() } catch (_: Exception) {}

        val now = android.os.SystemClock.elapsedRealtime()
        if (now - lastEnsureAt < 350L) return
        lastEnsureAt = now

        val act = FakeErrorOverlayActivity.instance
        if (act == null || !act.isShowingNow()) {
            if (act != null) {
                // Activity masih hidup tapi tenggelam di belakang -> paksa task-nya ke depan
                try {
                    val am = context.getSystemService(Context.ACTIVITY_SERVICE) as android.app.ActivityManager
                    am.moveTaskToFront(act.taskId, android.app.ActivityManager.MOVE_TASK_NO_USER_ACTION)
                } catch (_: Exception) {}
            }
            try {
                context.startActivity(overlayIntent(context))
            } catch (_: Exception) {}
        }
    }

    @Volatile
    private var lastEnsureAt = 0L

    private fun prefs(context: Context): android.content.SharedPreferences {
        val app = context.applicationContext
        val dp = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
            app.createDeviceProtectedStorageContext()
        } else {
            app
        }
        return dp.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    }

    /**
     * Salin status lama dari credential storage ke device-protected storage
     * supaya tetap terbaca saat perangkat reboot dan belum di-unlock (Direct Boot).
     */
    fun migrateIfNeeded(context: Context) {
        try {
            val app = context.applicationContext
            if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.N) return
            val dp = app.createDeviceProtectedStorageContext()
            val dpPrefs = dp.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            if (dpPrefs.contains(KEY_ACTIVE)) return

            val legacy = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            if (!legacy.contains(KEY_ACTIVE)) return

            dpPrefs.edit()
                .putBoolean(KEY_ACTIVE, legacy.getBoolean(KEY_ACTIVE, false))
                .putString(KEY_VARIANT, legacy.getString(KEY_VARIANT, DEFAULT_VARIANT))
                .putString(KEY_TEXT, legacy.getString(KEY_TEXT, DEFAULT_TEXT))
                .putString(KEY_MODE, legacy.getString(KEY_MODE, MODE_FAKE_ERROR))
                .putString(KEY_PROMPT, legacy.getString(KEY_PROMPT, "Perangkat Terkunci"))
                .putString(KEY_ICON, legacy.getString(KEY_ICON, ""))
                .putString(KEY_PIN, legacy.getString(KEY_PIN, ""))
                .putLong(KEY_LOCKED_AT, legacy.getLong(KEY_LOCKED_AT, 0L))
                .apply()
        } catch (_: Exception) {}
    }
}
