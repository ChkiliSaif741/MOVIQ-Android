package tn.esprit.MOVIQ.services

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import tn.esprit.MOVIQ.Models.*
import tn.esprit.MOVIQ.utils.KtorConfig
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.get
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class WhatIfService(private val httpClient: HttpClient) {

    private val apiBaseURL = KtorConfig.BASE_URL

    // Generate a new What-If scenario
    suspend fun generate(showName: String, whatIfPrompt: String): WhatIfResponse? = withContext(Dispatchers.IO) {
        try {
            val request = WhatIfRequest(
                showName = showName,
                whatIfPrompt = whatIfPrompt
            )

            val response = httpClient.post("$apiBaseURL/whatif/generate") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }

            response.body<WhatIfResponse>()
        } catch (e: Exception) {
            android.util.Log.e("WhatIfService", "❌ Error generating What-If: ${e.message}")
            e.printStackTrace()
            null
        }
    }

    // Continue the story with a chosen option
    suspend fun continueStory(whatIfId: String, chosenId: String?): WhatIfResponse? = withContext(Dispatchers.IO) {
        try {
            val request = WhatIfContinueRequest(
                whatIfId = whatIfId,
                chosenId = chosenId
            )

            val response = httpClient.post("$apiBaseURL/whatif/continue") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }

            response.body<WhatIfResponse>()
        } catch (e: Exception) {
            android.util.Log.e("WhatIfService", "❌ Error continuing What-If: ${e.message}")
            e.printStackTrace()
            null
        }
    }

    // Get saved stories
    suspend fun getSavedStories(): List<SavedScenario> = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.get("$apiBaseURL/whatif/stories") {
                contentType(ContentType.Application.Json)
            }
            response.body<List<SavedScenario>>()
        } catch (e: Exception) {
            android.util.Log.e("WhatIfService", "❌ Error fetching saved stories: ${e.message}")
            e.printStackTrace()
            emptyList()
        }
    }

    companion object {
        private var instance: WhatIfService? = null

        fun getInstance(): WhatIfService {
            return instance ?: WhatIfService(KtorConfig.client).also { instance = it }
        }
    }
}
