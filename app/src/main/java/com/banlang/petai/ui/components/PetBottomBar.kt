package com.banlang.petai.ui.components

import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class BottomTab(val route: String, val icon: String, val label: String) {
    HOME("home", "🏠", "Trang chủ"),
    PET("pet-care", "🐾", "Thú cưng"),
    GIFT("inventory", "🎁", "Quà"),
    PROFILE("profile", "👤", "Hồ sơ")
}

@Composable
fun PetBottomBar(
    current: BottomTab,
    onNavigate: (BottomTab) -> Unit
) {
    NavigationBar(
        containerColor = Color.White.copy(alpha = 0.96f),
        tonalElevation = 8.dp
    ) {
        BottomTab.values().forEach { tab ->
            NavigationBarItem(
                selected = current == tab,
                onClick = { onNavigate(tab) },
                icon = { Text(text = tab.icon) },
                label = { Text(text = tab.label) }
            )
        }
    }
}
