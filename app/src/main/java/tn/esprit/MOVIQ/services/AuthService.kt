package tn.esprit.MOVIQ.services


import io.ktor.client.call.body
import io.ktor.client.request.accept
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.contentType
import tn.esprit.MOVIQ.Models.LoginResponse
import tn.esprit.MOVIQ.Models.LogoutResponse
import tn.esprit.MOVIQ.Models.OtpSend
import tn.esprit.MOVIQ.Models.OtpVerify
import tn.esprit.MOVIQ.Models.RefreshTokenRequest
import tn.esprit.MOVIQ.Models.Reset
import tn.esprit.MOVIQ.Models.ResetPassword
import tn.esprit.MOVIQ.Models.UserLogin
import tn.esprit.MOVIQ.Models.UserSignUp
import tn.esprit.MOVIQ.utils.KtorConfig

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
        val response: HttpResponse = client.post("$baseUrl/signup") {
            contentType(ContentType.Application.Json)
            accept(ContentType.Application.Json)
            setBody(user)
        }
        
        println("🔍 SignUp Response Status: ${response.status.value}")
        println("🔍 SignUp Response Body: ${response.body<String>()}")
        
        // Check if response is successful
        if (response.status.value !in 200..299) {
            val errorBody = try {
                response.body<Map<String, Any>>()
            } catch (e: Exception) {
                println("❌ Error parsing error body: ${e.message}")
                mapOf("message" to "Sign up failed")
            }
            
            val errorMessage = errorBody["message"]?.toString() ?: "Sign up failed"
            println("❌ Throwing exception: $errorMessage")
            throw Exception(errorMessage)
        }
        
        println("✅ SignUp successful")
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

    suspend fun completeSetup(): Map<String, Any> {
        return client.post("$baseUrl/complete-setup").body()
    }

    // Token Refresh
    suspend fun performTokenRefresh(tokenManager: tn.esprit.MOVIQ.utils.TokenManager): Boolean {
        try {
            val refreshToken = tokenManager.getRefreshToken() ?: return false
            println("🔄 Attempting to refresh token with backend...")
            
            // Using Data Class to ensure proper JSON serialization
            val response = client.post("$baseUrl/refresh") {
                contentType(ContentType.Application.Json)
                accept(ContentType.Application.Json)
                setBody(RefreshTokenRequest(refreshToken))
            }

            if (response.status.value in 200..299) {
                // Parse new tokens
                val newTokens = response.body<LoginResponse>() // Assuming LoginResponse contains access/refresh tokens
                if (newTokens.accessToken != null && newTokens.refreshToken != null) {
                    tokenManager.saveTokens(newTokens.accessToken, newTokens.refreshToken)
                    println("✅ Token refresh successful!")
                    return true
                }
            } else {
                println("❌ Token refresh failed with status: ${response.status.value}")
            }
        } catch (e: Exception) {
            println("❌ Token refresh exception: ${e.message}")
        }
        return false
    }

    // Google OAuth - returns the authorization URL
    fun getGoogleAuthUrl(): String {
        return "$baseUrl/google"
    }

    // Handle Google OAuth callback - Exchange code for tokens
    suspend fun exchangeGoogleCode(code: String): LoginResponse {
        try {
            val response = client.post("$baseUrl/google/exchange-code?code=$code") {
                contentType(ContentType.Application.Json)
                accept(ContentType.Application.Json)
            }
            
            if (response.status.value !in 200..299) {
                throw Exception("Google authentication failed with status: ${response.status.value}")
            }
            
            return response.body()
        } catch (e: Exception) {
            throw Exception("Google authentication failed: ${e.message}")
        }
    }
}