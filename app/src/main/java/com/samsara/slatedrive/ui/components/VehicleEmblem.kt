package com.samsara.slatedrive.ui.components

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samsara.slatedrive.data.model.EmblemCropMode
import com.samsara.slatedrive.data.model.EmblemCropShape
import com.samsara.slatedrive.data.model.VehicleBrand

@Composable
fun VehicleEmblem(
    brand: VehicleBrand,
    customLogoUri: String = "",
    emblemHeight: Dp = 52.dp,
    scale: Float = 1.0f,
    offsetX: Float = 0.0f,
    offsetY: Float = 0.0f,
    cropMode: EmblemCropMode = EmblemCropMode.FIT,
    cropShape: EmblemCropShape = EmblemCropShape.ROUNDED,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val shape = when (cropShape) {
        EmblemCropShape.NONE -> RectangleShape
        EmblemCropShape.ROUNDED -> RoundedCornerShape(14.dp)
        EmblemCropShape.CIRCLE -> CircleShape
    }
    val contentScale = if (cropMode == EmblemCropMode.FILL) ContentScale.Crop else ContentScale.Fit

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        when (brand) {
            VehicleBrand.NONE -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.DirectionsCar,
                        contentDescription = "SlateDrive Placeholder",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size((emblemHeight * 0.55f).coerceAtLeast(20.dp))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "SlateDrive",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = (emblemHeight.value * 0.34f).coerceIn(14f, 26f).sp,
                            letterSpacing = 0.8.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            VehicleBrand.CUSTOM -> {
                if (customLogoUri.isNotBlank()) {
                    val customBitmap = remember(customLogoUri) {
                        try {
                            if (customLogoUri.startsWith("/") || customLogoUri.startsWith("file://")) {
                                val path = customLogoUri.removePrefix("file://")
                                BitmapFactory.decodeFile(path)
                            } else {
                                val uri = Uri.parse(customLogoUri)
                                context.contentResolver.openInputStream(uri)?.use { stream ->
                                    BitmapFactory.decodeStream(stream)
                                }
                            }
                        } catch (e: Exception) {
                            null
                        }
                    }
                    if (customBitmap != null) {
                        val safeScale = scale.coerceIn(0.4f, 2.5f)
                        val safeX = offsetX.coerceIn(-1.0f, 1.0f)
                        val safeY = offsetY.coerceIn(-1.0f, 1.0f)
                        val frameModifier = if (cropShape == EmblemCropShape.CIRCLE) {
                            Modifier.size(emblemHeight)
                        } else {
                            Modifier
                                .height(emblemHeight)
                                .width(emblemHeight * 2.2f)
                        }
                        Box(
                            modifier = frameModifier.clip(shape),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                bitmap = customBitmap.asImageBitmap(),
                                contentDescription = "Custom Vehicle Emblem",
                                contentScale = contentScale,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        scaleX = safeScale
                                        scaleY = safeScale
                                        translationX = safeX * size.width * 0.45f
                                        translationY = safeY * size.height * 0.45f
                                    }
                            )
                        }
                    } else {
                        Icon(
                            imageVector = Icons.Default.DirectionsCar,
                            contentDescription = "Custom Vehicle Logo",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.height((emblemHeight * 0.7f).coerceAtLeast(24.dp))
                        )
                    }
                } else {
                    Icon(
                        imageVector = Icons.Default.DirectionsCar,
                        contentDescription = "Vehicle Logo",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.height((emblemHeight * 0.7f).coerceAtLeast(24.dp))
                    )
                }
            }
        }
    }
}
