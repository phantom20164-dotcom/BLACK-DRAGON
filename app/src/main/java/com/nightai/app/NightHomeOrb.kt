package com.nightai.app

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun NightHomeOrb(
    active: Boolean,
    menuOpen: Boolean,
    modifier: Modifier = Modifier.size(300.dp)
) {
    val transition = rememberInfiniteTransition(
        label = "night-orb"
    )

    val angle by transition.animateFloat(
        0f, 360f,
        infiniteRepeatable(
            tween(12000, easing = LinearEasing),
            RepeatMode.Restart
        ),
        label = "rotation"
    )

    val pulse by transition.animateFloat(
        0f, 1f,
        infiniteRepeatable(
            tween(1800, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val cyan = Color(0xFF27E7FF)
    val violet = Color(0xFF9365FF)

    Canvas(modifier) {
        val r = size.minDimension / 2f
        val c = center
        val strength = if (active || menuOpen) 1f else 0.65f
        val glow = r * (0.48f + pulse * 0.04f)

        drawCircle(
            brush = Brush.radialGradient(
                listOf(
                    cyan.copy(alpha = 0.22f * strength),
                    violet.copy(alpha = 0.08f * strength),
                    Color.Transparent
                ),
                center = c,
                radius = glow
            ),
            radius = glow,
            center = c
        )

        rotate(angle, c) {
            drawArc(
                brush = Brush.sweepGradient(
                    listOf(cyan, violet, Color.Transparent, cyan),
                    center = c
                ),
                startAngle = 0f,
                sweepAngle = 330f,
                useCenter = false,
                topLeft = Offset(
                    c.x - r * .91f,
                    c.y - r * .91f
                ),
                size = Size(r * 1.82f, r * 1.82f),
                style = Stroke(
                    r * .025f,
                    cap = StrokeCap.Round
                )
            )

            for (i in 0 until 36) {
                val t = i * Math.PI / 18
                val x = c.x + cos(t).toFloat() * r * .98f
                val y = c.y + sin(t).toFloat() * r * .98f

                drawCircle(
                    color = cyan.copy(
                        alpha = if (i % 3 == 0)
                            .75f * strength
                        else .22f * strength
                    ),
                    radius = r * .009f,
                    center = Offset(x, y)
                )
            }
        }

        rotate(-angle * 1.5f, c) {
            drawCircle(
                color = violet.copy(alpha = .8f * strength),
                radius = r * .72f,
                center = c,
                style = Stroke(
                    width = r * .018f,
                    pathEffect = PathEffect.dashPathEffect(
                        floatArrayOf(r * .23f, r * .09f)
                    )
                )
            )
        }

        rotate(angle * 2f, c) {
            drawCircle(
                color = cyan.copy(alpha = .8f * strength),
                radius = r * .52f,
                center = c,
                style = Stroke(
                    width = r * .012f,
                    pathEffect = PathEffect.dashPathEffect(
                        floatArrayOf(r * .08f, r * .05f)
                    )
                )
            )
        }

        rotate(-angle, c) {
            for (i in 0 until 12) {
                val t = i * Math.PI / 6
                val u = Offset(
                    cos(t).toFloat(),
                    sin(t).toFloat()
                )

                drawLine(
                    color = violet.copy(alpha = .65f * strength),
                    start = c + u * (r * .79f),
                    end = c + u * (r * .85f),
                    strokeWidth = r * .012f,
                    cap = StrokeCap.Round
                )
            }
        }

        drawCircle(
            brush = Brush.radialGradient(
                listOf(
                    Color.White.copy(alpha = .9f * strength),
                    cyan.copy(alpha = .8f * strength),
                    violet.copy(alpha = .12f),
                    Color.Transparent
                ),
                center = c,
                radius = r * (.20f + .025f * pulse)
            ),
            radius = r * (.20f + .025f * pulse),
            center = c
        )
    }
}
