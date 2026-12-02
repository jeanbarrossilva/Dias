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

import androidx.compose.foundation.clickable
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import br.com.orcinus.orca.platform.autos.kit.action.Hoverable
import com.jeanbarrossilva.dias.app.ui.theme.DiasTheme
import com.jeanbarrossilva.dias.launcher.Handle
import com.jeanbarrossilva.dias.launcher.Launcher

@Composable
internal fun HandleLabel(
  launcher: Launcher,
  handle: Handle,
  modifier: Modifier = Modifier
) = Hoverable {
  Text(
    handle.label,
    modifier.clickable { launcher.context?.let(handle::launch) },
    textAlign = TextAlign.End,
    style = DiasTheme.Typography.bodyMediumEmphasized
  )
}

@Composable
@Preview
private fun HandleLabelPreview() = DiasTheme {
  HandleLabel(Launcher.local(LocalContext.current), Handle.sample)
}