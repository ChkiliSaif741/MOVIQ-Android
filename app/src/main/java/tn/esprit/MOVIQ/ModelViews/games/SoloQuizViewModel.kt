package tn.esprit.MOVIQ.ModelViews.games

import android.util.Log
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import androidx.core.text.HtmlCompat
import tn.esprit.MOVIQ.Models.games.QuizQuestion

open class SoloQuizViewModel : ViewModel() {

    // Total time spent on the whole quiz
    var totalTimeSpent by mutableStateOf(0)

    // Main Quiz States
    var questions by mutableStateOf<List<QuizQuestion>>(emptyList())
    var currentIndex by mutableStateOf(0)
    var selectedAnswer by mutableStateOf<String?>(null)
    var score by mutableStateOf(0)

    val currentQuestion: QuizQuestion?
        get() = questions.getOrNull(currentIndex)

    val totalQuestions: Int
        get() = questions.size


    // ⭐ SOLUTION 1: Use single API call with 10 questions from movies only
    // This avoids rate limiting by making just ONE request
    fun loadQuestions(difficulty: String, category: String, amount: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            Log.d("QuizViewModel", "Starting to load questions with difficulty: $difficulty, category: $category, amount: $amount")
            try {
                // Map category name to OpenTDB ID
                val categoryId = if (category.equals("Anime", ignoreCase = true)) 31 else 11
                
                // Get 'amount' questions in ONE call using the passed parameter
                val movieUrl =
                    "https://opentdb.com/api.php?amount=$amount&category=$categoryId&difficulty=$difficulty&type=multiple"

                Log.d("QuizViewModel", "Fetching $amount questions for category $categoryId...")
                val movieJson = fetchJson(movieUrl)
                Log.d("QuizViewModel", "Movie JSON response received")

                val movieQuestions = parseTrivia(movieJson)
                Log.d("QuizViewModel", "Parsed ${movieQuestions.size} questions")

                val finalList = movieQuestions.shuffled()

                withContext(Dispatchers.Main) {
                    questions = finalList
                    currentIndex = 0
                    selectedAnswer = null
                    score = 0
                    totalTimeSpent = 0
                    Log.d("QuizViewModel", "Questions loaded successfully: ${finalList.size} total")
                }

            } catch (e: Exception) {
                Log.e("QuizViewModel", "Error loading questions: ${e.message}", e)
                e.printStackTrace()
            }
        }
    }



    // 🌍 HTTP GET
    private fun fetchJson(urlString: String): String {
        if (tn.esprit.MOVIQ.utils.DemoMode.enabled) return tn.esprit.MOVIQ.utils.DemoMode.fetch(urlString)
        var connection: HttpURLConnection? = null
        try {
            val url = URL(urlString)
            connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 15000 // 15 seconds
            connection.readTimeout = 15000

            val responseCode = connection.responseCode
            Log.d("QuizViewModel", "Response code for $urlString: $responseCode")

            if (responseCode == HttpURLConnection.HTTP_OK) {
                return connection.inputStream.bufferedReader().use { it.readText() }
            } else {
                val errorStream = connection.errorStream?.bufferedReader()?.use { it.readText() }
                throw Exception("HTTP Error $responseCode: $errorStream")
            }

        } catch (e: Exception) {
            Log.e("QuizViewModel", "fetchJson error for $urlString: ${e.message}", e)
            throw e
        } finally {
            connection?.disconnect()
        }
    }


    // 🧠 Parse Trivia API → QuizQuestion list
    private fun parseTrivia(json: String): List<QuizQuestion> {
        val resultList = mutableListOf<QuizQuestion>()
        try {
            val obj = JSONObject(json)

            if (!obj.has("results")) {
                Log.w("QuizViewModel", "No 'results' key in JSON response")
                return emptyList()
            }

            val results = obj.getJSONArray("results")
            Log.d("QuizViewModel", "Parsing ${results.length()} questions")

            for (i in 0 until results.length()) {
                val q = results.getJSONObject(i)

                val question = HtmlCompat.fromHtml(
                    q.getString("question"),
                    HtmlCompat.FROM_HTML_MODE_LEGACY
                ).toString()

                val correct = HtmlCompat.fromHtml(
                    q.getString("correct_answer"),
                    HtmlCompat.FROM_HTML_MODE_LEGACY
                ).toString()

                val incorrectArr = q.getJSONArray("incorrect_answers")
                val incorrect = mutableListOf<String>()

                for (j in 0 until incorrectArr.length()) {
                    incorrect.add(
                        HtmlCompat.fromHtml(
                            incorrectArr.getString(j),
                            HtmlCompat.FROM_HTML_MODE_LEGACY
                        ).toString()
                    )
                }

                resultList.add(
                    QuizQuestion(
                        question = question,
                        correctAnswer = correct,
                        incorrectAnswers = incorrect,
                        answers = (incorrect + correct).shuffled()
                    )
                )
            }
        } catch (e: Exception) {
            Log.e("QuizViewModel", "Error parsing trivia JSON: ${e.message}", e)
        }

        return resultList
    }


    // 👉 User selects an answer
    fun selectAnswer(answer: String) {
        selectedAnswer = answer
    }


    // 👉 Validate answer + go to next (EVERY CORRECT = +300 pts)
    fun submitAnswerAndGoNext(): Boolean {

        currentQuestion?.let { question ->
            if (selectedAnswer == question.correctAnswer) {
                score += 300
            }
        }

        selectedAnswer = null
        currentIndex++

        return currentIndex >= totalQuestions
    }
}