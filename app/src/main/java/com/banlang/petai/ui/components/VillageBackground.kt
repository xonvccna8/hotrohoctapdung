package com.banlang.petai.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.banlang.petai.ui.theme.DeepSky
import com.banlang.petai.ui.theme.FieldGreen
import com.banlang.petai.ui.theme.LeafGreen
import com.banlang.petai.ui.theme.SkyBlue
import com.banlang.petai.ui.theme.SunYellow

@Composable
fun VillageBackground(
    modifier: Modifier = Modifier,
    accent: Color = LeafGreen,
    content: @Composable BoxScope.() -> Unit = {}
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF7DD3FC),
                        SkyBlue,
                        Color(0xFFB8F7A1),
                        Color(0xFF65A30D)
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawCircle(Color.White.copy(alpha = 0.88f), radius = w * 0.08f, center = Offset(w * 0.22f, h * 0.12f))
            drawCircle(Color.White.copy(alpha = 0.82f), radius = w * 0.06f, center = Offset(w * 0.32f, h * 0.11f))
            drawCircle(Color.White.copy(alpha = 0.78f), radius = w * 0.05f, center = Offset(w * 0.14f, h * 0.13f))
            drawCircle(Color.White.copy(alpha = 0.72f), radius = w * 0.07f, center = Offset(w * 0.78f, h * 0.18f))
            drawCircle(Color.White.copy(alpha = 0.64f), radius = w * 0.05f, center = Offset(w * 0.68f, h * 0.18f))

            val farMountains = Path().apply {
                moveTo(0f, h * 0.40f)
                lineTo(w * 0.22f, h * 0.22f)
                lineTo(w * 0.45f, h * 0.42f)
                lineTo(w * 0.64f, h * 0.24f)
                lineTo(w, h * 0.43f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(farMountains, Color(0xFF15803D).copy(alpha = 0.82f))

            val nearMountains = Path().apply {
                moveTo(0f, h * 0.48f)
                lineTo(w * 0.30f, h * 0.30f)
                lineTo(w * 0.54f, h * 0.49f)
                lineTo(w * 0.83f, h * 0.32f)
                lineTo(w, h * 0.46f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(nearMountains, accent.copy(alpha = 0.86f))

            val fieldTop = h * 0.58f
            repeat(7) { index ->
                val y = fieldTop + index * h * 0.045f
                drawArc(
                    color = if (index % 2 == 0) FieldGreen.copy(alpha = 0.86f) else Color(0xFFA3E635).copy(alpha = 0.75f),
                    startAngle = 190f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(-w * 0.10f, y),
                    size = Size(w * 1.22f, h * 0.28f),
                    style = Stroke(width = 9.dp.toPx())
                )
            }

            drawRoundRect(
                color = Color(0xFF92400E),
                topLeft = Offset(w * 0.62f, h * 0.46f),
                size = Size(w * 0.20f, h * 0.10f),
                cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
            )
            val roof = Path().apply {
                moveTo(w * 0.59f, h * 0.47f)
                lineTo(w * 0.72f, h * 0.38f)
                lineTo(w * 0.85f, h * 0.47f)
                close()
            }
            drawPath(roof, Color(0xFFF97316))
            drawRoundRect(
                color = Color(0xFF7C2D12),
                topLeft = Offset(w * 0.66f, h * 0.51f),
                size = Size(w * 0.045f, h * 0.055f),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )
            drawLine(
                color = Color(0xFF78350F),
                start = Offset(w * 0.66f, h * 0.56f),
                end = Offset(w * 0.64f, h * 0.62f),
                strokeWidth = 5.dp.toPx()
            )
            drawLine(
                color = Color(0xFF78350F),
                start = Offset(w * 0.78f, h * 0.56f),
                end = Offset(w * 0.80f, h * 0.62f),
                strokeWidth = 5.dp.toPx()
            )

            drawCircle(SunYellow.copy(alpha = 0.92f), radius = w * 0.055f, center = Offset(w * 0.88f, h * 0.09f))
            drawCircle(DeepSky.copy(alpha = 0.08f), radius = w * 0.52f, center = Offset(w * 0.50f, h * 0.95f))
        }
        content()
    }
}
