package com.qafashtak.letters

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * A random judge picks a random letter. Every other player says their answers
 * for the five categories, and the judge marks the correct ones. First player
 * to the target score wins.
 */
class LettersGame(val players: List<String>) {
    enum class Phase { INTRO, TURN, ROUND_OVER, FINISHED }

    val scores = mutableStateListOf<Int>().apply { repeat(players.size) { add(0) } }
    val selected = mutableStateListOf<Boolean>().apply { repeat(CATEGORIES.size) { add(false) } }
    val turnOrder = mutableStateListOf<Int>()

    var round by mutableIntStateOf(1)
        private set
    var judge by mutableIntStateOf(players.indices.random())
        private set
    var letter by mutableStateOf(randomLetter())
        private set
    var turn by mutableIntStateOf(0)
        private set
    var winner by mutableStateOf<Int?>(null)
        private set
    var phase by mutableStateOf(Phase.INTRO)
        private set

    init { setupRound() }

    fun currentPlayer(): Int = turnOrder[turn]

    fun beginTurn() {
        if (phase != Phase.INTRO) return
        clearSelection()
        phase = Phase.TURN
    }

    fun toggle(index: Int) {
        if (phase == Phase.TURN && index in selected.indices) {
            selected[index] = !selected[index]
        }
    }

    fun award() {
        if (phase != Phase.TURN) return
        val player = currentPlayer()
        scores[player] = scores[player] + selected.count { it }

        if (scores[player] >= TARGET) {
            winner = player
            phase = Phase.FINISHED
            return
        }

        if (turn + 1 < turnOrder.size) {
            turn++
            clearSelection()
        } else {
            phase = Phase.ROUND_OVER
        }
    }

    fun nextRound() {
        if (phase != Phase.ROUND_OVER) return
        round++
        judge = players.indices.filter { it != judge }.random()
        setupRound()
    }

    private fun setupRound() {
        letter = randomLetter()
        turnOrder.clear()
        turnOrder.addAll(players.indices.filter { it != judge }.shuffled())
        turn = 0
        clearSelection()
        phase = Phase.INTRO
    }

    private fun clearSelection() {
        for (i in selected.indices) selected[i] = false
    }

    companion object {
        const val MIN_PLAYERS = 3
        const val TARGET = 10
        val CATEGORIES = listOf("جماد", "حيوان", "اسم بنت", "اسم ولد", "بلد")

        private val LETTERS = listOf(
            "أ", "ب", "ت", "ث", "ج", "ح", "خ", "د", "ذ", "ر", "ز", "س", "ش", "ص",
            "ض", "ط", "ظ", "ع", "غ", "ف", "ق", "ك", "ل", "م", "ن", "ه", "و", "ي"
        )

        private fun randomLetter() = LETTERS.random()
    }
}
