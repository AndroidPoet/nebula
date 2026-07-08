package io.github.androidpoet.nebula.genui

import io.github.androidpoet.nebula.NebulaJson
import io.github.androidpoet.nebula.components.NebulaComponent
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class StreamingParserTest {

  private val doc =
    """{"type":"column","spacing":8.0,"children":[""" +
      """{"type":"text","content":"Hello"},""" +
      """{"type":"button","text":"Go"}""" +
      """]}"""

  @Test
  fun streamEmitsProgressivelyAndEndsComplete() = runTest {
    val source = MockNebulaUiSource(doc, chunkSize = 5)
    val emissions = source.stream("", "").asNebulaTree().toList()

    assertTrue(emissions.size >= 2, "expected progressive emissions, got ${emissions.size}")

    val expected = NebulaJson.decodeFromString<NebulaComponent>(doc)
    assertEquals(expected, emissions.last())

    val firstColumn = emissions.first() as NebulaComponent.Column
    val lastColumn = emissions.last() as NebulaComponent.Column
    assertTrue(firstColumn.children.size <= lastColumn.children.size)
    assertEquals(2, lastColumn.children.size)
  }

  @Test
  fun consecutiveEmissionsAreDistinct() = runTest {
    val emissions = MockNebulaUiSource(doc, chunkSize = 3).stream("", "").asNebulaTree().toList()
    for (i in 1 until emissions.size) {
      assertTrue(emissions[i] != emissions[i - 1])
    }
  }

  @Test
  fun singleShotFullDocumentEmitsOnce() = runTest {
    val emissions = MockNebulaUiSource(doc, chunkSize = doc.length).stream("", "").asNebulaTree().toList()
    assertEquals(1, emissions.size)
    assertEquals(NebulaJson.decodeFromString<NebulaComponent>(doc), emissions.single())
  }

  @Test
  fun promptListsEveryComponentAndAction() {
    val prompt = NebulaPrompt.system()
    NebulaPrompt.components.forEach { assertTrue(prompt.contains("\"${it.type}\""), "missing ${it.type}") }
    NebulaPrompt.actions.forEach { assertTrue(prompt.contains("\"${it.type}\""), "missing ${it.type}") }
  }

  @Test
  fun extraInstructionsAreAppended() {
    val prompt = NebulaPrompt.system("Use only teal accents.")
    assertTrue(prompt.contains("Use only teal accents."))
  }
}
