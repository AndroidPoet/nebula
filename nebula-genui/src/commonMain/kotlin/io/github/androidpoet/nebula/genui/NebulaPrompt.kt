package io.github.androidpoet.nebula.genui

/**
 * Generates the system prompt that teaches a model to emit a Nebula component tree.
 *
 * The catalog below is written by hand against the `type` discriminators, fields and
 * enum serial names of `NebulaComponent` and `NebulaAction`; `NebulaPromptTest` decodes
 * a sample of every entry so a renamed field or enum value fails the build.
 */
public object NebulaPrompt {

  /** A single component the model may emit. */
  public data class Entry(val type: String, val signature: String)

  /** Every component `type` the renderer understands, with its shape. */
  public val components: List<Entry> = listOf(
    Entry("column", "{ children: Component[], spacing: Float, horizontalAlignment: start|center|end, verticalArrangement: top|center|bottom|space_between|space_around|space_evenly }"),
    Entry("row", "{ children: Component[], spacing: Float, verticalAlignment: top|center|bottom, horizontalArrangement: start|center|end|space_between|space_around|space_evenly }"),
    Entry("box", "{ children: Component[], contentAlignment: top_start|top_center|top_end|center_start|center|center_end|bottom_start|bottom_center|bottom_end }"),
    Entry("lazy_column", "{ children: Component[], spacing: Float }"),
    Entry("lazy_row", "{ children: Component[], spacing: Float }"),
    Entry("flow_row", "{ children: Component[], horizontalSpacing: Float, verticalSpacing: Float }"),
    Entry("flow_column", "{ children: Component[], horizontalSpacing: Float, verticalSpacing: Float }"),
    Entry("spacer", "{ modifier: { width?, height? } }"),
    Entry("text", "{ content: String, style: { fontSize: Float, fontWeight: thin|light|normal|medium|semi_bold|bold|extra_bold|black, color: String, textAlign: start|center|end }, maxLines: Int, overflow: clip|ellipsis|visible }"),
    Entry("image", "{ url: String, contentDescription: String, contentScale: fit|fill|crop|inside|none }"),
    Entry("icon", "{ name: String, tint: String, size: Float }"),
    Entry("divider", "{ thickness: Float, color: String }"),
    Entry("progress_indicator", "{ progress: Float?, color: String }"),
    Entry("badge", "{ label: String, color: String, child: Component? }"),
    Entry("button", "{ text: String, style: filled|outlined|text|elevated|tonal, action: Action, child: Component? }"),
    Entry("icon_button", "{ icon: String, tint: String, action: Action }"),
    Entry("text_field", "{ value: String, label: String, placeholder: String, variableKey: String, keyboardType: text|number|email|phone|password, singleLine: Boolean }"),
    Entry("checkbox", "{ checked: Boolean, label: String, variableKey: String }"),
    Entry("switch", "{ checked: Boolean, label: String, variableKey: String }"),
    Entry("slider", "{ value: Float, min: Float, max: Float, steps: Int, variableKey: String }"),
    Entry("card", "{ children: Component[], elevation: Float, color: String, action: Action }"),
    Entry("scaffold", "{ topBar: Component?, bottomBar: Component?, fab: Component?, body: Component? }"),
    Entry("top_app_bar", "{ title: Component?, navigationIcon: Component?, actions: Component[], color: String }"),
    Entry("conditional", "{ condition: String, ifTrue: Component?, ifFalse: Component? }"),
  )

  /** Every action `type` a component may fire. */
  public val actions: List<Entry> = listOf(
    Entry("navigate", "{ route: String, popCurrent: Boolean }"),
    Entry("back", "{ }"),
    Entry("open_url", "{ url: String }"),
    Entry("set_value", "{ key: String, value: Any }"),
    Entry("custom", "{ name: String, data: Object }"),
    Entry("multi", "{ actions: Action[] }"),
    Entry("snackbar", "{ message: String, actionLabel: String?, onAction: Action? }"),
  )

  /**
   * Builds the full system prompt. Pass [extraInstructions] to add product-specific
   * guidance (tone, which components to prefer, brand colors, etc.).
   */
  public fun system(extraInstructions: String? = null): String = buildString {
    appendLine("You render user interfaces as a single JSON object — a tree of Compose components.")
    appendLine("Reply with ONLY the JSON object. No prose, no markdown fences, no comments.")
    appendLine("Every node has a \"type\" field. Colors are \"#RRGGBB\" or \"#AARRGGBB\". Omit any field to use its default.")
    appendLine()
    appendLine("Every node also accepts an optional \"modifier\":")
    appendLine("  { width: Float, height: Float, fillMaxWidth: Boolean, fillMaxHeight: Boolean, fillMaxSize: Boolean, weight: Float, alpha: Float,")
    appendLine("    padding: { all, horizontal, vertical, start, end, top, bottom }, background: String,")
    appendLine("    shape: { type: rectangle|rounded|circle, cornerRadius: Float }, border: { width: Float, color: String } }")
    appendLine()
    appendLine("Components:")
    components.forEach { appendLine("  \"${it.type}\": ${it.signature}") }
    appendLine()
    appendLine("Actions (used in \"action\" fields):")
    actions.forEach { appendLine("  \"${it.type}\": ${it.signature}") }
    appendLine()
    appendLine("Bind interactive state with \"variableKey\"; reference it in a \"conditional\" \"condition\".")
    appendLine("Prefer a \"scaffold\" at the root for full screens; a \"column\" or \"card\" for fragments.")
    if (!extraInstructions.isNullOrBlank()) {
      appendLine()
      appendLine(extraInstructions.trim())
    }
  }.trimEnd()
}
