package io.github.androidpoet.nebula.genui

/**
 * Repairs a prefix of a streaming JSON document into the largest valid JSON it can.
 *
 * As an LLM emits a component tree token by token, the buffer is almost never a
 * complete document. [repairToValidJson] finds the last position that forms a
 * complete value and appends the closers needed to make everything up to that
 * point parseable. Anything after that point — a dangling `,`, a half-typed key,
 * a number still being written — is dropped and reappears on the next token.
 *
 * Returns `null` when nothing complete has arrived yet.
 */
public fun repairToValidJson(raw: CharSequence): String? {
  // Object frame states.
  val sEmpty = 0        // "{" — closeable as {}
  val sExpectColon = 2  // read a key, waiting for ':'
  val sExpectValue = 3  // read ':', waiting for a value
  val sAfterValue = 4   // read a value — closeable
  val sExpectKey = 5    // read ',', waiting for the next key
  // Array frames reuse sEmpty (0), sAfterValue (4, after element) and sExpectKey (5, after ',').

  val types = ArrayDeque<Boolean>() // true = object, false = array
  val states = ArrayDeque<Int>()

  var inString = false
  var escaped = false
  var stringIsKey = false
  var inScalar = false

  var safeLen = -1
  var safeClosers = ""

  fun closersForStack(): String {
    val sb = StringBuilder(types.size)
    for (i in types.indices.reversed()) sb.append(if (types[i]) '}' else ']')
    return sb.toString()
  }

  fun markSafe(endExclusive: Int) {
    safeLen = endExclusive
    safeClosers = closersForStack()
  }

  fun topCloseable(): Boolean {
    val s = states.lastOrNull() ?: return types.isEmpty()
    return s == sEmpty || s == sAfterValue
  }

  fun endScalar(endExclusive: Int) {
    if (!inScalar) return
    inScalar = false
    if (states.isNotEmpty()) states[states.size - 1] = sAfterValue
    if (topCloseable()) markSafe(endExclusive)
  }

  for (i in raw.indices) {
    val c = raw[i]

    if (inString) {
      when {
        escaped -> escaped = false
        c == '\\' -> escaped = true
        c == '"' -> {
          inString = false
          if (states.isNotEmpty()) {
            states[states.size - 1] = if (stringIsKey) sExpectColon else sAfterValue
          }
          if (!stringIsKey && topCloseable()) markSafe(i + 1)
        }
      }
      continue
    }

    when (c) {
      '"' -> {
        endScalar(i)
        val topIsObject = types.lastOrNull() == true
        val topState = states.lastOrNull()
        stringIsKey = topIsObject && (topState == sEmpty || topState == sExpectKey)
        inString = true
      }

      '{', '[' -> {
        endScalar(i)
        types.addLast(c == '{')
        states.addLast(sEmpty)
        markSafe(i + 1)
      }

      '}', ']' -> {
        endScalar(i)
        if (types.isNotEmpty()) {
          types.removeLast()
          states.removeLast()
          if (states.isNotEmpty()) states[states.size - 1] = sAfterValue
        }
        if (topCloseable()) markSafe(i + 1)
      }

      ':' -> if (states.isNotEmpty()) states[states.size - 1] = sExpectValue

      ',' -> {
        endScalar(i)
        if (states.isNotEmpty()) states[states.size - 1] = sExpectKey
      }

      ' ', '\t', '\n', '\r' -> endScalar(i)

      else -> if (!inScalar) inScalar = true
    }
  }

  if (safeLen <= 0) return null
  return raw.subSequence(0, safeLen).toString() + safeClosers
}
