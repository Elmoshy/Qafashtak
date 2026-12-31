package com.qafashtak.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qafashtak.R
import com.qafashtak.core.Difficulty
import com.qafashtak.settings.Alerts
import com.qafashtak.settings.Prefs
import com.qafashtak.spy.SpyGame
import com.qafashtak.wordbank.WordBank
import kotlinx.coroutines.delay

private val catColors = listOf(Color(0xFF4B2E83), Color(0xFFA03A5A), Color(0xFF1F6B4F), Color(0xFF6B2A8C), Color(0xFF1D5A7A), Color(0xFF8A4B22))

private fun avatarFor(i: Int): Int = Prefs.loadAvatars().getOrElse(i) { i % AVATAR_COUNT }

private fun catIcon(c: String) = when {
    c.contains("مكان") -> R.drawable.ic_cat_places
    c.contains("اكل") || c.contains("أكل") -> R.drawable.ic_cat_food
    c.contains("حيوان") -> R.drawable.ic_cat_animals
    c.contains("مهن") -> R.drawable.ic_cat_jobs
    c.contains("جهاز") || c.contains("أجهزة") || c.contains("اجهزة") || c.contains("أدوات") -> R.drawable.ic_cat_devices
    c.contains("رياض") -> R.drawable.ic_cat_sports
    else -> R.drawable.ic_cat_generic
}

@Composable
private fun CategoryTile(name: String, color: Color, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier.height(96.dp).clip(shape).background(color)
            .border(if (selected) 2.dp else 1.dp, if (selected) Gold else Color(0x33FFFFFF), shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painterResource(catIcon(name)), null,
            Modifier.size(58.dp).graphicsLayer { alpha = 0.34f }
        )
        Text(name, fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color.White, textAlign = TextAlign.Center)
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

    Page("إعداد الجاسوس", badge = "${players.size} لاعبين", scroll = true) {
        Stepper("عدد الجواسيس", spies, 1, maxSpies) { spies = it }
        SectionLabel("بنك الكلمات")
        cats.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { c ->
                    val idx = cats.indexOf(c)
                    CategoryTile(c, catColors[idx % catColors.size], c == cat, Modifier.weight(1f)) { cat = c }
                }
                repeat(2 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        ChipRow("الصعوبة", Difficulty.entries, diff, { it.label }) { diff = it }
        ChipRow("مؤقت النقاش", listOf(0, 3, 5, 8), timer, { if (it == 0) "بدون" else "$it دقايق" }) { timer = it }
        Spacer(Modifier.height(4.dp))
        Big("ابدأ الجولة") {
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
    Page(
        title = "الجاسوس",
        badge = "${i + 1}/${g.players.size}",
        bottom = {
            if (shown) Big(if (i + 1 < g.players.size) "ادي التليفون لحد تاني" else "يلا نبدأ اللعب") {
                shown = false
                revealed = false
                if (i + 1 < g.players.size) i++ else onDone()
            }
        }
    ) {
        if (!shown) PassGate(g.players[idx], avatarFor(idx)) { shown = true; revealed = false }
        else {
            key(i) {
                CardBox(
                    modifier = Modifier.clickable {
                        revealed = !revealed
                        if (revealed) Alerts.buzz(ctx, 40)
                    },
                    color = Surface2
                ) {
                    if (!revealed) {
                        Image(
                            painterResource(R.drawable.ic_game_spy), null,
                            Modifier.size(44.dp).graphicsLayer { alpha = 0.85f }
                        )
                        Text(
                            "دوس هنا عشان تشوف دورك",
                            fontSize = 17.sp, fontWeight = FontWeight.Black, color = OnSurface, textAlign = TextAlign.Center
                        )
                        Text(
                            "تأكد إن مفيش حد بيبص في الشاشة",
                            fontSize = 13.sp, color = Muted, textAlign = TextAlign.Center
                        )
                    } else if (g.isSpy(idx)) {
                        Text("إنت الجاسوس!", fontSize = 30.sp, fontWeight = FontWeight.Black, color = Red)
                        Text(
                            "حاول تفهم المكان من كلامهم ومتتقفش!",
                            fontSize = 15.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
                        )
                        val others = g.spyNames().filter { it != g.players[idx] }
                        if (others.isNotEmpty())
                            Text("الجواسيس معاك: ${others.joinToString(" و ")}", fontSize = 14.sp, textAlign = TextAlign.Center)
                        Text("دوس تاني عشان تخفي", fontSize = 12.sp, color = Muted)
                    } else {
                        Text("الكلمة السرية", fontSize = 15.sp, color = Muted)
                        Text(g.word.text, fontSize = 38.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
                        Text("دوس تاني عشان تخفي", fontSize = 12.sp, color = Muted)
                    }
                }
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

    Page(
        title = "وقت النقاش",
        badge = g.word.category,
        bottom = { Big("ابدأ التصويت") { onVote() } }
    ) {
        if (note.isNotEmpty())
            Text(note, fontSize = 16.sp, color = Gold, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        CardBox(color = Surface1) {
            Text("الوقت المتبقي للنقاش", fontSize = 14.sp, color = Muted)
            Text(time, fontSize = 48.sp, fontWeight = FontWeight.Black, color = Gold)
            if (countdown && secs == 0)
                Text("الوقت خلص — نصوّت", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Red)
            Text(
                "اسألوا بعض عن المكان من غير ما تكشفوا الكلمة للجاسوس!",
                fontSize = 14.sp, color = Muted, textAlign = TextAlign.Center
            )
            Text(
                "اللي يبدأ الأسئلة: ${g.players[starter]}",
                fontSize = 15.sp, fontWeight = FontWeight.Bold, color = OnSurface
            )
        }
        SectionLabel("اللاعبين في الجولة ${g.active.size}")
        BodyList(Modifier.weight(1f)) {
        shownOrder.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { p ->
                    Column(
                        Modifier.weight(1f).clip(RoundedCornerShape(20.dp))
                            .background(rowColors[p % rowColors.size]).padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Avatar(avatarFor(p), 44.dp)
                        Text(
                            g.players[p], fontSize = 13.sp, fontWeight = FontWeight.Bold,
                            color = Color.White, maxLines = 1, textAlign = TextAlign.Center
                        )
                    }
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        }
    }
}

private fun resolveVote(g: SpyGame, votes: List<Int>): Screen {
    val t = g.tally(votes)
        ?: return Screen.SpyDiscuss(g, "الأصوات اتعادلت ومحدش اتقفش كملوا نقاش")
    if (g.isSpy(t)) return Screen.SpyGuess(g, t)
    g.removeCivilian(t)
    return if (g.spiesWin())
        Screen.Result("الجواسيس كسبوا", "${g.players[t]} اتقفش وطلع مدني والجواسيس بقوا أغلبية\nالكلمة كانت ${g.word.text}", Screen.SpyConfig(g.players))
    else Screen.SpyDiscuss(g, "${g.players[t]} اتقفش وطلع مدني كملوا نقاش")
}

@Composable
fun SpyVoteScreen(g: SpyGame, onFinish: (Screen) -> Unit) {
    val voters = remember { g.active.toList().shuffled() }
    val votes = remember { mutableListOf<Int>() }
    var pos by remember { mutableIntStateOf(0) }
    var ready by remember { mutableStateOf(false) }
    val voter = voters[pos]

    Page("مرحلة التصويت", badge = "${g.active.size} أصوات") {
        if (!ready) PassGate(g.players[voter], avatarFor(voter)) { ready = true }
        else {
            CardBox(color = Surface1) {
                Avatar(avatarFor(voter), 56.dp)
                Text("${g.players[voter]} — اختار الشخص اللي شاكك فيه", fontSize = 15.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            }
            val targets = remember(voter) { voters.filter { it != voter }.shuffled() }
            BodyList(Modifier.weight(1f)) {
            targets.chunked(2).forEach { pair ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    pair.forEach { t ->
                        val shape = RoundedCornerShape(20.dp)
                        Column(
                            Modifier.weight(1f).height(96.dp).clip(shape)
                                .background(rowColors[t % rowColors.size])
                                .clickable {
                                    votes.add(t)
                                    ready = false
                                    if (pos + 1 < voters.size) pos++ else onFinish(resolveVote(g, votes))
                                }
                                .padding(8.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Avatar(avatarFor(t), 40.dp)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                g.players[t], fontSize = 15.sp, fontWeight = FontWeight.Black,
                                color = Color.White, maxLines = 1
                            )
                        }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
            }
        }
    }
}

@Composable
fun SpyGuessScreen(g: SpyGame, spy: Int, onFinish: (Screen) -> Unit) {
    var guess by remember { mutableStateOf("") }
    Page("فرصة أخيرة", badge = g.word.category, scroll = true) {
        CardBox(color = Surface1) {
            Avatar(avatarFor(spy), 56.dp)
            Text("${g.players[spy]} اتقفش وطلع جاسوس", fontSize = 18.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
            Text("لازم يخمّن الكلمة السرية", fontSize = 14.sp, color = Muted)
        }
        OutlinedTextField(
            guess, { guess = it }, Modifier.fillMaxWidth(),
            label = { Text("الكلمة") }, singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Gold, unfocusedBorderColor = Line,
                focusedTextColor = OnSurface, unfocusedTextColor = OnSurface,
                focusedLabelColor = Gold, unfocusedLabelColor = Muted
            )
        )
        Big("تأكيد", enabled = guess.isNotBlank()) {
            val ok = SpyGame.normalize(guess) == SpyGame.normalize(g.word.text)
            onFinish(
                if (ok) Screen.Result("الجاسوس كسب", "${g.players[spy]} خمّن الكلمة صح وهي ${g.word.text}", Screen.SpyConfig(g.players))
                else Screen.Result("المدنيين كسبوا", "التخمين غلط والكلمة كانت ${g.word.text}", Screen.SpyConfig(g.players))
            )
        }
    }
}
