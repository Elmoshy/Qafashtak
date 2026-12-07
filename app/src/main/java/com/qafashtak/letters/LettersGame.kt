package com.qafashtak.letters

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Stop-style letters game. A random letter is drawn, every player answers the
 * same categories, and the first player to finish gets 10 points for each
 * correct category. The first player to reach 100 points wins.
 */
class LettersGame(val players: List<String>) {
    enum class Phase { READY, RACE, REVIEW, ROUND_OVER, FINISHED }

    val scores = mutableStateListOf<Int>().apply { repeat(players.size) { add(0) } }
    val selected = mutableStateListOf<Boolean>().apply { repeat(CATEGORIES.size) { add(false) } }

    var round by mutableIntStateOf(1)
        private set
    var letter by mutableStateOf(randomLetter())
        private set
    var firstPlayer by mutableStateOf<Int?>(null)
        private set
    var winner by mutableStateOf<Int?>(null)
        private set
    var phase by mutableStateOf(Phase.READY)
        private set

    fun beginRace() {
        if (phase == Phase.READY) phase = Phase.RACE
    }

    /** The host picks the player who shouted "stop" first. */
    fun selectFirst(player: Int) {
        if (phase != Phase.RACE || player !in players.indices) return
        firstPlayer = player
        clearSelection()
        phase = Phase.REVIEW
    }

    fun cancelSelection() {
        if (phase != Phase.REVIEW) return
        firstPlayer = null
        clearSelection()
        phase = Phase.RACE
    }

    fun toggle(index: Int) {
        if (phase == Phase.REVIEW && index in selected.indices) {
            selected[index] = !selected[index]
        }
    }

    fun award() {
        if (phase != Phase.REVIEW) return
        val player = firstPlayer ?: return
        scores[player] = scores[player] + selected.count { it } * POINT_PER_ANSWER

        if (scores[player] >= TARGET) {
            winner = player
            phase = Phase.FINISHED
        } else {
            phase = Phase.ROUND_OVER
        }
    }

    fun nextRound() {
        if (phase != Phase.ROUND_OVER) return
        round++
        letter = randomLetter()
        firstPlayer = null
        clearSelection()
        phase = Phase.READY
    }

    private fun clearSelection() {
        for (i in selected.indices) selected[i] = false
    }

    companion object {
        const val MIN_PLAYERS = 2
        const val TARGET = 100
        const val POINT_PER_ANSWER = 10

        val CATEGORIES = listOf(
            "جماد", "حيوان", "اسم بنت", "اسم ولد", "بلد",
            "عشبة", "أكلة", "مشروب"
        )

        val LETTERS = listOf(
            "أ", "ب", "ت", "ث", "ج", "ح", "خ", "د", "ذ", "ر", "ز", "س", "ش", "ص",
            "ض", "ط", "ظ", "ع", "غ", "ف", "ق", "ك", "ل", "م", "ن", "ه", "و", "ي"
        )

        fun randomLetter() = LETTERS.random()
    }
}
