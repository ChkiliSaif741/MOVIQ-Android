package tn.esprit.planora.services


import io.ktor.client.call.body
import io.ktor.client.request.accept
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.contentType
import tn.esprit.planora.Models.LoginResponse
import tn.esprit.planora.Models.LogoutResponse
import tn.esprit.planora.Models.OtpSend
import tn.esprit.planora.Models.OtpVerify
import tn.esprit.planora.Models.Reset
import tn.esprit.planora.Models.ResetPassword
import tn.esprit.planora.Models.UserLogin
import tn.esprit.planora.Models.UserSignUp
import tn.esprit.planora.utils.KtorConfig

class AuthService {
    private val client = KtorConfig.client
    private val baseUrl = KtorConfig.BASE_URL + "/auth"

    suspend fun login(user: UserLogin): LoginResponse {
        try {
            val response = client.post("$baseUrl/login") {
                contentType(ContentType.Application.Json)
                accept(ContentType.Application.Json)
                setBody(user)
            }
            
            // Check if response is successful
            if (response.status.value !in 200..299) {
                throw Exception("Login failed with status: ${response.status.value}")
            }
            
            return response.body()
        } catch (e: Exception) {
            throw Exception("Login failed: ${e.message}")
        }
    }

    suspend fun signUp(user: UserSignUp) {
        return client.post("$baseUrl/signup") {
            contentType(ContentType.Application.Json)
            accept(ContentType.Application.Json)
            setBody(user)
        }.body()
    }

    suspend fun sendOtp(sendOtp: OtpSend) {
        return client.post("$baseUrl/send-otp") {
            contentType(ContentType.Application.Json)
            accept(ContentType.Application.Json)
            setBody(sendOtp)
        }.body()
    }

    suspend fun verifyOtp(verify: OtpVerify): Reset {
        return client.post("$baseUrl/verify-otp") {
            contentType(ContentType.Application.Json)
            accept(ContentType.Application.Json)
            setBody(verify)
        }.body()
    }

    suspend fun resetPassword(resetPassword: ResetPassword): HttpResponse {
        return client.put("$baseUrl/reset-password") {
            contentType(ContentType.Application.Json)
            accept(ContentType.Application.Json)
            setBody(resetPassword)
        }.body()
    }

    suspend fun logout(): LogoutResponse {
        return client.post("$baseUrl/logout").body()
    }

}