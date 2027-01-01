package com.samsara.slatedrive.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samsara.slatedrive.R
import com.samsara.slatedrive.data.model.ManeuverType
import com.samsara.slatedrive.data.model.NavigationGuidance
import com.samsara.slatedrive.data.model.SpeedUnit
import com.samsara.slatedrive.system.NavigationJourneyState

@Composable
fun NavigationCard(
    guidance: NavigationGuidance = NavigationGuidance(),
    journey: NavigationJourneyState = NavigationJourneyState(),
    speedUnit: SpeedUnit = SpeedUnit.KM_H,
    showJourneyProgress: Boolean = true,
    showJourneyDistance: Boolean = true,
    showJourneyDuration: Boolean = true,
    showJourneyEta: Boolean = true,
    onOpenActiveNavigationClick: () -> Unit = {},
    onGoHomeClick: () -> Unit,
    onSearchClick: () -> Unit,
    onSelectNavAppClick: () -> Unit,
    homeAddress: String = "",
    isCompact: Boolean = androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp < 550,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxSize()
            .then(
                if (guidance.isActive) {
                    Modifier.clickable(onClick = onOpenActiveNavigationClick)
                } else {
                    Modifier
                }
            ),
        shape = RoundedCornerShape(24.dp),
        border = com.samsara.slatedrive.theme.amoledCardBorder(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        if (guidance.isActive) {
            // ── Dynamic Active Navigation Mode (Turn-by-Turn Instruction & Arrow) ──
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val tight = isCompact || maxHeight < 185.dp || maxWidth < 340.dp
                ActiveNavigationContent(
                    guidance = guidance,
                    journey = journey,
                    speedUnit = speedUnit,
                    showJourneyProgress = showJourneyProgress,
                    showJourneyDistance = showJourneyDistance,
                    showJourneyDuration = showJourneyDuration,
                    showJourneyEta = showJourneyEta,
                    onOpenAppClick = onOpenActiveNavigationClick,
                    isCompact = tight
                )
            }
        } else {
            // ── Idle Mode: Go Home & Search Shortcuts ─────────────────────────
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val tightHeight = maxHeight < 185.dp
                IdleNavigationContent(
                    homeAddress = homeAddress,
                    onGoHomeClick = onGoHomeClick,
                    onSearchClick = onSearchClick,
                    onSelectNavAppClick = onSelectNavAppClick,
                    isCompact = isCompact,
                    isTight = tightHeight || maxWidth < 340.dp
                )
            }
        }
    }
}

@Composable
private fun ActiveNavigationContent(
    guidance: NavigationGuidance,
    journey: NavigationJourneyState,
    speedUnit: SpeedUnit,
    showJourneyProgress: Boolean,
    showJourneyDistance: Boolean,
    showJourneyDuration: Boolean,
    showJourneyEta: Boolean,
    onOpenAppClick: () -> Unit,
    isCompact: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(if (isCompact) 10.dp else 16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Header: App badge + Live Routing badge + Open App Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(if (isCompact) 24.dp else 28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Navigation,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(if (isCompact) 14.dp else 18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = guidance.appName.ifBlank { "Navigation" },
                    style = (if (isCompact) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium)
                        .copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "ROUTING",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            FilledTonalButton(
                onClick = onOpenAppClick,
                shape = RoundedCornerShape(10.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(if (isCompact) 28.dp else 32.dp)
            ) {
                Text(
                    text = "Open App",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                    contentDescription = null,
                    modifier = Modifier.size(10.dp)
                )
            }
        }

        // Center: Maneuver Arrow + Instruction
        val iconRes = maneuverIconResFor(guidance.maneuverType)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = if (isCompact) 4.dp else 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Maneuver Arrow Container
            Surface(
                shape = RoundedCornerShape(if (isCompact) 16.dp else 20.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(if (isCompact) 52.dp else 68.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(id = iconRes),
                        contentDescription = guidance.maneuverType.name,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(if (isCompact) 32.dp else 44.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(if (isCompact) 10.dp else 16.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 4.dp),
                verticalArrangement = Arrangement.Center
            ) {
                if (guidance.title.isNotBlank()) {
                    Text(
                        text = guidance.title,
                        style = (if (isCompact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge)
                            .copy(fontWeight = FontWeight.Bold, lineHeight = if (isCompact) 18.sp else 22.sp),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 2,
                        softWrap = true,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = guidance.instruction.ifBlank { "Follow route" },
                    style = (if (isCompact) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.titleMedium)
                        .copy(fontWeight = FontWeight.SemiBold, lineHeight = if (isCompact) 16.sp else 20.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 3,
                    softWrap = true,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Bottom: Structured Journey Progress Bar (Placement A) or fallback raw ETA/Distance pill
        val hasStructuredJourney = showJourneyProgress &&
            journey.isNavigating &&
            !journey.isStale &&
            (journey.progress != null ||
                journey.remainingDistanceMeters != null ||
                journey.remainingDurationSeconds != null ||
                !journey.estimatedArrivalText.isNullOrBlank())

        if (hasStructuredJourney) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                JourneyProgressBar(
                    journey = journey,
                    speedUnit = speedUnit,
                    showDistance = showJourneyDistance,
                    showDuration = showJourneyDuration,
                    showEta = showJourneyEta,
                    compact = isCompact,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = if (isCompact) 6.dp else 8.dp)
                )
            }
        } else if (guidance.subText.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = guidance.subText,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = if (isCompact) 11.sp else 12.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        } else {
            Spacer(modifier = Modifier.height(1.dp))
        }
    }
}

@DrawableRes
internal fun maneuverIconResFor(type: ManeuverType): Int {
    return when (type) {
        ManeuverType.STRAIGHT -> R.drawable.ic_nav_straight
        ManeuverType.DEPART -> R.drawable.ic_nav_depart
        ManeuverType.TURN_LEFT -> R.drawable.ic_nav_turn_left
        ManeuverType.TURN_RIGHT -> R.drawable.ic_nav_turn_right
        ManeuverType.SLIGHT_LEFT -> R.drawable.ic_nav_turn_slight_left
        ManeuverType.SLIGHT_RIGHT -> R.drawable.ic_nav_turn_slight_right
        ManeuverType.SHARP_LEFT -> R.drawable.ic_nav_turn_sharp_left
        ManeuverType.SHARP_RIGHT -> R.drawable.ic_nav_turn_sharp_right
        ManeuverType.U_TURN -> R.drawable.ic_nav_uturn
        ManeuverType.FORK_LEFT -> R.drawable.ic_nav_fork_left
        ManeuverType.FORK_RIGHT -> R.drawable.ic_nav_fork_right
        ManeuverType.MERGE_LEFT -> R.drawable.ic_nav_merge_left
        ManeuverType.MERGE_RIGHT -> R.drawable.ic_nav_merge_right
        ManeuverType.RAMP_LEFT -> R.drawable.ic_nav_off_ramp_left
        ManeuverType.RAMP_RIGHT -> R.drawable.ic_nav_off_ramp_right
        ManeuverType.END_OF_ROAD_LEFT -> R.drawable.ic_nav_end_of_road_left
        ManeuverType.END_OF_ROAD_RIGHT -> R.drawable.ic_nav_end_of_road_right
        ManeuverType.ROUNDABOUT -> R.drawable.ic_nav_roundabout
        ManeuverType.ROUNDABOUT_LEFT -> R.drawable.ic_nav_roundabout_left
        ManeuverType.ROUNDABOUT_RIGHT -> R.drawable.ic_nav_roundabout_right
        ManeuverType.ROUNDABOUT_STRAIGHT -> R.drawable.ic_nav_roundabout_straight
        ManeuverType.ROUNDABOUT_SLIGHT_LEFT -> R.drawable.ic_nav_roundabout_slight_left
        ManeuverType.ROUNDABOUT_SLIGHT_RIGHT -> R.drawable.ic_nav_roundabout_slight_right
        ManeuverType.ROUNDABOUT_SHARP_LEFT -> R.drawable.ic_nav_roundabout_sharp_left
        ManeuverType.ROUNDABOUT_SHARP_RIGHT -> R.drawable.ic_nav_roundabout_sharp_right
        ManeuverType.DESTINATION -> R.drawable.ic_nav_arrive
        ManeuverType.DESTINATION_LEFT -> R.drawable.ic_nav_arrive_left
        ManeuverType.DESTINATION_RIGHT -> R.drawable.ic_nav_arrive_right
        ManeuverType.UNKNOWN -> R.drawable.ic_nav_straight
    }
}

@Composable
private fun IdleNavigationContent(
    homeAddress: String,
    onGoHomeClick: () -> Unit,
    onSearchClick: () -> Unit,
    onSelectNavAppClick: () -> Unit,
    isCompact: Boolean,
    isTight: Boolean = false
) {
    val compactPad = isCompact || isTight
    val iconCircle = if (isTight) 32.dp else 42.dp
    val iconGlyph = if (isTight) 18.dp else 24.dp

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(if (compactPad) 10.dp else 16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.NearMe,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(if (compactPad) 18.dp else 22.dp)
                )
                Spacer(modifier = Modifier.width(if (compactPad) 6.dp else 10.dp))
                Text(
                    text = "Navigation",
                    style = (if (compactPad) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleLarge)
                        .copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(
                onClick = onSelectNavAppClick,
                modifier = Modifier.size(if (compactPad) 28.dp else 36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "Configure navigation app",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(if (compactPad) 18.dp else 22.dp)
                )
            }
        }

        if (isCompact) {
            // Compact Mode: 2 action buttons next to each other horizontally for Home and Search
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Action 1: Go Home
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onGoHomeClick)
                        .semantics { contentDescription = "Go Home shortcut, launches navigation home" },
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Home,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Home",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                }

                // Action 2: Search Destination
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onSearchClick)
                        .semantics { contentDescription = "Search destination shortcut, launches navigation destination search" },
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Search",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                }
            }
        } else {
            // Standard / Medium Tablet Mode: 2 stacked action surfaces
            Spacer(modifier = Modifier.height(if (isTight) 4.dp else 6.dp))
            // Action 1: Go Home
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(if (isTight) 12.dp else 14.dp))
                    .clickable(onClick = onGoHomeClick)
                    .semantics { contentDescription = "Go Home shortcut, launches navigation home" },
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(if (isTight) 12.dp else 14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = if (isTight) 10.dp else 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(iconCircle)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Home,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(iconGlyph)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(if (isTight) 10.dp else 14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Go Home",
                                style = (if (isTight) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium)
                                    .copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            Text(
                                text = if (homeAddress.isNotBlank()) "Navigate to $homeAddress" else "Start navigation to home",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = if (isTight) 10.sp else 12.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(if (isTight) 13.dp else 16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(if (isTight) 6.dp else 8.dp))

            // Action 2: Search Destination
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(if (isTight) 12.dp else 14.dp))
                    .clickable(onClick = onSearchClick)
                    .semantics { contentDescription = "Search destination shortcut, launches navigation destination search" },
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(if (isTight) 12.dp else 14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = if (isTight) 10.dp else 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(iconCircle)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(iconGlyph)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(if (isTight) 10.dp else 14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Search",
                                style = (if (isTight) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium)
                                    .copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            Text(
                                text = "Find a place or address",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = if (isTight) 10.sp else 12.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(if (isTight) 13.dp else 16.dp)
                    )
                }
            }
        }
    }
}
