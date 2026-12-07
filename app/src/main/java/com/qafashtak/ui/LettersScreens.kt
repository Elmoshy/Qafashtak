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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qafashtak.letters.LettersGame
import kotlinx.coroutines.delay

@Composable
fun LettersConfigScreen(players: List<String>, onStart: (LettersGame) -> Unit) {
    Page("إعداد الحروف") {
        Text("عدد اللاعبين ${players.size}", fontSize = 18.sp)
        WordCard {
            Text("لعبة ستوب", fontSize = 20.sp, fontWeight = FontWeight.Black)
            Text(
                "• اللعبة بتختار حكم عشوائي كل جولة.",
                fontSize = 16.sp
            )
            Text(
                "• الحكم هو اللي يسأل السؤال: خانة + حرف (مثال: حيوان بحرف «س»).",
                fontSize = 16.sp
            )
            Text(
                "• كل اللاعبين يجاوبوا، والحكم يدوس «جاوب» جنب أول واحد جاوب صح.",
                fontSize = 16.sp
            )
            Text(
                "• كل إجابة صح = ${LettersGame.POINT_PER_ANSWER} نقط، وأول واحد يوصل ${LettersGame.TARGET} يكسب.",
                fontSize = 16.sp
            )
        }
        Text("الخانات", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Gold)
        Text(
            LettersGame.CATEGORIES.joinToString(" • "),
            fontSize = 17.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(4.dp))
        Big("ابدأ") { onStart(LettersGame(players)) }
    }
}

@Composable
fun LettersPlayScreen(g: LettersGame, onFinish: (Screen) -> Unit) {
    LaunchedEffect(g.phase) {
        if (g.phase == LettersGame.Phase.FINISHED) {
            val winner = g.winner
            if (winner != null) {
                val order = g.players.indices.sortedByDescending { g.scores[it] }
                val body = order.joinToString("\n") { "${g.players[it]} — ${g.scores[it]} نقطة" }
                onFinish(
                    Screen.Result(
                        "${g.players[winner]} كسب 🏆",
                        body,
                        Screen.LettersConfig(g.players)
                    )
                )
            }
        }
    }

    // slot-machine style reel that spins a fresh category + letter every round
    var reelCategory by remember(g) { mutableStateOf(g.category) }
    var reelLetter by remember(g) { mutableStateOf(g.letter) }
    var spinning by remember(g) { mutableStateOf(true) }
    LaunchedEffect(g, g.round) {
        spinning = true
        repeat(20) {
            reelCategory = LettersGame.randomCategory()
            reelLetter = LettersGame.randomLetter()
            delay(55)
        }
        reelCategory = g.category
        reelLetter = g.letter
        spinning = false
    }

    when (g.phase) {
        LettersGame.Phase.READY -> Page("الجولة ${g.round}") {
            JudgeBadge(g.players[g.judge])
            Text(
                "سؤال عشوائي — خانة + حرف",
                fontSize = 16.sp,
                textAlign = TextAlign.Center
            )
            QuestionReel(reelCategory, reelLetter, spinning)
            g.lastScorer?.let { scorer ->
                Text(
                    "${g.players[scorer]} خد +${g.lastPoints} ✅",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Green,
                    textAlign = TextAlign.Center
                )
            }
            Text(
                "الحكم يسأل السؤال، وكل اللاعبين يجاوبوا.\n" +
                    "أول واحد يجاوب صح، الحكم يدوس «جاوب» جنبه.\n" +
                    "كل إجابة = ${LettersGame.POINT_PER_ANSWER} نقط، وأول واحد يوصل ${LettersGame.TARGET} يكسب.",
                fontSize = 15.sp,
                color = Color(0xFFC9CFEA),
                textAlign = TextAlign.Center
            )
            Big("يلا نبدأ", enabled = !spinning) { g.beginRace() }
            PlayerScores(g, showAnswer = false)
        }

        LettersGame.Phase.RACE -> Page("السؤال") {
            JudgeBadge(g.players[g.judge])
            QuestionReel(reelCategory, reelLetter, spinning)
            Text(
                "الحكم يسأل السؤال. أول واحد يجاوب صح، اضغط «جاوب» جنبه.",
                fontSize = 16.sp,
                textAlign = TextAlign.Center
            )
            PlayerScores(g, showAnswer = true)
        }

        LettersGame.Phase.FINISHED -> Page("النتيجة") {
            Text("بنجهز النتيجة...", fontSize = 20.sp)
        }
    }
}

@Composable
private fun JudgeBadge(name: String) {
    Row(
        Modifier
            .background(Navy, RoundedCornerShape(16.dp))
            .border(2.dp, Gold.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("🧑‍⚖️", fontSize = 20.sp)
        Text(
            "الحكم: $name",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Gold
        )
    }
}

@Composable
private fun QuestionReel(category: String, letter: String, spinning: Boolean) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        Modifier.fillMaxWidth().height(170.dp)
            .clip(shape)
            .background(Color(0xFF0E1330), shape)
            .border(3.dp, if (spinning) Orange else Gold, shape),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                if (spinning) "بيتلف..." else "السؤال",
                fontSize = 13.sp,
                color = Color(0xFFC9CFEA)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("الخانة", fontSize = 12.sp, color = Color(0xFFC9CFEA))
                    Box(
                        Modifier
                            .background(Cream, RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            category,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = Ink
                        )
                    }
                }
                Text("•", fontSize = 24.sp, color = Gold)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("الحرف", fontSize = 12.sp, color = Color(0xFFC9CFEA))
                    Box(
                        Modifier.size(78.dp)
                            .background(Navy, RoundedCornerShape(18.dp))
                            .border(2.dp, Gold.copy(alpha = 0.6f), RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(letter, fontSize = 44.sp, fontWeight = FontWeight.Black, color = Gold)
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerScores(g: LettersGame, showAnswer: Boolean) {
    Text("اللاعبين", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Gold)
    g.players.forEachIndexed { index, name ->
        val score = g.scores[index]
        val isJudge = index == g.judge
        Row(
            Modifier.fillMaxWidth()
                .background(Cream, RoundedCornerShape(16.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Avatar(index, 36.dp)
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                LinearProgressIndicator(
                    progress = { (score.toFloat() / LettersGame.TARGET).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(6.dp),
                    color = Green,
                    trackColor = Color(0xFFE2D8C4)
                )
            }
            Text(
                "$score",
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                color = Ink
            )
            when {
                isJudge -> Text(
                    "حكم",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Orange
                )
                showAnswer -> Button(
                    onClick = { g.score(index) },
                    modifier = Modifier.height(38.dp),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Green,
                        contentColor = Color.White
                    )
                ) {
                    Text("جاوب", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
