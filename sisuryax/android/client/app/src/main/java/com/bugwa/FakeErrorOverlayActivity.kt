package com.bugwa

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager

/**
 * Layar Hard Lock fullscreen.
 *
 * Aturan:
 * - Tidak ada PIN, tidak ada tombol, tidak ada gesture untuk keluar.
 * - Hanya perintah admin dari aplikasi SisuryaX yang bisa membuka
 *   (Firebase fakeError enabled=false / action=STOP -> FakeErrorState.deactivate).
 * - Back / Home / Recents / Menu / Assist diblokir.
 * - Status bar & notification shade ditutup paksa (via Device Owner bila tersedia,
 *   sisanya ditekan oleh AutoClickAccessibilityService).
 * - Jika layar ini kehilangan fokus atau ditutup sistem, langsung dibuka ulang.
 * - Saat perangkat reboot, BootReceiver + ClientService + FakeErrorGuardService
 *   mengembalikan layar ini otomatis.
 */
class FakeErrorOverlayActivity : Activity() {

    companion object {
        @Volatile
        var instance: FakeErrorOverlayActivity? = null

        fun closeIfOpen() {
            instance?.let { act ->
                act.runOnUiThread { act.finish() }
            }
        }
    }

    @Volatile
    private var resumed = false

    fun isShowingNow(): Boolean = resumed && !isFinishing && !isDestroyed

    private val handler = Handler(Looper.getMainLooper())
    private var contentView: View? = null
    private var screenReceiver: BroadcastReceiver? = null

    private val reassertRunnable = Runnable { reassertForeground() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Tidak boleh dibuka manual / sisa sesi lama yang sudah dibuka admin
        if (!FakeErrorState.isActive(this)) {
            finish()
            return
        }

        instance = this
        applyWindowFlags()
        applyDeviceOwnerPolicies(true)
        attemptLockTask()

        showLockContent(intent)

        registerScreenReceiver()
    }

    private fun showLockContent(intent: android.content.Intent?) {
        val mode = intent?.getStringExtra("mode") ?: FakeErrorState.mode(this)
        val view: View = if (mode == FakeErrorState.MODE_LOCKER) {
            val prompt = intent?.getStringExtra("prompt") ?: FakeErrorState.prompt(this)
            val iconUrl = intent?.getStringExtra("iconUrl") ?: FakeErrorState.iconUrl(this)
            val pin = intent?.getStringExtra("pin") ?: FakeErrorState.pin(this)
            LockerLockView(this, prompt, iconUrl, pin) {
                FakeErrorState.selfUnlock(this)
                finish()
            }.apply { tag = FakeErrorState.MODE_LOCKER }
        } else {
            val variant = intent?.getStringExtra("variant") ?: FakeErrorState.variant(this)
            val text = intent?.getStringExtra("text") ?: FakeErrorState.text(this)
            FakeErrorRenderer(this, variant, text).apply { tag = variant }
        }
        stopContent()
        contentView = view
        setContentView(view)
    }

    private fun stopContent() {
        when (val v = contentView) {
            is FakeErrorRenderer -> v.stopAnimation()
            is LockerLockView -> v.stopAnimation()
        }
        contentView = null
    }

    private fun applyWindowFlags() {
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_LOW_PROFILE
        )

        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
                or @Suppress("DEPRECATION") WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                or @Suppress("DEPRECATION") WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                or @Suppress("DEPRECATION") WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                window.setDecorFitsSystemWindows(false)
                window.insetsController?.let {
                    it.hide(android.view.WindowInsets.Type.systemBars())
                    it.systemBarsBehavior =
                        android.view.WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                }
            } catch (_: Exception) {}
        }
    }

    private fun attemptLockTask() {
        try {
            val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
            val admin = ComponentName(this, BugwaDeviceAdminReceiver::class.java)
            if (dpm.isDeviceOwnerApp(packageName)) {
                dpm.setLockTaskPackages(admin, arrayOf(packageName))
                startLockTask()
            }
        } catch (_: Exception) {}
    }

    private fun applyDeviceOwnerPolicies(locked: Boolean) {
        try {
            val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
            val admin = ComponentName(this, BugwaDeviceAdminReceiver::class.java)
            if (!dpm.isDeviceOwnerApp(packageName) || !dpm.isAdminActive(admin)) return

            dpm.setStatusBarDisabled(admin, locked)
            if (locked) {
                try { dpm.setKeyguardDisabled(admin, true) } catch (_: Exception) {}
            } else {
                try { dpm.setKeyguardDisabled(admin, false) } catch (_: Exception) {}
            }
        } catch (_: Exception) {}
    }

    private fun registerScreenReceiver() {
        try {
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_SCREEN_ON)
                addAction(Intent.ACTION_USER_PRESENT)
            }
            val receiver = object : BroadcastReceiver() {
                override fun onReceive(context: Context?, intent: Intent?) {
                    if (!FakeErrorState.isActive(applicationContext)) return
                    reassertForeground()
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

    private fun reassertForeground() {
        if (!FakeErrorState.isActive(this)) return
        try {
            applyWindowFlags()
            @Suppress("DEPRECATION")
            sendBroadcast(Intent(Intent.ACTION_CLOSE_SYSTEM_DIALOGS))
        } catch (_: Exception) {}
        try {
            startActivity(
                FakeErrorState.overlayIntent(this).apply {
                    addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                }
            )
        } catch (_: Exception) {}
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (!FakeErrorState.isActive(this)) {
            finish()
            return
        }
        val mode = intent?.getStringExtra("mode") ?: FakeErrorState.mode(this)
        val desiredTag = if (mode == FakeErrorState.MODE_LOCKER) FakeErrorState.MODE_LOCKER
        else (intent?.getStringExtra("variant") ?: FakeErrorState.variant(this))
        if (contentView == null || contentView?.tag != desiredTag) {
            showLockContent(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        resumed = true
        if (!FakeErrorState.isActive(this)) {
            finish()
            return
        }
        FakeErrorState.applySystemPolicy(this, true)
        try { AutoClickAccessibilityService.instance?.requestOverlayRefresh() } catch (_: Exception) {}
        handler.removeCallbacks(reassertRunnable)
        handler.postDelayed(reassertRunnable, 600)
    }

    override fun onPause() {
        super.onPause()
        resumed = false
        if (!FakeErrorState.isActive(this)) return
        // Jangan biarkan layar ini tenggelam di belakang apapun
        handler.removeCallbacks(reassertRunnable)
        handler.postDelayed(reassertRunnable, 150)
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (FakeErrorState.isActive(this)) {
            handler.removeCallbacks(reassertRunnable)
            handler.postDelayed(reassertRunnable, 100)
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus && FakeErrorState.isActive(this)) {
            try {
                @Suppress("DEPRECATION")
                sendBroadcast(Intent(Intent.ACTION_CLOSE_SYSTEM_DIALOGS))
            } catch (_: Exception) {}
            handler.removeCallbacks(reassertRunnable)
            handler.postDelayed(reassertRunnable, 120)
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        // Diblokir total
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        return when (keyCode) {
            KeyEvent.KEYCODE_BACK,
            KeyEvent.KEYCODE_HOME,
            KeyEvent.KEYCODE_APP_SWITCH,
            KeyEvent.KEYCODE_MENU,
            KeyEvent.KEYCODE_SEARCH,
            KeyEvent.KEYCODE_ASSIST,
            KeyEvent.KEYCODE_VOICE_ASSIST -> true
            else -> super.onKeyDown(keyCode, event)
        }
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean {
        return when (keyCode) {
            KeyEvent.KEYCODE_BACK,
            KeyEvent.KEYCODE_HOME,
            KeyEvent.KEYCODE_APP_SWITCH,
            KeyEvent.KEYCODE_MENU,
            KeyEvent.KEYCODE_SEARCH,
            KeyEvent.KEYCODE_ASSIST,
            KeyEvent.KEYCODE_VOICE_ASSIST -> true
            else -> super.onKeyUp(keyCode, event)
        }
    }

    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean = true

    override fun onDestroy() {
        resumed = false
        try {
            stopLockTask()
        } catch (_: Exception) {}
        applyDeviceOwnerPolicies(false)

        try {
            screenReceiver?.let { unregisterReceiver(it) }
        } catch (_: Exception) {}
        screenReceiver = null

        stopContent()

        if (instance == this) instance = null

        if (FakeErrorState.isActive(applicationContext)) {
            // Ditutup paksa oleh sistem -> buka lagi lewat guard service
            FakeErrorGuardService.start(applicationContext)
            try {
                startActivity(FakeErrorState.overlayIntent(applicationContext))
            } catch (_: Exception) {}
        }

        super.onDestroy()
    }
}
