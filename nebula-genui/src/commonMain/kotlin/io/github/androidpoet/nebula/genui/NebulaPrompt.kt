package io.github.androidpoet.nebula.genui

/**
 * Generates the system prompt that teaches a model to emit a Nebula component tree.
 *
 * The catalog below mirrors the `type` discriminators and fields of
 * `NebulaComponent` and `NebulaAction`, so the prompt and the renderer never drift.
 */
public object NebulaPrompt {

  /** A single component the model may emit. */
  public data class Entry(val type: String, val signature: String)

  /** Every component `type` the renderer understands, with its shape. */
  public val components: List<Entry> = listOf(
    Entry("column", "{ children: Component[], spacing: Float, horizontalAlignment: Start|CenterHorizontally|End, verticalArrangement: Top|Center|Bottom|SpaceBetween|SpaceAround|SpaceEvenly }"),
    Entry("row", "{ children: Component[], spacing: Float, verticalAlignment: Top|CenterVertically|Bottom, horizontalArrangement: Start|Center|End|SpaceBetween|SpaceAround|SpaceEvenly }"),
    Entry("box", "{ children: Component[], contentAlignment: TopStart|Center|BottomEnd|... }"),
    Entry("lazy_column", "{ children: Component[], spacing: Float }"),
    Entry("lazy_row", "{ children: Component[], spacing: Float }"),
    Entry("flow_row", "{ children: Component[], horizontalSpacing: Float, verticalSpacing: Float }"),
    Entry("flow_column", "{ children: Component[], horizontalSpacing: Float, verticalSpacing: Float }"),
    Entry("spacer", "{ modifier: { width?, height? } }"),
    Entry("text", "{ content: String, style: { fontSize, fontWeight, color, textAlign }, maxLines: Int, overflow: Clip|Ellipsis|Visible }"),
    Entry("image", "{ url: String, contentDescription: String, contentScale: Fit|Crop|FillBounds|... }"),
    Entry("icon", "{ name: String, tint: String, size: Float }"),
    Entry("divider", "{ thickness: Float, color: String }"),
    Entry("progress_indicator", "{ type: Circular|Linear, progress: Float? }"),
    Entry("badge", "{ label: String, color: String, child: Component? }"),
    Entry("button", "{ text: String, style: Filled|Outlined|Text|Elevated|Tonal, action: Action, child: Component? }"),
    Entry("icon_button", "{ icon: String, tint: String, action: Action }"),
    Entry("text_field", "{ value: String, label: String, placeholder: String, variableKey: String, keyboardType: Text|Number|Email|Password, singleLine: Boolean }"),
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
    appendLine("  { width, height, fillMaxWidth, fillMaxHeight, padding, paddingHorizontal, paddingVertical, background, cornerRadius, weight, alpha }")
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
