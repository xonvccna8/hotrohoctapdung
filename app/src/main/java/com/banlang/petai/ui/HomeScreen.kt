package com.banlang.petai.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.banlang.petai.data.subjectConfigs
import com.banlang.petai.models.PetState
import com.banlang.petai.models.Subject
import com.banlang.petai.ui.components.BottomTab
import com.banlang.petai.ui.components.PetBottomBar
import com.banlang.petai.ui.components.PetMood
import com.banlang.petai.ui.components.PetView
import com.banlang.petai.ui.components.StatusRow
import com.banlang.petai.ui.components.SubjectCard
import com.banlang.petai.ui.components.VillageBackground

@Composable
fun HomeScreen(
    petState: PetState,
    onSubjectClick: (Subject) -> Unit,
    onNavigateTab: (BottomTab) -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            PetBottomBar(current = BottomTab.HOME, onNavigate = onNavigateTab)
        }
    ) { padding ->
        VillageBackground(modifier = Modifier.fillMaxSize()) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(span = { GridItemSpan(3) }) {
                    HomeHeader(petState = petState)
                }
                item(span = { GridItemSpan(3) }) {
                    AnimatedVisibility(
                        visible = visible,
                        enter = scaleIn(tween(500), initialScale = 0.86f) + fadeIn(tween(500))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(230.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            PetView(
                                petState = petState,
                                mood = PetMood.IDLE,
                                bounce = true,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
                item(span = { GridItemSpan(3) }) {
                    StatusRow(
                        happiness = petState.happiness,
                        hunger = petState.hunger,
                        health = petState.health,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
                item(span = { GridItemSpan(3) }) {
                    Text(
                        text = "${petState.species.emoji} ${petState.name}  •  ⭐ Cấp ${petState.level}",
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }
                subjectGridItems(onSubjectClick = onSubjectClick)
                item(span = { GridItemSpan(3) }) {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

private fun LazyGridScope.subjectGridItems(onSubjectClick: (Subject) -> Unit) {
    val normalSubjects = subjectConfigs.filter { it.subject != Subject.LOCAL_EDUCATION }
    items(normalSubjects, key = { it.subject.name }) { config ->
        SubjectCard(config = config) {
            onSubjectClick(config.subject)
        }
    }
    val local = subjectConfigs.first { it.subject == Subject.LOCAL_EDUCATION }
    item(span = { GridItemSpan(3) }) {
        SubjectCard(
            config = local,
            featured = true,
            modifier = Modifier.fillMaxWidth()
        ) {
            onSubjectClick(local.subject)
        }
    }
}

@Composable
private fun HomeHeader(petState: PetState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "PET AI\nBẢN LÀNG",
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.headlineLarge,
            color = Color.White,
            fontWeight = FontWeight.Black
        )
        TopCounter("🪙", petState.coins.toString())
        TopCounter("⭐", petState.stars.toString())
        TopCounter("🎁", petState.inventory.values.sum().toString())
    }
}

@Composable
private fun TopCounter(icon: String, value: String) {
    Surface(
        color = Color.White.copy(alpha = 0.9f),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp),
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(icon)
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
