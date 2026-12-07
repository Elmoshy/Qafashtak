package com.qafashtak.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Gold = Color(0xFFF5B301)
val Navy = Color(0xFF1E2A78)
val Ink = Color(0xFF14204F)
val Cream = Color(0xFFFFF3DC)
val Orange = Color(0xFFE8590C)
val Red = Color(0xFFD62828)
val Green = Color(0xFF22A745)
val Blue = Color(0xFF2F4BD6)

/** dark navy night: festive string lights on top and two lanterns at the bottom */
@Composable
fun Backdrop(lights: Boolean) {
    if (!lights) return
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val colors = listOf(
            Color(0xFFFF5A4F), Color(0xFF4DA3FF), Color(0xFF34D058), Color(0xFFFFB020),
            Color(0xFFFF5A4F), Color(0xFF4DA3FF), Color(0xFF34D058), Color(0xFFFFB020)
        )
        val p0 = Offset(0f, 10f); val p1 = Offset(w / 2f, 130f); val p2 = Offset(w, 10f)
        val wire = Path().apply { moveTo(p0.x, p0.y); quadraticBezierTo(p1.x, p1.y, p2.x, p2.y) }
        drawPath(wire, Color(0xFF3A4170), style = Stroke(width = 3f))
        colors.forEachIndexed { i, c ->
            val t = (i + 0.5f) / colors.size
            val u = 1f - t
            val x = u * u * p0.x + 2 * u * t * p1.x + t * t * p2.x
            val y = u * u * p0.y + 2 * u * t * p1.y + t * t * p2.y + 14f
            drawCircle(c.copy(alpha = 0.25f), 26f, Offset(x, y))
            drawCircle(c, 11f, Offset(x, y))
        }
        listOf(w * 0.08f, w * 0.92f).forEach { lx ->
            val ly = h * 0.97f
            drawCircle(Color(0x33FFB020), w * 0.13f, Offset(lx, ly - 70f))
            drawRoundRect(Color(0xFF3B3F7A), Offset(lx - 34f, ly - 150f), Size(68f, 120f), CornerRadius(14f, 14f))
            drawRoundRect(Color(0xFFFFB020), Offset(lx - 22f, ly - 130f), Size(44f, 80f), CornerRadius(10f, 10f))
        }
    }
}

@Composable
fun Page(
    title: String,
    lights: Boolean = false,
    behind: @Composable () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF1A2150), Color(0xFF0E1330))))
    ) {
        Backdrop(lights)
        behind()
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
                .verticalScroll(rememberScrollState()).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (lights) Spacer(Modifier.height(24.dp))
            if (title.isNotEmpty())
                Text(title, fontSize = 30.sp, fontWeight = FontWeight.Black, color = Gold)
            content()
        }
    }
}

/** cream card with gold border (secret word / role / headline) */
@Composable
fun WordCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(28.dp)
    CompositionLocalProvider(LocalContentColor provides Ink) {
        Column(
            modifier.fillMaxWidth().background(Cream, shape).border(3.dp, Gold, shape).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content
        )
    }
}

@Composable
fun Big(
    text: String, enabled: Boolean = true,
    container: Color = Gold, content: Color = Ink, onClick: () -> Unit
) = Button(
    onClick, Modifier.fillMaxWidth().height(58.dp), enabled = enabled,
    shape = RoundedCornerShape(18.dp),
    colors = ButtonDefaults.buttonColors(
        containerColor = container, contentColor = content,
        disabledContainerColor = Color(0x33FFFFFF), disabledContentColor = Color(0x88FFFFFF)
    )
) { Text(text, fontSize = 18.sp, fontWeight = FontWeight.Bold) }

@Composable
fun Stepper(label: String, value: Int, min: Int, max: Int, onChange: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton({ if (value > min) onChange(value - 1) }) { Text("-") }
            Text("$value", fontSize = 22.sp, fontWeight = FontWeight.Black, color = Gold)
            OutlinedButton({ if (value < max) onChange(value + 1) }) { Text("+") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> ChipRow(label: String, items: List<T>, selected: T, name: (T) -> String, onSelect: (T) -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items.forEach { FilterChip(it == selected, { onSelect(it) }, { Text(name(it)) }) }
        }
    }
}

/** scratch-off card: the content hides under a silver layer until you scribble on it */
@Composable
fun ScratchCard(onRevealed: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(28.dp)
    val points = remember { mutableStateListOf<Offset>() }
    var cells by remember { mutableStateOf(setOf<Int>()) }
    var revealed by remember { mutableStateOf(false) }
    var box by remember { mutableStateOf(IntSize.Zero) }

    fun scratch(p: Offset) {
        if (revealed) return
        points.add(p)
        if (box.width > 0 && box.height > 0) {
            val cx = (p.x / box.width * 8).toInt().coerceIn(0, 7)
            val cy = (p.y / box.height * 5).toInt().coerceIn(0, 4)
            cells = cells + (cy * 8 + cx)
            if (cells.size >= 14) { revealed = true; onRevealed() }
        }
    }

    Box(
        Modifier.fillMaxWidth().height(230.dp).clip(shape).background(Cream)
            .border(3.dp, Gold, shape).onSizeChanged { box = it }
    ) {
        CompositionLocalProvider(LocalContentColor provides Ink) {
            Column(
                Modifier.fillMaxSize().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                content = content
            )
        }
        if (!revealed) {
            Canvas(
                Modifier.fillMaxSize()
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { scratch(it) },
                            onDrag = { change, _ -> change.consume(); scratch(change.position) }
                        )
                    }
            ) {
                drawRect(Brush.linearGradient(listOf(Color(0xFFC9CCD6), Color(0xFF8E93A6), Color(0xFFD5D8E0))))
                points.forEach { drawCircle(Color.Black, 44f, it, blendMode = BlendMode.Clear) }
            }
            if (points.size < 4) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("اخربش هنا بصباعك ✋", fontSize = 22.sp, fontWeight = FontWeight.Black, color = Color(0xFF3A3F5C))
                }
            }
        }
    }
}

private val avSkins = listOf(0xFFF2C9A0, 0xFFD9A06B, 0xFFB9774A, 0xFFF7D9BC, 0xFF8D5A36, 0xFFE8B98B, 0xFFC68642, 0xFFF1C27D).map { Color(it) }
private val avHairs = listOf(0xFF2B1B10, 0xFF1A1A1A, 0xFF6B3E1E, 0xFF3A2416, 0xFF111111, 0xFF8A5A2B, 0xFF222222, 0xFF4A2C17).map { Color(it) }
private val avBgs = listOf(0xFFFF8A65, 0xFF4FC3F7, 0xFFBA68C8, 0xFF81C784, 0xFFFFD54F, 0xFFE57373, 0xFF7986CB, 0xFF4DB6AC).map { Color(it) }
private val avShirts = listOf(0xFF3F51B5, 0xFFD62828, 0xFF2E7D32, 0xFFF5B301, 0xFF6A1B9A, 0xFF00838F, 0xFFEF6C00, 0xFF455A64).map { Color(it) }

/** little cartoon avatar drawn in code (8 variants) */
@Composable
fun Avatar(index: Int, diameter: Dp) {
    val i = ((index % 8) + 8) % 8
    Canvas(Modifier.size(diameter)) {
        val s = this.size.minDimension
        drawCircle(avBgs[i], s / 2f)
        val circle = Path().apply { addOval(Rect(0f, 0f, s, s)) }
        clipPath(circle) {
            drawOval(avShirts[i], Offset(s * 0.12f, s * 0.70f), Size(s * 0.76f, s * 0.55f))
            if (i == 7) drawOval(Color(0xFF6D4C9F), Offset(s * 0.2f, s * 0.12f), Size(s * 0.6f, s * 0.68f))
            if (i == 2 || i == 4) drawOval(avHairs[i], Offset(s * 0.22f, s * 0.2f), Size(s * 0.56f, s * 0.62f))
            drawOval(avSkins[i], Offset(s * 0.28f, s * 0.22f), Size(s * 0.44f, s * 0.5f))
            if (i != 7 && i != 5) drawArc(avHairs[i], 180f, 180f, true, Offset(s * 0.26f, s * 0.17f), Size(s * 0.48f, s * 0.34f))
            if (i == 3) drawArc(avHairs[i], 0f, 180f, true, Offset(s * 0.3f, s * 0.46f), Size(s * 0.4f, s * 0.28f))
            drawCircle(Color(0xFF1B1B1B), s * 0.03f, Offset(s * 0.42f, s * 0.45f))
            drawCircle(Color(0xFF1B1B1B), s * 0.03f, Offset(s * 0.58f, s * 0.45f))
            if (i == 1) {
                drawCircle(Color.Black, s * 0.07f, Offset(s * 0.42f, s * 0.45f), style = Stroke(s * 0.015f))
                drawCircle(Color.Black, s * 0.07f, Offset(s * 0.58f, s * 0.45f), style = Stroke(s * 0.015f))
            }
            drawArc(
                Color(0xFF7A2E2E), 20f, 140f, false, Offset(s * 0.4f, s * 0.5f), Size(s * 0.2f, s * 0.12f),
                style = Stroke(width = s * 0.03f, cap = StrokeCap.Round)
            )
        }
    }
}
