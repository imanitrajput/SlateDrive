package com.samsara.slatedrive.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samsara.slatedrive.data.model.VehicleBrand

/**
 * Bento Grid Header Area: Greetings (Transparent / borderless)
 * Spans the wide dashboard column top row without card background.
 * On compact screens, vehicle emblem is placed inline with greeting to maximize control panel height.
 */
@Composable
fun GreetingsCard(
    greetingPrefix: String,
    userName: String,
    brand: VehicleBrand = VehicleBrand.NONE,
    customLogoUri: String = "",
    onEmblemClick: () -> Unit = {},
    subtitle: String = "Drive safe • Ready when you are",
    isCompact: Boolean = androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp < 470,
    isMedium: Boolean = false,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = if (isCompact || isMedium) 8.dp else 12.dp,
                    vertical = if (isCompact || isMedium) 2.dp else 6.dp
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                val displayName = userName.ifBlank { "User" }
                val annotatedGreeting = buildAnnotatedString {
                    append("$greetingPrefix, ")
                    withStyle(
                        style = SpanStyle(
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    ) {
                        append(displayName)
                    }
                }

                Text(
                    text = annotatedGreeting,
                    style = (when {
                        isCompact -> MaterialTheme.typography.titleMedium
                        isMedium -> MaterialTheme.typography.titleLarge
                        else -> MaterialTheme.typography.headlineMedium
                    }).copy(
                        fontWeight = if (isCompact) FontWeight.Bold else FontWeight.ExtraBold,
                        fontSize = when {
                            isCompact -> 15.sp
                            isMedium -> 21.sp
                            else -> 28.sp
                        }
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(if (isCompact || isMedium) 1.dp else 2.dp))
                Text(
                    text = subtitle,
                    style = (when {
                        isCompact || isMedium -> MaterialTheme.typography.bodySmall
                        else -> MaterialTheme.typography.titleSmall
                    }).copy(
                        fontWeight = FontWeight.Normal,
                        fontSize = when {
                            isCompact -> 11.sp
                            isMedium -> 12.sp
                            else -> 15.sp
                        }
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (isCompact) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onEmblemClick)
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (brand == VehicleBrand.NONE) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DirectionsCar,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "SlateDrive",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    letterSpacing = 0.5.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        VehicleEmblem(
                            brand = brand,
                            customLogoUri = customLogoUri,
                            emblemHeight = 32.dp
                        )
                    }
                }
            }
        }
    }
}

/**
 * Bento Grid Header Area: Vehicle Emblem (Transparent / borderless)
 * Spans the control column top row, matching the height of GreetingsCard without card background.
 */
@Composable
fun VehicleEmblemCard(
    brand: VehicleBrand,
    customLogoUri: String = "",
    onSettingsClick: () -> Unit = {},
    isCompact: Boolean = androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp < 470,
    isMedium: Boolean = false,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onSettingsClick)
            .semantics { contentDescription = "Vehicle Emblem: ${brand.displayName}, tap to open vehicle preferences" }
            .padding(
                horizontal = if (isCompact || isMedium) 6.dp else 12.dp,
                vertical = if (isCompact || isMedium) 2.dp else 6.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        if (brand == VehicleBrand.NONE) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (isCompact) 6.dp else 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.DirectionsCar,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(when {
                        isCompact -> 18.dp
                        isMedium -> 24.dp
                        else -> 32.dp
                    })
                )
                Text(
                    text = "SlateDrive",
                    style = (when {
                        isCompact -> MaterialTheme.typography.titleMedium
                        isMedium -> MaterialTheme.typography.titleLarge
                        else -> MaterialTheme.typography.headlineSmall
                    }).copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = when {
                            isCompact -> 14.sp
                            isMedium -> 18.sp
                            else -> 23.sp
                        },
                        letterSpacing = 0.8.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            VehicleEmblem(
                brand = brand,
                customLogoUri = customLogoUri,
                emblemHeight = when {
                    isCompact -> 34.dp
                    isMedium -> 44.dp
                    else -> 64.dp
                }
            )
        }
    }
}

@Composable
fun DriverSidebarHeader(
    greetingPrefix: String,
    userName: String,
    subtitle: String,
    brand: VehicleBrand,
    customLogoUri: String = "",
    emblemScale: Float = 1.0f,
    emblemOffsetX: Float = 0.0f,
    emblemOffsetY: Float = 0.0f,
    emblemCropMode: com.samsara.slatedrive.data.model.EmblemCropMode = com.samsara.slatedrive.data.model.EmblemCropMode.FIT,
    emblemCropShape: com.samsara.slatedrive.data.model.EmblemCropShape = com.samsara.slatedrive.data.model.EmblemCropShape.ROUNDED,
    isMedium: Boolean = false,
    onEmblemClick: () -> Unit = {},
    onSubgreetingClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val displayName = userName.ifBlank { "User" }
    val annotatedGreeting = buildAnnotatedString {
        append("$greetingPrefix, ")
        withStyle(
            style = SpanStyle(
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        ) {
            append(displayName)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = if (isMedium) 6.dp else 10.dp, vertical = if (isMedium) 4.dp else 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .clickable(onClick = onEmblemClick)
                .semantics { contentDescription = "Vehicle emblem: ${brand.displayName}. Tap to customize." }
                .padding(vertical = if (isMedium) 4.dp else 8.dp),
            contentAlignment = Alignment.Center
        ) {
            VehicleEmblem(
                brand = brand,
                customLogoUri = customLogoUri,
                emblemHeight = if (isMedium) 68.dp else 96.dp,
                scale = emblemScale,
                offsetX = emblemOffsetX,
                offsetY = emblemOffsetY,
                cropMode = emblemCropMode,
                cropShape = emblemCropShape
            )
        }

        Spacer(modifier = Modifier.height(if (isMedium) 4.dp else 8.dp))

        Text(
            text = annotatedGreeting,
            style = (if (isMedium) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineSmall).copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (isMedium) 18.sp else 23.sp
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = if (isMedium) 11.sp else 13.sp
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onSubgreetingClick)
                .padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun GreetingBrandingHeader(
    greetingPrefix: String,
    userName: String,
    brand: VehicleBrand,
    customLogoUri: String = "",
    subtitle: String = "Drive safe • Ready when you are",
    isCompact: Boolean = androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp < 550,
    modifier: Modifier = Modifier
) {
    GreetingsCard(
        greetingPrefix = greetingPrefix,
        userName = userName,
        subtitle = subtitle,
        isCompact = isCompact,
        modifier = modifier
    )
}
