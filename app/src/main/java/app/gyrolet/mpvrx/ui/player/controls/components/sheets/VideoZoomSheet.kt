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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.FilterChip
import app.gyrolet.mpvrx.preferences.AdvancedPreferences
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items

@Composable
fun VideoZoomSheet(
  videoZoom: Float,
  onSetVideoZoom: (Float) -> Unit,
  onResetVideoPan: () -> Unit,
  onDismissRequest: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val playerPreferences = koinInject<PlayerPreferences>()
  //261211 讀取user zoom & pan的設定
  val advancedPreferences = koinInject<AdvancedPreferences>()
  val mpvConfText by advancedPreferences.mpvConf.collectAsState()
  val presets = remember(mpvConfText) { parseVideoBoxPresets(mpvConfText) }
  //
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
        //261211
        presets = presets,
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

//261211
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ZoomVideoSheet(
  presets: List<VideoBoxPreset>,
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
        .padding(vertical = MaterialTheme.spacing.small),
    verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.smaller),
  ) {
    //261211 補上標題
    Text(
      text = "Zoom & Pan",
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.align(Alignment.CenterHorizontally),
    )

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
          modifier = Modifier.weight(1f).height(40.dp),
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
          modifier = Modifier.weight(1f).height(40.dp),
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
          modifier = Modifier.weight(1f).height(40.dp),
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


    // Quick Presets（目前先顯示無設定時的提示文字）
    Column(
      horizontalAlignment = Alignment.Start,
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = MaterialTheme.spacing.medium),
    ) {
      Text(
        text = "Quick Presets",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = MaterialTheme.spacing.smaller),
      )

      //261211
      if (presets.isEmpty()) {
        Text(
          text = "# vb1 = n:high, z:-0.02, x:0, y:0",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      } else {
        //FlowRow(
        //  horizontalArrangement = Arrangement.spacedBy(8.dp),
        //  verticalArrangement = Arrangement.spacedBy(8.dp),
        //) {
        //presets.forEach { preset ->
        //261211 小修 改成太長有卷軸
        LazyRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(presets) { preset ->            val isSelected =
              kotlin.math.abs(zoom - preset.zoom) < 0.001f &&
                kotlin.math.abs(panX - preset.panX) < 0.001f &&
                kotlin.math.abs(panY - preset.panY) < 0.001f
            FilterChip(
              selected = isSelected,
              onClick = {
                onZoomChange(preset.zoom)
                onPanXChange(preset.panX)
                onPanYChange(preset.panY)
              },
              label = { Text(preset.name) },
              leadingIcon = null,
            )
          }
        }
      }
    }

    // Load / Save 靠右對齊、統一白底黑字
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = MaterialTheme.spacing.medium),
      horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Button(
        onClick = {
          onZoomChange(defaultZoom)
          onPanXChange(defaultPanX)
          onPanYChange(defaultPanY)
        },
        colors = ButtonDefaults.buttonColors(
          containerColor = Color.White,
          contentColor = Color.Black,
        ),
      ) {
        Text("Load", style = MaterialTheme.typography.labelMedium)
      }

      Button(
        onClick = onSetAsDefault,
        colors = ButtonDefaults.buttonColors(
          containerColor = Color.White,
          contentColor = Color.Black,
        ),
      ) {
        Text("Save", style = MaterialTheme.typography.labelMedium)
      }
    }
  }
}

//261211
data class VideoBoxPreset(
  val name: String,
  val zoom: Float,
  val panX: Float,
  val panY: Float,
)

private val vbLineRegex = Regex("""^\s*#\s*vb[a-zA-Z0-9_-]*\s*=\s*(.+)$""", RegexOption.IGNORE_CASE)

fun parseVideoBoxPresets(mpvConf: String): List<VideoBoxPreset> {
  if (mpvConf.isBlank()) return emptyList()
  return mpvConf.lineSequence().mapNotNull { line ->
    val match = vbLineRegex.matchEntire(line) ?: return@mapNotNull null
    var name = "--"
    var zoom = 0f
    var panX = 0f
    var panY = 0f

    match.groupValues[1].split(",").forEach { token ->
      val parts = token.split(":", limit = 2)
      if (parts.size == 2) {
        val key = parts[0].trim().lowercase()
        val value = parts[1].trim()
        when (key) {
          "n" -> if (value.isNotEmpty()) name = value
          "z" -> zoom = value.toFloatOrNull() ?: 0f
          "x" -> panX = value.toFloatOrNull() ?: 0f
          "y" -> panY = value.toFloatOrNull() ?: 0f
        }
      }
    }

    VideoBoxPreset(name = name, zoom = zoom, panX = panX, panY = panY)
  }.toList()
}

