package com.banlang.petai.models

data class Question(
    val id: Int,
    val subject: Subject,
    val questionText: String,
    val options: List<String>,
    val correctAnswerIndex: Int,
    val difficulty: Difficulty,
    val optionalIcon: String = "",
    val explanation: String = ""
)

enum class Subject {
    MATH,
    LITERATURE,
    ENGLISH,
    SCIENCE,
    HISTORY_GEOGRAPHY,
    CIVIC,
    INFORMATICS,
    TECHNOLOGY,
    PE,
    MUSIC,
    ART,
    EXPERIENCE,
    LOCAL_EDUCATION
}

enum class Difficulty {
    EASY,
    MEDIUM,
    HARD
}
