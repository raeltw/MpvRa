package app.gyrolet.mpvrx.presentation.components

import androidx.annotation.IntRange
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderColors
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.tooling.preview.Preview
import app.gyrolet.mpvrx.ui.theme.spacing
import kotlin.math.max
import kotlin.math.min
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

@Composable
fun TintedSliderItem(
  label: String,
  value: Int,
  valueText: String,
  onChange: (Int) -> Unit,
  max: Int,
  tint: Color,
  modifier: Modifier = Modifier,
  min: Int = 0,
  icon: @Composable () -> Unit = {},
) {
  val haptic = LocalHapticFeedback.current

  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .padding(
          horizontal = MaterialTheme.spacing.medium,
          vertical = MaterialTheme.spacing.smaller,
        ),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large),
  ) {
    icon()
    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = label,
          style = MaterialTheme.typography.bodyMedium,
        )
        Text(
          text = valueText,
          style = MaterialTheme.typography.bodyMedium,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(-2.dp),
      ) {
// 左側：點靠內側緊貼紅線 (-1)
        Box(
          contentAlignment = Alignment.CenterStart,
          modifier = Modifier
            .size(width =12.dp, height = 28.dp)
            .clip(CircleShape)
            .clickable(enabled = value > min) {
              onChange((value - 1).coerceAtLeast(min))
              haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            },
        ) {
          Box(
            modifier = Modifier
              .size(5.dp)
              .clip(CircleShape)
              .background(Color.White.copy(alpha = if (value > min) 0.9f else 0.25f)),
          )
        }

        TintedSlider(
          value = value.toFloat(),
          onValueChange = {
            val newValue = it.toInt()
            if (newValue != value) {
              onChange(newValue)
              haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
          },
          modifier = Modifier.weight(1f),
          valueRange = min.toFloat()..max.toFloat(),
          steps = (max - min - 1).coerceAtLeast(0),
          tint = tint,
        )

// 右側：點靠內側緊貼紅線 (+1)
        Box(
          contentAlignment = Alignment.CenterEnd,
          modifier = Modifier
            .size(width =12.dp, height = 28.dp)
            .clip(CircleShape)
            .clickable(enabled = value < max) {
              onChange((value + 1).coerceAtMost(max))
              haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            },
        ) {
          Box(
            modifier = Modifier
              .size(5.dp)
              .clip(CircleShape)
              .background(Color.White.copy(alpha = if (value < max) 0.9f else 0.25f)),
          )
        }
      }
    }
  }
}

@Composable
fun TintedSlider(
  value: Float,
  onValueChange: (Float) -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
  @IntRange steps: Int = 0,
  onValueChangeFinished: (() -> Unit)? = null,
  tint: Color = MaterialTheme.colorScheme.primaryContainer,
  interactionSource: MutableInteractionSource = MutableInteractionSource(),
) {
  Slider(
    value = value,
    onValueChange = onValueChange,
    modifier = modifier,
    enabled = enabled,
    valueRange = valueRange,
    steps = steps,
    onValueChangeFinished = onValueChangeFinished,
    colors = generateSliderColors(tint),
    interactionSource = interactionSource,
  )
}

@Preview
@Composable
private fun PreviewTintedSliderRed() {
  TintedSlider(
    0.5f,
    {},
    tint = Color.Red,
  )
}

@Preview
@Composable
private fun PreviewTintedSliderItemRed() {
  TintedSliderItem(
    "slideritem red",
    1,
    "1",
    {},
    20,
    tint = Color.Red,
  )
}

fun generateSliderColors(baseColor: Color): SliderColors {
  // Utility function to darken a color
  fun darken(
    color: Color,
    factor: Float,
  ): Color {
    val red = max((color.red * factor), 0f)
    val green = max((color.green * factor), 0f)
    val blue = max((color.blue * factor), 0f)
    return Color(red, green, blue, color.alpha)
  }

  // Utility function to lighten a color
  fun lighten(
    color: Color,
    factor: Float,
  ): Color {
    val red = min((color.red + (1 - color.red) * factor), 255f)
    val green = min((color.green + (1 - color.green) * factor), 255f)
    val blue = min((color.blue + (1 - color.blue) * factor), 255f)
    return Color(red, green, blue, color.alpha)
  }

  return SliderColors(
    thumbColor = baseColor,
    activeTrackColor = lighten(baseColor, 0.2f),
    activeTickColor = lighten(baseColor, 0.4f),
    inactiveTrackColor = darken(baseColor, 0.2f),
    inactiveTickColor = darken(baseColor, 0.4f),
    disabledThumbColor = baseColor.copy(alpha = 0.5f),
    disabledActiveTrackColor = lighten(baseColor, 0.2f).copy(alpha = 0.5f),
    disabledActiveTickColor = lighten(baseColor, 0.4f).copy(alpha = 0.5f),
    disabledInactiveTrackColor = darken(baseColor, 0.2f).copy(alpha = 0.5f),
    disabledInactiveTickColor = darken(baseColor, 0.4f).copy(alpha = 0.5f),
  )
}

