package app.gyrolet.mpvrx.ui.player.controls.components.sheets

import app.gyrolet.mpvrx.ui.icons.Icon
import app.gyrolet.mpvrx.ui.icons.Icons

import android.text.format.DateUtils
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import app.gyrolet.mpvrx.R
import app.gyrolet.mpvrx.domain.anime4k.Anime4KManager
import app.gyrolet.mpvrx.preferences.AdvancedPreferences
import app.gyrolet.mpvrx.preferences.DecoderPreferences
import app.gyrolet.mpvrx.preferences.PlayerPreferences
import app.gyrolet.mpvrx.preferences.preference.collectAsState
import app.gyrolet.mpvrx.presentation.components.PlayerSheet
import app.gyrolet.mpvrx.ui.player.applyAnime4KShaderChain
import app.gyrolet.mpvrx.ui.player.applyAnime4KStabilityOptions
import app.gyrolet.mpvrx.ui.player.clearAnime4KShaders
import app.gyrolet.mpvrx.ui.player.selectRuntimeStableAnime4K
import app.gyrolet.mpvrx.ui.theme.AppMotion
import app.gyrolet.mpvrx.ui.theme.AppShapeScale
import app.gyrolet.mpvrx.ui.theme.spacing
import `is`.xyz.mpv.MPVLib
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.sp
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun MoreSheet(
  remainingTime: Int,
  onStartTimer: (Int) -> Unit,
  onDismissRequest: () -> Unit,
  onEnterFiltersPanel: () -> Unit,
  onEnterLuaScriptsPanel: () -> Unit,
  onAnime4KChanged: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val advancedPreferences = koinInject<AdvancedPreferences>()
  val decoderPreferences = koinInject<DecoderPreferences>()
  val anime4kManager = koinInject<Anime4KManager>()
  koinInject<PlayerPreferences>()
  val statisticsPage by advancedPreferences.enabledStatisticsPage.collectAsState()
  val enableLuaScripts by advancedPreferences.enableLuaScripts.collectAsState()
  val selectedLuaScripts by advancedPreferences.selectedLuaScripts.collectAsState()
  val mpvConfStorageLocation by advancedPreferences.mpvConfStorageUri.collectAsState()

  val enableAnime4K by decoderPreferences.enableAnime4K.collectAsState()
  val anime4kMode by decoderPreferences.anime4kMode.collectAsState()
  val anime4kDarken by decoderPreferences.anime4kDarken.collectAsState()
  val anime4kThin by decoderPreferences.anime4kThin.collectAsState()
  val anime4kDeblur by decoderPreferences.anime4kDeblur.collectAsState()
  val gpuNext by decoderPreferences.gpuNext.collectAsState()
  val useVulkan by decoderPreferences.useVulkan.collectAsState()
  // Observe video dimensions reactively — avoids raw JNI calls on every recomposition
  val videoWidth by MPVLib.propInt["video-params/w"].collectAsState()
  val videoHeight by MPVLib.propInt["video-params/h"].collectAsState()
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  PlayerSheet(
    onDismissRequest = onDismissRequest,
    customMaxWidth = 420.dp,
    modifier = modifier,
    surfaceColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
  ) {
    androidx.compose.runtime.CompositionLocalProvider(
      androidx.compose.material3.LocalContentColor provides MaterialTheme.colorScheme.onSurface,
    ) {
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .padding(MaterialTheme.spacing.medium)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.smaller),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(id = R.string.player_sheets_more_title),
            style = MaterialTheme.typography.headlineMedium,
          )
          Row(
            verticalAlignment = Alignment.CenterVertically,
          ) {
            // 261205
            // 搬到 icon
            /* var isSleepTimerDialogShown by remember { mutableStateOf(false) }
          TextButton(onClick = { isSleepTimerDialogShown = true }) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall),
            ) {
              Icon(imageVector = Icons.Outlined.Timer, contentDescription = null)
              Text(
                text =
                  if (remainingTime == 0) {
                    stringResource(R.string.timer_title)
                  } else {
                    stringResource(
                      R.string.timer_remaining,
                      DateUtils.formatElapsedTime(remainingTime.toLong()),
                    )
                  },
              )
              if (isSleepTimerDialogShown) {
                TimePickerDialog(
                  remainingTime = remainingTime,
                  onDismissRequest = { isSleepTimerDialogShown = false },
                  onTimeSelect = onStartTimer,
                )
              }
            }
          } */
            TextButton(onClick = onEnterFiltersPanel) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall),
              ) {
                Icon(imageVector = Icons.Default.Tune, contentDescription = null)
                Text(text = stringResource(id = R.string.player_sheets_filters_title))
              }
            }
            TextButton(
              onClick = onEnterLuaScriptsPanel,
              enabled = mpvConfStorageLocation.isNotBlank(),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall),
              ) {
                Icon(
                  imageVector = Icons.Default.Code,
                  contentDescription = null,
                  tint =
                    if (enableLuaScripts && selectedLuaScripts.isNotEmpty()) {
                      MaterialTheme.colorScheme.primary
                    } else {
                      LocalContentColor.current
                    },
                )
                Text(
                  text =
                    if (selectedLuaScripts.isEmpty()) {
                      "Scripts"
                    } else {
                      "Scripts (${selectedLuaScripts.size})"
                    },
                  color =
                    if (enableLuaScripts && selectedLuaScripts.isNotEmpty()) {
                      MaterialTheme.colorScheme.primary
                    } else {
                      LocalContentColor.current
                    },
                )
              }
            }
          }
        }
        Text(
          text = stringResource(R.string.player_sheets_stats_page_title),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.primary,
        )
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.smaller),
        ) {
          items(7) { page ->
            FilterChip(
              label = {
                Text(
                  stringResource(
                    if (page ==
                      0
                    ) {
                      R.string.player_sheets_tracks_off
                    } else {
                      R.string.player_sheets_stats_page_chip
                    },
                    page,
                  ),
                )
              },
              onClick = {
                when (page) {
                  0 -> {
                    if (statisticsPage in 1..5) MPVLib.command("script-binding", "stats/display-stats-toggle")
                  }

                  6 -> {
                    if (statisticsPage in 1..5) MPVLib.command("script-binding", "stats/display-stats-toggle")
                  }

                  else -> {
                    if (statisticsPage == 0 || statisticsPage == 6) MPVLib.command(
                      "script-binding",
                      "stats/display-stats-toggle",
                    )
                    MPVLib.command("script-binding", "stats/display-page-$page")
                  }
                }
                advancedPreferences.enabledStatisticsPage.set(page)
              },
              selected = statisticsPage == page,
              leadingIcon = null,
            )
          }
        }

        // Shaders Controls
        if (enableAnime4K && (!gpuNext || useVulkan)) {
          val isHighRes = (videoWidth ?: 0) >= 3840 || (videoHeight ?: 0) >= 2160

          // Presets (Mode) - Now on Top
          Text(
            text = stringResource(R.string.anime4k_mode_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
          )

          if (isHighRes) {
            Text(
              text = "Not available for 4K/8K video",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.error,
              modifier = Modifier.padding(bottom = 4.dp),
            )
          }

          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.smaller),
          ) {
            items(Anime4KManager.Mode.entries) { mode ->
              FilterChip(
                label = { Text(stringResource(mode.titleRes)) },
                selected = anime4kMode == mode.name,
                enabled = !isHighRes || mode == Anime4KManager.Mode.OFF,
                leadingIcon = null,
                onClick = {
                  decoderPreferences.anime4kMode.set(mode.name)

                  // Apply shaders immediately (runtime change)
                  scope.launch(Dispatchers.Default) {
                    applyAnime4KRuntimeSelection(
                      anime4kManager = anime4kManager,
                      mode = mode.name,
                      quality = decoderPreferences.anime4kQuality.get(),
                      darken = anime4kDarken,
                      thin = anime4kThin,
                      deblur = anime4kDeblur,
                      onAnime4KChanged = onAnime4KChanged,
                    )
                  }
                },
              )
            }
          }

        }
      }
    }
  }
}

private val sleepTimerPresets = listOf(10, 20, 30, 45, 60, 90)

private suspend fun applyAnime4KRuntimeSelection(
  anime4kManager: Anime4KManager,
  mode: String,
  quality: Anime4KManager.Quality,
  darken: Boolean,
  thin: Boolean,
  deblur: Boolean,
  onAnime4KChanged: () -> Unit,
) {
  runCatching {
    val modeEnum = runCatching { Anime4KManager.Mode.valueOf(mode) }
      .getOrDefault(Anime4KManager.Mode.OFF)

    if (modeEnum == Anime4KManager.Mode.OFF) {
      clearAnime4KShaders()
      onAnime4KChanged()
      return
    }

    val selection = selectRuntimeStableAnime4K(modeEnum, quality)
    if (selection.mode == Anime4KManager.Mode.OFF) {
      clearAnime4KShaders()
      onAnime4KChanged()
      return
    }

    anime4kManager.setPostFilters(darken = darken, thin = thin, deblur = deblur)
    if (applyAnime4KShaderChain(anime4kManager, selection.mode, selection.quality)) {
      val useVulkan = (MPVLib.getPropertyString("gpu-api") ?: "") == "vulkan"
      applyAnime4KStabilityOptions(useVulkan = useVulkan)
      onAnime4KChanged()
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TimePickerDialog(
  onDismissRequest: () -> Unit,
  onTimeSelect: (Int) -> Unit,
  modifier: Modifier = Modifier,
  remainingTime: Int = 0,
) {
  var minutesText by remember { mutableStateOf(if (remainingTime / 60 > 0) (remainingTime / 60).toString() else "") }
  var secondsText by remember { mutableStateOf(if (remainingTime % 60 > 0) (remainingTime % 60).toString() else "") }
  var isMinutesFocused by remember { mutableStateOf(false) }
  var isSecondsFocused by remember { mutableStateOf(false) }

  PlayerSheet(
    onDismissRequest = onDismissRequest,
    customMaxWidth = 420.dp,
    surfaceColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
  ) {
    androidx.compose.runtime.CompositionLocalProvider(
      androidx.compose.material3.LocalContentColor provides MaterialTheme.colorScheme.onSurface,
    ) {
      Column(
        modifier = modifier
          .verticalScroll(rememberScrollState())
          .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
// Header
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = stringResource(R.string.timer_title), // "Sleep Timer"
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(Modifier.height(8.dp))
          Text(
            text = if (remainingTime > 0) {
              DateUtils.formatElapsedTime(remainingTime.toLong())
            } else {
              stringResource(R.string.timer_picker_enter_timer)
            },
            style = MaterialTheme.typography.headlineMedium,
            color = if (remainingTime > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
          )
        }

// Custom Minutes : Seconds Input
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier
                .padding(2.dp)
                .width(88.dp)
                .height(58.dp)
                .background(
                  color = if (isMinutesFocused) Color.Black.copy(alpha = 0.5f) else Color.Transparent,
                  shape = RoundedCornerShape(8.dp),
                )
                .border(
                  width = if (isMinutesFocused) 3.dp else 2.dp,
                  color = MaterialTheme.colorScheme.outline,
                  shape = RoundedCornerShape(8.dp),
                ),
            ) {
              BasicTextField(
                value = minutesText,
                onValueChange = { input ->
                  if (input.all { it.isDigit() } && input.length <= 3) {
                    minutesText = input
                  }
                },
                singleLine = true,
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                  keyboardType = androidx.compose.ui.text.input.KeyboardType.Number,
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                textStyle = MaterialTheme.typography.headlineLarge.copy(
                  fontSize = 36.sp,
                  //fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                  textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                ),
                modifier = Modifier
                  .fillMaxWidth()
                  .onFocusChanged { isMinutesFocused = it.isFocused },
              )
            }
            Spacer(Modifier.height(4.dp))
            Text(
              text = "Minutes",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          Text(
            text = ":",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 28.dp),
          )

          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier
                .padding(2.dp)
                .width(88.dp)
                .height(58.dp)
                .background(
                  color = if (isSecondsFocused) Color.Black.copy(alpha = 0.5f) else Color.Transparent,
                  shape = RoundedCornerShape(8.dp),
                )
                .border(
                  width = if (isSecondsFocused) 3.dp else 2.dp,
                  color = MaterialTheme.colorScheme.outline,
                  shape = RoundedCornerShape(8.dp),
                ),
            ) {
              BasicTextField(
                value = secondsText,
                onValueChange = { input ->
                  if (input.all { it.isDigit() } && input.length <= 3) {
                    secondsText = input
                  }
                },
                singleLine = true,
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                  keyboardType = androidx.compose.ui.text.input.KeyboardType.Number,
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                textStyle = MaterialTheme.typography.headlineLarge.copy(
                  fontSize = 36.sp,
                  //fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                  textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                ),
                modifier = Modifier
                  .fillMaxWidth()
                  .onFocusChanged { isSecondsFocused = it.isFocused },
              )
            }
            Spacer(Modifier.height(4.dp))
            Text(
              text = "Seconds",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        // Quick Presets
        Column(
          horizontalAlignment = Alignment.Start,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            "Quick Presets",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = MaterialTheme.spacing.smaller),
          )
          //FlowRow(
          //  horizontalArrangement = Arrangement.spacedBy(8.dp),
          //  verticalArrangement = Arrangement.spacedBy(8.dp),
          //) {
          //  sleepTimerPresets.forEach { minutes ->
          //261211 改成卷軸式
          LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(sleepTimerPresets) { minutes ->

              FilterChip(
                selected = false,
                onClick = {
                  onTimeSelect(minutes * 60)
                  onDismissRequest()
                },
                label = { Text("${minutes}m") },
                leadingIcon = null,
              )
            }
          }
        }

// Actions
        Row(
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth(),
        ) {
          TextButton(
            onClick = {
              //261206 reset 不管計時器有沒有在跑 只管方框清空
              //onTimeSelect(0)
              minutesText = ""
              secondsText = ""
            },
          ) {
            Text(stringResource(id = R.string.generic_reset))
          }
          Spacer(Modifier.weight(1f))
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            TextButton(onClick = onDismissRequest) {
              Text(stringResource(id = R.string.generic_cancel))
            }
            Button(
              onClick = {
                val mins = minutesText.toIntOrNull() ?: 0
                val secs = secondsText.toIntOrNull() ?: 0
                val totalSeconds = mins * 60 + secs
                onTimeSelect(totalSeconds)
                minutesText = if (totalSeconds / 60 > 0) (totalSeconds / 60).toString() else ""
                secondsText = if (totalSeconds % 60 > 0) (totalSeconds % 60).toString() else ""
                //261206 ok 關閉視窗
                onDismissRequest()
              },
            ) {
              Text(stringResource(id = R.string.generic_ok))
            }
          }
        }
      }
    }
  }
}

@Composable
fun SectionHeaderWithInfo(
  title: String,
  onInfoClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.Start,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.primary,
    )
    Spacer(modifier = Modifier.width(8.dp))
    IconButton(onClick = onInfoClick, modifier = Modifier.size(24.dp)) {
      Icon(
        imageVector = Icons.Outlined.Info,
        contentDescription = "Info",
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(16.dp),
      )
    }
  }
}
