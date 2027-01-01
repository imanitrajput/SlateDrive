package com.samsara.slatedrive.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import com.samsara.slatedrive.data.model.AppInfo

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FavouritesDock(
    favourites: List<AppInfo?>,
    onAppClick: (String) -> Unit,
    onAddSlotClick: (Int) -> Unit,
    onRemoveSlotClick: (Int) -> Unit = {},
    onEditFavouritesClick: () -> Unit,
    onAllAppsClick: () -> Unit,
    hapticFeedbackEnabled: Boolean = true,
    isCompact: Boolean = androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp < 470,
    isMedium: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var longPressedSlot by remember { mutableStateOf<Pair<Int, AppInfo>?>(null) }

    fun performHaptic() {
        if (hapticFeedbackEnabled) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    longPressedSlot?.let { (slotIdx, app) ->
        AlertDialog(
            onDismissRequest = { longPressedSlot = null },
            title = { Text(app.label) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(
                        onClick = {
                            longPressedSlot = null
                            onAppClick(app.packageName)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Launch") }
                    FilledTonalButton(
                        onClick = {
                            longPressedSlot = null
                            onAddSlotClick(slotIdx)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Replace App") }
                    OutlinedButton(
                        onClick = {
                            longPressedSlot = null
                            try {
                                val intent = android.content.Intent(
                                    android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    android.net.Uri.parse("package:${app.packageName}")
                                ).apply { addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK) }
                                context.startActivity(intent)
                            } catch (_: Exception) {}
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("App Info") }
                    OutlinedButton(
                        onClick = {
                            longPressedSlot = null
                            onRemoveSlotClick(slotIdx)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Remove from Dock", color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = {
                TextButton(onClick = { longPressedSlot = null }) { Text("Close") }
            }
        )
    }

    val slotCount = favourites.size.coerceIn(4, 6)
    val isDense = slotCount > 4
    val useSlimRow = isCompact || isMedium

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(if (useSlimRow) 18.dp else 22.dp),
        border = com.samsara.slatedrive.theme.amoledCardBorder(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        if (useSlimRow) {
            // Slim single-row dock for compact phones & medium tablets (maximizes vertical room for hero tiles)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = if (isCompact) 8.dp else 12.dp,
                        vertical = if (isCompact) 5.dp else 7.dp
                    ),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 0 until slotCount) {
                    val app = favourites.getOrNull(i)
                    if (app != null) {
                        AppTileItem(
                            app = app,
                            onClick = {
                                performHaptic()
                                onAppClick(app.packageName)
                            },
                            onLongClick = {
                                performHaptic()
                                longPressedSlot = i to app
                            },
                            isCompact = isCompact,
                            isMedium = isMedium,
                            isDense = isDense,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        EmptyAppTileItem(
                            slotIndex = i,
                            onClick = {
                                performHaptic()
                                onAddSlotClick(i)
                            },
                            isCompact = isCompact,
                            isMedium = isMedium,
                            isDense = isDense,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Divider between favourites and utility actions
                Surface(
                    modifier = Modifier
                        .height(if (isCompact) 34.dp else 40.dp)
                        .width(1.dp)
                        .padding(horizontal = 3.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                ) {}

                AllAppsTileItem(
                    onClick = {
                        performHaptic()
                        onAllAppsClick()
                    },
                    isCompact = isCompact,
                    isMedium = isMedium,
                    isDense = isDense,
                    modifier = Modifier.weight(1f)
                )

                // Compact Edit icon button instead of a full header row
                FilledTonalIconButton(
                    onClick = {
                        performHaptic()
                        onEditFavouritesClick()
                    },
                    modifier = Modifier
                        .size(if (isCompact) 32.dp else 36.dp)
                        .semantics { contentDescription = "Edit favourites" }
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(if (isCompact) 15.dp else 17.dp)
                    )
                }
            }
        } else {
            // Expanded tablet dock: streamlined header + balanced tiles
            Column(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Favourites",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    FilledTonalButton(
                        onClick = {
                            performHaptic()
                            onEditFavouritesClick()
                        },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(text = "Edit", style = MaterialTheme.typography.labelMedium)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (i in 0 until slotCount) {
                        val app = favourites.getOrNull(i)
                        if (app != null) {
                            AppTileItem(
                                app = app,
                                onClick = {
                                    performHaptic()
                                    onAppClick(app.packageName)
                                },
                                isCompact = false,
                                isMedium = false,
                                isDense = isDense,
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            EmptyAppTileItem(
                                slotIndex = i,
                                onClick = {
                                    performHaptic()
                                    onAddSlotClick(i)
                                },
                                isCompact = false,
                                isMedium = false,
                                isDense = isDense,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .height(if (isDense) 48.dp else 56.dp)
                            .width(1.dp)
                            .padding(horizontal = 4.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    ) {}

                    AllAppsTileItem(
                        onClick = {
                            performHaptic()
                            onAllAppsClick()
                        },
                        isCompact = false,
                        isMedium = false,
                        isDense = isDense,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

private fun dockTileSize(isCompact: Boolean, isMedium: Boolean, isDense: Boolean) = when {
    isCompact -> if (isDense) 38.dp else 44.dp
    isMedium -> if (isDense) 44.dp else 50.dp
    else -> if (isDense) 56.dp else 66.dp
}

private fun dockTileShape(isCompact: Boolean, isMedium: Boolean, isDense: Boolean) = when {
    isCompact || isMedium || isDense -> RoundedCornerShape(14.dp)
    else -> RoundedCornerShape(18.dp)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppTileItem(
    app: AppInfo,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    isCompact: Boolean = false,
    isMedium: Boolean = false,
    isDense: Boolean = false,
    modifier: Modifier = Modifier
) {
    val tileSize = dockTileSize(isCompact, isMedium, isDense)
    val tileShape = dockTileShape(isCompact, isMedium, isDense)

    Column(
        modifier = modifier
            .padding(horizontal = 2.dp)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .semantics { contentDescription = "Launch ${app.label}" },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HomeScreenAppIcon(
            drawable = app.icon,
            label = app.label,
            tileSize = tileSize,
            shape = tileShape
        )
        Spacer(modifier = Modifier.height(if (isCompact || isMedium) 2.dp else 5.dp))
        Text(
            text = app.label,
            style = if (isCompact || isMedium || isDense) {
                MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            } else {
                MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            },
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun EmptyAppTileItem(
    slotIndex: Int,
    onClick: () -> Unit,
    isCompact: Boolean = false,
    isMedium: Boolean = false,
    isDense: Boolean = false,
    modifier: Modifier = Modifier
) {
    val tileSize = dockTileSize(isCompact, isMedium, isDense)
    val tileShape = dockTileShape(isCompact, isMedium, isDense)

    Column(
        modifier = modifier
            .padding(horizontal = 2.dp)
            .clickable(onClick = onClick)
            .semantics { contentDescription = "Add app to favourites slot ${slotIndex + 1}" },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier
                .size(tileSize)
                .clip(tileShape),
            shape = tileShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(tileSize * 0.42f)
                )
            }
        }
        Spacer(modifier = Modifier.height(if (isCompact || isMedium) 2.dp else 5.dp))
        Text(
            text = "Add",
            style = if (isCompact || isMedium || isDense) {
                MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp)
            } else {
                MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, fontWeight = FontWeight.Medium)
            },
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun AllAppsTileItem(
    onClick: () -> Unit,
    isCompact: Boolean = false,
    isMedium: Boolean = false,
    isDense: Boolean = false,
    modifier: Modifier = Modifier
) {
    val tileSize = dockTileSize(isCompact, isMedium, isDense)
    val tileShape = dockTileShape(isCompact, isMedium, isDense)

    Column(
        modifier = modifier
            .padding(horizontal = 2.dp)
            .clickable(onClick = onClick)
            .semantics { contentDescription = "All Apps drawer" },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier
                .size(tileSize)
                .clip(tileShape),
            shape = tileShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Apps,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(tileSize * 0.48f)
                )
            }
        }
        Spacer(modifier = Modifier.height(if (isCompact || isMedium) 2.dp else 5.dp))
        Text(
            text = "All Apps",
            style = if (isCompact || isMedium || isDense) {
                MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            } else {
                MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            },
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun HomeScreenAppIcon(
    drawable: Drawable?,
    label: String,
    modifier: Modifier = Modifier,
    tileSize: androidx.compose.ui.unit.Dp = 66.dp,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(18.dp)
) {
    val innerIconSize = tileSize * 0.68f
    if (drawable == null) {
        Surface(
            modifier = modifier
                .size(tileSize)
                .clip(shape),
            shape = shape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Apps,
                    contentDescription = label,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(tileSize * 0.45f)
                )
            }
        }
    } else {
        val isAdaptive = remember(drawable) {
            android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O &&
                drawable is android.graphics.drawable.AdaptiveIconDrawable
        }

        if (isAdaptive && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O &&
            drawable is android.graphics.drawable.AdaptiveIconDrawable
        ) {
            val adaptiveBitmap = remember(drawable) {
                try {
                    val size = 256
                    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
                    val canvas = Canvas(bitmap)

                    drawable.background?.let { bg ->
                        bg.setBounds(0, 0, size, size)
                        bg.draw(canvas)
                    }

                    drawable.foreground?.let { fg ->
                        fg.setBounds(0, 0, size, size)
                        fg.draw(canvas)
                    }

                    bitmap
                } catch (e: Exception) {
                    null
                }
            }

            if (adaptiveBitmap != null) {
                Surface(
                    modifier = modifier
                        .size(tileSize)
                        .clip(shape),
                    shape = shape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Image(
                        bitmap = adaptiveBitmap.asImageBitmap(),
                        contentDescription = label,
                        modifier = Modifier.size(tileSize)
                    )
                }
            } else {
                Surface(
                    modifier = modifier
                        .size(tileSize)
                        .clip(shape),
                    shape = shape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        DrawableImage(
                            drawable = drawable,
                            contentDescription = label,
                            modifier = Modifier.size(innerIconSize)
                        )
                    }
                }
            }
        } else {
            Surface(
                modifier = modifier
                    .size(tileSize)
                    .clip(shape),
                shape = shape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Box(contentAlignment = Alignment.Center) {
                    DrawableImage(
                        drawable = drawable,
                        contentDescription = label,
                        modifier = Modifier.size(innerIconSize)
                    )
                }
            }
        }
    }
}

@Composable
fun DrawableImage(
    drawable: Drawable?,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    if (drawable == null) {
        Icon(
            imageVector = Icons.Default.Apps,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.primary,
            modifier = modifier
        )
        return
    }

    val bitmap = remember(drawable) {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            drawable.bitmap
        } else {
            val width = if (drawable.intrinsicWidth > 0) drawable.intrinsicWidth else 96
            val height = if (drawable.intrinsicHeight > 0) drawable.intrinsicHeight else 96
            val b = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(b)
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)
            b
        }
    }

    Image(
        bitmap = bitmap.asImageBitmap(),
        contentDescription = contentDescription,
        modifier = modifier
    )
}
