package com.qafashtak.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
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
import com.qafashtak.settings.Sound
import com.qafashtak.settings.Prefs
import com.qafashtak.spy.SpyGame
import kotlin.random.Random

private val gameColors = mapOf(
    GameType.SPY to Color(0xFF1E1B5E),
    GameType.QAREBT to Color(0xFF4A1221),
    GameType.ACTING to Color(0xFF0B3D35),
    GameType.LETTERS to Color(0xFF3D155F),
    GameType.DICE to Color(0xFF123B4A)
)

private val gameNeon = mapOf(
    GameType.SPY to Color(0xFF7C3AED),
    GameType.QAREBT to Color(0xFFFF4D5A),
    GameType.ACTING to Color(0xFF14F195),
    GameType.LETTERS to Color(0xFFD946EF),
    GameType.DICE to Color(0xFF22D3EE)
)

private fun gameIcon(t: GameType) = when (t) {
    GameType.SPY -> R.drawable.ic_game_spy
    GameType.QAREBT -> R.drawable.ic_game_qarebt
    GameType.ACTING -> R.drawable.ic_game_acting
    GameType.LETTERS -> R.drawable.ic_game_letters
    GameType.DICE -> R.drawable.ic_game_dice
}

/** slow breathing scale so the game icons feel alive */
@Composable
private fun breathe(periodMillis: Int): Float {
    val transition = rememberInfiniteTransition(label = "breathe")
    val value by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(periodMillis, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breatheValue"
    )
    return value
}

private fun gameSubtitle(t: GameType) = when (t) {
    GameType.SPY -> "٣+ لاعبين • نقاش وتصويت"
    GameType.QAREBT -> "٢+ لاعبين • تخمين"
    GameType.ACTING -> "فريقين • تمثيل"
    GameType.LETTERS -> "٣+ لاعبين • تحدي ستوب"
    GameType.DICE -> "٢+ لاعبين • رمية زهر"
}

@Composable
private fun GameRow(game: GameType, onClick: () -> Unit) {
    val color = gameColors[game] ?: Surface1
    val neon = gameNeon[game] ?: Gold
    val shape = RoundedCornerShape(22.dp)
    Row(
        Modifier.fillMaxWidth().height(76.dp).neon(neon, 14.dp, shape).clip(shape).background(color)
            .border(1.5.dp, neon.copy(alpha = 0.75f), shape)
            .clickable(onClick = onClick).padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val breath = breathe(2400)
        Box(
            Modifier.size(46.dp).clip(RoundedCornerShape(14.dp)).background(Color(0x26FFFFFF)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painterResource(gameIcon(game)), null,
                Modifier.size(30.dp).graphicsLayer { scaleX = breath; scaleY = breath }
            )
        }
        Column(Modifier.weight(1f)) {
            Text(game.title, fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color.White)
            Text(gameSubtitle(game), fontSize = 12.sp, color = Color(0xCCFFFFFF))
        }
    }
}

@Composable
private fun GameTile(game: GameType, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val color = gameColors[game] ?: Surface1
    val neon = gameNeon[game] ?: Gold
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier.height(104.dp).neon(neon, 12.dp, shape).clip(shape).background(color)
            .border(1.5.dp, neon.copy(alpha = 0.7f), shape)
            .clickable(onClick = onClick).padding(12.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val breath = breathe(2600)
        Image(
            painterResource(gameIcon(game)), null,
            Modifier.size(34.dp).graphicsLayer { scaleX = breath; scaleY = breath }
        )
        Spacer(Modifier.height(4.dp))
        Text(game.title, fontSize = 17.sp, fontWeight = FontWeight.Black, color = Color.White, maxLines = 1)
    }
}

@Composable
fun HomeScreen(onPick: (GameType) -> Unit, onWords: () -> Unit) = Page("", scroll = true) {
    Enter(0) {
        Image(painterResource(R.drawable.logo_home), null, Modifier.height(118.dp), contentScale = ContentScale.Fit)
    }
    Enter(1) {
        Text("اختار اللعبة", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xD9FFFFFF))
    }
    Enter(2) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PhotoTile(
                "الجاسوس", "٣+ لاعبين • نقاش وتصويت", R.drawable.ph_spy, Color(0xFFC2427F),
                Modifier.weight(1f)
            ) { onPick(GameType.SPY) }
            PhotoTile(
                "قربت", "٢+ لاعبين • تخمين", R.drawable.ph_qr, Color(0xFF2E9BD6),
                Modifier.weight(1f)
            ) { onPick(GameType.QAREBT) }
        }
    }
    Enter(3) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PhotoTile(
                "التمثيل", "فريقين • تمثيل", R.drawable.ph_act, Color(0xFF2E9E5B),
                Modifier.weight(1f)
            ) { onPick(GameType.ACTING) }
            PhotoTile(
                "الحروف", "٣+ لاعبين • تحدي ستوب", R.drawable.ph_let, Color(0xFF7B4FA8),
                Modifier.weight(1f)
            ) { onPick(GameType.LETTERS) }
        }
    }
    Enter(4) { DiceTile { onPick(GameType.DICE) } }
    Enter(5) {
        Box(
            Modifier.fillMaxWidth().height(50.dp).clip(RoundedCornerShape(18.dp))
                .background(Color(0x1AFFFFFF)).border(1.6.dp, Color(0x57FFFFFF), RoundedCornerShape(18.dp))
                .clickable { Sound.tap(); onWords() },
            contentAlignment = Alignment.Center
        ) {
            Text("كلماتي", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
        }
    }
    Spacer(Modifier.height(20.dp))
}

/** الزهر بيفضل الشريحة الغامقة بأيقونة الزهر الذهبية زي القديم — مش صورة */
@Composable
private fun DiceTile(onClick: () -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    Row(
        Modifier.fillMaxWidth().heightIn(min = 112.dp).clip(shape).background(Color(0xFFD98324))
            .border(1.dp, Color(0x24FFFFFF), shape)
            .clickable { Sound.tap(); onClick() }.padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            Modifier.size(78.dp).graphicsLayer { rotationZ = -3f }
                .clip(RoundedCornerShape(20.dp)).background(Color(0xFF0E1024))
                .border(3.dp, Color.White, RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            Image(painterResource(R.drawable.ic_game_dice), null, Modifier.size(50.dp))
        }
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
            Text("الزهر", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            Text("٢+ لاعبين • رمية زهر", fontSize = 12.sp, color = Color(0xD9FFFFFF))
        }
    }
}

@Composable
fun SetupScreen(game: GameType, onNext: (List<String>) -> Unit) {
    val min = when (game) {
        GameType.SPY -> SpyGame.MIN_PLAYERS
        GameType.QAREBT -> QarebtGame.MIN_PLAYERS
        GameType.ACTING -> ActingGame.MIN_PLAYERS
        GameType.LETTERS -> LettersGame.MIN_PLAYERS
        GameType.DICE -> 2
    }
    val names = remember {
        val saved = Prefs.loadNames()
        mutableStateListOf<String>().apply {
            addAll(saved)
            while (size < maxOf(min, 3)) add("")
        }
    }
    val avatars = remember {
        mutableStateListOf<Int>().apply {
            val saved = Prefs.loadAvatars()
            repeat(names.size) { add(saved.getOrElse(it) { it % AVATAR_COUNT }) }
        }
    }
    var editing by remember { mutableStateOf<Int?>(null) }
    var confirmClear by remember { mutableStateOf(false) }
    fun persist() {
        Prefs.saveNames(names.toList())
        Prefs.saveAvatars(avatars.toList())
    }

    Page(
        title = "اللاعبين",
        badge = "${names.size} لاعبين",
        bottom = {
            Big("يلا بينا") {
                persist()
                val clean = names.mapIndexed { i, n -> n.trim().ifEmpty { "لاعب ${i + 1}" } }
                onNext(clean)
            }
        }
    ) {
        Text(
            if (editing != null) "اختار شخصية لـ ${names[editing!!].ifBlank { "لاعب ${editing!! + 1}" }}"
            else "اضغط على الشخصية لتغييرها",
            fontSize = 14.sp, color = Muted
        )
        BodyList(Modifier.weight(1f)) {
        names.chunked(2).forEachIndexed { rowIndex, pair ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEachIndexed { colIndex, n ->
                    val i = rowIndex * 2 + colIndex
                    val shape = RoundedCornerShape(20.dp)
                    Row(
                        Modifier.weight(1f).height(58.dp).clip(shape)
                            .background(if (editing == i) rowColors[i % rowColors.size].copy(alpha = 0.55f) else rowColors[i % rowColors.size])
                            .border(if (editing == i) 2.dp else 0.dp, if (editing == i) Gold else Color.Transparent, shape)
                            .padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(Modifier.clickable { editing = i }) { Avatar(avatars.getOrElse(i) { i }, 34.dp) }
                        BasicTextField(
                            value = n,
                            onValueChange = { names[i] = it; persist() },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            textStyle = TextStyle(
                                color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Black,
                                textAlign = TextAlign.End
                            ),
                            cursorBrush = SolidColor(Gold),
                            decorationBox = { inner ->
                                Box(contentAlignment = Alignment.CenterEnd) {
                                    if (n.isEmpty()) Text("لاعب ${i + 1}", color = Color(0x99FFFFFF), fontSize = 12.sp)
                                    inner()
                                }
                            }
                        )
                        if (names.size > min) {
                            Box(
                                Modifier.size(24.dp).clip(CircleShape).background(Color(0x33000000))
                                    .clickable { names.removeAt(i); avatars.removeAt(i); editing = null; persist() },
                                contentAlignment = Alignment.Center
                            ) { Image(painterResource(R.drawable.ic_close), null, Modifier.size(11.dp)) }
                        }
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        CardBox(color = Surface1.copy(alpha = 0.9f), radius = 20.dp) {
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                repeat(AVATAR_COUNT) { id ->
                    val target = editing ?: names.lastIndex.coerceAtLeast(0)
                    Box(Modifier.clickable {
                        if (target in avatars.indices) { avatars[target] = id; persist(); editing = null }
                    }) {
                        Avatar(id, if (avatars.getOrNull(target) == id) 54.dp else 46.dp)
                    }
                }
            }
        }

        Box(
            Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(22.dp))
                .clickable { names.add(""); avatars.add(names.size % AVATAR_COUNT); persist() }
                .drawBehind {
                    drawRoundRect(
                        Gold.copy(alpha = 0.8f),
                        style = Stroke(width = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f))),
                        cornerRadius = CornerRadius(50f, 50f)
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Image(painterResource(R.drawable.ic_add), null, Modifier.size(18.dp))
                Text("إضافة لاعب", color = Gold, fontSize = 17.sp, fontWeight = FontWeight.Black)
            }
        }

        if (names.any { it.isNotBlank() }) {
            TextButton(onClick = { confirmClear = true }) {
                Text("مسح كل الأسماء", color = Red, fontWeight = FontWeight.Bold)
            }
        }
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
                    avatars.clear()
                    repeat(maxOf(min, 3)) { names.add(""); avatars.add(it % AVATAR_COUNT) }
                    editing = null
                    persist()
                    confirmClear = false
                }) { Text("امسح", color = Red) }
            },
            dismissButton = {
                TextButton({ confirmClear = false }) { Text("إلغاء") }
            },
            containerColor = Surface2
        )
    }
}

/** شاشة تمرير الموبايل — كارت سايبر داكن بحواف سماوي ووردي */
@Composable
fun PassGate(name: String, avatar: Int, onReady: () -> Unit) {
    LaunchedEffect(name) { Sound.pass() }
    CyberPass(name)
    Big("أنا جاهز") { onReady() }
}

@Composable
private fun CyberPass(name: String) {
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(CyberBg)
            .border(1.dp, Color(0xFF141C2B), RoundedCornerShape(14.dp))
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 34.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "ادي الموبايل لـ $name عشان يعرف دوره ولا لا!",
                fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White,
                textAlign = TextAlign.Center, lineHeight = 32.sp
            )
            Spacer(Modifier.height(10.dp))
            Text("متوريهوش لحد", fontSize = 13.sp, color = Color(0x8CFFFFFF))
        }
        Corner(Alignment.TopStart, Cyan, right = false, bottom = false)
        Corner(Alignment.TopEnd, NeonPink, right = true, bottom = false)
        Corner(Alignment.BottomStart, Cyan, right = false, bottom = true)
        Corner(Alignment.BottomEnd, NeonPink, right = true, bottom = true)
        Gem(Modifier.align(Alignment.BottomCenter).offset(y = 10.dp))
    }
}

@Composable
private fun BoxScope.Corner(alignment: Alignment, color: Color, right: Boolean, bottom: Boolean) {
    Canvas(Modifier.align(alignment).padding(8.dp).size(28.dp)) {
        val w = size.width
        val h = size.height
        val sw = 3.dp.toPx()
        val x0 = if (right) w else 0f
        val y0 = if (bottom) h else 0f
        val x1 = if (right) 0f else w
        val y1 = if (bottom) 0f else h
        drawLine(color, Offset(x0, y0), Offset(x1, y0), strokeWidth = sw, cap = StrokeCap.Round)
        drawLine(color, Offset(x0, y0), Offset(x0, y1), strokeWidth = sw, cap = StrokeCap.Round)
    }
}

@Composable
private fun Gem(modifier: Modifier = Modifier) {
    Canvas(modifier.size(34.dp, 22.dp)) {
        val w = size.width
        val h = size.height
        val left = Path().apply {
            moveTo(w / 2f, 0f); lineTo(w / 2f, h); lineTo(0f, h / 2f); close()
        }
        val right = Path().apply {
            moveTo(w / 2f, 0f); lineTo(w, h / 2f); lineTo(w / 2f, h); close()
        }
        drawPath(left, Cyan)
        drawPath(right, NeonPink)
    }
}

@Composable
private fun Confetti() {
    val palette = listOf(Color(0xFFFFC107), Color(0xFFFF5A4F), Color(0xFF4DA3FF), Color(0xFF34D058), Color(0xFFB36BFF))
    Canvas(Modifier.fillMaxSize()) {
        val r = Random(7)
        repeat(60) {
            val x = r.nextFloat() * size.width
            val y = r.nextFloat() * size.height * 0.6f
            val c = palette[r.nextInt(palette.size)]
            rotate(r.nextFloat() * 360f, Offset(x, y)) {
                drawRect(c, Offset(x, y), Size(8f + r.nextFloat() * 6f, 14f + r.nextFloat() * 10f))
            }
        }
    }
}

@Composable
fun ResultScreen(r: Screen.Result, onHome: () -> Unit, onReplay: (Screen) -> Unit) {
    val ctx = LocalContext.current
    LaunchedEffect(Unit) { Sound.win() }
    Stage {
        Confetti()
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
                .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Spacer(Modifier.height(40.dp))
            Text(r.title, fontSize = 30.sp, fontWeight = FontWeight.Black, color = Gold, textAlign = TextAlign.Center)
            WordCard { Text(r.body, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center) }
            Spacer(Modifier.height(10.dp))
            r.replay?.let { Big("دور جديد") { onReplay(it) } }
            Big("تغيير اللعبة", container = Surface1, content = OnSurface) { onHome() }
            Spacer(Modifier.height(20.dp))
        }
    }
}
