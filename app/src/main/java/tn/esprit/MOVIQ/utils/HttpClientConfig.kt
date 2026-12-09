package tn.esprit.MOVIQ.utils

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.gson.gson

object HttpClientConfig {
    fun createHttpClient(): HttpClient {
        return HttpClient(DemoBackend.engine()) {
            install(ContentNegotiation) {
                gson {
                    setPrettyPrinting()
                    serializeNulls()
                }
            }
        }
    }
}
