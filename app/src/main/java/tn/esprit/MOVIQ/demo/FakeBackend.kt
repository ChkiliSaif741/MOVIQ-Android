package tn.esprit.MOVIQ.demo

import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonNull
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.net.URLDecoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * In-app stand-in for the MOVIQ NestJS API, used only by demo builds (-Pdemo=true).
 *
 * It starts from assets/demo/seed.json and keeps an in-memory database for the session, so the app behaves as if it
 * were talking to the real backend: searches filter, lists paginate, likes, comments, posts, watchlists, swipes,
 * scores, predictions and profile edits are stored and show up everywhere they should. Every launch starts from the
 * same seed, so the results are always the same. Plain Kotlin + Gson (no Android) so it can be unit tested on the JVM.
 */
class FakeBackend(seedJson: String, private val now: () -> Long = { System.currentTimeMillis() }) {

    class Res(val status: Int, val body: String, val contentType: String = "application/json")

    class Req(
        val method: String,
        val path: String,
        val query: Map<String, String>,
        val body: JsonObject,
        val bodyRaw: String,
        val groups: List<String>,
    ) {
        fun q(name: String): String? = query[name]?.takeIf { it.isNotBlank() }
        fun qi(name: String, def: Int): Int = q(name)?.toIntOrNull() ?: def
        fun b(name: String): String? = body.str(name)
        fun g(i: Int): String = groups.getOrElse(i) { "" }
    }

    private class Route(val method: String, val regex: Regex, val handler: (Req) -> Any?)

    private val gson = Gson()
    private val seed: JsonObject = JsonParser.parseString(seedJson).asJsonObject
    private val routes = mutableListOf<Route>()
    private var counter = 1000

    // ---------------------------------------------------------------- database
    private val movies: List<JsonObject> = seed.arr("movies").map { it.asJsonObject }
    private val movieById: Map<String, JsonObject> = movies.associateBy { it.str("id")!! }
    private val released get() = movies.filter { !it.bool("upcoming") }
    private val shows: List<JsonObject> = seed.arr("shows").map { it.asJsonObject }

    private val me: JsonObject = seed.obj("me").deepCopy()
    private val myId get() = me.str("_id")!!
    private val users: MutableMap<String, JsonObject> = seed.arr("users").map { it.asJsonObject }.associateBy { it.str("_id")!! }.toMutableMap()

    private val watchlists = mutableListOf<JsonObject>()
    private val reviews = mutableListOf<JsonObject>()
    private val quickHistory = mutableListOf<JsonObject>()
    private val visionHistory = mutableListOf<JsonObject>()
    private val validatedFaces = mutableListOf<JsonObject>()
    private val savedRumors = mutableListOf<JsonObject>()
    private val followedActors = mutableListOf<JsonObject>()

    private val posts = mutableListOf<JsonObject>()
    private val likedPosts = mutableSetOf<String>()
    private val comments = mutableMapOf<String, MutableList<JsonObject>>()
    private val likedComments = mutableSetOf<String>()
    private val replies = mutableMapOf<String, MutableList<JsonObject>>()
    private val likedReplies = mutableSetOf<String>()

    private val memes = mutableListOf<JsonObject>()
    private val likedMemes = mutableSetOf<String>()

    private val aiCharacters = mutableListOf<JsonObject>()
    private val aiChats = mutableMapOf<String, MutableList<JsonObject>>()

    private val predictions = mutableMapOf<String, MutableMap<String, JsonObject>>() // eventId -> categoryId -> prediction

    private val swipes = mutableListOf<Pair<String, String>>() // movieId, action
    private var lastRouletteId: String? = null

    private val scores = mutableListOf<JsonObject>()
    private var xp = 1240
    private var equippedBadge = "b2"
    private val ownedBadges = mutableSetOf("b1", "b2")
    private val unlockedAchievements = mutableSetOf("a1")
    private val ownedCards = mutableListOf<JsonObject>()

    private val whatIfs = mutableMapOf<String, JsonObject>()
    private val matches = mutableMapOf<String, JsonObject>()

    init {
        seedDatabase()
        registerRoutes()
    }

    // ---------------------------------------------------------------- entry point
    fun handle(method: String, rawPath: String, query: Map<String, String>, bodyRaw: String): Res {
        val path = rawPath.substringBefore('?').trimEnd('/').ifEmpty { "/" }
        val body = try {
            val e = if (bodyRaw.isBlank()) null else JsonParser.parseString(bodyRaw)
            if (e != null && e.isJsonObject) e.asJsonObject else JsonObject()
        } catch (e: Exception) {
            JsonObject()
        }
        for (r in routes) {
            if (r.method != "*" && r.method != method) continue
            val m = r.regex.matchEntire(path) ?: continue
            val req = Req(method, path, query, body, bodyRaw, m.groupValues.drop(1).map { dec(it) })
            return try {
                when (val out = r.handler(req)) {
                    null -> Res(404, """{"statusCode":404,"message":"Not found"}""")
                    is Res -> out
                    is String -> Res(200, out, "text/plain")
                    else -> Res(if (method == "POST") 201 else 200, gson.toJson(el(out)))
                }
            } catch (e: Exception) {
                Res(500, gson.toJson(o("statusCode" to 500, "message" to (e.message ?: "error"))))
            }
        }
        return Res(404, """{"statusCode":404,"message":"No demo route for $method $path"}""")
    }

    fun matches(method: String, rawPath: String): Boolean {
        val path = rawPath.substringBefore('?').trimEnd('/')
        return routes.any { (it.method == "*" || it.method == method) && it.regex.matchEntire(path) != null }
    }

    /** Reply for the live AI-character chat (Socket.IO in the real app). */
    fun characterReply(characterId: String, message: String): String {
        val c = aiCharacters.firstOrNull { it.str("_id") == characterId }
        val name = c?.str("name") ?: "Character"
        val media = c?.str("source_media") ?: "my story"
        val reply = personaReply(name, media, message)
        val chat = aiChats.getOrPut(characterId) { mutableListOf() }
        chat += o("_id" to nextId("msg"), "role" to "user", "content" to message, "createdAt" to iso())
        chat += o("_id" to nextId("msg"), "role" to "assistant", "content" to reply, "createdAt" to iso())
        return reply
    }

    // ---------------------------------------------------------------- seed
    private fun seedDatabase() {
        // watchlist
        val wl = o(
            "_id" to "wl1", "id" to "wl1", "userId" to myId, "name" to "Watch Later", "description" to "Movies I want to see next",
            "movies" to JsonArray(), "isDefault" to true, "createdAt" to "2026-09-01T10:00:00.000Z", "updatedAt" to "2026-10-12T10:00:00.000Z"
        )
        watchlists += wl
        listOf("693134", "329865", "496243", "546554").forEachIndexed { i, id -> addToWatchlist(wl, id, "2026-10-0${i + 2}T12:00:00.000Z") }
        val fav = o(
            "_id" to "wl2", "id" to "wl2", "userId" to myId, "name" to "All-time favorites", "description" to "The ones I rewatch",
            "movies" to JsonArray(), "isDefault" to false, "createdAt" to "2026-08-15T10:00:00.000Z", "updatedAt" to "2026-10-01T10:00:00.000Z"
        )
        watchlists += fav
        listOf("157336", "27205", "155").forEach { addToWatchlist(fav, it, "2026-08-20T12:00:00.000Z") }

        // followed actors
        listOf("Timothée Chalamet", "Zendaya", "Cillian Murphy").forEach { followedActors += actorDetails(it) }

        // quick suggestion history
        listOf("27205" to 94, "603" to 91, "496243" to 89, "129" to 87).forEachIndexed { i, (id, p) ->
            quickHistory += o("id" to "qh$i", "movie" to movie(id), "reason" to "Picked for a relaxed evening with a great story.", "matchPercentage" to p)
        }

        // community
        for (p in seed.arr("posts")) {
            val s = p.asJsonObject
            val m = movieById[s.str("movieId")]
            posts += o(
                "_id" to s.str("id"), "user" to (users[s.str("userId")] ?: me), "userId" to s.str("userId"),
                "tmdb_movie_id" to m?.int("tmdbId"), "movie_data" to m?.let { movieData(it) }, "content" to s.str("content"),
                "mood" to s.str("mood"), "tags" to s.arr("tags"), "likes_count" to s.int("likes"), "comments_count" to 0,
                "media_url" to null, "media_type" to null, "createdAt" to s.str("createdAt"), "updatedAt" to s.str("createdAt"),
                "isLikedByCurrentUser" to false
            )
        }
        likedPosts += "p1"
        val sc = seed.obj("comments")
        for ((postId, list) in sc.entrySet()) {
            list.asJsonArray.forEachIndexed { i, c ->
                val cj = c.asJsonObject
                addComment(postId, cj.str("userId")!!, cj.str("content")!!, "2026-10-1${4 - (i % 4)}T20:0$i:00.000Z", 12 - i * 3)
            }
        }
        comments["p1"]?.firstOrNull()?.let { first ->
            addReply(first.str("_id")!!, "p1", "u4", "The organ in that scene is unreal.")
        }

        // memes
        for (mm in seed.arr("memes")) {
            val s = mm.asJsonObject
            val t = template(s.str("templateId")!!)
            val m = movieById[s.str("movieId")]!!
            memes += o(
                "_id" to s.str("id"), "userId" to s.str("userId"), "tmdbId" to m.int("tmdbId"), "tmdbType" to "movie", "title" to m.str("title"),
                "posterPath" to posterPath(m), "templateId" to s.str("templateId"), "templateName" to t?.str("name"),
                "captions" to s.obj("captions"), "memeUrl" to (t?.str("url") ?: ""), "creationMethod" to s.str("method"), "isPublic" to true,
                "likes" to s.int("likes"), "shares" to s.int("likes") / 6, "createdAt" to s.str("createdAt"), "updatedAt" to s.str("createdAt")
            )
        }

        // AI characters
        seed.arr("aiCharacters").forEach { aiCharacters += it.asJsonObject.deepCopy() }
        for ((cid, list) in seed.obj("aiChats").entrySet()) {
            aiChats[cid] = list.asJsonArray.mapIndexed { i, m ->
                val j = m.asJsonObject
                o("_id" to "seed-$cid-$i", "role" to j.str("role"), "content" to j.str("content"), "createdAt" to j.str("createdAt"))
            }.toMutableList()
        }

        // game history (makes the profile, leaderboard and stats look lived-in)
        listOf("emoji-movie" to 640, "solo-quiz" to 880, "visual-quiz" to 520, "emoji-movie" to 710, "unscramble-title" to 450, "replay-scene" to 380).forEachIndexed { i, (mode, s) ->
            scores += o("id" to "s$i", "userId" to myId, "username" to "Saif", "gameMode" to mode, "totalScore" to s, "createdAt" to "2026-10-0${i + 1}T18:00:00.000Z")
        }
        listOf("27205", "157336", "129", "862").forEachIndexed { i, id -> ownedCards += o("cardId" to "card-$id", "acquiredAt" to "2026-09-2${i}T10:00:00.000Z", "isNew" to (i == 3)) }

        // event predictions already made for the ongoing Golden Globes
        predictions["e2"] = mutableMapOf()
        val cat0 = categoriesFor("e2")[0]
        val nom = nominationsFor("e2", cat0.str("_id")!!)[0]
        predictions["e2"]!![cat0.str("_id")!!] = o(
            "categoryId" to cat0.str("_id"), "categoryName" to cat0.str("name"), "nominationId" to nom.str("_id"),
            "nomineeName" to nom.str("nomineeName"), "predictedAt" to "2026-10-05T10:00:00.000Z", "isCorrect" to null, "pointsEarned" to 0
        )
        listOf("693134" to "like", "603" to "like", "238" to "dislike", "335984" to "like", "808" to "dislike").forEach { swipes += it }
    }

    // ---------------------------------------------------------------- routes
    private fun get(p: String, h: (Req) -> Any?) { routes += Route("GET", Regex(p), h) }
    private fun post(p: String, h: (Req) -> Any?) { routes += Route("POST", Regex(p), h) }
    private fun put(p: String, h: (Req) -> Any?) { routes += Route("PUT", Regex(p), h) }
    private fun patch(p: String, h: (Req) -> Any?) { routes += Route("PATCH", Regex(p), h) }
    private fun delete(p: String, h: (Req) -> Any?) { routes += Route("DELETE", Regex(p), h) }

    private fun registerRoutes() {
        authRoutes()
        recommendationRoutes()
        rouletteRoutes()
        gameRoutes()
        communityRoutes()
        eventRoutes()
        aiRoutes()
        miscRoutes()
    }

    // ---------------------------------------------------------------- auth & user
    private fun authRoutes() {
        val tokens = { o("accessToken" to "demo-access-token", "refreshToken" to "demo-refresh-token", "userId" to myId, "email" to me.str("email"), "username" to me.str("username"), "hasCompletedSetup" to true, "message" to "Login successful") }
        post("/auth/login") { tokens() }
        post("/auth/refresh") { tokens() }
        post("/auth/google/exchange-code") { tokens() }
        post("/auth/signup") { o("message" to "Account created. Check your email for the verification code.") }
        post("/auth/send-otp") { o("message" to "A 6-digit code was sent to ${it.b("email") ?: "your email"}") }
        post("/auth/verify-otp") { o("resetToken" to "demo-reset-token", "message" to "Code verified") }
        put("/auth/reset-password") { o("message" to "Password updated") }
        post("/auth/logout") { o("statusCode" to 200, "message" to "Logged out") }
        post("/auth/complete-setup") { me.addProperty("hasCompletedSetup", true); o("message" to "Setup complete") }

        get("/(?:api/)?user/me") { me }
        patch("/user/me") { r ->
            for ((k, v) in r.body.entrySet()) if (k != "_id" && k != "email") me.add(k, v)
            users[myId] = me
            me
        }
        post("/user/avatar") {
            val url = "https://ui-avatars.com/api/?name=${me.str("username") ?: "S"}&background=a259ff&color=fff&size=256"
            me.addProperty("avatar", url)
            o("avatar" to url, "avatarUrl" to url, "message" to "Avatar updated")
        }
    }

    // ---------------------------------------------------------------- recommendations, details, search, watchlists
    private fun recommendationRoutes() {
        val base = "/api/recommendations"
        post(base) { r ->
            val list = recommend(r.b("mood"), r.body.intOrNull("availableTime"), r.body.strListOrNull("includeGenres"), r.body.strListOrNull("excludeGenres"))
                .take(r.body.intOrNull("limit") ?: 5)
            o("movies" to list, "reason" to moodReason(r.b("mood")), "matchScore" to 0.92)
        }
        post("$base/quick") { r ->
            val m = recommend(r.b("mood"), r.body.intOrNull("availableTime"), null, null).firstOrNull() ?: movie("157336")
            val pct = 90 + (abs(m.str("id").hashCode()) % 9)
            val s = o("id" to nextId("qs"), "movie" to m, "reason" to quickReason(m, r.b("mood"), r.body.intOrNull("availableTime")), "matchPercentage" to pct)
            quickHistory.add(0, s)
            s
        }
        get("$base/quick/history") { r -> quickHistory.take(r.qi("limit", 10)) }
        get("$base/users/me/taste-profile") {
            o(
                "_id" to "tp1", "id" to "tp1", "userId" to myId, "preferredGenres" to topGenres(3).map { it.first },
                "preferredActors" to topActors(3), "preferredAmbiance" to listOf("Mind-bending", "Atmospheric", "Epic"),
                "dominantEmotion" to listOf("Curious", "Thrilled"),
                "watchingPreferences" to o("preferredDuration" to 140, "preferredTimeOfDay" to "evening", "preferredDayOfWeek" to "Saturday"),
                "createdAt" to "2026-06-10T10:00:00.000Z", "updatedAt" to iso()
            )
        }
        get("$base/users/me/statistics") { statistics() }
        get("$base/users/me/top-genres") { r -> linkedMapOf(*topGenres(r.qi("limit", 5)).toTypedArray()) }
        get("$base/users/me/mood-distribution") {
            val m = linkedMapOf("Curious" to 14, "Thrilled" to 9, "Relaxed" to 6, "Inspired" to 5, "Nostalgic" to 3)
            for (rv in reviews) { val e = rv.str("emotion") ?: continue; m[e] = (m[e] ?: 0) + 1 }
            m
        }
        get("$base/personalized/advanced") { r ->
            val taste = tasteGenres()
            released.sortedWith(compareByDescending<JsonObject> { score(it, taste) }.thenByDescending { it.dbl("rating") })
                .take(r.qi("limit", 20)).map { withReason(it, "Because you love ${sharedGenre(it, taste)}", 99 - (released.indexOf(it) % 12)) }
        }
        get("$base/movies/trending") { r ->
            val order = listOf("693134", "872585", "346698", "414906", "361743", "634649", "545611", "438631", "475557", "324857")
            val week = order.mapNotNull { movieById[it] }
            val list = if (r.q("timeframe") == "day") week.reversed() else week
            list.take(r.qi("limit", 10)).map { strip(it) }
        }
        get("$base/movies/upcoming") { r ->
            (movies.filter { it.bool("upcoming") } + listOf("693134", "414906", "634649", "361743").mapNotNull { movieById[it] })
                .take(r.qi("limit", 20)).map { strip(it) }
        }
        get("$base/movies/by-actor") { r ->
            val name = r.q("actorName")?.lowercase() ?: ""
            released.filter { m -> m.strList("actors").any { it.lowercase().contains(name) } }.take(r.qi("limit", 20)).map { strip(it) }
        }
        get("$base/movies/by-country") { r ->
            val c = (r.q("country") ?: "").lowercase()
            val list = released.filter { m -> countryMatches(m, c) }
            (list.ifEmpty { released.sortedByDescending { it.dbl("rating") } }).take(r.qi("limit", 20)).map { strip(it) }
        }
        get("$base/similar/([^/]+)") { r ->
            val src = movieById[r.g(0)] ?: return@get emptyList<JsonObject>()
            val g = src.strList("genre").toSet()
            released.filter { it.str("id") != src.str("id") }
                .sortedWith(compareByDescending<JsonObject> { m -> m.strList("genre").count { it in g } + (if (m.str("director") == src.str("director")) 2 else 0) }.thenByDescending { it.dbl("rating") })
                .take(r.qi("limit", 10)).map { strip(it) }
        }
        get("$base/details/([^/]+)") { r -> movieById[r.g(0)] ?: movies.firstOrNull { it.int("tmdbId").toString() == r.g(0) } }
        get("$base/watch-providers/([^/]+)") { r -> providers(r.g(0)) }
        get("$base/videos/([^/]+)") { r -> videos(movieById[r.g(0)]) }
        get("$base/trailers/daily") { r ->
            listOf("693134", "872585", "414906", "346698", "545611", "76341", "155", "27205").mapNotNull { movieById[it] }
                .filter { it.str("trailerKey") != null }.take(r.qi("limit", 5)).map { m ->
                    val k = m.str("trailerKey")!!
                    o(
                        "movieId" to m.str("id"), "movieTitle" to m.str("title"), "moviePoster" to m.str("posterUrl"), "movieBackdrop" to m.str("backdropUrl"),
                        "movieRating" to m.dbl("rating"), "movieReleaseDate" to m.str("releaseDate"), "trailerId" to "t-$k", "trailerKey" to k,
                        "trailerName" to "${m.str("title")} | Official Trailer", "trailerThumbnail" to "https://i.ytimg.com/vi/$k/hqdefault.jpg",
                        "youtubeUrl" to "https://www.youtube.com/watch?v=$k", "publishedAt" to "2026-10-01T00:00:00.000Z"
                    )
                }
        }
        get("$base/reviews/rotten-tomatoes") { r -> rottenTomatoes(r.q("movieTitle") ?: "") }
        post("$base/reviews") { r ->
            val rv = o(
                "_id" to nextId("rev"), "userId" to myId, "movieId" to r.b("movieId"), "rating" to (r.body.dblOrNull("rating") ?: 4.0),
                "emotion" to (r.b("emotion") ?: "Happy"), "review" to (r.b("review") ?: ""), "watchedAt" to iso(),
                "duration" to (movieById[r.b("movieId")]?.int("duration") ?: 120), "createdAt" to iso()
            )
            reviews += rv
            rv
        }

        // search
        post("$base/search/advanced") { r -> advancedSearch(r.body) }
        get("$base/search/suggestions") { r ->
            val q = (r.q("query") ?: r.q("q") ?: "").lowercase()
            if (q.isBlank()) emptyList<JsonObject>() else movies.filter { it.str("title")!!.lowercase().contains(q) }.take(r.qi("limit", 8)).map {
                o("id" to it.str("id"), "title" to it.str("title"), "releaseDate" to it.str("releaseDate"), "posterUrl" to it.str("posterUrl"))
            }
        }
        get("$base/search/person") { r ->
            val q = (r.q("query") ?: r.q("q") ?: "").lowercase()
            people().filter { it.first.lowercase().contains(q) }.take(r.qi("limit", 10)).map { (name, dept) ->
                o("id" to personId(name), "name" to name, "knownFor" to dept, "profilePath" to null, "popularity" to 20.0 + (personId(name) % 400) / 10.0)
            }
        }

        // actors & rumors
        get("$base/actor/rumors") { r ->
            val ids = (r.q("actorIds") ?: "").split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
            rumors().filter { ids.isEmpty() || it.int("actorId") in ids }
        }
        get("$base/actor/search/([^/]+)") { r -> actorDetails(r.g(0)) }
        get("$base/actor/([^/]+)") { r ->
            val id = r.g(0).toIntOrNull()
            val name = people().map { it.first }.firstOrNull { personId(it) == id } ?: r.g(0)
            actorDetails(name)
        }
        get("$base/followed-actors") { followedActors }
        post("$base/followed-actors/sync") { r ->
            r.body.arr("actors").forEach { a ->
                val j = a.asJsonObject
                if (followedActors.none { it.int("id") == j.int("id") }) followedActors += j
            }
            followedActors
        }
        post("$base/followed-actors") { r ->
            val id = r.body.int("id")
            if (followedActors.none { it.int("id") == id }) followedActors += (r.body.str("name")?.let { actorDetails(it) } ?: r.body)
            o("success" to true, "message" to "Actor followed")
        }
        delete("$base/followed-actors/([^/]+)") { r -> followedActors.removeAll { it.int("id").toString() == r.g(0) }; o("success" to true, "message" to "Actor unfollowed") }
        post("$base/rumors/save") { r ->
            val rid = r.b("rumorId") ?: r.b("id") ?: r.body.obj("rumor").str("id") ?: ""
            val rumor = rumors().firstOrNull { it.str("id") == rid } ?: (if (r.body.has("rumor")) r.body.obj("rumor") else r.body)
            if (savedRumors.none { it.str("id") == rumor.str("id") }) savedRumors += rumor
            o("success" to true, "saved" to true)
        }
        get("$base/rumors/saved") { savedRumors }
        get("$base/rumors/([^/]+)/saved") { r -> o("saved" to savedRumors.any { it.str("id") == r.g(0) }) }
        delete("$base/rumors/([^/]+)") { r -> savedRumors.removeAll { it.str("id") == r.g(0) }; o("success" to true) }

        // watchlists
        get("$base/watchlist") { watchlists }
        post("$base/watchlist") { r ->
            val w = o(
                "_id" to nextId("wl"), "userId" to myId, "name" to (r.b("name") ?: "My list"), "description" to r.b("description"),
                "movies" to JsonArray(), "isDefault" to watchlists.isEmpty(), "createdAt" to iso(), "updatedAt" to iso()
            )
            w.addProperty("id", w.str("_id"))
            watchlists += w
            w
        }
        post("$base/watchlist/add") { r ->
            val target = watchlists.firstOrNull { it.str("_id") == r.b("watchlistId") }
                ?: r.b("watchlistName")?.let { n -> watchlists.firstOrNull { it.str("name") == n } ?: createWatchlist(n) }
                ?: watchlists.first { it.bool("isDefault") }
            addToWatchlist(target, r.b("movieId") ?: "", iso())
            target
        }
        post("$base/watchlist/remove") { r ->
            val target = watchlists.firstOrNull { it.str("_id") == r.b("watchlistId") } ?: watchlists.first()
            val arr = target.arr("movies")
            val keep = JsonArray()
            arr.forEach { if (it.asJsonObject.str("movieId") != r.b("movieId")) keep.add(it) }
            target.add("movies", keep)
            target.addProperty("updatedAt", iso())
            target
        }
        get("$base/watchlist/([^/]+)") { r -> watchlists.firstOrNull { it.str("_id") == r.g(0) } }
        delete("$base/watchlist/([^/]+)") { r -> watchlists.removeAll { it.str("_id") == r.g(0) }; o("success" to true, "message" to "Watchlist deleted") }

        // cinematic universe
        get("$base/universe/production-company/([^/]+)") { r -> companyExploration(r.g(0).toIntOrNull() ?: 0) }
        get("$base/universe/writer/([^/]+)") { r -> writerExploration(r.g(0).toIntOrNull() ?: 0) }
        get("$base/universe/cousins/([^/]+)") { r -> cousins(r.g(0)) }
        get("$base/universe/visualization") { r -> universe(r.qi("limit", 40)) }

        // vision
        post("/api/vision/analyze") { r -> visionAnalyze(r.b("analysisType") ?: "ambiance") }
        post("/api/vision/gemini/detect-film-subjects") {
            o(
                "decision" to "film", "confidence" to 0.93, "timestamp" to iso(),
                "subjects" to listOf(
                    o("label" to "Leonardo DiCaprio", "type" to "actor", "confidence" to 0.95, "bounding_box" to listOf(0.18, 0.12, 0.62, 0.78), "metadata" to o("movie" to "Inception")),
                    o("label" to "Inception", "type" to "poster", "confidence" to 0.88, "bounding_box" to listOf(0.05, 0.05, 0.95, 0.95), "metadata" to o("year" to 2010))
                )
            )
        }
        get("/api/vision/history") { r -> visionHistory.take(r.qi("limit", 20)) }
        post("/api/vision/history/([^/]+)") { r -> visionHistory.removeAll { it.str("_id") == r.g(0) }; o("success" to true) }
        post("/api/vision/register-face-token") { r ->
            validatedFaces += o("faceToken" to (r.b("faceToken") ?: nextId("face")), "actorName" to (r.b("actorName") ?: "Leonardo DiCaprio"))
            o("success" to true)
        }
        get("/api/vision/validated-tokens") { o("tokens" to validatedFaces) }
        post("/api/vision/clear-validated-tokens") { validatedFaces.clear(); o("success" to true) }
    }

    // ---------------------------------------------------------------- AI roulette
    private fun rouletteRoutes() {
        val base = "/api/roulette"
        get("$base/next") { r -> rouletteNext(r.q("excludeMovieId")) }
        post("$base/swipe") { r ->
            val id = r.b("movieId") ?: ""
            val action = r.b("action") ?: "like"
            swipes.removeAll { it.first == id }
            swipes += id to action
            if (action == "save_for_later") watchlists.firstOrNull { it.bool("isDefault") }?.let { addToWatchlist(it, id, iso()) }
            xp += 5
            rouletteNext(id)
        }
        post("$base/reset") { swipes.clear(); o("success" to true, "message" to "Roulette history reset") }
        get("$base/stats") {
            val liked = swipes.filter { it.second == "like" }
            val genres = linkedMapOf<String, Int>()
            liked.mapNotNull { movieById[it.first] }.flatMap { it.strList("genre") }.forEach { genres[it] = (genres[it] ?: 0) + 1 }
            o(
                "totalLikes" to liked.size, "totalDislikes" to swipes.count { it.second == "dislike" },
                "preferredGenres" to genres.entries.sortedByDescending { it.value }.associate { it.key to it.value },
                "preferredDuration" to (liked.mapNotNull { movieById[it.first]?.int("duration") }.average().takeIf { !it.isNaN() }?.toInt() ?: 130),
                "lastSwipeAt" to iso()
            )
        }
        get("$base/cooldown-info") { o("active" to false, "remainingTimeMs" to 0, "hours" to 0, "minutes" to 0, "seconds" to 0, "canSwipeAgainAt" to null) }
        get("$base/preferences/insights") { insights() }
        post("$base/preferences/analyze") { o("success" to true, "message" to "Analysis complete", "insights" to insights()) }
        get("$base/recommendations") { r ->
            val liked = swipes.filter { it.second == "like" }.mapNotNull { movieById[it.first] }
            val g = liked.flatMap { it.strList("genre") }.groupingBy { it }.eachCount()
            val seen = swipes.map { it.first }.toSet()
            released.filter { it.str("id") !in seen }.sortedByDescending { m -> m.strList("genre").sumOf { g[it] ?: 0 } * 10 + m.dbl("rating") }
                .take(r.qi("limit", 5)).map { withReason(it, "AI pick based on your ${liked.size} likes", 95) }
        }
    }

    private fun rouletteNext(exclude: String?): JsonObject {
        val seen = swipes.map { it.first }.toSet() + listOfNotNull(exclude)
        val order = released.sortedBy { abs((it.str("id") + "roulette").hashCode()) }
        val next = order.firstOrNull { it.str("id") !in seen && it.str("id") != lastRouletteId }
            ?: order.firstOrNull { it.str("id") != exclude } ?: order.first()
        lastRouletteId = next.str("id")
        val remaining = order.count { it.str("id") !in seen } - 1
        return o("movie" to strip(next), "hasMore" to true, "remainingCount" to remaining.coerceAtLeast(0), "cooldown" to null)
    }

    // ---------------------------------------------------------------- games
    private fun gameRoutes() {
        post("/emoji-game/generate") { r ->
            val cat = r.b("category")?.lowercase() ?: "general"
            val pool = (seed.obj("emoji").arr(cat).takeIf { it.size() > 0 } ?: seed.obj("emoji").arr("general")).map { it.asJsonObject }
            rotate(pool, r.bodyRaw).take(r.body.intOrNull("rounds") ?: 5)
        }
        post("/(?:emoji-game|games/unscramble-title|games/movie-scene)/validate") { r ->
            val ok = fuzzyEquals(r.b("userAnswer") ?: "", r.b("correctAnswer") ?: "")
            o("correct" to ok, "similarity" to if (ok) 1.0 else similarity(r.b("userAnswer") ?: "", r.b("correctAnswer") ?: ""), "correctAnswer" to r.b("correctAnswer"))
        }
        post("/games/nine-guess/generate") { r ->
            rotate(seed.arr("nineGuess").map { it.asJsonObject }, r.bodyRaw).take(r.body.intOrNull("rounds") ?: 3).map { q ->
                val all = (q.strList("correctAnswers") + q.strList("bombAnswers")).sortedBy { abs(it.hashCode()) }
                val c = q.deepCopy(); c.add("allAnswers", el(all)); c
            }
        }
        post("/games/unscramble-title/generate") { r ->
            val hints = seed.obj("unscrambleHints")
            val pool = released.filter { hints.has(it.str("title")) }
            rotate(pool, r.bodyRaw).take(r.body.intOrNull("rounds") ?: 5).map { m ->
                val title = m.str("title")!!
                val letters = title.uppercase().filter { it.isLetterOrDigit() }.toList()
                val scrambled = letters.sortedBy { abs((it.toString() + title).hashCode() + letters.indexOf(it)) }.joinToString("")
                o("scrambledTitle" to scrambled, "availableLetters" to scrambled.map { it.toString() }, "correctTitle" to title,
                    "hint" to hints.str(title), "year" to m.int("year"))
            }
        }
        post("/games/movie-scene/generate") { r -> rotate(seed.arr("scenes").map { it.asJsonObject }, r.bodyRaw).take(r.body.intOrNull("rounds") ?: 5) }

        post("/scores") { r ->
            val total = r.body.intOrNull("totalScore") ?: 0
            val correct = r.body.intOrNull("correctAnswers") ?: 0
            val totalQ = r.body.intOrNull("totalQuestions") ?: 0
            val s = o("id" to nextId("score"), "userId" to myId, "username" to me.str("username"), "gameMode" to r.b("gameMode"), "totalScore" to total, "createdAt" to iso())
            scores += s
            val gained = 40 + total / 10
            val levelBefore = level()
            xp += gained
            val unlocked = mutableListOf<JsonObject>()
            fun unlock(id: String) {
                if (unlockedAchievements.add(id)) achievement(id)?.let { a ->
                    unlocked += a
                    a.obj("reward").str("badgeId")?.let { ownedBadges += it }
                }
            }
            unlock("a1")
            if (scores.size >= 10) unlock("a2")
            if (totalQ > 0 && correct == totalQ) unlock("a3")
            val dropped = if (scores.size % 2 == 0) dropCard() else null
            if (ownedCards.size >= 5) unlock("a5")
            o("id" to s.str("id"), "userId" to myId, "totalScore" to total,
                "gamification" to o("xpGained" to gained, "levelUp" to (level() > levelBefore), "currentLevel" to level(), "achievementsUnlocked" to unlocked, "droppedCard" to dropped))
        }
        get("/scores/leaderboard") { r -> leaderboard(r.q("gameMode")) }
        get("/scores/stats") {
            val board = leaderboard(null)
            o("userId" to myId, "totalScore" to myTotal(), "gamesPlayed" to scores.size, "rank" to (board.firstOrNull { it.str("userId") == myId }?.int("rank") ?: 0),
                "highestScore" to (scores.maxOfOrNull { it.int("totalScore") } ?: 0))
        }

        // online multiplayer against a friendly bot
        post("/online-match/find-or-create") { r -> newMatch(r, isPrivate = r.body.bool("isPrivate")) }
        post("/online-match/join-private") { r -> newMatch(r, isPrivate = true) }
        get("/online-match/status/([^/]+)/([^/]+)") { r ->
            val m = matches[r.g(0)] ?: return@get null
            // matchmaking: a friendly opponent joins after a couple of polls
            if (m.str("status") == "waiting") {
                val polls = m.int("polls") + 1
                m.addProperty("polls", polls)
                if (polls >= (if (m.bool("isPrivate")) 3 else 2)) {
                    m.addProperty("status", "active"); m.addProperty("player2Id", "u1"); m.addProperty("player2Name", "CinephileX")
                }
            }
            matchView(m)
        }
        post("/online-match/submit-answer") { r ->
            val m = matches[r.b("matchId")] ?: return@post null
            val qs = m.arr("questions")
            val round = (r.body.intOrNull("round") ?: m.int("currentRound")).coerceIn(0, qs.size() - 1)
            val answer = qs.get(round).asJsonObject.str("answer") ?: ""
            val ok = fuzzyEquals(r.b("answer") ?: "", answer)
            if (ok) m.addProperty("player1Score", m.int("player1Score") + 100 + (r.body.intOrNull("timeRemaining") ?: 0) * 5)
            m.arr("player1Answers").add(o("round" to round, "answer" to (r.b("answer") ?: ""), "isCorrect" to ok, "timestamp" to iso()))
            val botOk = (round % 3) != 1
            if (botOk) m.addProperty("player2Score", m.int("player2Score") + 100 + 40)
            m.arr("player2Answers").add(o("round" to round, "answer" to if (botOk) answer else "No idea", "isCorrect" to botOk, "timestamp" to iso()))
            val finished = round >= m.int("totalRounds") - 1
            if (finished) {
                m.addProperty("status", "finished")
                m.addProperty("winnerId", if (m.int("player1Score") >= m.int("player2Score")) myId else "u1")
                xp += 30
            } else m.addProperty("currentRound", round + 1)
            o("isCorrect" to ok, "matchFinished" to finished, "winnerId" to m.str("winnerId"), "currentRound" to m.int("currentRound"),
                "totalRounds" to m.int("totalRounds"), "player1Score" to m.int("player1Score"), "player2Score" to m.int("player2Score"))
        }
        post("/online-match/cancel") { r -> matches.remove(r.b("matchId")); o("success" to true) }

        // gamification
        get("/gamification/profile") { gamificationProfile() }
        get("/gamification/achievements") { seed.arr("achievements") }
        get("/gamification/badges") { seed.arr("badges") }
        get("/gamification/collection") { collection() }
        post("/gamification/equip-badge") { r -> val b = r.b("badgeId"); if (b != null && b in ownedBadges) equippedBadge = b; o("success" to true) }

        // TMDB discover (visual quiz) and Open Trivia (solo quiz), called directly by the app
        get("/3/discover/movie") { r ->
            val page = r.qi("page", 1)
            val list = released.sortedByDescending { it.dbl("rating") }.drop((page - 1) * 20).take(20)
            o("page" to page, "total_pages" to 2, "results" to list.map { m ->
                o("id" to m.int("tmdbId"), "title" to m.str("title"), "poster_path" to posterPath(m), "backdrop_path" to backdropPath(m))
            })
        }
        get("/api.php") { r ->
            val n = r.qi("amount", 10)
            val trivia = seed.arr("trivia").map { it.asJsonObject }
            o("response_code" to 0, "results" to rotate(trivia, r.query.toString()).take(n).map { t ->
                o("type" to "multiple", "difficulty" to t.str("difficulty"), "category" to "Entertainment: Film", "question" to t.str("question"),
                    "correct_answer" to t.str("correct"), "incorrect_answers" to t.arr("incorrect"))
            })
        }
    }

    // ---------------------------------------------------------------- community
    private fun communityRoutes() {
        get("/posts") { r ->
            var list = posts.toList()
            r.q("mood")?.let { m -> list = list.filter { it.str("mood") == m.lowercase() } }
            list = when (r.q("sortBy")) {
                "popular", "trending", "likes" -> list.sortedByDescending { it.int("likes_count") + it.int("comments_count") * 2 }
                else -> list.sortedByDescending { it.str("createdAt") }
            }
            page(list.map { postView(it) }, r.qi("page", 1), r.qi("limit", 10))
        }
        post("/posts") { r ->
            val tmdb = r.body.intOrNull("tmdb_movie_id")
            val m = movies.firstOrNull { it.int("tmdbId") == tmdb }
            val p = o(
                "_id" to nextId("post"), "user" to me, "userId" to myId, "tmdb_movie_id" to tmdb, "movie_data" to m?.let { movieData(it) },
                "content" to (r.b("content") ?: ""), "mood" to r.b("mood"), "tags" to (r.body.strList("tags") ?: emptyList()),
                "likes_count" to 0, "comments_count" to 0, "media_url" to null, "media_type" to null, "createdAt" to iso(), "updatedAt" to iso(),
                "isLikedByCurrentUser" to false
            )
            posts.add(0, p)
            if (posts.count { it.str("userId") == myId } >= 3) unlockedAchievements += "a4"
            postView(p)
        }
        get("/posts/([^/]+)/comments") { r -> page((comments[r.g(0)] ?: mutableListOf()).map { commentView(it) }, r.qi("page", 1), r.qi("limit", 20)) }
        post("/posts/([^/]+)/comments") { r -> commentView(addComment(r.g(0), myId, r.b("content") ?: "", iso(), 0)) }
        get("/posts/comments/([^/]+)/replies") { r ->
            val list = (replies[r.g(0)] ?: mutableListOf()).map { replyView(it) }
            o("data" to list, "total" to list.size, "page" to 1, "limit" to 50, "totalPages" to 1)
        }
        post("/posts/comments/([^/]+)/replies") { r ->
            val c = comments.values.flatten().firstOrNull { it.str("_id") == r.g(0) }
            replyView(addReply(r.g(0), c?.str("post") ?: "", myId, r.b("content") ?: ""))
        }
        post("/posts/comments/([^/]+)/like") { r -> toggleLike(likedComments, r.g(0), true) { findComment(it) }; o("message" to "Comment liked") }
        delete("/posts/comments/([^/]+)/like") { r -> toggleLike(likedComments, r.g(0), false) { findComment(it) }; o("message" to "Comment unliked") }
        patch("/posts/comments/([^/]+)") { r -> findComment(r.g(0))?.also { it.addProperty("content", r.b("content")); it.addProperty("updatedAt", iso()) }?.let { commentView(it) } }
        delete("/posts/comments/([^/]+)") { r ->
            val c = findComment(r.g(0))
            if (c != null) { comments[c.str("post")]?.remove(c); bumpComments(c.str("post"), -1) }
            o("message" to "Comment deleted")
        }
        post("/posts/replies/([^/]+)/like") { r -> toggleLike(likedReplies, r.g(0), true) { findReply(it) }; o("message" to "Reply liked") }
        delete("/posts/replies/([^/]+)/like") { r -> toggleLike(likedReplies, r.g(0), false) { findReply(it) }; o("message" to "Reply unliked") }
        patch("/posts/replies/([^/]+)") { r -> findReply(r.g(0))?.also { it.addProperty("content", r.b("content")); it.addProperty("updatedAt", iso()) }?.let { replyView(it) } }
        delete("/posts/replies/([^/]+)") { r ->
            val rep = findReply(r.g(0))
            if (rep != null) {
                replies[rep.str("comment")]?.remove(rep)
                findComment(rep.str("comment") ?: "")?.let { it.addProperty("replies_count", (it.int("replies_count") - 1).coerceAtLeast(0)) }
            }
            o("message" to "Reply deleted")
        }
        post("/posts/([^/]+)/like") { r -> if (likedPosts.add(r.g(0))) findPost(r.g(0))?.let { it.addProperty("likes_count", it.int("likes_count") + 1) }; o("message" to "Post liked") }
        delete("/posts/([^/]+)/like") { r -> if (likedPosts.remove(r.g(0))) findPost(r.g(0))?.let { it.addProperty("likes_count", (it.int("likes_count") - 1).coerceAtLeast(0)) }; o("message" to "Post unliked") }
        get("/posts/([^/]+)") { r -> findPost(r.g(0))?.let { postView(it) } }
        patch("/posts/([^/]+)") { r ->
            val p = findPost(r.g(0)) ?: return@patch null
            r.b("content")?.let { p.addProperty("content", it) }
            r.b("mood")?.let { p.addProperty("mood", it) }
            r.body.strListOrNull("tags")?.let { p.add("tags", el(it)) }
            p.addProperty("updatedAt", iso())
            postView(p)
        }
        delete("/posts/([^/]+)") { r -> posts.removeAll { it.str("_id") == r.g(0) }; o("message" to "Post deleted") }

        // composer helpers
        get("/post-intelligence/movies") { r ->
            val q = (r.q("query") ?: "").lowercase()
            movies.filter { q.isBlank() || it.str("title")!!.lowercase().contains(q) }.take(10).map {
                o("id" to it.int("tmdbId"), "title" to it.str("title"), "poster" to it.str("posterUrl"), "overview" to it.str("synopsis"), "rating" to it.dbl("rating"))
            }
        }
        get("/post-intelligence/gifs") { r ->
            val mood = (r.q("mood") ?: "happy").lowercase()
            val ids = mapOf(
                "happy" to listOf("l0MYt5jPR6QX5pnqM", "5GoVLqeAOo6PK", "ZqlvCTNHpqrio"), "sad" to listOf("ISOckXUybVfQ4", "OPU6wzx8JrHna", "d2lcHJTG5Tscg"),
                "excited" to listOf("5VKbvrjxpVJCM", "ZcKASxMYMKA9SQnhIl", "Is1O1TWV0LEJi"), "thriller" to listOf("3o7TKSjRrfIPjeiVyM", "xT9IgG50Fb7Mi0prBC", "l2JdVHGQxYsQ5uVZC")
            )
            (ids[mood] ?: ids["happy"]!!).map { "https://media.giphy.com/media/$it/giphy.gif" }
        }
        post("/post-intelligence/tags") { r ->
            val text = (r.b("text") ?: "").lowercase()
            val tags = mutableListOf<String>()
            movies.filter { text.contains(it.str("title")!!.lowercase()) }.forEach { tags += it.str("title")!!.lowercase().filter { c -> c.isLetterOrDigit() } }
            listOf("scifi" to listOf("space", "future", "alien", "sci-fi"), "horror" to listOf("scary", "horror", "creepy"), "romance" to listOf("love", "romance"),
                "action" to listOf("fight", "explosion", "action"), "soundtrack" to listOf("score", "music", "soundtrack"), "rewatch" to listOf("rewatch", "again"))
                .forEach { (t, words) -> if (words.any { text.contains(it) }) tags += t }
            o("tags" to (tags + listOf("movies", "moviq")).distinct().take(5))
        }
        post("/moderation/check") { r ->
            val bad = listOf("idiot", "stupid", "hate you", "kill you").any { (r.b("input") ?: "").lowercase().contains(it) }
            o("result" to if (bad) "unsafe" else "safe")
        }

        // news
        get("/community-scraping/articles") { articles().map { o("_id" to it.str("_id"), "title" to it.str("title"), "link" to it.str("link"), "image" to it.str("image")) } }
        get("/community-scraping/articles/([^/]+)") { r ->
            val a = articles().firstOrNull { it.str("_id") == r.g(0) } ?: return@get null
            o("title" to a.str("title"), "publishedAt" to a.str("publishedAt"),
                "details" to o("author" to o("name" to a.str("author"), "avatar" to null), "content" to o("text" to a.str("text")), "media" to o("contentImages" to listOf(a.str("image")))))
        }
        post("/community-scraping/quotes/scene") { r -> quoteSearch(r.b("input") ?: "") }

        // memes
        get("/memes/templates") { seed.arr("memeTemplates") }
        get("/memes/community") { r ->
            val pg = r.qi("page", 1); val lim = r.qi("limit", 20)
            val list = memes.filter { it.bool("isPublic") }.sortedByDescending { it.str("createdAt") }
            o("memes" to list.drop((pg - 1) * lim).take(lim), "total" to list.size, "page" to pg, "limit" to lim, "hasMore" to (pg * lim < list.size))
        }
        get("/memes/my") { r ->
            val list = memes.filter { it.str("userId") == myId }.sortedByDescending { it.str("createdAt") }
            o("memes" to list, "total" to list.size, "page" to 1, "limit" to r.qi("limit", 20), "hasMore" to false)
        }
        get("/memes/search-content") { r ->
            val q = (r.q("query") ?: r.q("q") ?: "").lowercase()
            val ms = movies.filter { q.isBlank() || it.str("title")!!.lowercase().contains(q) }.map { m ->
                o("id" to m.int("tmdbId"), "title" to m.str("title"), "poster_path" to posterPath(m), "backdrop_path" to backdropPath(m),
                    "overview" to m.str("synopsis"), "media_type" to "movie", "release_date" to m.str("releaseDate"))
            }
            val ss = shows.filter { q.isBlank() || it.str("name")!!.lowercase().contains(q) }.map { s ->
                o("id" to s.str("id")!!.toInt(), "name" to s.str("name"), "poster_path" to s.str("poster")!!.substringAfter("w500"), "media_type" to "tv", "first_air_date" to "2016-07-15")
            }
            o("results" to (ms + ss).take(20))
        }
        post("/memes/generate") { r -> createMeme(r.body, aiCaptions(r.body.intOrNull("tmdbId"), r.b("templateId"), r.b("tone")), "ai") }
        post("/memes/create-manual") { r -> createMeme(r.body, r.body.obj("captions"), "manual") }
        post("/memes/create-manual-offline") { r -> createMeme(r.body, r.body.obj("captions"), "manual") }
        post("/memes/([^/]+)/like") { r ->
            val m = memes.firstOrNull { it.str("_id") == r.g(0) } ?: return@post null
            if (likedMemes.add(r.g(0))) m.addProperty("likes", m.int("likes") + 1) else { likedMemes.remove(r.g(0)); m.addProperty("likes", (m.int("likes") - 1).coerceAtLeast(0)) }
            m
        }
        post("/memes/([^/]+)/share") { r -> memes.firstOrNull { it.str("_id") == r.g(0) }?.also { it.addProperty("shares", it.int("shares") + 1) } }

        // youtube
        post("/youtube/movie-reviews") { r -> youtube(r.b("movie_name") ?: "", "review") }
        post("/youtube/series-recaps") { r -> youtube(r.b("series_name") ?: r.b("show_name") ?: r.b("seriesName") ?: r.b("movie_name") ?: "", "recap") }

        // tvdb (characters for AI chats, series recaps)
        get("/tvdb/search") { r ->
            val q = (r.q("q") ?: r.q("query") ?: "").lowercase()
            shows.filter { it.str("name")!!.lowercase().contains(q) }.map { o("id" to it.str("id"), "name" to it.str("name"), "type" to "series", "poster" to it.str("poster")) } +
                movies.filter { q.isNotBlank() && it.str("title")!!.lowercase().contains(q) }.map { o("id" to it.str("id"), "name" to it.str("title"), "type" to "movie", "poster" to it.str("posterUrl")) }
        }
        get("/tvdb/(series|movie|movies)/([^/]+)/characters") { r ->
            val s = shows.firstOrNull { it.str("id") == r.g(1) }
            if (s != null) s.arr("characters").mapIndexed { i, c ->
                val a = c.asJsonArray
                o("id" to (r.g(1).toIntOrNull() ?: 1) * 100 + i, "name" to a[0].asString, "image" to avatarUrl(a[0].asString), "role" to a[1].asString)
            } else (movieById[r.g(1)]?.arr("cast") ?: JsonArray()).mapIndexed { i, c ->
                val cj = c.asJsonObject
                o("id" to (cj.int("id") * 10 + i), "name" to cj.str("character"), "image" to avatarUrl(cj.str("character") ?: "?"), "role" to cj.str("name"))
            }
        }
        get("/tvdb/series/([^/]+)/details") { r ->
            val s = shows.firstOrNull { it.str("id") == r.g(0) } ?: shows.first()
            o("seasons" to s.arr("seasons").mapIndexed { i, n -> o("seasonNumber" to i + 1, "episodeCount" to n.asInt) })
        }
    }

    // ---------------------------------------------------------------- events (awards predictions)
    private fun eventRoutes() {
        val base = "/api/events"
        get(base) { r -> events().filter { e -> r.q("status")?.let { statusMatches(e, it) } ?: true } }
        get("$base/status/([^/]+)") { r -> events().filter { statusMatches(it, r.g(0)) } }
        get("$base/me/participation/([^/]+)") { r -> participation(r.g(0)) }
        get("$base/users/[^/]+/participation/([^/]+)") { r -> participation(r.g(0)) }
        get("$base/me/predictions/([^/]+)") { r -> userPredictions(r.g(0)) }
        get("$base/users/[^/]+/predictions/([^/]+)") { r -> userPredictions(r.g(0)) }
        post("$base/predictions") { r ->
            val eventId = r.b("eventId") ?: "e1"
            val catId = r.b("categoryId") ?: ""
            val nomId = r.b("nominationId") ?: ""
            val cat = categoriesFor(eventId).firstOrNull { it.str("_id") == catId }
            val nom = nominationsFor(eventId, catId).firstOrNull { it.str("_id") == nomId }
            predictions.getOrPut(eventId) { mutableMapOf() }[catId] = o(
                "categoryId" to catId, "categoryName" to cat?.str("name"), "nominationId" to nomId, "nomineeName" to nom?.str("nomineeName"),
                "predictedAt" to iso(), "isCorrect" to null, "pointsEarned" to 0
            )
            participation(eventId)
        }
        post("$base/refresh") { events().map { o("event" to it.str("name"), "status" to "updated", "error" to null) } }
        get("$base/categories/([^/]+)/nominations") { r -> nominationsFor(r.g(0).substringBefore("-c"), r.g(0)) }
        get("$base/([^/]+)/details") { r ->
            val e = events().firstOrNull { it.str("_id") == r.g(0) } ?: return@get null
            val cats = categoriesFor(r.g(0)).map { c -> o("category" to c, "nominations" to nominationsFor(r.g(0), c.str("_id")!!)) }
            o("event" to e, "categories" to cats, "totalCategories" to cats.size, "totalNominations" to cats.sumOf { it.arr("nominations").size() })
        }
        get("$base/([^/]+)/categories") { r -> categoriesFor(r.g(0)) }
        get("$base/([^/]+)/leaderboard") { r ->
            val mine = participation(r.g(0))
            val others = listOf("CinephileX" to 140, "NoirNina" to 110, "ReelRami" to 90, "PopcornPete" to 60, "LinaFrames" to 40)
            val all = others.mapIndexed { i, (n, p) -> Triple("u${i + 1}", n, p) } + Triple(myId, me.str("username")!!, mine.int("totalPoints"))
            all.sortedByDescending { it.third }.mapIndexed { i, (id, n, p) -> o("userId" to id, "username" to n, "totalScore" to p, "rank" to i + 1, "avatarUrl" to null, "gamesPlayed" to 0) }
        }
        get("$base/([^/]+)") { r -> events().firstOrNull { it.str("_id") == r.g(0) } }
    }

    // ---------------------------------------------------------------- AI: what if, ciné-talk, characters, ciné-ear
    private fun aiRoutes() {
        post("/whatif/generate") { r ->
            val show = r.b("showName")?.takeIf { it.isNotBlank() } ?: "Inception"
            val prompt = r.b("whatIfPrompt")?.takeIf { it.isNotBlank() } ?: "What if the hero made a different choice?"
            val id = nextId("whatif")
            val state = o("whatIfId" to id, "showName" to show, "prompt" to prompt, "step" to 0, "path" to "", "createdAt" to iso())
            whatIfs[id] = state
            whatIfScene(state)
        }
        post("/whatif/continue") { r ->
            val state = whatIfs[r.b("whatIfId")] ?: return@post null
            state.addProperty("step", state.int("step") + 1)
            state.addProperty("path", state.str("path") + (r.b("chosenId") ?: "a"))
            whatIfScene(state)
        }
        get("/whatif/stories") {
            whatIfs.values.sortedByDescending { it.str("createdAt") }.map { s ->
                val last = whatIfScene(s)
                o("_id" to "story-" + s.str("whatIfId"), "whatIfId" to s.str("whatIfId"), "showName" to s.str("showName"), "initialPrompt" to s.str("prompt"),
                    "title" to last.str("title"), "isEnded" to last.bool("isEnded"), "updatedAt" to iso(), "lastResponse" to last)
            }
        }
        get("/demo/whatif/([^/]+)/(\\d+)/(narration|a|b|c)") { r ->
            val s = whatIfs[r.g(0)] ?: return@get ""
            val scene = whatIfScene(s, r.g(1).toInt())
            if (r.g(2) == "narration") scene.str("scene") ?: "" else scene.arr("choices").map { it.asJsonObject }.firstOrNull { it.str("id") == r.g(2) }?.str("text") ?: ""
        }

        // Ciné-Talk (characters and creators)
        get("/api/cine-talk/characters") { seed.arr("cineTalk").map { cineTalkView(it.asJsonObject) } }
        get("/api/cine-talk/characters/movie/([^/]+)") { r ->
            val list = seed.arr("cineTalk").map { it.asJsonObject }.filter { it.str("movieId") == r.g(0) }
            (list.ifEmpty { seed.arr("cineTalk").map { it.asJsonObject } }).map { cineTalkView(it) }
        }
        post("/api/cine-talk/chat") { r ->
            val c = seed.arr("cineTalk").map { it.asJsonObject }.firstOrNull { it.str("id") == r.b("characterId") }
            val msg = (r.b("message") ?: "").lowercase()
            val replies = c?.obj("replies") ?: JsonObject()
            val hit = replies.entrySet().firstOrNull { (k, _) -> k.isNotEmpty() && k.split("|").any { msg.contains(it) } }?.value?.asString
            o("response" to (hit ?: replies.str("") ?: "That's a great question!"))
        }

        // AI characters (created from series/movie characters)
        get("/characters/chats") {
            aiCharacters.map { c ->
                val msgs = aiChats[c.str("_id")] ?: mutableListOf()
                val last = msgs.lastOrNull()
                o("chatId" to "chat-" + c.str("_id"), "character" to c, "lastMessage" to last?.str("content"), "lastMessageRole" to last?.str("role"), "lastMessageAt" to last?.str("createdAt"))
            }.sortedByDescending { it.str("lastMessageAt") ?: "" }
        }
        get("/characters/([^/]+)/chat") { r ->
            val c = aiCharacters.firstOrNull { it.str("_id") == r.g(0) } ?: return@get null
            o("chatId" to "chat-" + c.str("_id"), "character" to c, "messages" to (aiChats[c.str("_id")] ?: mutableListOf()))
        }
        post("/characters") { r ->
            val existing = aiCharacters.firstOrNull { it.str("name") == r.b("name") && it.str("source_media") == r.b("source_media") }
            existing ?: o(
                "_id" to nextId("char"), "name" to (r.b("name") ?: "Character"), "source_media" to (r.b("source_media") ?: ""),
                "tmdb_id" to r.body.intOrNull("tmdb_id"), "avatar_url" to null, "avatar_source_url" to (r.b("avatar_source_url") ?: avatarUrl(r.b("name") ?: "?")),
                "tvdb_character_id" to r.body.intOrNull("tvdb_character_id"), "media_type" to (r.b("media_type") ?: "series")
            ).also { aiCharacters.add(0, it) }
        }

        post("/api/cine-ear/analyze") { cineEar() }
    }

    // Stats screen (watch activity)
    private fun miscRoutes() {
        get("/stats/user") { r ->
            val month = r.q("period") == "month"
            o("moviesWatched" to (if (month) 14 else 4) + reviews.size, "actorsDiscovered" to if (month) 37 else 11, "totalWatchTime" to if (month) "31h 20m" else "8h 45m",
                "currentStreak" to 5, "hoursThisWeek" to 9, "averagePerDay" to if (month) "1.0" else "1.3",
                "moviesTrend" to 12.5, "actorsTrend" to 8.0, "timeTrend" to -3.2, "streakTrend" to 25.0)
        }
        get("/stats/activity") { r ->
            if (r.q("period") == "month") (1..4).map { o("day" to "W$it", "count" to listOf(3, 5, 2, 4)[it - 1]) }
            else listOf("Mon" to 1, "Tue" to 0, "Wed" to 2, "Thu" to 1, "Fri" to 3, "Sat" to 4, "Sun" to 2).map { (d, c) -> o("day" to d, "count" to c) }
        }
        get("/stats/genres") {
            val g = topGenres(5)
            val total = g.sumOf { it.second }.coerceAtLeast(1)
            g.map { (n, c) -> o("name" to n, "count" to c, "percentage" to Math.round(c * 1000.0 / total) / 10.0) }
        }
        get("/stats/top-actors") { topActors(5).mapIndexed { i, a -> o("name" to a, "appearances" to 6 - i, "imageUrl" to null) } }
    }

    // ================================================================ builders
    private fun strip(m: JsonObject): JsonObject = m // full objects are fine; the app ignores unknown fields

    private fun movie(id: String): JsonObject = movieById[id] ?: movies.first()

    private fun withReason(m: JsonObject, reason: String, score: Int): JsonObject {
        val c = m.deepCopy(); c.addProperty("recommendationReason", reason); c.addProperty("relevanceScore", score); return c
    }

    private fun movieData(m: JsonObject) = o("title" to m.str("title"), "poster" to m.str("posterUrl"), "genres" to m.arr("genre"), "releaseDate" to m.str("releaseDate"), "rating" to m.dbl("rating"))

    private fun posterPath(m: JsonObject) = m.str("posterUrl")?.substringAfter("/w500")
    private fun backdropPath(m: JsonObject) = m.str("backdropUrl")?.replace(Regex("^.*/t/p/w\\d+"), "")

    private fun avatarUrl(name: String) = "https://ui-avatars.com/api/?name=${name.replace(" ", "+")}&background=7d3c98&color=fff&size=256"

    private fun addToWatchlist(w: JsonObject, movieId: String, at: String) {
        val m = movieById[movieId] ?: return
        val arr = w.arr("movies")
        if (arr.any { it.asJsonObject.str("movieId") == movieId }) return
        arr.add(o("movieId" to movieId, "addedAt" to at, "movie" to m))
        w.add("movies", arr)
        w.addProperty("updatedAt", at)
    }

    private fun createWatchlist(name: String): JsonObject {
        val w = o("_id" to nextId("wl"), "userId" to myId, "name" to name, "description" to null, "movies" to JsonArray(), "isDefault" to false, "createdAt" to iso(), "updatedAt" to iso())
        w.addProperty("id", w.str("_id"))
        watchlists += w
        return w
    }

    private fun watchedIds(): Set<String> = watchlists.flatMap { w -> w.arr("movies").map { it.asJsonObject.str("movieId")!! } }.toSet()

    private fun tasteGenres(): Map<String, Int> {
        val g = mutableMapOf<String, Int>()
        me.strList("favoriteGenres").forEach { n -> canonicalGenres(n).forEach { g[it] = (g[it] ?: 0) + 3 } }
        swipes.filter { it.second == "like" }.mapNotNull { movieById[it.first] }.flatMap { it.strList("genre") }.forEach { g[it] = (g[it] ?: 0) + 2 }
        watchedIds().mapNotNull { movieById[it] }.flatMap { it.strList("genre") }.forEach { g[it] = (g[it] ?: 0) + 1 }
        return g
    }

    private fun score(m: JsonObject, taste: Map<String, Int>) = m.strList("genre").sumOf { taste[it] ?: 0 }

    private fun sharedGenre(m: JsonObject, taste: Map<String, Int>) =
        (m.strList("genre").maxByOrNull { taste[it] ?: 0 } ?: m.strList("genre").firstOrNull() ?: "great stories").lowercase()

    private fun topGenres(n: Int): List<Pair<String, Int>> {
        val counts = linkedMapOf("Science Fiction" to 38, "Thriller" to 27, "Drama" to 24, "Action" to 19, "Adventure" to 15, "Animation" to 12, "Crime" to 10, "Comedy" to 8)
        (watchedIds().mapNotNull { movieById[it] } + reviews.mapNotNull { movieById[it.str("movieId")] }).flatMap { it.strList("genre") }
            .forEach { counts[it] = (counts[it] ?: 0) + 1 }
        return counts.entries.sortedByDescending { it.value }.take(n).map { it.key to it.value }
    }

    private fun topActors(n: Int) = (watchedIds().mapNotNull { movieById[it] } + released.filter { it.dbl("rating") > 8.3 })
        .flatMap { it.strList("actors").take(2) }.groupingBy { it }.eachCount().entries.sortedByDescending { it.value }.take(n).map { it.key }

    private fun statistics(): JsonObject {
        val watched = 128 + reviews.size
        val breakdown = linkedMapOf(*topGenres(6).toTypedArray())
        return o(
            "totalMoviesWatched" to watched, "totalHoursWatched" to 296.5 + reviews.sumOf { it.int("duration") } / 60.0,
            "favoriteGenre" to breakdown.keys.first(), "averageRating" to 7.9, "dominantMood" to "Curious", "mostWatchedActor" to (topActors(1).firstOrNull() ?: "Leonardo DiCaprio"),
            "streakDays" to 5, "genreBreakdown" to breakdown, "moodTrend" to mapOf("Curious" to 14, "Thrilled" to 9, "Relaxed" to 6, "Inspired" to 5),
            "monthlyWatchedMovies" to listOf(8, 11, 9, 14, 12, 10, 13, 9, 15, 12 + reviews.size, 0, 0)
        )
    }

    private val moodGenres = mapOf(
        "happy" to listOf("Comedy", "Animation", "Family", "Adventure"), "sad" to listOf("Drama", "Romance"), "excited" to listOf("Action", "Adventure", "Science Fiction"),
        "energetic" to listOf("Action", "Adventure"), "bored" to listOf("Action", "Thriller", "Comedy"), "relaxed" to listOf("Animation", "Family", "Comedy", "Fantasy"),
        "calm" to listOf("Animation", "Drama", "Fantasy"), "stressed" to listOf("Comedy", "Animation", "Family"), "angry" to listOf("Action", "Crime", "Thriller"),
        "tired" to listOf("Animation", "Comedy", "Family"), "romantic" to listOf("Romance", "Drama", "Music"), "lonely" to listOf("Drama", "Romance", "Animation"),
        "anxious" to listOf("Comedy", "Family", "Animation"), "scared" to listOf("Horror", "Thriller", "Mystery"), "depressed" to listOf("Comedy", "Family", "Animation"),
        "curious" to listOf("Science Fiction", "Mystery", "Drama"), "nostalgic" to listOf("Family", "Adventure", "Animation")
    )

    private fun recommend(mood: String?, minutes: Int?, include: List<String>?, exclude: List<String>?): List<JsonObject> {
        val moods = (mood ?: "").split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }
        val want = moods.flatMap { moodGenres[it] ?: emptyList() }.groupingBy { it }.eachCount()
        val inc = include?.flatMap { canonicalGenres(it) }?.toSet().orEmpty()
        val exc = exclude?.flatMap { canonicalGenres(it) }?.toSet().orEmpty()
        val taste = tasteGenres()
        return released
            .filter { m -> minutes == null || minutes <= 0 || m.int("duration") <= minutes + 10 }
            .filter { m -> inc.isEmpty() || m.strList("genre").any { it in inc } }
            .filter { m -> m.strList("genre").none { it in exc } }
            .sortedWith(compareByDescending<JsonObject> { m -> m.strList("genre").sumOf { (want[it] ?: 0) * 10 } + score(m, taste) }.thenByDescending { it.dbl("rating") })
            .map { m -> withReason(m, if (moods.isEmpty()) "Matches your taste profile" else "Great when you feel ${moods.joinToString(" and ")}", 90 + (abs(m.str("id").hashCode()) % 9)) }
    }

    private fun moodReason(mood: String?): String {
        val moods = (mood ?: "").split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }
        return if (moods.isEmpty()) "Handpicked from your taste profile" else "Picked for a ${moods.joinToString(" & ")} mood"
    }

    private fun quickReason(m: JsonObject, mood: String?, minutes: Int?): String {
        val parts = mutableListOf<String>()
        mood?.split(",")?.map { it.trim().lowercase() }?.filter { it.isNotEmpty() }?.let { if (it.isNotEmpty()) parts += "it suits a ${it.joinToString(" & ")} mood" }
        if (minutes != null && minutes > 0) parts += "it fits in your ${minutes} minutes (${m.int("duration")} min)"
        parts += "it's rated ${m.dbl("rating")}/10"
        return "${m.str("title")}: " + parts.joinToString(", ") + "."
    }

    private fun canonicalGenres(name: String): List<String> {
        val n = name.lowercase().replace("-", " ").trim()
        return when {
            n in listOf("sci fi", "scifi", "science fiction", "science-fiction") -> listOf("Science Fiction")
            n == "musical" || n == "music" -> listOf("Music")
            n == "kids" -> listOf("Family", "Animation")
            n == "romantic" -> listOf("Romance")
            n == "horreur" -> listOf("Horror")
            else -> movies.flatMap { it.strList("genre") }.distinct().filter { it.lowercase() == n }.ifEmpty { listOf(name.replaceFirstChar { it.uppercase() }) }
        }
    }

    private fun countryMatches(m: JsonObject, c: String): Boolean {
        val code = m.str("country")!!.lowercase()
        val names = mapOf("us" to listOf("usa", "united states", "america", "us"), "gb" to listOf("uk", "united kingdom", "england", "gb"),
            "kr" to listOf("korea", "south korea", "kr"), "jp" to listOf("japan", "jp"), "au" to listOf("australia", "au"), "nz" to listOf("new zealand", "nz"))
        return c.isBlank() || names[code]?.any { c.contains(it) } == true || c == code
    }

    private fun advancedSearch(b: JsonObject): JsonObject {
        val q = (b.str("query") ?: "").lowercase().trim()
        val genres = b.strListOrNull("genres")?.flatMap { canonicalGenres(it) }?.toSet().orEmpty()
        val actors = b.strListOrNull("actors")?.map { it.lowercase() }.orEmpty()
        val director = b.str("director")?.lowercase()
        var list = movies.filter { m ->
            (q.isEmpty() || m.str("title")!!.lowercase().contains(q) || m.strList("actors").any { it.lowercase().contains(q) } || (m.str("director") ?: "").lowercase().contains(q) || (m.str("synopsis") ?: "").lowercase().contains(q)) &&
                (genres.isEmpty() || m.strList("genre").any { it in genres }) &&
                (actors.isEmpty() || actors.all { a -> m.strList("actors").any { it.lowercase().contains(a) } }) &&
                (director.isNullOrBlank() || (m.str("director") ?: "").lowercase().contains(director)) &&
                (b.intOrNull("yearFrom") == null || m.int("year") >= b.int("yearFrom")) &&
                (b.intOrNull("yearTo") == null || m.int("year") <= b.int("yearTo")) &&
                (b.dblOrNull("minRating") == null || m.dbl("rating") >= b.dbl("minRating")) &&
                (b.dblOrNull("maxRating") == null || m.dbl("rating") <= b.dbl("maxRating")) &&
                (b.intOrNull("minDuration") == null || m.int("duration") >= b.int("minDuration")) &&
                (b.intOrNull("maxDuration") == null || m.int("duration") <= b.int("maxDuration")) &&
                (b.strListOrNull("countries").isNullOrEmpty() || b.strListOrNull("countries")!!.any { countryMatches(m, it.lowercase()) }) &&
                (b.strListOrNull("languages").isNullOrEmpty() || b.strListOrNull("languages")!!.any { l -> l.equals(m.str("language"), true) || l.equals(m.str("originalLanguage"), true) }) &&
                (b.intOrNull("minRottenTomatoesScore") == null || rtScore(m) >= b.int("minRottenTomatoesScore"))
        }
        val desc = (b.str("sortOrder") ?: "desc").lowercase() != "asc"
        list = when ((b.str("sortBy") ?: "popularity").lowercase()) {
            "rating", "vote_average" -> list.sortedBy { it.dbl("rating") }
            "release_date", "releasedate", "date", "year" -> list.sortedBy { it.str("releaseDate") }
            "title" -> list.sortedBy { it.str("title") }.let { if (desc) it.reversed() else it }
            "duration", "runtime" -> list.sortedBy { it.int("duration") }
            else -> list.sortedBy { it.dbl("rating") * 10 + it.int("year") / 100.0 }
        }.let { if (desc) it.reversed() else it }
        val page = b.intOrNull("page") ?: 1
        val limit = b.intOrNull("limit") ?: 20
        val pages = ((list.size + limit - 1) / limit).coerceAtLeast(1)
        return o("movies" to list.drop((page - 1) * limit).take(limit), "total" to list.size, "page" to page, "totalPages" to pages)
    }

    private fun rtScore(m: JsonObject) = (m.dbl("rating") * 10 + (abs(m.str("id").hashCode()) % 9) - 4).toInt().coerceIn(40, 99)

    private fun rottenTomatoes(title: String): JsonObject {
        val m = movies.firstOrNull { it.str("title").equals(title, true) } ?: movies.firstOrNull { it.str("title")!!.lowercase().contains(title.lowercase()) } ?: movies.first()
        val critics = rtScore(m)
        val critics2 = listOf("The Daily Reel" to "Alex Morgan", "Cinema Weekly" to "Sam Rivera", "Frame by Frame" to "Jo Park", "The Screen Post" to "Dana Ellis")
        val lines = listOf("A bold, beautifully made film that rewards attention.", "Its ambition occasionally outruns it, but the craft is undeniable.",
            "A crowd-pleaser with real heart.", "Few films this year look or sound this good.")
        return o(
            "rottenTomatoesScore" to critics, "audienceScore" to (critics + 3).coerceAtMost(99), "url" to "https://www.rottentomatoes.com/m/" + m.str("title")!!.lowercase().replace(Regex("[^a-z0-9]+"), "_"),
            "consensus" to "${m.str("title")} is ${if (critics > 85) "a triumph" else "an ambitious, rewarding watch"}: ${m.str("synopsis")!!.substringBefore(",").lowercase()}.",
            "totalReviewsCount" to 180 + critics * 3,
            "reviews" to critics2.mapIndexed { i, (src, name) ->
                o("id" to "rt-${m.str("id")}-$i", "criticName" to name, "criticSource" to src, "rating" to "${(critics / 20.0 - i * 0.25).coerceIn(2.5, 5.0)}/5",
                    "reviewText" to lines[i], "url" to null, "date" to "2026-0${i + 3}-12", "isFresh" to (i != 1 || critics > 80))
            }
        )
    }

    private fun providers(id: String): JsonObject {
        val all = listOf(
            o("provider_id" to 8, "provider_name" to "Netflix", "logo_path" to "/pbpMk2JmcoNnQwx5JGpXngfoWtp.jpg", "display_priority" to 1, "link" to "https://www.netflix.com"),
            o("provider_id" to 119, "provider_name" to "Amazon Prime Video", "logo_path" to "/emthp39XA2YScoYL1p0sdbAH2WA.jpg", "display_priority" to 2, "link" to "https://www.primevideo.com"),
            o("provider_id" to 337, "provider_name" to "Disney Plus", "logo_path" to "/7rwgEs15tFwyR9NPQ5vpzxTj19Q.jpg", "display_priority" to 3, "link" to "https://www.disneyplus.com"),
            o("provider_id" to 1899, "provider_name" to "Max", "logo_path" to "/6Q3ZYUNA9Hsgj6iWnVsw2gR5V6z.jpg", "display_priority" to 4, "link" to "https://www.max.com")
        )
        val h = abs(id.hashCode())
        val flat = listOf(all[h % 4], all[(h / 4 + 1) % 4]).distinctBy { it.int("provider_id") }
        val rent = listOf(o("provider_id" to 2, "provider_name" to "Apple TV", "logo_path" to "/peURlLlr8jggOwK53fJ5wdQl05y.jpg", "display_priority" to 5, "price" to "3.99", "currency" to "USD", "formattedPrice" to "$3.99"),
            o("provider_id" to 3, "provider_name" to "Google Play Movies", "logo_path" to "/tbEdFQDwx5LEVr8WpSeXQSIirVq.jpg", "display_priority" to 6, "price" to "3.99", "currency" to "USD", "formattedPrice" to "$3.99"))
        val buy = listOf(o("provider_id" to 2, "provider_name" to "Apple TV", "logo_path" to "/peURlLlr8jggOwK53fJ5wdQl05y.jpg", "display_priority" to 5, "price" to "14.99", "currency" to "USD", "formattedPrice" to "$14.99"))
        val link = "https://www.themoviedb.org/movie/$id/watch"
        return o("flatrate" to flat, "rent" to rent, "buy" to buy, "link" to link,
            "allRegions" to mapOf("US" to o("link" to link, "flatrate" to flat, "rent" to rent, "buy" to buy), "FR" to o("link" to link, "flatrate" to flat.take(1), "rent" to rent, "buy" to buy)))
    }

    private fun videos(m: JsonObject?): JsonObject {
        val k = m?.str("trailerKey") ?: return o("videos" to emptyList<Any>(), "trailers" to emptyList<Any>(), "teasers" to emptyList<Any>(), "mainTrailer" to null)
        val v = o("id" to "v-$k", "key" to k, "name" to "${m.str("title")} | Official Trailer", "site" to "YouTube", "type" to "Trailer", "size" to 1080, "official" to true,
            "publishedAt" to m.str("releaseDate") + "T00:00:00.000Z", "youtubeUrl" to "https://www.youtube.com/watch?v=$k", "thumbnailUrl" to "https://i.ytimg.com/vi/$k/hqdefault.jpg")
        return o("videos" to listOf(v), "trailers" to listOf(v), "teasers" to emptyList<Any>(), "mainTrailer" to v)
    }

    private fun people(): List<Pair<String, String>> =
        (movies.flatMap { it.strList("actors") }.map { it to "Acting" } + movies.mapNotNull { it.str("director") }.map { it to "Directing" }).distinctBy { it.first }

    private fun personId(name: String): Int {
        var h = 0
        for (ch in name) h = (h * 31 + ch.code) and 0x7FFFFFFF
        return abs(h) % 900000 + 100000
    }

    private fun actorDetails(nameOrQuery: String): JsonObject {
        val q = nameOrQuery.lowercase()
        val name = people().map { it.first }.firstOrNull { it.lowercase() == q } ?: people().map { it.first }.firstOrNull { it.lowercase().contains(q) } ?: "Leonardo DiCaprio"
        val films = movies.filter { name in it.strList("actors") || it.str("director") == name }
        val genres = films.flatMap { it.strList("genre") }.groupingBy { it }.eachCount().entries.sortedByDescending { it.value }
        val total = genres.sumOf { it.value }.coerceAtLeast(1)
        val directing = films.all { it.str("director") == name }
        val decades = films.groupBy { "${(it.int("year") / 10) * 10}s" }.entries.sortedBy { it.key }
        return o(
            "id" to personId(name), "name" to name,
            "biography" to "$name is known for ${films.take(3).joinToString(", ") { it.str("title")!! }}. " + if (directing) "A filmmaker with a distinctive voice and a long list of acclaimed films." else "An actor celebrated for committed, memorable performances across genres.",
            "birthday" to "19${60 + personId(name) % 35}-0${1 + personId(name) % 9}-1${personId(name) % 9}", "deathday" to null,
            "placeOfBirth" to listOf("Los Angeles, California, USA", "London, England, UK", "New York City, USA", "Paris, France", "Toronto, Canada")[personId(name) % 5],
            "knownForDepartment" to if (directing) "Directing" else "Acting", "profilePath" to null, "profileUrl" to null,
            "popularity" to 20.0 + (personId(name) % 400) / 10.0, "gender" to 0, "alsoKnownAs" to emptyList<String>(),
            "totalMovies" to films.size + 12, "averageRating" to String.format(Locale.US, "%.1f", films.map { it.dbl("rating") }.average().takeIf { !it.isNaN() } ?: 7.5),
            "topGenres" to genres.take(3).map { it.key }, "profileImages" to emptyList<Any>(),
            "recentMovies" to films.sortedByDescending { it.str("releaseDate") }.map { m ->
                val role = m.arr("cast").map { it.asJsonObject }.firstOrNull { it.str("name") == name }?.str("character") ?: "Director"
                o("id" to m.str("id"), "title" to m.str("title"), "character" to role, "releaseDate" to m.str("releaseDate"), "posterPath" to posterPath(m), "posterUrl" to m.str("posterUrl"), "rating" to m.dbl("rating"))
            },
            "genreDistribution" to genres.map { o("genre" to it.key, "count" to it.value, "percentage" to Math.round(it.value * 1000.0 / total) / 10.0) },
            "decadeStats" to decades.map { (d, fs) ->
                o("decade" to d, "movieCount" to fs.size, "averageRating" to Math.round(fs.map { it.dbl("rating") }.average() * 10) / 10.0,
                    "topGenre" to fs.flatMap { it.strList("genre") }.groupingBy { it }.eachCount().maxByOrNull { it.value }?.key, "bestMovie" to fs.maxByOrNull { it.dbl("rating") }?.str("title"))
            }
        )
    }

    private fun rumors(): List<JsonObject> = seed.arr("rumors").mapIndexed { i, r ->
        val j = r.asJsonObject
        val actor = j.str("actor")!!
        val film = movies.firstOrNull { actor in it.strList("actors") }
        o("id" to "rumor-$i", "actorId" to personId(actor), "actorName" to actor, "actorProfileUrl" to null, "type" to j.str("type"), "title" to j.str("title"),
            "content" to j.str("content"), "imageUrl" to film?.str("backdropUrl"), "date" to "2026-10-${10 + i}", "source" to "TMDB", "verified" to (i % 2 == 0))
    }

    private fun withProduction(m: JsonObject) = o(
        "id" to m.str("id"), "title" to m.str("title"), "synopsis" to m.str("synopsis"), "genre" to m.arr("genre"), "duration" to m.int("duration"),
        "releaseDate" to m.str("releaseDate"), "posterUrl" to m.str("posterUrl"), "backdropUrl" to m.str("backdropUrl"), "rating" to m.dbl("rating"),
        "actors" to m.arr("actors"), "director" to m.str("director"), "tmdbId" to m.int("tmdbId"),
        "productionCompanies" to listOf(m.obj("company").let { c -> o("id" to c.int("id"), "name" to c.str("name"), "logoUrl" to null) }),
        "writers" to listOf(m.obj("writer"))
    )

    private fun constellation(center: JsonObject?, list: List<JsonObject>, type: String): JsonObject {
        val nodes = mutableListOf<JsonObject>()
        val links = mutableListOf<JsonObject>()
        val all = (listOfNotNull(center) + list).distinctBy { it.str("id") }
        all.forEachIndexed { i, m ->
            val isCenter = center != null && i == 0
            val angle = i * 2.0 * Math.PI / (all.size - if (center != null) 1 else 0).coerceAtLeast(1)
            val r = if (isCenter) 0.0 else 0.35 + (i % 3) * 0.05
            nodes += o("id" to m.str("id"), "title" to m.str("title"), "x" to 0.5 + r * cos(angle), "y" to 0.5 + r * sin(angle), "size" to if (isCenter) 1.0 else 0.4 + m.dbl("rating") / 20,
                "rating" to m.dbl("rating"), "posterUrl" to m.str("posterUrl"), "releaseDate" to m.str("releaseDate"), "isCenter" to isCenter)
            if (!isCenter && all.isNotEmpty()) links += o("source" to all[0].str("id"), "target" to m.str("id"), "strength" to 0.4 + (i % 5) / 10.0)
        }
        return o("nodes" to nodes, "links" to links, "type" to type)
    }

    private fun companyExploration(id: Int): JsonObject {
        val films = movies.filter { it.obj("company").int("id") == id }.ifEmpty { movies.filter { it.obj("company").str("name") == "Syncopy" } }
        val c = films.first().obj("company")
        return o("type" to "production_company", "id" to c.int("id"), "name" to c.str("name"), "logoUrl" to null,
            "description" to "${c.str("name")} produced ${films.joinToString(", ") { it.str("title")!! }}.", "headquarters" to "Los Angeles, California",
            "movies" to films.map { withProduction(it) }, "constellation" to constellation(null, films, "production_company"), "totalMovies" to films.size)
    }

    private fun writerExploration(id: Int): JsonObject {
        val films = movies.filter { it.obj("writer").int("id") == id }.ifEmpty { movies.filter { it.obj("writer").str("name") == "Christopher Nolan" } }
        val w = films.first().obj("writer")
        return o("type" to "writer", "id" to w.int("id"), "name" to w.str("name"), "profileUrl" to null,
            "biography" to "${w.str("name")} wrote ${films.joinToString(", ") { it.str("title")!! }}.",
            "movies" to films.map { withProduction(it) }, "constellation" to constellation(null, films, "writer"), "totalMovies" to films.size)
    }

    private fun cousins(id: String): JsonObject {
        val src = movieById[id] ?: movies.first()
        val company = src.obj("company")
        val writer = src.obj("writer")
        val list = movies.filter { it.str("id") != src.str("id") && (it.obj("company").int("id") == company.int("id") || it.obj("writer").int("id") == writer.int("id") || it.str("director") == src.str("director")) }
            .ifEmpty { movies.filter { it.str("id") != src.str("id") && it.strList("genre").any { g -> g in src.strList("genre") } }.take(4) }
        return o("sourceMovie" to withProduction(src), "primaryCompany" to o("id" to company.int("id"), "name" to company.str("name"), "logoUrl" to null),
            "primaryWriter" to writer, "cousins" to list.map { withProduction(it) }, "connectionStrength" to if (list.size > 2) "strong" else "moderate",
            "message" to "${list.size} films share a studio, writer or director with ${src.str("title")}.")
    }

    private fun universe(limit: Int): JsonObject {
        val list = released.sortedByDescending { it.dbl("rating") }.take(limit)
        val nodes = list.mapIndexed { i, m ->
            val a = i * 2.39996
            val r = 0.08 + 0.4 * Math.sqrt(i.toDouble() / list.size)
            o("id" to m.str("id"), "title" to m.str("title"), "x" to 0.5 + r * cos(a), "y" to 0.5 + r * sin(a), "size" to 0.3 + m.dbl("rating") / 15, "rating" to m.dbl("rating"),
                "posterUrl" to m.str("posterUrl"), "releaseDate" to m.str("releaseDate"), "genres" to m.arr("genre"), "year" to m.int("year"))
        }
        val links = mutableListOf<JsonObject>()
        for (i in list.indices) for (j in i + 1 until list.size) {
            val shared = list[i].strList("genre").intersect(list[j].strList("genre").toSet())
            if (shared.size >= 2 || list[i].str("director") == list[j].str("director")) links += o("source" to list[i].str("id"), "target" to list[j].str("id"),
                "type" to if (list[i].str("director") == list[j].str("director")) "director" else "genre", "strength" to 0.2 + shared.size * 0.15, "sharedGenres" to shared.toList())
        }
        val clusters = list.flatMap { m -> m.strList("genre").map { it to m.str("id")!! } }.groupBy({ it.first }, { it.second })
            .map { (g, ids) -> o("genre" to g, "movieIds" to ids, "size" to ids.size) }.sortedByDescending { it.int("size") }
        return o("nodes" to nodes, "links" to links.take(120), "clusters" to clusters,
            "stats" to o("totalMovies" to list.size, "averageRating" to Math.round(list.map { it.dbl("rating") }.average() * 10) / 10.0, "yearRange" to o("min" to list.minOf { it.int("year") }, "max" to list.maxOf { it.int("year") })))
    }

    private fun visionAnalyze(type: String): JsonObject {
        val (genres, mood, elements, palette, picks, text) = when (type) {
            "actor" -> VisionPreset(listOf("Science Fiction", "Thriller"), "Intense", listOf("Leonardo DiCaprio", "Suit", "Rain"), listOf("#1B2A41", "#3A506B", "#C9D6DF"),
                listOf("27205", "872585", "155"), "This looks like Leonardo DiCaprio. Here are films with a similar mood.")
            "movie" -> VisionPreset(listOf("Science Fiction", "Adventure"), "Epic", listOf("Desert", "Sunset", "Lone figure"), listOf("#5A3A1A", "#D9A05B", "#F2E3C6"),
                listOf("438631", "693134", "76341"), "The frame looks like a scene from Dune: vast desert, warm light and a lone figure.")
            else -> VisionPreset(listOf("Drama", "Romance"), "Dreamy", listOf("City lights", "Night", "Warm colors"), listOf("#2A2A5A", "#E07A5F", "#F2CC8F"),
                listOf("313369", "496243", "129"), "Warm night lights and soft colors: a dreamy, romantic ambiance.")
        }
        val result = o("genres" to genres, "mood" to mood, "confidence" to 93, "detectedElements" to elements, "colorPalette" to palette,
            "recommendedMovies" to picks.map { movie(it) }, "analysisText" to text, "timestamp" to iso())
        visionHistory.add(0, o("_id" to nextId("vision"), "userId" to myId, "imageThumbnail" to (movieById[picks[0]]?.str("posterUrl") ?: ""), "result" to result, "timestamp" to iso()))
        return result
    }

    private data class VisionPreset(val a: List<String>, val b: String, val c: List<String>, val d: List<String>, val e: List<String>, val f: String)

    private fun leaderboard(mode: String?): List<JsonObject> {
        val mine = scores.filter { mode == null || it.str("gameMode") == mode }
        val myScore = if (mode == null) myTotal() else mine.sumOf { it.int("totalScore") }
        val rows = seed.arr("leaderboard").map { it.asJsonObject }.map { l ->
            val s = if (mode == null) l.int("totalScore") else l.int("totalScore") / 3
            Triple(l.str("userId")!!, l.str("username")!!, s) to l.int("gamesPlayed")
        } + (Triple(myId, me.str("username")!!, myScore) to mine.size)
        return rows.sortedByDescending { it.first.third }.mapIndexed { i, (t, games) ->
            o("userId" to t.first, "username" to t.second, "totalScore" to t.third, "rank" to i + 1, "avatarUrl" to null, "gamesPlayed" to games)
        }
    }

    private fun myTotal() = 1200 + scores.sumOf { it.int("totalScore") }

    private fun level() = 1 + xp / 200

    private fun achievement(id: String) = seed.arr("achievements").map { it.asJsonObject }.firstOrNull { it.str("id") == id }

    private fun badge(id: String) = seed.arr("badges").map { it.asJsonObject }.firstOrNull { it.str("id") == id }

    private fun cards(): List<JsonObject> {
        val rar = seed.arr("rarity").map { it.asString }
        return seed.arr("sets").flatMap { s ->
            val set = s.asJsonObject
            set.arr("movieIds").mapIndexed { i, idEl ->
                val m = movie(idEl.asInt.toString())
                o("id" to "card-" + m.str("id"), "title" to m.str("title"), "imageUrl" to m.str("posterUrl"), "rarity" to rar[i % rar.size], "collectionSetId" to set.str("id"),
                    "type" to listOf("MOVIE_POSTER", "SCENE", "CHARACTER")[i % 3])
            }
        }
    }

    private fun dropCard(): JsonObject? {
        val owned = ownedCards.map { it.str("cardId") }.toSet()
        val c = cards().firstOrNull { it.str("id") !in owned } ?: return null
        ownedCards += o("cardId" to c.str("id"), "acquiredAt" to iso(), "isNew" to true)
        return c
    }

    private fun collection() = seed.arr("sets").map { s ->
        val set = s.asJsonObject
        val cs = cards().filter { it.str("collectionSetId") == set.str("id") }
        o("id" to set.str("id"), "name" to set.str("name"), "cardIds" to cs.map { it.str("id") }, "completionReward" to o("badgeId" to set.str("badgeId"), "xp" to 500), "cards" to cs)
    }

    private fun gamificationProfile() = o(
        "stats" to o("xp" to xp, "level" to level()), "equippedBadge" to badge(equippedBadge),
        "badges" to ownedBadges.mapNotNull { badge(it) }, "achievements" to unlockedAchievements.mapNotNull { achievement(it) },
        "collectionCards" to ownedCards, "collectionCount" to ownedCards.size
    )

    private fun newMatch(r: Req, isPrivate: Boolean): JsonObject {
        val cat = (r.b("category") ?: "general").lowercase()
        val pool = (seed.obj("emoji").arr(cat).takeIf { it.size() > 0 } ?: seed.obj("emoji").arr("general")).map { it.asJsonObject }
        val rounds = (r.body.intOrNull("rounds") ?: 5).coerceIn(1, pool.size)
        val id = nextId("match")
        val m = o(
            "matchId" to id, "player1Id" to myId, "player1Name" to (r.b("userName") ?: me.str("username")), "player1Score" to 0,
            "player2Id" to null, "player2Name" to null, "player2Score" to 0, "currentRound" to 0, "totalRounds" to rounds, "status" to "waiting", "polls" to 0,
            "questions" to rotate(pool, id).take(rounds), "player1Answers" to JsonArray(), "player2Answers" to JsonArray(), "winnerId" to null,
            "isPrivate" to isPrivate, "joinCode" to if (isPrivate) (r.b("joinCode") ?: "MOVIQ7") else null
        )
        matches[id] = m
        return matchView(m)
    }

    private fun matchView(m: JsonObject) = m.deepCopy()

    private fun page(list: List<JsonObject>, page: Int, limit: Int): JsonObject {
        val pages = ((list.size + limit - 1) / limit).coerceAtLeast(1)
        return o("data" to list.drop((page - 1) * limit).take(limit), "nextCursor" to null, "hasMore" to (page < pages), "total" to list.size, "page" to page, "limit" to limit, "totalPages" to pages)
    }

    private fun findPost(id: String) = posts.firstOrNull { it.str("_id") == id }
    private fun findComment(id: String) = comments.values.flatten().firstOrNull { it.str("_id") == id }
    private fun findReply(id: String) = replies.values.flatten().firstOrNull { it.str("_id") == id }

    private fun bumpComments(postId: String?, d: Int) {
        findPost(postId ?: return)?.let { it.addProperty("comments_count", (it.int("comments_count") + d).coerceAtLeast(0)) }
    }

    private fun addComment(postId: String, userId: String, content: String, at: String, likes: Int): JsonObject {
        val c = o("_id" to nextId("comment"), "user" to (users[userId] ?: me), "post" to postId, "content" to content, "likes_count" to likes,
            "replies_count" to 0, "createdAt" to at, "updatedAt" to at, "isLikedByCurrentUser" to false)
        comments.getOrPut(postId) { mutableListOf() }.add(c)
        bumpComments(postId, 1)
        return c
    }

    private fun addReply(commentId: String, postId: String, userId: String, content: String): JsonObject {
        val rep = o("_id" to nextId("reply"), "user" to (users[userId] ?: me), "comment" to commentId, "post" to postId, "content" to content,
            "likes_count" to 0, "createdAt" to iso(), "updatedAt" to iso(), "isLikedByCurrentUser" to false)
        replies.getOrPut(commentId) { mutableListOf() }.add(rep)
        findComment(commentId)?.let { it.addProperty("replies_count", it.int("replies_count") + 1) }
        return rep
    }

    private fun toggleLike(set: MutableSet<String>, id: String, like: Boolean, find: (String) -> JsonObject?) {
        val target = find(id) ?: return
        if (like && set.add(id)) target.addProperty("likes_count", target.int("likes_count") + 1)
        if (!like && set.remove(id)) target.addProperty("likes_count", (target.int("likes_count") - 1).coerceAtLeast(0))
    }

    private fun postView(p: JsonObject): JsonObject {
        val c = p.deepCopy()
        c.addProperty("isLikedByCurrentUser", p.str("_id") in likedPosts)
        if (p.str("userId") == myId) c.add("user", me)
        return c
    }

    private fun commentView(cm: JsonObject): JsonObject { val c = cm.deepCopy(); c.addProperty("isLikedByCurrentUser", cm.str("_id") in likedComments); return c }
    private fun replyView(rp: JsonObject): JsonObject { val c = rp.deepCopy(); c.addProperty("isLikedByCurrentUser", rp.str("_id") in likedReplies); return c }

    private fun articles(): List<JsonObject> = seed.arr("articles").mapIndexed { i, a ->
        val j = a.asJsonObject
        val m = movie(j.int("movieId").toString())
        val text = "${m.str("title")} keeps coming up in every conversation about modern cinema. ${m.str("synopsis")}\n\n" +
            "Directed by ${m.str("director")} and starring ${m.strList("actors").take(2).joinToString(" and ")}, the film is rated ${m.dbl("rating")}/10 by MOVIQ users. " +
            "Crews we spoke to keep returning to the same idea: constraints breed creativity, and audiences can feel the difference on the big screen.\n\n" +
            "What's next? Studios are paying attention, and fans are already debating what this means for the next wave of ${m.strList("genre").first().lowercase()} films."
        o("_id" to j.str("id"), "title" to j.str("title"), "link" to "https://moviq.app/news/" + j.str("id"), "image" to m.str("backdropUrl"),
            "author" to j.str("author"), "publishedAt" to "2026-10-${15 - i}T09:00:00.000Z", "text" to text)
    }

    private fun quoteSearch(input: String): JsonObject {
        val words = input.lowercase().replace(Regex("[^a-z0-9' ]"), " ").split(" ").filter { it.length > 1 }.toSet()
        val ranked = seed.arr("quotes").map { it.asJsonObject }.map { q ->
            val qw = q.str("line")!!.split(" ").toSet()
            val overlap = if (words.isEmpty()) 0.0 else words.count { it in qw }.toDouble() / maxOf(words.size, qw.size)
            q to overlap
        }.sortedByDescending { it.second }
        fun item(q: JsonObject, conf: Double) = o(
            "videoUrl" to "https://www.youtube.com/watch?v=" + q.str("video"), "timestamp" to q.str("timestamp"),
            "title" to "${q.str("title")} — “${q.str("line")!!.replaceFirstChar { it.uppercase() }}”", "thumbnailUrl" to "https://i.ytimg.com/vi/${q.str("video")}/hqdefault.jpg",
            "confidence" to Math.round(conf * 100).toDouble(), "reasoning" to "Said by ${q.str("speaker")} at ${q.str("timestamp")}. Matched ${Math.round(conf * 100)}% of your words with the subtitles."
        )
        val best = ranked.first()
        return if (best.second < 0.2) o("winner" to null, "others" to ranked.take(3).map { item(it.first, 0.1 + it.second) })
        else o("winner" to item(best.first, 0.55 + best.second * 0.44), "others" to ranked.drop(1).take(3).filter { it.second > 0 }.map { item(it.first, 0.1 + it.second * 0.5) })
    }

    private fun template(id: String) = seed.arr("memeTemplates").map { it.asJsonObject }.firstOrNull { it.str("id") == id }

    private fun aiCaptions(tmdbId: Int?, templateId: String?, tone: String?): JsonObject {
        val m = movies.firstOrNull { it.int("tmdbId") == tmdbId }
        val title = m?.str("title") ?: shows.firstOrNull { it.str("id")?.toIntOrNull() == tmdbId }?.str("name") ?: "this movie"
        val boxes = template(templateId ?: "")?.int("box_count") ?: 2
        val lines = when ((tone ?: "funny").lowercase()) {
            "sarcastic" -> listOf("Me pretending I understood $title", "The ending of $title", "My brain at 2am")
            "wholesome" -> listOf("Watching $title with friends", "Everyone crying at the same scene", "Best night ever")
            else -> listOf("Watching $title for the 'plot'", "Rewatching $title for the 10th time", "Me")
        }
        val c = JsonObject()
        for (i in 0 until boxes) c.addProperty("text$i", lines[i % lines.size])
        return c
    }

    private fun createMeme(b: JsonObject, captions: JsonObject, method: String): JsonObject {
        val tmdb = b.intOrNull("tmdbId") ?: 27205
        val t = template(b.str("templateId") ?: "") ?: template("181913649")!!
        val m = movies.firstOrNull { it.int("tmdbId") == tmdb }
        val meme = o(
            "_id" to nextId("meme"), "userId" to myId, "tmdbId" to tmdb, "tmdbType" to (b.str("tmdbType") ?: "movie"), "title" to (b.str("title") ?: m?.str("title") ?: "Movie"),
            "posterPath" to (b.str("posterPath") ?: m?.let { posterPath(it) }), "templateId" to t.str("id"), "templateName" to (b.str("templateName") ?: t.str("name")),
            "captions" to captions, "memeUrl" to (b.str("memeUrl") ?: t.str("url")), "creationMethod" to method, "isPublic" to (if (b.has("isPublic")) b.bool("isPublic") else true),
            "likes" to 0, "shares" to 0, "createdAt" to iso(), "updatedAt" to iso()
        )
        memes.add(0, meme)
        return meme
    }

    private fun youtube(name: String, kind: String): List<JsonObject> {
        val m = movies.firstOrNull { it.str("title").equals(name, true) } ?: movies.firstOrNull { name.isNotBlank() && it.str("title")!!.lowercase().contains(name.lowercase()) }
        val key = m?.str("trailerKey") ?: "zSWdZVtXT7E"
        val title = m?.str("title") ?: name.ifBlank { "Interstellar" }
        val channels = if (kind == "recap") listOf("Recap Rewind", "Previously On", "Series Explained") else listOf("Cinema Reviews", "Film Theory Lab", "The Critic's Corner")
        return channels.mapIndexed { i, ch ->
            o("videoId" to key, "url" to "https://www.youtube.com/watch?v=$key", "title" to if (kind == "recap") "$title — Full Recap (Part ${i + 1})" else "$title — ${listOf("Review", "Ending Explained", "Is It Worth It?")[i]}",
                "channel_name" to ch, "description" to "A ${if (kind == "recap") "spoiler-filled recap" else "review"} of $title by $ch.",
                "embedUrl" to "https://www.youtube.com/embed/$key", "thumbnailUrl" to "https://i.ytimg.com/vi/$key/hqdefault.jpg")
        }
    }

    private fun events(): List<JsonObject> = seed.arr("events").map { e ->
        val c = e.asJsonObject.deepCopy()
        c.add("logoUrl", JsonNull.INSTANCE)
        val banner = mapOf("e1" to "872585", "e2" to "693134", "e3" to "496243")[c.str("_id")]
        c.addProperty("bannerUrl", banner?.let { movieById[it]?.str("backdropUrl") })
        val mine = predictions[c.str("_id")]?.size ?: 0
        c.addProperty("totalPredictions", c.int("totalPredictions") + mine)
        c
    }

    private fun statusMatches(e: JsonObject, status: String): Boolean {
        val s = e.str("status")
        return when (status.uppercase()) {
            "UPCOMING" -> s == "À venir"; "ONGOING" -> s == "En cours"; "FINISHED" -> s == "Terminé"; else -> true
        }
    }

    private fun categoriesFor(eventId: String): List<JsonObject> {
        val src = if (eventId == "e3") seed.arr("cannes") else seed.arr("categories")
        return src.mapIndexed { i, c ->
            val j = c.asJsonObject
            o("_id" to "$eventId-c$i", "eventId" to eventId, "type" to j.str("type"), "name" to j.str("name"), "description" to "Who will win ${j.str("name")}?", "pointsValue" to j.int("points"))
        }
    }

    private fun nominationsFor(eventId: String, categoryId: String): List<JsonObject> {
        val idx = categoryId.substringAfterLast("-c").toIntOrNull() ?: 0
        val src = if (eventId == "e3") seed.arr("cannes") else seed.arr("categories")
        val cat = src.get(idx.coerceIn(0, src.size() - 1)).asJsonObject
        val myPick = predictions[eventId]?.get(categoryId)?.str("nominationId")
        return cat.arr("nominees").mapIndexed { i, n ->
            val j = n.asJsonObject
            val m = movie(j.int("movieId").toString())
            o("_id" to "$categoryId-n$i", "eventId" to eventId, "categoryId" to categoryId, "nomineeName" to j.str("name"), "movieId" to m.str("id"),
                "movieData" to o("id" to m.str("id"), "title" to m.str("title"), "posterUrl" to m.str("posterUrl"), "tmdbId" to m.int("tmdbId")),
                "isWinner" to j.bool("winner"), "predictionCount" to 300 - i * 55 + if (myPick == "$categoryId-n$i") 1 else 0)
        }
    }

    private fun userPredictions(eventId: String): JsonObject {
        val list = predictions[eventId]?.values?.toList() ?: emptyList()
        val scored = list.map { p ->
            if (eventId != "e3") p else {
                val win = nominationsFor(eventId, p.str("categoryId")!!).firstOrNull { it.bool("isWinner") }?.str("_id")
                val c = p.deepCopy(); val ok = win == p.str("nominationId"); c.addProperty("isCorrect", ok); c.addProperty("pointsEarned", if (ok) 20 else 0); c
            }
        }
        val pts = scored.sumOf { it.int("pointsEarned") }
        return o("predictions" to scored, "totalPoints" to pts, "correctPredictions" to scored.count { it.bool("isCorrect") }, "totalPredictions" to scored.size, "rank" to if (scored.isEmpty()) 0 else 3)
    }

    private fun participation(eventId: String): JsonObject {
        val up = userPredictions(eventId)
        return o("_id" to "part-$eventId", "userId" to myId, "eventId" to eventId, "totalPoints" to up.int("totalPoints") + (predictions[eventId]?.size ?: 0) * 10,
            "correctPredictions" to up.int("correctPredictions"), "totalPredictions" to up.int("totalPredictions"), "rank" to if (up.int("totalPredictions") > 0) 3 else 0,
            "earnedBadges" to if (up.int("totalPredictions") >= 3) listOf("b1") else emptyList<String>(), "joinedAt" to if (up.int("totalPredictions") > 0) "2026-10-05T10:00:00.000Z" else null)
    }

    private fun insights(): JsonObject {
        val liked = swipes.filter { it.second == "like" }.mapNotNull { movieById[it.first] }
        val disliked = swipes.count { it.second == "dislike" }
        val genres = liked.flatMap { it.strList("genre") }.groupingBy { it }.eachCount().entries.sortedByDescending { it.value }.map { it.key }.ifEmpty { listOf("Science Fiction", "Drama") }
        val avg = liked.map { it.dbl("rating") }.average().takeIf { !it.isNaN() } ?: 7.8
        val avgDur = liked.map { it.int("duration") }.average().takeIf { !it.isNaN() } ?: 130.0
        val eras = liked.map { "${(it.int("year") / 10) * 10}s" }.groupingBy { it }.eachCount().entries.sortedByDescending { it.value }.map { it.key }.take(2)
        val profile = when (genres.first()) {
            "Science Fiction" -> "The Mind-Bender: you chase ambitious ideas that stay with you after the credits."
            "Animation", "Family" -> "The Dreamer: you love warm, imaginative stories with big hearts."
            "Crime", "Thriller" -> "The Detective: you want tension, twists and morally grey characters."
            "Comedy" -> "The Feel-Good Fan: you pick films that make the room laugh."
            else -> "The Storyteller: you value strong characters and emotional journeys."
        }
        return o(
            "preferredGenres" to genres.take(3), "preferredThemes" to listOf("Identity", "Time", "Ambition"), "preferredTone" to if ("Comedy" in genres.take(2)) "light" else "dark",
            "preferredDuration" to if (avgDur > 140) "long" else if (avgDur < 105) "short" else "medium", "preferredRating" to if (avg > 8) "high" else "any",
            "preferredEra" to eras.ifEmpty { listOf("2010s") }, "personalityProfile" to profile,
            "recommendations" to released.filter { m -> m.strList("genre").any { it in genres.take(2) } && liked.none { it.str("id") == m.str("id") } }.take(3).map { it.str("title") },
            "analysisReasoning" to "You liked ${liked.size} of ${swipes.size} picks. ${genres.first()} films were your most consistent likes, with an average rating of ${String.format(Locale.US, "%.1f", avg)}.",
            "keyObservations" to listOf("Strong preference for ${genres.first().lowercase()} stories", "Average liked runtime: ${avgDur.toInt()} minutes", "You skipped $disliked pick${if (disliked == 1) "" else "s"}"),
            "confidenceScores" to o("genres" to (60 + liked.size * 6).coerceAtMost(96), "themes" to (55 + liked.size * 5).coerceAtMost(92), "tone" to (50 + liked.size * 5).coerceAtMost(90), "overall" to (58 + liked.size * 5).coerceAtMost(94)),
            "dataPoints" to o("totalSwipes" to swipes.size, "likes" to liked.size, "dislikes" to disliked, "averageRating" to Math.round(avg * 10) / 10.0, "mostLikedGenre" to genres.first())
        )
    }

    private fun whatIfScene(s: JsonObject, stepOverride: Int? = null): JsonObject {
        val show = s.str("showName")!!
        val prompt = s.str("prompt")!!.trim().removeSuffix("?")
        val step = stepOverride ?: s.int("step")
        val path = s.str("path")!!
        val id = s.str("whatIfId")!!
        val last = path.lastOrNull() ?: 'a'
        val (title, scene, choices) = when (step) {
            0 -> Triple("The Turning Point",
                "In this version of $show, ${prompt.replaceFirst(Regex("(?i)^what if\\s*"), "").replaceFirstChar { it.lowercase() }}. The familiar story bends: an ally now hesitates, an enemy sees an opening, and the hero has to decide who to trust before nightfall.",
                listOf("Trust the old ally", "Confront the enemy head-on", "Disappear and plan in secret"))
            1 -> Triple(when (last) { 'a' -> "An Uneasy Alliance"; 'b' -> "Face to Face"; else -> "Into the Shadows" },
                when (last) {
                    'a' -> "The ally keeps their word, but asks for something in return: a secret the hero swore never to reveal. Rumors spread across $show's world that the two are planning something big."
                    'b' -> "The confrontation is loud and public. Nobody wins outright, but the enemy reveals a plan that changes the stakes for everyone in $show."
                    else -> "Gone from sight, the hero watches events unfold from a distance and learns who stayed loyal. A coded message arrives with a single line: 'We know where you are.'"
                },
                listOf("Reveal the secret", "Set a trap", "Ask for help from an unlikely friend"))
            else -> Triple("A New Ending",
                when (last) {
                    'a' -> "The truth comes out, and it heals more than it hurts. The story of $show ends differently: quieter, kinder, and with everyone still standing."
                    'b' -> "The trap works perfectly, until it doesn't. In the chaos, the hero chooses mercy, and that single choice rewrites the legend of $show."
                    else -> "The unlikely friend turns the tide. Years later, people still argue about whether this ending is better than the original, which is exactly the point."
                }, emptyList())
        }
        val ended = step >= 2
        val ids = listOf("a", "b", "c")
        val base = "https://moviq-api.fly.dev/demo/whatif/$id/$step"
        return o(
            "whatIfId" to id, "title" to "$show: $title", "scene" to scene,
            "audio" to o("narration" to "$base/narration", "choices" to o("a" to "$base/a", "b" to "$base/b", "c" to "$base/c")),
            "choices" to choices.mapIndexed { i, c -> o("id" to ids[i], "text" to c, "previewLine" to "“$c…”", "consequence" to listOf("Builds trust, costs a secret", "Raises the stakes", "Buys time, risks isolation")[i]) },
            "isEnded" to ended
        )
    }

    private fun cineTalkView(c: JsonObject) = o(
        "id" to c.str("id"), "name" to c.str("name"), "movie" to c.str("movie"), "avatarUrl" to avatarUrl(c.str("name")!!), "greeting" to c.str("greeting"),
        "role" to c.str("role"), "character" to c.str("character"), "movieTitle" to c.str("movieTitle")
    )

    private fun personaReply(name: String, media: String, message: String): String {
        val m = message.lowercase()
        return when {
            m.contains("hello") || m.contains("hi ") || m == "hi" || m.contains("hey") -> "Hey! It's $name. What do you want to know about $media?"
            m.contains("who are you") -> "I'm $name, from $media. Ask me anything."
            m.contains("favorite") || m.contains("favourite") -> "My favorite moment in $media? The one where everything could have gone wrong, and didn't."
            m.contains("secret") -> "A secret? Fine. Not everything you saw in $media happened the way you think."
            m.contains("?") -> "Good question. In $media, the answer depends on who you ask, but I'd say trust your instincts."
            else -> "That's very $name of you to say. In $media we'd call that the start of a great story."
        }
    }

    private fun cineEar(): JsonObject {
        val m = movie("157336")
        return o("success" to true, "confidence" to 0.96, "type" to "movie", "title" to m.str("title"), "year" to m.int("year"), "scene_type" to "Docking sequence",
            "actors_detected" to m.strList("actors").take(2),
            "audio_signature" to o("music_style" to "Organ-driven orchestral score (Hans Zimmer)", "dominant_emotion" to "Awe", "environment" to "Space station"),
            "psychological_impact" to "Rising organ chords and the ticking motif build unbearable tension, then release it in silence.",
            "recommendations" to o("similar" to listOf("Arrival", "Blade Runner 2049", "Dune"), "opposite" to listOf("Barbie", "Shrek"), "hidden_gem" to "Moon (2009)"),
            "blind_mode_question" to "Which planet did the Endurance crew visit first?", "social_message" to "I just identified Interstellar from 10 seconds of audio with MOVIQ Ciné-Ear 🎧",
            "transcription" to "Do not go gentle into that good night.")
    }

    // ================================================================ utilities
    private fun nextId(prefix: String) = "$prefix-${++counter}"

    private fun iso(t: Long = now()): String {
        val f = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        f.timeZone = TimeZone.getTimeZone("UTC")
        return f.format(Date(t))
    }

    private fun <T> rotate(list: List<T>, key: String): List<T> {
        if (list.isEmpty()) return list
        val start = abs(key.hashCode() + counter++) % list.size
        return list.drop(start) + list.take(start)
    }

    private fun normalize(s: String) = s.lowercase().replace("&", "and").filter { it.isLetterOrDigit() }.removePrefix("the")

    private fun fuzzyEquals(a: String, b: String): Boolean {
        val x = normalize(a); val y = normalize(b)
        if (x.isEmpty() || y.isEmpty()) return false
        return x == y || (x.length >= 4 && y.startsWith(x) && x.length >= y.length * 0.6) || similarity(a, b) >= 0.85
    }

    private fun similarity(a: String, b: String): Double {
        val x = normalize(a); val y = normalize(b)
        if (x.isEmpty() || y.isEmpty()) return 0.0
        val d = Array(x.length + 1) { IntArray(y.length + 1) }
        for (i in 0..x.length) d[i][0] = i
        for (j in 0..y.length) d[0][j] = j
        for (i in 1..x.length) for (j in 1..y.length) d[i][j] = minOf(d[i - 1][j] + 1, d[i][j - 1] + 1, d[i - 1][j - 1] + if (x[i - 1] == y[j - 1]) 0 else 1)
        return 1.0 - d[x.length][y.length].toDouble() / maxOf(x.length, y.length)
    }

    private fun dec(s: String) = try { URLDecoder.decode(s, "UTF-8") } catch (e: Exception) { s }

    private fun el(v: Any?): JsonElement = when (v) {
        null -> JsonNull.INSTANCE
        is JsonElement -> v
        is Map<*, *> -> JsonObject().also { j -> v.forEach { (k, x) -> j.add(k.toString(), el(x)) } }
        is Iterable<*> -> JsonArray().also { a -> v.forEach { a.add(el(it)) } }
        is Pair<*, *> -> JsonArray().also { a -> a.add(el(v.first)); a.add(el(v.second)) }
        else -> gson.toJsonTree(v)
    }

    private fun o(vararg p: Pair<String, Any?>): JsonObject { val j = JsonObject(); for ((k, v) in p) j.add(k, el(v)); return j }
}

// ---------------------------------------------------------------- JsonObject helpers
internal fun JsonObject.str(k: String): String? = get(k)?.takeIf { !it.isJsonNull && it.isJsonPrimitive }?.asString
internal fun JsonObject.int(k: String): Int = intOrNull(k) ?: 0
internal fun JsonObject.intOrNull(k: String): Int? = try { get(k)?.takeIf { !it.isJsonNull && it.isJsonPrimitive }?.asDouble?.toInt() } catch (e: Exception) { null }
internal fun JsonObject.dbl(k: String): Double = dblOrNull(k) ?: 0.0
internal fun JsonObject.dblOrNull(k: String): Double? = try { get(k)?.takeIf { !it.isJsonNull && it.isJsonPrimitive }?.asDouble } catch (e: Exception) { null }
internal fun JsonObject.bool(k: String): Boolean = try { get(k)?.takeIf { !it.isJsonNull && it.isJsonPrimitive }?.asBoolean ?: false } catch (e: Exception) { false }
internal fun JsonObject.arr(k: String): JsonArray = get(k)?.takeIf { it.isJsonArray }?.asJsonArray ?: JsonArray()
internal fun JsonObject.obj(k: String): JsonObject = get(k)?.takeIf { it.isJsonObject }?.asJsonObject ?: JsonObject()
internal fun JsonObject.strList(k: String): List<String> = arr(k).mapNotNull { if (it.isJsonPrimitive) it.asString else null }
internal fun JsonObject?.strListOrNull(k: String): List<String>? = this?.get(k)?.takeIf { it.isJsonArray }?.asJsonArray?.mapNotNull { if (it.isJsonPrimitive) it.asString else null }
