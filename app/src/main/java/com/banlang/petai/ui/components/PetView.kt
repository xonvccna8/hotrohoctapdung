package com.banlang.petai.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.banlang.petai.models.PetState
import com.banlang.petai.models.PetSpecies

enum class PetMood {
    IDLE,
    HAPPY,
    SAD,
    SLEEPY,
    EATING,
    HUNGRY,
    DANCING,
    SINGING,
    BATHING
}

@Composable
fun PetView(
    petState: PetState,
    mood: PetMood,
    modifier: Modifier = Modifier,
    bounce: Boolean = false
) {
    val infinite = rememberInfiniteTransition(label = "pet-bounce")
    val yOffset by infinite.animateFloat(
        initialValue = 0f,
        targetValue = when {
            mood == PetMood.DANCING -> -18f
            mood == PetMood.SINGING -> -8f
            bounce -> -12f
            else -> 0f
        },
        animationSpec = infiniteRepeatable(tween(if (mood == PetMood.DANCING) 260 else 900), RepeatMode.Reverse),
        label = "pet-y"
    )
    val wiggle by infinite.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(tween(220), RepeatMode.Reverse),
        label = "pet-wiggle"
    )
    val targetScale = when (mood) {
        PetMood.HAPPY -> 1.12f
        PetMood.SAD -> 0.96f
        PetMood.SLEEPY -> 0.98f
        PetMood.EATING -> 1.10f
        PetMood.HUNGRY -> 0.88f
        PetMood.DANCING -> 1.18f
        PetMood.SINGING -> 1.10f
        PetMood.BATHING -> 1.06f
        PetMood.IDLE -> 1f
    } * petState.growthScale
    val scale by animateFloatAsState(targetValue = targetScale, animationSpec = tween(420), label = "pet-scale")

    Box(
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
            translationY = yOffset
            rotationZ = when (mood) {
                PetMood.DANCING, PetMood.SINGING -> wiggle
                PetMood.HUNGRY -> -3f
                else -> 0f
            }
        }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val unit = minOf(w, h)
            val cx = w / 2f

            drawOval(
                color = Color(0xFF1F2937).copy(alpha = 0.18f),
                topLeft = Offset(cx - unit * 0.30f, h * 0.84f),
                size = Size(unit * 0.60f, unit * 0.10f)
            )

            if (petState.species != PetSpecies.CUN_PO) {
                val bubbleColor = when (petState.species) {
                    PetSpecies.MIU_BAN -> Color(0xFFB794F4)
                    PetSpecies.GA_CHIP -> Color(0xFFFACC15)
                    PetSpecies.DE_NUI -> Color(0xFFEDE9FE)
                    PetSpecies.TRAU_MAP -> Color(0xFF64748B)
                    PetSpecies.NGUA_PHA -> Color(0xFFB7791F)
                    PetSpecies.VIT_SUOI -> Color(0xFF38BDF8)
                    PetSpecies.UN_BAN -> Color(0xFFF9A8D4)
                    PetSpecies.CUN_PO -> Color(0xFFFFCB7A)
                }
                drawCircle(
                    color = Color.White.copy(alpha = 0.78f),
                    radius = unit * 0.35f,
                    center = Offset(cx, h * 0.46f)
                )
                drawCircle(
                    color = bubbleColor.copy(alpha = 0.32f),
                    radius = unit * 0.31f,
                    center = Offset(cx, h * 0.46f)
                )
                drawContext.canvas.nativeCanvas.drawText(
                    petState.species.emoji,
                    cx,
                    h * 0.58f,
                    android.graphics.Paint().apply {
                        textAlign = android.graphics.Paint.Align.CENTER
                        textSize = unit * 0.42f
                        isAntiAlias = true
                    }
                )

                val scarf = Path().apply {
                    moveTo(cx - unit * 0.22f, h * 0.64f)
                    lineTo(cx + unit * 0.22f, h * 0.64f)
                    lineTo(cx + unit * 0.17f, h * 0.73f)
                    lineTo(cx - unit * 0.17f, h * 0.73f)
                    close()
                }
                drawPath(scarf, Color(0xFFE11D48))
                repeat(4) { index ->
                    val x = cx - unit * 0.17f + index * unit * 0.11f
                    drawLine(
                        color = if (index % 2 == 0) Color(0xFFFACC15) else Color(0xFF22D3EE),
                        start = Offset(x, h * 0.645f),
                        end = Offset(x + unit * 0.04f, h * 0.725f),
                        strokeWidth = unit * 0.011f
                    )
                }

                if (mood == PetMood.SAD || mood == PetMood.HUNGRY) {
                    drawCircle(Color(0xFF38BDF8), radius = unit * 0.018f, center = Offset(cx + unit * 0.18f, h * 0.42f))
                }
                if (mood == PetMood.EATING || mood == PetMood.HUNGRY) {
                    drawContext.canvas.nativeCanvas.drawText(
                        if (mood == PetMood.EATING) "🍚" else "🍽️",
                        cx - unit * 0.28f,
                        h * 0.78f,
                        android.graphics.Paint().apply {
                            textAlign = android.graphics.Paint.Align.CENTER
                            textSize = unit * 0.15f
                            isAntiAlias = true
                        }
                    )
                }
                if (mood == PetMood.DANCING || mood == PetMood.SINGING) {
                    drawContext.canvas.nativeCanvas.drawText(
                        "♪",
                        cx + unit * 0.30f,
                        h * 0.28f,
                        android.graphics.Paint().apply {
                            color = android.graphics.Color.rgb(236, 72, 153)
                            textAlign = android.graphics.Paint.Align.CENTER
                            textSize = unit * 0.18f
                            isFakeBoldText = true
                            isAntiAlias = true
                        }
                    )
                    drawContext.canvas.nativeCanvas.drawText(
                        "♫",
                        cx - unit * 0.30f,
                        h * 0.34f,
                        android.graphics.Paint().apply {
                            color = android.graphics.Color.rgb(14, 165, 233)
                            textAlign = android.graphics.Paint.Align.CENTER
                            textSize = unit * 0.15f
                            isFakeBoldText = true
                            isAntiAlias = true
                        }
                    )
                }
                if (mood == PetMood.BATHING) {
                    repeat(5) { index ->
                        drawCircle(
                            Color(0xFFBAE6FD).copy(alpha = 0.85f),
                            radius = unit * (0.018f + index * 0.003f),
                            center = Offset(cx - unit * 0.22f + index * unit * 0.11f, h * (0.25f + (index % 2) * 0.08f))
                        )
                    }
                }
                if (mood == PetMood.SLEEPY) {
                    drawContext.canvas.nativeCanvas.drawText(
                        "Z",
                        cx + unit * 0.28f,
                        h * 0.25f,
                        android.graphics.Paint().apply {
                            color = android.graphics.Color.rgb(255, 255, 255)
                            textAlign = android.graphics.Paint.Align.CENTER
                            textSize = unit * 0.14f
                            isFakeBoldText = true
                            isAntiAlias = true
                        }
                    )
                }

                drawCircle(
                    color = Color(0xFFFACC15),
                    radius = unit * 0.038f,
                    center = Offset(cx + unit * 0.20f, h * 0.69f)
                )
                drawContext.canvas.nativeCanvas.drawText(
                    petState.level.toString(),
                    cx + unit * 0.20f,
                    h * 0.704f,
                    android.graphics.Paint().apply {
                        color = android.graphics.Color.rgb(124, 45, 18)
                        textAlign = android.graphics.Paint.Align.CENTER
                        textSize = unit * 0.040f
                        isFakeBoldText = true
                        isAntiAlias = true
                    }
                )
                return@Canvas
            }

            drawOval(
                color = Color(0xFFE7A65C),
                topLeft = Offset(cx - unit * 0.25f, h * 0.48f),
                size = Size(unit * 0.50f, unit * 0.38f)
            )
            drawOval(
                color = Color(0xFFD98847),
                topLeft = Offset(cx - unit * 0.32f, h * 0.52f),
                size = Size(unit * 0.16f, unit * 0.28f)
            )
            drawOval(
                color = Color(0xFFD98847),
                topLeft = Offset(cx + unit * 0.16f, h * 0.52f),
                size = Size(unit * 0.16f, unit * 0.28f)
            )

            val tail = Path().apply {
                moveTo(cx + unit * 0.25f, h * 0.58f)
                cubicTo(cx + unit * 0.42f, h * 0.47f, cx + unit * 0.46f, h * 0.68f, cx + unit * 0.31f, h * 0.67f)
            }
            drawPath(
                path = tail,
                color = Color(0xFFD98847),
                style = Stroke(width = unit * 0.055f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            )

            drawOval(
                color = Color(0xFF7C3F1D),
                topLeft = Offset(cx - unit * 0.34f, h * 0.23f),
                size = Size(unit * 0.18f, unit * 0.28f)
            )
            drawOval(
                color = Color(0xFF7C3F1D),
                topLeft = Offset(cx + unit * 0.16f, h * 0.23f),
                size = Size(unit * 0.18f, unit * 0.28f)
            )

            drawCircle(Color(0xFFFFCB7A), radius = unit * 0.25f, center = Offset(cx, h * 0.40f))
            drawOval(
                color = Color(0xFFFFE0A8),
                topLeft = Offset(cx - unit * 0.13f, h * 0.42f),
                size = Size(unit * 0.26f, unit * 0.17f)
            )

            val eyeY = h * 0.37f + if (mood == PetMood.SAD || mood == PetMood.HUNGRY) unit * 0.018f else 0f
            drawCircle(Color(0xFF3F2415), radius = unit * 0.025f, center = Offset(cx - unit * 0.09f, eyeY))
            drawCircle(Color(0xFF3F2415), radius = unit * 0.025f, center = Offset(cx + unit * 0.09f, eyeY))
            drawCircle(Color.White.copy(alpha = 0.85f), radius = unit * 0.007f, center = Offset(cx - unit * 0.098f, eyeY - unit * 0.008f))
            drawCircle(Color.White.copy(alpha = 0.85f), radius = unit * 0.007f, center = Offset(cx + unit * 0.082f, eyeY - unit * 0.008f))

            drawCircle(Color(0xFF3F2415), radius = unit * 0.022f, center = Offset(cx, h * 0.45f))

            val mouthTop = if (mood == PetMood.SAD || mood == PetMood.HUNGRY) h * 0.50f else h * 0.455f
            drawArc(
                color = Color(0xFF7C2D12),
                startAngle = if (mood == PetMood.SAD || mood == PetMood.HUNGRY) 200f else 20f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(cx - unit * 0.06f, mouthTop),
                size = Size(unit * 0.12f, unit * 0.08f),
                style = Stroke(width = unit * 0.011f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            )

            if (mood == PetMood.SLEEPY) {
                drawCircle(Color.White.copy(alpha = 0.82f), radius = unit * 0.035f, center = Offset(cx + unit * 0.27f, h * 0.25f))
                drawCircle(Color.White.copy(alpha = 0.70f), radius = unit * 0.025f, center = Offset(cx + unit * 0.36f, h * 0.18f))
            }
            if (mood == PetMood.EATING || mood == PetMood.HUNGRY) {
                drawContext.canvas.nativeCanvas.drawText(
                    if (mood == PetMood.EATING) "🍚" else "đói",
                    cx - unit * 0.30f,
                    h * 0.78f,
                    android.graphics.Paint().apply {
                        color = android.graphics.Color.rgb(124, 45, 18)
                        textAlign = android.graphics.Paint.Align.CENTER
                        textSize = if (mood == PetMood.EATING) unit * 0.13f else unit * 0.06f
                        isFakeBoldText = true
                        isAntiAlias = true
                    }
                )
            }
            if (mood == PetMood.DANCING || mood == PetMood.SINGING) {
                drawContext.canvas.nativeCanvas.drawText(
                    "♪",
                    cx + unit * 0.32f,
                    h * 0.24f,
                    android.graphics.Paint().apply {
                        color = android.graphics.Color.rgb(236, 72, 153)
                        textAlign = android.graphics.Paint.Align.CENTER
                        textSize = unit * 0.14f
                        isFakeBoldText = true
                        isAntiAlias = true
                    }
                )
                drawContext.canvas.nativeCanvas.drawText(
                    "♫",
                    cx - unit * 0.32f,
                    h * 0.30f,
                    android.graphics.Paint().apply {
                        color = android.graphics.Color.rgb(14, 165, 233)
                        textAlign = android.graphics.Paint.Align.CENTER
                        textSize = unit * 0.12f
                        isFakeBoldText = true
                        isAntiAlias = true
                    }
                )
            }
            if (mood == PetMood.BATHING) {
                repeat(5) { index ->
                    drawCircle(
                        Color(0xFFBAE6FD).copy(alpha = 0.85f),
                        radius = unit * (0.018f + index * 0.003f),
                        center = Offset(cx - unit * 0.22f + index * unit * 0.11f, h * (0.24f + (index % 2) * 0.08f))
                    )
                }
            }

            val scarf = Path().apply {
                moveTo(cx - unit * 0.20f, h * 0.57f)
                lineTo(cx + unit * 0.20f, h * 0.57f)
                lineTo(cx + unit * 0.16f, h * 0.66f)
                lineTo(cx - unit * 0.16f, h * 0.66f)
                close()
            }
            drawPath(scarf, Color(0xFFE11D48))
            repeat(4) { index ->
                val x = cx - unit * 0.15f + index * unit * 0.10f
                drawLine(
                    color = if (index % 2 == 0) Color(0xFFFACC15) else Color(0xFF22D3EE),
                    start = Offset(x, h * 0.575f),
                    end = Offset(x + unit * 0.035f, h * 0.655f),
                    strokeWidth = unit * 0.010f
                )
            }

            drawCircle(
                color = Color(0xFFFACC15),
                radius = unit * 0.034f,
                center = Offset(cx + unit * 0.15f, h * 0.62f)
            )
            drawContext.canvas.nativeCanvas.drawText(
                petState.level.toString(),
                cx + unit * 0.15f,
                h * 0.633f,
                android.graphics.Paint().apply {
                    color = android.graphics.Color.rgb(124, 45, 18)
                    textAlign = android.graphics.Paint.Align.CENTER
                    textSize = unit * 0.038f
                    isFakeBoldText = true
                }
            )
        }
    }
}
