package com.qafashtak.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qafashtak.acting.ActingGame
import com.qafashtak.settings.Alerts
import com.qafashtak.settings.Prefs

@Composable
fun ActingConfigScreen(players: List<String>, onStart: (ActingGame) -> Unit) {
    var questions by remember {
        mutableIntStateOf(Prefs.getInt("acting_questions", 15).coerceIn(5, 30))
    }

    Page("إعداد التمثيل", badge = "${players.size} لاعبين", scroll = true) {
        CardBox(color = Surface1) {
            Text(
                "هنقسمكم عشوائيًا لفريقين، وكل فريق يلعب 3 أدوار.",
                fontSize = 15.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
            )
            Text(
                "لو العدد فردي، فريق واحد هيبقى فيه لاعب زيادة.",
                fontSize = 13.sp, color = Muted, textAlign = TextAlign.Center
            )
        }
        Stepper("عدد الأسئلة في الدور", questions, 5, 30) { questions = it }
        Text(
            "الافتراضي 15 سؤال — الخصم هو اللي بيعدهم.",
            fontSize = 13.sp, color = Muted, textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(4.dp))
        Big("ابدأ الجولة") {
            Prefs.putInt("acting_questions", questions)
            onStart(ActingGame(players, questions))
        }
    }
}

@Composable
fun ActingPlayScreen(g: ActingGame, onFinish: (Screen) -> Unit) {
    val ctx = LocalContext.current

    LaunchedEffect(g.phase) {
        if (g.phase == ActingGame.Phase.FINISHED) {
            val winner = g.winner()
            val title = when (winner) {
                0 -> "الفريق الأزرق كسب"
                1 -> "الفريق الأحمر كسب"
                else -> "تعادل"
            }
            val body = buildString {
                append("الأزرق ${g.scores[0]} — ${g.scores[1]} الأحمر\n")
                append("الأزرق: ${g.teamPlayers(0).joinToString(" و ")}\n")
                append("الأحمر: ${g.teamPlayers(1).joinToString(" و ")}")
            }
            onFinish(Screen.Result(title, body, Screen.ActingConfig(g.players)))
        }
    }

    when (g.phase) {
        ActingGame.Phase.READY -> Page("دور ${g.teamName(g.turnTeam)}", scroll = true) {
            Text(
                "الجولة ${g.round + 1} من ${ActingGame.TOTAL_ROUNDS}",
                fontSize = 15.sp, color = Muted
            )
            TeamsCard(g)
            if (g.round == 0) {
                TextButton({ g.reshuffleTeams() }) {
                    Text("خلط الفرق تاني", color = Gold, fontWeight = FontWeight.Bold)
                }
            }
            Text(
                "الممثل يشوف الكلمة، وبعدها الموبايل يروح للخصم عشان يعدّ المحاولات.",
                fontSize = 14.sp, color = Muted, textAlign = TextAlign.Center
            )
            Text(
                "الأزرق ${g.scores[0]} — ${g.scores[1]} الأحمر",
                fontSize = 22.sp, fontWeight = FontWeight.Black, color = Gold
            )
            Big("ابدأ الدور") { g.startRound() }
        }

        ActingGame.Phase.REVEAL -> Page("الكلمة", scroll = true) {
            CardBox(color = Surface1) {
                Text(
                    "${g.teamName(g.turnTeam)} — الفريق ده بس اللي يخربش ويشوف",
                    fontSize = 15.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
                )
            }
            ScratchCard(onRevealed = {}) {
                Text(g.word?.category ?: "تمثيل", fontSize = 15.sp, color = Orange)
                Text(
                    g.word?.text ?: "",
                    fontSize = 38.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center
                )
            }
            Text(
                "الفريق اللي بيمثل بس هو اللي يخربش الكارت. متخليش حد من الفريق التاني يشوف.",
                fontSize = 13.sp, color = Muted, textAlign = TextAlign.Center
            )
            Big("حفظت — ادّي الموبايل للخصم") { g.showToController() }
        }

        ActingGame.Phase.PLAY -> Page("الخصم بيعدّ", scroll = true) {
            Text(
                "${g.teamName(g.turnTeam)} بيمثلوا",
                fontSize = 20.sp, fontWeight = FontWeight.Black,
                color = if (g.turnTeam == 0) Color(0xFF8FB8FF) else Color(0xFFFF9AA0)
            )
            Text(
                "الموبايل مع الخصم. كل ما الفريق يفوت أو يغلط، اضغط عدّي.",
                fontSize = 13.sp, color = Muted, textAlign = TextAlign.Center
            )
            CardBox(color = Surface1) {
                Text("فاضل", fontSize = 14.sp, color = Muted)
                Text("${g.attemptsLeft}", fontSize = 44.sp, fontWeight = FontWeight.Black, color = Gold)
                Text("محاولة", fontSize = 14.sp, color = Muted)
                if (g.attemptsLeft <= 3) {
                    Text("آخر ${g.attemptsLeft} محاولات!", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Red)
                }
            }
            Big("صح") { Alerts.buzz(ctx, 80); g.guessed() }
            Big("عدّي / سؤال جديد", container = Surface1, content = OnSurface) {
                Alerts.buzz(ctx, 25)
                g.skip()
            }
            Text(
                "الكلمة مخفية عن الخصم عشان اللعبة تبقى عادلة.",
                fontSize = 12.sp, color = Muted, textAlign = TextAlign.Center
            )
        }

        ActingGame.Phase.ROUND_OVER -> Page("خلص الدور", scroll = true) {
            CardBox(color = Surface1) {
                Text(
                    if (g.roundWon == true) "${g.teamName(g.turnTeam)} جاب الكلمة! +1"
                    else "الأسئلة خلصت — ${g.teamName(g.turnTeam)} خسر الفورة",
                    fontSize = 18.sp, fontWeight = FontWeight.Black, color = Gold, textAlign = TextAlign.Center
                )
                Text(
                    "الأزرق ${g.scores[0]} — ${g.scores[1]} الأحمر",
                    fontSize = 26.sp, fontWeight = FontWeight.Black, color = Color.White
                )
                Text(
                    "الباقي: الأزرق لعب ${g.played[0]} من 3 • الأحمر لعب ${g.played[1]} من 3",
                    fontSize = 13.sp, color = Muted, textAlign = TextAlign.Center
                )
            }
            Big("الدور التالي") { g.nextRound() }
        }

        ActingGame.Phase.FINISHED -> Page("النتيجة") {
            Text("بنجهز النتيجة...", fontSize = 18.sp)
        }
    }
}

@Composable
private fun TeamsCard(g: ActingGame) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        TeamBox("فريق الأبطال", g.teamPlayers(0), Color(0xFF1F6B4F), Modifier.weight(1f))
        TeamBox("فريق النجوم", g.teamPlayers(1), Color(0xFF1D3F7A), Modifier.weight(1f))
    }
}

@Composable
private fun TeamBox(title: String, players: List<String>, color: Color, modifier: Modifier) {
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier.clip(shape).background(color).border(1.dp, Color(0x33FFFFFF), shape).padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(title, fontSize = 14.sp, fontWeight = FontWeight.Black, color = Color.White, textAlign = TextAlign.Center)
        Text("${players.size}", fontSize = 30.sp, fontWeight = FontWeight.Black, color = Gold)
        Text(
            players.joinToString(" و "),
            fontSize = 12.sp, color = Color(0xCCFFFFFF), textAlign = TextAlign.Center
        )
    }
}
