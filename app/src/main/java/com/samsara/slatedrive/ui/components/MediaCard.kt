package com.samsara.slatedrive.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samsara.slatedrive.data.model.MediaPlaybackState

@Composable
fun MediaCard(
    playbackState: MediaPlaybackState,
    onPlayPauseClick: () -> Unit,
    onSkipNextClick: () -> Unit,
    onSkipPreviousClick: () -> Unit,
    onOpenMusicAppClick: () -> Unit,
    onGrantPermissionClick: () -> Unit,
    onSelectMusicAppClick: () -> Unit,
    onSeekTo: (Long) -> Unit = {},
    isCompact: Boolean = androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp < 550,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxSize(),
        shape = RoundedCornerShape(24.dp),
        border = com.samsara.slatedrive.theme.amoledCardBorder(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isTight = isCompact || maxHeight < 185.dp || maxWidth < 340.dp
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = if (isTight) 10.dp else 16.dp,
                        end = if (isTight) 10.dp else 16.dp,
                        top = if (isTight) 8.dp else 14.dp,
                        bottom = if (isTight) 8.dp else 14.dp
                    ),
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
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(if (isTight) 16.dp else 22.dp)
                        )
                        Spacer(modifier = Modifier.width(if (isTight) 6.dp else 10.dp))
                        Text(
                            text = "Now Playing",
                            style = (if (isTight) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleLarge)
                                .copy(fontWeight = FontWeight.SemiBold, fontSize = if (isTight) 13.sp else 18.sp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        onClick = onSelectMusicAppClick,
                        modifier = Modifier.size(if (isTight) 26.dp else 36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Configure music options",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(if (isTight) 18.dp else 22.dp)
                        )
                    }
                }

                if (!playbackState.hasNotificationPermission) {
                    // Permission required empty state
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(vertical = if (isTight) 2.dp else 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(if (isTight) 20.dp else 34.dp)
                        )
                        Spacer(modifier = Modifier.height(if (isTight) 2.dp else 4.dp))
                        Text(
                            text = if (isTight) "Media Access Required" else "Media Session Access Required",
                            style = (if (isTight) MaterialTheme.typography.labelMedium else MaterialTheme.typography.titleSmall)
                                .copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                        Text(
                            text = if (isTight) "Enable notification access for media controls."
                            else "Grant notification listener access to read now playing tracks and media controls.",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = if (isTight) 10.sp else 12.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = if (isTight) 1 else 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        Spacer(modifier = Modifier.height(if (isTight) 4.dp else 8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(
                                onClick = onGrantPermissionClick,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = if (isTight) 10.dp else 14.dp, vertical = 4.dp),
                                modifier = Modifier.height(if (isTight) 30.dp else 36.dp)
                            ) {
                                Text("Grant Access", style = MaterialTheme.typography.labelSmall)
                            }
                            FilledTonalButton(
                                onClick = onOpenMusicAppClick,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = if (isTight) 10.dp else 14.dp, vertical = 4.dp),
                                modifier = Modifier.height(if (isTight) 30.dp else 36.dp)
                            ) {
                                Text("Open Music", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                } else if (!playbackState.isAvailable) {
                // No active playback empty state
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = if (isCompact) 4.dp else 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(if (isCompact) 26.dp else 40.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "No media currently playing",
                        style = if (isCompact) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = onOpenMusicAppClick,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text("Open Music App", style = MaterialTheme.typography.labelSmall)
                    }
                }
            } else {
                if (isCompact) {
                    // Compact Mode: No album art, track details & transport controls centered
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        // Centered Track info
                        Text(
                            text = playbackState.title.ifBlank { "No Track Title" },
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(1.dp))
                        Text(
                            text = playbackState.artist.ifBlank { "Unknown Artist" },
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 11.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Centered Transport Controls
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            androidx.compose.material3.FilledTonalIconButton(
                                onClick = onSkipPreviousClick,
                                colors = androidx.compose.material3.IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                ),
                                modifier = Modifier
                                    .size(36.dp)
                                    .semantics { contentDescription = "Previous Track" }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SkipPrevious,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            androidx.compose.material3.FilledIconButton(
                                onClick = onPlayPauseClick,
                                colors = androidx.compose.material3.IconButtonDefaults.filledIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier
                                    .size(44.dp)
                                    .semantics { contentDescription = if (playbackState.isPlaying) "Pause" else "Play" }
                            ) {
                                Icon(
                                    imageVector = if (playbackState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            androidx.compose.material3.FilledTonalIconButton(
                                onClick = onSkipNextClick,
                                colors = androidx.compose.material3.IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                ),
                                modifier = Modifier
                                    .size(36.dp)
                                    .semantics { contentDescription = "Next Track" }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SkipNext,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                } else {
                    // Standard Tablet Mode: Ergonomic 2-Column Split
                    // Top: Left has Album Art + Track Info; Right has Large MD3 Transport Controls
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // LEFT HALF: Album Artwork + Track Details (Title, Artist, App Badge)
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                        Surface(
                            modifier = Modifier
                                .size(if (isTight) 46.dp else 64.dp)
                                .clip(RoundedCornerShape(if (isTight) 12.dp else 16.dp)),
                            shape = RoundedCornerShape(if (isTight) 12.dp else 16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                                if (playbackState.artwork != null) {
                                    Image(
                                        bitmap = playbackState.artwork.asImageBitmap(),
                                        contentDescription = "Album art for ${playbackState.title}",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(
                                                        Color(0xFFEA580C),
                                                        Color(0xFF7C3AED),
                                                        Color(0xFF1E3A8A)
                                                    )
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.MusicNote,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(34.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = playbackState.title,
                                    style = (if (isTight) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleLarge)
                                        .copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = playbackState.artist.ifBlank { "Unknown Artist" },
                                    style = (if (isTight) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                if (playbackState.appName.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        modifier = Modifier.padding(top = 4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0xFF22C55E))
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = playbackState.appName,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // RIGHT HALF: Prominently Uniform Material Design 3 Transport Controls (wrapContentWidth)
                        Row(
                            modifier = Modifier.wrapContentWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Previous Track
                            androidx.compose.material3.FilledTonalIconButton(
                                onClick = onSkipPreviousClick,
                                colors = androidx.compose.material3.IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                ),
                                modifier = Modifier
                                    .size(if (isTight) 34.dp else 46.dp)
                                    .semantics { contentDescription = "Previous Track" }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SkipPrevious,
                                    contentDescription = null,
                                    modifier = Modifier.size(if (isTight) 18.dp else 24.dp)
                                )
                            }

                            // Play/Pause
                            androidx.compose.material3.FilledIconButton(
                                onClick = onPlayPauseClick,
                                colors = androidx.compose.material3.IconButtonDefaults.filledIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier
                                    .size(if (isTight) 42.dp else 56.dp)
                                    .semantics { contentDescription = if (playbackState.isPlaying) "Pause" else "Play" }
                            ) {
                                Icon(
                                    imageVector = if (playbackState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(if (isTight) 22.dp else 30.dp)
                                )
                            }

                            // Next Track
                            androidx.compose.material3.FilledTonalIconButton(
                                onClick = onSkipNextClick,
                                colors = androidx.compose.material3.IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                ),
                                modifier = Modifier
                                    .size(if (isTight) 34.dp else 46.dp)
                                    .semantics { contentDescription = "Next Track" }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SkipNext,
                                    contentDescription = null,
                                    modifier = Modifier.size(if (isTight) 18.dp else 24.dp)
                                )
                            }
                        }
                    }
                }

                // BOTTOM: Full-width Interactive Progress & Seek Bar
                val posMs = playbackState.positionMs
                val durMs = playbackState.durationMs
                val actualProgress = if (durMs > 0) (posMs.toFloat() / durMs.toFloat()).coerceIn(0f, 1f) else 0f

                var isDragging by remember { mutableStateOf(false) }
                var dragProgress by remember { mutableStateOf(0f) }

                val displayProgress = if (isDragging) dragProgress else actualProgress
                val displayTimeMs = if (isDragging && durMs > 0) (dragProgress * durMs).toLong().coerceIn(0L, durMs) else posMs

                Column(modifier = Modifier.fillMaxWidth()) {
                    SlateSlider(
                        value = displayProgress,
                        onValueChange = { fraction ->
                            isDragging = true
                            dragProgress = fraction
                        },
                        onValueChangeFinished = {
                            isDragging = false
                            if (durMs > 0) {
                                val targetMs = (dragProgress * durMs).toLong().coerceIn(0L, durMs)
                                onSeekTo(targetMs)
                            }
                        },
                        enabled = playbackState.hasNotificationPermission && durMs > 0,
                        trackHeight = if (isTight) 8.dp else SLATE_SLIDER_TRACK_HEIGHT,
                        containerHeight = if (isTight) 18.dp else SLATE_SLIDER_CONTAINER_HEIGHT,
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics { contentDescription = "Media playback seek bar" }
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = formatTime(displayTimeMs),
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = if (isTight) 9.sp else 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = formatTime(durMs),
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = if (isTight) 9.sp else 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        }
    }
}

private fun formatTime(ms: Long): String {
    if (ms <= 0) return "0:00"
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format("%d:%02d", minutes, seconds)
}
