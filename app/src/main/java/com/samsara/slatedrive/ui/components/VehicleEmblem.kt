package com.samsara.slatedrive.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.samsara.slatedrive.R
import com.samsara.slatedrive.data.model.VehicleBrand

@Composable
private fun rememberResourcePainter(resId: Int): Painter {
    val context = LocalContext.current
    return remember(resId) {
        try {
            val drawable = ContextCompat.getDrawable(context, resId)
            when (drawable) {
                is BitmapDrawable -> BitmapPainter(drawable.bitmap.asImageBitmap())
                null -> ColorPainter(Color.Transparent)
                else -> {
                    val width = if (drawable.intrinsicWidth > 0) drawable.intrinsicWidth else 108
                    val height = if (drawable.intrinsicHeight > 0) drawable.intrinsicHeight else 108
                    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                    val canvas = Canvas(bitmap)
                    drawable.setBounds(0, 0, canvas.width, canvas.height)
                    drawable.draw(canvas)
                    BitmapPainter(bitmap.asImageBitmap())
                }
            }
        } catch (e: Exception) {
            ColorPainter(Color.Transparent)
        }
    }
}

@Composable
fun VehicleEmblem(
    brand: VehicleBrand,
    customLogoUri: String = "",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Box(
        modifier = modifier
            .width(130.dp)
            .height(52.dp),
        contentAlignment = Alignment.CenterEnd
    ) {
        when (brand) {
            VehicleBrand.NONE -> {
                // No logo displayed
            }
            VehicleBrand.DEFAULT -> {
                Image(
                    painter = rememberResourcePainter(R.mipmap.ic_launcher),
                    contentDescription = "SlateDrive App Icon",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .height(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            }
            VehicleBrand.MAZDA -> {
                Image(
                    painter = painterResource(id = R.drawable.emblem_mazda),
                    contentDescription = "Mazda Emblem",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.height(48.dp)
                )
            }
            VehicleBrand.BMW -> {
                Image(
                    painter = painterResource(id = R.drawable.emblem_bmw),
                    contentDescription = "BMW Emblem",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.height(48.dp)
                )
            }
            VehicleBrand.MERCEDES -> {
                Image(
                    painter = painterResource(id = R.drawable.emblem_mercedes),
                    contentDescription = "Mercedes-Benz Emblem",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.height(48.dp)
                )
            }
            VehicleBrand.FORD -> {
                Image(
                    painter = painterResource(id = R.drawable.emblem_ford),
                    contentDescription = "Ford Emblem",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.height(46.dp)
                )
            }
            VehicleBrand.NISSAN -> {
                Image(
                    painter = painterResource(id = R.drawable.emblem_nissan),
                    contentDescription = "Nissan Emblem",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.height(48.dp)
                )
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
                        Image(
                            bitmap = customBitmap.asImageBitmap(),
                            contentDescription = "Custom Vehicle Emblem",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.DirectionsCar,
                            contentDescription = "Custom Vehicle Logo",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.height(36.dp)
                        )
                    }
                } else {
                    Icon(
                        imageVector = Icons.Default.DirectionsCar,
                        contentDescription = "Vehicle Logo",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.height(36.dp)
                    )
                }
            }
        }
    }
}
