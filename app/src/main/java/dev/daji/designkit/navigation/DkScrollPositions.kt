package dev.daji.designkit.navigation

import androidx.compose.runtime.saveable.listSaver

/**
 * Per-route scroll positions, saved together with the back stack.
 *
 * The values are `(firstVisibleItemIndex, firstVisibleItemScrollOffset)` for each route key.
 * Keeping them outside `DkScreen` is what lets an Activity recreate (language or theme change)
 * restore both the page and the exact scroll offset.
 */
class DkScrollPositions internal constructor(
    private val positions: MutableMap<String, Pair<Int, Int>> = mutableMapOf(),
) {
    operator fun get(key: String): Pair<Int, Int>? = positions[key]

    operator fun set(key: String, value: Pair<Int, Int>) {
        positions[key] = value
    }

    internal fun encode(): List<String> =
        positions.map { (key, value) -> "$key|${value.first}|${value.second}" }

    companion object {
        internal fun decode(encoded: List<String>): DkScrollPositions {
            val positions = mutableMapOf<String, Pair<Int, Int>>()
            encoded.forEach { line ->
                val parts = line.split('|')
                if (parts.size == 3) {
                    val index = parts[1].toIntOrNull() ?: return@forEach
                    val offset = parts[2].toIntOrNull() ?: return@forEach
                    if (parts[0].isNotBlank() && index >= 0 && offset >= 0) positions[parts[0]] = index to offset
                }
            }
            return DkScrollPositions(positions)
        }
    }
}

val DkScrollPositionsSaver = listSaver<DkScrollPositions, String>(
    save = { it.encode() },
    restore = { DkScrollPositions.decode(it) },
)
