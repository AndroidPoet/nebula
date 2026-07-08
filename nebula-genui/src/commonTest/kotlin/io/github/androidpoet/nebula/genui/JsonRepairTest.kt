package io.github.androidpoet.nebula.genui

import io.github.androidpoet.nebula.NebulaJson
import io.github.androidpoet.nebula.components.NebulaComponent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class JsonRepairTest {

  private val doc =
    """{"type":"scaffold","body":{"type":"column","spacing":12.0,"children":[""" +
      """{"type":"text","content":"Hello"},""" +
      """{"type":"slider","value":0.5,"min":0.0,"max":1.0,"steps":4},""" +
      """{"type":"button","text":"Go","action":{"type":"open_url","url":"https://x.com"}}""" +
      """]}}"""

  @Test
  fun emptyBufferIsNull() {
    assertNull(repairToValidJson(""))
    assertNull(repairToValidJson("   \n  "))
  }

  @Test
  fun openObjectClosesEmpty() {
    assertEquals("{}", repairToValidJson("{"))
    assertEquals("{}", repairToValidJson("{ "))
  }

  @Test
  fun everyPrefixRepairsToStructurallyValidJson() {
    for (i in 1..doc.length) {
      val repaired = repairToValidJson(doc.substring(0, i)) ?: continue
      // Must never throw — the whole point of the repair.
      NebulaJson.parseToJsonElement(repaired)
    }
  }

  @Test
  fun danglingKeyIsDropped() {
    val repaired = repairToValidJson("""{"type":"text","content":"Hi","styl""")
    assertEquals("""{"type":"text","content":"Hi"}""", repaired)
  }

  @Test
  fun danglingColonAndCommaAreDropped() {
    assertEquals("""{"type":"column"}""", repairToValidJson("""{"type":"column","""))
    assertEquals("""{"type":"column"}""", repairToValidJson("""{"type":"column","children":"""))
  }

  @Test
  fun incompleteNumberIsDropped() {
    assertEquals("""{"a":1}""", repairToValidJson("""{"a":1,"b":23"""))
  }

  @Test
  fun closedNumberIsKept() {
    assertEquals("""{"a":1,"b":23}""", repairToValidJson("""{"a":1,"b":23}"""))
    assertEquals("""[1,2]""", repairToValidJson("""[1,2,"""))
  }

  @Test
  fun midValueStringIsDroppedToLastCompleteField() {
    val repaired = repairToValidJson("""{"type":"text","content":"Hel""")
    assertEquals("""{"type":"text"}""", repaired)
  }

  @Test
  fun fullDocumentDecodesToExpectedTree() {
    val repaired = assertNotNull(repairToValidJson(doc))
    val tree = NebulaJson.decodeFromString<NebulaComponent>(repaired)
    val scaffold = tree as NebulaComponent.Scaffold
    val column = scaffold.body as NebulaComponent.Column
    assertEquals(3, column.children.size)
    assertEquals("Hello", (column.children[0] as NebulaComponent.Text).content)
  }

  @Test
  fun nestedArraysAndObjectsBalance() {
    val repaired = assertNotNull(repairToValidJson("""{"a":[{"b":[1,2]},{"c":"""))
    NebulaJson.parseToJsonElement(repaired) // does not throw
    assertEquals("""{"a":[{"b":[1,2]},{}]}""", repaired)
  }
}
