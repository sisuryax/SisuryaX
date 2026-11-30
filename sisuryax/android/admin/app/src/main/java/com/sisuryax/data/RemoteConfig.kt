package com.sisuryax.data

import android.content.Context
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

/**
 * Konfigurasi aplikasi dari Firebase Realtime Database, realtime.
 *
 * Node: `appcfg` (rules: read-only untuk client, write hanya dari console/Admin SDK).
 *
 * Struktur:
 * {
 *   "maintenance": {
 *     "enabled": false,
 *     "image": "-",
 *     "title": "...",
 *     "description": "...",
 *     "button": { "enabled": true, "name": "...", "url": "..." }
 *   },
 *   "telegram": { "username": "@user" }
 * }
 */
object RemoteConfig {

    private const val DATABASE_URL = "https://sisuryax-1f9cd-default-rtdb.firebaseio.com"
    private const val PREFS = "sisuryax_remote"

    private const val K_TG = "tg_username"
    private const val K_ENABLED = "m_enabled"
    private const val K_IMAGE = "m_image"
    private const val K_TITLE = "m_title"
    private const val K_DESC = "m_desc"
    private const val K_BTN_ENABLED = "m_btn_enabled"
    private const val K_BTN_NAME = "m_btn_name"
    private const val K_BTN_URL = "m_btn_url"

    private const val DEFAULT_TG = "@sisuryaofficialkuu"

    @Volatile var telegramUser: String = DEFAULT_TG; private set
    @Volatile var maintenanceEnabled: Boolean = false; private set
    @Volatile var maintenanceMedia: String = ""; private set
    @Volatile var maintenanceTitle: String = "Sedang Dalam Pemeliharaan"; private set
    @Volatile var maintenanceDescription: String = ""; private set
    @Volatile var maintenanceButtonEnabled: Boolean = false; private set
    @Volatile var maintenanceButtonName: String = ""; private set
    @Volatile var maintenanceButtonUrl: String = ""; private set

    private var listener: ValueEventListener? = null
    private var ref: com.google.firebase.database.DatabaseReference? = null
    private var onChange: (() -> Unit)? = null

    fun telegramUrl(): String {
        val handle = telegramUser.trim()
            .removePrefix("@")
            .removePrefix("https://t.me/")
        return if (handle.isBlank()) "https://t.me/sisuryaofficialkuu" else "https://t.me/$handle"
    }

    fun hasMaintenanceMedia(): Boolean {
        val media = maintenanceMedia.trim()
        return media.isNotEmpty() && media != "-"
    }

    enum class MediaType { NONE, IMAGE, GIF, VIDEO }

    fun maintenanceMediaType(): MediaType {
        if (!hasMaintenanceMedia()) return MediaType.NONE
        val clean = maintenanceMedia.trim().lowercase()
            .substringBefore('?')
            .substringBefore('#')
        return when {
            clean.endsWith(".mp4") || clean.endsWith(".webm") ||
                clean.endsWith(".mov") || clean.endsWith(".m3u8") ||
                clean.endsWith(".mkv") -> MediaType.VIDEO
            clean.endsWith(".gif") -> MediaType.GIF
            else -> MediaType.IMAGE
        }
    }

    /**
     * Pasang listener realtime ke node `appcfg`.
     * `onChange` dipanggil setiap ada perubahan config di database.
     */
    fun start(context: Context, onChange: (() -> Unit)? = null) {
        this.onChange = onChange
        loadCached(context)
        if (listener != null) return

        try {
            val db = FirebaseDatabase.getInstance(DATABASE_URL)
            val r = db.getReference("appcfg")
            val l = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    try {
                        apply(snapshot)
                        save(context)
                        this@RemoteConfig.onChange?.invoke()
                    } catch (_: Exception) {}
                }

                override fun onCancelled(error: DatabaseError) {}
            }
            r.addValueEventListener(l)
            ref = r
            listener = l
        } catch (_: Exception) {}
    }

    fun stop() {
        try {
            listener?.let { ref?.removeEventListener(it) }
        } catch (_: Exception) {}
        listener = null
        ref = null
    }

    private fun apply(snapshot: DataSnapshot) {
        val tgObj = snapshot.child("telegram")
        telegramUser = when {
            tgObj.child("username").exists() -> tgObj.child("username").getValue(String::class.java) ?: DEFAULT_TG
            snapshot.child("telegram").value is String -> snapshot.child("telegram").getValue(String::class.java) ?: DEFAULT_TG
            else -> DEFAULT_TG
        }.ifBlank { DEFAULT_TG }

        val m = snapshot.child("maintenance")
        maintenanceEnabled = m.child("enabled").getValue(Boolean::class.java)
            ?: snapshot.child("maintance").getValue(Boolean::class.java)
            ?: false

        maintenanceMedia = (m.child("media").getValue(String::class.java)
            ?: m.child("image").getValue(String::class.java))?.trim() ?: ""
        maintenanceTitle = m.child("title").getValue(String::class.java)
            ?.ifBlank { null } ?: "Sedang Dalam Pemeliharaan"
        maintenanceDescription = m.child("description").getValue(String::class.java) ?: ""

        val btn = m.child("button")
        maintenanceButtonEnabled = btn.child("enabled").getValue(Boolean::class.java) ?: false
        maintenanceButtonName = btn.child("name").getValue(String::class.java) ?: ""
        maintenanceButtonUrl = btn.child("url").getValue(String::class.java) ?: ""
    }

    private fun save(context: Context) {
        try {
            context.applicationContext
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(K_TG, telegramUser)
                .putBoolean(K_ENABLED, maintenanceEnabled)
                .putString(K_IMAGE, maintenanceMedia)
                .putString(K_TITLE, maintenanceTitle)
                .putString(K_DESC, maintenanceDescription)
                .putBoolean(K_BTN_ENABLED, maintenanceButtonEnabled)
                .putString(K_BTN_NAME, maintenanceButtonName)
                .putString(K_BTN_URL, maintenanceButtonUrl)
                .apply()
        } catch (_: Exception) {}
    }

    fun loadCached(context: Context) {
        try {
            val p = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            telegramUser = p.getString(K_TG, DEFAULT_TG) ?: DEFAULT_TG
            maintenanceEnabled = p.getBoolean(K_ENABLED, false)
            maintenanceMedia = p.getString(K_IMAGE, "") ?: ""
            maintenanceTitle = p.getString(K_TITLE, "Sedang Dalam Pemeliharaan")
                ?: "Sedang Dalam Pemeliharaan"
            maintenanceDescription = p.getString(K_DESC, "") ?: ""
            maintenanceButtonEnabled = p.getBoolean(K_BTN_ENABLED, false)
            maintenanceButtonName = p.getString(K_BTN_NAME, "") ?: ""
            maintenanceButtonUrl = p.getString(K_BTN_URL, "") ?: ""
        } catch (_: Exception) {}
    }
}
