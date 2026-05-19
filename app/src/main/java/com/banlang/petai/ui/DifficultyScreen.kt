package com.banlang.petai.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.banlang.petai.data.SubjectConfig
import com.banlang.petai.models.Difficulty
import com.banlang.petai.ui.components.VillageBackground

@Composable
fun DifficultyScreen(
    config: SubjectConfig,
    onBack: () -> Unit,
    onChoose: (Difficulty) -> Unit
) {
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
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircleButton(text = "←", onClick = onBack)
                    Text(
                        text = "Chọn mức",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    CircleButton(text = "🔊", onClick = {})
                }
                Text(text = config.gameName, style = MaterialTheme.typography.titleLarge, color = Color.White)
                DifficultyCard("🌱", "Mới học", "Dễ chơi", config.gradient, locked = false) {
                    onChoose(Difficulty.EASY)
                }
                DifficultyCard("🌿", "Cố lên", "Thử thêm", listOf(Color(0xFF34D399), Color(0xFF0F766E)), locked = false) {
                    onChoose(Difficulty.MEDIUM)
                }
                DifficultyCard("🌳", "Giỏi hơn", "Thử thách", listOf(Color(0xFFEF4444), Color(0xFF991B1B)), locked = false) {
                    onChoose(Difficulty.HARD)
                }
            }
        }
    }
}

@Composable
private fun DifficultyCard(
    icon: String,
    title: String,
    subtitle: String,
    colors: List<Color>,
    locked: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(112.dp)
            .clip(RoundedCornerShape(30.dp))
            .clickable(enabled = !locked, onClick = onClick),
        color = Color.Transparent,
        shadowElevation = 8.dp,
        shape = RoundedCornerShape(30.dp)
    ) {
        Row(
            modifier = Modifier
                .background(Brush.linearGradient(colors))
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(text = icon, fontSize = 42.sp)
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.headlineMedium, color = Color.White)
                Text(text = subtitle, style = MaterialTheme.typography.bodyLarge, color = Color.White.copy(alpha = 0.92f))
            }
            if (locked) {
                Text(text = "🔒", fontSize = 28.sp)
            } else {
                Text(text = "▶", fontSize = 30.sp, color = Color.White)
            }
        }
    }
}
