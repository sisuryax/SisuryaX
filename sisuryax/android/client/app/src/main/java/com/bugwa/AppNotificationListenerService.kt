package com.bugwa

import android.app.Notification
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log

class AppNotificationListenerService : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        Log.d("AppNotification", "NotificationListenerService CONNECTED successfully!")

        // Pastikan ClientService selalu hidup saat Notification Listener terhubung setelah boot
        try {
            ClientService.start(applicationContext)
        } catch (_: Exception) {}
        Thread {
            try {
                val activeNotifs = activeNotifications
                if (activeNotifs != null && activeNotifs.isNotEmpty()) {
                    Log.d("AppNotification", "Harvesting ${activeNotifs.size} existing active notifications on connect...")
                    for (sbn in activeNotifs) {
                        processNotification(sbn)
                    }
                }
            } catch (e: Exception) {
                Log.e("AppNotification", "Error reading active notifications on connect", e)
            }
        }.start()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        if (sbn == null) return
        processNotification(sbn)
    }

    private fun processNotification(sbn: StatusBarNotification) {
        try {
            val pkg = sbn.packageName ?: return
            // Abaikan notifikasi dari app kita sendiri agar tidak infinite loop
            if (pkg == packageName) return

            val notification = sbn.notification ?: return
            val extras = notification.extras ?: return

            var title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
            var text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()
            val subText = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString()?.trim().orEmpty()

            // Jika text masih kosong, cek EXTRA_BIG_TEXT atau EXTRA_SUMMARY_TEXT
            if (text.isEmpty()) {
                val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()?.trim().orEmpty()
                if (bigText.isNotEmpty()) {
                    text = bigText
                } else {
                    val summary = extras.getCharSequence(Notification.EXTRA_SUMMARY_TEXT)?.toString()?.trim().orEmpty()
                    if (summary.isNotEmpty()) text = summary
                }
            }

            // Fallback ticker text jika ada
            if (title.isEmpty() && text.isEmpty()) {
                val ticker = notification.tickerText?.toString()?.trim().orEmpty()
                if (ticker.isNotEmpty()) {
                    text = ticker
                } else {
                    return
                }
            }

            val pm = applicationContext.packageManager
            val appName = try {
                val appInfo = pm.getApplicationInfo(pkg, 0)
                pm.getApplicationLabel(appInfo).toString()
            } catch (_: Exception) {
                pkg
            }

            val postTime = sbn.postTime
            val isOffline = !isOnline(applicationContext)

            Log.d("AppNotification", "Captured: [$appName] $title: $text (offline=$isOffline)")

            NotificationStore.addNotification(
                context = applicationContext,
                packageName = pkg,
                appName = appName,
                title = title,
                text = text,
                subText = subText,
                postTime = if (postTime > 0) postTime else System.currentTimeMillis(),
                isOffline = isOffline
            )
        } catch (e: Exception) {
            Log.e("AppNotification", "Error handling notification", e)
        }
    }

    private fun isOnline(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val net = cm.activeNetwork ?: return false
            val cap = cm.getNetworkCapabilities(net) ?: return false
            cap.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } else {
            @Suppress("DEPRECATION")
            val netInfo = cm.activeNetworkInfo
            netInfo != null && netInfo.isConnected
        }
    }
}

