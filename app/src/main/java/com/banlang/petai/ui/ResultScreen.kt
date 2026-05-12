package com.banlang.petai.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.banlang.petai.models.GameResult
import com.banlang.petai.models.PetState
import com.banlang.petai.models.Subject
import com.banlang.petai.ui.components.BottomTab
import com.banlang.petai.ui.components.PetBottomBar
import com.banlang.petai.ui.components.PetMood
import com.banlang.petai.ui.components.PetView
import com.banlang.petai.ui.components.RewardDialog
import com.banlang.petai.ui.components.RewardPill
import com.banlang.petai.ui.components.StatusRow
import com.banlang.petai.ui.components.VillageBackground

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun ResultScreen(
    result: GameResult?,
    petState: PetState,
    onPlayAgain: (Subject) -> Unit,
    onHome: () -> Unit,
    onCare: () -> Unit,
    onNavigateTab: (BottomTab) -> Unit
) {
    var showReward by remember(result) { mutableStateOf(result != null) }

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            PetBottomBar(current = BottomTab.HOME, onNavigate = onNavigateTab)
        }
    ) { padding ->
        VillageBackground(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (result == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Button(onClick = onHome) {
                        Text("Về nhà")
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = result.reward.message,
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = Color.White.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(32.dp),
                        shadowElevation = 10.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "${result.correctCount}/${result.totalCount} câu đúng",
                                style = MaterialTheme.typography.headlineMedium
                            )
                            PetView(
                                petState = petState,
                                mood = PetMood.HAPPY,
                                bounce = true,
                                modifier = Modifier.size(190.dp)
                            )
                            StatusRow(
                                happiness = petState.happiness,
                                hunger = petState.hunger,
                                health = petState.health
                            )
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                RewardPill("⭐", "+${result.reward.stars}")
                                RewardPill("🪙", "+${result.reward.coins}")
                                result.reward.items.forEach { (item, count) ->
                                    RewardPill(item.icon, "+$count")
                                }
                            }
                        }
                    }
                    Button(
                        onClick = { onPlayAgain(result.subject) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp),
                        shape = RoundedCornerShape(22.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF97316))
                    ) {
                        Text("Chơi tiếp", style = MaterialTheme.typography.titleMedium)
                    }
                    OutlinedButton(
                        onClick = onCare,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(22.dp)
                    ) {
                        Text("Chăm thú", style = MaterialTheme.typography.titleMedium)
                    }
                    OutlinedButton(
                        onClick = onHome,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(22.dp)
                    ) {
                        Text("Về nhà", style = MaterialTheme.typography.titleMedium)
                    }
                }
                if (showReward) {
                    RewardDialog(result = result, onDismiss = { showReward = false })
                }
            }
        }
    }
}
