package com.qafashtak.ui

import androidx.compose.foundation.Image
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qafashtak.R
import com.qafashtak.core.Difficulty
import com.qafashtak.qarebt.QarebtGame
import com.qafashtak.settings.Alerts
import com.qafashtak.settings.Prefs
import com.qafashtak.wordbank.WordBank

private fun avatarFor(i: Int): Int = Prefs.loadAvatars().getOrElse(i) { i % AVATAR_COUNT }

@Composable
fun QConfigScreen(players: List<String>, onStart: (QarebtGame) -> Unit) {
    var diff by remember { mutableStateOf(Difficulty.entries[Prefs.getInt("q_diff", 0).coerceIn(0, 2)]) }
    var q by remember { mutableIntStateOf(Prefs.getInt("q_count", 5).coerceIn(1, 20)) }
    Page("إعداد قربت", badge = "${players.size} لاعبين", scroll = true) {
        Stepper("أسئلة كل لاعب", q, 1, 20) { q = it }
        ChipRow("الصعوبة", Difficulty.entries, diff, { it.label }) { diff = it }
        Spacer(Modifier.height(4.dp))
        Big("ابدأ الجولة") {
            Prefs.putInt("q_diff", diff.ordinal); Prefs.putInt("q_count", q)
            onStart(QarebtGame(players, q, WordBank.pickQarebt(diff)))
        }
    }
}

@Composable
fun QRevealScreen(g: QarebtGame, onDone: () -> Unit) {
    val ctx = LocalContext.current
    var revealed by remember { mutableStateOf(false) }
    Page("كلمة الجولة", bottom = {
        Big("حفظت الكلمة يلا نلعب", enabled = revealed) { onDone() }
    }) {
        CardBox(color = Surface1) {
            Avatar(avatarFor(g.owner), 60.dp)
            Text(
                "الموبايل مع ${g.players[g.owner]} صاحب الكلمة والباقي يبصوا بعيد",
                fontSize = 15.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
            )
        }
        ScratchCard(onRevealed = { revealed = true; Alerts.buzz(ctx, 60) }) {
            Text(g.word.text, fontSize = 42.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun QPlayScreen(g: QarebtGame, onFinish: (Screen) -> Unit) {
    val ctx = LocalContext.current
    var guessing by remember { mutableStateOf<Int?>(null) }
    val replay = Screen.QConfig(g.players)
    fun ownerWins() = onFinish(Screen.Result("صاحب الكلمة كسب", "${g.players[g.owner]} كسب والكلمة كانت ${g.word.text}", replay))

    Page("قربت", badge = "اسألوا ${g.players[g.owner]}") {
        CardBox(color = Surface2) {
            Text("الإجابة نعم أو لا بس", fontSize = 14.sp, color = Muted)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Avatar(avatarFor(g.owner), 44.dp)
                Text(
                    "دور ${g.players[g.owner]}",
                    fontSize = 17.sp, fontWeight = FontWeight.Black, color = OnSurface
                )
            }
        }
        if (g.history.isNotEmpty()) {
            Box(
                Modifier.fillMaxWidth().height(46.dp).clip(RoundedCornerShape(50)).background(Surface1)
                    .border(1.dp, Line, RoundedCornerShape(50))
                    .clickableNoRipple { g.undo() },
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Image(painterResource(R.drawable.ic_undo), null, Modifier.size(18.dp))
                    Text("تراجع عن آخر سؤال", color = Gold, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }
        BodyList(Modifier.weight(1f)) {
        g.order.forEach { i ->
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
                    .background(rowColors[i % rowColors.size]).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Avatar(avatarFor(i), 42.dp)
                    Column(Modifier.weight(1f)) {
                        Text(g.players[i], fontSize = 17.sp, fontWeight = FontWeight.Black, color = Color.White)
                        Text("فاضله ${g.left[i]} أسئلة", fontSize = 12.sp, color = Color(0xCCFFFFFF))
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(Modifier.weight(1f)) {
                        QButton("سؤال", Blue, g.left[i] > 0) {
                            Alerts.buzz(ctx, 25); g.use(i); if (g.exhausted()) ownerWins()
                        }
                    }
                    Box(Modifier.weight(1f)) {
                        QButton("تخمين", Gold, g.left[i] > 0, content = Ink) { guessing = i }
                    }
                }
            }
        }
        }
    }

    guessing?.let { i ->
        AlertDialog(
            onDismissRequest = { guessing = null },
            title = { Text("تخمين ${g.players[i]}") },
            text = { Text("${g.players[g.owner]} قولنا التخمين ده صح ولا غلط") },
            confirmButton = {
                TextButton({
                    guessing = null
                    onFinish(Screen.Result("${g.players[i]} كسب", "خمّن الكلمة صح وهي ${g.word.text}", replay))
                }) { Text("صح", color = Gold, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton({
                    guessing = null
                    g.use(i)
                    if (g.exhausted()) ownerWins()
                }) { Text("غلط", color = Red, fontWeight = FontWeight.Bold) }
            },
            containerColor = Surface2
        )
    }
}

@Composable
private fun QButton(text: String, color: Color, enabled: Boolean, content: Color = Color.White, onClick: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().height(42.dp).clip(RoundedCornerShape(50))
            .background(if (enabled) color else Color(0x33FFFFFF))
            .clickableNoRipple(enabled) { onClick() },
        contentAlignment = Alignment.Center
    ) { Text(text, fontSize = 15.sp, fontWeight = FontWeight.Black, color = if (enabled) content else Color(0x88FFFFFF)) }
}
