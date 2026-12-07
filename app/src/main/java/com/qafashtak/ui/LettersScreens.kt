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
                "• كل جولة بيطلع سؤال عشوائي: خانة + حرف.",
                fontSize = 16.sp
            )
            Text(
                "• مثال: حيوان بحرف «س».",
                fontSize = 16.sp
            )
            Text(
                "• كل اللاعبين يجاوبوا نفس السؤال في نفس الوقت.",
                fontSize = 16.sp
            )
            Text(
                "• أول واحد يجاوب صح تختار اسمه، وياخد ${LettersGame.POINT_PER_ANSWER} نقط.",
                fontSize = 16.sp
            )
            Text(
                "• أول واحد يوصل ${LettersGame.TARGET} نقطة يكسب.",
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
                "كل اللاعبين يجاوبوا نفس السؤال.\n" +
                    "أول واحد يجاوب صح تختار اسمه، وكل إجابة = " +
                    "${LettersGame.POINT_PER_ANSWER} نقط.\n" +
                    "أول واحد يوصل ${LettersGame.TARGET} نقطة يكسب.",
                fontSize = 15.sp,
                color = Color(0xFFC9CFEA),
                textAlign = TextAlign.Center
            )
            Big("يلا نبدأ", enabled = !spinning) { g.beginRace() }
            PlayerScores(g)
        }

        LettersGame.Phase.RACE -> {
            var stopPressed by remember { mutableStateOf(false) }
            Page("ستوب!") {
                QuestionReel(reelCategory, reelLetter, spinning)
                Text(
                    "أول واحد يجاوب السؤال صح يقول «ستوب».",
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center
                )
                if (!stopPressed) {
                    Big("ستوب! مين جاوب الأول؟", container = Red, content = Color.White) {
                        stopPressed = true
                    }
                } else {
                    Text(
                        "اختار اللي جاوب صح الأول",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Gold
                    )
                    PlayerPickGrid(g) { g.score(it) }
                    TextButton({ stopPressed = false }) {
                        Text("رجوع", color = Gold)
                    }
                }
                PlayerScores(g)
            }
        }

        LettersGame.Phase.FINISHED -> Page("النتيجة") {
            Text("بنجهز النتيجة...", fontSize = 20.sp)
        }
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
private fun PlayerPickGrid(g: LettersGame, onPick: (Int) -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        g.players.indices.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { index ->
                    Button(
                        onClick = { onPick(index) },
                        modifier = Modifier.weight(1f).height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Navy,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            g.players[index],
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun PlayerScores(g: LettersGame) {
    Text("اللاعبين", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Gold)
    g.players.forEachIndexed { index, name ->
        val score = g.scores[index]
        Row(
            Modifier.fillMaxWidth()
                .background(Cream, RoundedCornerShape(16.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Avatar(index, 38.dp)
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    name,
                    fontSize = 17.sp,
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
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = Ink
            )
        }
    }
}
