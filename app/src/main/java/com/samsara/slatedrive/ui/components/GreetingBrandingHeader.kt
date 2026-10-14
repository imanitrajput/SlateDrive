package com.samsara.slatedrive.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samsara.slatedrive.data.model.VehicleBrand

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
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = if (isCompact) 12.dp else 24.dp,
                vertical = if (isCompact) 2.dp else 6.dp
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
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
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = if (isCompact) 22.sp else 30.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(if (isCompact) 2.dp else 4.dp))
            Text(
                text = subtitle,
                style = if (isCompact) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Vehicle Emblem on right
        VehicleEmblem(
            brand = brand,
            customLogoUri = customLogoUri
        )
    }
}
