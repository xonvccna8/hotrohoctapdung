package com.banlang.petai.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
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
import com.banlang.petai.models.PetState
import com.banlang.petai.models.RewardItem
import com.banlang.petai.ui.components.BottomTab
import com.banlang.petai.ui.components.PetBottomBar
import com.banlang.petai.ui.components.VillageBackground

@Composable
fun InventoryScreen(
    petState: PetState,
    onBackToPet: () -> Unit,
    onNavigateTab: (BottomTab) -> Unit
) {
    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            PetBottomBar(current = BottomTab.GIFT, onNavigate = onNavigateTab)
        }
    ) { padding ->
        VillageBackground(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            accent = Color(0xFF8B5CF6)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "🎁 Tủ đồ",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(RewardItem.values().toList()) { item ->
                        InventoryItemCard(
                            item = item,
                            count = petState.inventory[item] ?: 0
                        )
                    }
                }
                Button(
                    onClick = onBackToPet,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Text("Chăm thú", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
private fun InventoryItemCard(item: RewardItem, count: Int) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(112.dp)
            .clip(RoundedCornerShape(28.dp)),
        color = Color.Transparent,
        shape = RoundedCornerShape(28.dp),
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        if (count > 0) {
                            listOf(Color.White, Color(0xFFFFF7D6))
                        } else {
                            listOf(Color(0xFFE5E7EB), Color(0xFFCBD5E1))
                        }
                    )
                )
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = item.icon, fontSize = 34.sp)
            Text(text = item.title, style = MaterialTheme.typography.bodyLarge, maxLines = 1)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(text = "x$count", style = MaterialTheme.typography.titleMedium, color = Color(0xFF0F766E))
            }
        }
    }
}
