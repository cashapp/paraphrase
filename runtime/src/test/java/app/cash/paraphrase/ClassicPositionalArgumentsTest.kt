/*
 * Copyright (C) 2026 Cash App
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

import android.icu.util.ULocale
import assertk.assertThat
import assertk.assertions.isEqualTo
import java.util.Locale
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Resources with classic positional string arguments, like `%1$s`, must format through
 * `String.format`; ICU's `MessageFormat` silently ignores them. ICU-formatted resources keep
 * formatting through `MessageFormat`.
 */
@RunWith(RobolectricTestRunner::class)
class ClassicPositionalArgumentsTest {
  @Test
  fun explicitClassicPositionalArgument() {
    val formatted =
      formatArguments(pattern = "%1\$s until holiday", arguments = arrayOf("Z"), locale = null)
    assertThat(formatted).isEqualTo("Z until holiday")
  }

  @Test
  fun reorderedClassicPositionalArguments() {
    val formatted =
      formatArguments(
        pattern = "A %3\$s B %1\$s C %2\$s D",
        arguments = arrayOf("Z", "Y", "X"),
        locale = null,
      )
    assertThat(formatted).isEqualTo("A X B Z C Y D")
  }

  @Test
  fun implicitClassicPositionalArgumentWithEscapedPercentSign() {
    val formatted =
      formatArguments(
        pattern = "100%% pure %s",
        arguments = arrayOf(99),
        locale = null,
      )
    assertThat(formatted).isEqualTo("100% pure 99")
  }

  @Test
  fun classicPositionalArgumentWithLocale() {
    val formatted =
      formatArguments(
        pattern = "%1\$s until holiday",
        arguments = arrayOf("Z"),
        locale = Locale.ENGLISH,
      )
    assertThat(formatted).isEqualTo("Z until holiday")
  }

  @Test
  fun classicPositionalArgumentWithULocale() {
    val formatted =
      formatArguments(
        pattern = "%1\$s until holiday",
        arguments = arrayOf("Z"),
        locale = ULocale.ENGLISH.toLocale(),
      )
    assertThat(formatted).isEqualTo("Z until holiday")
  }

  @Test
  fun icuNamedArgumentsKeepFormattingThroughMessageFormat() {
    val formatted =
      formatArguments(pattern = "A {name} B", arguments = mapOf("name" to "Z"), locale = null)
    assertThat(formatted).isEqualTo("A Z B")
  }

  @Test
  fun icuNumberedArgumentsKeepFormattingThroughMessageFormat() {
    val formatted = formatArguments(pattern = "A {0} B", arguments = arrayOf("Z"), locale = null)
    assertThat(formatted).isEqualTo("A Z B")
  }
}
