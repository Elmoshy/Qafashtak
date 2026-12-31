package com.qafashtak.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qafashtak.settings.Alerts
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val dicePanel = Color(0xFF1D5A7A)
private val dicePanelDeep = Color(0xFF14364B)

@Composable
private fun Die(face: Int, size: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size)) {
        val s = this.size.minDimension
        drawRoundRect(
            color = Cream,
            size = androidx.compose.ui.geometry.Size(s, s),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.22f, s * 0.22f)
        )
        val r = s * 0.085f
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
        pips.forEach { drawCircle(Ink, r, it) }
    }
}

@Composable
fun DiceScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var face by remember { mutableIntStateOf(6) }
    var rolling by remember { mutableStateOf(false) }
    val scale = remember { Animatable(1f) }
    val tilt = remember { Animatable(0f) }

    fun roll() {
        if (rolling) return
        rolling = true
        Alerts.buzz(ctx, 25)
        scope.launch {
            repeat(7) { i ->
                face = (1..6).random()
                tilt.animateTo(if (i % 2 == 0) 14f else -14f, tween(50))
                delay(50)
            }
            face = (1..6).random()
            scale.animateTo(1.12f, spring(dampingRatio = 0.35f, stiffness = 900f))
            scale.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 600f))
            tilt.animateTo(0f, tween(120))
            Alerts.buzz(ctx, 55)
            rolling = false
        }
    }

    Page("الزهر", onBack = onBack) {
        Column(
            Modifier.fillMaxWidth().height(440.dp).clip(RoundedCornerShape(28.dp))
                .background(Brush.verticalGradient(listOf(dicePanel, dicePanelDeep)))
                .clickable { roll() },
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Die(
                face, 190.dp,
                Modifier.graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                    rotationZ = tilt.value
                }
            )
            Spacer(Modifier.height(28.dp))
            Text("$face", fontSize = 44.sp, fontWeight = FontWeight.Black, color = Color.White)
            Spacer(Modifier.height(6.dp))
            Text(
                if (rolling) "بتترمي..." else "دوس على النرد يترمي",
                fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xCCFFFFFF), textAlign = TextAlign.Center
            )
        }
        Big("ارمي") { roll() }
    }
}
