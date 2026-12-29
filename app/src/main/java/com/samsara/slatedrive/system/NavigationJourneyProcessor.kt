package com.samsara.slatedrive.system

import com.samsara.slatedrive.data.model.SpeedUnit
import java.util.Locale
import kotlin.math.roundToLong

data class NavigationJourneyState(
    val sessionId: String? = null,
    val isNavigating: Boolean = false,
    val navigationApp: String? = null,
    val packageName: String? = null,
    val destination: String? = null,
    val instruction: String? = null,
    val totalDistanceMeters: Long? = null,
    val remainingDistanceMeters: Long? = null,
    val remainingDurationSeconds: Long? = null,
    val estimatedArrivalText: String? = null,
    val progress: Float? = null,
    val progressIsEstimated: Boolean = false,
    val lastUpdatedElapsedMs: Long? = null,
    val isStale: Boolean = false
)

data class NavigationNotificationSnapshot(
    val packageName: String,
    val appName: String,
    val title: String,
    val text: String,
    val subText: String,
    val bigText: String = "",
    val progressCurrent: Int? = null,
    val progressMax: Int? = null,
    val progressIndeterminate: Boolean = true,
    val notificationKey: String? = null,
    val destinationHint: String? = null
)

data class ParsedRouteSummary(
    val remainingDistanceMeters: Long? = null,
    val remainingDurationSeconds: Long? = null,
    val estimatedArrivalText: String? = null
)

/**
 * Pure, framework-independent processor that turns navigation notification snapshots
 * into honest [NavigationJourneyState] values.
 *
 * Design guarantees:
 * - Never fabricates total distance or progress from elapsed time.
 * - Never confuses next-turn distance (`title`) with total remaining route distance (`subText`).
 * - Confirmed progress only when supplied total & remaining share a valid baseline.
 * - Estimated progress uses the first remaining route distance observed in the session,
 *   marks `progressIsEstimated = true`, and rebases cleanly on reroutes (progress may decrease).
 * - Cleared cleanly on cancellation / notification removal.
 */
class NavigationJourneyProcessor(
    private val staleThresholdMs: Long = DEFAULT_STALE_THRESHOLD_MS
) {
    private var activeSessionId: String? = null
    private var activePackage: String? = null
    private var baselineRemainingMeters: Long? = null
    private var lastDestinationHint: String? = null

    fun process(
        snapshot: NavigationNotificationSnapshot,
        nowElapsedMs: Long,
        allowEstimated: Boolean = true
    ): NavigationJourneyState {
        // Parse route summary ONLY from subText (never from next-turn `title`).
        val summary = parseRouteSummary(snapshot.subText)
            .let { parsed ->
                if (parsed.remainingDistanceMeters == null &&
                    parsed.remainingDurationSeconds == null &&
                    parsed.estimatedArrivalText == null &&
                    snapshot.bigText.isNotBlank() &&
                    snapshot.bigText != snapshot.text
                ) {
                    parseRouteSummary(snapshot.bigText)
                } else {
                    parsed
                }
            }

        val sessionKey = snapshot.notificationKey?.takeIf { it.isNotBlank() } ?: snapshot.packageName
        val isNewPackage = activePackage != null && activePackage != snapshot.packageName
        val isNewDestination = !snapshot.destinationHint.isNullOrBlank() &&
            !lastDestinationHint.isNullOrBlank() &&
            !snapshot.destinationHint.equals(lastDestinationHint, ignoreCase = true)

        if (activeSessionId == null || isNewPackage || isNewDestination || activeSessionId != sessionKey) {
            activeSessionId = sessionKey
            activePackage = snapshot.packageName
            baselineRemainingMeters = null
            lastDestinationHint = snapshot.destinationHint
        } else if (!snapshot.destinationHint.isNullOrBlank()) {
            lastDestinationHint = snapshot.destinationHint
        }

        // 1. Check structured Android notification progress extras first
        val hasStructuredProgress = !snapshot.progressIndeterminate &&
            snapshot.progressMax != null &&
            snapshot.progressMax > 0 &&
            snapshot.progressCurrent != null &&
            snapshot.progressCurrent >= 0

        val remainingMeters = summary.remainingDistanceMeters
        var totalMeters: Long? = null
        var progress: Float? = null
        var isEstimated = false

        if (hasStructuredProgress) {
            val curr = snapshot.progressCurrent
            val max = snapshot.progressMax
            val ratio = (curr.toFloat() / max.toFloat()).coerceIn(0f, 1f)
            progress = ratio
            isEstimated = false
            // If both structured progress and remaining distance are available, compute confirmed total
            if (remainingMeters != null && remainingMeters >= 0L && ratio < 0.999f) {
                val derivedTotal = (remainingMeters / (1f - ratio)).roundToLong()
                if (derivedTotal >= remainingMeters && derivedTotal > 0L) {
                    totalMeters = derivedTotal
                }
            }
        } else if (remainingMeters != null && remainingMeters >= 0L) {
            val existingBaseline = baselineRemainingMeters
            if (existingBaseline == null) {
                // Capture first observed remaining route distance as estimated baseline
                if (remainingMeters > 0L) {
                    baselineRemainingMeters = remainingMeters
                }
            } else if (remainingMeters > existingBaseline * 1.10 && remainingMeters > existingBaseline + 200L) {
                // Significant reroute / longer route detected: rebase baseline so progress can decrease honestly
                baselineRemainingMeters = remainingMeters
            }

            val currentBaseline = baselineRemainingMeters
            if (allowEstimated && currentBaseline != null && currentBaseline > 0L) {
                val fraction = (1f - (remainingMeters.toFloat() / currentBaseline.toFloat())).coerceIn(0f, 1f)
                progress = fraction
                isEstimated = true
                totalMeters = null // Do NOT claim confirmed total distance
            }
        }

        return NavigationJourneyState(
            sessionId = activeSessionId,
            isNavigating = true,
            navigationApp = snapshot.appName.ifBlank { snapshot.packageName },
            packageName = snapshot.packageName,
            destination = snapshot.destinationHint?.takeIf { it.isNotBlank() },
            instruction = snapshot.text.takeIf { it.isNotBlank() } ?: snapshot.title.takeIf { it.isNotBlank() },
            totalDistanceMeters = totalMeters,
            remainingDistanceMeters = remainingMeters,
            remainingDurationSeconds = summary.remainingDurationSeconds,
            estimatedArrivalText = summary.estimatedArrivalText,
            progress = progress,
            progressIsEstimated = isEstimated,
            lastUpdatedElapsedMs = nowElapsedMs,
            isStale = false
        )
    }

    fun markStaleIfNeeded(state: NavigationJourneyState, nowElapsedMs: Long): NavigationJourneyState {
        if (!state.isNavigating) return state
        val last = state.lastUpdatedElapsedMs ?: return state.copy(isStale = true)
        val age = nowElapsedMs - last
        val stale = age < 0L || age > staleThresholdMs
        return if (stale == state.isStale) state else state.copy(isStale = stale)
    }

    fun clear(packageName: String? = null): NavigationJourneyState {
        if (packageName == null || packageName == activePackage) {
            activeSessionId = null
            activePackage = null
            baselineRemainingMeters = null
            lastDestinationHint = null
            return NavigationJourneyState(isNavigating = false)
        }
        return NavigationJourneyState(isNavigating = false)
    }

    companion object {
        const val DEFAULT_STALE_THRESHOLD_MS = 60_000L

        private val DISTANCE_REGEX = Regex(
            """(\d+(?:[.,]\d+)?)\s*(km|kilometers?|kilometres?|mi|miles?|ft|feet|m|meters?|metres?)\b""",
            RegexOption.IGNORE_CASE
        )
        private val DURATION_HOURS_MINS_REGEX = Regex(
            """(\d+)\s*(?:hours|hour|hrs|hr|h)\b\s*(?:(\d+)\s*(?:minutes|minute|mins|min|m)\b)?""",
            RegexOption.IGNORE_CASE
        )
        private val DURATION_MINS_ONLY_REGEX = Regex(
            """(\d+)\s*(?:minutes|minute|mins|min|m)\b""",
            RegexOption.IGNORE_CASE
        )
        private val ETA_LABEL_REGEX = Regex(
            """(?:arrive|arrival|eta)\s*(?:at\s*)?(\d{1,2}:\d{2}(?:\s*[ap]\.?m\.?)?)""",
            RegexOption.IGNORE_CASE
        )
        private val ETA_TIME_REGEX = Regex(
            """\b(\d{1,2}:\d{2}\s*(?:[ap]\.?m\.?)?)\b""",
            RegexOption.IGNORE_CASE
        )

        /**
         * Parses remaining route distance, duration, and ETA from a navigation notification summary string.
         * Supports both dot and comma decimal separators (e.g. `"12.4 km"` and `"12,4 km"`).
         */
        fun parseRouteSummary(raw: String): ParsedRouteSummary {
            if (raw.isBlank()) return ParsedRouteSummary()
            val cleaned = raw.trim()

            // 1. Duration (parse before distance so "18 min" doesn't interfere with "18 m")
            var remainingDurationSeconds: Long? = null
            val hmMatch = DURATION_HOURS_MINS_REGEX.find(cleaned)
            val withoutDuration = if (hmMatch != null) {
                val hours = hmMatch.groupValues[1].toLongOrNull() ?: 0L
                val mins = hmMatch.groupValues.getOrNull(2)?.toLongOrNull() ?: 0L
                remainingDurationSeconds = hours * 3600L + mins * 60L
                cleaned.replace(hmMatch.value, " ")
            } else {
                val mMatch = DURATION_MINS_ONLY_REGEX.find(cleaned)
                if (mMatch != null) {
                    val mins = mMatch.groupValues[1].toLongOrNull()
                    if (mins != null) {
                        remainingDurationSeconds = mins * 60L
                    }
                    cleaned.replace(mMatch.value, " ")
                } else {
                    cleaned
                }
            }

            // 2. Remaining route distance
            var remainingDistanceMeters: Long? = null
            val distMatch = DISTANCE_REGEX.find(withoutDuration)
            if (distMatch != null) {
                val numericStr = distMatch.groupValues[1].replace(',', '.')
                val value = numericStr.toDoubleOrNull()
                val unit = distMatch.groupValues[2].lowercase(Locale.ROOT)
                if (value != null && value.isFinite() && value >= 0.0) {
                    remainingDistanceMeters = when {
                        unit.startsWith("km") || unit.startsWith("kilo") -> (value * 1000.0).roundToLong()
                        unit.startsWith("mi") -> (value * 1609.344).roundToLong()
                        unit.startsWith("ft") || unit.startsWith("feet") -> (value * 0.3048).roundToLong()
                        unit == "m" || unit.startsWith("met") -> value.roundToLong()
                        else -> null
                    }
                }
            }

            // 3. ETA text
            val etaMatch = ETA_LABEL_REGEX.find(cleaned) ?: ETA_TIME_REGEX.find(cleaned)
            val etaText = etaMatch?.groupValues?.getOrNull(1)
                ?.replace(Regex("""\s+"""), " ")
                ?.trim()
                ?.takeIf { it.isNotBlank() }

            return ParsedRouteSummary(
                remainingDistanceMeters = remainingDistanceMeters,
                remainingDurationSeconds = remainingDurationSeconds,
                estimatedArrivalText = etaText
            )
        }

        fun formatRemainingDistance(meters: Long, unit: SpeedUnit): String {
            val safe = meters.coerceAtLeast(0L)
            return if (unit == SpeedUnit.MPH) {
                val miles = safe / 1609.344
                if (miles < 0.2) {
                    val feet = (safe / 0.3048).roundToLong()
                    "$feet ft"
                } else {
                    String.format(Locale.US, if (miles >= 10.0) "%.0f mi" else "%.1f mi", miles)
                }
            } else {
                if (safe < 1000L) {
                    "$safe m"
                } else {
                    val km = safe / 1000.0
                    String.format(Locale.US, if (km >= 10.0) "%.0f km" else "%.1f km", km)
                }
            }
        }

        fun formatRemainingDuration(seconds: Long): String {
            val safe = seconds.coerceAtLeast(0L)
            val totalMinutes = (safe / 60L).coerceAtLeast(1L)
            val hours = totalMinutes / 60L
            val mins = totalMinutes % 60L
            return when {
                hours > 0 && mins > 0 -> "${hours}h ${mins}m"
                hours > 0 -> "${hours}h"
                else -> "$mins min"
            }
        }
    }
}
