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
import org.json.JSONArray
import tn.esprit.MOVIQ.BuildConfig

/**
 * Portfolio demo mode (build with -Pdemo=true). Replaces the network layer with a mock engine that answers
 * from JSON files bundled in assets/demo, and signs the user in automatically. The app code is unchanged.
 *
 * assets/demo/routes.json is an ordered list of {"m": method|"*", "p": path regex, "f": file}.
 * "f" may reference capture groups ($1) and falls back to the same name with "default" in place of the group.
 * "f" may also be an array of files, served in rotation (one per call), or "@validate" which answers
 * quiz-validation calls by comparing userAnswer with correctAnswer from the request body.
 */
object DemoMode {
    val enabled: Boolean get() = BuildConfig.DEMO_MODE

    private var appContext: Context? = null
    private var routes: JSONArray = JSONArray()
    private val counters = HashMap<Int, Int>()

    fun init(context: Context) {
        if (!enabled) return
        appContext = context.applicationContext
        routes = JSONArray(readAsset("demo/routes.json") ?: "[]")
        context.getSharedPreferences("MoviqPrefs", Context.MODE_PRIVATE).edit()
            .putBoolean("hasSeenIntroOnboarding", true)
            .putBoolean("rememberMe", true)
            .apply()
        runBlocking { KtorConfig.tokenManager?.saveTokens("demo-access-token", "demo-refresh-token", 86400L) }
    }

    fun engine(): HttpClientEngine = MockEngine { request ->
        val body = resolve(request)
        android.util.Log.i("MOVIQ_DEMO", "${request.method.value} ${request.url.encodedPath}?${request.url.encodedQuery} -> " + if (body == null) "UNMATCHED" else "${body.length}b")
        respond(
            content = body ?: "{}",
            status = HttpStatusCode.OK,
            headers = headersOf(HttpHeaders.ContentType, "application/json")
        )
    }

    private fun resolve(request: HttpRequestData): String? {
        val method = request.method.value
        val path = request.url.encodedPath
        for (i in 0 until routes.length()) {
            val r = routes.getJSONObject(i)
            val m = r.optString("m", "*")
            if (m != "*" && m != method) continue
            val match = Regex(r.getString("p")).find(path) ?: continue

            val rotation = r.optJSONArray("f")
            if (rotation != null && rotation.length() > 0) {
                val n = counters.getOrElse(i) { 0 }
                counters[i] = n + 1
                return readAsset("demo/" + rotation.getString(n % rotation.length()))
            }

            var file = r.getString("f")
            if (file == "@validate") return validate(bodyText(request))
            match.groupValues.drop(1).forEachIndexed { idx, g -> file = file.replace("$" + (idx + 1), g) }
            readAsset("demo/$file")?.let { return it }
            // unknown id: use the "default" variant of the file
            val fallback = file.replace(Regex("[^/]+(?=\\.json$)"), "default")
            return readAsset("demo/$fallback")
        }
        return null
    }

    private fun bodyText(request: HttpRequestData): String = try {
        when (val b = request.body) {
            is TextContent -> b.text
            is ByteArrayContent -> b.bytes().decodeToString()
            else -> ""
        }
    } catch (e: Exception) {
        ""
    }

    private fun validate(body: String): String = try {
        val j = org.json.JSONObject(body)
        val user = j.optString("userAnswer").lowercase().filter { it.isLetterOrDigit() }
        val correct = j.optString("correctAnswer")
        val key = correct.lowercase().filter { it.isLetterOrDigit() }
        val ok = user.isNotEmpty() && (user == key || key.contains(user) && user.length >= key.length - 2)
        "{\"correct\":$ok,\"similarity\":${if (ok) 1.0 else 0.2},\"correctAnswer\":${org.json.JSONObject.quote(correct)}}"
    } catch (e: Exception) {
        "{\"correct\":false,\"similarity\":0.0,\"correctAnswer\":\"\"}"
    }

    private fun readAsset(name: String): String? = try {
        appContext?.assets?.open(name)?.bufferedReader()?.use { it.readText() }
    } catch (e: Exception) {
        null
    }
}
