package tn.esprit.MOVIQ.utils

import android.content.Context
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.ByteArrayContent
import io.ktor.http.content.TextContent
import io.ktor.http.headersOf
import kotlinx.coroutines.runBlocking
import tn.esprit.MOVIQ.BuildConfig
import tn.esprit.MOVIQ.demo.FakeBackend

/**
 * Portfolio demo mode (build with -Pdemo=true). Every HTTP call the app makes is answered by [FakeBackend], an
 * in-app copy of the API with an in-memory database seeded from assets/demo/seed.json, and the user is signed in
 * automatically. The screens, view models and services are the real ones; a normal build is unaffected.
 */
object DemoMode {
    val enabled: Boolean get() = BuildConfig.DEMO_MODE

    @Volatile
    private var backend: FakeBackend? = null

    fun init(context: Context) {
        if (!enabled) return
        val seed = context.applicationContext.assets.open("demo/seed.json").bufferedReader().use { it.readText() }
        backend = FakeBackend(seed)
        context.getSharedPreferences("MoviqPrefs", Context.MODE_PRIVATE).edit()
            .putBoolean("hasSeenIntroOnboarding", true)
            .putBoolean("rememberMe", true)
            .apply()
        runBlocking { KtorConfig.tokenManager?.saveTokens("demo-access-token", "demo-refresh-token", 86400L) }
    }

    fun engine(): HttpClientEngine = MockEngine { request ->
        val res = serve(request.method.value, request.url.encodedPath, request.url.parameters.names().associateWith { request.url.parameters[it] ?: "" }, bodyText(request))
        respond(
            content = res.body,
            status = HttpStatusCode.fromValue(res.status),
            headers = headersOf(HttpHeaders.ContentType, res.contentType)
        )
    }

    /** For the few places that call a URL directly (trivia API, What-If narration text). */
    fun fetch(url: String): String {
        val u = java.net.URI(url)
        val query = (u.rawQuery ?: "").split("&").filter { it.contains("=") }
            .associate { java.net.URLDecoder.decode(it.substringBefore("="), "UTF-8") to java.net.URLDecoder.decode(it.substringAfter("="), "UTF-8") }
        val res = serve("GET", u.rawPath ?: "/", query, "")
        if (res.status >= 400) throw java.io.IOException("HTTP ${res.status}")
        return res.body
    }

    /** Live AI-character replies (a Socket.IO stream in the real app). */
    @Synchronized
    fun characterReply(characterId: String, message: String): String = backendOrThrow().characterReply(characterId, message)

    @Synchronized
    private fun serve(method: String, path: String, query: Map<String, String>, body: String): FakeBackend.Res {
        val res = backendOrThrow().handle(method, path, query, body)
        val shown = query.filterKeys { it != "api_key" }
        android.util.Log.i("MOVIQ_DEMO", "$method $path ${if (shown.isEmpty()) "" else shown.toString()} -> ${res.status} (${res.body.length}b)")
        return res
    }

    private fun backendOrThrow(): FakeBackend = backend ?: throw IllegalStateException("DemoMode.init was not called")

    private fun bodyText(request: HttpRequestData): String = try {
        when (val b = request.body) {
            is TextContent -> b.text
            is ByteArrayContent -> b.bytes().decodeToString()
            else -> ""
        }
    } catch (e: Exception) {
        ""
    }
}
