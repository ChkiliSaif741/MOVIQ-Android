package tn.esprit.MOVIQ.ModelViews.games

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class SoloQuizSummaryViewModel : ViewModel() {

    // Change this to your real backend base URL
    private val baseUrl = "http://localhost:3000" // emulator -> localhost

    fun submitScore(
        userId: String,
        difficulty: String,
        score: Int,
        correctCount: Int,
        totalQuestions: Int,
        timeSpentSeconds: Int
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val url = URL("$baseUrl/scores")  // <-- update path if needed
                val connection = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json")
                }

                val bodyJson = JSONObject().apply {
                    put("userId", userId)
                    put("difficulty", difficulty)
                    put("score", score)
                    put("correctCount", correctCount)
                    put("totalQuestions", totalQuestions)
                    put("timeSpent", timeSpentSeconds)
                }.toString()

                connection.outputStream.use { os ->
                    os.write(bodyJson.toByteArray())
                }

                // Read response (or ignore)
                connection.inputStream.bufferedReader().use { it.readText() }
                connection.disconnect()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
