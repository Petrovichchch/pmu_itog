package com.example.alisaquiz

// Модель для теста
data class Quiz(
    val id: Int,
    val title: String,
    val imageName: String,
    val description: String = ""
)

// Модель для вопроса
data class Question(
    val id: Int,
    val quizId: Int,
    val questionText: String,
    val questionType: String = "text", // text, image, audio
    val points: Int = 1 // баллы за ответ
)

// Модель для варианта ответа
data class AnswerOption(
    val id: Int,
    val questionId: Int,
    val optionText: String,
    val isCorrect: Boolean = false,
    val points: Int = 0 // баллы за этот вариант
)

// Модель для результата
data class QuizResult(
    val id: Int,
    val quizId: Int,
    val title: String,
    val description: String,
    val imageName: String,
    val minScore: Int,
    val maxScore: Int
)