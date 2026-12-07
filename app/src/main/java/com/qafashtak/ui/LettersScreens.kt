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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qafashtak.letters.LettersGame

@Composable
fun LettersConfigScreen(players: List<String>, onStart: (LettersGame) -> Unit) {
    Page("إعداد الحروف") {
        Text("عدد اللاعبين ${players.size}", fontSize = 18.sp)
        WordCard {
            Text("إزاي بنلعب؟", fontSize = 20.sp, fontWeight = FontWeight.Black)
            Text(
                "• كل جولة بيتم اختيار حكم عشوائي وحرف عشوائي.",
                fontSize = 16.sp
            )
            Text(
                "• الحكم يسمع إجابات اللاعبين ويعلّم الفئات الصح.",
                fontSize = 16.sp
            )
            Text(
                "• أول واحد يوصل ${LettersGame.TARGET} نقاط يكسب.",
                fontSize = 16.sp
            )
        }
        Text("الفئات", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Gold)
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

    when (g.phase) {
        LettersGame.Phase.INTRO -> Page("الجولة ${g.round}") {
            Text("الحكم", fontSize = 18.sp)
            Text(
                g.players[g.judge],
                fontSize = 30.sp,
                fontWeight = FontWeight.Black,
                color = Orange
            )
            WordCard {
                Text("الحرف", fontSize = 18.sp, color = Color(0xFF6B7280))
                Text(g.letter, fontSize = 72.sp, fontWeight = FontWeight.Black, color = Red)
            }
            Text(
                "الفئات: " + LettersGame.CATEGORIES.joinToString(" • "),
                fontSize = 16.sp,
                textAlign = TextAlign.Center
            )
            Text(
                "الحكم يمسك الموبايل ويسمع إجابات اللاعبين.",
                fontSize = 15.sp,
                color = Color(0xFFC9CFEA),
                textAlign = TextAlign.Center
            )
            Big("ابدأ الجولة") { g.beginTurn() }
        }

        LettersGame.Phase.TURN -> {
            val player = g.currentPlayer()
            Page("دور ${g.players[player]}") {
                Text(
                    "الحكم: ${g.players[g.judge]}",
                    fontSize = 17.sp,
                    color = Orange,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("الحرف", fontSize = 18.sp)
                    Box(
                        Modifier.size(64.dp)
                            .background(Navy, RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(g.letter, fontSize = 34.sp, fontWeight = FontWeight.Black, color = Gold)
                    }
                    Text(
                        "نقاط ${g.players[player]}: ${g.scores[player]} / ${LettersGame.TARGET}",
                        fontSize = 16.sp,
                        color = Color(0xFFC9CFEA)
                    )
                }
                Text(
                    "علّم الفئات اللي ${g.players[player]} جاوبها صح",
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center
                )
                LettersGame.CATEGORIES.forEachIndexed { index, category ->
                    CategoryCheck(category, g.selected[index]) { g.toggle(index) }
                }
                val count = g.selected.count { it }
                Big(
                    if (count == 0) "مفيش إجابات — التالي" else "احتسب $count نقطة",
                    container = if (count == 0) Blue else Green,
                    content = Color.White
                ) { g.award() }
            }
        }

        LettersGame.Phase.ROUND_OVER -> Page("خلصت الجولة ${g.round}") {
            Text(
                "الأول لـ${LettersGame.TARGET} نقطة يكسب",
                fontSize = 16.sp,
                color = Color(0xFFC9CFEA)
            )
            LettersScoreboard(g)
            Big("الجولة التالية") { g.nextRound() }
        }

        LettersGame.Phase.FINISHED -> Page("النتيجة") {
            Text("بنجهز النتيجة...", fontSize = 20.sp)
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
private fun LettersScoreboard(g: LettersGame) {
    val order = g.players.indices.sortedByDescending { g.scores[it] }
    order.forEach { index ->
        Row(
            Modifier.fillMaxWidth()
                .background(Cream, RoundedCornerShape(16.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Avatar(index, 38.dp)
            Text(
                g.players[index],
                Modifier.weight(1f),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Ink
            )
            if (index == g.judge) {
                Text("حكم", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Orange)
            }
            Text(
                "${g.scores[index]}",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = Ink
            )
        }
    }
}
