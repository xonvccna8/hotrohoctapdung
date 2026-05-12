package com.banlang.petai.data

import androidx.compose.ui.graphics.Color
import com.banlang.petai.models.Subject

data class SubjectConfig(
    val subject: Subject,
    val shortName: String,
    val title: String,
    val gameName: String,
    val description: String,
    val icon: String,
    val gradient: List<Color>,
    val sceneIcon: String
)

val subjectConfigs = listOf(
    SubjectConfig(
        subject = Subject.MATH,
        shortName = "Toán",
        title = "Toán",
        gameName = "Qua cầu đá",
        description = "Cún Pơ cần qua suối.",
        icon = "123",
        gradient = listOf(Color(0xFF38BDF8), Color(0xFF2563EB)),
        sceneIcon = "🪨"
    ),
    SubjectConfig(
        subject = Subject.LITERATURE,
        shortName = "Văn",
        title = "Ngữ văn",
        gameName = "Đọc chữ cứu thú",
        description = "Chọn đúng để về nhà.",
        icon = "📖",
        gradient = listOf(Color(0xFFFF8A3D), Color(0xFFE11D48)),
        sceneIcon = "📚"
    ),
    SubjectConfig(
        subject = Subject.ENGLISH,
        shortName = "Anh",
        title = "Tiếng Anh",
        gameName = "Bắt từ tiếng Anh",
        description = "Bắt từ thật nhanh.",
        icon = "A",
        gradient = listOf(Color(0xFFA855F7), Color(0xFF7C3AED)),
        sceneIcon = "🌍"
    ),
    SubjectConfig(
        subject = Subject.SCIENCE,
        shortName = "KHTN",
        title = "KHTN",
        gameName = "Khám phá núi rừng",
        description = "Tìm điều hay quanh bản.",
        icon = "🔍",
        gradient = listOf(Color(0xFF34D399), Color(0xFF16A34A)),
        sceneIcon = "🌿"
    ),
    SubjectConfig(
        subject = Subject.HISTORY_GEOGRAPHY,
        shortName = "LS-ĐL",
        title = "LS-ĐL",
        gameName = "Hành trình bản đồ",
        description = "Đi qua các điểm bản đồ.",
        icon = "🧭",
        gradient = listOf(Color(0xFFFACC15), Color(0xFFB45309)),
        sceneIcon = "🗺️"
    ),
    SubjectConfig(
        subject = Subject.CIVIC,
        shortName = "GDCD",
        title = "GDCD",
        gameName = "Chọn việc đúng",
        description = "Làm việc tốt mỗi ngày.",
        icon = "❤️",
        gradient = listOf(Color(0xFFFF7AB6), Color(0xFFDB2777)),
        sceneIcon = "🤝"
    ),
    SubjectConfig(
        subject = Subject.INFORMATICS,
        shortName = "Tin",
        title = "Tin học",
        gameName = "Phòng máy vui",
        description = "Bật sáng phòng máy.",
        icon = "💻",
        gradient = listOf(Color(0xFF22D3EE), Color(0xFF0891B2)),
        sceneIcon = "🖱️"
    ),
    SubjectConfig(
        subject = Subject.TECHNOLOGY,
        shortName = "CN",
        title = "Công nghệ",
        gameName = "Nhà thông minh bản làng",
        description = "Sắp đồ cho nhà sàn.",
        icon = "💡",
        gradient = listOf(Color(0xFFFBBF24), Color(0xFFF97316)),
        sceneIcon = "🏠"
    ),
    SubjectConfig(
        subject = Subject.PE,
        shortName = "TD",
        title = "Thể dục",
        gameName = "Vượt thử thách",
        description = "Chạy khỏe cùng Cún Pơ.",
        icon = "⚽",
        gradient = listOf(Color(0xFFFF6B6B), Color(0xFFDC2626)),
        sceneIcon = "🏃"
    ),
    SubjectConfig(
        subject = Subject.MUSIC,
        shortName = "ÂN",
        title = "Âm nhạc",
        gameName = "Nghe âm đoán đúng",
        description = "Nghe vui, chọn đúng.",
        icon = "🎵",
        gradient = listOf(Color(0xFFF472B6), Color(0xFF8B5CF6)),
        sceneIcon = "🎤"
    ),
    SubjectConfig(
        subject = Subject.ART,
        shortName = "MT",
        title = "Mĩ thuật",
        gameName = "Tô màu bản làng",
        description = "Làm tranh sáng lên.",
        icon = "🎨",
        gradient = listOf(Color(0xFFFB7185), Color(0xFFF97316)),
        sceneIcon = "🖌️"
    ),
    SubjectConfig(
        subject = Subject.EXPERIENCE,
        shortName = "TNHN",
        title = "Trải nghiệm",
        gameName = "Nhiệm vụ bán trú",
        description = "Tự chăm mình thật tốt.",
        icon = "🎒",
        gradient = listOf(Color(0xFF2DD4BF), Color(0xFF0D9488)),
        sceneIcon = "⭐"
    ),
    SubjectConfig(
        subject = Subject.LOCAL_EDUCATION,
        shortName = "GDĐP",
        title = "GDĐP",
        gameName = "Khám phá Điện Biên",
        description = "Hiểu thêm quê mình.",
        icon = "⛰️",
        gradient = listOf(Color(0xFF4ADE80), Color(0xFF166534)),
        sceneIcon = "🏡"
    )
)

fun subjectConfigOf(subject: Subject): SubjectConfig {
    return subjectConfigs.first { it.subject == subject }
}
