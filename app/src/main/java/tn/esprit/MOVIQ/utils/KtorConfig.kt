package tn.esprit.MOVIQ.utils

import android.content.Context
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.auth.*
import io.ktor.client.plugins.auth.providers.*
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.gson.*
import kotlinx.coroutines.runBlocking
import tn.esprit.MOVIQ.Models.TokenResponse
import tn.esprit.MOVIQ.Models.SwipeAction
import tn.esprit.MOVIQ.Models.EventStatus
import tn.esprit.MOVIQ.Models.EventType
import com.google.gson.GsonBuilder
import com.google.gson.TypeAdapter
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonWriter
import io.ktor.client.plugins.HttpResponseValidator

object KtorConfig {
    const val BASE_URL = "https://moviq-api.fly.dev"
    var tokenManager: TokenManager? = null

    fun initialize(context: Context) {
        tokenManager = TokenManager(context)
    }

    val client = HttpClient(if (DemoMode.enabled) DemoMode.engine() else CIO.create()) {
        install(ContentNegotiation) {
            gson {
                serializeNulls()
                setObjectToNumberStrategy(com.google.gson.ToNumberPolicy.LONG_OR_DOUBLE)
                // TypeAdapter personnalisé pour SwipeAction pour utiliser la valeur au lieu du nom
                registerTypeAdapter(SwipeAction::class.java, object : TypeAdapter<SwipeAction>() {
                    override fun write(out: JsonWriter, value: SwipeAction?) {
                        if (value == null) {
                            out.nullValue()
                        } else {
                            out.value(value.value) // Utiliser la valeur (minuscule) au lieu du nom
                        }
                    }
                    
                    override fun read(`in`: JsonReader): SwipeAction? {
                        val value = `in`.nextString()
                        return SwipeAction.values().find { it.value == value }
                    }
                })
                
                // TypeAdapter pour EventStatus - mapper les valeurs françaises
                registerTypeAdapter(EventStatus::class.java, object : TypeAdapter<EventStatus>() {
                    override fun write(out: JsonWriter, value: EventStatus?) {
                        if (value == null) {
                            out.nullValue()
                        } else {
                            val frenchValue = when (value) {
                                EventStatus.UPCOMING -> "À venir"
                                EventStatus.ONGOING -> "En cours"
                                EventStatus.FINISHED -> "Terminé"
                            }
                            out.value(frenchValue)
                        }
                    }
                    
                    override fun read(`in`: JsonReader): EventStatus? {
                        val value = `in`.nextString()
                        return when (value) {
                            "À venir" -> EventStatus.UPCOMING
                            "En cours" -> EventStatus.ONGOING
                            "Terminé" -> EventStatus.FINISHED
                            else -> null
                        }
                    }
                })
                
                // TypeAdapter pour EventType - mapper les valeurs françaises
                registerTypeAdapter(EventType::class.java, object : TypeAdapter<EventType>() {
                    override fun write(out: JsonWriter, value: EventType?) {
                        if (value == null) {
                            out.nullValue()
                        } else {
                            val frenchValue = when (value) {
                                EventType.OSCARS -> "Oscars"
                                EventType.GOLDEN_GLOBES -> "Golden Globes"
                                EventType.CESAR -> "César"
                                EventType.CANNES -> "Festival de Cannes"
                                EventType.VENICE -> "Mostra de Venise"
                                EventType.BERLIN -> "Berlinale"
                            }
                            out.value(frenchValue)
                        }
                    }
                    
                    override fun read(`in`: JsonReader): EventType? {
                        val value = `in`.nextString()
                        return when (value) {
                            "Oscars" -> EventType.OSCARS
                            "Golden Globes" -> EventType.GOLDEN_GLOBES
                            "César" -> EventType.CESAR
                            "Festival de Cannes" -> EventType.CANNES
                            "Mostra de Venise" -> EventType.VENICE
                            "Berlinale" -> EventType.BERLIN
                            else -> null
                        }
                    }
                })
            }
        }

        install(Auth) {
            bearer {
                // Load tokens from TokenManager
                loadTokens {
                    val accessToken = runBlocking { tokenManager?.getAccessToken() }
                    val refreshToken = runBlocking { tokenManager?.getRefreshToken() }
                    
                    println("🔑 KtorConfig loadTokens called:")
                    println("   Access Token: ${accessToken?.take(30) ?: "NULL"}")
                    println("   Refresh Token: ${refreshToken?.take(30) ?: "NULL"}")
                    
                    if (accessToken != null && refreshToken != null) {
                        BearerTokens(accessToken, refreshToken)
                    } else {
                        null
                    }
                }

                // Refresh tokens when needed
                refreshTokens {
                    try {
                        // Get the current refresh token
                        val currentRefreshToken = runBlocking { tokenManager?.getRefreshToken() }
                        
                        if (currentRefreshToken == null) {
                            null
                        } else {
                            // Call your refresh token endpoint
                            val response: HttpResponse = client.post("$BASE_URL/auth/refresh") {
                                headers {
                                    append(HttpHeaders.Authorization, "Bearer $currentRefreshToken")
                                }
                            }

                            // Parse the response and get new tokens
                            if (response.status.value in 200..299) {
                                val tokenResponse: TokenResponse = response.body()
                                
                                // Save new tokens
                                runBlocking {
                                    tokenManager?.saveTokens(
                                        tokenResponse.accessToken,
                                        tokenResponse.refreshToken,
                                        null  // expiresIn not provided by backend
                                    )
                                }

                                // Return new tokens
                                BearerTokens(
                                    accessToken = tokenResponse.accessToken,
                                    refreshToken = tokenResponse.refreshToken
                                )
                            } else {
                                // If refresh fails, clear tokens and return null
                                runBlocking { tokenManager?.clearTokens() }
                                null
                            }
                        }
                    } catch (e: Exception) {
                        // Handle refresh token error
                        println("Token refresh failed: ${e.message}")
                        runBlocking { tokenManager?.clearTokens() }
                        null
                    }
                }

                // Only send auth headers for protected routes
                sendWithoutRequest { request -> 
                    // Don't send auth headers for auth routes (login, signup, etc)
                    !request.url.pathSegments.contains("auth") ||
                    request.url.encodedPath.endsWith("refresh")
                }
            }
        }

        install(HttpTimeout) {
            connectTimeoutMillis = 30_000
            requestTimeoutMillis = 90_000
            socketTimeoutMillis = 90_000
        }

        HttpResponseValidator {
            validateResponse { response ->
                val statusCode = response.status.value
                if (statusCode >= 500) {
                    println("❌ Global Validator: Server Error $statusCode detected")
                    GlobalUiState.setServerError(true)
                } else if (statusCode >= 400) {
                    // Show styled snackbar for client errors (but don't block app)
                    GlobalUiState.showTransientError("Request failed ($statusCode). Please check your input.")
                }
            }

            handleResponseExceptionWithRequest { cause, _ ->
                println("❌ Global Validator: Exception detected: ${cause.message}")
                val msg = cause.message ?: ""
                if (msg.contains("ConnectException") || msg.contains("SocketTimeout") || msg.contains("refused") || msg.contains("UnknownHost")) {
                     GlobalUiState.setServerError(true)
                } else {
                     // Other network/parsing errors
                     GlobalUiState.showTransientError("Error: ${msg.take(50)}...")
                }
            }
        }

        defaultRequest {
            // Set default headers for all requests
            header(HttpHeaders.ContentType, ContentType.Application.Json)
            header(HttpHeaders.Accept, ContentType.Application.Json)
            
            // Add base URL to all requests
            url {
                protocol = URLProtocol.HTTPS
                host = "moviq-api.fly.dev"
                port = 443
            }
        }
    }
}