package com.qafashtak.letters

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Stop-style letters game. Every round draws one random question made of a
 * category and a letter. All players race to answer it, the host taps the
 * first correct player, and that player scores 10 points. First to 100 wins.
 */
class LettersGame(val players: List<String>) {
    enum class Phase { READY, RACE, FINISHED }

    val scores = mutableStateListOf<Int>().apply { repeat(players.size) { add(0) } }

    var round by mutableIntStateOf(1)
        private set
    var category by mutableStateOf(randomCategory())
        private set
    var letter by mutableStateOf(randomLetter())
        private set
    var judge by mutableIntStateOf(players.indices.random())
        private set
    var lastScorer by mutableStateOf<Int?>(null)
        private set
    var lastPoints by mutableIntStateOf(0)
        private set
    var winner by mutableStateOf<Int?>(null)
        private set
    var phase by mutableStateOf(Phase.READY)
        private set

    fun beginRace() {
        if (phase == Phase.READY) phase = Phase.RACE
    }

    /** The host taps the player who answered the current question first. */
    fun score(player: Int) {
        if (phase != Phase.RACE || player !in players.indices || player == judge) return

        scores[player] = scores[player] + POINT_PER_ANSWER
        lastScorer = player
        lastPoints = POINT_PER_ANSWER

        if (scores[player] >= TARGET) {
            winner = player
            phase = Phase.FINISHED
        } else {
            round++
            category = nextCategory(category)
            letter = nextLetter(letter)
            judge = nextJudge(judge)
            phase = Phase.READY
        }
    }

    private fun nextJudge(current: Int): Int =
        players.indices.filter { it != current }.random()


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

        fun randomCategory() = CATEGORIES.random()
        fun randomLetter() = LETTERS.random()

        // never repeat the same category or letter twice in a row
        private fun nextCategory(current: String): String =
            CATEGORIES.filter { it != current }.random()

        private fun nextLetter(current: String): String =
            LETTERS.filter { it != current }.random()
    }
}
