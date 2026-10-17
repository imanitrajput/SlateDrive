package com.samsara.slatedrive.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Strict Material Design 3 Slider Component.
 * Implements the official MD3 specification:
 * - 16dp rounded capsule track height
 * - Standard MD3 active/inactive track styling
 * - Standard MD3 thumb (pill/handle) with state layer support
 * - 44dp minimum touch target
 */
val SLATE_SLIDER_TRACK_HEIGHT: Dp = 14.dp
val SLATE_SLIDER_CONTAINER_HEIGHT: Dp = 32.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SlateSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    onValueChangeFinished: (() -> Unit)? = null,
    showThumb: Boolean = true,
    trackHeight: Dp = SLATE_SLIDER_TRACK_HEIGHT,
    containerHeight: Dp = SLATE_SLIDER_CONTAINER_HEIGHT,
    colors: SliderColors = SliderDefaults.colors(
        thumbColor = MaterialTheme.colorScheme.primary,
        activeTrackColor = MaterialTheme.colorScheme.primary,
        inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        disabledThumbColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
        disabledActiveTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
        disabledInactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest
    )
) {
    val interactionSource = remember { MutableInteractionSource() }

    Slider(
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        valueRange = valueRange,
        onValueChangeFinished = onValueChangeFinished,
        colors = colors,
        interactionSource = interactionSource,
        modifier = modifier
            .fillMaxWidth()
            .height(containerHeight),
        thumb = { sliderState ->
            if (showThumb) {
                SliderDefaults.Thumb(
                    interactionSource = interactionSource,
                    colors = colors,
                    enabled = enabled
                )
            }
        },
        track = { sliderState ->
            SliderDefaults.Track(
                sliderState = sliderState,
                colors = colors,
                enabled = enabled,
                modifier = Modifier.height(trackHeight)
            )
        }
    )
}
