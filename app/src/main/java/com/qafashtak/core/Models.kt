package com.qafashtak.core

enum class Difficulty(val label: String) { EASY("سهل"), MEDIUM("متوسط"), HARD("صعب") }
enum class GameType(val title: String) {
    SPY("الجاسوس"),
    QAREBT("قربت"),
    ACTING("التمثيل"),
    LETTERS("الحروف"),
    DICE("الزهر")
}
data class Word(val text: String, val category: String, val difficulty: Difficulty)

/** a word the user added from inside the app */
data class CustomWord(val game: GameType, val word: Word)
