package tn.esprit.planora.repositories


import io.ktor.client.call.body
import io.ktor.client.request.accept
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import tn.esprit.planora.entities.LoginResponse
import tn.esprit.planora.entities.UserLogin
import tn.esprit.planora.entities.UserSignUp
import tn.esprit.planora.utils.KtorConfig

class UserRepository {
    private val client = KtorConfig.client
    private val baseUrl = KtorConfig.BASE_URL

    suspend fun login(user: UserLogin): LoginResponse {
        return client.post("$baseUrl/auth/login") {
            contentType(ContentType.Application.Json)
            accept(ContentType.Application.Json)
            setBody(user)
        }.body()
    }

    suspend fun signUp(user: UserSignUp) {
        return client.post("$baseUrl/auth/signup") {
            contentType(ContentType.Application.Json)
            accept(ContentType.Application.Json)
            setBody(user)
        }.body()
    }
}