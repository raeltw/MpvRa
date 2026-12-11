package app.gyrolet.mpvrx.ui.player.controls.components.sheets

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.gyrolet.mpvrx.R
import app.gyrolet.mpvrx.presentation.components.PlayerSheet
import app.gyrolet.mpvrx.ui.player.Decoder

@Composable
fun DecodersSheet(
  selectedDecoder: Decoder,
  onSelect: (Decoder) -> Unit,
  onDismissRequest: () -> Unit,
) {
  PlayerSheet(
    onDismissRequest = onDismissRequest,
    customMaxWidth = 420.dp,
    surfaceColor = androidx.compose.material3.MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
  ) {
    androidx.compose.runtime.CompositionLocalProvider(
      androidx.compose.material3.LocalContentColor provides androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
    ) {
      LazyColumn {
        items(Decoder.entries.minusElement(Decoder.Auto)) { decoder ->
          AudioTrackRow(
            title = stringResource(R.string.player_sheets_decoder_formatted, decoder.title, decoder.value),
            isSelected = selectedDecoder == decoder,
            onClick = { onSelect(decoder) },
          )
        }
      }
    }
  }
}

