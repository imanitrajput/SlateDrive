package com.samsara.slatedrive.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samsara.slatedrive.theme.amoledCardBorder
import com.samsara.slatedrive.data.model.EmblemCropMode
import com.samsara.slatedrive.data.model.EmblemCropShape
import com.samsara.slatedrive.data.model.JourneyProgressPlacement
import com.samsara.slatedrive.data.model.SidebarHeaderPosition
import com.samsara.slatedrive.data.model.SpeedometerStyle
import com.samsara.slatedrive.data.model.SpeedometerTickDensity
import com.samsara.slatedrive.data.model.SubgreetingStyle
import com.samsara.slatedrive.data.model.ThreeTileLayout
import com.samsara.slatedrive.data.preferences.RoadlineSettings
import com.samsara.slatedrive.ui.components.VehicleEmblem
import com.samsara.slatedrive.ui.dashboard.DashboardGridLayout
import com.samsara.slatedrive.ui.speedometer.GaugeGeometry
import java.util.Locale

/**
 * Grouped callbacks for SlateDrive 2.0 settings controls to keep SettingsScreen's signature compact.
 */
data class V2SettingsCallbacks(
    val onOpenSpeedometerGallery: () -> Unit = {},
    val onSetShowSpeedometerTile: (Boolean) -> Unit = {},
    val onSetShowSecondaryTile: (Boolean) -> Unit = {},
    val onSetShowNavigationTile: (Boolean) -> Unit = {},
    val onSetShowMediaTile: (Boolean) -> Unit = {},
    val onSetThreeTileLayout: (ThreeTileLayout) -> Unit = {},
    val onSetSpeedometerTickDensity: (SpeedometerTickDensity) -> Unit = {},
    val onSetSpeedometerShowDigital: (Boolean) -> Unit = {},
    val onSetSpeedometerShowGpsStatus: (Boolean) -> Unit = {},
    val onSetSpeedometerShowCompass: (Boolean) -> Unit = {},
    val onSetSpeedometerSmoothingEnabled: (Boolean) -> Unit = {},
    val onSetSpeedometerVintageWarmAccent: (Boolean) -> Unit = {},
    val onResetSpeedometerDefaults: () -> Unit = {},
    val onSetShowJourneyProgress: (Boolean) -> Unit = {},
    val onSetJourneyProgressPlacement: (JourneyProgressPlacement) -> Unit = {},
    val onSetAllowEstimatedJourneyProgress: (Boolean) -> Unit = {},
    val onSetShowJourneyDistance: (Boolean) -> Unit = {},
    val onSetShowJourneyDuration: (Boolean) -> Unit = {},
    val onSetShowJourneyEta: (Boolean) -> Unit = {},
    val onSetReducedAnimations: (Boolean) -> Unit = {},
    val onSetLowPerformanceMode: (Boolean) -> Unit = {},
    val onSetEmblemScale: (Float) -> Unit = {},
    val onSetEmblemOffset: (Float, Float) -> Unit = { _, _ -> },
    val onSetEmblemCropMode: (EmblemCropMode) -> Unit = {},
    val onSetEmblemCropShape: (EmblemCropShape) -> Unit = {},
    val onResetEmblemTransform: () -> Unit = {},
    val onSetSubgreetingStyle: (SubgreetingStyle) -> Unit = {},
    val onSetSidebarHeaderPosition: (SidebarHeaderPosition) -> Unit = {}
)

@Composable
fun SidebarHeaderPositionSelector(
    selectedPosition: SidebarHeaderPosition,
    onSelectPosition: (SidebarHeaderPosition) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Greeting & Emblem Position",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SidebarHeaderPosition.entries.forEach { pos ->
                FilterChip(
                    selected = selectedPosition == pos,
                    onClick = { onSelectPosition(pos) },
                    label = { Text(pos.displayName) },
                    leadingIcon = if (selectedPosition == pos) {
                        { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    } else null,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SubgreetingStyleSelector(
    selectedStyle: SubgreetingStyle,
    onSelectStyle: (SubgreetingStyle) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Subgreeting Vibe",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SubgreetingStyle.entries.forEach { style ->
                FilterChip(
                    selected = selectedStyle == style,
                    onClick = { onSelectStyle(style) },
                    label = { Text(style.displayName) },
                    leadingIcon = if (selectedStyle == style) {
                        { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    } else null,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }
        Text(
            text = "${selectedStyle.description} • Tap the subgreeting on the dashboard to shuffle.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EmblemAdjustmentEditor(
    settings: RoadlineSettings,
    callbacks: V2SettingsCallbacks
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Fine-Tune Emblem (drag or pinch preview)",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface
        )

        // Interactive draggable & pinch-zoomable preview frame
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
                .pointerInput(settings.emblemScale, settings.emblemOffsetX, settings.emblemOffsetY) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        if (zoom != 1f) {
                            callbacks.onSetEmblemScale((settings.emblemScale * zoom).coerceIn(0.4f, 2.5f))
                        }
                        if (pan.x != 0f || pan.y != 0f) {
                            val nextX = (settings.emblemOffsetX + pan.x / (size.width * 0.45f)).coerceIn(-1f, 1f)
                            val nextY = (settings.emblemOffsetY + pan.y / (size.height * 0.45f)).coerceIn(-1f, 1f)
                            callbacks.onSetEmblemOffset(nextX, nextY)
                        }
                    }
                }
        ) {
            Box(contentAlignment = Alignment.Center) {
                VehicleEmblem(
                    brand = settings.vehicleBrand,
                    customLogoUri = settings.customLogoUri,
                    emblemHeight = 104.dp,
                    scale = settings.emblemScale,
                    offsetX = settings.emblemOffsetX,
                    offsetY = settings.emblemOffsetY,
                    cropMode = settings.emblemCropMode,
                    cropShape = settings.emblemCropShape
                )
            }
        }

        // Crop mode & frame shape
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            EmblemCropMode.entries.forEach { mode ->
                FilterChip(
                    selected = settings.emblemCropMode == mode,
                    onClick = { callbacks.onSetEmblemCropMode(mode) },
                    label = { Text(mode.displayName) },
                    shape = RoundedCornerShape(10.dp)
                )
            }
            EmblemCropShape.entries.forEach { shape ->
                FilterChip(
                    selected = settings.emblemCropShape == shape,
                    onClick = { callbacks.onSetEmblemCropShape(shape) },
                    label = { Text(shape.displayName) },
                    shape = RoundedCornerShape(10.dp)
                )
            }
        }

        // Resize / Zoom slider
        LabeledFloatSlider(
            label = "Size / Zoom",
            valueText = String.format(Locale.US, "%.2f×", settings.emblemScale),
            value = settings.emblemScale,
            range = 0.4f..2.5f,
            onValueChange = callbacks.onSetEmblemScale
        )
        // Position X slider
        LabeledFloatSlider(
            label = "Horizontal Position",
            valueText = "${(settings.emblemOffsetX * 100).toInt()}%",
            value = settings.emblemOffsetX,
            range = -1.0f..1.0f,
            onValueChange = { callbacks.onSetEmblemOffset(it, settings.emblemOffsetY) }
        )
        // Position Y slider
        LabeledFloatSlider(
            label = "Vertical Position",
            valueText = "${(settings.emblemOffsetY * 100).toInt()}%",
            value = settings.emblemOffsetY,
            range = -1.0f..1.0f,
            onValueChange = { callbacks.onSetEmblemOffset(settings.emblemOffsetX, it) }
        )

        OutlinedButton(
            onClick = callbacks.onResetEmblemTransform,
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Reset Emblem Position & Size")
        }
    }
}

@Composable
private fun LabeledFloatSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range
        )
    }
}

@Composable
fun EmblemFineTuneDialog(
    settings: RoadlineSettings,
    callbacks: V2SettingsCallbacks,
    onDismiss: () -> Unit
) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Fine-Tune Vehicle Emblem",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                EmblemAdjustmentEditor(settings = settings, callbacks = callbacks)
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, shape = RoundedCornerShape(12.dp)) {
                Text("Done")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpeedometerV2Controls(
    settings: RoadlineSettings,
    callbacks: V2SettingsCallbacks,
    onSetSpeedometerMaxScale: (Int) -> Unit
) {
    val style = settings.speedometerStyle
    val supportsTicks = style in listOf(
        SpeedometerStyle.CLASSIC_ANALOGUE,
        SpeedometerStyle.HYBRID_ANALOGUE,
        SpeedometerStyle.VINTAGE_ANALOGUE,
        SpeedometerStyle.SPORT
    )
    val supportsDigitalToggle = style in listOf(
        SpeedometerStyle.CLASSIC_ANALOGUE,
        SpeedometerStyle.VINTAGE_ANALOGUE
    )
    val supportsScale = style != SpeedometerStyle.DIGITAL && style != SpeedometerStyle.SEGMENTED_DIGITAL

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Gallery launcher button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = "Speedometer Style",
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Current: ${style.displayName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Button(
                onClick = callbacks.onOpenSpeedometerGallery,
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.GridView, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Browse Gallery")
            }
        }

        if (supportsScale) {
            Text(
                text = "Dial Max Scale",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                GaugeGeometry.scalePresetsForUnit(settings.speedUnit).forEach { scale ->
                    FilterChip(
                        selected = settings.speedometerMaxScale == scale,
                        onClick = { onSetSpeedometerMaxScale(scale) },
                        label = { Text("$scale ${settings.speedUnit.unitSymbol}") },
                        leadingIcon = if (settings.speedometerMaxScale == scale) {
                            { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null,
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
        }

        if (supportsTicks) {
            Text(
                text = "Tick Density",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SpeedometerTickDensity.entries.forEach { density ->
                    FilterChip(
                        selected = settings.speedometerTickDensity == density,
                        onClick = { callbacks.onSetSpeedometerTickDensity(density) },
                        label = { Text(density.displayName) },
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
        }

        if (supportsDigitalToggle) {
            SettingsSwitchRow(
                title = "Show Digital Readout",
                subtitle = "Displays numeric speed inside analogue dials",
                checked = settings.speedometerShowDigital,
                onCheckedChange = callbacks.onSetSpeedometerShowDigital
            )
        }

        if (style == SpeedometerStyle.VINTAGE_ANALOGUE) {
            SettingsSwitchRow(
                title = "Warm Amber Vintage Accent",
                subtitle = "Optional warm retro palette for Vintage Analogue",
                checked = settings.speedometerVintageWarmAccent,
                onCheckedChange = callbacks.onSetSpeedometerVintageWarmAccent
            )
        }

        SettingsSwitchRow(
            title = "Show GPS Status Badge",
            subtitle = "Shows acquiring, available, stale, or unavailable state",
            checked = settings.speedometerShowGpsStatus,
            onCheckedChange = callbacks.onSetSpeedometerShowGpsStatus
        )
        SettingsSwitchRow(
            title = "Show Compass Heading",
            subtitle = "Displays bearing only when a valid GPS heading exists",
            checked = settings.speedometerShowCompass,
            onCheckedChange = callbacks.onSetSpeedometerShowCompass
        )
        SettingsSwitchRow(
            title = "Needle & Arc Smoothing",
            subtitle = "Short interpolation on speed changes (disabled in reduced motion)",
            checked = settings.speedometerSmoothingEnabled,
            onCheckedChange = callbacks.onSetSpeedometerSmoothingEnabled
        )

        OutlinedButton(
            onClick = callbacks.onResetSpeedometerDefaults,
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Reset Speedometer Defaults")
        }
    }
}

@Composable
fun DashboardV2SettingsCard(
    settings: RoadlineSettings,
    callbacks: V2SettingsCallbacks
) {
    val gridPlan = remember(
        settings.showSpeedometerTile,
        settings.showSecondaryTile,
        settings.showNavigationTile,
        settings.showMediaTile,
        settings.threeTileLayout
    ) {
        DashboardGridLayout.resolve(
            showSpeedometer = settings.showSpeedometerTile,
            showSecondary = settings.showSecondaryTile,
            showNavigation = settings.showNavigationTile,
            showMedia = settings.showMediaTile,
            threeTileLayout = settings.threeTileLayout
        )
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = amoledCardBorder()
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Dynamic Dashboard Bento Grid",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Choose 1 to 4 tiles; layout adapts automatically (2/2, 1/2, 1/1, or Single)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = gridPlan.layoutLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // Live miniature layout preview
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
            ) {
                if (gridPlan.isEmpty) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "No tiles enabled",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight()
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        gridPlan.rows.forEach { rowTiles ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                rowTiles.forEach { tile ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = tile.label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 11.sp
                                            ),
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            SettingsSwitchRow(
                title = "Speedometer",
                subtitle = "Live GPS speed, compass heading, and trip computer",
                checked = settings.showSpeedometerTile,
                onCheckedChange = callbacks.onSetShowSpeedometerTile
            )
            SettingsSwitchRow(
                title = "Clock & Weather",
                subtitle = "Time, date, weather forecast, or trip summary",
                checked = settings.showSecondaryTile,
                onCheckedChange = callbacks.onSetShowSecondaryTile
            )
            SettingsSwitchRow(
                title = "Navigation",
                subtitle = "Go Home / Search shortcuts, turn-by-turn guidance & journey progress",
                checked = settings.showNavigationTile,
                onCheckedChange = callbacks.onSetShowNavigationTile
            )
            SettingsSwitchRow(
                title = "Now Playing",
                subtitle = "Active media artwork and playback controls",
                checked = settings.showMediaTile,
                onCheckedChange = callbacks.onSetShowMediaTile
            )

            if (gridPlan.totalTiles == 3) {
                Text(
                    text = "3-Tile Arrangement",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThreeTileLayout.entries.forEach { option ->
                        FilterChip(
                            selected = settings.threeTileLayout == option,
                            onClick = { callbacks.onSetThreeTileLayout(option) },
                            label = { Text(option.displayName) },
                            leadingIcon = if (settings.threeTileLayout == option) {
                                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NavigationJourneySettingsCard(
    settings: RoadlineSettings,
    callbacks: V2SettingsCallbacks
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = amoledCardBorder()
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Navigation Journey Progress",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            SettingsSwitchRow(
                title = "Show Journey Progress Bar",
                subtitle = "Complements existing turn-by-turn guidance when route distance or progress is available",
                checked = settings.showJourneyProgress,
                onCheckedChange = callbacks.onSetShowJourneyProgress
            )
            if (settings.showJourneyProgress) {
                Text(
                    text = "Placement",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    JourneyProgressPlacement.entries.forEach { placement ->
                        FilterChip(
                            selected = settings.journeyProgressPlacement == placement,
                            onClick = { callbacks.onSetJourneyProgressPlacement(placement) },
                            label = { Text(placement.displayName) },
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
                SettingsSwitchRow(
                    title = "Allow Estimated Progress",
                    subtitle = "When apps omit total trip distance, tracks estimated progress from the first remaining route distance seen (clearly labeled Est.)",
                    checked = settings.allowEstimatedJourneyProgress,
                    onCheckedChange = callbacks.onSetAllowEstimatedJourneyProgress
                )
                SettingsSwitchRow(
                    title = "Show Remaining Distance",
                    subtitle = "Displays parsed route distance remaining",
                    checked = settings.showJourneyDistance,
                    onCheckedChange = callbacks.onSetShowJourneyDistance
                )
                SettingsSwitchRow(
                    title = "Show Remaining Duration",
                    subtitle = "Displays estimated time left",
                    checked = settings.showJourneyDuration,
                    onCheckedChange = callbacks.onSetShowJourneyDuration
                )
                SettingsSwitchRow(
                    title = "Show ETA",
                    subtitle = "Displays arrival time when exposed by the navigation app",
                    checked = settings.showJourneyEta,
                    onCheckedChange = callbacks.onSetShowJourneyEta
                )
            }
        }
    }
}

@Composable
fun PerformanceSettingsCard(
    settings: RoadlineSettings,
    callbacks: V2SettingsCallbacks
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = amoledCardBorder()
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Performance & Motion",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            SettingsSwitchRow(
                title = "Reduced Animations",
                subtitle = "Replaces mode transitions, panel expands, and needle interpolation with instant updates",
                checked = settings.reducedAnimations,
                onCheckedChange = callbacks.onSetReducedAnimations
            )
            SettingsSwitchRow(
                title = "Low-Performance Mode",
                subtitle = "Disables non-essential visual motion for older head units while preserving speed and navigation accuracy",
                checked = settings.lowPerformanceMode,
                onCheckedChange = callbacks.onSetLowPerformanceMode
            )
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun StepperRow(
    label: String,
    valueText: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$label: $valueText",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum"
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onDecrement, shape = RoundedCornerShape(10.dp)) { Text("−") }
            OutlinedButton(onClick = onIncrement, shape = RoundedCornerShape(10.dp)) { Text("+") }
        }
    }
}
