package com.qafashtak.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qafashtak.core.Difficulty
import com.qafashtak.settings.Alerts
import com.qafashtak.settings.Prefs
import com.qafashtak.spy.SpyGame
import com.qafashtak.wordbank.WordBank
import kotlinx.coroutines.delay

private val tileColors = listOf(0xFF8E3B2F, 0xFF7A6A1F, 0xFF8C2F4A, 0xFF5B3A9E, 0xFF2E7D4F, 0xFF2F6FA8).map { Color(it) }

private fun catEmoji(c: String) = when (c) {
    "أماكن" -> "📍"; "أكلات" -> "🍲"; "حيوانات" -> "🦁"
    "مهن" -> "👷"; "أجهزة وأدوات" -> "🔧"; "رياضة" -> "⚽"; else -> "🎲"
}

@Composable
private fun CategoryTile(name: String, color: Color, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier.height(100.dp).clip(shape).background(color)
            .border(if (selected) 3.dp else 1.dp, if (selected) Gold else Color(0x33FFFFFF), shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(catEmoji(name), fontSize = 30.sp)
            Text(name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun SpyConfigScreen(players: List<String>, onStart: (SpyGame) -> Unit) {
    val cats = remember { WordBank.spyCategories() }
    val maxSpies = SpyGame.maxSpies(players.size)
    var cat by remember {
        val saved = Prefs.getString("spy_cat", "")
        mutableStateOf(if (saved in cats) saved else cats.first())
    }
    var diff by remember { mutableStateOf(Difficulty.entries[Prefs.getInt("spy_diff", 0).coerceIn(0, 2)]) }
    var spies by remember { mutableIntStateOf(Prefs.getInt("spy_spies", 1).coerceIn(1, maxSpies)) }
    var timer by remember { mutableIntStateOf(Prefs.getInt("spy_timer", 0)) }
    Page("إعداد الجاسوس") {
        Text("عدد اللاعبين ${players.size}", fontSize = 18.sp)
        Stepper("عدد الجواسيس", spies, 1, maxSpies) { spies = it }
        Text("بنك الكلمات", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Gold)
        cats.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { c ->
                    val idx = cats.indexOf(c)
                    CategoryTile(c, tileColors[idx % tileColors.size], c == cat, Modifier.weight(1f)) { cat = c }
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        ChipRow("الصعوبة", Difficulty.entries, diff, { it.label }) { diff = it }
        ChipRow("مؤقت النقاش", listOf(0, 3, 5, 8), timer, { if (it == 0) "بدون" else "$it دقايق" }) { timer = it }
        Spacer(Modifier.height(4.dp))
        Big("ابدأ") {
            Prefs.putString("spy_cat", cat); Prefs.putInt("spy_diff", diff.ordinal)
            Prefs.putInt("spy_spies", spies); Prefs.putInt("spy_timer", timer)
            onStart(SpyGame(players, spies, WordBank.pickSpy(cat, diff), timer * 60))
        }
    }
}

@Composable
fun SpyRevealScreen(g: SpyGame, onDone: () -> Unit) {
    val ctx = LocalContext.current
    var i by remember { mutableIntStateOf(0) }
    var shown by remember { mutableStateOf(false) }
    var revealed by remember { mutableStateOf(false) }
    val idx = g.order[i]
    Page("توزيع الأدوار") {
        if (!shown) PassGate(g.players[idx]) { shown = true; revealed = false }
        else {
            key(i) {
                ScratchCard(onRevealed = { revealed = true; Alerts.buzz(ctx, 60) }) {
                    if (g.isSpy(idx)) {
                        Text("انت الجاسوس 🕵️", fontSize = 32.sp, fontWeight = FontWeight.Black, color = Red)
                        val others = g.spyNames().filter { it != g.players[idx] }
                        if (others.isNotEmpty()) Text("الجواسيس معاك: ${others.joinToString(" و ")}", fontSize = 18.sp, textAlign = TextAlign.Center)
                    } else {
                        Text("الكلمة السرية", fontSize = 18.sp)
                        Text(g.word.text, fontSize = 44.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
                    }
                }
            }
            Big("خلاص حفظت", enabled = revealed) {
                shown = false
                if (i + 1 < g.players.size) i++ else onDone()
            }
        }
    }
}

@Composable
fun SpyDiscussScreen(g: SpyGame, note: String, onVote: () -> Unit) {
    val ctx = LocalContext.current
    val countdown = g.discussSecs > 0
    var secs by remember { mutableIntStateOf(if (countdown) g.discussSecs else 0) }
    val starter = remember { g.active.random() }
    val shownOrder = remember { g.active.toList().shuffled() }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            if (countdown) {
                if (secs > 0) { secs--; if (secs == 0) Alerts.timeUp(ctx) }
            } else secs++
        }
    }
    val time = "%02d:%02d".format(secs / 60, secs % 60)
    Page("لوحة اللعبة") {
        if (note.isNotEmpty())
            Text(note, fontSize = 18.sp, color = Gold, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            WordCard(Modifier.padding(top = 20.dp)) {
                Spacer(Modifier.height(10.dp))
                Text("النقاش شغال", fontSize = 34.sp, fontWeight = FontWeight.Black)
                Text("اللي يبدأ الأسئلة: ${g.players[starter]}", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Orange, textAlign = TextAlign.Center)
                Text("اسألوا بعض براحتكم وحاولوا تقفشوا الجاسوس", fontSize = 16.sp, textAlign = TextAlign.Center)
                if (countdown && secs == 0) Text("⏰ الوقت خلص نصوّتوا", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Red)
                else Text("⏱ $time", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Red)
                Text(shownOrder.joinToString("  •  ") { g.players[it] }, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            }
            Box(Modifier.background(Red, RoundedCornerShape(50)).padding(horizontal = 24.dp, vertical = 4.dp)) {
                Text("${g.active.size}", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color.White)
            }
        }
        Big("قفشنا الجاسوس! نصوّت", container = Green, content = Color.White) { onVote() }
    }
}

private fun resolveVote(g: SpyGame, votes: List<Int>): Screen {
    val t = g.tally(votes)
        ?: return Screen.SpyDiscuss(g, "الأصوات اتعادلت ومحدش اتقفش كملوا نقاش")
    if (g.isSpy(t)) return Screen.SpyGuess(g, t)
    g.removeCivilian(t)
    return if (g.spiesWin())
        Screen.Result("الجواسيس كسبوا 🕵️", "${g.players[t]} اتقفش وطلع مدني والجواسيس بقوا أغلبية\nالكلمة كانت ${g.word.text}", Screen.SpyConfig(g.players))
    else Screen.SpyDiscuss(g, "${g.players[t]} اتقفش وطلع مدني كملوا نقاش")
}

@Composable
fun SpyVoteScreen(g: SpyGame, onFinish: (Screen) -> Unit) {
    val voters = remember { g.active.toList().shuffled() }
    val votes = remember { mutableListOf<Int>() }
    var pos by remember { mutableIntStateOf(0) }
    var ready by remember { mutableStateOf(false) }
    val voter = voters[pos]
    Page("التصويت السري") {
        if (!ready) PassGate(g.players[voter]) { ready = true }
        else {
            Text("شاكك في مين", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            val targets = remember(voter) { voters.filter { it != voter }.shuffled() }
            targets.forEach { t ->
                Big(g.players[t]) {
                    votes.add(t)
                    ready = false
                    if (pos + 1 < voters.size) pos++ else onFinish(resolveVote(g, votes))
                }
            }
        }
    }
}

@Composable
fun SpyGuessScreen(g: SpyGame, spy: Int, onFinish: (Screen) -> Unit) {
    var guess by remember { mutableStateOf("") }
    Page("فرصة أخيرة") {
        Text("${g.players[spy]} اتقفش وطلع جاسوس", fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text("لازم يخمّن الكلمة السرية", fontSize = 18.sp)
        OutlinedTextField(guess, { guess = it }, Modifier.fillMaxWidth(), label = { Text("الكلمة") }, singleLine = true)
        Big("تأكيد", enabled = guess.isNotBlank()) {
            val ok = SpyGame.normalize(guess) == SpyGame.normalize(g.word.text)
            onFinish(
                if (ok) Screen.Result("الجاسوس كسب 🕵️", "${g.players[spy]} خمّن الكلمة صح وهي ${g.word.text}", Screen.SpyConfig(g.players))
                else Screen.Result("المدنيين كسبوا 🎉", "التخمين غلط والكلمة كانت ${g.word.text}", Screen.SpyConfig(g.players))
            )
        }
    }
}
