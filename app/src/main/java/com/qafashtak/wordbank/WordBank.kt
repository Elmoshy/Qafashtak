package com.qafashtak.wordbank

import android.content.Context
import com.qafashtak.core.CustomWord
import com.qafashtak.core.Difficulty
import com.qafashtak.core.GameType
import com.qafashtak.settings.Prefs
import com.qafashtak.core.Word
import org.json.JSONArray

object WordBank {
    private var spyBase: List<Word> = emptyList()
    private var qarBase: List<Word> = emptyList()
    private var actingBase: List<Word> = emptyList()
    private var spyExtra: List<Word> = emptyList()
    private var qarExtra: List<Word> = emptyList()
    private var actingExtra: List<Word> = emptyList()
    private val spy get() = spyBase + spyExtra
    private val qar get() = qarBase + qarExtra
    private val acting get() = actingBase + actingExtra
    private val used = mutableSetOf<String>()
    private val usedActing = mutableSetOf<String>()

    fun load(ctx: Context) {
        if (spyBase.isNotEmpty()) return
        spyBase = read(ctx, "spy_words.json")
        qarBase = read(ctx, "qarebt_words.json")
        actingBase = read(ctx, "acting_words.json")
        setCustom(Prefs.loadCustom())
    }

    fun setCustom(list: List<CustomWord>) {
        spyExtra = list.filter { it.game == GameType.SPY }.map { it.word }
        qarExtra = list.filter { it.game == GameType.QAREBT }.map { it.word }
        actingExtra = list.filter { it.game == GameType.ACTING }.map { it.word }
    }

    private fun read(ctx: Context, name: String): List<Word> {
        val arr = JSONArray(ctx.assets.open(name).bufferedReader().use { it.readText() })
        return List(arr.length()) {
            val o = arr.getJSONObject(it)
            Word(o.getString("w"), o.getString("c"), Difficulty.valueOf(o.getString("d")))
        }
    }

    fun spyCategories(): List<String> = spy.map { it.category }.distinct()

    fun pickSpy(cat: String, diff: Difficulty): Word {
        val inCat = spy.filter { it.category == cat }
        return pick(inCat.filter { it.difficulty == diff }.ifEmpty { inCat })
    }

    fun pickQarebt(diff: Difficulty): Word =
        pick(qar.filter { it.difficulty == diff }.ifEmpty { qar })

    fun pickActing(): Word = pick(acting, usedActing)

    // no repeats inside a session; a pool that runs out resets
    private fun pick(pool: List<Word>, usedSet: MutableSet<String> = used): Word {
        var fresh = pool.filter { it.text !in usedSet }
        if (fresh.isEmpty()) {
            usedSet.removeAll(pool.map { it.text }.toSet())
            fresh = pool
        }
        val w = fresh.random()
        usedSet.add(w.text)
        return w
    }
}
