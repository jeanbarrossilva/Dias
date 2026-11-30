@file:JvmName("AnnotatedStrings")

package com.jeanbarrossilva.dias.app.util

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.LinkInteractionListener
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.withLink

/**
 * Appends the given URL to the string. Useful when both the text to be appended
 * and the URL to link it to are the same.
 *
 * @param url The URL to append and link to.
 * @param styles Determines how the URL is shown.
 * @param linkInteractionListener Listener notified whenever the appended text
 *   gets clicked.
 */
internal fun AnnotatedString.Builder.appendWithLink(
  url: String,
  styles: TextLinkStyles? = null,
  linkInteractionListener: LinkInteractionListener? = null
) = withLink(LinkAnnotation.Url(url, styles, linkInteractionListener)) {
  append(url)
}