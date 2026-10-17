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
    isCompact: Boolean = androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp < 550,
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
                    horizontal = if (isCompact) 8.dp else 12.dp,
                    vertical = if (isCompact) 2.dp else 8.dp
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                val displayName = userName.ifBlank { "Driver" }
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
                    style = (if (isCompact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.headlineMedium).copy(
                        fontWeight = if (isCompact) FontWeight.Bold else FontWeight.ExtraBold,
                        fontSize = if (isCompact) 15.sp else 30.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(if (isCompact) 1.dp else 3.dp))
                Text(
                    text = subtitle,
                    style = (if (isCompact) MaterialTheme.typography.bodySmall else MaterialTheme.typography.titleSmall).copy(
                        fontWeight = FontWeight.Normal,
                        fontSize = if (isCompact) 11.sp else 16.sp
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
    isCompact: Boolean = androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp < 550,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onSettingsClick)
            .semantics { contentDescription = "Vehicle Emblem: ${brand.displayName}, tap to open vehicle preferences" }
            .padding(
                horizontal = if (isCompact) 6.dp else 12.dp,
                vertical = if (isCompact) 4.dp else 8.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        if (brand == VehicleBrand.NONE) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (isCompact) 6.dp else 10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.DirectionsCar,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(if (isCompact) 18.dp else 34.dp)
                )
                Text(
                    text = "SlateDrive",
                    style = (if (isCompact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.headlineSmall)
                        .copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = if (isCompact) 14.sp else 24.sp,
                            letterSpacing = 1.sp
                        ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            VehicleEmblem(
                brand = brand,
                customLogoUri = customLogoUri,
                emblemHeight = if (isCompact) 36.dp else 72.dp
            )
        }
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
