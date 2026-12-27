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

package com.jeanbarrossilva.dias.launcher

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.icu.number.NumberFormatter
import android.icu.number.NumberFormatter.UnitWidth.NARROW
import android.icu.util.MeasureUnit.BYTE
import android.icu.util.MeasureUnit.GIGABYTE
import android.icu.util.MeasureUnit.MEGABYTE
import android.icu.util.MeasureUnit.PETABYTE
import android.icu.util.MeasureUnit.TERABYTE
import android.os.Parcelable
import androidx.annotation.VisibleForTesting
import com.jeanbarrossilva.dias.launcher.Handle.Companion.queryAll
import ghidra.generic.util.datastruct.TreeValueSortedMap
import kotlinx.parcelize.IgnoredOnParcel
import kotlinx.parcelize.Parcelize
import java.nio.file.Files
import java.util.Locale
import kotlin.io.path.Path

/**
 * Holds information about a user-visible, installed application.
 *
 * @property id  This handle's associated activity's flattened name.
 * @property label Localized text considered to be the name of the application.
 * @property sizeInBytes Amount of bytes occupied by the application occupies in
 *   memory.
 */
@ConsistentCopyVisibility
@Parcelize
data class Handle internal constructor(
  @get:JvmName("getID") val id: String,
  val label: String,
  val sizeInBytes: Long
): Comparable<Handle>, Parcelable {
  @IgnoredOnParcel
  private val intent =
    Intent().addFlags(Intent.FLAG_ACTIVITY_NEW_TASK).setComponent(name())

  /** Name of this handle's package. */
  val packageName
    get() = id.substringBefore('/')

  @VisibleForTesting
  internal constructor(
    packageName: String,
    activityName: String,
    label: String,
    sizeInBytes: Long
  ): this(id = "$packageName/$activityName", label, sizeInBytes)

  override fun compareTo(other: Handle) = label.compareTo(other.label)
  override fun toString() = "$label ($id)"

  /** Instantiates the name of the activity associated to this handle. */
  @VisibleForTesting
  fun name() = ComponentName.unflattenFromString(id)

  /**
   * Formats the amount of memory that the application associated to this handle
   * occupies.
   *
   * @param locale Locale according to which the size will be formatted.
   */
  fun formatSize(locale: Locale): CharSequence {
    val formatter = NumberFormatter.withLocale(locale).unitWidth(NARROW)
    return if (sizeInBytes < MB_IN_B)
      formatter.unit(BYTE).format(sizeInBytes)
    else if (sizeInBytes < GB_IN_B)
      formatter.unit(MEGABYTE).format(sizeInBytes / MB_IN_B)
    else if (sizeInBytes < TB_IN_B)
      formatter.unit(GIGABYTE).format(sizeInBytes / GB_IN_B)
    else if (sizeInBytes < PB_IN_B)
      formatter.unit(TERABYTE).format(sizeInBytes / TB_IN_B)
    else
      formatter.unit(PETABYTE).format(sizeInBytes / PB_IN_B)
  }
  /**
   * Starts the activity associated to this handle.
   *
   * @param context Context from which to start the activity.
   * @throws ActivityNotFoundException If this handle is associated to an
   *   activity nonexistent in the given context.
   */
  @Throws(ActivityNotFoundException::class)
  fun launch(context: Context) = context.startActivity(intent)

  companion object {
    /**
     * A handle for demonstration purposes.
     *
     * @see createSamples
     */
    @JvmStatic
    val sample = createSamples()[0]

    private const val QUERY_FLAGS = PackageManager.MATCH_ALL

    private const val MB_IN_B = 1_000_000L
    private const val GB_IN_B = 1_000_000_000L
    private const val TB_IN_B = 1_000_000_000_000L
    private const val PB_IN_B = 1_000_000_000_000_000L

    /** Instantiates handles for demonstration purposes.  */
    @JvmStatic
    fun createSamples() = Array(size = 13) {
      Handle(
        packageName = "com.jeanbarrossilva.dias",
        activityName = "com.jeanbarrossilva.dias.Activity${it + 1}",
        label = "App ${it + 1}",
        sizeInBytes = 2L * MB_IN_B * it + 1
      )
    }

    /**
     * Instantiates an intent for querying handles.
     *
     * @see queryAll
     */
    @JvmStatic
    fun createQueryIntent() =
      Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)

    @JvmStatic
    fun queryAll(packageManager: PackageManager, intent: Intent):
      Map<String, Handle> {
      val resolveInfos =
        packageManager.queryIntentActivities(intent, QUERY_FLAGS)
      return if (resolveInfos.isNotEmpty())
        TreeValueSortedMap
          .createWithNaturalOrder<String, Handle>()
          .apply { queryAll(packageManager, resolveInfos, this) }
      else
        emptyMap()
    }

    @JvmStatic
    fun queryAll(
      packageManager: PackageManager,
      intent: Intent,
      destination: MutableMap<String, Handle>
    ) = queryAll(
      packageManager,
      packageManager.queryIntentActivities(intent, QUERY_FLAGS),
      destination
    )

    @JvmStatic
    private fun queryAll(
      packageManager: PackageManager,
      resolveInfos: List<ResolveInfo>,
      destination: MutableMap<String, Handle>
    ) = resolveInfos
      .mapNotNull { it.activityInfo.toHandle(packageManager) }
      .forEach { destination[it.id] = it }
  }
}

private fun ActivityInfo.toHandle(packageManager: PackageManager): Handle? {
  return Handle(
    packageName ?: return null,
    name ?: return null,
    label = loadLabel(packageManager).toString(),
    sizeInBytes =
      @Suppress("UNCHECKED_CAST")
      (applicationInfo.splitPublicSourceDirs.orEmpty() as Array<String>)
        .plus(applicationInfo.publicSourceDir)
        .map(::Path)
        .sumOf(Files::size)
  )
}