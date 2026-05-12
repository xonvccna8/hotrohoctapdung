package com.banlang.petai.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import com.banlang.petai.data.PetUiConfig
import com.banlang.petai.data.SubjectConfig
import com.banlang.petai.data.petCatalog
import com.banlang.petai.models.PetSpecies
import com.banlang.petai.models.PetState
import com.banlang.petai.ui.components.PetMood
import com.banlang.petai.ui.components.PetView
import com.banlang.petai.ui.components.VillageBackground

@Composable
fun PetSelectScreen(
    config: SubjectConfig,
    currentSpecies: PetSpecies,
    onBack: () -> Unit,
    onChoose: (PetSpecies) -> Unit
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
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircleButton(text = "←", onClick = onBack)
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Chọn thú cưng",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = config.gameName,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White.copy(alpha = 0.92f),
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                    CircleButton(text = "🔊", onClick = {})
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color.White.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(26.dp),
                    shadowElevation = 6.dp
                ) {
                    Text(
                        text = "Chọn một bạn để nuôi và cùng học.",
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF166534),
                        textAlign = TextAlign.Center
                    )
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(petCatalog, key = { it.species.name }) { petConfig ->
                        PetChoiceCard(
                            config = petConfig,
                            selected = currentSpecies == petConfig.species,
                            onClick = { onChoose(petConfig.species) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PetChoiceCard(
    config: PetUiConfig,
    selected: Boolean,
    onClick: () -> Unit
) {
    val species = config.species
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(216.dp)
            .clip(RoundedCornerShape(30.dp))
            .clickable(onClick = onClick),
        color = Color.Transparent,
        shape = RoundedCornerShape(30.dp),
        shadowElevation = if (selected) 12.dp else 7.dp
    ) {
        Column(
            modifier = Modifier
                .background(Brush.linearGradient(config.gradient))
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (selected) "✅" else "🐾",
                    fontSize = 20.sp
                )
                Text(
                    text = config.snack,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.95f),
                    maxLines = 1
                )
            }
            PetView(
                petState = PetState(species = species, name = species.displayName),
                mood = PetMood.HAPPY,
                bounce = selected,
                modifier = Modifier.size(104.dp)
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = species.displayName,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
                Text(
                    text = "${species.typeName} • ${species.trait}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.95f),
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
                Text(
                    text = config.homePlace,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.88f),
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
        }
    }
}
