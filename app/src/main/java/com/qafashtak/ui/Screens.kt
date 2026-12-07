package com.qafashtak.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qafashtak.R
import com.qafashtak.acting.ActingGame
import com.qafashtak.core.GameType
import com.qafashtak.letters.LettersGame
import com.qafashtak.qarebt.QarebtGame
import com.qafashtak.settings.Alerts
import com.qafashtak.settings.Prefs
import com.qafashtak.spy.SpyGame
import kotlin.random.Random

@Composable
private fun GameCard(
    title: String,
    emoji: String,
    colors: List<Color>,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier.height(150.dp).clip(shape)
            .background(Brush.linearGradient(colors)).border(3.dp, Gold, shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(Modifier.size(64.dp).background(Color(0x33FFFFFF), CircleShape), contentAlignment = Alignment.Center) {
                Text(emoji, fontSize = 36.sp)
            }
            Text(
                title,
                fontSize = 19.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}

@Composable
fun HomeScreen(onPick: (GameType) -> Unit, onWords: () -> Unit) = Page("") {
    Image(painterResource(R.drawable.logo), null, Modifier.height(190.dp), contentScale = ContentScale.Fit)
    Text("اختار اللعبة", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Gold)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        GameCard("الجاسوس", "🕵️", listOf(Color(0xFF1B1F6B), Color(0xFF3F2B96)), Modifier.weight(1f)) {
            onPick(GameType.SPY)
        }
        GameCard("قربت", "🔍", listOf(Color(0xFF8B1E2D), Color(0xFFD94B3D)), Modifier.weight(1f)) {
            onPick(GameType.QAREBT)
        }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        GameCard("التمثيل", "🎭", listOf(Color(0xFF0E5E52), Color(0xFF19A889)), Modifier.weight(1f)) {
            onPick(GameType.ACTING)
        }
        GameCard("الحروف", "🔤", listOf(Color(0xFF6A2C91), Color(0xFFB05CE0)), Modifier.weight(1f)) {
            onPick(GameType.LETTERS)
        }
    }
    OutlinedButton(onWords, Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(16.dp)) {
        Text("✍️ كلماتي", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Gold)
    }
    Spacer(Modifier.height(40.dp))
}

private val avatars = listOf("🧑", "😎", "👩", "🧔", "👧", "👴", "🧑‍🎤", "🧕")
private val avatarColors = listOf(
    0xFFFF8A65, 0xFF4FC3F7, 0xFFBA68C8, 0xFF81C784, 0xFFFFD54F, 0xFFE57373, 0xFF7986CB, 0xFF4DB6AC
).map { Color(it) }

@Composable
fun SetupScreen(game: GameType, onNext: (List<String>) -> Unit) {
    val min = when (game) {
        GameType.SPY -> SpyGame.MIN_PLAYERS
        GameType.QAREBT -> QarebtGame.MIN_PLAYERS
        GameType.ACTING -> ActingGame.MIN_PLAYERS
        GameType.LETTERS -> LettersGame.MIN_PLAYERS
    }
    val names = remember {
        val saved = Prefs.loadNames()
        mutableStateListOf<String>().apply {
            addAll(saved)
            while (size < maxOf(min, 3)) add("")
        }
    }
    var confirmClear by remember { mutableStateOf(false) }
    fun persist() = Prefs.saveNames(names.toList())

    Page("إعداد اللاعبين") {
        names.forEachIndexed { i, n ->
            Row(
                Modifier.fillMaxWidth().background(Cream, RoundedCornerShape(18.dp)).padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Avatar(i, 48.dp)
                TextField(
                    value = n,
                    onValueChange = { names[i] = it; persist() },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold),
                    placeholder = { Text("اسم اللاعب ${i + 1}", color = Color(0xFF8A8FA8)) },
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = Ink, unfocusedTextColor = Ink,
                        focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
                        cursorColor = Ink,
                        focusedIndicatorColor = Gold, unfocusedIndicatorColor = Color.Transparent
                    )
                )
                if (names.size > min) {
                    Text("✕", Modifier.clickable { names.removeAt(i); persist() }.padding(8.dp), color = Red, fontSize = 20.sp)
                }
            }
        }
        Box(
            Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(18.dp))
                .clickable { names.add(""); persist() }
                .drawBehind {
                    drawRoundRect(
                        Gold.copy(alpha = 0.8f),
                        style = Stroke(width = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f))),
                        cornerRadius = CornerRadius(50f, 50f)
                    )
                },
            contentAlignment = Alignment.Center
        ) { Text("＋  إضافة لاعب", color = Gold, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
        if (names.any { it.isNotBlank() }) {
            TextButton(onClick = { confirmClear = true }) {
                Text("مسح كل الأسماء", color = Red, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(8.dp))
        Big("التالي") {
            persist()
            onNext(names.mapIndexed { i, n -> n.trim().ifEmpty { "لاعب ${i + 1}" } })
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("مسح كل الأسماء؟") },
            text = { Text("هيتمسح كل اللاعبين المحفوظين، وتقدر تكتبهم من جديد.") },
            confirmButton = {
                TextButton({
                    names.clear()
                    repeat(maxOf(min, 3)) { names.add("") }
                    persist()
                    confirmClear = false
                }) { Text("امسح", color = Red) }
            },
            dismissButton = {
                TextButton({ confirmClear = false }) { Text("إلغاء") }
            },
            containerColor = Color(0xFF222C7A)
        )
    }
}

/** shared "pass the phone" gate shown before every private screen */
@Composable
fun PassGate(name: String, onReady: () -> Unit) {
    Text("إدّي الموبايل لـ", fontSize = 18.sp)
    Text(name, fontSize = 38.sp, fontWeight = FontWeight.Black, color = Gold)
    Big("أنا جاهز") { onReady() }
}

@Composable
private fun Confetti() {
    val palette = listOf(Color(0xFFFFC107), Color(0xFFFF5A4F), Color(0xFF4DA3FF), Color(0xFF34D058), Color(0xFFB36BFF))
    Canvas(Modifier.fillMaxSize()) {
        val r = Random(7)
        repeat(70) {
            val x = r.nextFloat() * size.width
            val y = r.nextFloat() * size.height * 0.7f
            val c = palette[r.nextInt(palette.size)]
            rotate(r.nextFloat() * 360f, Offset(x, y)) {
                drawRect(c, Offset(x, y), Size(10f + r.nextFloat() * 8f, 18f + r.nextFloat() * 12f))
            }
        }
    }
}

@Composable
private fun Podium() {
    Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Bottom) {
        listOf(Triple("2", 70, Color(0xFFE8E4F5)), Triple("1", 110, Gold), Triple("3", 52, Color(0xFFD9D2EE))).forEach { (n, h, c) ->
            Box(
                Modifier.weight(1f).height(h.dp).background(c, RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)),
                contentAlignment = Alignment.TopCenter
            ) { Text(n, Modifier.padding(top = 8.dp), fontSize = 24.sp, fontWeight = FontWeight.Black, color = Ink) }
        }
    }
}

@Composable
fun ResultScreen(r: Screen.Result, onHome: () -> Unit, onReplay: (Screen) -> Unit) {
    val ctx = LocalContext.current
    LaunchedEffect(Unit) { Alerts.buzz(ctx, 250) }
    Page("", behind = { Confetti() }) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("⭐", fontSize = 36.sp); Text("⭐", fontSize = 56.sp); Text("⭐", fontSize = 36.sp)
        }
        Box(
            Modifier.size(110.dp).background(Color(0xFFE8590C), CircleShape).border(5.dp, Gold, CircleShape),
            contentAlignment = Alignment.Center
        ) { Text("🏆", fontSize = 54.sp) }
        Text(r.title, fontSize = 30.sp, fontWeight = FontWeight.Black, color = Gold, textAlign = TextAlign.Center)
        WordCard { Text(r.body, fontSize = 21.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center) }
        Podium()
        r.replay?.let { Big("جولة تانية بنفس اللاعبين") { onReplay(it) } }
        Big("الرئيسية", container = Blue, content = Color.White) { onHome() }
    }
}
