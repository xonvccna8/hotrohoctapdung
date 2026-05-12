package com.banlang.petai.data

import androidx.compose.ui.graphics.Color
import com.banlang.petai.models.PetSpecies

data class PetUiConfig(
    val species: PetSpecies,
    val gradient: List<Color>,
    val snack: String,
    val homePlace: String
)

val petCatalog = listOf(
    PetUiConfig(
        species = PetSpecies.CUN_PO,
        gradient = listOf(Color(0xFFFFC46B), Color(0xFFE78A35)),
        snack = "xương nhỏ",
        homePlace = "sân nhà sàn"
    ),
    PetUiConfig(
        species = PetSpecies.MIU_BAN,
        gradient = listOf(Color(0xFFD8B4FE), Color(0xFF7C3AED)),
        snack = "cá suối",
        homePlace = "bếp ấm"
    ),
    PetUiConfig(
        species = PetSpecies.GA_CHIP,
        gradient = listOf(Color(0xFFFFE36E), Color(0xFFF97316)),
        snack = "hạt ngô",
        homePlace = "sân trường"
    ),
    PetUiConfig(
        species = PetSpecies.DE_NUI,
        gradient = listOf(Color(0xFFEDE9FE), Color(0xFF65A30D)),
        snack = "cỏ non",
        homePlace = "triền núi"
    ),
    PetUiConfig(
        species = PetSpecies.TRAU_MAP,
        gradient = listOf(Color(0xFF94A3B8), Color(0xFF334155)),
        snack = "cỏ non",
        homePlace = "ruộng bậc thang"
    ),
    PetUiConfig(
        species = PetSpecies.NGUA_PHA,
        gradient = listOf(Color(0xFFFBBF24), Color(0xFF92400E)),
        snack = "cỏ non",
        homePlace = "đường bản"
    ),
    PetUiConfig(
        species = PetSpecies.VIT_SUOI,
        gradient = listOf(Color(0xFF7DD3FC), Color(0xFF0891B2)),
        snack = "cá suối",
        homePlace = "suối nhỏ"
    ),
    PetUiConfig(
        species = PetSpecies.UN_BAN,
        gradient = listOf(Color(0xFFF9A8D4), Color(0xFFDB2777)),
        snack = "hạt ngô",
        homePlace = "góc vườn"
    )
)

fun petConfigOf(species: PetSpecies): PetUiConfig {
    return petCatalog.first { it.species == species }
}
