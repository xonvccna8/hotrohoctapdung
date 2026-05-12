package com.banlang.petai.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.banlang.petai.audio.AnswerFeedbackPlayer
import com.banlang.petai.models.CareAttempt
import com.banlang.petai.models.PetCareAction
import com.banlang.petai.models.PetState
import com.banlang.petai.ui.components.BottomTab
import com.banlang.petai.ui.components.PetBottomBar
import com.banlang.petai.ui.components.PetMood
import com.banlang.petai.ui.components.PetView
import com.banlang.petai.ui.components.VillageBackground

@Composable
fun PetCareScreen(
    petState: PetState,
    onCare: (PetCareAction) -> CareAttempt,
    onInventory: () -> Unit,
    onNavigateTab: (BottomTab) -> Unit
) {
    var message by remember(petState.species) { mutableStateOf("${petState.name} đang chờ em!") }
    var mood by remember { mutableStateOf(PetMood.IDLE) }
    var actionCount by remember { mutableStateOf(0) }
    val context = LocalContext.current
    val feedbackPlayer = remember(context) { AnswerFeedbackPlayer(context) }
    val infinite = rememberInfiniteTransition(label = "room-life")
    val floatY by infinite.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "room-float"
    )

    DisposableEffect(feedbackPlayer) {
        onDispose { feedbackPlayer.release() }
    }

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            PetBottomBar(current = BottomTab.PET, onNavigate = onNavigateTab)
        }
    ) { padding ->
        VillageBackground(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            accent = Color(0xFFF97316)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "🐾 Nhà của ${petState.name}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )

                PetRoom(
                    petState = petState,
                    mood = mood,
                    message = message,
                    floatY = floatY,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )

                CareControlGrid(
                    onInventory = onInventory,
                    onAction = { action ->
                        val attempt = onCare(action)
                        message = attempt.message
                        mood = if (attempt.success) moodFor(action) else PetMood.HUNGRY
                        actionCount += 1
                        if (attempt.success) {
                            feedbackPlayer.playCare(attempt.message)
                        } else {
                            feedbackPlayer.playWrong(attempt.message)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun PetRoom(
    petState: PetState,
    mood: PetMood,
    message: String,
    floatY: Float,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = Color.Transparent,
        shape = RoundedCornerShape(34.dp),
        shadowElevation = 12.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFFFFF7D6), Color(0xFFFFD166), Color(0xFF8B5A2B))
                    )
                )
                .padding(14.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.55f),
                    topLeft = androidx.compose.ui.geometry.Offset(w * 0.08f, h * 0.07f),
                    size = androidx.compose.ui.geometry.Size(w * 0.28f, h * 0.18f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(20.dp.toPx(), 20.dp.toPx())
                )
                drawCircle(Color(0xFFFACC15), radius = w * 0.05f, center = androidx.compose.ui.geometry.Offset(w * 0.83f, h * 0.13f))
                drawRoundRect(
                    color = Color(0xFF92400E),
                    topLeft = androidx.compose.ui.geometry.Offset(0f, h * 0.72f),
                    size = androidx.compose.ui.geometry.Size(w, h * 0.28f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(24.dp.toPx(), 24.dp.toPx())
                )
                repeat(6) { index ->
                    val y = h * 0.76f + index * h * 0.035f
                    drawLine(
                        color = Color(0xFFFDE68A).copy(alpha = 0.35f),
                        start = androidx.compose.ui.geometry.Offset(0f, y),
                        end = androidx.compose.ui.geometry.Offset(w, y),
                        strokeWidth = 2.dp.toPx()
                    )
                }
            }

            SpeechBubble(
                text = message,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
            )

            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 70.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NeedPill("❤️", petState.happiness, Color(0xFFEF4444))
                NeedPill("🍚", petState.hunger, Color(0xFFF97316))
                NeedPill("🧼", petState.cleanliness, Color(0xFF06B6D4))
            }

            PetView(
                petState = petState,
                mood = mood,
                bounce = mood == PetMood.DANCING || mood == PetMood.HAPPY,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(260.dp)
                    .offset(y = 18.dp)
            )

            LifeToy("🍚", "Bát ăn", Modifier.align(Alignment.BottomStart).offset(x = 8.dp, y = (-18).dp))
            LifeToy("🎾", "Bóng", Modifier.align(Alignment.BottomCenter).offset(y = (-6).dp))
            LifeToy("🎵", "Nhạc", Modifier.align(Alignment.BottomEnd).offset(x = (-8).dp, y = (-18).dp))

            Text(
                text = "🐾 Lớn ${petState.bodySize}/100",
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = (-58).dp)
                    .graphicsLayer { translationY = floatY },
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SpeechBubble(text: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = Color.White.copy(alpha = 0.92f),
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 5.dp
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            style = MaterialTheme.typography.titleMedium,
            color = Color(0xFF243041),
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}

@Composable
private fun NeedPill(icon: String, value: Int, color: Color) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White.copy(alpha = 0.88f),
        shadowElevation = 3.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(icon, fontSize = 16.sp)
            LinearProgressIndicator(
                progress = value / 100f,
                modifier = Modifier
                    .size(width = 48.dp, height = 6.dp)
                    .clip(RoundedCornerShape(8.dp)),
                color = color,
                trackColor = color.copy(alpha = 0.16f)
            )
        }
    }
}

@Composable
private fun LifeToy(icon: String, label: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.9f),
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(icon, fontSize = 24.sp)
            Text(label, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
        }
    }
}

@Composable
private fun CareControlGrid(
    onInventory: () -> Unit,
    onAction: (PetCareAction) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = Modifier.height(178.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(PetCareAction.values().toList()) { action ->
            CareButton(label = action.label, icon = action.icon) {
                onAction(action)
            }
        }
        item {
            CareButton(label = "Tủ đồ", icon = "👕", onClick = onInventory)
        }
    }
}

@Composable
private fun CareButton(
    label: String,
    icon: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(82.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
        color = Color.Transparent,
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 7.dp
    ) {
        Column(
            modifier = Modifier
                .background(Brush.linearGradient(listOf(Color(0xFFFFD166), Color(0xFFFF7A59))))
                .padding(7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = icon, fontSize = 25.sp)
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun moodFor(action: PetCareAction): PetMood {
    return when (action) {
        PetCareAction.FEED -> PetMood.EATING
        PetCareAction.WASH -> PetMood.BATHING
        PetCareAction.PLAY -> PetMood.DANCING
        PetCareAction.SLEEP -> PetMood.SLEEPY
        PetCareAction.DANCE -> PetMood.DANCING
        PetCareAction.SING -> PetMood.SINGING
    }
}
