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
package app.cash.paraphrase.tests

import androidx.test.platform.app.InstrumentationRegistry
import app.cash.paraphrase.getString
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import org.junit.Test

class PositionalTest {
  private val context = InstrumentationRegistry.getInstrumentation().context

  @Test
  fun implicitOne() {
    val formattedResource = FormattedResources.positional_implicit_one("Z")
    assertThat(formattedResource.arguments as Array<Any>).containsExactly("Z")

    val formatted = context.getString(formattedResource)
    assertThat(formatted).isEqualTo("A Z B")
  }

  @Test
  fun implicitThree() {
    val formattedResource = FormattedResources.positional_implicit_three("Z", "Y", "X")
    assertThat(formattedResource.arguments as Array<Any>).containsExactly("Z", "Y", "X")

    val formatted = context.getString(formattedResource)
    assertThat(formatted).isEqualTo("A Z B Y C X D")
  }

  @Test
  fun explicitOne() {
    val formattedResource = FormattedResources.positional_explicit_one("Z")
    assertThat(formattedResource.arguments as Array<Any>).containsExactly("Z")

    val formatted = context.getString(formattedResource)
    assertThat(formatted).isEqualTo("A Z B")
  }

  @Test
  fun explicitThree() {
    val formattedResource = FormattedResources.positional_explicit_three("Z", "Y", "X")
    assertThat(formattedResource.arguments as Array<Any>).containsExactly("Z", "Y", "X")

    val formatted = context.getString(formattedResource)
    assertThat(formatted).isEqualTo("A Z B Y C X D")
  }

  @Test
  fun explicitReordered() {
    val formattedResource = FormattedResources.positional_explicit_reordered("Z", "Y", "X")
    assertThat(formattedResource.arguments as Array<Any>).containsExactly("Z", "Y", "X")

    val formatted = context.getString(formattedResource)
    assertThat(formatted).isEqualTo("A X B Z C Y D")
  }

  @Test
  fun escapedPercent() {
    val formattedResource = FormattedResources.positional_escaped_percent("Z")
    assertThat(formattedResource.arguments as Array<Any>).containsExactly("Z")

    val formatted = context.getString(formattedResource)
    assertThat(formatted).isEqualTo("A %s B Z C")
  }

  @Test
  fun xliffNamedArguments() {
    val formattedResource = FormattedResources.positional_xliff_named(first = "Z", second = "Y")

    val formatted = context.getString(formattedResource)
    assertThat(formatted).isEqualTo("A Z B Y C")
  }

  @Test
  fun mixedIcuAndPositionalArgumentsProduceNoFunction() {
    // The resource mixes ICU and classic positional arguments, so it falls back to a plain
    // resource property instead of a generated function.
    assertThat(FormattedResources.positional_invalid_mixed)
      .isEqualTo(R.string.positional_invalid_mixed)
  }
}
