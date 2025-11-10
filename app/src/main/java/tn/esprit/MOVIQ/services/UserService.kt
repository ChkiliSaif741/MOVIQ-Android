package tn.esprit.MOVIQ.services

import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.headers
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import tn.esprit.MOVIQ.Models.UpdateUserData
import tn.esprit.MOVIQ.Models.UserProfile
import tn.esprit.MOVIQ.utils.KtorConfig
import java.io.File

class UserService {
    private val client = KtorConfig.client
    private val baseUrl = KtorConfig.BASE_URL + "/user"

    suspend fun getUserProfile(accessToken: String): UserProfile? {
        val response = client.get("$baseUrl/me") {
            headers {
                append(HttpHeaders.Authorization, "Bearer $accessToken")
            }
        }

        val errorBody = try {
            response.body<UserProfile>()
        } catch (e: Exception) {
            null
        }

        return errorBody
    }

    suspend fun updateUserProfile(accessToken: String, updateData: UpdateUserData): UserProfile {
        return client.patch("$baseUrl/me") {
            headers {
                append(HttpHeaders.Authorization, "Bearer $accessToken")
            }
            contentType(ContentType.Application.Json)
            setBody(updateData)
        }.body()
    }

    suspend fun uploadAvatar(accessToken: String, imageFile: File): Map<String, String> {
        return client.post("$baseUrl/avatar") {
            headers {
                append(HttpHeaders.Authorization, "Bearer $accessToken")
            }
            setBody(
                MultiPartFormDataContent(
                formData {
                    append("file", imageFile.readBytes(), Headers.build {
                        append(HttpHeaders.ContentType, "image/jpeg")
                        append(HttpHeaders.ContentDisposition, "filename=\"avatar.jpg\"")
                    })
                }
            ))
        }.body()
    }
}
