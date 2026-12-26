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

@file:OptIn(ExperimentalMaterial3Api::class)

package com.jeanbarrossilva.dias.app.feature.handle_options

import android.os.Parcelable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import com.jeanbarrossilva.dias.launcher.Handle
import kotlinx.parcelize.IgnoredOnParcel
import kotlinx.parcelize.Parcelize

internal interface HandleOptionsSheetState: Parcelable {
  var delegate: SheetState?
  val handle: Handle?

  @Throws(IllegalStateException::class)
  suspend fun expand(handle: Handle)

  @Throws(IllegalStateException::class)
  suspend fun hide()
}

@Parcelize
private data class HandleOptionsSheetStateImpl(private var _handle: Handle?):
  HandleOptionsSheetState {
  @IgnoredOnParcel
  override var delegate: SheetState? = null

  override var handle: Handle?
    get() = handleState.value
    set(handle) {
      _handle = handle
      handleState.value = handle
    }

  @IgnoredOnParcel
  private val handleState = mutableStateOf(_handle)

  override suspend fun expand(handle: Handle) {
    this.handle = handle
    requireDelegate().expand()
  }

  override suspend fun hide() {
    requireDelegate().hide()
    handle = null
  }
}

@Throws(IllegalStateException::class)
internal fun HandleOptionsSheetState.requireDelegate() =
  checkNotNull(delegate) {
    "No delegate set. Did you forget to call setDelegate() after the " +
      "activity or process got recreated?"
  }

@Composable
internal fun rememberHandleOptionsSheetState(): HandleOptionsSheetState {
  val delegate = rememberBottomSheetState(
    SheetValue.Hidden,
    enabledValues = setOf(SheetValue.Expanded, SheetValue.Hidden)
  )
  return rememberSaveable(delegate) {
    HandleOptionsSheetStateImpl(_handle = null).apply {
      this.delegate = delegate
    }
  }
}