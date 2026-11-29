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

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults.exitUntilCollapsedScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withLink
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.util.fastForEach
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import br.com.orcinus.orca.platform.autos.kit.action.setting.Section
import com.aghajari.compose.animatedtextdiff.AnimatedTextDiff
import com.aghajari.compose.animatedtextdiff.DiffCleanupStrategy
import com.jeanbarrossilva.dias.R
import com.jeanbarrossilva.dias.app.feature.settings.SettingsDefaults.Padding
import com.jeanbarrossilva.dias.app.ui.spacing
import com.jeanbarrossilva.dias.app.ui.theme.DiasTheme

private enum class ContentType {
  Footer,
  Section
}

private sealed interface Route {
  @get:Composable
  val title: String

  val isRoot
    get() = this is Settings

  data object Licenses: Route {
    override val title
      @Composable get() = stringResource(R.string.settings_legal_licenses)

    @Composable
    override fun Content(
      backStack: SnapshotStateList<Route>,
      contentPadding: PaddingValues,
      modifier: Modifier
    ) = Licenses(modifier, contentPadding)
  }

  data object PrivacyPolicy: Route {
    override val title
      @Composable get() = stringResource(R.string.settings_legal_privacy_policy)

    @Composable
    override fun Content(
      backStack: SnapshotStateList<Route>,
      contentPadding: PaddingValues,
      modifier: Modifier
    ) = PrivacyPolicy(modifier.padding(contentPadding))
  }

  data object Settings: Route {
    override val title
      @Composable get() = stringResource(R.string.settings)

    @Composable
    override fun Content(
      backStack: SnapshotStateList<Route>,
      contentPadding: PaddingValues,
      modifier: Modifier
    ) {
      val layoutDirection = LocalLayoutDirection.current

      LazyColumn(
        modifier
          .padding(
            start = contentPadding.calculateStartPadding(layoutDirection),
            end = contentPadding.calculateEndPadding(layoutDirection)
          )
          .fillMaxSize()
      ) {
        spacing(Orientation.Vertical, contentPadding.calculateTopPadding())

        item(contentType = ContentType.Section) {
          LegalSection(
            onNavigationToLicenses = { backStack += Licenses },
            onNavigationToPrivacyPolicy = { backStack += PrivacyPolicy }
          )
        }

        spacing(Orientation.Vertical, DiasTheme.Spacing.xl)
        item(contentType = ContentType.Footer) { AuthorshipFooter() }
        spacing(Orientation.Vertical, contentPadding.calculateBottomPadding())
      }
    }
  }

  @Composable
  fun Content(
    backStack: SnapshotStateList<Route>,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
  )
}

@Composable
internal fun Settings(onExit: () -> Unit, modifier: Modifier = Modifier) {
  val backStack = remember { mutableStateListOf<Route>(Route.Settings) }
  var isFirstComposition by rememberSaveable { mutableStateOf(true) }
  val topAppBarScrollBehavior = exitUntilCollapsedScrollBehavior()
  var isTopAppBarExpanded by remember { mutableStateOf(true) }
  val topAppBarHeightOffset by animateFloatAsState(
    if (isTopAppBarExpanded)
      0f
    else
      topAppBarScrollBehavior.state.heightOffsetLimit
  )

  LaunchedEffect(topAppBarHeightOffset) {
    topAppBarScrollBehavior.state.heightOffset = topAppBarHeightOffset
  }

  Scaffold(
    modifier.nestedScroll(topAppBarScrollBehavior.nestedScrollConnection),
    topBar = {
      LargeFlexibleTopAppBar(
        title = {
          backStack.lastOrNull()?.title?.let { title ->
            AnimatedTextDiff(
              title,
              Modifier.fillMaxWidth(),
              diffCleanupStrategy = DiffCleanupStrategy.Semantic,
              enter = { _, _ ->
                if (isFirstComposition)
                  EnterTransition.None
                else
                  fadeIn() + slideInVertically(initialOffsetY = { height ->
                    height
                  })
              },
              exit = { _, _ ->
                fadeOut() + slideOutVertically(targetOffsetY = { height ->
                  -height
                })
              }
            )
          }
        },
        Modifier.animateContentSize(spring(stiffness = Spring.StiffnessHigh)),
        navigationIcon = {
          IconButton(onClick = {
            if (backStack.size == 1)
              onExit()
            else
              backStack.removeLastOrNull()
          }) {
            Icon(
              DiasTheme.Icons.Return,
              contentDescription = stringResource(R.string.app_navigation_pop)
            )
          }
        },
        scrollBehavior = topAppBarScrollBehavior
      )
    }
  ) { scaffoldPadding ->
    val contentPadding =
      remember(scaffoldPadding) { PaddingValues(Padding) + scaffoldPadding }

    NavDisplay(
      backStack,
      onBack = backStack::removeLastOrNull,
      transitionSpec = {
        slideInHorizontally(initialOffsetX = { height -> height }) togetherWith
          slideOutHorizontally(targetOffsetX = { height -> -height })
      },
      popTransitionSpec = {
        slideInHorizontally(initialOffsetX = { height -> -height }) togetherWith
          slideOutHorizontally(targetOffsetX = { height -> height })
      },
      predictivePopTransitionSpec = {
        slideInHorizontally(initialOffsetX = { height -> -height }) togetherWith
          slideOutHorizontally(targetOffsetX = { height -> height })
      },
      entryProvider = entryProvider {
        Route::class.sealedSubclasses.fastForEach { routeClass ->
          addEntryProvider(routeClass) { route ->
            if (route.isRoot)
              LaunchedEffect(Unit) {
                isFirstComposition = false
                isTopAppBarExpanded = true
              }
            else
              LaunchedEffect(Unit) {
                isTopAppBarExpanded = false
              }

            route.Content(
              backStack,
              contentPadding,
              modifier
            )
          }
        }
      }
    )
  }
}

@Composable
private fun LegalSection(
  onNavigationToLicenses: () -> Unit,
  onNavigationToPrivacyPolicy: () -> Unit,
  modifier: Modifier = Modifier
) {
  Section(stringResource(R.string.settings_legal), modifier) {
    setting(
      label = { Text(stringResource(R.string.settings_legal_licenses)) },
      onClick = onNavigationToLicenses
    ) {
      icon(contentDescription = {
        stringResource(R.string.settings_navigation_to_licenses)
      }) {
        ArrowForward
      }
    }

    setting(
      label = { Text(stringResource(R.string.settings_legal_privacy_policy)) },
      onClick = onNavigationToPrivacyPolicy
    ) {
      icon(contentDescription = {
        stringResource(R.string.settings_navigation_to_privacy_policy)
      }) {
        ArrowForward
      }
    }
  }
}

@Composable
private fun AuthorshipFooter(modifier: Modifier = Modifier) {
  val context = LocalContext.current
  val versionName = remember(context) {
    context
      .packageManager
      .getPackageInfo(context.packageName, /* flags = */ 0)
      .versionName
      ?: "v0.0"
  }

  Text(
    buildAnnotatedString {
      appendLine(versionName)
      appendLine(stringResource(R.string.settings_authorship))
      append(
        stringResource(
          R.string.settings_authorship_source_code_availability_prefix
        )
      )
      append(' ')
      withLink(
        LinkAnnotation.Url("https://github.com/jeanbarrossilva/Dias")
      ) {
        append("GitHub")
      }
    },
    modifier.fillMaxWidth(),
    color = LocalContentColor.current.copy(DiasTheme.Opacities.Secondary),
    textAlign = TextAlign.Center,
    style = DiasTheme.Typography.labelMedium
  )
}

@Composable
@Preview
private fun SettingsWithNavigationPreview() = DiasTheme {
  Settings(onExit = {})
}

@Composable
@Preview
private fun SettingsWithoutNavigationPreview() = DiasTheme {
  Scaffold {
    Route.Settings.Content(
      backStack = remember(::mutableStateListOf),
      contentPadding = it + PaddingValues(Padding)
    )
  }
}