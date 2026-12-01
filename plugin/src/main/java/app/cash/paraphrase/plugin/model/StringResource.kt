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
package app.cash.paraphrase.plugin.model

/** A raw string resource parsed from a strings.xml file. */
internal data class StringResource(
  val name: ResourceName,
  val description: String?,
  val text: String,
  /** The value of the Android `formatted` attribute. Defaults to true when absent. */
  val formatted: Boolean = true,
  /**
   * Named ranges within [text], produced by `<xliff:g id="...">` elements. The range bounds are
   * character offsets into [text], end-exclusive.
   */
  val xliffNames: List<XliffName> = emptyList(),
)

/** A named range within a string resource, produced by an `<xliff:g id="...">` element. */
internal data class XliffName(
  val start: Int,
  /** Exclusive end offset. */
  val end: Int,
  val name: String,
)
