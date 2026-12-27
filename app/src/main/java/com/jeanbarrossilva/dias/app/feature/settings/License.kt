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

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString
import com.jeanbarrossilva.dias.app.util.appendWithLink

private const val APACHE_URL = "https://www.apache.org/"
private const val APACHE_2_URL = "${APACHE_URL}licenses/LICENSE-2.0"

internal enum class License(
  val title: String,
  val notices: List<AnnotatedString>
) {
  ACCOMPANIST(
    title = "Accompanist",
    notices = listOf(
      buildApache2Notice(2020..2020, "The Android Open Source Project")
    )
  ),
  AGRONA(
    title = "Agrona",
    notices = listOf(buildApache2Notice(2014..2025, "Real Logic Unlimited"))
  ),
  ANIMATED_TEXT_DIFF(
    title = "AnimatedTextDiff",
    notices = listOf(buildApache2Notice(2025..2025, "Amir Aghajari"))
  ),
  APACHE_COMMONS_LANG(
    title = "Apache Commons Lang",
    notices = listOf(buildAnnotatedString {
      appendLine("Apache Commons Lang")
      appendLine("Copyright 2001-2026 The Apache Software Foundation")
      appendLine()
      appendLine("This product includes software developed at")
      append("The Apache Software Foundation (")
      appendWithLink(APACHE_URL)
      append(").")
    })
  ),
  BLUEGOSLING(
    title = "Ghidra",
    notices = listOf(buildAnnotatedString {
      appendLine("Ghidra")
      appendLine()
      append(
        "This product includes software developed at National Security Agency ("
      )
      appendWithLink("https://www.nsa.gov")
      appendLine(')')
      appendLine()
      appendLine(
        "Portions of this product were created by the U.S. Government and " +
          "not subject to U.S. copyright protections under 17 U.S.C."
      )
      appendLine()
      appendLine(
        "The remaining portions are copyright their respective authors and " +
          "have been contributed under the terms of one or more open source " +
          "licenses, and made available to you under the terms of those " +
          "licenses. (See LICENSE)"
      )
      repeat(4) { appendLine() }
      appendLine("Licensing Intent")
      appendLine()
      appendLine(
        "The intent is that this software and documentation (\"Project\") " +
          "should be treated as if it is licensed under the license " +
          "associated with the Project (\"License\") in the LICENSE file. " +
          "However, because we are part of the United States (U.S.) Federal " +
          "Government, it is not that simple."
      )
      appendLine()
      appendLine(
        "The portions of this Project written by U.S. Federal Government " +
          "employees within the scope of their federal employment are " +
          "ineligible for copyright protection in the U.S.; this is " +
          "generally understood to mean that these portions of the Project " +
          "are placed in the public domain."
      )
      appendLine()
      appendLine(
        "In countries where copyright protection is available (which does " +
          "not include the U.S.), contributions made by U.S. Federal " +
          "Government employees are released under the License. Merged " +
          "contributions from private contributors are released under the " +
          "License."
      )
      appendLine()
      appendLine(
        "The Ghidra software is released under the Apache License, Version " +
          "2.0 (\"Apache 2.0\")."
      )
      appendLine()
      appendLine(
        "In addition, each module may contain numerous 3rd party components " +
          "(libraries, icons, etc.) that each have their own license which " +
          "is compatible with Apache 2.0. Each module has a LICENSE.txt file " +
          "that lists each license used in that module and the 3rd party " +
          "files that fall under that license. The license files for each " +
          "license used by Ghidra can be found in the licenses directory at " +
          "the installation root."
      )
      appendLine()
      appendLine(
        "Also, in the GPL directory, there are several stand-alone support " +
          "programs that are released using the GPL 3 license.  Ghidra " +
          "executes these programs as needed and parses the output to get " +
          "the desired results. There is a licenses directory under the GPL " +
          "directory that has the GPL license files."
      )
      appendLine()
      appendLine(
        "Consistent with the inbound=outbound model, contributions to any " +
          "module must be made available, by the contributor, under the " +
          "applicable license(s). Please read the Legal section of the " +
          "CONTRIBUTING.md guide."
      )
    })
  ),
  GUAVA(
    title = "Guava",
    notices = listOf(buildApache2Notice(2_009..2026, "Google LLC"))
  ),
  JAVA_DIFF_UTILS(
    title = "java-diff-utils",
    notices = listOf(buildApache2Notice(2009..2026, "Tobias Warneke"))
  ),
  ORCA(
    title = "Orca",
    notices = (listOf(buildApache2Notice(2023..2026, "Orcinus")))
  )
}

private fun buildApache2Notice(years: IntRange, holder: String) =
  buildAnnotatedString {
    append("Copyright © ")
    append(years.singleOrNull()?.toString() ?: "${years.first}–${years.last}")
    appendLine(" $holder")
    appendLine()
    appendLine(
      "Licensed under the Apache License, Version 2.0 (the \"License\"); you " +
        "may not use this file except in compliance with the License. You " +
        "may obtain a copy of the License at"
    )
    appendLine()
    appendWithLink(APACHE_2_URL)
    appendLine()
    appendLine()
    appendLine(
      "Unless required by applicable law or agreed to in writing, software " +
        "distributed under the License is distributed on an \"AS IS\" BASIS, " +
        "WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or " +
        "implied. See the License for the specific language governing " +
        "permissions and limitations under the License."
    )
  }