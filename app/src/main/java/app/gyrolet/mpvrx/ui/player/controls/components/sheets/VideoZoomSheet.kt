package app.gyrolet.mpvrx.ui.player.controls.components.sheets

import app.gyrolet.mpvrx.ui.icons.Icon
import app.gyrolet.mpvrx.ui.icons.Icons

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.gyrolet.mpvrx.R
import app.gyrolet.mpvrx.preferences.PlayerPreferences
import app.gyrolet.mpvrx.preferences.*
import app.gyrolet.mpvrx.preferences.preference.collectAsState
import app.gyrolet.mpvrx.presentation.components.PlayerSheet
import app.gyrolet.mpvrx.presentation.components.SliderItem
import app.gyrolet.mpvrx.ui.theme.spacing
import `is`.xyz.mpv.MPVLib
import org.koin.compose.koinInject
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Slider
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.foundation.layout.height


@Composable
fun VideoZoomSheet(
  videoZoom: Float,
  onSetVideoZoom: (Float) -> Unit,
  onResetVideoPan: () -> Unit,
  onDismissRequest: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val playerPreferences = koinInject<PlayerPreferences>()
  val defaultZoom by playerPreferences.defaultVideoZoom.collectAsState()
  val defaultPanX by playerPreferences.defaultVideoPanX.collectAsState()
  val defaultPanY by playerPreferences.defaultVideoPanY.collectAsState()
  val mediaKey = remember { MPVLib.getPropertyString("filename") ?: "" }
  var isLoaded by remember { androidx.compose.runtime.mutableStateOf(false) }

  val panAndZoomEnabled by playerPreferences.panAndZoomEnabled.collectAsState()
  var zoom by remember { mutableFloatStateOf(videoZoom) }
  var panX by remember { mutableFloatStateOf(0f) }
  var panY by remember { mutableFloatStateOf(0f) }

  val currentOnSetVideoZoom by rememberUpdatedState(onSetVideoZoom)

  LaunchedEffect(Unit) {
    val mpvZoom = MPVLib.getPropertyDouble("video-zoom")?.toFloat() ?: videoZoom
    zoom = mpvZoom
    val mpvPanX = MPVLib.getPropertyDouble("video-pan-x")?.toFloat() ?: 0f
    panX = mpvPanX
    val mpvPanY = MPVLib.getPropertyDouble("video-pan-y")?.toFloat() ?: 0f
    panY = mpvPanY

    isLoaded = true

  }


  LaunchedEffect(zoom) {
    currentOnSetVideoZoom(zoom)
    if (isLoaded && mediaKey.isNotBlank()) {
      playerPreferences.getVideoZoomPref(mediaKey).set(zoom)
    }
  }

  LaunchedEffect(panX) {
    if (isLoaded) {
      MPVLib.setPropertyDouble("video-pan-x", panX.toDouble())
      if (mediaKey.isNotBlank()) playerPreferences.getVideoPanXPref(mediaKey).set(panX)
    }
  }

  LaunchedEffect(panY) {
    if (isLoaded) {
      MPVLib.setPropertyDouble("video-pan-y", panY.toDouble())
      if (mediaKey.isNotBlank()) playerPreferences.getVideoPanYPref(mediaKey).set(panY)
    }
  }

  PlayerSheet(
    onDismissRequest = onDismissRequest,
    customMaxWidth = 420.dp, // 原本橫屏是 640.dp，改窄成約一半
    surfaceColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
  ) {
    androidx.compose.runtime.CompositionLocalProvider(
      androidx.compose.material3.LocalContentColor provides MaterialTheme.colorScheme.onSurface,
    ) {
      ZoomVideoSheet(
      zoom = zoom,
      panX = panX,
      panY = panY,
      defaultZoom = defaultZoom,
      defaultPanX = defaultPanX,
      defaultPanY = defaultPanY,
      panAndZoomEnabled = panAndZoomEnabled,
      onZoomChange = { newZoom -> zoom = newZoom },
      onPanXChange = { newPanX -> panX = newPanX },
      onPanYChange = { newPanY -> panY = newPanY },
      onSetAsDefault = {
        playerPreferences.defaultVideoZoom.set(zoom)
        playerPreferences.defaultVideoPanX.set(panX)
        playerPreferences.defaultVideoPanY.set(panY)
      },
      onReset = {
        zoom = v43_zoom
        panX = v43_pan_x
        panY = v43_pan_y
        onResetVideoPan()
      },
      onPanAndZoomToggle = { enabled ->
        playerPreferences.panAndZoomEnabled.set(enabled)
        if (!enabled) {
          panX = 0f
          panY = 0f
          onResetVideoPan()
        }
      },
      modifier = modifier,
      )
    }
  }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun ZoomVideoSheet(
  zoom: Float,
  panX: Float,
  panY: Float,
  defaultZoom: Float,
  defaultPanX: Float,
  defaultPanY: Float,
  panAndZoomEnabled: Boolean,
  onZoomChange: (Float) -> Unit,
  onPanXChange: (Float) -> Unit,
  onPanYChange: (Float) -> Unit,
  onSetAsDefault: () -> Unit,
  onReset: () -> Unit,
  onPanAndZoomToggle: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  //val isDefault = zoom == defaultZoom && panX == defaultPanX && panY == defaultPanY
  //val isZero = zoom == -0.02f && panX == 0f && panY == 0f

  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(vertical = MaterialTheme.spacing.medium),
    verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
  ) {
// Zoom slider with +/- buttons
    val haptic = LocalHapticFeedback.current
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = MaterialTheme.spacing.medium),
      verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(id = R.string.player_sheets_zoom_slider_label),
          style = MaterialTheme.typography.bodyMedium,
        )
        Text(
          text = "%.3fx".format(zoom),
          style = MaterialTheme.typography.bodyMedium,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        // 261206 bar/dot的間距
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Slider(
          value = zoom,
          onValueChange = onZoomChange,
          modifier = Modifier.weight(1f),
          valueRange = -1f..3f,
          track = { sliderState ->
            androidx.compose.material3.SliderDefaults.Track(
              sliderState = sliderState,
              modifier = Modifier.height(6.dp),
            )
          },
          thumb = {
            Box(
              modifier = Modifier
                .size(width = 4.dp, height = 18.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            )
          },
        )

        // 右側：-0.002x 與 +0.002x 並排
        Row(
          verticalAlignment = Alignment.CenterVertically,
          // 261206 dot/dot的間距
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Box(
            contentAlignment = Alignment.CenterEnd,
            modifier = Modifier
              // 261206 感應範圍
              .size(width = 18.dp, height = 32.dp)
              .clip(CircleShape)
              .clickable(enabled = zoom > -1f) {
                val newZoom = (zoom - 0.002f).coerceAtLeast(-1f)
                onZoomChange(newZoom)
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              },
          ) {
            Box(
              modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = if (zoom > -1f) 0.9f else 0.25f)),
            )
          }

          Box(
            contentAlignment = Alignment.CenterEnd,
            modifier = Modifier
              // 261206 感應範圍
              .size(width = 18.dp, height = 32.dp)
              .clip(CircleShape)
              .clickable(enabled = zoom < 3f) {
                val newZoom = (zoom + 0.002f).coerceAtMost(3f)
                onZoomChange(newZoom)
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              },
          ) {
            Box(
              modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = if (zoom < 3f) 0.9f else 0.25f)),
            )
          }
        }
      }
    }

    // Video Pan X slider
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = MaterialTheme.spacing.medium),
      verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Video Pan X",
          style = MaterialTheme.typography.bodyMedium,
        )
        Text(
          text = "%.3f".format(panX),
          style = MaterialTheme.typography.bodyMedium,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        // 261206 bar/dot的間距
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Slider(
          value = panX,
          onValueChange = onPanXChange,
          modifier = Modifier.weight(1f),
          valueRange = -0.5f..0.5f,
          track = { sliderState ->
            androidx.compose.material3.SliderDefaults.Track(
              sliderState = sliderState,
              modifier = Modifier.height(6.dp),
            )
          },
          thumb = {
            Box(
              modifier = Modifier
                .size(width = 4.dp, height = 18.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            )
          },
        )

        // 右側：-0.002 與 +0.002 並排
        Row(
          verticalAlignment = Alignment.CenterVertically,
          // 261206 dot/dot的間距
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Box(
            contentAlignment = Alignment.CenterEnd,
            modifier = Modifier
              // 261206 感應範圍
              .size(width = 18.dp, height = 32.dp)
              .clip(CircleShape)
              .clickable(enabled = panX > -0.5f) {
                val newPanX = (panX - 0.002f).coerceAtLeast(-0.5f)
                onPanXChange(newPanX)
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              },
          ) {
            Box(
              modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = if (panX > -0.5f) 0.9f else 0.25f)),
            )
          }

          Box(
            contentAlignment = Alignment.CenterEnd,
            modifier = Modifier
              // 261206 感應範圍
              .size(width = 18.dp, height = 32.dp)
              .clip(CircleShape)
              .clickable(enabled = panX < 0.5f) {
                val newPanX = (panX + 0.002f).coerceAtMost(0.5f)
                onPanXChange(newPanX)
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              },
          ) {
            Box(
              modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = if (panX < 0.5f) 0.9f else 0.25f)),
            )
          }
        }
      }
    }

    // Video Pan Y slider
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = MaterialTheme.spacing.medium),
      verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Video Pan Y",
          style = MaterialTheme.typography.bodyMedium,
        )
        Text(
          text = "%.3f".format(panY),
          style = MaterialTheme.typography.bodyMedium,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Slider(
          value = panY,
          onValueChange = onPanYChange,
          modifier = Modifier.weight(1f),
          valueRange = -0.5f..0.5f,
          track = { sliderState ->
            androidx.compose.material3.SliderDefaults.Track(
              sliderState = sliderState,
              modifier = Modifier.height(6.dp),
            )
          },
          thumb = {
            Box(
              modifier = Modifier
                .size(width = 4.dp, height = 18.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            )
          },
        )

        // 右側：-0.002 與 +0.002 並排
        Row(
          verticalAlignment = Alignment.CenterVertically,
          // 261206 dot/dot的間距
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Box(
            contentAlignment = Alignment.CenterEnd,
            modifier = Modifier
              // 261206 感應範圍
              .size(width = 18.dp, height = 32.dp)
              .clip(CircleShape)
              .clickable(enabled = panY > -0.5f) {
                val newPanY = (panY - 0.002f).coerceAtLeast(-0.5f)
                onPanYChange(newPanY)
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              },
          ) {
            Box(
              modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = if (panY > -0.5f) 0.9f else 0.25f)),
            )
          }

          Box(
            contentAlignment = Alignment.CenterEnd,
            modifier = Modifier
              // 261206 感應範圍
              .size(width = 18.dp, height = 32.dp)
              .clip(CircleShape)
              .clickable(enabled = panY < 0.5f) {
                val newPanY = (panY + 0.002f).coerceAtMost(0.5f)
                onPanYChange(newPanY)
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              },
          ) {
            Box(
              modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = if (panY < 0.5f) 0.9f else 0.25f)),
            )
          }
        }
      }
    }


    HorizontalDivider(
      modifier = Modifier.padding(horizontal = MaterialTheme.spacing.medium),
      color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
    )

    // Pan & Zoom toggle + action buttons
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(horizontal = MaterialTheme.spacing.medium),
      verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
    ) {
      /* Pan & Zoom toggle
      Row(
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Switch(
          checked = panAndZoomEnabled,
          onCheckedChange = onPanAndZoomToggle,
          modifier = Modifier.scale(0.8f),
          thumbContent = {
            Crossfade(
              targetState = panAndZoomEnabled,
              animationSpec = tween(durationMillis = 200),
              label = "SwitchIconAnimation"
            ) { isChecked ->
              if (isChecked) {
                Icon(
                  Icons.Filled.Check,
                  contentDescription = null,
                  modifier = Modifier.size(SwitchDefaults.IconSize),
                  tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
              } else {
                Icon(
                  Icons.Filled.Close,
                  contentDescription = null,
                  modifier = Modifier.size(SwitchDefaults.IconSize),
                  tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "Pan & Zoom",
          style = MaterialTheme.typography.bodyMedium,
          color = if (panAndZoomEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      */

      // Action buttons
// Action buttons
      Row(
        modifier = Modifier.fillMaxWidth(),
        // 261206 bar/dot的間距
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedButton(
          onClick = onSetAsDefault,
          modifier = Modifier.weight(1f),
        ) {
          Text("Save", style = MaterialTheme.typography.labelMedium)
        }

        OutlinedButton(
          onClick = {
            onZoomChange(defaultZoom)
            onPanXChange(defaultPanX)
            onPanYChange(defaultPanY)
          },
          modifier = Modifier.weight(1f),
        ) {
          Text("Load", style = MaterialTheme.typography.labelMedium)
        }

        Button(
          onClick = onReset,
          modifier = Modifier.weight(1f),
        ) {
          Text("4:3", style = MaterialTheme.typography.labelMedium)
        }

        Button(
          onClick = {
            onZoomChange(v169_zoom)
            onPanXChange(v169_pan_x)
            onPanYChange(v169_pan_y)
          },
          modifier = Modifier.weight(1f),
        ) {
          Text("16:9", style = MaterialTheme.typography.labelMedium)
        }
      }
    }
  }
}
