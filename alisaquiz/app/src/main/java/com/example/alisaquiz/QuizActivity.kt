package com.example.alisaquiz

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class QuizActivity : Activity() {

    private var selectedOption = -1
    private lateinit var optionButtons: MutableList<Button>
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var currentQuiz: Quiz
    private lateinit var questions: List<Question>
    private var currentQuestionIndex = 0
    private var totalScore = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Убираем ActionBar
        try {
            actionBar?.hide()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        dbHelper = DatabaseHelper(this)

        // Получаем ID теста
        val quizId = intent.getIntExtra("QUIZ_ID", 1)

        // Загружаем тест из БД
        currentQuiz = dbHelper.getQuizById(quizId) ?: run {
            Quiz(1, "Тест", "quiz_burger", "Тестовый опрос")
        }

        // Загружаем вопросы для этого теста
        questions = dbHelper.getQuestionsByQuizId(quizId)

        if (questions.isEmpty()) {
            showNoQuestionsScreen()
            return
        }

        // Создаем интерфейс для первого вопроса
        showQuestion(currentQuestionIndex)
    }

    private fun showQuestion(questionIndex: Int) {
        if (questionIndex >= questions.size) {
            showResult()
            return
        }

        val question = questions[questionIndex]
        val answers = dbHelper.getAnswersByQuestionId(question.id)

        optionButtons = mutableListOf()
        selectedOption = -1

        // Создаем основной layout
        val mainLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            gravity = Gravity.CENTER  // ← ВАЖНО: всё по центру!
            setBackgroundColor(Color.WHITE)
            setPadding(40, 40, 40, 40)
        }

        // Контейнер с прокруткой (на всякий случай)
        val scrollView = ScrollView(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            isFillViewport = true  // Заполняет весь экран
        }

        // Контент по центру
        val contentLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            gravity = Gravity.CENTER
        }

        // Заголовок теста (по центру)
        val title = TextView(this).apply {
            text = currentQuiz.title
            textSize = 24f
            setTextColor(Color.parseColor("#8B0000"))
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 30
            }
        }

        // Прогресс (вопрос X из Y) - по центру
        val progress = TextView(this).apply {
            text = "Вопрос ${questionIndex + 1} из ${questions.size}"
            textSize = 16f
            setTextColor(Color.GRAY)
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 20
            }
        }

        // Вопрос (большой и по центру)
        val questionContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            gravity = Gravity.CENTER
            setPadding(20, 30, 20, 30)
            background = createRoundedDrawable(Color.parseColor("#F8F8F8"), 20f)
        }

        val questionText = TextView(this).apply {
            text = "❓ ${question.questionText} ❓"
            textSize = 22f
            setTextColor(Color.BLACK)
            gravity = Gravity.CENTER
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        questionContainer.addView(questionText)

        // Контейнер для вариантов ответов (по центру)
        val optionsContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            gravity = Gravity.CENTER
            setPadding(20, 30, 20, 20)
        }

        // Создаем красивые кнопки вариантов ответов
        for ((index, answer) in answers.withIndex()) {
            val button = createAnswerButton(answer, index)
            optionButtons.add(button)

            val buttonContainer = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                gravity = Gravity.CENTER
            }

            buttonContainer.addView(button)
            optionsContainer.addView(buttonContainer)
        }

        // Кнопка "Далее" (по центру)
        val nextButton = Button(this).apply {
            text = if (questionIndex < questions.size - 1) "Далее →" else "🎯 Узнать результат"
            textSize = 20f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(50, 25, 50, 25)

            background = createRoundedDrawable(
                Color.parseColor("#4CAF50"),
                25f
            )

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 40
                gravity = Gravity.CENTER
            }

            setOnClickListener {
                if (selectedOption == -1) {
                    showToast("Выберите вариант ответа!")
                    return@setOnClickListener
                }

                // Добавляем баллы за ответ
                totalScore += answers[selectedOption].points
                currentQuestionIndex++
                showQuestion(currentQuestionIndex)
            }
        }

        // Кнопка "Назад" (вверху слева, но маленькая)
        val backButton = Button(this).apply {
            text = "← Назад"
            textSize = 14f
            setTextColor(Color.WHITE)
            setPadding(15, 10, 15, 10)

            background = createRoundedDrawable(
                Color.parseColor("#757575"),
                15f
            )

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.START
                bottomMargin = 20
            }

            setOnClickListener {
                finish()
            }
        }

        // Добавляем всё в правильном порядке
        contentLayout.addView(title)
        contentLayout.addView(progress)
        contentLayout.addView(questionContainer)
        contentLayout.addView(optionsContainer)
        contentLayout.addView(nextButton)

        mainLayout.addView(backButton)
        mainLayout.addView(contentLayout)

        scrollView.addView(mainLayout)
        setContentView(scrollView)
    }

    private fun createAnswerButton(answer: AnswerOption, index: Int): Button {
        return Button(this).apply {
            text = answer.optionText
            textSize = 18f
            setTextColor(Color.BLACK)
            gravity = Gravity.CENTER
            setPadding(40, 25, 40, 25)  // Больше отступов

            // Начальный фон
            background = createRoundedDrawable(
                Color.parseColor("#F5F5F5"),
                20f  // Больше скругление
            )

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 15
                bottomMargin = 5
            }

            setOnClickListener {
                // Сбрасываем фон всех кнопок
                optionButtons.forEach {
                    it.background = createRoundedDrawable(
                        Color.parseColor("#F5F5F5"),
                        20f
                    )
                }

                // Подсвечиваем выбранную
                background = createRoundedDrawable(
                    Color.parseColor("#E3F2FD"),
                    20f
                )

                selectedOption = index
            }

            // Эффект при нажатии
            setOnTouchListener { v, event ->
                when (event.action) {
                    android.view.MotionEvent.ACTION_DOWN -> {
                        v.alpha = 0.8f
                    }
                    android.view.MotionEvent.ACTION_UP,
                    android.view.MotionEvent.ACTION_CANCEL -> {
                        v.alpha = 1.0f
                    }
                }
                false
            }
        }
    }

    private fun showResult() {
        // Получаем результат по баллам
        val result = dbHelper.getResultByScore(currentQuiz.id, totalScore)

        val intent = Intent(this, ResultActivity::class.java)
        intent.putExtra("QUIZ_ID", currentQuiz.id)
        intent.putExtra("QUIZ_TITLE", currentQuiz.title)
        intent.putExtra("TOTAL_SCORE", totalScore)
        intent.putExtra("MAX_SCORE", questions.size * 3)
        intent.putExtra("RESULT_TITLE", result?.title ?: "Результат")
        intent.putExtra("RESULT_DESC", result?.description ?: "Спасибо за прохождение!")
        startActivity(intent)
        finish()
    }

    private fun showNoQuestionsScreen() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            gravity = Gravity.CENTER  // По центру!
            setPadding(40, 40, 40, 40)
            setBackgroundColor(Color.WHITE)
        }

        val message = TextView(this).apply {
            text = "⚠️ В этом тесте пока нет вопросов\n\nПопробуйте другой тест!"
            textSize = 20f
            setTextColor(Color.RED)
            gravity = Gravity.CENTER  // По центру!
        }

        val backButton = Button(this).apply {
            text = "Назад к тестам"
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.CENTER
                topMargin = 30
            }
            setOnClickListener { finish() }
        }

        layout.addView(message)
        layout.addView(backButton)
        setContentView(layout)
    }

    private fun createRoundedDrawable(color: Int, cornerRadius: Float): android.graphics.drawable.GradientDrawable {
        return android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.RECTANGLE
            setCornerRadius(cornerRadius)
            setColor(color)
            setStroke(2, Color.parseColor("#E0E0E0"))
        }
    }

    private fun showToast(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
    }
}