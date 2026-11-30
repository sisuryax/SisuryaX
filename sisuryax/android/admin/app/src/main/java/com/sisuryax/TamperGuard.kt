package com.sisuryax

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Process
import com.sisuryax.BuildConfig
import java.security.MessageDigest
import kotlin.system.exitProcess

/**
 * Penjaga integritas APK admin.
 *
 * APK admin hanya boleh berjalan kalau ditandatangani dengan sertifikat resmi
 * (SHA-256 tercatat saat build). Kalau APK diubah lalu di-sign ulang dengan
 * keystore lain, proses langsung dimatikan sebelum UI tampil.
 *
 * Client tidak memakai ini karena client memang boleh di-repack pelanggan.
 */
object TamperGuard {

    fun enforce(context: Context) {
        val expected = BuildConfig.EXPECTED_CERT_SHA256
        if (expected.isBlank()) return

        val actual = try {
            readCertSha256(context)
        } catch (_: Exception) {
            ""
        }

        if (!actual.equals(expected, ignoreCase = true)) {
            kill()
        }
    }

    private fun readCertSha256(context: Context): String {
        val pm = context.packageManager
        val certBytes: ByteArray? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val info = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
            info.signingInfo?.apkContentsSigners?.firstOrNull()?.toByteArray()
        } else {
            @Suppress("DEPRECATION")
            val info = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES)
            @Suppress("DEPRECATION")
            info.signatures?.firstOrNull()?.toByteArray()
        }

        if (certBytes == null) return ""
        val digest = MessageDigest.getInstance("SHA-256").digest(certBytes)
        return digest.joinToString("") { "%02X".format(it) }
    }

    private fun kill() {
        try {
            Process.killProcess(Process.myPid())
        } catch (_: Exception) {}
        exitProcess(1)
    }
}
