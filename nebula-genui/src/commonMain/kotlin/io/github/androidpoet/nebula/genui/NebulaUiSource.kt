package io.github.androidpoet.nebula.genui

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * A provider of streamed UI JSON. Bring your own model: adapt any LLM's token
 * stream (OpenAI, Claude, a local model, an SSE endpoint) into a [Flow] of raw
 * JSON fragments. Nebula stays provider-agnostic — it only consumes tokens.
 *
 * ```kotlin
 * val source = NebulaUiSource { system, user ->
 *   openAi.streamChat(system, user).map { it.delta } // your client
 * }
 * ```
 */
public fun interface NebulaUiSource {
  /** Streams JSON tokens for [userMessage], guided by [systemPrompt]. */
  public fun stream(systemPrompt: String, userMessage: String): Flow<String>
}

/**
 * A [NebulaUiSource] backed by a fixed JSON string, emitted in fixed-size chunks.
 * Drives previews, samples and tests without a network or model.
 */
public class MockNebulaUiSource(
  private val json: String,
  private val chunkSize: Int = 12,
) : NebulaUiSource {
  override fun stream(systemPrompt: String, userMessage: String): Flow<String> = flow {
    var index = 0
    while (index < json.length) {
      val end = minOf(index + chunkSize, json.length)
      emit(json.substring(index, end))
      index = end
    }
  }
}
