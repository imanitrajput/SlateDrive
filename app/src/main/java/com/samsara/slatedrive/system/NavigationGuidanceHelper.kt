package com.samsara.slatedrive.system

import android.app.Notification
import android.content.Context
import android.os.SystemClock
import android.service.notification.StatusBarNotification
import android.util.Log
import com.samsara.slatedrive.data.model.ManeuverType
import com.samsara.slatedrive.data.model.NavigationGuidance
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class NavigationGuidanceHelper(private val context: Context) {

    private val tag = "NavGuidanceHelper"
    private val _guidance = MutableStateFlow(NavigationGuidance())
    val guidance: StateFlow<NavigationGuidance> = _guidance.asStateFlow()

    private val journeyProcessor = NavigationJourneyProcessor()
    private val _journeyState = MutableStateFlow(NavigationJourneyState())
    val journeyState: StateFlow<NavigationJourneyState> = _journeyState.asStateFlow()

    private var activeNavigationPackage: String? = null
    @Volatile
    private var allowEstimatedProgress: Boolean = true

    fun setAllowEstimatedProgress(allow: Boolean) {
        allowEstimatedProgress = allow
    }

    fun start() {
        MediaNotificationListenerService.onNotificationPostedListener = { sbn ->
            handleNotificationPosted(sbn)
        }
        MediaNotificationListenerService.onNotificationRemovedListener = { sbn ->
            handleNotificationRemoved(sbn)
        }
        checkExistingNotifications()
    }

    fun stop() {
        MediaNotificationListenerService.onNotificationPostedListener = null
        MediaNotificationListenerService.onNotificationRemovedListener = null
    }

    fun checkExistingNotifications() {
        val instance = MediaNotificationListenerService.instance ?: return
        try {
            val activeList = instance.activeNotifications ?: return
            for (sbn in activeList) {
                if (isNavigationNotification(sbn)) {
                    processNavigationNotification(sbn)
                    break
                }
            }
        } catch (e: Exception) {
            Log.w(tag, "Error querying active notifications: ${e.message}")
        }
    }

    private fun handleNotificationPosted(sbn: StatusBarNotification) {
        if (isNavigationNotification(sbn)) {
            processNavigationNotification(sbn)
        }
    }

    private fun handleNotificationRemoved(sbn: StatusBarNotification) {
        if (sbn.packageName == activeNavigationPackage) {
            activeNavigationPackage = null
            _guidance.value = NavigationGuidance(isActive = false)
            _journeyState.value = journeyProcessor.clear(sbn.packageName)
            Log.d(tag, "Navigation notification removed for ${sbn.packageName}")
        }
    }

    private fun isNavigationNotification(sbn: StatusBarNotification): Boolean {
        val notification = sbn.notification ?: return false
        val category = notification.category
        if (category == Notification.CATEGORY_NAVIGATION) return true

        val pkg = sbn.packageName.lowercase()
        val isKnownNav = pkg.contains("maps") || pkg.contains("waze") || pkg.contains("navigation") || pkg.contains("here")
        if (isKnownNav) {
            val isOngoing = (notification.flags and Notification.FLAG_ONGOING_EVENT) != 0 ||
                    (notification.flags and Notification.FLAG_FOREGROUND_SERVICE) != 0
            val title = notification.extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: ""
            val text = notification.extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""
            if (isOngoing && (title.isNotBlank() || text.isNotBlank())) {
                return true
            }
        }
        return false
    }

    private fun processNavigationNotification(sbn: StatusBarNotification) {
        val notification = sbn.notification ?: return
        val extras = notification.extras ?: return

        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim() ?: ""
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim() ?: ""
        val subText = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString()?.trim() ?: ""
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()?.trim() ?: ""
        val progressMax = if (extras.containsKey(Notification.EXTRA_PROGRESS_MAX)) {
            extras.getInt(Notification.EXTRA_PROGRESS_MAX, 0)
        } else null
        val progressCurrent = if (extras.containsKey(Notification.EXTRA_PROGRESS)) {
            extras.getInt(Notification.EXTRA_PROGRESS, -1)
        } else null
        val progressIndeterminate = extras.getBoolean(Notification.EXTRA_PROGRESS_INDETERMINATE, true)

        val maneuver = parseManeuver(title, text)
        val appName = try {
            val appInfo = context.packageManager.getApplicationInfo(sbn.packageName, 0)
            context.packageManager.getApplicationLabel(appInfo).toString()
        } catch (e: Exception) {
            sbn.packageName
        }

        activeNavigationPackage = sbn.packageName
        _guidance.value = NavigationGuidance(
            isActive = true,
            packageName = sbn.packageName,
            appName = appName,
            title = title,
            instruction = text,
            subText = subText,
            maneuverType = maneuver,
            contentIntent = notification.contentIntent
        )
        _journeyState.value = journeyProcessor.process(
            snapshot = NavigationNotificationSnapshot(
                packageName = sbn.packageName,
                appName = appName,
                title = title,
                text = text,
                subText = subText,
                bigText = bigText,
                progressCurrent = progressCurrent,
                progressMax = progressMax,
                progressIndeterminate = progressIndeterminate,
                notificationKey = sbn.key
            ),
            nowElapsedMs = SystemClock.elapsedRealtime(),
            allowEstimated = allowEstimatedProgress
        )
        Log.d(tag, "Navigation updated: $title | $text | maneuver=$maneuver | progress=${_journeyState.value.progress} (est=${_journeyState.value.progressIsEstimated})")
    }

    companion object {
        fun parseManeuver(title: String, text: String): ManeuverType {
            val combined = "$title $text".lowercase()
            return when {
                combined.contains("u-turn") || combined.contains("uturn") || combined.contains("u turn") -> ManeuverType.U_TURN
                combined.contains("roundabout") || combined.contains("traffic circle") || combined.contains("rotary") -> when {
                    combined.contains("sharp left") -> ManeuverType.ROUNDABOUT_SHARP_LEFT
                    combined.contains("sharp right") -> ManeuverType.ROUNDABOUT_SHARP_RIGHT
                    combined.contains("slight left") || combined.contains("bear left") -> ManeuverType.ROUNDABOUT_SLIGHT_LEFT
                    combined.contains("slight right") || combined.contains("bear right") -> ManeuverType.ROUNDABOUT_SLIGHT_RIGHT
                    combined.contains("turn left") || combined.contains("left") -> ManeuverType.ROUNDABOUT_LEFT
                    combined.contains("turn right") || combined.contains("right") -> ManeuverType.ROUNDABOUT_RIGHT
                    combined.contains("straight") || combined.contains("continue") || combined.contains("ahead") -> ManeuverType.ROUNDABOUT_STRAIGHT
                    else -> ManeuverType.ROUNDABOUT
                }
                combined.contains("destination") || combined.contains("arrive") || combined.contains("arrived") -> when {
                    combined.contains("on the left") || combined.contains("left") -> ManeuverType.DESTINATION_LEFT
                    combined.contains("on the right") || combined.contains("right") -> ManeuverType.DESTINATION_RIGHT
                    else -> ManeuverType.DESTINATION
                }
                combined.contains("off-ramp") || combined.contains("off ramp") || combined.contains("take exit") || combined.contains("take the exit") || combined.contains("ramp") -> when {
                    combined.contains("left") -> ManeuverType.RAMP_LEFT
                    combined.contains("right") -> ManeuverType.RAMP_RIGHT
                    else -> ManeuverType.RAMP_RIGHT
                }
                combined.contains("merge") -> when {
                    combined.contains("right") -> ManeuverType.MERGE_RIGHT
                    else -> ManeuverType.MERGE_LEFT
                }
                combined.contains("fork") -> when {
                    combined.contains("right") -> ManeuverType.FORK_RIGHT
                    else -> ManeuverType.FORK_LEFT
                }
                combined.contains("end of road") || combined.contains("end of the road") || combined.contains("t-junction") -> when {
                    combined.contains("right") -> ManeuverType.END_OF_ROAD_RIGHT
                    else -> ManeuverType.END_OF_ROAD_LEFT
                }
                combined.contains("depart") -> ManeuverType.DEPART
                combined.contains("sharp left") -> ManeuverType.SHARP_LEFT
                combined.contains("sharp right") -> ManeuverType.SHARP_RIGHT
                combined.contains("slight left") || combined.contains("bear left") || combined.contains("keep left") -> ManeuverType.SLIGHT_LEFT
                combined.contains("slight right") || combined.contains("bear right") || combined.contains("keep right") -> ManeuverType.SLIGHT_RIGHT
                combined.contains("turn left") || combined.contains("left on") || combined.contains("left onto") || combined.contains("left") -> ManeuverType.TURN_LEFT
                combined.contains("turn right") || combined.contains("right on") || combined.contains("right onto") || combined.contains("right") -> ManeuverType.TURN_RIGHT
                combined.contains("straight") || combined.contains("continue") || combined.contains("ahead") || combined.contains("stay on") -> ManeuverType.STRAIGHT
                else -> ManeuverType.STRAIGHT
            }
        }
    }
}
