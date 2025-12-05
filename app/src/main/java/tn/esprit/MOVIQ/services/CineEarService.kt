package tn.esprit.MOVIQ.services

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import tn.esprit.MOVIQ.Models.AudioAnalysisResult
import tn.esprit.MOVIQ.utils.KtorConfig
import java.io.File

class CineEarService(private val httpClient: HttpClient) {
    
    private val apiBaseURL = KtorConfig.BASE_URL
    
    suspend fun analyzeAudio(audioFile: File): AudioAnalysisResult? = withContext(Dispatchers.IO) {
        try {
            val response = httpClient.post("$apiBaseURL/api/cine-ear/analyze") {
                setBody(
                    MultiPartFormDataContent(
                        formData {
                            append("file", audioFile.readBytes(), Headers.build {
                                append(HttpHeaders.ContentType, "audio/m4a")
                                append(HttpHeaders.ContentDisposition, "filename=\"${audioFile.name}\"")
                            })
                        }
                    )
                )
            }
            
            response.body<AudioAnalysisResult>()
        } catch (e: Exception) {
            println("❌ Error analyzing audio: ${e.message}")
            e.printStackTrace()
            null
        }
    }
}
