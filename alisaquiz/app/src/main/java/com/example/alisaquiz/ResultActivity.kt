package com.example.alisaquiz

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

class ResultActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Убираем ActionBar
        try {
            actionBar?.hide()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Получаем данные
        val quizTitle = intent.getStringExtra("QUIZ_TITLE") ?: "Тест"
        val totalScore = intent.getIntExtra("TOTAL_SCORE", 0)
        val maxScore = intent.getIntExtra("MAX_SCORE", 15)
        val resultTitle = intent.getStringExtra("RESULT_TITLE") ?: "Результат"
        val resultDesc = intent.getStringExtra("RESULT_DESC") ?: "Спасибо за прохождение!"

        // Загружаем результат из базы для показа картинки
        val dbHelper = DatabaseHelper(this)
        val quizId = intent.getIntExtra("QUIZ_ID", 0)
        val dbResult = if (quizId > 0) {
            dbHelper.getResultByScore(quizId, totalScore)
        } else {
            null
        }

        // Создаем layout
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setPadding(40, 60, 40, 40)
            setBackgroundColor(Color.parseColor("#E6F3FF")) // светло-голубой
            gravity = Gravity.CENTER
        }

        // Заголовок
        val title = TextView(this).apply {
            text = "🎊 Твой результат! 🎊"
            textSize = 30f
            setTextColor(Color.parseColor("#006400")) // темно-зеленый
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 30
            }
        }

        // Название теста
        val testTitle = TextView(this).apply {
            text = quizTitle
            textSize = 24f
            setTextColor(Color.parseColor("#8B4513")) // коричневый
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 20
            }
        }

        // Баллы
        val scoreText = TextView(this).apply {
            text = "Ты набрал(а): $totalScore/$maxScore баллов"
            textSize = 20f
            setTextColor(Color.parseColor("#2E7D32")) // зеленый
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 30
            }
        }

        // Картинка результата (если есть)
        val resultImage = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                200, // ширина
                200  // высота
            ).apply {
                gravity = Gravity.CENTER
                bottomMargin = 20
            }

            // Пробуем загрузить картинку из результата
            if (dbResult?.imageName != null) {
                val resId = try {
                    resources.getIdentifier(dbResult.imageName, "drawable", packageName)
                } catch (e: Exception) {
                    0
                }

                if (resId != 0) {
                    setImageResource(resId)
                } else {
                    // Если картинки нет, показываем эмодзи
                    val emoji = when {
                        resultTitle.contains("🍔") -> "🍔"
                        resultTitle.contains("🌊") -> "🌊"
                        resultTitle.contains("🗣️") -> "🗣️"
                        resultTitle.contains("🥄") -> "🥄"
                        else -> "🎯"
                    }
                    val textView = TextView(this@ResultActivity).apply {
                        text = emoji
                        textSize = 80f
                        gravity = Gravity.CENTER
                    }
                    // Нельзя добавить TextView в ImageView, просто пропустим
                }
            }
        }

        // Название результата
        val resultTitleText = TextView(this).apply {
            text = resultTitle
            textSize = 28f
            setTextColor(Color.BLACK)
            gravity = Gravity.CENTER
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 20
            }
        }

        // Описание результата
        val resultDescText = TextView(this).apply {
            text = resultDesc
            textSize = 18f
            setTextColor(Color.DKGRAY)
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 40
                setPadding(20, 0, 20, 0)
            }
        }

        // Кнопка "В главное меню"
        val backButton = Button(this).apply {
            text = "🏠 В главное меню"
            setBackgroundColor(Color.parseColor("#FF6347"))
            setTextColor(Color.WHITE)
            textSize = 18f
            setPadding(40, 20, 40, 20)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )

            setOnClickListener {
                val intent = Intent(this@ResultActivity, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                startActivity(intent)
                finish()
            }
        }

        // Кнопка "Пройти еще раз"
        val retryButton = Button(this).apply {
            text = "🔄 Пройти еще раз"
            setBackgroundColor(Color.parseColor("#4682B4"))
            setTextColor(Color.WHITE)
            textSize = 18f
            setPadding(40, 20, 40, 20)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 15
            }

            setOnClickListener {
                finish() // возвращаемся к тесту
            }
        }

        // Добавляем всё
        layout.addView(title)
        layout.addView(testTitle)
        layout.addView(scoreText)
        layout.addView(resultImage)
        layout.addView(resultTitleText)
        layout.addView(resultDescText)
        layout.addView(backButton)
        layout.addView(retryButton)

        setContentView(layout)
    }
}