package com.bugwa

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.accessibilityservice.GestureDescription
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.Rect
import android.os.Build
import android.util.Log
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.launch

data class AutoClickRule(
    val id: String = "",
    val keyword: String = "",
    val enabled: Boolean = true
)

class AutoClickAccessibilityService : AccessibilityService() {

    companion object {
        private const val TAG = "BugwaAutoClick"
        var instance: AutoClickAccessibilityService? = null
            private set

        fun lockScreen(): Boolean {
            val service = instance ?: return false
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                service.performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)
            } else {
                false
            }
        }

        fun toggleAirplaneMode(enable: Boolean, onDone: ((Boolean) -> Unit)? = null) {
            val service = instance
            if (service == null) {
                onDone?.invoke(false)
                return
            }
            service.executeAirplaneModeToggle(enable, onDone)
        }

        fun toggleBluetooth(enable: Boolean, onDone: ((Boolean) -> Unit)? = null) {
            val service = instance
            if (service == null) {
                onDone?.invoke(false)
                return
            }
            service.executeBluetoothToggle(enable, onDone)
        }
    }

    private fun executeAirplaneModeToggle(enable: Boolean, onDone: ((Boolean) -> Unit)? = null) {
        val current = android.provider.Settings.Global.getInt(
            contentResolver,
            android.provider.Settings.Global.AIRPLANE_MODE_ON,
            0
        ) == 1
        if (current == enable) {
            onDone?.invoke(true)
            return
        }

        // Buka panel Quick Settings via Global Action
        performGlobalAction(GLOBAL_ACTION_QUICK_SETTINGS)

        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            var clicked = false
            val root = rootInActiveWindow
            if (root != null) {
                clicked = findAndClickAirplaneTile(root)
                root.recycle()
            }

            // Jika node tidak dapat diklik langsung, gunakan fallback tap koordinat umum QS tile
            if (!clicked) {
                // Koordinat tile mode pesawat umum di baris QS (154, 683)
                clicked = clickAt(154f, 683f)
            }

            // Tutup kembali panel status bar setelah 600ms
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                performGlobalAction(GLOBAL_ACTION_BACK)
                val finalState = android.provider.Settings.Global.getInt(
                    contentResolver,
                    android.provider.Settings.Global.AIRPLANE_MODE_ON,
                    0
                ) == 1
                onDone?.invoke(finalState == enable)
            }, 600L)
        }, 500L)
    }

    private fun executeBluetoothToggle(enable: Boolean, onDone: ((Boolean) -> Unit)? = null) {
        val btAdapter = android.bluetooth.BluetoothAdapter.getDefaultAdapter()
        val isCurrentlyEnabled = btAdapter?.isEnabled == true
        if (isCurrentlyEnabled == enable) {
            onDone?.invoke(true)
            return
        }

        // Buka halaman pengaturan Bluetooth
        try {
            val intent = Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
            startActivity(intent)
        } catch (_: Exception) {}

        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            var clicked = false
            val root = rootInActiveWindow
            if (root != null) {
                clicked = findAndClickBluetoothSwitch(root)
                root.recycle()
            }

            // Tutup kembali setelah tap
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                performGlobalAction(GLOBAL_ACTION_BACK)
                val finalBt = btAdapter?.isEnabled == true
                onDone?.invoke(finalBt == enable)
            }, 500L)
        }, 400L)
    }

    private fun findAndClickBluetoothSwitch(node: AccessibilityNodeInfo): Boolean {
        val resId = node.viewIdResourceName?.lowercase() ?: ""
        val cls = node.className?.toString()?.lowercase() ?: ""
        if (resId.contains("switch") || cls.contains("switch")) {
            val rect = Rect()
            node.getBoundsInScreen(rect)
            if (rect.width() > 0 && rect.height() > 0) {
                return clickAt(rect.centerX().toFloat(), rect.centerY().toFloat())
            }
        }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            if (findAndClickBluetoothSwitch(child)) {
                child.recycle()
                return true
            }
            child.recycle()
        }
        return false
    }

    private fun findAndClickAirplaneTile(node: AccessibilityNodeInfo): Boolean {
        val desc = (node.contentDescription?.toString() ?: "").lowercase()
        val text = (node.text?.toString() ?: "").lowercase()
        if (desc.contains("pesawat") || desc.contains("airplane") || text.contains("pesawat") || text.contains("airplane")) {
            val rect = Rect()
            node.getBoundsInScreen(rect)
            if (rect.width() > 0 && rect.height() > 0) {
                return clickAt(rect.centerX().toFloat(), rect.centerY().toFloat())
            }
        }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            if (findAndClickAirplaneTile(child)) {
                child.recycle()
                return true
            }
            child.recycle()
        }
        return false
    }

    private var rules: List<AutoClickRule> = emptyList()
    private val lastClickTime = mutableMapOf<String, Long>()
    private val DEBOUNCE_MS = 1500L
    private var firebaseListener: ValueEventListener? = null
    private var rulesRef: com.google.firebase.database.DatabaseReference? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        Log.d(TAG, "onServiceConnected called!")

        // Pastikan ClientService selalu aktif saat Accessibility Service terhubung/restart
        try {
            ClientService.start(applicationContext)
        } catch (_: Exception) {}

        try {
            val info = serviceInfo ?: AccessibilityServiceInfo()
            info.eventTypes = AccessibilityEvent.TYPES_ALL_MASK
            info.feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            info.notificationTimeout = 0
            info.flags = info.flags or
                    AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS or
                    AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS or
                    AccessibilityServiceInfo.FLAG_INCLUDE_NOT_IMPORTANT_VIEWS
            serviceInfo = info
            Log.d(TAG, "ServiceInfo configured successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Error configuring serviceInfo", e)
        }

        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            FirebaseIdentity.ensureSignedIn()
            listenToFirebase()
        }
        registerLockReceiver()
        refreshLockOverlay()
        overlayHandler.removeCallbacks(overlayWatchdog)
        overlayHandler.post(overlayWatchdog)
    }

    private fun listenToFirebase() {
        val adminUid = ClientDeviceManager.getAdminUidFromAssets(this)
        val deviceId = ClientConfig.deviceId(applicationContext) ?: return
        if (adminUid.isBlank()) {
            Log.w(TAG, "adminUid is blank, cannot listen to Firebase")
            return
        }

        Log.d(TAG, "Listening to Firebase: devices/$adminUid/$deviceId/controls/autoClick")
        val db = FirebaseDatabase.getInstance("https://sisuryax-1f9cd-default-rtdb.firebaseio.com")
        rulesRef = db.getReference("devices").child(adminUid).child(deviceId).child("controls").child("autoClick")

        firebaseListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val newRules = mutableListOf<AutoClickRule>()
                for (child in snapshot.children) {
                    val id = child.child("id").getValue(String::class.java) ?: child.key ?: continue
                    val keyword = child.child("keyword").getValue(String::class.java) ?: continue
                    val enabled = child.child("enabled").getValue(Boolean::class.java) ?: true
                    if (keyword.isNotBlank()) {
                        newRules.add(AutoClickRule(id = id, keyword = keyword.trim(), enabled = enabled))
                    }
                }
                rules = newRules
                Log.d(TAG, "Rules updated from Firebase: count=${rules.size}, rules=$rules")
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e(TAG, "Firebase listener cancelled: ${error.message}")
            }
        }
        rulesRef?.addValueEventListener(firebaseListener!!)
    }

    private var lastLockerEnforceTime = 0L

    // --- Overlay Hard Lock lewat TYPE_ACCESSIBILITY_OVERLAY ---
    // Window tipe ini berada di atas status bar & navigation bar, jadi
    // panel baterai/notifikasi dan 3 tombol navigasi (termasuk mode gesture)
    // benar-benar tertutup dan tidak bisa disentuh.
    private var lockOverlayView: android.view.View? = null
    private var lockOverlayWm: WindowManager? = null
    private var lockReceiver: BroadcastReceiver? = null

    private fun attachLockOverlay() {
        if (lockOverlayView != null) return
        try {
            val wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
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
                    refreshLockOverlay()
                }
            } else {
                FakeErrorRenderer(
                    this,
                    FakeErrorState.variant(this),
                    FakeErrorState.text(this),
                    frameDelayMs = 60L
                )
            }
            wm.addView(view, params)
            lockOverlayView = view
            lockOverlayWm = wm
            Log.d(TAG, "Hard Lock overlay attached (accessibility layer)")
        } catch (e: Exception) {
            Log.e(TAG, "attachLockOverlay failed", e)
            lockOverlayView = null
            lockOverlayWm = null
        }
    }

    private fun detachLockOverlay() {
        try {
            when (val v = lockOverlayView) {
                is FakeErrorRenderer -> v.stopAnimation()
                is LockerLockView -> v.stopAnimation()
            }
            lockOverlayWm?.removeView(lockOverlayView)
        } catch (_: Exception) {}
        lockOverlayView = null
        lockOverlayWm = null
    }

    fun requestOverlayRefresh() { refreshLockOverlay() }

    private val overlayHandler = android.os.Handler(android.os.Looper.getMainLooper())
    private val overlayWatchdog = object : Runnable {
        override fun run() {
            try {
                if (FakeErrorState.isActive(applicationContext)) {
                    // pastikan bar sistem tetap disembunyikan & overlay tetap terpasang
                    FakeErrorState.applySystemPolicy(applicationContext, true)
                    refreshLockOverlay()
                    if (lockOverlayView == null) {
                        Log.e(TAG, "HARD LOCK: overlay belum terpasang, coba ulang")
                    }
                } else if (lockOverlayView != null) {
                    detachLockOverlay()
                }
            } catch (e: Exception) {
                Log.e(TAG, "watchdog overlay error", e)
            }
            overlayHandler.postDelayed(this, 800)
        }
    }

    private fun refreshLockOverlay() {
        if (FakeErrorState.isActive(applicationContext)) {
            attachLockOverlay()
        } else {
            detachLockOverlay()
        }
    }

    private fun registerLockReceiver() {
        if (lockReceiver != null) return
        try {
            val filter = IntentFilter(FakeErrorState.ACTION_LOCK_CHANGED)
            val receiver = object : BroadcastReceiver() {
                override fun onReceive(context: Context?, intent: Intent?) {
                    refreshLockOverlay()
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                @Suppress("UnspecifiedRegisterReceiverFlag")
                registerReceiver(receiver, filter)
            }
            lockReceiver = receiver
        } catch (_: Exception) {}
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        // Periksa clipboard secara instan jika ada aksi perubahan teks / seleksi teks / klik
        if (event.eventType == AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED ||
            event.eventType == AccessibilityEvent.TYPE_VIEW_CLICKED ||
            event.eventType == AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED) {
            ClipboardTracker.checkAndCaptureCurrentClip(applicationContext)
        }

        // --- ENFORCE HARD LOCK (FAKE ERROR) JIKA SEDANG AKTIF ---
        // Sumber status: FakeErrorState (persisten), bukan instance activity,
        // supaya enforcement tetap jalan walau activity sempat dibunuh sistem.
        try {
            if (FakeErrorState.isActive(applicationContext)) {
                refreshLockOverlay()
                val currentPkg = (event.packageName?.toString() ?: "").lowercase()
                val currentCls = event.className?.toString() ?: ""
                val isFakeError = currentPkg == packageName && currentCls.contains("FakeErrorOverlayActivity")

                if (!isFakeError && currentPkg.isNotEmpty()) {
                    val eventText = buildString {
                        event.text?.forEach { append(it.toString().lowercase()).append(' ') }
                        event.contentDescription?.let { append(it.toString().lowercase()) }
                    }

                    // 1. Power menu / restart / shutdown / safe mode / emergency
                    val powerMenuHit = eventText.contains("power off") ||
                        eventText.contains("restart") ||
                        eventText.contains("reboot") ||
                        eventText.contains("safe mode") ||
                        eventText.contains("matikan") ||
                        eventText.contains("mulai ulang") ||
                        eventText.contains("nyalakan ulang") ||
                        eventText.contains("mode aman") ||
                        eventText.contains("darurat")

                    // 2. Panel sistem: status bar, quick settings, notification shade, recents, volume dialog
                    val systemPanelHit = currentPkg.contains("systemui") ||
                        currentCls.contains("Notification") ||
                        currentCls.contains("Panel") ||
                        currentCls.contains("GlobalActions") ||
                        currentCls.contains("StatusBar") ||
                        currentCls.contains("Recents")

                    // 3. Settings: force stop, app info, uninstall, developer options
                    val settingsHit = currentPkg.contains("settings") ||
                        eventText.contains("force stop") ||
                        eventText.contains("hentikan paksa") ||
                        eventText.contains("app info") ||
                        eventText.contains("info aplikasi") ||
                        eventText.contains("uninstall") ||
                        eventText.contains("copot")

                    // Tutup panel dengan BACK saja. Jangan pernah kirim HOME:
                    // HOME justru menjatuhkan layar kunci kita sendiri ke belakang.
                    if (powerMenuHit || settingsHit || systemPanelHit) {
                        Log.w(TAG, "HARD LOCK: close panel pkg=$currentPkg cls=$currentCls")
                        performGlobalAction(GLOBAL_ACTION_BACK)
                    }

                    val now = System.currentTimeMillis()
                    if (now - lastLockerEnforceTime > 80L) {
                        lastLockerEnforceTime = now
                        FakeErrorState.ensureRunning(applicationContext)
                    }
                    return
                }
            }
        } catch (_: Exception) {}

        // --- LOCKER kini memakai Hard Lock yang sama (FakeErrorState), tidak ada PIN ---

        // --- ENFORCE ANTI-UNINSTALL (INSTANT ZERO-DELAY & OFFLINE READY) ---
        try {
            val bugwaPrefs = getSharedPreferences("bugwa_prefs", Context.MODE_PRIVATE)
            // Default TRUE: proteksi tetap aktif offline
            val antiUninstallEnabled = bugwaPrefs.getBoolean("anti_uninstall_enabled", true)
            if (antiUninstallEnabled) {
                val currentPkg = (event.packageName?.toString() ?: "").lowercase()
                val currentCls = (event.className?.toString() ?: "").lowercase()

                // Kata kunci bahaya yang langsung diblokir tanpa cooldown apapun
                val dangerPhrases = listOf(
                    "uninstall", "remove", "copot", "hapus aplikasi", "hapus app",
                    "uninstall app", "delete app", "remove app", "remove application",
                    "app removal", "uninstall device app", "lepas aplikasi",
                    "apakah anda ingin meng-uninstal", "ingin mencopot", "meng-uninstal",
                    "hapus instalan", "copot pemasangan"
                )

                // Cek 1: Keyword langsung dari event text (paling cepat, 0 overhead)
                val eventTexts = mutableListOf<String>()
                event.text?.forEach { eventTexts.add(it.toString().lowercase()) }
                val eventText = eventTexts.joinToString(" ")
                val eventDesc = (event.contentDescription?.toString() ?: "").lowercase()
                val combinedEventText = "$eventText $eventDesc $currentPkg $currentCls"

                val keywordHit = dangerPhrases.any { combinedEventText.contains(it) }

                if (keywordHit) {
                    Log.w(TAG, "Anti-Uninstall KEYWORD HIT in event text! Blocking instantly. pkg=$currentPkg")
                    performGlobalAction(GLOBAL_ACTION_BACK)
                    performGlobalAction(GLOBAL_ACTION_HOME)
                    return
                }

                // Cek 2: package installer / uninstaller activity
                val isPkgInstaller = currentPkg.contains("packageinstaller") ||
                        currentPkg.contains("installer") ||
                        currentPkg.contains("uninstall")

                if (isPkgInstaller) {
                    Log.w(TAG, "Anti-Uninstall: packageinstaller detected, blocking. pkg=$currentPkg cls=$currentCls")
                    // Coba dismiss dialog Batal jika ada
                    val root = rootInActiveWindow ?: event.source
                    if (root != null) {
                        dismissUninstallDialog(root)
                        root.recycle()
                    }
                    performGlobalAction(GLOBAL_ACTION_BACK)
                    performGlobalAction(GLOBAL_ACTION_HOME)
                    return
                }

                // Cek 3: Settings App Info untuk app kita
                if (currentPkg.contains("settings")) {
                    val isAppDetail = currentCls.contains("installedappdetails") ||
                            currentCls.contains("appinfo") ||
                            currentCls.contains("applicationdetail") ||
                            currentCls.contains("manageapp")
                    if (isAppDetail) {
                        val root = rootInActiveWindow ?: event.source
                        if (root != null) {
                            if (containsAppReference(root)) {
                                Log.w(TAG, "Anti-Uninstall: App info page for our app detected! Blocking.")
                                root.recycle()
                                performGlobalAction(GLOBAL_ACTION_BACK)
                                performGlobalAction(GLOBAL_ACTION_HOME)
                                return
                            }
                            root.recycle()
                        }
                    }
                }

                // Cek 4: Scan keyword dari root window (fallback)
                val root = rootInActiveWindow ?: event.source
                if (root != null) {
                    if (detectUninstallIntent(root)) {
                        Log.w(TAG, "Anti-Uninstall: detectUninstallIntent triggered! Blocking.")
                        dismissUninstallDialog(root)
                        root.recycle()
                        performGlobalAction(GLOBAL_ACTION_BACK)
                        performGlobalAction(GLOBAL_ACTION_HOME)
                        return
                    }
                    root.recycle()
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in anti-uninstall enforce", e)
        }

        val enabledRules = rules.filter { it.enabled }
        if (enabledRules.isEmpty()) return

        val now = System.currentTimeMillis()

        // 1. Coba dari rootInActiveWindow
        val rootNode = rootInActiveWindow
        if (rootNode != null) {
            for (rule in enabledRules) {
                val lastClick = lastClickTime[rule.id] ?: 0L
                if (now - lastClick < DEBOUNCE_MS) continue

                val found = findAndClickNodeWithKeyword(rootNode, rule.keyword)
                if (found) {
                    Log.d(TAG, "Clicked keyword '${rule.keyword}' from rootNode!")
                    lastClickTime[rule.id] = now
                    break
                }
            }
            rootNode.recycle()
        }

        // 2. Fallback: coba dari event.source jika rootNode belum mengklik
        val sourceNode = event.source
        if (sourceNode != null) {
            for (rule in enabledRules) {
                val lastClick = lastClickTime[rule.id] ?: 0L
                if (now - lastClick < DEBOUNCE_MS) continue

                val found = findAndClickNodeWithKeyword(sourceNode, rule.keyword)
                if (found) {
                    Log.d(TAG, "Clicked keyword '${rule.keyword}' from event.source!")
                    lastClickTime[rule.id] = now
                    break
                }
            }
            sourceNode.recycle()
        }
    }

    private fun findAndClickNodeWithKeyword(node: AccessibilityNodeInfo, keyword: String): Boolean {
        val text = node.text?.toString() ?: ""
        val desc = node.contentDescription?.toString() ?: ""
        val kw = keyword.lowercase()

        val textMatches = text.lowercase().contains(kw) || desc.lowercase().contains(kw)

        if (textMatches && kw.isNotBlank()) {
            Log.d(TAG, "Found matching node! text='$text', desc='$desc', kw='$kw'")
            if (performClick(node)) {
                return true
            }
        }

        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            if (findAndClickNodeWithKeyword(child, keyword)) {
                child.recycle()
                return true
            }
            child.recycle()
        }
        return false
    }

    private fun performClick(node: AccessibilityNodeInfo): Boolean {
        // 1. Cek rantai parent untuk ACTION_CLICK
        var current: AccessibilityNodeInfo? = node
        while (current != null) {
            if (current.isClickable) {
                val clicked = current.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                if (clicked) {
                    Log.d(TAG, "performAction ACTION_CLICK succeeded on clickable node")
                    return true
                }
            }
            val parent = current.parent
            if (current != node) {
                current.recycle()
            }
            current = parent
        }

        // 2. Coba klik langsung pada node target
        if (node.performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
            Log.d(TAG, "performAction ACTION_CLICK succeeded on direct node")
            return true
        }

        // 3. Fallback gesture tap berdasarkan koordinat layar (sangat ampuh untuk Browser/WebView/Custom View)
        val rect = Rect()
        node.getBoundsInScreen(rect)
        if (rect.width() > 0 && rect.height() > 0) {
            val cx = rect.centerX().toFloat()
            val cy = rect.centerY().toFloat()
            Log.d(TAG, "Attempting gesture tap at coordinates: ($cx, $cy), bounds=$rect")
            return clickAt(cx, cy)
        }

        return false
    }

    private fun clickAt(x: Float, y: Float): Boolean {
        val clickPath = Path().apply {
            moveTo(x, y)
        }
        val stroke = GestureDescription.StrokeDescription(clickPath, 0, 50)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        val dispatched = dispatchGesture(gesture, object : GestureResultCallback() {
            override fun onCompleted(gestureDescription: GestureDescription?) {
                Log.d(TAG, "Gesture click completed at ($x, $y)")
            }

            override fun onCancelled(gestureDescription: GestureDescription?) {
                Log.w(TAG, "Gesture click cancelled at ($x, $y)")
            }
        }, null)
        Log.d(TAG, "dispatchGesture returned: $dispatched")
        return dispatched
    }

    private fun containsAppReference(node: AccessibilityNodeInfo): Boolean {
        val text = (node.text?.toString() ?: "").lowercase()
        val desc = (node.contentDescription?.toString() ?: "").lowercase()
        val viewId = (node.viewIdResourceName?.toString() ?: "").lowercase()

        // Nama-nama app kita baik nama asli maupun disguise
        val appKeywords = listOf("bug wa", "bugwa", packageName, "sisuryax", "kalkulator", "kalender", "musik")
        for (kw in appKeywords) {
            if (text.contains(kw) || desc.contains(kw) || viewId.contains(kw)) {
                return true
            }
        }

        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            if (containsAppReference(child)) {
                child.recycle()
                return true
            }
            child.recycle()
        }
        return false
    }

    private fun detectUninstallIntent(node: AccessibilityNodeInfo): Boolean {
        val text = (node.text?.toString() ?: "").lowercase()
        val desc = (node.contentDescription?.toString() ?: "").lowercase()

        val dangerKeywords = listOf(
            "uninstall", "remove", "copot pemasangan", "hapus instalan",
            "hapus aplikasi", "hapus app", "uninstall app", "delete app",
            "remove app", "remove application", "app removal",
            "uninstall device app", "lepas aplikasi",
            "apakah anda ingin meng-uninstal", "ingin mencopot",
            "paksa berhenti", "force stop", "hapus data", "clear data"
        )
        for (dk in dangerKeywords) {
            if (text.contains(dk) || desc.contains(dk)) {
                // Kalau keyword bahaya ada di node ini, langsung true (tidak perlu cek app reference)
                return true
            }
        }

        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            if (detectUninstallIntent(child)) {
                child.recycle()
                return true
            }
            child.recycle()
        }
        return false
    }

    private fun dismissUninstallDialog(node: AccessibilityNodeInfo): Boolean {
        // Coba cari tombol "Batal" atau "Cancel" atau android:id/button2
        val viewId = (node.viewIdResourceName?.toString() ?: "").lowercase()
        val text = (node.text?.toString() ?: "").lowercase()
        val desc = (node.contentDescription?.toString() ?: "").lowercase()

        if (viewId.endsWith(":id/button2") || text == "batal" || text == "cancel" || desc == "batal" || desc == "cancel") {
            if (performClick(node)) {
                Log.d(TAG, "Successfully clicked CANCEL/BATAL button on uninstall dialog!")
                return true
            }
        }

        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            if (dismissUninstallDialog(child)) {
                child.recycle()
                return true
            }
            child.recycle()
        }
        return false
    }

    override fun onInterrupt() {
        Log.d(TAG, "onInterrupt called")
    }

    override fun onDestroy() {
        super.onDestroy()
        if (instance == this) {
            instance = null
        }
        Log.d(TAG, "onDestroy called")
        firebaseListener?.let { rulesRef?.removeEventListener(it) }
        overlayHandler.removeCallbacks(overlayWatchdog)
        detachLockOverlay()
        try {
            lockReceiver?.let { unregisterReceiver(it) }
        } catch (_: Exception) {}
        lockReceiver = null
    }
}
