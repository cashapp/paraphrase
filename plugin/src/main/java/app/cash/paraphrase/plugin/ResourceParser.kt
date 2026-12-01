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
package app.cash.paraphrase.plugin

import app.cash.paraphrase.plugin.model.ResourceName
import app.cash.paraphrase.plugin.model.StringResource
import app.cash.paraphrase.plugin.model.XliffName
import java.io.InputStream
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Node

/**
 * Parses and returns all of the Android <string> resources declared in the given stream.
 *
 * Ignores all other resources, including <plurals> and <string-array>.
 */
internal fun parseResources(inputStream: InputStream): List<StringResource> =
  DocumentBuilderFactory.newInstance()
    .newDocumentBuilder()
    .parse(inputStream)
    .getElementsByTagName("string")
    .asIterator()
    .asSequence()
    .filter { it.nodeType == Node.ELEMENT_NODE }
    .map {
      val name = it.attributes.getNamedItem("name").childNodes.item(0).textContent
      val text = StringBuilder()
      val xliffNames = mutableListOf<XliffName>()
      it.childNodes.asIterator().asSequence().forEach { child ->
        appendText(child, text, xliffNames)
      }
      StringResource(
        name = ResourceName(name),
        description = it.precedingComment()?.textContent?.trim(),
        text = text.toString(),
        formatted =
          it.attributes.getNamedItem("formatted")?.textContent?.toBooleanStrictOrNull() ?: true,
        xliffNames = xliffNames.sortedWith(compareBy({ it.start }, { it.end })),
      )
    }
    .toList()

/**
 * Appends the text content of the given node to [text], matching [Node.getTextContent], which is
 * the concatenation of all descendant text (comments and processing instructions excluded).
 *
 * Elements with an `id` attribute, such as `<xliff:g id="...">`, record the character range they
 * contribute as an [XliffName].
 */
private fun appendText(node: Node, text: StringBuilder, xliffNames: MutableList<XliffName>) {
  when (node.nodeType) {
    Node.TEXT_NODE,
    Node.CDATA_SECTION_NODE -> text.append(node.textContent)
    Node.ELEMENT_NODE -> {
      val start = text.length
      node.childNodes.asIterator().asSequence().forEach { child ->
        appendText(child, text, xliffNames)
      }
      node.attributes.getNamedItem("id")?.textContent?.let { id ->
        xliffNames += XliffName(start = start, end = text.length, name = id)
      }
    }
  }
}

private fun Node.precedingComment(): Node? {
  val candidate = previousSibling ?: return null
  return when {
    candidate.nodeType == Node.COMMENT_NODE -> {
      candidate
    }
    candidate.nodeType == Node.TEXT_NODE && candidate.textContent.isBlank() -> {
      candidate.precedingComment()
    }
    else -> {
      null
    }
  }
}
