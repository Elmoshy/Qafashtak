package com.qafashtak.spy

import androidx.compose.runtime.mutableStateListOf
import com.qafashtak.core.Word

class SpyGame(val players: List<String>, spyCount: Int, val word: Word, val discussSecs: Int = 0) {
    val spies: Set<Int> = players.indices.shuffled().take(spyCount).toSet()
    /** shuffled so the typing order never tells who is who */
    val order: List<Int> = players.indices.shuffled()
    val active = mutableStateListOf<Int>().apply { addAll(players.indices) }

    fun isSpy(i: Int) = i in spies
    fun spyNames() = spies.map { players[it] }

    /** player with the strictly highest votes or null on tie */
    fun tally(votes: List<Int>): Int? {
        val counts = votes.groupingBy { it }.eachCount()
        val max = counts.values.max()
        val top = counts.filter { it.value == max }.keys
        return if (top.size == 1) top.first() else null
    }

    fun removeCivilian(i: Int) { active.remove(i) }

    fun spiesWin(): Boolean {
        val s = active.count { it in spies }
        return s >= active.size - s
    }

    companion object {
        const val MIN_PLAYERS = 3
        fun maxSpies(n: Int) = maxOf(1, (n - 1) / 2)
        fun normalize(s: String) = s.trim()
            .replace("أ", "ا").replace("إ", "ا").replace("آ", "ا")
            .replace("ة", "ه").replace("ى", "ي")
    }
}
