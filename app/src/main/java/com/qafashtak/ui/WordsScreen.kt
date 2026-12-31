package com.qafashtak.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qafashtak.R
import com.qafashtak.core.CustomWord
import com.qafashtak.core.Difficulty
import com.qafashtak.core.GameType
import com.qafashtak.core.Word
import com.qafashtak.settings.Prefs
import com.qafashtak.wordbank.WordBank

/** add your own words to Spy, Qarebt or Acting; they are saved on the phone */
@Composable
fun WordsScreen(onBack: () -> Unit) {
    var list by remember { mutableStateOf(Prefs.loadCustom()) }
    var game by remember { mutableStateOf(GameType.SPY) }
    var diff by remember { mutableStateOf(Difficulty.EASY) }
    val baseCats = remember { WordBank.spyCategories() }
    var cat by remember { mutableStateOf(baseCats.first()) }
    var text by remember { mutableStateOf("") }

    fun clean(s: String) = s.replace("|", " ").replace("\n", " ").trim()
    fun commit(n: List<CustomWord>) { list = n; Prefs.saveCustom(n); WordBank.setCustom(n) }
    fun gameIcon(g: GameType) = when (g) {
        GameType.SPY -> R.drawable.ic_game_spy
        GameType.QAREBT -> R.drawable.ic_game_qarebt
        GameType.ACTING -> R.drawable.ic_game_acting
        GameType.LETTERS -> R.drawable.ic_game_letters
        GameType.DICE -> R.drawable.ic_game_dice
    }
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = Gold, unfocusedBorderColor = Line,
        focusedTextColor = OnSurface, unfocusedTextColor = OnSurface,
        focusedLabelColor = Gold, unfocusedLabelColor = Muted, cursorColor = Gold
    )

    Page("كلماتي", badge = "${list.size} كلمات", onBack = onBack) {
        ChipRow(
            "اللعبة",
            listOf(GameType.SPY, GameType.QAREBT, GameType.ACTING),
            game,
            { it.title }
        ) { game = it }
        ChipRow("الصعوبة", Difficulty.entries, diff, { it.label }) { diff = it }
        if (game == GameType.SPY) {
            ChipRow("التصنيف", baseCats, cat, { it }) { cat = it }
            OutlinedTextField(
                cat, { cat = it }, Modifier.fillMaxWidth(),
                label = { Text("أو اكتب تصنيف جديد") }, singleLine = true, colors = fieldColors
            )
        }
        OutlinedTextField(
            text, { text = it }, Modifier.fillMaxWidth(),
            label = { Text("الكلمة") }, singleLine = true, colors = fieldColors
        )
        Big("إضافة", enabled = clean(text).isNotEmpty() && (game != GameType.SPY || clean(cat).isNotEmpty())) {
            val category = if (game == GameType.SPY) clean(cat) else "عام"
            commit(list + CustomWord(game, Word(clean(text), category, diff)))
            text = ""
        }
        SectionLabel("كلماتك (${list.size})")
        BodyList(Modifier.weight(1f)) {
        list.forEachIndexed { i, cw ->
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
                    .background(rowColors[i % rowColors.size]).padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Image(painterResource(gameIcon(cw.game)), null, Modifier.size(18.dp))
                Text(
                    cw.word.text + "  •  " +
                        (if (cw.game == GameType.SPY) cw.word.category + "  •  " else "") + cw.word.difficulty.label,
                    Modifier.weight(1f), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White
                )
                Box(
                    Modifier.size(30.dp).clip(RoundedCornerShape(50)).background(Color(0x33000000))
                        .clickableNoRipple { commit(list.filterIndexed { j, _ -> j != i }) },
                    contentAlignment = Alignment.Center
                ) { Image(painterResource(R.drawable.ic_close), null, Modifier.size(12.dp)) }
            }
        }
        }
    }
}
