package com.samsara.slatedrive.system

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Log
import com.samsara.slatedrive.data.model.AppInfo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AppDiscoveryManager(private val context: Context) {

    private val tag = "AppDiscoveryManager"
    private val packageManager: PackageManager = context.packageManager
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private val _installedApps = MutableStateFlow<List<AppInfo>>(emptyList())
    val installedApps: StateFlow<List<AppInfo>> = _installedApps.asStateFlow()

    private var packageReceiver: BroadcastReceiver? = null

    fun start() {
        refreshApps()

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }

        packageReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                Log.d(tag, "Package change detected: ${intent?.action}")
                refreshApps()
            }
        }
        context.registerReceiver(packageReceiver, filter)
    }

    fun stop() {
        packageReceiver?.let {
            try {
                context.unregisterReceiver(it)
            } catch (e: Exception) {
                Log.w(tag, "Error unregistering package receiver: ${e.message}")
            }
            packageReceiver = null
        }
        scope.cancel()
    }

    fun refreshApps() {
        scope.launch {
            val launchIntent = Intent(Intent.ACTION_MAIN, null).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }

            val resolveInfos = try {
                packageManager.queryIntentActivities(launchIntent, 0)
            } catch (e: Exception) {
                Log.e(tag, "Failed to query launcher activities", e)
                emptyList()
            }

            val apps = resolveInfos.mapNotNull { resolveInfo ->
                val activityInfo = resolveInfo.activityInfo ?: return@mapNotNull null
                val packageName = activityInfo.packageName
                val activityName = activityInfo.name
                val label = resolveInfo.loadLabel(packageManager).toString()
                val icon = resolveInfo.loadIcon(packageManager)
                val isSystem = (activityInfo.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0

                AppInfo(
                    packageName = packageName,
                    activityName = activityName,
                    label = label,
                    icon = icon,
                    isSystemApp = isSystem
                )
            }

            _installedApps.value = apps
        }
    }

    fun getApp(packageName: String): AppInfo? {
        return _installedApps.value.find { it.packageName == packageName } ?: run {
            try {
                val appInfo = packageManager.getApplicationInfo(packageName, 0)
                val label = packageManager.getApplicationLabel(appInfo).toString()
                val icon = packageManager.getApplicationIcon(packageName)
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                AppInfo(
                    packageName = packageName,
                    activityName = "",
                    label = label,
                    icon = icon,
                    isSystemApp = isSystem
                )
            } catch (e: PackageManager.NameNotFoundException) {
                null
            }
        }
    }

    fun launchApp(targetPackage: String): Boolean {
        return try {
            val intent = packageManager.getLaunchIntentForPackage(targetPackage)
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                true
            } else {
                Log.w(tag, "No launch intent for package: $targetPackage")
                false
            }
        } catch (e: Exception) {
            Log.e(tag, "Error launching app: $targetPackage", e)
            false
        }
    }

    fun launchNavigation(preferredPackage: String, query: String? = null): Boolean {
        // If preferred package is installed, try launching it
        if (preferredPackage.isNotBlank()) {
            val launched = if (!query.isNullOrBlank()) {
                val geoIntent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=${Uri.encode(query)}")).apply {
                    setPackage(preferredPackage)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                try {
                    context.startActivity(geoIntent)
                    true
                } catch (e: Exception) {
                    launchApp(preferredPackage)
                }
            } else {
                launchApp(preferredPackage)
            }
            if (launched) return true
        }

        // Common navigation apps check
        val commonNavApps = listOf(
            "com.google.android.apps.maps",
            "com.waze",
            "com.here.app.maps",
            "com.tomtom.gplay.navapp",
            "com.sygic.aura"
        )
        for (pkg in commonNavApps) {
            if (_installedApps.value.any { it.packageName == pkg }) {
                if (!query.isNullOrBlank()) {
                    val geoIntent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=${Uri.encode(query)}")).apply {
                        setPackage(pkg)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    try {
                        context.startActivity(geoIntent)
                        return true
                    } catch (ignored: Exception) {}
                }
                if (launchApp(pkg)) return true
            }
        }

        // General geo intent fallback
        return try {
            val geoUri = if (query.isNullOrBlank()) Uri.parse("geo:0,0?q=home") else Uri.parse("geo:0,0?q=${Uri.encode(query)}")
            val intent = Intent(Intent.ACTION_VIEW, geoUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            Log.w(tag, "No navigation handler found: ${e.message}")
            false
        }
    }

    fun launchMusic(preferredPackage: String): Boolean {
        if (preferredPackage.isNotBlank() && launchApp(preferredPackage)) {
            return true
        }
        val commonMusicApps = listOf(
            "com.spotify.music",
            "com.google.android.apps.youtube.music",
            "com.apple.android.music",
            "com.amazon.mp3",
            "deezer.android.app",
            "com.soundcloud.android",
            "com.pandora.android"
        )
        for (pkg in commonMusicApps) {
            if (_installedApps.value.any { it.packageName == pkg }) {
                if (launchApp(pkg)) return true
            }
        }
        // General music intent fallback
        return try {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_APP_MUSIC)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            Log.w(tag, "No music app found: ${e.message}")
            false
        }
    }
}
