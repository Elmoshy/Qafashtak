package com.qafashtak.qarebt

import androidx.compose.runtime.mutableStateListOf
import com.qafashtak.core.Word

class QarebtGame(val players: List<String>, val perPlayer: Int, val word: Word) {
    val owner: Int = players.indices.random()
    val left = mutableStateListOf<Int>().apply {
        players.indices.forEach { add(if (it == owner) 0 else perPlayer) }
    }

    val order: List<Int> = players.indices.filter { it != owner }.shuffled()
    val history = mutableStateListOf<Int>()

    fun use(i: Int) {
        if (left[i] > 0) { left[i] = left[i] - 1; history.add(i) }
    }

    fun undo() {
        if (history.isNotEmpty()) {
            val i = history.removeAt(history.lastIndex)
            left[i] = left[i] + 1
        }
    }
    fun exhausted() = left.all { it == 0 }

    companion object { const val MIN_PLAYERS = 2 }
}
