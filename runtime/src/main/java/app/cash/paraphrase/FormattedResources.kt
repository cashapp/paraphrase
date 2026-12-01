/*
 * Copyright (C) 2023 Cash App
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package app.cash.paraphrase

import android.content.Context
import android.content.res.Resources
import android.icu.text.MessageFormat
import android.icu.util.ULocale
import java.util.Locale

/** Resolves and returns the final formatted version of the given resource in the default locale. */
public fun Context.getString(formattedResource: FormattedResource): String =
  resources.getString(formattedResource)

/** Resolves and returns the final formatted version of the given resource in the given locale. */
public fun Context.getString(formattedResource: FormattedResource, locale: Locale): String =
  resources.getString(formattedResource, locale)

/** Resolves and returns the final formatted version of the given resource in the given locale. */
public fun Context.getString(formattedResource: FormattedResource, locale: ULocale): String =
  resources.getString(formattedResource, locale)

/** Resolves and returns the final formatted version of the given resource in the default locale. */
public fun Resources.getString(formattedResource: FormattedResource): String =
  formatArguments(
    pattern = getString(formattedResource.id),
    arguments = formattedResource.arguments,
    locale = null,
  )

/** Resolves and returns the final formatted version of the given resource in the given locale. */
public fun Resources.getString(formattedResource: FormattedResource, locale: Locale): String =
  formatArguments(
    pattern = getString(formattedResource.id),
    arguments = formattedResource.arguments,
    locale = locale,
  )

/** Resolves and returns the final formatted version of the given resource in the given locale. */
public fun Resources.getString(formattedResource: FormattedResource, locale: ULocale): String =
  formatArguments(
    pattern = getString(formattedResource.id),
    arguments = formattedResource.arguments,
    locale = locale.toLocale(),
  )

/**
 * Formats resources with classic positional string arguments, like `%1$s`, using [String.format],
 * which the ICU [MessageFormat] does not handle. All other resources keep formatting through
 * [MessageFormat].
 */
internal fun formatArguments(pattern: String, arguments: Any, locale: Locale?): String =
  if (arguments is Array<*> && pattern.containsClassicPositionalArguments) {
    if (locale == null) String.format(pattern, *arguments)
    else String.format(locale, pattern, *arguments)
  } else {
    val messageFormat =
      if (locale == null) MessageFormat(pattern) else MessageFormat(pattern, locale)
    messageFormat.format(arguments)
  }

// Matches the classic positional argument syntax accepted by the plugin's ResourceTokenizer:
// `%s` or `%1$s`, where `%%` is an escaped literal percent sign.
private val ClassicPositionalArgumentRegex = Regex("%(?:%|(\\d+\\$)?s)")

private val CharSequence.containsClassicPositionalArguments: Boolean
  get() = ClassicPositionalArgumentRegex.findAll(this).any { it.value != "%%" }
