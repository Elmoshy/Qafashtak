package com.qafashtak.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import com.qafashtak.settings.Prefs
import kotlinx.coroutines.delay

private fun avatarFor(i: Int): Int = Prefs.loadAvatars().getOrElse(i) { i % AVATAR_COUNT }

@Composable
fun LettersConfigScreen(players: List<String>, excludedJudge: Int? = null, onStart: (LettersGame) -> Unit) {
    Page("إعداد الحروف", badge = "${players.size} لاعبين", scroll = true) {
        WordCard {
            Text("لعبة ستوب", fontSize = 19.sp, fontWeight = FontWeight.Black)
            Text("• اللعبة بتختار حكم عشوائي مرة واحدة بس للدور كله.", fontSize = 14.sp)
            Text(
                "• الحكم بيفضل ثابت لحد ما حد يوصل ${LettersGame.TARGET} نقطة، وبعد كده في الدور الجديد اللعبة بتختار حكم عشوائي تاني.",
                fontSize = 14.sp
            )
            Text("• الحكم هو اللي يسأل السؤال: خانة + حرف (مثال: حيوان بحرف «س»).", fontSize = 14.sp)
            Text("• كل اللاعبين يجاوبوا، والحكم يدوس «جاوب» جنب أول واحد جاوب صح.", fontSize = 14.sp)
            Text(
                "• كل إجابة صح = ${LettersGame.POINT_PER_ANSWER} نقط، وأول واحد يوصل ${LettersGame.TARGET} يكسب.",
                fontSize = 14.sp
            )
        }
        SectionLabel("الخانات")
        CardBox(color = Surface1) {
            Text(LettersGame.CATEGORIES.joinToString(" • "), fontSize = 15.sp, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(4.dp))
        Big("ابدأ الجولة") { onStart(LettersGame(players, excludedJudge)) }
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
                        "${g.players[winner]} كسب",
                        body,
                        Screen.LettersConfig(g.players, g.judge)
                    )
                )
            }
        }
    }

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
        LettersGame.Phase.PLAYING -> Page("الحروف", badge = "جولة ${g.round}") {
            JudgeBadge(g.players[g.judge])
            QuestionReel(reelCategory, reelLetter, spinning)
            g.lastScorer?.let { scorer ->
                Text(
                    "${g.players[scorer]} خد +${g.lastPoints}",
                    fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Green, textAlign = TextAlign.Center
                )
            }
            Text(
                "الحكم يسأل السؤال. أول واحد يجاوب صح، الحكم يدوس «جاوب» جنبه. " +
                    "كل إجابة = ${LettersGame.POINT_PER_ANSWER} نقط، وأول واحد يوصل ${LettersGame.TARGET} يكسب.",
                fontSize = 13.sp, color = Muted, textAlign = TextAlign.Center
            )
            BodyList(Modifier.weight(1f)) { PlayerScores(g, enabled = !spinning) }
        }

        LettersGame.Phase.FINISHED -> Page("النتيجة") {
            Text("بنجهز النتيجة...", fontSize = 18.sp)
        }
    }
}

@Composable
private fun JudgeBadge(name: String) {
    Row(
        Modifier.clip(RoundedCornerShape(50)).background(Surface1).border(1.dp, Gold, RoundedCornerShape(50))
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("الحكم: $name", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Gold)
    }
}

@Composable
private fun QuestionReel(category: String, letter: String, spinning: Boolean) {
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(if (spinning) "بيتلف..." else "حرف الجولة", fontSize = 13.sp, color = Muted)
        Box(
            Modifier.size(140.dp).clip(CircleShape).background(Surface2)
                .border(3.dp, if (spinning) Orange else Gold, CircleShape),
            contentAlignment = Alignment.Center
        ) { Text(letter, fontSize = 64.sp, fontWeight = FontWeight.Black, color = Gold) }
        Box(
            Modifier.clip(RoundedCornerShape(50)).background(Cream).padding(horizontal = 18.dp, vertical = 8.dp)
        ) { Text(category, fontSize = 18.sp, fontWeight = FontWeight.Black, color = Ink) }
    }
}

@Composable
private fun PlayerScores(g: LettersGame, enabled: Boolean) {
    SectionLabel("اللاعبين")
    g.players.forEachIndexed { index, name ->
        val score = g.scores[index]
        val isJudge = index == g.judge
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
                .background(rowColors[index % rowColors.size]).padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Avatar(avatarFor(index), 40.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                LinearProgressIndicator(
                    progress = { (score.toFloat() / LettersGame.TARGET).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                    color = Gold, trackColor = Color(0x33FFFFFF)
                )
            }
            Text("$score", fontSize = 17.sp, fontWeight = FontWeight.Black, color = Color.White)
            if (isJudge) {
                Text("حكم", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GoldSoft)
            } else {
                Box(
                    Modifier.height(36.dp).clip(RoundedCornerShape(50))
                        .background(if (enabled) Green else Color(0x33FFFFFF))
                        .clickableNoRipple(enabled) { g.score(index) }
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) { Text("جاوب", fontSize = 13.sp, fontWeight = FontWeight.Black, color = Color.White) }
            }
        }
    }
}
