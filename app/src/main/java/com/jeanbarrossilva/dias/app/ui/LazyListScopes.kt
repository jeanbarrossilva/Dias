@file:JvmName("LazyListScopes")

package com.jeanbarrossilva.dias.app.ui

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.VerticalDivider
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp

private object Divider
private object Spacing

/**
 * Includes a divider.
 *
 * @param orientation The orientation of the list: horizontal or vertical.
 */
internal fun LazyListScope.divider(orientation: Orientation) =
  item(contentType = Divider) {
    when (orientation) {
      Orientation.Horizontal -> HorizontalDivider()
      Orientation.Vertical -> VerticalDivider()
    }
  }

/**
 * Includes a space intended to separate an item in the list from another item
 * or one of the list's bounds.
 *
 * @param orientation The orientation of the list: horizontal or vertical.
 * @param size Amount of DPs by which the item will be separated from the other
 *   item or one of the list's bounds.
 */
internal fun LazyListScope.spacing(orientation: Orientation, size: Dp) =
  item(contentType = Spacing) {
    Spacer(when (orientation) {
      Orientation.Horizontal -> Modifier.width(size)
      Orientation.Vertical -> Modifier.height(size)
    })
  }