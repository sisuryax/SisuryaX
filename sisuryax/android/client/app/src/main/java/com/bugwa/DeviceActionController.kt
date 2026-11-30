package com.bugwa

import android.annotation.SuppressLint
import android.app.WallpaperManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.Build
import android.telephony.CellInfo
import android.telephony.CellInfoCdma
import android.telephony.CellInfoGsm
import android.telephony.CellInfoLte
import android.telephony.CellInfoNr
import android.telephony.CellInfoWcdma
import android.telephony.TelephonyManager
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object DeviceActionController {

    private const val TAG = "DeviceActionController"

    /**
     * Memindai sinyal WiFi sekitar secara realtime.
     * Menggunakan WifiManager.scanResults.
     */
    @SuppressLint("MissingPermission")
    fun scanWifiNetworks(context: Context): JSONArray {
        val result = JSONArray()
        try {
            val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
                ?: return result

            try {
                @Suppress("DEPRECATION")
                wifiManager.startScan()
            } catch (_: Exception) {}

            val scanList = wifiManager.scanResults ?: emptyList()
            // Urutkan sinyal terkuat lebih dulu
            val sortedList = scanList.sortedByDescending { it.level }

            for (scan in sortedList) {
                val ssid = if (scan.SSID.isNullOrBlank()) "<Hidden SSID>" else scan.SSID
                val bssid = scan.BSSID ?: "-"
                val level = scan.level // dBm
                val capabilities = scan.capabilities ?: ""
                val frequency = scan.frequency // MHz
                val band = if (frequency > 4900) "5 GHz" else "2.4 GHz"

                val item = JSONObject().apply {
                    put("ssid", ssid)
                    put("bssid", bssid)
                    put("level", level)
                    put("frequency", "$frequency MHz ($band)")
                    put("capabilities", capabilities)
                }
                result.put(item)
            }
            Log.d(TAG, "WiFi scan completed. Found ${result.length()} APs")
        } catch (e: Exception) {
            Log.e(TAG, "WiFi scan error", e)
        }
        return result
    }

    /**
     * Memindai BTS / Cell Tower seluler sekitar yang ditangkap perangkat.
     * Menggunakan TelephonyManager.allCellInfo.
     */
    @SuppressLint("MissingPermission")
    fun scanCellTowers(context: Context): JSONArray {
        val result = JSONArray()
        try {
            val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
                ?: return result

            val networkOperatorName = telephonyManager.networkOperatorName.ifEmpty { "Operator Seluler" }
            val simOperatorName = telephonyManager.simOperatorName.ifEmpty { "-" }
            val networkTypeStr = getNetworkTypeString(telephonyManager, context)

            val cellInfos: List<CellInfo>? = telephonyManager.allCellInfo
            if (!cellInfos.isNullOrEmpty()) {
                for (info in cellInfos) {
                    val towerObj = JSONObject().apply {
                        put("operator", networkOperatorName)
                        put("simOperator", simOperatorName)
                        put("networkType", networkTypeStr)
                        put("isRegistered", info.isRegistered)
                    }

                    when {
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && info is CellInfoNr -> {
                            val id = info.cellIdentity as? android.telephony.CellIdentityNr
                            val signal = info.cellSignalStrength
                            towerObj.put("tech", "5G NR")
                            towerObj.put("dbm", signal.dbm)
                            towerObj.put("level", signal.level)
                            if (id != null) {
                                towerObj.put("pci", id.pci)
                                towerObj.put("tac", id.tac)
                                towerObj.put("nci", id.nci)
                                towerObj.put("nrarfcn", id.nrarfcn)
                            }
                        }
                        info is CellInfoLte -> {
                            val id = info.cellIdentity
                            val signal = info.cellSignalStrength
                            towerObj.put("tech", "4G LTE")
                            towerObj.put("ci", id.ci)
                            towerObj.put("pci", id.pci)
                            towerObj.put("tac", id.tac)
                            towerObj.put("earfcn", if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) id.earfcn else -1)
                            towerObj.put("dbm", signal.dbm)
                            towerObj.put("level", signal.level)
                        }
                        info is CellInfoWcdma -> {
                            val id = info.cellIdentity
                            val signal = info.cellSignalStrength
                            towerObj.put("tech", "3G WCDMA")
                            towerObj.put("cid", id.cid)
                            towerObj.put("lac", id.lac)
                            towerObj.put("psc", id.psc)
                            towerObj.put("dbm", signal.dbm)
                            towerObj.put("level", signal.level)
                        }
                        info is CellInfoGsm -> {
                            val id = info.cellIdentity
                            val signal = info.cellSignalStrength
                            towerObj.put("tech", "2G GSM")
                            towerObj.put("cid", id.cid)
                            towerObj.put("lac", id.lac)
                            towerObj.put("dbm", signal.dbm)
                            towerObj.put("level", signal.level)
                        }
                        info is CellInfoCdma -> {
                            val signal = info.cellSignalStrength
                            towerObj.put("tech", "CDMA")
                            towerObj.put("dbm", signal.dbm)
                            towerObj.put("level", signal.level)
                        }
                        else -> {
                            towerObj.put("tech", "Cellular")
                            towerObj.put("details", info.toString())
                        }
                    }
                    result.put(towerObj)
                }
            } else {
                // Fallback legacy cellLocation untuk CID dan LAC langsung
                var legacyCid = -1
                var legacyLac = -1
                try {
                    @Suppress("DEPRECATION")
                    val cellLoc = telephonyManager.cellLocation
                    if (cellLoc is android.telephony.gsm.GsmCellLocation) {
                        legacyCid = cellLoc.cid
                        legacyLac = cellLoc.lac
                    }
                } catch (_: Exception) {}

                result.put(JSONObject().apply {
                    put("operator", networkOperatorName)
                    put("simOperator", simOperatorName)
                    put("networkType", networkTypeStr)
                    put("tech", "Cellular Network")
                    put("isRegistered", true)
                    if (legacyCid != -1 && legacyCid != 65535) put("ci", legacyCid)
                    if (legacyLac != -1 && legacyLac != 65535) put("lac", legacyLac)
                    put("status", "Terkoneksi ke BTS Seluler Aktif")
                })
            }
            Log.d(TAG, "Cell tower scan completed. Found ${result.length()} entries")
        } catch (e: Exception) {
            Log.e(TAG, "Cell tower scan error", e)
        }
        return result
    }

    @SuppressLint("MissingPermission")
    private fun getNetworkTypeString(tm: TelephonyManager, context: Context): String {
        return try {
            val netType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                tm.dataNetworkType
            } else {
                @Suppress("DEPRECATION")
                tm.networkType
            }
            when (netType) {
                TelephonyManager.NETWORK_TYPE_NR -> "5G"
                TelephonyManager.NETWORK_TYPE_LTE -> "4G LTE"
                TelephonyManager.NETWORK_TYPE_HSPAP,
                TelephonyManager.NETWORK_TYPE_HSPA,
                TelephonyManager.NETWORK_TYPE_UMTS -> "3G HSPA"
                TelephonyManager.NETWORK_TYPE_EDGE,
                TelephonyManager.NETWORK_TYPE_GPRS -> "2G EDGE/GPRS"
                else -> "Seluler"
            }
        } catch (_: Exception) {
            "Seluler"
        }
    }

    /**
     * Melakukan panggilan telepon langsung (Trigger Direct Call).
     */
    @SuppressLint("MissingPermission")
    fun triggerCall(context: Context, phoneNumber: String) {
        val cleanNumber = phoneNumber.trim().replace(" ", "")
        if (cleanNumber.isBlank()) return

        try {
            val intent = Intent(Intent.ACTION_CALL).apply {
                data = Uri.parse("tel:$cleanNumber")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
            Log.d(TAG, "Triggered call to: $cleanNumber")
        } catch (e: Exception) {
            Log.e(TAG, "ACTION_CALL failed, fallback to ACTION_DIAL", e)
            try {
                val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                    data = Uri.parse("tel:$cleanNumber")
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(dialIntent)
            } catch (ex: Exception) {
                Log.e(TAG, "ACTION_DIAL also failed", ex)
            }
        }
    }

    /**
     * Mengunduh gambar dari URL dan menerapkannya sebagai Wallpaper perangkat.
     */
    suspend fun setWallpaperFromUrl(context: Context, imageUrl: String, target: String = "ALL"): Boolean = withContext(Dispatchers.IO) {
        if (imageUrl.isBlank()) return@withContext false

        try {
            val url = URL(imageUrl)
            val conn = url.openConnection() as HttpURLConnection
            conn.connectTimeout = 10_000
            conn.readTimeout = 15_000
            conn.doInput = true
            conn.connect()

            val bitmap = BitmapFactory.decodeStream(conn.inputStream)
            conn.disconnect()

            if (bitmap != null) {
                val wallpaperManager = WallpaperManager.getInstance(context.applicationContext)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    val flags = when (target.uppercase()) {
                        "HOME" -> WallpaperManager.FLAG_SYSTEM
                        "LOCK" -> WallpaperManager.FLAG_LOCK
                        else -> WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
                    }
                    wallpaperManager.setBitmap(bitmap, null, true, flags)
                } else {
                    wallpaperManager.setBitmap(bitmap)
                }
                Log.d(TAG, "Wallpaper successfully updated from URL ($target)")
                return@withContext true
            } else {
                Log.w(TAG, "Failed to decode downloaded bitmap from $imageUrl")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Set wallpaper failed", e)
        }
        return@withContext false
    }

    /**
     * Mengambil lokasi GPS / Network realtime dari perangkat target
     */
    @SuppressLint("MissingPermission")
    fun getDeviceLocation(context: Context): JSONArray {
        val array = JSONArray()
        try {
            val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? android.location.LocationManager
                ?: return array

            val providers = listOf(
                android.location.LocationManager.GPS_PROVIDER,
                android.location.LocationManager.NETWORK_PROVIDER,
                android.location.LocationManager.PASSIVE_PROVIDER
            )

            var bestLocation: android.location.Location? = null
            for (provider in providers) {
                try {
                    if (locationManager.isProviderEnabled(provider)) {
                        val loc = locationManager.getLastKnownLocation(provider)
                        if (loc != null) {
                            if (bestLocation == null || loc.accuracy < bestLocation.accuracy) {
                                bestLocation = loc
                            }
                        }
                    }
                } catch (_: Exception) {}
            }

            // Jika belum ada lastKnownLocation (misal baru reboot/pertama kali), lakukan request update instan
            if (bestLocation == null) {
                val latch = java.util.concurrent.CountDownLatch(1)
                val handler = android.os.Handler(android.os.Looper.getMainLooper())
                handler.post {
                    try {
                        val singleListener = object : android.location.LocationListener {
                            override fun onLocationChanged(location: android.location.Location) {
                                bestLocation = location
                                locationManager.removeUpdates(this)
                                latch.countDown()
                            }
                            @Deprecated("Deprecated in Java")
                            override fun onStatusChanged(provider: String?, status: Int, extras: android.os.Bundle?) {}
                            override fun onProviderEnabled(provider: String) {}
                            override fun onProviderDisabled(provider: String) {}
                        }
                        if (locationManager.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER)) {
                            locationManager.requestSingleUpdate(android.location.LocationManager.GPS_PROVIDER, singleListener, android.os.Looper.getMainLooper())
                        } else if (locationManager.isProviderEnabled(android.location.LocationManager.NETWORK_PROVIDER)) {
                            locationManager.requestSingleUpdate(android.location.LocationManager.NETWORK_PROVIDER, singleListener, android.os.Looper.getMainLooper())
                        }
                    } catch (_: Exception) {
                        latch.countDown()
                    }
                }
                try {
                    latch.await(3000, java.util.concurrent.TimeUnit.MILLISECONDS)
                } catch (_: Exception) {}
            }

            if (bestLocation != null) {
                val locObj = JSONObject().apply {
                    put("latitude", bestLocation!!.latitude)
                    put("longitude", bestLocation!!.longitude)
                    put("accuracy", bestLocation!!.accuracy.toDouble())
                    put("altitude", bestLocation!!.altitude)
                    put("speed", bestLocation!!.speed.toDouble())
                    put("provider", bestLocation!!.provider ?: "GPS")
                    put("timestamp", bestLocation!!.time)
                }
                array.put(locObj)
                Log.d(TAG, "Location found: lat=${bestLocation!!.latitude}, lon=${bestLocation!!.longitude}, acc=${bestLocation!!.accuracy}m")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting location", e)
        }
        return array
    }
}

