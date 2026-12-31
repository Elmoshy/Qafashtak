package com.qafashtak.ui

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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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

/** shared purple stage: vertical gradient with faint diagonal stripes */
@Composable
fun Stage(content: @Composable BoxScope.() -> Unit) {
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Deep, Violet, Magenta)))) {
        Canvas(Modifier.fillMaxSize()) {
            val step = size.width / 6f
            var x = -size.height
            while (x < size.width + size.height) {
                drawLine(Color(0x10FFFFFF), Offset(x, 0f), Offset(x + size.height, size.height), strokeWidth = 12f)
                x += step
            }
        }
        content()
    }
}

@Composable
fun Page(
    title: String,
    badge: String? = null,
    onBack: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Stage {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
                .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth().height(52.dp), verticalAlignment = Alignment.CenterVertically) {
                if (onBack != null) CircleBack(onBack) else Spacer(Modifier.size(44.dp))
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(title, fontSize = 28.sp, fontWeight = FontWeight.Black, color = Gold, textAlign = TextAlign.Center)
                }
                if (badge != null) Badge(badge) else Spacer(Modifier.size(44.dp))
            }
            Spacer(Modifier.height(10.dp))
            Column(
                Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                content = content
            )
            Spacer(Modifier.height(28.dp))
        }
    }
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
                    Text("اخربش هنا بصباعك ✋", fontSize = 22.sp, fontWeight = FontWeight.Black, color = Color(0xFF3A3F5C))
                }
            }
        }
    }
}

/** clickable without the ripple/semantics noise for small pill buttons */
fun Modifier.clickableNoRipple(enabled: Boolean = true, onClick: () -> Unit): Modifier =
    this.then(Modifier.clickable(enabled = enabled, onClick = onClick))
