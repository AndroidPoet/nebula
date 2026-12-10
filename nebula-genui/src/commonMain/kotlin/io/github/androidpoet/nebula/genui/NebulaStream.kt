package io.github.androidpoet.nebula.genui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import io.github.androidpoet.nebula.Nebula
import io.github.androidpoet.nebula.components.NebulaAction
import io.github.androidpoet.nebula.components.NebulaComponent
import io.github.androidpoet.nebula.renderer.NebulaRegistry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch

/**
 * Renders a UI that streams in from an LLM, filling in as tokens arrive.
 *
 * The partial tree is rendered on every meaningful update, so the user watches the
 * screen assemble itself. When [tokens] is exhausted the final, complete tree remains.
 *
 * @param tokens raw JSON fragments from your model (see [NebulaUiSource]).
 * @param onError invoked if the stream fails; the last good tree stays on screen.
 */
@Composable
public fun NebulaStream(
  tokens: Flow<String>,
  registry: NebulaRegistry = remember { NebulaRegistry() },
  imageLoader: (@Composable (url: String, contentDescription: String?, modifier: Modifier) -> Unit)? = null,
  onAction: ((NebulaAction) -> Unit)? = null,
  onError: ((Throwable) -> Unit)? = null,
) {
  val tree by produceState<NebulaComponent?>(initialValue = null, tokens) {
    tokens.asNebulaTree()
      .catch { onError?.invoke(it) }
      .collect { value = it }
  }

  tree?.let {
    Nebula(
      component = it,
      registry = registry,
      imageLoader = imageLoader,
      onAction = onAction,
    )
  }
}

/**
 * Renders streamed UI from a [NebulaUiSource], prompting it with [NebulaPrompt.system]
 * plus any [extraInstructions].
 */
@Composable
public fun NebulaStream(
  source: NebulaUiSource,
  userMessage: String,
  extraInstructions: String? = null,
  registry: NebulaRegistry = remember { NebulaRegistry() },
  imageLoader: (@Composable (url: String, contentDescription: String?, modifier: Modifier) -> Unit)? = null,
  onAction: ((NebulaAction) -> Unit)? = null,
  onError: ((Throwable) -> Unit)? = null,
) {
  val prompt = remember(extraInstructions) { NebulaPrompt.system(extraInstructions) }
  val tokens = remember(source, prompt, userMessage) { source.stream(prompt, userMessage) }
  NebulaStream(
    tokens = tokens,
    registry = registry,
    imageLoader = imageLoader,
    onAction = onAction,
    onError = onError,
  )
}
