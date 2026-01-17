package com.example.alisaquiz

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import org.json.JSONArray

class DatabaseHelper(context: Context) : SQLiteOpenHelper(
    context,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {

    companion object {
        private const val DATABASE_NAME = "alisa_quiz.db"
        private const val DATABASE_VERSION = 1

        // Таблицы
        const val TABLE_QUIZZES = "quizzes"
        const val TABLE_QUESTIONS = "questions"
        const val TABLE_ANSWERS = "answers"
        const val TABLE_RESULTS = "results"

        // Общие колонки
        const val COL_ID = "_id"

        // Для quizzes
        const val COL_QUIZ_TITLE = "title"
        const val COL_QUIZ_IMAGE = "image_name"
        const val COL_QUIZ_DESC = "description"

        // Для questions
        const val COL_QUESTION_QUIZ_ID = "quiz_id"
        const val COL_QUESTION_TEXT = "question_text"
        const val COL_QUESTION_TYPE = "question_type"
        const val COL_QUESTION_POINTS = "points"

        // Для answers
        const val COL_ANSWER_QUESTION_ID = "question_id"
        const val COL_ANSWER_TEXT = "answer_text"
        const val COL_ANSWER_IS_CORRECT = "is_correct"
        const val COL_ANSWER_POINTS = "answer_points"

        // Для results
        const val COL_RESULT_QUIZ_ID = "quiz_id"
        const val COL_RESULT_TITLE = "result_title"
        const val COL_RESULT_DESC = "result_description"
        const val COL_RESULT_IMAGE = "result_image"
        const val COL_RESULT_MIN_SCORE = "min_score"
        const val COL_RESULT_MAX_SCORE = "max_score"
    }

    override fun onCreate(db: SQLiteDatabase) {
        // Таблица тестов
        val createQuizzesTable = """
            CREATE TABLE $TABLE_QUIZZES (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_QUIZ_TITLE TEXT NOT NULL,
                $COL_QUIZ_IMAGE TEXT,
                $COL_QUIZ_DESC TEXT
            )
        """.trimIndent()

        // Таблица вопросов
        val createQuestionsTable = """
            CREATE TABLE $TABLE_QUESTIONS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_QUESTION_QUIZ_ID INTEGER NOT NULL,
                $COL_QUESTION_TEXT TEXT NOT NULL,
                $COL_QUESTION_TYPE TEXT DEFAULT 'text',
                $COL_QUESTION_POINTS INTEGER DEFAULT 1,
                FOREIGN KEY ($COL_QUESTION_QUIZ_ID) REFERENCES $TABLE_QUIZZES($COL_ID)
            )
        """.trimIndent()

        // Таблица ответов
        val createAnswersTable = """
            CREATE TABLE $TABLE_ANSWERS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_ANSWER_QUESTION_ID INTEGER NOT NULL,
                $COL_ANSWER_TEXT TEXT NOT NULL,
                $COL_ANSWER_IS_CORRECT INTEGER DEFAULT 0,
                $COL_ANSWER_POINTS INTEGER DEFAULT 0,
                FOREIGN KEY ($COL_ANSWER_QUESTION_ID) REFERENCES $TABLE_QUESTIONS($COL_ID)
            )
        """.trimIndent()

        // Таблица результатов
        val createResultsTable = """
            CREATE TABLE $TABLE_RESULTS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_RESULT_QUIZ_ID INTEGER NOT NULL,
                $COL_RESULT_TITLE TEXT NOT NULL,
                $COL_RESULT_DESC TEXT,
                $COL_RESULT_IMAGE TEXT,
                $COL_RESULT_MIN_SCORE INTEGER NOT NULL,
                $COL_RESULT_MAX_SCORE INTEGER NOT NULL,
                FOREIGN KEY ($COL_RESULT_QUIZ_ID) REFERENCES $TABLE_QUIZZES($COL_ID)
            )
        """.trimIndent()

        db.execSQL(createQuizzesTable)
        db.execSQL(createQuestionsTable)
        db.execSQL(createAnswersTable)
        db.execSQL(createResultsTable)

        // Заполняем базу начальными данными
        insertInitialData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_RESULTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ANSWERS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_QUESTIONS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_QUIZZES")
        onCreate(db)
    }

    // ========== ФУНКЦИИ ДЛЯ РАБОТЫ С ТЕСТАМИ ==========

    fun getAllQuizzes(): List<Quiz> {
        val quizzes = mutableListOf<Quiz>()
        val db = readableDatabase

        val cursor = db.rawQuery("SELECT * FROM $TABLE_QUIZZES ORDER BY $COL_ID", null)

        while (cursor.moveToNext()) {
            val id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID))
            val title = cursor.getString(cursor.getColumnIndexOrThrow(COL_QUIZ_TITLE))
            val image = cursor.getString(cursor.getColumnIndexOrThrow(COL_QUIZ_IMAGE))
            val desc = cursor.getString(cursor.getColumnIndexOrThrow(COL_QUIZ_DESC))
            quizzes.add(Quiz(id, title, image, desc))
        }

        cursor.close()
        return quizzes
    }

    fun getQuizById(quizId: Int): Quiz? {
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_QUIZZES WHERE $COL_ID = ?",
            arrayOf(quizId.toString())
        )

        return if (cursor.moveToFirst()) {
            val id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID))
            val title = cursor.getString(cursor.getColumnIndexOrThrow(COL_QUIZ_TITLE))
            val image = cursor.getString(cursor.getColumnIndexOrThrow(COL_QUIZ_IMAGE))
            val desc = cursor.getString(cursor.getColumnIndexOrThrow(COL_QUIZ_DESC))
            cursor.close()
            Quiz(id, title, image, desc)
        } else {
            cursor.close()
            null
        }
    }

    // ========== ФУНКЦИИ ДЛЯ РАБОТЫ С ВОПРОСАМИ ==========

    fun getQuestionsByQuizId(quizId: Int): List<Question> {
        val questions = mutableListOf<Question>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_QUESTIONS WHERE $COL_QUESTION_QUIZ_ID = ? ORDER BY $COL_ID",
            arrayOf(quizId.toString())
        )

        while (cursor.moveToNext()) {
            val id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID))
            val quizIdDb = cursor.getInt(cursor.getColumnIndexOrThrow(COL_QUESTION_QUIZ_ID))
            val text = cursor.getString(cursor.getColumnIndexOrThrow(COL_QUESTION_TEXT))
            val type = cursor.getString(cursor.getColumnIndexOrThrow(COL_QUESTION_TYPE))
            val points = cursor.getInt(cursor.getColumnIndexOrThrow(COL_QUESTION_POINTS))
            questions.add(Question(id, quizIdDb, text, type, points))
        }

        cursor.close()
        return questions
    }

    // ========== ФУНКЦИИ ДЛЯ РАБОТЫ С ОТВЕТАМИ ==========

    fun getAnswersByQuestionId(questionId: Int): List<AnswerOption> {
        val answers = mutableListOf<AnswerOption>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_ANSWERS WHERE $COL_ANSWER_QUESTION_ID = ? ORDER BY $COL_ID",
            arrayOf(questionId.toString())
        )

        while (cursor.moveToNext()) {
            val id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID))
            val questionIdDb = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ANSWER_QUESTION_ID))
            val text = cursor.getString(cursor.getColumnIndexOrThrow(COL_ANSWER_TEXT))
            val isCorrect = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ANSWER_IS_CORRECT)) == 1
            val points = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ANSWER_POINTS))
            answers.add(AnswerOption(id, questionIdDb, text, isCorrect, points))
        }

        cursor.close()
        return answers
    }

    // ========== ФУНКЦИИ ДЛЯ РАБОТЫ С РЕЗУЛЬТАТАМИ ==========

    fun getResultsByQuizId(quizId: Int): List<QuizResult> {
        val results = mutableListOf<QuizResult>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_RESULTS WHERE $COL_RESULT_QUIZ_ID = ? ORDER BY $COL_RESULT_MIN_SCORE",
            arrayOf(quizId.toString())
        )

        while (cursor.moveToNext()) {
            val id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID))
            val quizIdDb = cursor.getInt(cursor.getColumnIndexOrThrow(COL_RESULT_QUIZ_ID))
            val title = cursor.getString(cursor.getColumnIndexOrThrow(COL_RESULT_TITLE))
            val desc = cursor.getString(cursor.getColumnIndexOrThrow(COL_RESULT_DESC))
            val image = cursor.getString(cursor.getColumnIndexOrThrow(COL_RESULT_IMAGE))
            val minScore = cursor.getInt(cursor.getColumnIndexOrThrow(COL_RESULT_MIN_SCORE))
            val maxScore = cursor.getInt(cursor.getColumnIndexOrThrow(COL_RESULT_MAX_SCORE))
            results.add(QuizResult(id, quizIdDb, title, desc, image, minScore, maxScore))
        }

        cursor.close()
        return results
    }

    fun getResultByScore(quizId: Int, score: Int): QuizResult? {
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_RESULTS WHERE $COL_RESULT_QUIZ_ID = ? AND $COL_RESULT_MIN_SCORE <= ? AND $COL_RESULT_MAX_SCORE >= ?",
            arrayOf(quizId.toString(), score.toString(), score.toString())
        )

        return if (cursor.moveToFirst()) {
            val id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID))
            val quizIdDb = cursor.getInt(cursor.getColumnIndexOrThrow(COL_RESULT_QUIZ_ID))
            val title = cursor.getString(cursor.getColumnIndexOrThrow(COL_RESULT_TITLE))
            val desc = cursor.getString(cursor.getColumnIndexOrThrow(COL_RESULT_DESC))
            val image = cursor.getString(cursor.getColumnIndexOrThrow(COL_RESULT_IMAGE))
            val minScore = cursor.getInt(cursor.getColumnIndexOrThrow(COL_RESULT_MIN_SCORE))
            val maxScore = cursor.getInt(cursor.getColumnIndexOrThrow(COL_RESULT_MAX_SCORE))
            cursor.close()
            QuizResult(id, quizIdDb, title, desc, image, minScore, maxScore)
        } else {
            cursor.close()
            null
        }
    }

    // ========== ЗАПОЛНЕНИЕ БАЗЫ ДАННЫХ ==========

    private fun insertInitialData(db: SQLiteDatabase) {
        // Добавляем тесты
        val burgerQuizId = insertQuiz(db, "🍔 Какой ты бургер?", "quiz_burger", "Узнай, какой бургер соответствует твоему характеру!")
        val puddleQuizId = insertQuiz(db, "🌊 Какая ты лужа?", "quiz_puddle", "Какая лужа отражает твою сущность?")
        val phraseQuizId = insertQuiz(db, "🗣️ Какая ты фраза?", "quiz_phrase", "Какая фраза тебе подходит?")
        val spoonQuizId = insertQuiz(db, "🥄 Какая ты ложка?", "quiz_spoon", "Узнай, какая ты ложка!")

        // Добавляем вопросы и ответы
        insertBurgerQuizData(db, burgerQuizId)
        insertPuddleQuizData(db, puddleQuizId)
        insertPhraseQuizData(db, phraseQuizId)
        insertSpoonQuizData(db, spoonQuizId)

        // Добавляем УНИКАЛЬНЫЕ результаты для каждого теста
        insertBurgerResults(db, burgerQuizId)
        insertPuddleResults(db, puddleQuizId)
        insertPhraseResults(db, phraseQuizId)
        insertSpoonResults(db, spoonQuizId)
    }

    private fun insertQuiz(db: SQLiteDatabase, title: String, imageName: String, description: String): Long {
        val values = ContentValues().apply {
            put(COL_QUIZ_TITLE, title)
            put(COL_QUIZ_IMAGE, imageName)
            put(COL_QUIZ_DESC, description)
        }
        return db.insert(TABLE_QUIZZES, null, values)
    }

    private fun insertQuestion(db: SQLiteDatabase, quizId: Long, text: String, type: String = "text"): Long {
        val values = ContentValues().apply {
            put(COL_QUESTION_QUIZ_ID, quizId)
            put(COL_QUESTION_TEXT, text)
            put(COL_QUESTION_TYPE, type)
            put(COL_QUESTION_POINTS, 1)
        }
        return db.insert(TABLE_QUESTIONS, null, values)
    }

    private fun insertAnswer(db: SQLiteDatabase, questionId: Long, text: String, points: Int = 0, isCorrect: Boolean = false) {
        val values = ContentValues().apply {
            put(COL_ANSWER_QUESTION_ID, questionId)
            put(COL_ANSWER_TEXT, text)
            put(COL_ANSWER_POINTS, points)
            put(COL_ANSWER_IS_CORRECT, if (isCorrect) 1 else 0)
        }
        db.insert(TABLE_ANSWERS, null, values)
    }

    private fun insertResult(db: SQLiteDatabase, quizId: Long, title: String, description: String, imageName: String, minScore: Int, maxScore: Int) {
        val values = ContentValues().apply {
            put(COL_RESULT_QUIZ_ID, quizId)
            put(COL_RESULT_TITLE, title)
            put(COL_RESULT_DESC, description)
            put(COL_RESULT_IMAGE, imageName)
            put(COL_RESULT_MIN_SCORE, minScore)
            put(COL_RESULT_MAX_SCORE, maxScore)
        }
        db.insert(TABLE_RESULTS, null, values)
    }

    // ========== ДАННЫЕ ДЛЯ ТЕСТА ПРО БУРГЕР ==========

    private fun insertBurgerQuizData(db: SQLiteDatabase, quizId: Long) {
        // Вопрос 1
        val q1Id = insertQuestion(db, quizId, "вы любите бургер кинг?")
        insertAnswer(db, q1Id, "да", 0)
        insertAnswer(db, q1Id, "обожаю", -1)
        insertAnswer(db, q1Id, "нет", 2)
        insertAnswer(db, q1Id, "сами знаете че такое бургер кинг", 3)

        // Вопрос 2
        val q2Id = insertQuestion(db, quizId, "что вы обчно заказываете?")
        insertAnswer(db, q2Id, "все большое и много и сырный соус", 3)
        insertAnswer(db, q2Id, "картошка и чизбург с колой", 2)
        insertAnswer(db, q2Id, "вишневый пирог и мороженое", 1)
        insertAnswer(db, q2Id, "хамбуга чизбуга бигмак воппер", 3)

        // Вопрос 3
        val q3Id = insertQuestion(db, quizId, "я обычно ем в...")
        insertAnswer(db, q3Id, "мак", 3)
        insertAnswer(db, q3Id, "кфс", 1)
        insertAnswer(db, q3Id, "чамбакет", 3)
        insertAnswer(db, q3Id, "бургер кинг...", -1)

        // Вопрос 4
        val q4Id = insertQuestion(db, quizId, "выберите")
        insertAnswer(db, q4Id, "кола", 2)
        insertAnswer(db, q4Id, "бепси", 3)
        insertAnswer(db, q4Id, "фанта", 1)
        insertAnswer(db, q4Id, "спрайт", 1)

        // Вопрос 5
        val q5Id = insertQuestion(db, quizId, "выберите соус с которым вы себя ассоциируете")
        insertAnswer(db, q5Id, "кислосладкий", 1)
        insertAnswer(db, q5Id, "сырный", 2)
        insertAnswer(db, q5Id, "барбекю", 1)
        insertAnswer(db, q5Id, "1000 островов", 3)
    }



    private fun insertPuddleQuizData(db: SQLiteDatabase, quizId: Long) {
        // Вопросы для теста про лужу
        val q1Id = insertQuestion(db, quizId, "как громко ты чихаешь?")
        insertAnswer(db, q1Id, "до дрожи стен", 3)
        insertAnswer(db, q1Id, "средненько", 2)
        insertAnswer(db, q1Id, "тихонечко", 1)
        insertAnswer(db, q1Id, "в себя (я дуралей)", -5)

        // Вопрос 2
        val q2Id = insertQuestion(db, quizId, "какой асфальт твой любимый?")
        insertAnswer(db, q2Id, "мокрый осенний", 1)
        insertAnswer(db, q2Id, "сухой летний", 2)
        insertAnswer(db, q2Id, "расплавленный адовый чтобы можно было как жвачку есть", 3)
        insertAnswer(db, q2Id, "зимний скользкий", 0)

        // Вопрос 3
        val q3Id = insertQuestion(db, quizId, "апчхэу")
        insertAnswer(db, q3Id, "будь здоров", 3)
        insertAnswer(db, q3Id, "апчхе", 2)
        insertAnswer(db, q3Id, "спасибо", 1)
        insertAnswer(db, q3Id, "чех", 3)

        // Вопрос 4
        val q4Id = insertQuestion(db, quizId, "как часто ты моешься?")
        insertAnswer(db, q4Id, "каждый день, иногда по 2 раза", 3)
        insertAnswer(db, q4Id, "раз в 2-3 дня", 2)
        insertAnswer(db, q4Id, "раз в неделю", 1)
        insertAnswer(db, q4Id, "чего", 0)

        // Вопрос 5
        val q5Id = insertQuestion(db, quizId, "сколько ты пьешь воды в день?")
        insertAnswer(db, q5Id, "5 литров", 3)
        insertAnswer(db, q5Id, "2 литра", 2)
        insertAnswer(db, q5Id, "1 литр", 1)
        insertAnswer(db, q5Id, "0 литров", 0)
    }

    private fun insertPhraseQuizData(db: SQLiteDatabase, quizId: Long) {
        // Вопрос 1
        val q1Id = insertQuestion(db, quizId, "фаа пэпэ коко...?")
        insertAnswer(db, q1Id, "шнеле", -1)
        insertAnswer(db, q1Id, "шнейне", 3)
        insertAnswer(db, q1Id, "шнейе", 1)
        insertAnswer(db, q1Id, "шаурма", 0)

        // Вопрос 2
        val q2Id = insertQuestion(db, quizId, "выберите стихию")
        insertAnswer(db, q2Id, "огонь", 0)
        insertAnswer(db, q2Id, "вода", 2)
        insertAnswer(db, q2Id, "земля", 1)
        insertAnswer(db, q2Id, "воздух", 3)

        // Вопрос 3
        val q3Id = insertQuestion(db, quizId, "выберите слово более близкое вам по духу")
        insertAnswer(db, q3Id, "чуитс", 3)
        insertAnswer(db, q3Id, "чиназес", 2)
        insertAnswer(db, q3Id, "чинквилла", 1)
        insertAnswer(db, q3Id, "чего", 0)

        // Вопрос 4
        val q4Id = insertQuestion(db, quizId, "выберите правильное ударение")
        insertAnswer(db, q4Id, "обеспЕчение", 3)
        insertAnswer(db, q4Id, "обеспечЕние", 0)
        insertAnswer(db, q4Id, "не буду", 1)
        insertAnswer(db, q4Id, "не знаю", -2)

        // Вопрос 5
        val q5Id = insertQuestion(db, quizId, "переехали бы вы в квартиру ларисы долиной?")
        insertAnswer(db, q5Id, "да", 3)
        insertAnswer(db, q5Id, "нет она кринж (квартира)", 1)
        insertAnswer(db, q5Id, "нет она кринж (лариса)", 1)
        insertAnswer(db, q5Id, "нет я бы не выиграл суд", 1)
    }

    private fun insertSpoonQuizData(db: SQLiteDatabase, quizId: Long) {
        val q1Id = insertQuestion(db, quizId, "я больше люблю пользоваться...")
        insertAnswer(db, q1Id, "чайной ложкой", 3)
        insertAnswer(db, q1Id, "десертной ложкой", 2)
        insertAnswer(db, q1Id, "столовой ложкой", 0)
        insertAnswer(db, q1Id, "половником", 3)

        // Вопрос 2
        val q2Id = insertQuestion(db, quizId, "выберите песню?")
        insertAnswer(db, q2Id, "ви ар чарли кирк", 3)
        insertAnswer(db, q2Id, "кабы не было бургер кинга", 2)
        insertAnswer(db, q2Id, "нет не выберу", -10)
        insertAnswer(db, q2Id, "энергия храпа смешарики", 3)

        // Вопрос 3
        val q3Id = insertQuestion(db, quizId, "какую еду вы щас хотите")
        insertAnswer(db, q3Id, "кисли конфеты", 0)
        insertAnswer(db, q3Id, "чипсы", 1)
        insertAnswer(db, q3Id, "свиную рульку 50 кг", 3)
        insertAnswer(db, q3Id, "супи каши риба на пару", 3)

        // Вопрос 4
        val q4Id = insertQuestion(db, quizId, "ваш любимая геометрическая фигура")
        insertAnswer(db, q4Id, "круг", 3)
        insertAnswer(db, q4Id, "квадрат", 2)
        insertAnswer(db, q3Id, "треугольник", 1)
        insertAnswer(db, q4Id, "тессеракт", 0)

        // Вопрос 5
        val q5Id = insertQuestion(db, quizId, "как вы расслабляетесь?")
        insertAnswer(db, q5Id, "а мы и не напрягаемся", 3)
        insertAnswer(db, q5Id, "играю в компик", 2)
        insertAnswer(db, q5Id, "делаю приложение с тестами", 1)
        insertAnswer(db, q5Id, "лежу", 0)
    }

    // ========== РЕЗУЛЬТАТЫ ДЛЯ ВСЕХ ТЕСТОВ ==========

    private fun insertBurgerResults(db: SQLiteDatabase, quizId: Long) {
        // Результат 1 (0-4 баллов)
        insertResult(db, quizId,
            "вы бэйсик бургер",
            "ужас, вами только голубь наестся, надеюсь вам амэриканский бургер не дороже родины",
            "result_classic",
            -50, 4
        )

        // Результат 2 (5-8 баллов)
        insertResult(db, quizId,
            "чезбарго",
            "вы нестареющая классика, это просто замечательно",
            "result_cheese",
            5, 8
        )

        // Результат 3 (9-12 баллов)
        insertResult(db, quizId,
            "бигмак",
            "большой (биг) мак (мак), поздравляю!! вы крутой и большой",
            "result_vegan",
            9, 12
        )

        // Результат 4 (13-15 баллов)
        insertResult(db, quizId,
            "тройной впоппер",
            "вы просто титан какой-то",
            "result_spicy",
            13, 15
        )
    }

    // Результаты для теста про лужу
    private fun insertPuddleResults(db: SQLiteDatabase, quizId: Long) {
        insertResult(db, quizId,
            "лужа кот наплакал",
            "вы ооочень очень маленьки",
            "puddle_small",
            -50, 4
        )

        insertResult(db, quizId,
            "бензиновая лужа",
            "вы красивое...но ваняете",
            "puddle_clear",
            5, 8
        )

        insertResult(db, quizId,
            "лужа метр на метр",
            "вас не очень любят к сожалению, но пусть смотрят куда идут, а еще лучше пусть носят резики и все будут в плюсе",
            "puddle_deep",
            9, 12
        )

        insertResult(db, quizId,
            "та самая лужа у дома размером с атлантический",
            "вы национальное достояние и вас показывают по новостям",
            "puddle_big",
            13, 15
        )
    }

    // Результаты для теста про фразу
    private fun insertPhraseResults(db: SQLiteDatabase, quizId: Long) {
        insertResult(db, quizId,
            "кх я ем этот red помидор пэпэ вотафа",
            "шнейне кхэ",
            "phrase_quiet",
            -50, 4
        )

        insertResult(db, quizId,
            "орандж джус натуральный пэпэ ватафа",
            "фа ватафа",
            "phrase_thoughtful",
            5, 8
        )

        insertResult(db, quizId,
            "фа ватафа шнейне правильно говорить ПЭПЭ",
            "какая свинка пепе, лягушонок ПЭПЭ",
            "phrase_funny",
            9, 12
        )

        insertResult(db, quizId,
            "ехал пэпэ через шнейне",
            "видит пэпэ в шнейне фа",
            "phrase_decisive",
            13, 15
        )
    }

    // Результаты для теста про ложку
    private fun insertSpoonResults(db: SQLiteDatabase, quizId: Long) {
        insertResult(db, quizId,
            "чайная ложка",
            "лишь бы чаи гонять да печенье точить, нет бы чего путного поесть",
            "spoon_tea",
            -50, 4
        )

        insertResult(db, quizId,
            "столовая ложка",
            "вы баззовая ложка, без вас все бы были голодными",
            "spoon_table",
            5, 8
        )

        insertResult(db, quizId,
            "десертная ложка",
            "вас путают со столовой, но не расстраивайтесь по этому поводу",
            "spoon_dessert",
            9, 12
        )

        insertResult(db, quizId,
            "ужасно длинная ложка",
            "сделаны для того чтобы пить чай из ужасно длинного чайника",
            "spoon_wooden",
            13, 15
        )
    }
}