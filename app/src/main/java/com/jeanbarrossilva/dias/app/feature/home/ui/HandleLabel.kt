/*
 * Copyright © 2026 Jean Silva
 *
 * Dias is free software: you can redistribute it and/or modify it under the
 * terms of the GNU General Public License as published by the Free Software
 * Foundation, either version 2 of the License, or (at your option) any later
 * version.
 *
 * Dias is distributed in the hope that it will be useful, but WITHOUT ANY
 * WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR
 * A PARTICULAR PURPOSE. See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License along with
 * Dias. If not, see https://www.gnu.org/licenses.
 */

package com.jeanbarrossilva.dias.app.feature.home.ui

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.PointerEventTimeoutCancellationException
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jeanbarrossilva.dias.app.ui.theme.DiasTheme
import com.jeanbarrossilva.dias.launcher.Handle
import kotlinx.coroutines.launch

@Composable
internal fun HandleLabel(
  handle: Handle,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val coroutineScope = rememberCoroutineScope()
  val interactionSource = remember(::MutableInteractionSource)

  BoxWithConstraints(modifier) {
    Layout({
      Box(
        Modifier
          .size(maxWidth, maxHeight * 2)
          .clip(RoundedCornerShape(8.dp))
          .indication(interactionSource, LocalIndication.current)
          .padding(DiasTheme.Spacing.m)
      )
    }) { measurables, constraints ->
      layout(width = 0, height = 0) {
        measurables
          .single()
          .measure(constraints)
          .place(-42, -12)
      }
    }

    Text(
      handle.label,
      Modifier.pointerInput(Unit) {
        awaitEachGesture {
          val press = PressInteraction.Press(awaitFirstDown().position)
          coroutineScope.launch { interactionSource.emit(press) }
          try {
            val up = withTimeout(viewConfiguration.longPressTimeoutMillis) {
              waitForUpOrCancellation()
            }
            if (up != null)
              onClick()
          } catch (_: PointerEventTimeoutCancellationException) {
            onLongClick()
          } finally {
            coroutineScope.launch {
              interactionSource.emit(PressInteraction.Release(press))
            }
          }
        }
      },
      textAlign = TextAlign.End,
      style = DiasTheme.Typography.bodyMediumEmphasized
    )
  }
}

@Composable
@Preview
private fun HandleLabelPreview() = DiasTheme {
  Surface(color = DiasTheme.Colors.background) {
    HandleLabel(Handle.sample, onClick = {}, onLongClick = {})
  }
}