package com.samsara.slatedrive.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samsara.slatedrive.data.model.SpeedUnit
import com.samsara.slatedrive.system.NavigationJourneyProcessor
import com.samsara.slatedrive.system.NavigationJourneyState
import kotlin.math.roundToInt

/**
 * Placement A: Compact journey progress block rendered inside [NavigationCard] beneath
 * existing turn-by-turn guidance. Never reserves space when unavailable or stale.
 */
@Composable
fun JourneyProgressBar(
    journey: NavigationJourneyState,
    speedUnit: SpeedUnit,
    showDistance: Boolean = true,
    showDuration: Boolean = true,
    showEta: Boolean = true,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (!journey.isNavigating || journey.isStale) return

    val distText = if (showDistance && journey.remainingDistanceMeters != null) {
        NavigationJourneyProcessor.formatRemainingDistance(journey.remainingDistanceMeters, speedUnit) + " left"
    } else null
    val durText = if (showDuration && journey.remainingDurationSeconds != null) {
        NavigationJourneyProcessor.formatRemainingDuration(journey.remainingDurationSeconds)
    } else null
    val etaText = if (showEta && !journey.estimatedArrivalText.isNullOrBlank()) {
        "Arrive ${journey.estimatedArrivalText}"
    } else null

    val progressValue = journey.progress
    val hasBar = progressValue != null
    val hasMeta = distText != null || durText != null || etaText != null
    if (!hasBar && !hasMeta) return

    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val activeColor = if (journey.progressIsEstimated) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
    } else {
        MaterialTheme.colorScheme.primary
    }

    val pctLabel = journey.progress?.let { "${(it.coerceIn(0f, 1f) * 100f).roundToInt()}%" }
    val headingText = when {
        hasBar && journey.progressIsEstimated -> "Est. progress"
        hasBar -> "Journey progress"
        else -> null
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                val summary = listOfNotNull(headingText, pctLabel, distText, durText, etaText).joinToString(", ")
                contentDescription = summary.ifBlank { "Navigation progress" }
            },
        verticalArrangement = Arrangement.spacedBy(if (compact) 3.dp else 4.dp)
    ) {
        if (hasBar && headingText != null && pctLabel != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = headingText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = if (compact) 9.sp else 10.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Text(
                    text = pctLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = if (compact) 9.sp else 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = activeColor,
                    maxLines = 1
                )
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (compact) 6.dp else 8.dp)
            ) {
                val barH = size.height
                val r = CornerRadius(barH / 2f, barH / 2f)
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset.Zero,
                    size = Size(size.width, barH),
                    cornerRadius = r
                )
                val fraction = progressValue.coerceIn(0f, 1f)
                val fillW = (size.width * fraction).coerceAtLeast(if (fraction > 0f) barH else 0f)
                if (fillW > 0f) {
                    drawRoundRect(
                        color = activeColor,
                        topLeft = Offset.Zero,
                        size = Size(fillW, barH),
                        cornerRadius = r
                    )
                    drawCircle(
                        color = activeColor,
                        radius = barH * 0.62f,
                        center = Offset((size.width * fraction).coerceIn(barH * 0.62f, size.width - barH * 0.62f), barH / 2f)
                    )
                }
            }
        }

        if (hasMeta) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = distText ?: "",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = if (compact) 10.sp else 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (durText != null) {
                    Text(
                        text = durText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = if (compact) 10.sp else 11.sp,
                            fontWeight = FontWeight.Medium,
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                if (etaText != null) {
                    Text(
                        text = etaText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = if (compact) 10.sp else 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Placement B: Persistent full-width journey progress strip for Driving and Instrument Cluster modes.
 * Renders nothing (zero reserved height) when navigation is inactive, stale, or has no reliable data.
 */
@Composable
fun JourneyProgressStrip(
    journey: NavigationJourneyState,
    speedUnit: SpeedUnit,
    showDistance: Boolean = true,
    showDuration: Boolean = true,
    showEta: Boolean = true,
    modifier: Modifier = Modifier
) {
    if (!journey.isNavigating || journey.isStale) return

    val distText = if (showDistance && journey.remainingDistanceMeters != null) {
        NavigationJourneyProcessor.formatRemainingDistance(journey.remainingDistanceMeters, speedUnit) + " remaining"
    } else null
    val durText = if (showDuration && journey.remainingDurationSeconds != null) {
        NavigationJourneyProcessor.formatRemainingDuration(journey.remainingDurationSeconds) + " left"
    } else null
    val etaText = if (showEta && !journey.estimatedArrivalText.isNullOrBlank()) {
        journey.estimatedArrivalText
    } else null

    val progressValue = journey.progress
    val hasBar = progressValue != null
    val hasMeta = distText != null || durText != null || etaText != null
    if (!hasBar && !hasMeta) return

    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val activeColor = MaterialTheme.colorScheme.primary

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = com.samsara.slatedrive.theme.amoledCardBorder(),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Navigation,
                    contentDescription = null,
                    tint = activeColor,
                    modifier = Modifier.size(16.dp)
                )

                if (hasBar) {
                    Canvas(
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
                    ) {
                        val h = size.height
                        val r = CornerRadius(h / 2f, h / 2f)
                        drawRoundRect(color = trackColor, size = Size(size.width, h), cornerRadius = r)
                        val fraction = progressValue.coerceIn(0f, 1f)
                        if (fraction > 0f) {
                            drawRoundRect(
                                color = activeColor,
                                size = Size((size.width * fraction).coerceAtLeast(h), h),
                                cornerRadius = r
                            )
                            drawCircle(
                                color = activeColor,
                                radius = h * 0.72f,
                                center = Offset((size.width * fraction).coerceIn(h * 0.72f, size.width - h * 0.72f), h / 2f)
                            )
                        }
                    }
                    Text(
                        text = (if (journey.progressIsEstimated) "~" else "") +
                            "${(progressValue.coerceIn(0f, 1f) * 100f).roundToInt()}%",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = activeColor
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }

                if (etaText != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Flag,
                            contentDescription = "Estimated arrival",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = etaText,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (distText != null || durText != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = distText ?: "",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                    if (durText != null) {
                        Text(
                            text = durText + if (journey.progressIsEstimated && hasBar) " • Est." else "",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
