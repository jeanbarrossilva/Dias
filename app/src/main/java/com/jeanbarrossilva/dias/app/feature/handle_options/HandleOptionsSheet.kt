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

package com.jeanbarrossilva.dias.app.feature.handle_options

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalGridApi
import androidx.compose.foundation.layout.Grid
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults.buttonColors
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jeanbarrossilva.dias.app.ui.divider
import com.jeanbarrossilva.dias.app.ui.spacing
import com.jeanbarrossilva.dias.app.ui.theme.DiasTheme
import com.jeanbarrossilva.dias.app.util.popTextStyle
import com.jeanbarrossilva.dias.app.util.pushTextStyle
import com.jeanbarrossilva.dias.launcher.Handle
import kotlinx.coroutines.launch

private val Spacing = DiasTheme.Spacing.l

private enum class Keys {
  Metadata,
  Actions
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
internal fun HandleOptionsSheet(
  state: HandleOptionsSheetState,
  onNavigationToInfo: (Handle) -> Unit,
  onUninstallation: (Handle) -> Unit,
  modifier: Modifier = Modifier,
  content: @Composable (padding: PaddingValues) -> Unit
) {
  val coroutineScope = rememberCoroutineScope()
  val scaffoldState = rememberBottomSheetScaffoldState(state.requireDelegate())
  val scrimAlpha by animateFloatAsState(
    if (state.requireDelegate().isVisible) DiasTheme.Opacities.Secondary else 0f
  )
  val hide by rememberUpdatedState {
    coroutineScope.launch { state.hide() }
    Unit
  }

  BackHandler(enabled = state.handle != null, hide)

  BottomSheetScaffold(
    sheetContent = {
      state.handle?.let {
        HandleOptions(
          it,
          onNavigationToInfo = {
            hide()
            onNavigationToInfo(it)
          },
          onUninstallation = { onUninstallation(it) },
          Modifier.navigationBarsPadding()
        )
      }
    },
    modifier,
    scaffoldState
  ) { padding ->
    BoxWithConstraints {
      content(padding)

      if (scrimAlpha > 0f)
        Box(
          Modifier
            .clickable(interactionSource = null, onClick = hide)
            .background(Color.Black.copy(scrimAlpha))
            .width(maxWidth)
            .height(maxHeight)
        )
    }
  }
}

@Composable
@OptIn(ExperimentalGridApi::class)
private fun HandleOptions(
  handle: Handle,
  onNavigationToInfo: () -> Unit,
  onUninstallation: () -> Unit,
  modifier: Modifier = Modifier,
  padding: PaddingValues = PaddingValues.Zero
) {
  val layoutDirection = LocalLayoutDirection.current
  val spacedPadding = remember(padding) {
    padding + PaddingValues(start = Spacing, end = Spacing, bottom = Spacing)
  }

  LazyColumn(
    modifier.padding(
      start = spacedPadding.calculateStartPadding(layoutDirection),
      end = spacedPadding.calculateEndPadding(layoutDirection)
    )
  ) {
    stickyHeader(Keys.Metadata) {
      Row(
        Modifier.padding(top = spacedPadding.calculateTopPadding()),
        Arrangement.spacedBy(DiasTheme.Spacing.m)
      ) {
        Text(buildAnnotatedString {
          pushTextStyle(DiasTheme.Typography.bodyMediumEmphasized)
          append(handle.label)
          popTextStyle()
          pushStyle(
            SpanStyle(
              LocalContentColor.current.copy(DiasTheme.Opacities.Secondary)
            )
          )
          append(handle.formatSize(LocalLocale.current.platformLocale))
        })
      }
    }

    spacing(Orientation.Vertical, Spacing)
    divider(Orientation.Vertical)

    item(Keys.Actions) {
      Grid(
        config = {
          repeat(2) { column(1.fr) }
          gap(DiasTheme.Spacing.m)
        },
        Modifier.fillMaxWidth()
      ) {
        OptionButton(
          icon = { Icon(DiasTheme.Icons.Info, contentDescription = "Info") },
          onClick = onNavigationToInfo,
          Modifier.fillMaxWidth()
        ) {
          Text("Info")
        }

        OptionButton(
          icon = {
            Icon(DiasTheme.Icons.Removal, contentDescription = "Uninstall")
          },
          onClick = onUninstallation,
          Modifier.fillMaxWidth(),
          buttonColors(
            DiasTheme.Colors.errorContainer,
            DiasTheme.Colors.onErrorContainer
          ),
          borderColor = Color(0xff5a3431)
        ) {
          Text("Uninstall")
        }
      }
    }

    spacing(Orientation.Vertical, spacedPadding.calculateBottomPadding())
  }
}

@Composable
private fun OptionButton(
  icon: @Composable () -> Unit,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  colors: ButtonColors = buttonColors(
    containerColor = DiasTheme.Colors.tertiaryContainer,
    contentColor = DiasTheme.Colors.onTertiaryContainer
  ),
  borderColor: Color = DiasTheme.Colors.outline,
  text: @Composable () -> Unit
) = Button(
  onClick,
  modifier,
  shape = RoundedCornerShape(16.dp),
  colors = colors,
  border = BorderStroke(2.dp, borderColor),
  contentPadding = PaddingValues(vertical = DiasTheme.Spacing.m)
) {
  Column(
    verticalArrangement = Arrangement.spacedBy(DiasTheme.Spacing.xs),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    icon()
    ProvideTextStyle(DiasTheme.Typography.bodyLargeEmphasized, text)
  }
}

@Composable
@Preview
private fun HandleOptionsPreview() = DiasTheme {
  Surface(
    color = DiasTheme.Colors.surfaceContainerLow,
    contentColor = DiasTheme.Colors.onSurface
  ) {
    HandleOptions(
      Handle.sample,
      onNavigationToInfo = {},
      onUninstallation = {},
      padding = PaddingValues(top = Spacing)
    )
  }
}