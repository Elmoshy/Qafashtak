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
                "• حرف عشوائي بيتلف في الجزء المتحرك فوق.",
                fontSize = 16.sp
            )
            Text(
                "• كل اللاعبين يجاوبوا الـ${LettersGame.CATEGORIES.size} خانات في نفس الوقت.",
                fontSize = 16.sp
            )
            Text(
                "• أول واحد يخلص يقول «ستوب»، وتختار اسمه وتعلّم إجاباته الصح.",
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

    // slot-machine style reel that spins whenever a new letter is drawn
    var reelLetter by remember(g) { mutableStateOf(g.letter) }
    var spinning by remember(g) { mutableStateOf(true) }
    LaunchedEffect(g, g.round) {
        spinning = true
        repeat(20) {
            reelLetter = LettersGame.randomLetter()
            delay(55)
        }
        reelLetter = g.letter
        spinning = false
    }

    when (g.phase) {
        LettersGame.Phase.READY -> Page("الجولة ${g.round}") {
            Text(
                "حرف عشوائي — خلي الكل يجاوب في نفس الوقت",
                fontSize = 16.sp,
                textAlign = TextAlign.Center
            )
            LetterReel(reelLetter, spinning)
            Text(
                "الخانات (${LettersGame.CATEGORIES.size})",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Gold
            )
            CategoryList()
            Text(
                "أول واحد يخلص يقول «ستوب».\n" +
                    "كل إجابة صح = ${LettersGame.POINT_PER_ANSWER} نقط، وأول واحد يوصل ${LettersGame.TARGET} يكسب.",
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
                LetterReel(reelLetter, spinning)
                CategoryList()
                Text(
                    "كل اللاعبين يجاوبوا الخانات. أول واحد يخلص يقول «ستوب».",
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center
                )
                if (!stopPressed) {
                    Big("ستوب! مين خلص الأول؟", container = Red, content = Color.White) {
                        stopPressed = true
                    }
                } else {
                    Text(
                        "اختار اللي قال ستوب الأول",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Gold
                    )
                    PlayerPickGrid(g) { g.selectFirst(it) }
                    TextButton({ stopPressed = false }) {
                        Text("رجوع", color = Gold)
                    }
                }
                PlayerScores(g)
            }
        }

        LettersGame.Phase.REVIEW -> {
            val player = g.firstPlayer
            if (player != null) {
                Page("إجابات ${g.players[player]}") {
                    LetterReel(reelLetter, false)
                    Text(
                        "علّم الخانات اللي ${g.players[player]} جاوبها صح",
                        fontSize = 17.sp,
                        textAlign = TextAlign.Center
                    )
                    LettersGame.CATEGORIES.forEachIndexed { index, category ->
                        CategoryCheck(category, g.selected[index]) { g.toggle(index) }
                    }
                    val count = g.selected.count { it }
                    Text(
                        "النقط: ${count * LettersGame.POINT_PER_ANSWER} — المجموع: ${g.scores[player]} / ${LettersGame.TARGET}",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Gold,
                        textAlign = TextAlign.Center
                    )
                    Big(
                        if (count == 0) "مفيش إجابات — كمّل" else "احتسب ${count * LettersGame.POINT_PER_ANSWER} نقطة",
                        container = if (count == 0) Blue else Green,
                        content = Color.White
                    ) { g.award() }
                    TextButton({ g.cancelSelection() }) {
                        Text("رجوع للسباق", color = Gold)
                    }
                }
            } else {
                Page("إجابات") {
                    Text("اختار اللاعب الأول الأول.", fontSize = 17.sp)
                    Big("رجوع") { g.cancelSelection() }
                }
            }
        }

        LettersGame.Phase.ROUND_OVER -> Page("خلصت الجولة ${g.round}") {
            Text(
                "أول واحد يوصل ${LettersGame.TARGET} نقطة يكسب",
                fontSize = 16.sp,
                color = Color(0xFFC9CFEA)
            )
            PlayerScores(g)
            Big("سؤال جديد") { g.nextRound() }
        }

        LettersGame.Phase.FINISHED -> Page("النتيجة") {
            Text("بنجهز النتيجة...", fontSize = 20.sp)
        }
    }
}

@Composable
private fun LetterReel(letter: String, spinning: Boolean) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        Modifier.fillMaxWidth().height(150.dp)
            .clip(shape)
            .background(Color(0xFF0E1330), shape)
            .border(3.dp, if (spinning) Orange else Gold, shape),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                if (spinning) "بيتلف..." else "الحرف",
                fontSize = 13.sp,
                color = Color(0xFFC9CFEA)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("◀", fontSize = 22.sp, color = Gold.copy(alpha = 0.45f))
                Box(
                    Modifier.size(110.dp)
                        .background(Navy, RoundedCornerShape(20.dp))
                        .border(2.dp, Gold.copy(alpha = 0.6f), RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(letter, fontSize = 64.sp, fontWeight = FontWeight.Black, color = Gold)
                }
                Text("▶", fontSize = 22.sp, color = Gold.copy(alpha = 0.45f))
            }
        }
    }
}

@Composable
private fun CategoryList() {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        LettersGame.CATEGORIES.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { category ->
                    Box(
                        Modifier.weight(1f)
                            .background(Cream, RoundedCornerShape(12.dp))
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            category,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Ink,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun CategoryCheck(label: String, checked: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        Modifier.fillMaxWidth()
            .clip(shape)
            .background(if (checked) Gold else Cream)
            .border(2.dp, if (checked) Gold else Color(0x33000000), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            Modifier.weight(1f),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Ink
        )
        Text(
            if (checked) "✓" else "○",
            fontSize = 20.sp,
            fontWeight = FontWeight.Black,
            color = if (checked) Ink else Color(0xFF6B7280)
        )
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
