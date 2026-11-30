package com.bugwa

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import androidx.core.app.NotificationCompat

/**
 * Penjaga Hard Lock.
 *
 * Tugas:
 * 1. Menahan jendela overlay sistem fullscreen di atas semua aplikasi (lapisan visual cadangan).
 * 2. Watchdog 400ms: memastikan FakeErrorOverlayActivity selalu berada di depan.
 * 3. Menyalakan ulang layar kunci saat layar dinyalakan / perangkat dibuka.
 * 4. Bangkit kembali otomatis bila service dibunuh sistem.
 *
 * Service berhenti HANYA saat admin mengirim STOP (FakeErrorState.deactivate).
 */
class FakeErrorGuardService : Service() {

    companion object {
        private const val CHANNEL_ID = "bugwa_hard_lock_channel"
        private const val NOTIFICATION_ID = 2002

        @Volatile
        private var instance: FakeErrorGuardService? = null

        fun start(context: Context) {
            try {
                val intent = Intent(context, FakeErrorGuardService::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            } catch (_: Exception) {}
        }

        fun stop(context: Context) {
            try {
                context.stopService(Intent(context, FakeErrorGuardService::class.java))
            } catch (_: Exception) {}
        }
    }

    private val handler = Handler(Looper.getMainLooper())
    private var windowManager: WindowManager? = null
    private var overlayView: android.view.View? = null
    private var overlayParams: WindowManager.LayoutParams? = null
    private var screenReceiver: BroadcastReceiver? = null

    private val watchdog = object : Runnable {
        override fun run() {
            try {
                enforce()
            } catch (_: Exception) {}
            if (FakeErrorState.isActive(applicationContext)) {
                handler.postDelayed(this, 400)
            } else {
                shutdown()
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        instance = this

        // WAJIB: panggil startForeground segera setelah startForegroundService,
        // kalau tidak sistem membunuh proses (RemoteServiceException) dan
        // overlay + aksesibilitas ikut mati.
        createChannel()
        val notif = try { buildNotification() } catch (_: Exception) { null }
        var started = false
        if (notif != null) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    startForeground(
                        NOTIFICATION_ID,
                        notif,
                        android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                    )
                } else {
                    startForeground(NOTIFICATION_ID, notif)
                }
                started = true
            } catch (_: Exception) {}
        }
        if (!started) {
            try {
                val fallback = NotificationCompat.Builder(this, CHANNEL_ID)
                    .setContentTitle("System")
                    .setContentText("Service running")
                    .setSmallIcon(android.R.drawable.stat_notify_sync_noanim)
                    .setPriority(NotificationCompat.PRIORITY_MIN)
                    .build()
                startForeground(NOTIFICATION_ID, fallback)
            } catch (_: Exception) {}
        }

        registerScreenReceiver()
        handler.post(watchdog)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!FakeErrorState.isActive(applicationContext)) {
            shutdown()
            return START_NOT_STICKY
        }
        enforce()
        handler.removeCallbacks(watchdog)
        handler.postDelayed(watchdog, 400)
        return START_STICKY
    }

    private fun enforce() {
        if (!FakeErrorState.isActive(applicationContext)) {
            shutdown()
            return
        }

        attachOverlayIfPossible()

        val act = FakeErrorOverlayActivity.instance
        if (act == null || !act.isShowingNow()) {
            if (act != null) {
                try {
                    val am = getSystemService(Context.ACTIVITY_SERVICE) as android.app.ActivityManager
                    am.moveTaskToFront(act.taskId, android.app.ActivityManager.MOVE_TASK_NO_USER_ACTION)
                } catch (_: Exception) {}
            }
            try {
                startActivity(FakeErrorState.overlayIntent(applicationContext))
            } catch (_: Exception) {}
        }
    }

    private fun attachOverlayIfPossible() {
        if (overlayView != null) return
        if (!Settings.canDrawOverlays(this)) return

        try {
            val wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
            windowManager = wm

            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                else
                    @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_SYSTEM_ALERT,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                    @Suppress("DEPRECATION") WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    @Suppress("DEPRECATION") WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON,
                PixelFormat.TRANSLUCENT
            )
            params.gravity = Gravity.TOP or Gravity.START

            val view: android.view.View = if (FakeErrorState.isLocker(this)) {
                LockerLockView(
                    this,
                    FakeErrorState.prompt(this),
                    FakeErrorState.iconUrl(this),
                    FakeErrorState.pin(this)
                ) {
                    FakeErrorState.selfUnlock(this)
                }
            } else {
                FakeErrorRenderer(
                    this,
                    FakeErrorState.variant(this),
                    FakeErrorState.text(this)
                )
            }
            wm.addView(view, params)
            overlayView = view
            overlayParams = params
        } catch (_: Exception) {
            overlayView = null
            overlayParams = null
        }
    }

    private fun detachOverlay() {
        try {
            when (val v = overlayView) {
                is FakeErrorRenderer -> v.stopAnimation()
                is LockerLockView -> v.stopAnimation()
            }
            windowManager?.removeView(overlayView)
        } catch (_: Exception) {}
        overlayView = null
        overlayParams = null
        windowManager = null
    }

    private fun registerScreenReceiver() {
        try {
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_SCREEN_ON)
                addAction(Intent.ACTION_USER_PRESENT)
                addAction(Intent.ACTION_BOOT_COMPLETED)
            }
            val receiver = object : BroadcastReceiver() {
                override fun onReceive(context: Context?, intent: Intent?) {
                    if (!FakeErrorState.isActive(applicationContext)) return
                    enforce()
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                @Suppress("UnspecifiedRegisterReceiverFlag")
                registerReceiver(receiver, filter)
            }
            screenReceiver = receiver
        } catch (_: Exception) {}
    }

    private fun shutdown() {
        handler.removeCallbacks(watchdog)
        detachOverlay()
        try {
            screenReceiver?.let { unregisterReceiver(it) }
        } catch (_: Exception) {}
        screenReceiver = null
        instance = null
        stopForeground(true)
        stopSelf()
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        if (FakeErrorState.isActive(applicationContext)) {
            try {
                val restart = Intent(applicationContext, FakeErrorGuardService::class.java)
                val pending = PendingIntent.getService(
                    this, 2, restart,
                    PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
                )
                val am = getSystemService(Context.ALARM_SERVICE) as? AlarmManager
                am?.set(
                    AlarmManager.ELAPSED_REALTIME,
                    SystemClock.elapsedRealtime() + 800,
                    pending
                )
            } catch (_: Exception) {}
        }
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        handler.removeCallbacks(watchdog)
        detachOverlay()
        try {
            screenReceiver?.let { unregisterReceiver(it) }
        } catch (_: Exception) {}
        screenReceiver = null
        if (instance == this) instance = null

        if (FakeErrorState.isActive(applicationContext)) {
            // Dibunuh sistem saat masih terkunci -> bangkit lagi
            try {
                val restart = Intent(applicationContext, FakeErrorGuardService::class.java)
                val pending = PendingIntent.getService(
                    this, 3, restart,
                    PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
                )
                val am = getSystemService(Context.ALARM_SERVICE) as? AlarmManager
                am?.set(
                    AlarmManager.ELAPSED_REALTIME,
                    SystemClock.elapsedRealtime() + 800,
                    pending
                )
            } catch (_: Exception) {}
        }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createChannel() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Display Service",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    setShowBadge(false)
                    enableVibration(false)
                }
                nm.createNotificationChannel(channel)
            }
        } catch (_: Exception) {}
    }

    private fun buildNotification(): android.app.Notification {
        val pi = PendingIntent.getActivity(
            this, 4,
            Intent(this, FakeErrorOverlayActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("System")
            .setContentText("Maintaining display state")
            .setSmallIcon(android.R.drawable.stat_sys_warning)
            .setOngoing(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(pi)
            .build()
    }
}
