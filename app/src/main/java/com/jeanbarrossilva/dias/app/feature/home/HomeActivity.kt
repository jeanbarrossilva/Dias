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

package com.jeanbarrossilva.dias.app.feature.home

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.net.toUri
import com.jeanbarrossilva.dias.app.Dias.requireLauncher
import com.jeanbarrossilva.dias.app.feature.settings.SettingsActivity
import com.jeanbarrossilva.dias.app.ui.theme.DiasTheme
import com.jeanbarrossilva.dias.app.util.intentOf

internal class HomeActivity: ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    val launcher = requireLauncher(this)
    launcher.pin(launcher.handles[0].id)
    setContent {
      DiasTheme {
        Home(
          launcher,
          onNavigationToInfo = {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
              .setData("package:${it.packageName}".toUri())
              .let(::startActivity)
          },
          onNavigationToSettings = {
            startActivity(intentOf<SettingsActivity>(this))
          },
          onUninstallation = {
            Intent(Intent.ACTION_DELETE)
              .setData("package:${it.packageName}".toUri())
              .let(::startActivity)
          }
        )
      }
    }
  }
}