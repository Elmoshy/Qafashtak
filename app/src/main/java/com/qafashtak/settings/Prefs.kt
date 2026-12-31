package com.qafashtak.settings

import android.content.Context
import android.content.SharedPreferences
import com.qafashtak.core.CustomWord
import com.qafashtak.core.Difficulty
import com.qafashtak.core.GameType
import com.qafashtak.core.Word

/** tiny local storage: player names, last game settings and custom words */
object Prefs {
    private var sp: SharedPreferences? = null

    fun init(ctx: Context) {
        if (sp == null) sp = ctx.applicationContext.getSharedPreferences("qafashtak", Context.MODE_PRIVATE)
    }

    fun getInt(key: String, def: Int): Int = sp?.getInt(key, def) ?: def
    fun putInt(key: String, v: Int) { sp?.edit()?.putInt(key, v)?.apply() }
    fun getString(key: String, def: String): String = sp?.getString(key, def) ?: def
    fun putString(key: String, v: String) { sp?.edit()?.putString(key, v)?.apply() }

    fun loadNames(): List<String> {
        val raw = getString("names", "")
        return if (raw.isEmpty()) emptyList() else raw.split("\n")
    }

    fun saveNames(names: List<String>) = putString("names", names.joinToString("\n"))

    fun loadAvatars(): List<Int> {
        val raw = getString("avatars", "")
        if (raw.isEmpty()) return emptyList()
        return raw.split(",").mapNotNull { it.trim().toIntOrNull() }
    }

    fun saveAvatars(list: List<Int>) = putString("avatars", list.joinToString(","))

    // line format: GAME|DIFFICULTY|category|text
    fun loadCustom(): List<CustomWord> = getString("custom_words", "").split("\n").mapNotNull { line ->
        val p = line.split("|")
        if (p.size < 4) return@mapNotNull null
        try {
            CustomWord(GameType.valueOf(p[0]), Word(p.drop(3).joinToString("|"), p[2], Difficulty.valueOf(p[1])))
        } catch (e: Exception) { null }
    }

    fun saveCustom(list: List<CustomWord>) = putString(
        "custom_words",
        list.joinToString("\n") { "${it.game.name}|${it.word.difficulty.name}|${it.word.category}|${it.word.text}" }
    )
}
