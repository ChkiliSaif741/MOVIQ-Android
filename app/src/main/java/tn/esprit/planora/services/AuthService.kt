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
        return client.post("$baseUrl/login") {
            contentType(ContentType.Application.Json)
            accept(ContentType.Application.Json)
            setBody(user)
        }.body()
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
    /*reset Password
    * /auth/send-otp

User enters email (or phone)

Server sends OTP

/auth/verify-otp

User enters OTP

Server verifies it → returns resetToken

/auth/reset-password

User sends resetToken + newPassword

Password is updated
    *
    *
    * */

}