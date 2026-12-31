package com.qafashtak.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qafashtak.R
import kotlinx.coroutines.delay

val Gold = Color(0xFFF5B301)
val GoldSoft = Color(0xFFFFD866)
val Ink = Color(0xFF14204F)
val Cream = Color(0xFFFFF3DC)
val Deep = Color(0xFF1E1145)
val Violet = Color(0xFF3B1D5E)
val Magenta = Color(0xFF7A2B7F)
val Surface1 = Color(0xFF3A2063)
val Surface2 = Color(0xFF4A2A78)
val OnSurface = Color(0xFFF4F6FF)
val Muted = Color(0xFFC9CFEA)
val Green = Color(0xFF2E9E5F)
val Red = Color(0xFFD64550)
val Blue = Color(0xFF3E7FD0)
val Pink = Color(0xFFC0508B)
val Orange = Color(0xFFC0492F)
val Line = Color(0x33FFFFFF)

val rowColors = listOf(Pink, Blue, Color(0xFF5B3A8E), Green, Orange, Color(0xFF3B2B6B))

/** the animated arcade stage taken from the design: layered gradients, drifting glows and diagonal stripes */
@Composable
fun Stage(content: @Composable BoxScope.() -> Unit) {
    Box(Modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRect(
                Brush.linearGradient(
                    colorStops = arrayOf(
                        0f to Color(0xFF251C58),
                        0.18f to Color(0xFF2A1A58),
                        0.36f to Color(0xFF311654),
                        0.54f to Color(0xFF3A1352),
                        0.72f to Color(0xFF4A1150),
                        0.88f to Color(0xFF5A104C),
                        1f to Color(0xFF6C0F4A)
                    ),
                    start = Offset.Zero,
                    end = Offset(w * 2.4f, h)
                )
            )
            drawCircle(
                Brush.radialGradient(
                    colors = listOf(Color(0x598E1258), Color(0x008E1258)),
                    center = Offset(w * 0.85f, h * 0.9f),
                    radius = w * 0.75f
                ),
                radius = w * 0.75f,
                center = Offset(w * 0.85f, h * 0.9f)
            )
            val pivot = Offset(w / 2f, h / 2f)
            rotate(degrees = -45f, pivot = pivot) {
                var x = -h
                val step = w * 0.102f
                while (x < w + h) {
                    drawLine(Color(0x03FFFFFF), Offset(x, -h), Offset(x, h * 2f), strokeWidth = 1.5f * density)
                    x += step
                }
            }
            fun hatch(ax: Float, ay: Float, cx: Float, cy: Float, alpha: Color, stepRatio: Float) {
                val path = Path().apply {
                    moveTo(w * ax, h * ay)
                    lineTo(w * cx, h * cy)
                    lineTo(w * ax, h * cy)
                    close()
                }
                clipPath(path) {
                    rotate(degrees = -45f, pivot = pivot) {
                        var x = -h
                        val step = w * stepRatio
                        while (x < w + h) {
                            drawLine(alpha, Offset(x, -h), Offset(x, h * 2f), strokeWidth = 2f * density)
                            x += step
                        }
                    }
                }
            }
            hatch(1f, 0f, 1f, 0.44f, Color(0x21FFFFFF), 0.028f)
            hatch(0f, 1f, 0f, 0.56f, Color(0x16FFFFFF), 0.028f)
            val dot = w * 0.07f
            var gy = dot * 0.5f
            while (gy < h) {
                var gx = dot * 0.5f
                while (gx < w) {
                    drawCircle(Color(0x12FFFFFF), radius = 1.2f * density, center = Offset(gx, gy))
                    gx += dot
                }
                gy += dot
            }
            val marks = listOf(
                0.14f to 0.12f, 0.31f to 0.21f, 0.65f to 0.10f, 0.88f to 0.49f,
                0.21f to 0.60f, 0.59f to 0.74f, 0.81f to 0.86f, 0.40f to 0.92f,
                0.11f to 0.41f, 0.94f to 0.68f, 0.52f to 0.32f, 0.80f to 0.18f
            )
            val arm = 6f * density
            marks.forEach { (mx, my) ->
                val c = Offset(w * mx, h * my)
                drawLine(Color(0x33FFFFFF), Offset(c.x - arm, c.y), Offset(c.x + arm, c.y), strokeWidth = 1.6f * density)
                drawLine(Color(0x33FFFFFF), Offset(c.x, c.y - arm), Offset(c.x, c.y + arm), strokeWidth = 1.6f * density)
            }
            listOf(
                Triple(w * 0.14f, h * 0.79f, w * 0.52f),
                Triple(w * 0.14f, h * 0.79f, w * 0.70f),
                Triple(w * 1.0f, h * 0.23f, w * 0.31f),
                Triple(w * -0.07f, h * 0.99f, w * 0.43f)
            ).forEach { (cx, cy, r) ->
                drawCircle(Color(0x14FFFFFF), radius = r, center = Offset(cx, cy), style = Stroke(2.5f * density))
            }
            drawRoundRect(
                color = Color(0x66A7F3D0),
                topLeft = Offset(w * 0.92f, h * 0.02f),
                size = Size(w * 0.16f, 4f * density),
                cornerRadius = CornerRadius(4f * density)
            )
        }
        content()
    }
}

/** coloured neon glow under a card, like the design's neon-* classes */
fun Modifier.neon(color: Color, radius: Dp = 16.dp, shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(22.dp)): Modifier =
    this.shadow(radius, shape, clip = false, ambientColor = color.copy(alpha = 0.9f), spotColor = color)

/** staggered fade-up entrance used across the design */
@Composable
fun Enter(index: Int = 0, content: @Composable BoxScope.() -> Unit) {
    val anim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(index * 40L)
        anim.animateTo(1f, tween(350, easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)))
    }
    Box(Modifier.graphicsLayer { alpha = anim.value; translationY = (1f - anim.value) * 22f }, content = content)
}

@Composable
private fun PageHeader(title: String, badge: String?, onBack: (() -> Unit)?) {
    Row(Modifier.fillMaxWidth().height(52.dp), verticalAlignment = Alignment.CenterVertically) {
        if (onBack != null) CircleBack(onBack) else Spacer(Modifier.size(44.dp))
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            Text(title, fontSize = 26.sp, fontWeight = FontWeight.Black, color = Gold, textAlign = TextAlign.Center)
        }
        if (badge != null) Badge(badge) else Spacer(Modifier.size(44.dp))
    }
}

/**
 * Fixed header on top, one content area under it, and an optional pinned action
 * at the bottom. The content area never scrolls as a whole unless scroll is on;
 * a screen with a long list puts that list in its own scrolling column so
 * everything else stays where it is.
 */
@Composable
fun Page(
    title: String,
    badge: String? = null,
    onBack: (() -> Unit)? = null,
    bottom: (@Composable () -> Unit)? = null,
    scroll: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    Stage {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(8.dp))
                PageHeader(title, badge, onBack)
            }
            if (scroll) {
                Column(
                    Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    content = content
                )
            } else {
                Column(
                    Modifier.weight(1f).fillMaxWidth().padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    content = content
                )
            }
            if (bottom != null) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp)) { bottom() }
            }
        }
    }
}

/** the part of a screen that is allowed to scroll when it grows past the screen */
@Composable
fun BodyList(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content
    )
}

@Composable
fun CircleBack(onClick: () -> Unit) {
    Box(
        Modifier.size(44.dp).clip(CircleShape).background(Surface1).border(1.dp, Line, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(16.dp)) {
            val w = size.width
            val h = size.height
            val p = Path().apply {
                moveTo(w * 0.36f, h * 0.14f)
                lineTo(w * 0.76f, h * 0.5f)
                lineTo(w * 0.36f, h * 0.86f)
            }
            drawPath(p, OnSurface, style = Stroke(width = w * 0.18f, cap = StrokeCap.Round))
        }
    }
}

@Composable
fun Badge(text: String, dot: Boolean = false) {
    Row(
        Modifier.clip(RoundedCornerShape(50)).background(Surface1).border(1.dp, Line, RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (dot) Box(Modifier.size(8.dp).clip(CircleShape).background(Green))
        Text(text, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = OnSurface)
    }
}

@Composable
fun Big(
    text: String, enabled: Boolean = true,
    container: Color = Gold, content: Color = Ink, onClick: () -> Unit
) = Button(
    onClick, Modifier.fillMaxWidth().height(56.dp), enabled = enabled,
    shape = RoundedCornerShape(50),
    colors = ButtonDefaults.buttonColors(
        containerColor = container, contentColor = content,
        disabledContainerColor = Color(0x33FFFFFF), disabledContentColor = Color(0x88FFFFFF)
    )
) { Text(text, fontSize = 18.sp, fontWeight = FontWeight.Black) }

/** flat rounded purple card */
@Composable
fun CardBox(
    modifier: Modifier = Modifier,
    color: Color = Surface1,
    radius: Dp = 24.dp,
    borderColor: Color = Line,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier.fillMaxWidth().clip(RoundedCornerShape(radius)).background(color)
            .border(1.dp, borderColor, RoundedCornerShape(radius)).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = content
    )
}

/** cream card for the secret word / role */
@Composable
fun WordCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(24.dp)
    CompositionLocalProvider(LocalContentColor provides Ink) {
        Column(
            modifier.fillMaxWidth().background(Cream, shape).border(2.dp, Gold, shape).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content
        )
    }
}

@Composable
fun SectionLabel(text: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        Text(text, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Muted)
    }
}

/** full width coloured player row */
@Composable
fun PlayerRow(
    name: String,
    avatar: Int,
    color: Color,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    val shape = RoundedCornerShape(22.dp)
    Row(
        Modifier.fillMaxWidth().height(64.dp).clip(shape).background(color)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Avatar(avatar, 44.dp)
        Text(
            name, Modifier.weight(1f), fontSize = 18.sp, fontWeight = FontWeight.Black,
            color = Color.White, maxLines = 1
        )
        trailing?.invoke()
    }
}

private val AvatarRes = listOf(
    R.drawable.av_1, R.drawable.av_2, R.drawable.av_3, R.drawable.av_4, R.drawable.av_5,
    R.drawable.av_6, R.drawable.av_7, R.drawable.av_8, R.drawable.av_9, R.drawable.av_10
)
const val AVATAR_COUNT = 10

fun avatarRes(id: Int): Int = AvatarRes[((id % AVATAR_COUNT) + AVATAR_COUNT) % AVATAR_COUNT]

@Composable
fun Avatar(id: Int, diameter: Dp) {
    Image(
        painterResource(avatarRes(id)), null,
        Modifier.size(diameter).clip(CircleShape).border(2.dp, Gold, CircleShape),
        contentScale = ContentScale.Crop
    )
}

@Composable
fun Stepper(label: String, value: Int, min: Int, max: Int, onChange: (Int) -> Unit) {
    CardBox(color = Surface1) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StepButton("+", value < max) { onChange(value + 1) }
            Text("$value", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Gold)
            StepButton("−", value > min) { onChange(value - 1) }
            Text(label, Modifier.weight(1f), fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
        }
    }
}

@Composable
private fun StepButton(text: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.size(38.dp).clip(CircleShape)
            .background(if (enabled) Color(0x33FFFFFF) else Color(0x14FFFFFF))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Text(text, fontSize = 22.sp, fontWeight = FontWeight.Black, color = if (enabled) Gold else Muted) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> ChipRow(label: String, items: List<T>, selected: T, name: (T) -> String, onSelect: (T) -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionLabel(label)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items.forEach { item ->
                val on = item == selected
                Box(
                    Modifier.weight(1f).height(42.dp).clip(RoundedCornerShape(50))
                        .background(if (on) Gold else Surface1)
                        .border(1.dp, if (on) Gold else Line, RoundedCornerShape(50))
                        .clickable { onSelect(item) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        name(item), fontSize = 15.sp, fontWeight = FontWeight.Bold,
                        color = if (on) Ink else OnSurface
                    )
                }
            }
        }
    }
}

/** scratch-off card: the content hides under a silver layer until you scribble on it */
@Composable
fun ScratchCard(onRevealed: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(24.dp)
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
        Modifier.fillMaxWidth().height(220.dp).clip(shape).background(Cream)
            .border(2.dp, Gold, shape).onSizeChanged { box = it }
    ) {
        CompositionLocalProvider(LocalContentColor provides Ink) {
            Column(
                Modifier.fillMaxSize().padding(18.dp),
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
                    Text("اخربش هنا بصباعك", fontSize = 22.sp, fontWeight = FontWeight.Black, color = Color(0xFF3A3F5C))
                }
            }
        }
    }
}

/** clickable without the ripple/semantics noise for small pill buttons */
fun Modifier.clickableNoRipple(enabled: Boolean = true, onClick: () -> Unit): Modifier =
    this.then(Modifier.clickable(enabled = enabled, onClick = onClick))
