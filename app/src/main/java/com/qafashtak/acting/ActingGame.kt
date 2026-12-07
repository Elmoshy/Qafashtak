package com.qafashtak.acting

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.qafashtak.core.Word
import com.qafashtak.wordbank.WordBank
import kotlin.random.Random

/**
 * Two random teams, three rounds each. One team acts, the other holds the
 * phone and counts the attempts. A team scores when its word is guessed
 * before the attempts run out.
 */
class ActingGame(val players: List<String>, val questionsPerRound: Int) {
    enum class Phase { READY, REVEAL, PLAY, ROUND_OVER, FINISHED }

    var teams by mutableStateOf(splitTeams())
        private set

    val scores = mutableStateListOf(0, 0)
    val played = mutableStateListOf(0, 0)

    var round by mutableIntStateOf(0)
        private set
    var turnTeam by mutableIntStateOf(0)
        private set
    var word by mutableStateOf<Word?>(null)
        private set
    var attemptsLeft by mutableIntStateOf(questionsPerRound)
        private set
    var roundWon by mutableStateOf<Boolean?>(null)
        private set
    var phase by mutableStateOf(Phase.READY)
        private set

    fun teamName(team: Int) = if (team == 0) "الفريق الأزرق" else "الفريق الأحمر"

    fun teamPlayers(team: Int): List<String> = teams[team].map { players[it] }

    fun winner(): Int? = when {
        scores[0] > scores[1] -> 0
        scores[1] > scores[0] -> 1
        else -> null
    }

    fun startRound() {
        if (phase != Phase.READY) return
        word = WordBank.pickActing()
        attemptsLeft = questionsPerRound
        roundWon = null
        phase = Phase.REVEAL
    }

    fun showToController() {
        if (phase == Phase.REVEAL) phase = Phase.PLAY
    }

    fun guessed() {
        if (phase != Phase.PLAY) return
        scores[turnTeam]++
        finishRound(true)
    }

    fun skip() {
        if (phase != Phase.PLAY) return
        if (attemptsLeft > 0) attemptsLeft--
        if (attemptsLeft <= 0) finishRound(false)
    }

    fun nextRound() {
        if (phase != Phase.ROUND_OVER) return
        word = null
        attemptsLeft = questionsPerRound
        roundWon = null
        turnTeam = round % 2
        phase = Phase.READY
    }

    private fun finishRound(won: Boolean) {
        roundWon = won
        played[turnTeam]++
        round++
        phase = if (round >= TOTAL_ROUNDS) Phase.FINISHED else Phase.ROUND_OVER
    }

    /** Shuffle every player once, then split into two teams. */
    private fun splitTeams(): List<List<Int>> {
        val order = players.indices.shuffled()
        val half = order.size / 2
        val a = order.take(half)
        val b = order.drop(half)
        // with an odd player count the extra player joins a random team
        return if (a.size == b.size || Random.nextBoolean()) listOf(a, b) else listOf(b, a)
    }

    /** Redraw the teams before the first round starts. */
    fun reshuffleTeams() {
        if (round == 0 && phase == Phase.READY) teams = splitTeams()
    }

    companion object {
        const val MIN_PLAYERS = 2
        const val TOTAL_ROUNDS = 6
    }
}
