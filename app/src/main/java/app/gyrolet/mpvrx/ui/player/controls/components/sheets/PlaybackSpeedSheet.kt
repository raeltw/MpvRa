package app.gyrolet.mpvrx.ui.player.controls.components.sheets

import app.gyrolet.mpvrx.ui.icons.Icon
import app.gyrolet.mpvrx.ui.icons.Icons

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.gyrolet.mpvrx.R
import app.gyrolet.mpvrx.preferences.AudioPreferences
import app.gyrolet.mpvrx.preferences.preference.collectAsState
import app.gyrolet.mpvrx.presentation.components.PlayerSheet
import app.gyrolet.mpvrx.presentation.components.SliderItem
import app.gyrolet.mpvrx.ui.theme.spacing
import `is`.xyz.mpv.MPVLib
import me.zhanghai.compose.preference.ProvidePreferenceLocals
import app.gyrolet.mpvrx.ui.preferences.components.SwitchPreference
import org.koin.compose.koinInject
import app.gyrolet.mpvrx.presentation.components.RepeatingIconButton
import kotlin.math.pow
import kotlin.math.roundToInt
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip

@Composable
fun PlaybackSpeedSheet(
  speed: Float,
  speedPresets: List<Float>,
  onSpeedChange: (Float) -> Unit,
  onAddSpeedPreset: (Float) -> Unit,
  onRemoveSpeedPreset: (Float) -> Unit,
  onResetPresets: () -> Unit,
  onMakeDefault: (Float) -> Unit,
  onResetDefault: () -> Unit,
  onDismissRequest: () -> Unit,
  modifier: Modifier = Modifier,
) {
  PlayerSheet(
    onDismissRequest = onDismissRequest,
    customMaxWidth = 420.dp,
    surfaceColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
  ) {
    androidx.compose.runtime.CompositionLocalProvider(
      androidx.compose.material3.LocalContentColor provides MaterialTheme.colorScheme.onSurface,
    ) {
      Column(
        modifier
          .verticalScroll(rememberScrollState())
          //
          .padding(vertical = MaterialTheme.spacing.small),
        verticalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        // Speed Label and Value
        Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = MaterialTheme.spacing.medium),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Text(
            text = stringResource(R.string.player_sheets_speed_slider_label),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(Modifier.height(8.dp))
          Text(
            text = "${speed.toFixed(2)}x",
            style = MaterialTheme.typography.headlineMedium,
            //fontWeight = FontWeight.Bold,
          )
        }

        // Slider and +/- Buttons
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .padding(horizontal = MaterialTheme.spacing.medium),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        ) {
          RepeatingIconButton(
            onClick = { onSpeedChange((speed - 0.05f).coerceAtLeast(0.05f)) },
            modifier = Modifier.size(40.dp)
          ) {
            Icon(Icons.Default.Remove, null, modifier = Modifier.size(24.dp))
          }

          Slider(
            value = speed,
            onValueChange = {
              // Snap to nearest 0.05
              val snapped = (it * 20).roundToInt() / 20f
              onSpeedChange(snapped)
            },
            valueRange = 0.1f..4.0f,
            modifier = Modifier.weight(1f),
            track = { sliderState ->
              androidx.compose.material3.SliderDefaults.Track(
                sliderState = sliderState,
                modifier = Modifier.height(8.dp), // ← 改橫條粗細
              )
            },
            thumb = {
              Box(
                modifier = Modifier
                  .size(width = 4.dp, height = 24.dp) // ← 改中間直線的寬跟高
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.primary),
              )
            },
          )

          RepeatingIconButton(
            onClick = { onSpeedChange((speed + 0.05f).coerceAtMost(4.0f)) },
            modifier = Modifier.size(40.dp)
          ) {
            Icon(Icons.Default.Add, null, modifier = Modifier.size(24.dp))
          }
        }

        Text(
          text = "Quick Presets",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.padding(
            start = MaterialTheme.spacing.large,
            end = MaterialTheme.spacing.large,
            top = MaterialTheme.spacing.medium,
            bottom = 0.dp,
          ),
        )

        // Chips and Add/Remove Button
        Row(
          //modifier = Modifier.fillMaxWidth().padding(horizontal = MaterialTheme.spacing.medium),
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = MaterialTheme.spacing.medium)
            .offset(y = (-6).dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)
        ) {
          val defaultPresets = remember {
            listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f, 2.5f, 3.0f)
          }

          LazyRow(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(end = MaterialTheme.spacing.small),
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
          ) {
            items(speedPresets) { presetSpeed ->
              val isDefault = defaultPresets.any { kotlin.math.abs(it - presetSpeed) < 0.001f }

              FilterChip(
                selected = kotlin.math.abs(presetSpeed - speed) < 0.01f,
                onClick = { onSpeedChange(presetSpeed) },
                label = { Text("${presetSpeed.toFixed(2)}") },
                leadingIcon = null,
                colors = if (!isDefault) {
                  androidx.compose.material3.FilterChipDefaults.filterChipColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    labelColor = MaterialTheme.colorScheme.onTertiaryContainer
                  )
                } else {
                  androidx.compose.material3.FilterChipDefaults.filterChipColors()
                }
              )
            }
          }

          // Add / Remove Preset Buttons
          val buttonModifier = Modifier
            .height(32.dp)
            .width(110.dp)

          val isCurrentSpeedSaved = speedPresets.any { kotlin.math.abs(it - speed) < 0.001f }
          val isDefaultPreset = defaultPresets.any { kotlin.math.abs(it - speed) < 0.001f }

          if (isCurrentSpeedSaved) {
            if (!isDefaultPreset) {
              Button(
                onClick = { onRemoveSpeedPreset(speed) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                modifier = buttonModifier
              ) {
                Icon(Icons.Default.Remove, null, modifier = Modifier.size(16.dp).padding(end = 4.dp))
                Text("Remove")
              }
            }
          } else {
            Button(
              onClick = { onAddSpeedPreset(speed) },
              contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
              modifier = buttonModifier
            ) {
              Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp).padding(end = 4.dp))
              Text("Add")
            }
          }
        }

        ProvidePreferenceLocals {
          val audioPreferences = koinInject<AudioPreferences>()

          // Audio Pitch Correction
          val pitchCorrection by audioPreferences.audioPitchCorrection.collectAsState()

          SwitchPreference(
            value = pitchCorrection,
            onValueChange = { newValue ->
              audioPreferences.audioPitchCorrection.set(newValue)
              MPVLib.setPropertyBoolean("audio-pitch-correction", newValue)
            },
            title = {
              Text(
                text = stringResource(id = R.string.pref_audio_pitch_correction_title),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
              )
            },
            summary = {
              Text(
                text = stringResource(id = R.string.pref_audio_pitch_correction_summary),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            },
            switchModifier = Modifier.scale(0.8f)
          )
        }

        Row(
          modifier =
            Modifier
              .padding(horizontal = MaterialTheme.spacing.medium)
              .padding(top = MaterialTheme.spacing.small),
          horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.smaller),
        ) {
          Button(
            modifier = Modifier.weight(1f),
            onClick = { onMakeDefault(speed) },
          ) {
            Text(text = stringResource(id = R.string.player_sheets_speed_make_default))
          }
          Button(onClick = {
            onResetDefault()
            onResetPresets()
            onSpeedChange(1.0f)
          }) {
            Text(text = stringResource(id = R.string.generic_reset))
          }
        }
      }
    }
  }
}


fun Float.toFixed(precision: Int = 1): Float {
  val factor = 10.0f.pow(precision)
  return (this * factor).roundToInt() / factor
}




