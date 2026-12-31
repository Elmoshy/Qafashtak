package com.qafashtak.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qafashtak.R
import com.qafashtak.settings.Alerts
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** every face carries its own colour, like the dice app */
private fun faceColor(face: Int) = when (face) {
    1 -> Color(0xFFE08A2B)
    2 -> Color(0xFF8DC63F)
    3 -> Color(0xFFC9BE3E)
    4 -> Color(0xFF8B5CF6)
    5 -> Color(0xFF3BA55D)
    else -> Color(0xFFD64550)
}

/** pips sit in the middle of the screen, sized like the reference app */
@Composable
private fun Pips(face: Int, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val box = minOf(size.width, size.height) * 0.62f
        val left = (size.width - box) / 2f
        val top = (size.height - box) / 2f
        val r = box * 0.135f
        val a = box * 0.19f
        val b = box * 0.5f
        val c = box * 0.81f
        val points: List<Offset> = when (face) {
            1 -> listOf(Offset(b, b))
            2 -> listOf(Offset(a, a), Offset(c, c))
            3 -> listOf(Offset(a, a), Offset(b, b), Offset(c, c))
            4 -> listOf(Offset(a, a), Offset(c, a), Offset(a, c), Offset(c, c))
            5 -> listOf(Offset(a, a), Offset(c, a), Offset(b, b), Offset(a, c), Offset(c, c))
            else -> listOf(
                Offset(a, box * 0.13f), Offset(c, box * 0.13f),
                Offset(a, b), Offset(c, b),
                Offset(a, box * 0.87f), Offset(c, box * 0.87f)
            )
        }
        points.forEach { drawCircle(Color(0x59000000), r, Offset(left + it.x, top + it.y)) }
    }
}

@Composable
fun DiceScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var face by remember { mutableIntStateOf(4) }
    var rolling by remember { mutableStateOf(false) }
    val turn = remember { Animatable(0f) }
    val lift = remember { Animatable(1f) }
    val tint by animateColorAsState(faceColor(face), tween(150), label = "tint")

    fun roll() {
        if (rolling) return
        rolling = true
        Alerts.buzz(ctx, 20)
        scope.launch {
            lift.animateTo(1.06f, tween(110))
            repeat(4) {
                turn.animateTo(90f, tween(120, easing = FastOutSlowInEasing))
                face = (1..6).random()
                turn.snapTo(-90f)
                turn.animateTo(0f, tween(120, easing = FastOutSlowInEasing))
                delay(20)
            }
            face = (1..6).random()
            lift.animateTo(1f, tween(140))
            Alerts.buzz(ctx, 55)
            rolling = false
        }
    }

    Box(
        Modifier.fillMaxSize().background(tint).statusBarsPadding().navigationBarsPadding()
            .clickable { roll() }
    ) {
        Pips(
            face,
            Modifier.fillMaxSize().graphicsLayer {
                rotationY = turn.value
                scaleX = lift.value
                scaleY = lift.value
                cameraDistance = 14f * density
            }
        )

        Box(
            Modifier.align(Alignment.TopStart).padding(16.dp).size(40.dp).clip(CircleShape)
                .background(Color(0x33FFFFFF)).clickable(onClick = onBack),
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.size(15.dp)) {
                val w = size.width
                val h = size.height
                val p = androidx.compose.ui.graphics.Path().apply {
                    moveTo(w * 0.36f, h * 0.14f)
                    lineTo(w * 0.76f, h * 0.5f)
                    lineTo(w * 0.36f, h * 0.86f)
                }
                drawPath(p, Color.White, style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = w * 0.18f, cap = androidx.compose.ui.graphics.StrokeCap.Round
                ))
            }
        }

        Row(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(64.dp).clip(CircleShape).background(Color(0x40FFFFFF)).clickable { roll() },
                contentAlignment = Alignment.Center
            ) {
                Image(painterResource(R.drawable.ic_play), null, Modifier.size(26.dp))
            }
        }
    }
}
