package io.github.androidpoet.nebula.genui

import io.github.androidpoet.nebula.NebulaJson
import io.github.androidpoet.nebula.components.ButtonStyle
import io.github.androidpoet.nebula.components.ContentScale
import io.github.androidpoet.nebula.components.HorizontalAlignment
import io.github.androidpoet.nebula.components.NebulaComponent
import io.github.androidpoet.nebula.components.NebulaPadding
import io.github.androidpoet.nebula.components.VerticalArrangement
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class NebulaPromptTest {

  @Test
  fun everyPromptedComponentTypeDecodes() {
    NebulaPrompt.components.forEach { entry ->
      val sample = samples.getValue(entry.type)

      val decoded = NebulaJson.decodeFromString<NebulaComponent>(sample)

      assertTrue(decoded !is NebulaComponent.Custom, "${entry.type} decoded as Custom")
    }
  }

  @Test
  fun promptedEnumValuesAndModifierShapesTakeEffect() {
    val json =
      """{"type":"column","horizontalAlignment":"center","verticalArrangement":"space_between",""" +
        """"modifier":{"padding":{"all":16},"fillMaxWidth":true},"children":[""" +
        """{"type":"button","text":"Go","style":"outlined"},""" +
        """{"type":"image","url":"u","contentScale":"crop"}]}"""

    val column = NebulaJson.decodeFromString<NebulaComponent>(json) as NebulaComponent.Column

    assertEquals(HorizontalAlignment.CenterHorizontally, column.horizontalAlignment)
    assertEquals(VerticalArrangement.SpaceBetween, column.verticalArrangement)
    assertEquals(NebulaPadding(all = 16f), column.modifier?.padding)
    assertEquals(ButtonStyle.Outlined, (column.children[0] as NebulaComponent.Button).style)
    assertEquals(ContentScale.Crop, (column.children[1] as NebulaComponent.Image).contentScale)
  }

  @Test
  fun systemPromptUsesSerialNamesNotKotlinNames() {
    val prompt = NebulaPrompt.system()

    listOf("CenterHorizontally", "SpaceBetween", "FillBounds", "paddingHorizontal", "Circular").forEach {
      assertTrue(it !in prompt, "prompt still mentions $it")
    }
  }

  private val samples = mapOf(
    "column" to """{"type":"column","children":[{"type":"text","content":"a"}]}""",
    "row" to """{"type":"row","verticalAlignment":"center","horizontalArrangement":"space_evenly"}""",
    "box" to """{"type":"box","contentAlignment":"bottom_end"}""",
    "lazy_column" to """{"type":"lazy_column","spacing":4}""",
    "lazy_row" to """{"type":"lazy_row","spacing":4}""",
    "flow_row" to """{"type":"flow_row","horizontalSpacing":4,"verticalSpacing":4}""",
    "flow_column" to """{"type":"flow_column","horizontalSpacing":4,"verticalSpacing":4}""",
    "spacer" to """{"type":"spacer","modifier":{"height":8}}""",
    "text" to """{"type":"text","content":"a","style":{"fontSize":14,"fontWeight":"semi_bold","textAlign":"center"},"overflow":"ellipsis"}""",
    "image" to """{"type":"image","url":"u","contentScale":"fill"}""",
    "icon" to """{"type":"icon","name":"star","tint":"#FF0000","size":20}""",
    "divider" to """{"type":"divider","thickness":2,"color":"#000000"}""",
    "progress_indicator" to """{"type":"progress_indicator","progress":0.5}""",
    "badge" to """{"type":"badge","label":"3"}""",
    "button" to """{"type":"button","text":"Go","style":"tonal","action":{"type":"back"}}""",
    "icon_button" to """{"type":"icon_button","icon":"close","action":{"type":"open_url","url":"https://a"}}""",
    "text_field" to """{"type":"text_field","label":"Email","variableKey":"email","keyboardType":"email"}""",
    "checkbox" to """{"type":"checkbox","label":"Agree","variableKey":"agree"}""",
    "switch" to """{"type":"switch","label":"On","variableKey":"on"}""",
    "slider" to """{"type":"slider","value":0.5,"min":0,"max":1,"steps":4,"variableKey":"v"}""",
    "card" to """{"type":"card","elevation":2,"children":[],"action":{"type":"navigate","route":"home"}}""",
    "scaffold" to """{"type":"scaffold","body":{"type":"text","content":"a"}}""",
    "top_app_bar" to """{"type":"top_app_bar","title":{"type":"text","content":"Title"}}""",
    "conditional" to """{"type":"conditional","condition":"agree","ifTrue":{"type":"text","content":"a"}}""",
  )
}
