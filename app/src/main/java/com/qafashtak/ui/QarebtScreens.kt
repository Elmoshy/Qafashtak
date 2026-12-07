package com.qafashtak.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qafashtak.core.Difficulty
import com.qafashtak.qarebt.QarebtGame
import com.qafashtak.settings.Alerts
import com.qafashtak.settings.Prefs
import com.qafashtak.wordbank.WordBank

@Composable
fun QConfigScreen(players: List<String>, onStart: (QarebtGame) -> Unit) {
    var diff by remember { mutableStateOf(Difficulty.entries[Prefs.getInt("q_diff", 0).coerceIn(0, 2)]) }
    var q by remember { mutableIntStateOf(Prefs.getInt("q_count", 5).coerceIn(1, 20)) }
    Page("إعداد قربت") {
        Text("عدد اللاعبين ${players.size}", fontSize = 18.sp)
        Stepper("أسئلة كل لاعب", q, 1, 20) { q = it }
        ChipRow("الصعوبة", Difficulty.entries, diff, { it.label }) { diff = it }
        Spacer(Modifier.height(4.dp))
        Big("ابدأ") {
            Prefs.putInt("q_diff", diff.ordinal); Prefs.putInt("q_count", q)
            onStart(QarebtGame(players, q, WordBank.pickQarebt(diff)))
        }
    }
}

@Composable
fun QRevealScreen(g: QarebtGame, onDone: () -> Unit) {
    val ctx = LocalContext.current
    var revealed by remember { mutableStateOf(false) }
    Page("كلمة الجولة") {
        Text("الموبايل مع ${g.players[g.owner]} صاحب الكلمة والباقي يبصوا بعيد", fontSize = 18.sp, textAlign = TextAlign.Center)
        ScratchCard(onRevealed = { revealed = true; Alerts.buzz(ctx, 60) }) {
            Text(g.word.text, fontSize = 46.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
        }
        Big("حفظت الكلمة يلا نلعب", enabled = revealed, container = Green, content = Color.White) { onDone() }
    }
}

@Composable
fun QPlayScreen(g: QarebtGame, onFinish: (Screen) -> Unit) {
    val ctx = LocalContext.current
    var guessing by remember { mutableStateOf<Int?>(null) }
    val replay = Screen.QConfig(g.players)
    fun ownerWins() = onFinish(Screen.Result("صاحب الكلمة كسب 👑", "${g.players[g.owner]} كسب والكلمة كانت ${g.word.text}", replay))

    Page("اسألوا ${g.players[g.owner]}") {
        Text("الإجابة نعم أو لا بس", fontSize = 16.sp)
        if (g.history.isNotEmpty())
            OutlinedButton({ g.undo() }) { Text("↩ تراجع عن آخر سؤال", color = Gold, fontWeight = FontWeight.Bold) }
        g.order.forEach { i ->
            Row(
                Modifier.fillMaxWidth().background(Cream, RoundedCornerShape(18.dp)).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Avatar(i, 46.dp)
                Column(Modifier.weight(1f)) {
                    Text(g.players[i], fontSize = 19.sp, fontWeight = FontWeight.Black, color = Ink)
                    Text("فاضله ${g.left[i]} أسئلة", fontSize = 14.sp, color = Color(0xFF6B7280))
                }
                Button(
                    { Alerts.buzz(ctx, 25); g.use(i); if (g.exhausted()) ownerWins() }, enabled = g.left[i] > 0,
                    colors = ButtonDefaults.buttonColors(containerColor = Blue, contentColor = Color.White)
                ) { Text("سؤال", fontWeight = FontWeight.Bold) }
                Button(
                    { guessing = i }, enabled = g.left[i] > 0,
                    colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Ink)
                ) { Text("تخمين", fontWeight = FontWeight.Bold) }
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
                    onFinish(Screen.Result("${g.players[i]} كسب 🎯", "خمّن الكلمة صح وهي ${g.word.text}", replay))
                }) { Text("صح") }
            },
            dismissButton = {
                TextButton({
                    guessing = null
                    g.use(i)
                    if (g.exhausted()) ownerWins()
                }) { Text("غلط") }
            }
        )
    }
}
