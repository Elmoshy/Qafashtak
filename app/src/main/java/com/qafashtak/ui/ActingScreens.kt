package com.qafashtak.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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

    Page("إعداد التمثيل") {
        Text("عدد اللاعبين ${players.size}", fontSize = 18.sp)
        Text(
            "هنقسمكم عشوائيًا لفريقين، وكل فريق يلعب 3 أدوار.",
            fontSize = 17.sp,
            textAlign = TextAlign.Center
        )
        Text(
            "لو العدد فردي، فريق واحد هيبقى فيه لاعب زيادة.",
            fontSize = 14.sp,
            color = Color(0xFFC9CFEA),
            textAlign = TextAlign.Center
        )
        Stepper("عدد الأسئلة في الدور", questions, 5, 30) { questions = it }
        Text(
            "الافتراضي 15 سؤال — الخصم هو اللي بيعدهم.",
            fontSize = 14.sp,
            color = Color(0xFFC9CFEA),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(4.dp))
        Big("ابدأ") {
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
                0 -> "الفريق الأزرق كسب 🎉"
                1 -> "الفريق الأحمر كسب 🎉"
                else -> "تعادل 🤝"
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
        ActingGame.Phase.READY -> Page("دور ${g.teamName(g.turnTeam)}") {
            Text(
                "الجولة ${g.round + 1} من ${ActingGame.TOTAL_ROUNDS}",
                fontSize = 17.sp,
                color = Color(0xFFC9CFEA)
            )
            TeamsCard(g)
            if (g.round == 0) {
                TextButton({ g.reshuffleTeams() }) {
                    Text("خلط الفرق تاني", color = Gold, fontWeight = FontWeight.Bold)
                }
            }
            Text(
                "التوزيع عشوائي بالكامل، وكل لاعب في فريق واحد بس.",
                fontSize = 13.sp,
                color = Color(0xFFC9CFEA),
                textAlign = TextAlign.Center
            )
            Text(
                "الممثل يشوف الكلمة، وبعدها الموبايل يروح للخصم عشان يعدّ المحاولات.",
                fontSize = 16.sp,
                textAlign = TextAlign.Center
            )
            Text(
                "الأزرق ${g.scores[0]} — ${g.scores[1]} الأحمر",
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = Gold
            )
            Big("ابدأ الدور") { g.startRound() }
        }

        ActingGame.Phase.REVEAL -> Page("الكلمة") {
            Text(
                "${g.teamName(g.turnTeam)} — الفريق ده بس اللي يخربش ويشوف",
                fontSize = 17.sp,
                textAlign = TextAlign.Center
            )
            ScratchCard(onRevealed = {}) {
                Text(g.word?.category ?: "تمثيل", fontSize = 16.sp, color = Orange)
                Text(
                    g.word?.text ?: "",
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center
                )
            }
            Text(
                "الفريق اللي بيمثل بس هو اللي يخربش الكارت. متخليش حد من الفريق التاني يشوف.",
                fontSize = 15.sp,
                color = Color(0xFFC9CFEA),
                textAlign = TextAlign.Center
            )
            Big("حفظت — ادّي الموبايل للخصم", container = Green, content = Color.White) {
                g.showToController()
            }
        }

        ActingGame.Phase.PLAY -> Page("الخصم بيعدّ") {
            Text(
                "${g.teamName(g.turnTeam)} بيمثلوا",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = if (g.turnTeam == 0) Blue else Red
            )
            Text(
                "الموبايل مع الخصم. كل ما الفريق يفوت أو يغلط، اضغط عدّي.",
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )
            Text(
                "فاضل ${g.attemptsLeft} محاولة",
                fontSize = 40.sp,
                fontWeight = FontWeight.Black,
                color = Gold
            )
            if (g.attemptsLeft <= 3) {
                Text(
                    "آخر ${g.attemptsLeft} محاولات!",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Red
                )
            }
            Big("صح ✅", container = Green, content = Color.White) {
                Alerts.buzz(ctx, 80)
                g.guessed()
            }
            Big("عدّي / سؤال جديد", container = Orange, content = Color.White) {
                Alerts.buzz(ctx, 25)
                g.skip()
            }
            Text(
                "الكلمة مخفية عن الخصم عشان اللعبة تبقى عادلة.",
                fontSize = 13.sp,
                color = Color(0xFFC9CFEA),
                textAlign = TextAlign.Center
            )
        }

        ActingGame.Phase.ROUND_OVER -> Page("خلص الدور") {
            Text(
                if (g.roundWon == true)
                    "${g.teamName(g.turnTeam)} جاب الكلمة! +1"
                else
                    "الأسئلة خلصت — ${g.teamName(g.turnTeam)} خسر الفورة",
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                color = Gold,
                textAlign = TextAlign.Center
            )
            Text(
                "الأزرق ${g.scores[0]} — ${g.scores[1]} الأحمر",
                fontSize = 30.sp,
                fontWeight = FontWeight.Black,
                color = Color.White
            )
            Text(
                "الباقي: الأزرق لعب ${g.played[0]} من 3 • الأحمر لعب ${g.played[1]} من 3",
                fontSize = 15.sp,
                color = Color(0xFFC9CFEA),
                textAlign = TextAlign.Center
            )
            Big("الدور التالي") { g.nextRound() }
        }

        ActingGame.Phase.FINISHED -> Page("النتيجة") {
            Text("بنجهز النتيجة...", fontSize = 20.sp)
        }
    }
}

@Composable
private fun TeamsCard(g: ActingGame) {
    WordCard {
        Text(
            "الفريق الأزرق (${g.teamPlayers(0).size})",
            fontSize = 20.sp,
            fontWeight = FontWeight.Black,
            color = Blue
        )
        Text(
            g.teamPlayers(0).joinToString(" و "),
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "الفريق الأحمر (${g.teamPlayers(1).size})",
            fontSize = 20.sp,
            fontWeight = FontWeight.Black,
            color = Red
        )
        Text(
            g.teamPlayers(1).joinToString(" و "),
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}
