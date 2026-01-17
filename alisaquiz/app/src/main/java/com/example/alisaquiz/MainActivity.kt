package com.example.alisaquiz

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Получаем размеры экрана
        val displayMetrics = resources.displayMetrics
        val screenWidth = displayMetrics.widthPixels

        // Создаем основной layout на весь экран
        val mainLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(Color.parseColor("#FFFAF0"))
            gravity = Gravity.CENTER
            setPadding(0, 40, 0, 20)
        }

        // Заголовок (большой)
        val title = TextView(this).apply {
            text = "✨ Alisa Quiz ✨"
            textSize = 38f
            setTextColor(Color.parseColor("#8B4513"))
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 50
            }
        }

        // Загружаем тесты из базы данных
        val dbHelper = DatabaseHelper(this)
        val quizzes = dbHelper.getAllQuizzes()

        // Контейнер для сетки 2x2
        val gridContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                weight = 1f
            }
            gravity = Gravity.CENTER
        }

        // Рассчитываем размер для картинок (40% от ширины экрана)
        val imageSize = (screenWidth * 0.4).toInt()
        val itemWidth = (screenWidth * 0.45).toInt()

        // Создаем сетку 2x2
        for (row in 0..1) {
            val rowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                gravity = Gravity.CENTER
                weightSum = 2f
            }

            for (col in 0..1) {
                val index = row * 2 + col
                if (index < quizzes.size) {
                    val quiz = quizzes[index]

                    // Создаем контейнер для картинки и текста
                    val testContainer = createTestItem(quiz, index, imageSize, itemWidth)

                    // Параметры для равномерного распределения
                    val params = LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        weight = 1f
                        gravity = Gravity.CENTER
                        marginStart = 5
                        marginEnd = 5
                        topMargin = 5
                        bottomMargin = 5
                    }

                    testContainer.layoutParams = params
                    rowLayout.addView(testContainer)
                }
            }

            gridContainer.addView(rowLayout)
        }

        // Нижний отступ
        val bottomSpacer = View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0
            ).apply {
                weight = 0.3f
            }
        }

        // Добавляем всё на экран
        mainLayout.addView(title)
        mainLayout.addView(gridContainer)
        mainLayout.addView(bottomSpacer)

        setContentView(mainLayout)

        // Проверка загрузки тестов
        println("=== ЗАГРУЖЕНО ТЕСТОВ: ${quizzes.size} ===")
        for (quiz in quizzes) {
            println("• ${quiz.title} (ID: ${quiz.id})")
        }
    }

    // Создание элемента теста (картинка + текст)
    private fun createTestItem(quiz: Quiz, index: Int, imageSize: Int, itemWidth: Int): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(15, 15, 15, 15)

            // Размеры контейнера
            layoutParams = LinearLayout.LayoutParams(
                itemWidth,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            // Скругленные углы и тень
            background = createRoundedDrawable(Color.WHITE, 20f)

            // Картинка (большая!)
            val imageView = ImageView(this@MainActivity).apply {
                layoutParams = LinearLayout.LayoutParams(
                    imageSize, // большая ширина
                    imageSize  // большая высота (квадрат)
                ).apply {
                    gravity = Gravity.CENTER
                    bottomMargin = 15
                }

                // Загружаем картинку
                val resId = try {
                    resources.getIdentifier(quiz.imageName, "drawable", packageName)
                } catch (e: Exception) {
                    0
                }

                if (resId != 0) {
                    setImageResource(resId)
                    scaleType = ImageView.ScaleType.CENTER_CROP
                    adjustViewBounds = true
                } else {
                    // Если картинки нет, показываем цветной квадрат
                    setBackgroundColor(Color.parseColor("#FF6347"))
                }

                // Скругленные углы у картинки
                background = createRoundedDrawable(Color.TRANSPARENT, 15f)
            }

            // Текст под картинкой (большой)
            val textView = TextView(this@MainActivity).apply {
                text = quiz.title
                textSize = 18f  // Увеличили текст
                setTextColor(Color.BLACK)
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }

            // Добавляем картинку и текст
            addView(imageView)
            addView(textView)

            // Обработчик нажатия на весь элемент
            setOnClickListener {
                val intent = Intent(this@MainActivity, QuizActivity::class.java)
                intent.putExtra("QUIZ_ID", quiz.id)  // Передаем ID теста из базы
                startActivity(intent)
            }

            // Эффект нажатия
            setOnTouchListener { v, event ->
                when (event.action) {
                    android.view.MotionEvent.ACTION_DOWN -> {
                        v.alpha = 0.7f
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

    // Функция для создания скругленного фона с тенью
    private fun createRoundedDrawable(color: Int, cornerRadius: Float): android.graphics.drawable.GradientDrawable {
        return android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.RECTANGLE
            setCornerRadius(cornerRadius)
            setColor(color)
            setStroke(3, Color.parseColor("#E0E0E0"))
        }
    }
}