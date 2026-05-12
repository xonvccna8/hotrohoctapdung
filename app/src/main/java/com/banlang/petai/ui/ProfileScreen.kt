package com.banlang.petai.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.banlang.petai.data.subjectConfigOf
import com.banlang.petai.models.PetState
import com.banlang.petai.ui.components.BottomTab
import com.banlang.petai.ui.components.PetBottomBar
import com.banlang.petai.ui.components.PetMood
import com.banlang.petai.ui.components.PetView
import com.banlang.petai.ui.components.VillageBackground

@Composable
fun ProfileScreen(
    petState: PetState,
    onNavigateTab: (BottomTab) -> Unit
) {
    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            PetBottomBar(current = BottomTab.PROFILE, onNavigate = onNavigateTab)
        }
    ) { padding ->
        VillageBackground(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            accent = Color(0xFF0EA5E9)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "👤 Hồ sơ",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color.White.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(34.dp),
                    shadowElevation = 10.dp
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Học sinh bản trú", style = MaterialTheme.typography.headlineMedium)
                        PetView(
                            petState = petState,
                            mood = PetMood.IDLE,
                            bounce = true,
                            modifier = Modifier.size(180.dp)
                        )
                        Text(
                            text = "${petState.name} • Cấp ${petState.level}",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color(0xFF92400E)
                        )
                    }
                }
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProfileStat("⭐", "Tổng sao", petState.stars.toString())
                    ProfileStat("📘", "Đã học", "${petState.totalQuestions} câu")
                    ProfileStat("🏆", "Môn tốt", subjectConfigOf(petState.bestSubject).shortName)
                    ProfileStat("🔥", "Chuỗi ngày", "${petState.streakDays} ngày")
                    ProfileStat("🪙", "Xu bản làng", petState.coins.toString())
                }
            }
        }
    }
}

@Composable
private fun ProfileStat(icon: String, label: String, value: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .background(Brush.linearGradient(listOf(Color.White, Color(0xFFFFF7D6))))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = icon, style = MaterialTheme.typography.titleLarge)
            Text(
                text = label,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF243041)
            )
            Text(text = value, style = MaterialTheme.typography.titleMedium, color = Color(0xFF0F766E))
        }
    }
}
