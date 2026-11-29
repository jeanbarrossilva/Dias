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

package com.jeanbarrossilva.dias.app.feature.settings

import android.icu.text.DateFormat
import android.icu.util.Calendar.NOVEMBER
import android.icu.util.GregorianCalendar
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import com.jeanbarrossilva.dias.R
import com.jeanbarrossilva.dias.app.feature.settings.SettingsDefaults.Padding
import com.jeanbarrossilva.dias.app.ui.theme.DiasTheme

@Composable
internal fun PrivacyPolicy(modifier: Modifier = Modifier) =
  Text(
    buildAnnotatedString {
      appendLine(stringResource(R.string.settings_legal_privacy_policy_content))
      appendLine()
      withStyle(
        DiasTheme.Typography.labelSmall.toSpanStyle().copy(
          color = LocalContentColor.current.copy(DiasTheme.Opacities.Secondary)
        )
      ) {
        val locale = LocalLocale.current.platformLocale
        val longDateFormat = remember(locale) {
          DateFormat.getDateInstance(DateFormat.LONG, locale)
        }
        val lastUpdateDate = remember { GregorianCalendar(2026, NOVEMBER, 29) }
        val formattedLastUpdateDate = remember(longDateFormat, lastUpdateDate) {
          longDateFormat.format(lastUpdateDate)
        }
        append(
          stringResource(
            R.string.settings_legal_privacy_update_date,
            formattedLastUpdateDate
          )
        )
      }
    },
    modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
  )

@Composable
@Preview
private fun PrivacyPolicyPreview() = DiasTheme {
  Scaffold {
    PrivacyPolicy(Modifier.padding(it + PaddingValues(Padding)))
  }
}