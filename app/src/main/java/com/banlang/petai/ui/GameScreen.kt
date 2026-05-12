package com.banlang.petai.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.banlang.petai.data.QuestionBank
import com.banlang.petai.data.SubjectConfig
import com.banlang.petai.models.Difficulty
import com.banlang.petai.models.PetState
import com.banlang.petai.ui.components.PetMood
import com.banlang.petai.ui.components.PetView
import com.banlang.petai.ui.components.VillageBackground
import kotlinx.coroutines.delay

@Composable
fun GameScreen(
    config: SubjectConfig,
    difficulty: Difficulty,
    petState: PetState,
    onBack: () -> Unit,
    onAnswer: (Boolean) -> Unit,
    onFinish: (correctCount: Int, totalCount: Int) -> Unit
) {
    val questions = remember(config.subject, difficulty) {
        QuestionBank.questionsFor(config.subject, difficulty)
    }
    var questionIndex by remember(config.subject, difficulty) { mutableIntStateOf(0) }
    var selectedAnswer by remember(config.subject, difficulty) { mutableStateOf<Int?>(null) }
    var answerWasCorrect by remember(config.subject, difficulty) { mutableStateOf<Boolean?>(null) }
    var feedbackMessage by remember(config.subject, difficulty) { mutableStateOf("") }
    var correctCount by remember(config.subject, difficulty) { mutableIntStateOf(0) }
    val context = LocalContext.current
    val feedbackPlayer = remember(context) { AnswerFeedbackPlayer(context) }

    val question = questions[questionIndex]

    DisposableEffect(feedbackPlayer) {
        onDispose { feedbackPlayer.release() }
    }

    LaunchedEffect(selectedAnswer) {
        if (selectedAnswer != null) {
            delay(1700)
            if (questionIndex == questions.lastIndex) {
                onFinish(correctCount, questions.size)
            } else {
                questionIndex += 1
                selectedAnswer = null
                answerWasCorrect = null
                feedbackMessage = ""
            }
        }
    }

    Scaffold(containerColor = Color.Transparent) { padding ->
        VillageBackground(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            accent = config.gradient.last()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GameTopBar(
                    title = config.gameName,
                    current = questionIndex + 1,
                    total = questions.size,
                    health = petState.health,
                    onBack = onBack
                )

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    color = Color.White.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(34.dp),
                    shadowElevation = 10.dp
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        GameProgressScene(
                            icon = config.sceneIcon,
                            current = questionIndex,
                            total = questions.size,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .fillMaxWidth()
                                .padding(14.dp)
                        )
                        PetView(
                            petState = petState,
                            mood = when (answerWasCorrect) {
                                true -> PetMood.DANCING
                                false -> PetMood.HUNGRY
                                null -> PetMood.IDLE
                            },
                            bounce = answerWasCorrect == true,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(190.dp)
                                .offset(y = 2.dp)
                        )
                        GrowthMeter(
                            bodySize = petState.bodySize,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .offset(y = 118.dp)
                        )
                        if (selectedAnswer != null) {
                            FeedbackBurst(
                                correct = answerWasCorrect == true,
                                message = feedbackMessage,
                                sizeChange = if (answerWasCorrect == true) "+18 lớn" else "-12 nhỏ",
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .offset(y = (-104).dp)
                            )
                        }
                        QuestionCard(
                            icon = question.optionalIcon,
                            questionText = question.questionText,
                            explanation = if (answerWasCorrect == false) question.explanation else "",
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(14.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    question.options.forEachIndexed { index, option ->
                        val isSelected = selectedAnswer == index
                        val isCorrectOption = question.correctAnswerIndex == index
                        val chosen = selectedAnswer != null
                        val color = when {
                            chosen && isCorrectOption -> Color(0xFF22C55E)
                            chosen && isSelected -> Color(0xFFF87171)
                            else -> Color.White
                        }
                        val contentColor = if (chosen && (isCorrectOption || isSelected)) Color.White else Color(0xFF243041)
                        Button(
                            onClick = {
                                if (selectedAnswer == null) {
                                    val correct = index == question.correctAnswerIndex
                                    val message = if (correct) {
                                        correctPraise(petState.name, correctCount + 1)
                                    } else {
                                        encouragement(petState.name)
                                    }
                                    if (correct) {
                                        correctCount += 1
                                        feedbackPlayer.playCorrect(message)
                                    } else {
                                        feedbackPlayer.playWrong(message)
                                    }
                                    feedbackMessage = message
                                    selectedAnswer = index
                                    answerWasCorrect = correct
                                    onAnswer(correct)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(58.dp)
                                .graphicsLayer {
                                    rotationZ = if (isSelected && answerWasCorrect == false) -1.5f else 0f
                                },
                            shape = RoundedCornerShape(22.dp),
                            enabled = selectedAnswer == null,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = color,
                                disabledContainerColor = color,
                                contentColor = contentColor,
                                disabledContentColor = contentColor
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
                        ) {
                            Text(
                                text = option,
                                style = MaterialTheme.typography.titleMedium,
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GrowthMeter(
    bodySize: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(0.62f),
        color = Color.White.copy(alpha = 0.9f),
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "🐾 Lớn: $bodySize/100",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF166534),
                maxLines = 1
            )
            LinearProgressIndicator(
                progress = bodySize.coerceIn(0, 100) / 100f,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(8.dp)),
                color = Color(0xFF22C55E),
                trackColor = Color(0xFFD1FAE5)
            )
        }
    }
}

@Composable
private fun FeedbackBurst(
    correct: Boolean,
    message: String,
    sizeChange: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth(0.86f)
            .graphicsLayer {
                scaleX = if (correct) 1.08f else 1f
                scaleY = if (correct) 1.08f else 1f
            },
        color = if (correct) Color(0xFFFFF7D6) else Color(0xFFE0F2FE),
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = if (correct) "🎉 +10 EXP • $sizeChange • Lớn lên!" else "🌱 $sizeChange • Cố lên nhé!",
                style = MaterialTheme.typography.titleMedium,
                color = if (correct) Color(0xFFB45309) else Color(0xFF0369A1),
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFF243041),
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}

private fun correctPraise(petName: String, nextCorrectCount: Int): String {
    val messages = listOf(
        "Đúng rồi! $petName phồng má lớn thêm rồi!",
        "Hay quá! $petName ăn sao và cao thêm một khúc!",
        "Chuẩn luôn! $petName lớn nhanh như thổi!",
        "Giỏi lắm! $petName cười toe và nhảy múa rồi!",
        "Tuyệt vời! $petName vừa được nuôi lớn thêm!"
    )
    return messages[(nextCorrectCount - 1).coerceAtLeast(0) % messages.size]
}

private fun encouragement(petName: String): String {
    val messages = listOf(
        "$petName kêu đói rồi, học tiếp lấy đồ ăn nhé!",
        "Suýt đúng rồi, $petName chờ em cứu đói!",
        "$petName nói: cố thêm tí nữa, bụng réo rồi!",
        "Bình tĩnh nhé, làm đúng câu sau để cho ăn!",
        "Sai nhẹ thôi, $petName vẫn tin em!"
    )
    return messages.random()
}

@Composable
private fun GameTopBar(
    title: String,
    current: Int,
    total: Int,
    health: Int,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CircleButton(text = "←", onClick = onBack)
        Surface(
            modifier = Modifier.weight(1f),
            color = Color.White.copy(alpha = 0.9f),
            shape = RoundedCornerShape(20.dp),
            shadowElevation = 3.dp
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                LinearProgressIndicator(
                    progress = current / total.toFloat(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    color = Color(0xFFF97316),
                    trackColor = Color(0xFFFDE68A)
                )
            }
        }
        Surface(
            color = Color.White.copy(alpha = 0.92f),
            shape = RoundedCornerShape(18.dp),
            shadowElevation = 3.dp
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "$current/$total", style = MaterialTheme.typography.bodyLarge)
                Text(text = "💪 $health", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun GameProgressScene(
    icon: String,
    current: Int,
    total: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(total) { index ->
            Box(
                modifier = Modifier
                    .size(if (index <= current) 42.dp else 34.dp)
                    .clip(CircleShape)
                    .background(
                        if (index <= current) {
                            Brush.linearGradient(listOf(Color(0xFFFDE68A), Color(0xFFF97316)))
                        } else {
                            Brush.linearGradient(listOf(Color(0xFFD1FAE5), Color(0xFF86EFAC)))
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(text = if (index <= current) icon else "•", fontSize = if (index <= current) 20.sp else 24.sp)
            }
        }
    }
}

@Composable
private fun QuestionCard(
    icon: String,
    questionText: String,
    explanation: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = Color(0xFFFFF7D6),
        shape = RoundedCornerShape(26.dp),
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = icon, fontSize = 30.sp)
                Surface(
                    color = Color.White,
                    shape = CircleShape,
                    shadowElevation = 2.dp
                ) {
                    Text(
                        text = "🔊",
                        modifier = Modifier.padding(10.dp),
                        fontSize = 22.sp
                    )
                }
            }
            Text(
                text = questionText,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.headlineMedium,
                color = Color(0xFF243041),
                textAlign = TextAlign.Center,
                maxLines = 3
            )
            if (explanation.isNotBlank()) {
                Text(
                    text = explanation,
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF166534),
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
            }
        }
    }
}
