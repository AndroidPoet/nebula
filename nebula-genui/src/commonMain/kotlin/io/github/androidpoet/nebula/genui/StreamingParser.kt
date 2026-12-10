package io.github.androidpoet.nebula.genui

import io.github.androidpoet.nebula.NebulaJson
import io.github.androidpoet.nebula.components.NebulaComponent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

/**
 * Turns a stream of raw JSON tokens into a stream of progressively-complete
 * [NebulaComponent] trees.
 *
 * Each incoming token is appended to a buffer, the buffer is repaired into the
 * largest valid JSON so far (see [repairToValidJson]) and decoded. A new tree is
 * emitted only when it differs from the previous one, so recomposition downstream
 * stays cheap. Repairing and decoding run on [Dispatchers.Default], off the UI thread.
 */
public fun Flow<String>.asNebulaTree(): Flow<NebulaComponent> = flow {
  val buffer = StringBuilder()
  var last: NebulaComponent? = null
  collect { token ->
    buffer.append(token)
    val repaired = repairToValidJson(buffer) ?: return@collect
    val tree = runCatching { NebulaJson.decodeFromString<NebulaComponent>(repaired) }.getOrNull()
    if (tree != null && tree != last) {
      last = tree
      emit(tree)
    }
  }
}.flowOn(Dispatchers.Default)

/**
 * Parses a single, possibly-incomplete JSON buffer into a [NebulaComponent], or
 * `null` if nothing renderable has arrived yet. Useful for tests and non-Flow callers.
 */
public fun parsePartialNebula(buffer: CharSequence): NebulaComponent? {
  val repaired = repairToValidJson(buffer) ?: return null
  return runCatching { NebulaJson.decodeFromString<NebulaComponent>(repaired) }.getOrNull()
}
