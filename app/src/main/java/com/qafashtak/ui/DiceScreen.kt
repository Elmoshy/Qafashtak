package com.qafashtak.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qafashtak.settings.Alerts
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val dicePanel = Color(0xFF1D5A7A)
private val dicePanelDeep = Color(0xFF14364B)
private const val DIE_SIZE = 170
private val pipColor = Color(0xFF2B2412)

/** every face carries its own colour, like the dice app */
private fun faceColor(face: Int) = when (face) {
    1 -> Color(0xFFE08A2B)
    2 -> Color(0xFF8DC63F)
    3 -> Color(0xFFC9BE3E)
    4 -> Color(0xFF8B5CF6)
    5 -> Color(0xFF3BA55D)
    else -> Color(0xFFD64550)
}

@Composable
private fun Die(face: Int, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val s = minOf(size.width, size.height) * 0.92f
        val left = (size.width - s) / 2f
        val top = (size.height - s) / 2f
        drawRoundRect(
            color = color,
            topLeft = Offset(left, top),
            size = Size(s, s),
            cornerRadius = CornerRadius(s * 0.22f, s * 0.22f)
        )
        val r = s * 0.095f
        val a = s * 0.27f
        val b = s * 0.5f
        val c = s * 0.73f
        val pips: List<Offset> = when (face) {
            1 -> listOf(Offset(b, b))
            2 -> listOf(Offset(a, a), Offset(c, c))
            3 -> listOf(Offset(a, a), Offset(b, b), Offset(c, c))
            4 -> listOf(Offset(a, a), Offset(c, a), Offset(a, c), Offset(c, c))
            5 -> listOf(Offset(a, a), Offset(c, a), Offset(b, b), Offset(a, c), Offset(c, c))
            else -> listOf(
                Offset(a, s * 0.2f), Offset(c, s * 0.2f),
                Offset(a, b), Offset(c, b),
                Offset(a, s * 0.8f), Offset(c, s * 0.8f)
            )
        }
        pips.forEach { drawCircle(pipColor, r, Offset(left + it.x, top + it.y)) }
    }
}

@Composable
fun DiceScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var face by remember { mutableIntStateOf(6) }
    var rolling by remember { mutableStateOf(false) }
    val turn = remember { Animatable(0f) }
    val lift = remember { Animatable(1f) }
    val sway = remember { Animatable(0f) }
    val faceTint by animateColorAsState(faceColor(face), tween(140), label = "tint")

    fun roll() {
        if (rolling) return
        rolling = true
        Alerts.buzz(ctx, 20)
        scope.launch {
            lift.animateTo(1.1f, tween(110))
            repeat(3) {
                turn.animateTo(90f, tween(120, easing = FastOutSlowInEasing))
                face = (1..6).random()
                turn.snapTo(-90f)
                sway.animateTo(if (it % 2 == 0) 10f else -10f, tween(90))
                turn.animateTo(0f, tween(120, easing = FastOutSlowInEasing))
                delay(25)
            }
            face = (1..6).random()
            turn.animateTo(90f, tween(150, easing = FastOutSlowInEasing))
            face = (1..6).random()
            turn.snapTo(-90f)
            sway.animateTo(0f, tween(120))
            turn.animateTo(0f, tween(150, easing = FastOutSlowInEasing))
            lift.animateTo(1f, tween(140))
            Alerts.buzz(ctx, 55)
            rolling = false
        }
    }

    Page("الزهر", onBack = onBack, bottom = { Big("ارمي") { roll() } }) {
        Box(
            Modifier.fillMaxWidth().height(360.dp).clip(RoundedCornerShape(28.dp))
                .background(Brush.verticalGradient(listOf(dicePanel, dicePanelDeep)))
                .clickable { roll() },
            contentAlignment = Alignment.Center
        ) {
            Die(
                face,
                faceTint,
                Modifier.size(DIE_SIZE.dp).graphicsLayer {
                    rotationY = turn.value
                    rotationZ = turn.value * 0.05f + sway.value * 0.4f
                    translationX = sway.value * density
                    scaleX = lift.value
                    scaleY = lift.value
                    cameraDistance = 14f * density
                }
            )
        }
        Text(
            if (rolling) "بتترمي..." else "دوس على النرد يترمي",
            fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Muted, textAlign = TextAlign.Center
        )
    }
}
