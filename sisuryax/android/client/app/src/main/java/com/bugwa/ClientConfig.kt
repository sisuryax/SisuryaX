package com.bugwa

import android.content.Context
import android.util.Log

/**
 * Konfigurasi runtime untuk client.
 *
 * Tujuannya: pelanggan bisa mengganti adminUid / enrollKey TANPA membongkar
 * dan menandatangani ulang APK (yang akan mengubah SHA-1 dan berisiko
 * memutus Firebase App Check / API key restriction).
 *
 * Urutan prioritas:
 *   1. SharedPreferences  (hasil import, paling tinggi)
 *   2. File /Android/data/com.bugwa/files/sisuryax.conf
 *   3. assets/id.txt & assets/enroll.txt  (default dari build)
 *
 * Format sisuryax.conf (baris, key=value):
 *   admin_uid=ZJdf2KPVcGSILpKvdFO92Dt3azV2
 *   enroll_key=sx_enroll_xxxxxxxx
 */
object ClientConfig {

    private const val TAG = "ClientConfig"
    private const val PREFS = "bugwa_config"
    private const val KEY_UID = "admin_uid"
    private const val KEY_ENROLL = "enroll_key"
    private const val KEY_DEVICE_ID = "device_id"
    private const val ASSET_UID = "id.txt"
    private const val ASSET_ENROLL = "enroll.txt"
    const val CONFIG_FILE = "sisuryax.conf"

    fun adminUid(context: Context): String {
        val saved = prefs(context).getString(KEY_UID, "")?.trim().orEmpty()
        if (saved.isNotEmpty()) return saved
        return readAsset(context, ASSET_UID)
    }

    fun enrollKey(context: Context): String {
        val saved = prefs(context).getString(KEY_ENROLL, "")?.trim().orEmpty()
        if (saved.isNotEmpty()) return saved
        return readAsset(context, ASSET_ENROLL)
    }

    /**
     * ID perangkat stabil.
     *
     * `Settings.Secure.ANDROID_ID` berubah kalau APK di-sign ulang dengan
     * keystore berbeda, sehingga perangkat "baru" muncul di panel admin.
     * UUID lokal membuat identitas tetap sama walau APK di-repack / re-sign,
     * selama data aplikasi tidak dihapus.
     */
    fun deviceId(context: Context): String {
        val saved = prefs(context).getString(KEY_DEVICE_ID, "")?.trim().orEmpty()
        if (saved.isNotEmpty()) return saved
        val generated = java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 16)
        prefs(context).edit().putString(KEY_DEVICE_ID, generated).apply()
        return generated
    }

    fun hasRuntimeUid(context: Context): Boolean =
        prefs(context).getString(KEY_UID, "")?.trim().orEmpty().isNotEmpty()

    /** Simpan konfigurasi baru (dari file atau intent adb). */
    fun save(context: Context, adminUid: String?, enrollKey: String?) {
        val editor = prefs(context).edit()
        adminUid?.trim()?.takeIf { it.isNotEmpty() }?.let { editor.putString(KEY_UID, it) }
        enrollKey?.trim()?.takeIf { it.isNotEmpty() }?.let { editor.putString(KEY_ENROLL, it) }
        editor.apply()
        Log.d(TAG, "config saved: uid=${adminUid?.take(8)}")
    }

    /**
     * Impor dari /Android/data/com.bugwa/files/sisuryax.conf bila ada.
     * File di-rename setelah sukses supaya tidak diimpor berulang.
     */
    fun importExternal(context: Context) {
        try {
            val dir = context.getExternalFilesDir(null) ?: return
            val file = java.io.File(dir, CONFIG_FILE)
            if (!file.exists()) return

            val values = HashMap<String, String>()
            file.forEachLine { raw ->
                val line = raw.trim()
                if (line.isEmpty() || line.startsWith("#")) return@forEachLine
                val idx = line.indexOf('=')
                if (idx <= 0) return@forEachLine
                values[line.substring(0, idx).trim().lowercase()] =
                    line.substring(idx + 1).trim()
            }

            val uid = values["admin_uid"]
            val enroll = values["enroll_key"]
            if (uid.isNullOrBlank() && enroll.isNullOrBlank()) return

            save(context, uid, enroll)
            val done = java.io.File(dir, "$CONFIG_FILE.imported")
            if (done.exists()) done.delete()
            file.renameTo(done)
            Log.d(TAG, "config imported from external file")
        } catch (e: Exception) {
            Log.e(TAG, "importExternal failed", e)
        }
    }

    private fun readAsset(context: Context, name: String): String =
        try {
            context.assets.open(name).bufferedReader().use { it.readText().trim() }
        } catch (_: Exception) {
            ""
        }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
