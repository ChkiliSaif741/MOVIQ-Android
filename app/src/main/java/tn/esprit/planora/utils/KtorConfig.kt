package tn.esprit.planora.utils

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.gson.gson


object KtorConfig {
    const val BASE_URL = "http://192.168.1.151:3000"

    val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            gson()
        }
    }
}