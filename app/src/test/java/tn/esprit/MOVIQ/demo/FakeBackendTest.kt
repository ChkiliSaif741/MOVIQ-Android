package tn.esprit.MOVIQ.demo

import com.google.gson.GsonBuilder
import com.google.gson.TypeAdapter
import com.google.gson.reflect.TypeToken
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonWriter
import tn.esprit.MOVIQ.Models.*
import tn.esprit.MOVIQ.Models.Community.*
import tn.esprit.MOVIQ.Models.gamification.*
import tn.esprit.MOVIQ.services.*
import tn.esprit.MOVIQ.services.games.*
import tn.esprit.MOVIQ.ModelViews.Recommendation.*
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.lang.reflect.Type
import kotlin.reflect.full.memberProperties
import kotlin.reflect.jvm.isAccessible

val gson = GsonBuilder()
    .registerTypeAdapter(EventStatus::class.java, object : TypeAdapter<EventStatus>() {
        override fun write(out: JsonWriter, value: EventStatus?) { out.nullValue() }
        override fun read(r: JsonReader): EventStatus? = when (r.nextString()) { "À venir" -> EventStatus.UPCOMING; "En cours" -> EventStatus.ONGOING; "Terminé" -> EventStatus.FINISHED; else -> null }
    })
    .registerTypeAdapter(EventType::class.java, object : TypeAdapter<EventType>() {
        override fun write(out: JsonWriter, value: EventType?) { out.nullValue() }
        override fun read(r: JsonReader): EventType? = when (r.nextString()) {
            "Oscars" -> EventType.OSCARS; "Golden Globes" -> EventType.GOLDEN_GLOBES; "César" -> EventType.CESAR
            "Festival de Cannes" -> EventType.CANNES; "Mostra de Venise" -> EventType.VENICE; "Berlinale" -> EventType.BERLIN; else -> null }
    }).create()

// QuoteDetectorService's response classes are private; same shape here.
data class QuoteItem(val videoUrl: String, val timestamp: String, val title: String, val thumbnailUrl: String?, val confidence: Double, val reasoning: String? = null)
data class QuoteSearchResponse(val winner: QuoteItem?, val others: List<QuoteItem>?)

val problems = mutableListOf<String>()
var checks = 0
lateinit var be: FakeBackend

inline fun <reified T> t(): Type = object : TypeToken<T>() {}.type

fun walk(v: Any?, path: String) {
    when (v) {
        null, is Enum<*>, is String, is Number, is Boolean -> return
        is Collection<*> -> v.forEachIndexed { i, x -> walk(x, "$path[$i]") }
        is Map<*, *> -> v.forEach { (k, x) -> walk(x, "$path.$k") }
        else -> {
            val k = v::class
            if (!k.java.name.startsWith("tn.esprit")) return
            for (p in k.memberProperties) {
                val x = try { p.isAccessible = true; p.getter.call(v) } catch (e: Throwable) { continue }
                if (x == null && !p.returnType.isMarkedNullable) problems += "$path.${p.name} is null but required"
                else walk(x, "$path.${p.name}")
            }
        }
    }
}

fun call(method: String, path: String, type: Type?, body: String = "", query: Map<String, String> = emptyMap(), expect: Int? = null): Any? {
    checks++
    val res = be.handle(method, path, query, body)
    val label = "$method $path"
    if (res.status >= 400 && expect == null) { problems += "$label -> HTTP ${res.status}: ${res.body.take(150)}"; return null }
    if (expect != null && res.status != expect) problems += "$label -> HTTP ${res.status}, expected $expect"
    if (type == null || (expect != null && expect >= 400)) return res.body
    return try {
        val v: Any? = gson.fromJson(res.body, type)
        if (v == null) problems += "$label -> parsed null"
        walk(v, label)
        v
    } catch (e: Exception) {
        problems += "$label -> parse error ${e.message?.take(160)}"; null
    }
}

fun check(cond: Boolean, what: String) { checks++; if (!cond) problems += "SCENARIO: $what" }

/** Every endpoint the app calls (extracted from the services and view models). */
val APP_ENDPOINTS = """
DELETE /api/recommendations/rumors/x1
DELETE /api/recommendations/watchlist/x1
DELETE /posts/comments/x1
DELETE /posts/comments/x1/like
DELETE /posts/replies/x1
DELETE /posts/replies/x1/like
DELETE /posts/x1
DELETE /posts/x1/like
GET /3/discover/movie
GET /api/cine-talk/characters
GET /api/cine-talk/characters/movie/x1
GET /api/events
GET /api/events/categories/x1/nominations
GET /api/events/me/participation/x1
GET /api/events/me/predictions/x1
GET /api/events/status/x1
GET /api/events/users/x1/predictions/x1
GET /api/events/x1
GET /api/events/x1/categories
GET /api/events/x1/details
GET /api/events/x1/leaderboard
GET /api/recommendations/actor/rumors
GET /api/recommendations/actor/search/x1
GET /api/recommendations/actor/x1
GET /api/recommendations/details/x1
GET /api/recommendations/followed-actors
POST /api/recommendations/followed-actors
POST /api/recommendations/followed-actors/sync
DELETE /api/recommendations/followed-actors/x1
GET /api/recommendations/movies/by-actor
GET /api/recommendations/movies/by-country
GET /api/recommendations/movies/trending
GET /api/recommendations/movies/upcoming
GET /api/recommendations/personalized/advanced
GET /api/recommendations/quick/history
GET /api/recommendations/reviews/rotten-tomatoes
GET /api/recommendations/rumors/saved
GET /api/recommendations/rumors/x1/saved
GET /api/recommendations/search/person
GET /api/recommendations/search/suggestions
GET /api/recommendations/similar/x1
GET /api/recommendations/trailers/daily
GET /api/recommendations/universe/cousins/x1
GET /api/recommendations/universe/production-company/x1
GET /api/recommendations/universe/visualization
GET /api/recommendations/universe/writer/x1
GET /api/recommendations/users/me/mood-distribution
GET /api/recommendations/users/me/statistics
GET /api/recommendations/users/me/taste-profile
GET /api/recommendations/users/me/top-genres
GET /api/recommendations/videos/x1
GET /api/recommendations/watch-providers/x1
GET /api/recommendations/watchlist
GET /api/recommendations/watchlist/x1
GET /api/roulette/cooldown-info
GET /api/roulette/next
GET /api/roulette/preferences/insights
GET /api/roulette/recommendations
GET /api/roulette/stats
GET /api/user/me
GET /api/vision/history
GET /api/vision/validated-tokens
GET /characters/chats
GET /characters/x1/chat
GET /community-scraping/articles
GET /community-scraping/articles/x1
GET /gamification/achievements
GET /gamification/badges
GET /gamification/collection
GET /gamification/profile
GET /memes/community
GET /memes/my
GET /memes/search-content
GET /memes/templates
GET /online-match/status/x1/x1
GET /post-intelligence/gifs
GET /post-intelligence/movies
GET /posts
GET /posts/comments/x1/replies
GET /posts/x1
GET /posts/x1/comments
GET /scores/leaderboard
GET /scores/stats
GET /stats/activity
GET /stats/genres
GET /stats/top-actors
GET /stats/user
GET /tvdb/search
GET /tvdb/series/x1/details
GET /tvdb/series/x1/characters
GET /user/me
GET /whatif/stories
PATCH /posts/comments/x1
PATCH /posts/replies/x1
PATCH /posts/x1
PATCH /user/me
POST /api/cine-ear/analyze
POST /api/cine-talk/chat
POST /api/events/predictions
POST /api/events/refresh
POST /api/recommendations
POST /api/recommendations/quick
POST /api/recommendations/reviews
POST /api/recommendations/rumors/save
POST /api/recommendations/search/advanced
POST /api/recommendations/watchlist
POST /api/recommendations/watchlist/add
POST /api/recommendations/watchlist/remove
POST /api/roulette/preferences/analyze
POST /api/roulette/reset
POST /api/roulette/swipe
POST /api/vision/analyze
POST /api/vision/clear-validated-tokens
POST /api/vision/gemini/detect-film-subjects
POST /api/vision/history/x1
POST /api/vision/register-face-token
POST /auth/complete-setup
POST /auth/google/exchange-code
POST /auth/login
POST /auth/logout
POST /auth/refresh
POST /auth/send-otp
POST /auth/signup
POST /auth/verify-otp
POST /characters
POST /community-scraping/quotes/scene
POST /emoji-game/generate
POST /emoji-game/validate
POST /games/movie-scene/generate
POST /games/movie-scene/validate
POST /games/nine-guess/generate
POST /games/unscramble-title/generate
POST /games/unscramble-title/validate
POST /gamification/equip-badge
POST /memes/create-manual
POST /memes/create-manual-offline
POST /memes/generate
POST /memes/x1/like
POST /memes/x1/share
POST /moderation/check
POST /online-match/cancel
POST /online-match/find-or-create
POST /online-match/join-private
POST /online-match/submit-answer
POST /post-intelligence/tags
POST /posts
POST /posts/comments/x1/like
POST /posts/comments/x1/replies
POST /posts/replies/x1/like
POST /posts/x1/comments
POST /posts/x1/like
POST /scores
POST /user/avatar
POST /whatif/continue
POST /whatif/generate
POST /youtube/movie-reviews
POST /youtube/series-recaps
PUT /auth/reset-password
""".trim().lines().filter { it.contains(" ") }

/**
 * Drives the in-app fake backend the way the app does and parses every response with the app's own models,
 * failing on required fields the backend leaves out and on flows that don't persist (likes, posts, watchlists...).
 */
class FakeBackendTest {
@Test
fun backendBehavesLikeTheApi() {
    problems.clear(); checks = 0
    be = FakeBackend(File("src/main/assets/demo/seed.json").readText())
    val movies = t<List<Movie>>()

    // auth / profile
    call("POST", "/auth/login", LoginResponse::class.java, """{"email":"a@b.c","password":"x"}""")
    call("POST", "/auth/refresh", TokenResponse::class.java, """{"refreshToken":"x"}""")
    call("GET", "/user/me", UserProfile::class.java)
    call("POST", "/auth/verify-otp", Reset::class.java, """{"email":"a@b.c","otp":"123456"}""")
    call("POST", "/auth/logout", LogoutResponse::class.java)
    call("POST", "/user/avatar", t<Map<String, String>>())
    call("POST", "/auth/complete-setup", t<Map<String, Any>>())
    call("GET", "/api/user/me", UserProfile::class.java)
    val upd = call("PATCH", "/user/me", UserProfile::class.java, """{"bio":"New bio","dateOfBirth":"2001-05-14","gender":"male","favoriteGenres":["Horror","Comedy"]}""") as UserProfile?
    check(upd?.bio == "New bio", "profile patch persists bio")
    check((call("GET", "/user/me", UserProfile::class.java) as UserProfile?)?.favoriteGenres == listOf("Horror", "Comedy"), "profile patch persists genres")
    be.handle("PATCH", "/user/me", emptyMap(), """{"favoriteGenres":["Science Fiction","Thriller","Drama"]}""")

    // home / recommendations
    val rec = call("POST", "/api/recommendations", RecommendationResponse::class.java, """{"mood":"Happy,Relaxed","availableTime":100,"limit":5}""") as RecommendationResponse?
    check(rec?.movies?.all { it.duration <= 110 } == true, "recommendations honor availableTime")
    check(rec?.movies?.size == 5, "recommendations honor limit")
    val scared = call("POST", "/api/recommendations", RecommendationResponse::class.java, """{"mood":"Scared","limit":3}""") as RecommendationResponse?
    check(scared?.movies?.firstOrNull()?.genre?.any { it in listOf("Horror", "Thriller", "Mystery") } == true, "scared mood gives horror/thriller first")
    val qs = call("POST", "/api/recommendations/quick", QuickSuggestion::class.java, """{"mood":"Excited","availableTime":120,"limit":1}""") as QuickSuggestion?
    val hist = call("GET", "/api/recommendations/quick/history", t<List<QuickSuggestion>>(), query = mapOf("limit" to "4")) as List<*>?
    check(hist?.size == 4 && (hist[0] as QuickSuggestion).movie.id == qs?.movie?.id, "quick suggestion is added to history")
    call("GET", "/api/recommendations/users/me/taste-profile", UserTasteProfile::class.java)
    call("GET", "/api/recommendations/users/me/statistics", ViewingStatistics::class.java)
    call("GET", "/api/recommendations/users/me/top-genres", t<Map<String, Int>>(), query = mapOf("limit" to "5"))
    call("GET", "/api/recommendations/users/me/mood-distribution", t<Map<String, Int>>())
    val pers = call("GET", "/api/recommendations/personalized/advanced", movies, query = mapOf("limit" to "6")) as List<*>?
    check(pers?.size == 6, "personalized honors limit")
    call("GET", "/api/recommendations/movies/trending", movies, query = mapOf("timeframe" to "week", "limit" to "5"))
    call("GET", "/api/recommendations/movies/upcoming", movies, query = mapOf("limit" to "20"))
    val byActor = call("GET", "/api/recommendations/movies/by-actor", movies, query = mapOf("actorName" to "Ryan Gosling")) as List<*>?
    check(byActor?.size == 3, "by-actor finds Ryan Gosling films (got ${byActor?.size})")
    val kr = call("GET", "/api/recommendations/movies/by-country", movies, query = mapOf("country" to "South Korea")) as List<*>?
    check((kr?.firstOrNull() as Movie?)?.title == "Parasite", "by-country Korea gives Parasite")
    val sim = call("GET", "/api/recommendations/similar/27205", movies, query = mapOf("limit" to "5")) as List<*>?
    check(sim?.none { (it as Movie).id == "27205" } == true, "similar excludes itself")
    val det = call("GET", "/api/recommendations/details/157336", Movie::class.java) as Movie?
    check(det?.cast?.isNotEmpty() == true && det.title == "Interstellar", "details returns the right movie with cast")
    call("GET", "/api/recommendations/details/999999", Movie::class.java, expect = 404)
    call("GET", "/api/recommendations/watch-providers/157336", WatchProvidersResponse::class.java)
    call("GET", "/api/recommendations/videos/157336", MovieVideosResponse::class.java)
    call("GET", "/api/recommendations/videos/278", MovieVideosResponse::class.java)
    call("GET", "/api/recommendations/trailers/daily", t<List<DailyTrailer>>(), query = mapOf("limit" to "5"))
    call("GET", "/api/recommendations/reviews/rotten-tomatoes", RottenTomatoesData::class.java, query = mapOf("movieTitle" to "Inception", "year" to "2010"))
    call("POST", "/api/recommendations/reviews", null, """{"movieId":"27205","rating":4.5,"emotion":"Inspired","review":"Loved it"}""")
    val stats = call("GET", "/api/recommendations/users/me/statistics", ViewingStatistics::class.java) as ViewingStatistics?
    check(stats?.totalMoviesWatched == 129, "review increments movies watched")

    // search
    val s1 = call("POST", "/api/recommendations/search/advanced", AdvancedSearchResponse::class.java, """{"query":"dune","page":1,"limit":20}""") as AdvancedSearchResponse?
    check(s1?.movies?.map { it.title }?.toSet() == setOf("Dune", "Dune: Part Two"), "search 'dune' finds both Dune films")
    val s2 = call("POST", "/api/recommendations/search/advanced", AdvancedSearchResponse::class.java, """{"genres":["Animation"],"minRating":8.0,"sortBy":"rating","sortOrder":"desc"}""") as AdvancedSearchResponse?
    check(s2?.movies?.isNotEmpty() == true && s2.movies.all { "Animation" in it.genre && it.rating >= 8.0 } && s2.movies.first().rating >= s2.movies.last().rating, "genre+rating filter and sort")
    val s3 = call("POST", "/api/recommendations/search/advanced", AdvancedSearchResponse::class.java, """{"yearFrom":1990,"yearTo":1999,"limit":3,"page":2}""") as AdvancedSearchResponse?
    check(s3?.page == 2 && (s3.movies.size) <= 3 && s3.total >= 4, "year filter with pagination")
    val sugg = call("GET", "/api/recommendations/search/suggestions", t<List<SearchSuggestion>>(), query = mapOf("query" to "inter")) as List<*>?
    check((sugg?.firstOrNull() as SearchSuggestion?)?.title == "Interstellar", "suggestions by prefix")
    val ppl = call("GET", "/api/recommendations/search/person", t<List<PersonSuggestion>>(), query = mapOf("query" to "nolan")) as List<*>?
    check((ppl?.firstOrNull() as PersonSuggestion?)?.name == "Christopher Nolan", "person search")

    // actors and rumors
    val ad = call("GET", "/api/recommendations/actor/search/Zendaya", ActorDetails::class.java) as ActorDetails?
    check(ad?.recentMovies?.size == 3, "actor search finds Zendaya's 3 films (got ${ad?.recentMovies?.size})")
    call("GET", "/api/recommendations/actor/${ad?.id}", ActorDetails::class.java)
    val rumors = call("GET", "/api/recommendations/actor/rumors", t<List<ActorRumor>>(), query = mapOf("actorIds" to "")) as List<*>?
    val rid = (rumors?.firstOrNull() as ActorRumor?)?.id ?: ""
    call("POST", "/api/recommendations/rumors/save", null, """{"rumorId":"$rid"}""")
    check((call("GET", "/api/recommendations/rumors/saved", t<List<ActorRumor>>()) as List<*>?)?.size == 1, "saved rumor appears")
    check(be.handle("GET", "/api/recommendations/rumors/$rid/saved", emptyMap(), "").body.contains("true"), "rumor saved flag")
    call("DELETE", "/api/recommendations/rumors/$rid", null)
    check((call("GET", "/api/recommendations/rumors/saved", t<List<ActorRumor>>()) as List<*>?)?.isEmpty() == true, "rumor unsave")

    // followed actors
    val fa = call("GET", "/api/recommendations/followed-actors", t<List<ActorDetails>>()) as List<*>?
    check(fa?.size == 3, "3 followed actors seeded")
    val keanu = call("GET", "/api/recommendations/actor/search/Keanu", ActorDetails::class.java) as ActorDetails?
    call("POST", "/api/recommendations/followed-actors", null, gson.toJson(keanu))
    check((call("GET", "/api/recommendations/followed-actors", t<List<ActorDetails>>()) as List<*>?)?.size == 4, "follow actor")
    call("DELETE", "/api/recommendations/followed-actors/${keanu?.id}", null)
    call("POST", "/api/recommendations/followed-actors/sync", t<List<ActorDetails>>(), """{"actors":[]}""")
    check((call("GET", "/api/recommendations/followed-actors", t<List<ActorDetails>>()) as List<*>?)?.size == 3, "unfollow actor")

    // watchlist
    val wls = call("GET", "/api/recommendations/watchlist", t<List<Watchlist>>()) as List<*>?
    val wlId = (wls?.firstOrNull() as Watchlist?)?.id ?: ""
    check(wlId.isNotEmpty(), "watchlist has an id for the app (Gson reads 'id')")
    call("POST", "/api/recommendations/watchlist/add", Watchlist::class.java, """{"movieId":"603","watchlistId":"$wlId"}""")
    val one = call("GET", "/api/recommendations/watchlist/$wlId", Watchlist::class.java) as Watchlist?
    check(one?.movies?.any { it.movieId == "603" } == true, "watchlist add persists")
    call("POST", "/api/recommendations/watchlist/remove", Watchlist::class.java, """{"movieId":"603","watchlistId":"$wlId"}""")
    check((call("GET", "/api/recommendations/watchlist/$wlId", Watchlist::class.java) as Watchlist?)?.movies?.none { it.movieId == "603" } == true, "watchlist remove")
    val created = call("POST", "/api/recommendations/watchlist", Watchlist::class.java, """{"name":"Horror night","description":"Spooky"}""") as Watchlist?
    call("POST", "/api/recommendations/watchlist/add", Watchlist::class.java, """{"movieId":"419430","watchlistId":"${created?.id}"}""")
    check((call("GET", "/api/recommendations/watchlist", t<List<Watchlist>>()) as List<*>?)?.size == 3, "new watchlist listed")
    call("DELETE", "/api/recommendations/watchlist/${created?.id}", null)

    // universe
    call("GET", "/api/recommendations/universe/production-company/1", ProductionCompanyExploration::class.java)
    val cz = call("GET", "/api/recommendations/universe/cousins/27205", CinematicCousins::class.java) as CinematicCousins?
    call("GET", "/api/recommendations/universe/production-company/${cz?.primaryCompany?.id}", ProductionCompanyExploration::class.java)
    call("GET", "/api/recommendations/universe/writer/${cz?.primaryWriter?.id}", WriterExploration::class.java)
    call("GET", "/api/recommendations/universe/visualization", CinematicUniverse::class.java, query = mapOf("limit" to "30"))

    // vision
    call("POST", "/api/vision/analyze", VisionAnalysisResult::class.java, """{"imageBase64":"xx","analysisType":"actor"}""")
    call("POST", "/api/vision/gemini/detect-film-subjects", GeminiFilmDetectionResult::class.java, """{"imageBase64":"xx"}""")
    check((call("GET", "/api/vision/history", t<List<VisionAnalysisHistory>>()) as List<*>?)?.size == 1, "vision history stored")

    // roulette
    val n1 = call("GET", "/api/roulette/next", RouletteMovieResponse::class.java) as RouletteMovieResponse?
    val n2 = call("POST", "/api/roulette/swipe", RouletteMovieResponse::class.java, """{"movieId":"${n1?.movie?.id}","action":"like"}""") as RouletteMovieResponse?
    check(n1?.movie?.id != n2?.movie?.id, "swipe returns a different movie")
    val n3 = call("POST", "/api/roulette/swipe", RouletteMovieResponse::class.java, """{"movieId":"${n2?.movie?.id}","action":"dislike"}""") as RouletteMovieResponse?
    check(n3?.movie?.id != n2?.movie?.id && n3?.movie?.id != n1?.movie?.id, "swipe never repeats")
    val st = call("GET", "/api/roulette/stats", RouletteStats::class.java) as RouletteStats?
    check(st?.totalLikes == 4 && st.totalDislikes == 3, "roulette stats count swipes (${st?.totalLikes}/${st?.totalDislikes})")
    call("GET", "/api/roulette/cooldown-info", CooldownInfo::class.java)
    call("GET", "/api/roulette/preferences/insights", PreferenceInsights::class.java)
    call("POST", "/api/roulette/preferences/analyze", AnalyzePreferencesResponse::class.java)
    call("GET", "/api/roulette/recommendations", movies, query = mapOf("limit" to "5"))

    // games
    val em = call("POST", "/emoji-game/generate", t<List<tn.esprit.MOVIQ.services.games.EmojiPuzzleDto>>(), """{"rounds":5,"difficulty":"easy","category":"animation"}""") as List<*>?
    check(em?.size == 5, "emoji rounds")
    val v1 = call("POST", "/emoji-game/validate", ValidationResponseDto::class.java, """{"userAnswer":"interstelar","correctAnswer":"Interstellar"}""") as ValidationResponseDto?
    check(v1?.correct == true, "typo accepted")
    val v2 = call("POST", "/emoji-game/validate", ValidationResponseDto::class.java, """{"userAnswer":"Titanic","correctAnswer":"Interstellar"}""") as ValidationResponseDto?
    check(v2?.correct == false, "wrong answer rejected")
    call("POST", "/games/nine-guess/generate", t<List<NineGuessQuestion>>(), """{"rounds":3,"difficulty":"easy","category":"general"}""")
    val un = call("POST", "/games/unscramble-title/generate", t<List<UnscrambleQuestion>>(), """{"rounds":3}""") as List<*>?
    val u0 = un?.firstOrNull() as UnscrambleQuestion?
    check(u0 != null && u0.availableLetters.sorted() == u0.correctTitle.uppercase().filter { it.isLetterOrDigit() }.map { it.toString() }.sorted(), "unscramble letters match title")
    call("POST", "/games/unscramble-title/validate", UnscrambleValidateResponse::class.java, """{"userAnswer":"${u0?.correctTitle}","correctAnswer":"${u0?.correctTitle}"}""")
    call("POST", "/games/movie-scene/generate", t<List<ReplaySceneQuestion>>(), """{"rounds":5}""")
    call("POST", "/games/movie-scene/validate", ReplaySceneValidateResponse::class.java, """{"userAnswer":"Inception","correctAnswer":"Inception"}""")
    val sc = call("POST", "/scores", tn.esprit.MOVIQ.Models.games.ScoreResponse::class.java, """{"userId":"demo-user-1","username":"Saif","gameMode":"emoji","totalScore":900,"difficulty":"easy","baseScore":800,"difficultyMultiplier":1.0,"timeBonus":100,"timeTaken":42,"correctAnswers":5,"totalQuestions":5}""") as tn.esprit.MOVIQ.Models.games.ScoreResponse?
    check(sc?.gamification?.xpGained ?: 0 > 0, "score gives XP")
    check(sc?.gamification?.achievementsUnlocked?.any { it.id == "a3" } == true, "perfect game unlocks achievement")
    val lb = call("GET", "/scores/leaderboard", t<List<tn.esprit.MOVIQ.Models.games.LeaderboardEntry>>(), query = mapOf("gameMode" to "emoji")) as List<*>?
    check(lb?.any { (it as tn.esprit.MOVIQ.Models.games.LeaderboardEntry).username == "Saif" } == true, "leaderboard includes user")
    call("GET", "/scores/stats", tn.esprit.MOVIQ.Models.games.UserStats::class.java, query = mapOf("userId" to "demo-user-1"))
    val match = call("POST", "/online-match/find-or-create", tn.esprit.MOVIQ.Models.games.MatchStatusResponse::class.java, """{"userId":"demo-user-1","userName":"Saif","difficulty":"easy","category":"general","rounds":3}""") as tn.esprit.MOVIQ.Models.games.MatchStatusResponse?
    check(match?.status == "waiting", "matchmaking starts waiting")
    call("GET", "/online-match/status/${match?.matchId}/demo-user-1", tn.esprit.MOVIQ.Models.games.MatchStatusResponse::class.java)
    val joined = call("GET", "/online-match/status/${match?.matchId}/demo-user-1", tn.esprit.MOVIQ.Models.games.MatchStatusResponse::class.java) as tn.esprit.MOVIQ.Models.games.MatchStatusResponse?
    check(joined?.status == "active" && joined.player2Name == "CinephileX" && joined.currentRound == 0, "opponent joins, round 0")
    for (round in 0..2) {
        val ans = match?.questions?.get(round)?.answer ?: ""
        val r = call("POST", "/online-match/submit-answer", tn.esprit.MOVIQ.Models.games.SubmitAnswerResponse::class.java, """{"userId":"demo-user-1","matchId":"${match?.matchId}","answer":"$ans","round":$round,"timeRemaining":10}""") as tn.esprit.MOVIQ.Models.games.SubmitAnswerResponse?
        if (round == 2) check(r?.matchFinished == true && r.winnerId == "demo-user-1", "online match finishes and user wins")
        else check(r?.currentRound == round + 1, "round advances")
    }
    call("GET", "/online-match/status/${match?.matchId}/demo-user-1", tn.esprit.MOVIQ.Models.games.MatchStatusResponse::class.java)
    call("GET", "/gamification/profile", GamificationProfile::class.java)
    call("GET", "/gamification/achievements", t<List<Achievement>>())
    call("GET", "/gamification/badges", t<List<Badge>>())
    call("GET", "/gamification/collection", t<List<CollectionSet>>())
    call("POST", "/gamification/equip-badge", null, """{"userId":"demo-user-1","badgeId":"b1"}""")
    check((call("GET", "/gamification/profile", GamificationProfile::class.java) as GamificationProfile?)?.equippedBadge?.id == "b1", "equip badge persists")
    val tmdb = be.handle("GET", "/3/discover/movie", mapOf("page" to "1"), "")
    check(tmdb.body.contains("poster_path") && tmdb.status == 200, "TMDB discover for visual quiz")
    val trivia = be.handle("GET", "/api.php", mapOf("amount" to "10", "category" to "11", "type" to "multiple"), "")
    check(trivia.body.contains("correct_answer"), "trivia endpoint")

    // community
    val feed = call("GET", "/posts", PostsResponse::class.java, query = mapOf("page" to "1", "limit" to "10")) as PostsResponse?
    check((feed?.data?.size ?: 0) >= 7, "feed lists seeded posts")
    check(feed?.data?.first { it.id == "p1" }?.commentsCount == 3, "comment counts")
    val np = call("POST", "/posts", Post::class.java, """{"content":"Just watched Arrival again!","tmdb_movie_id":329865,"mood":"happy","tags":["arrival"]}""") as Post?
    check(np?.movieData?.title == "Arrival" && np.user.username == "Saif", "new post with movie data")
    check((call("GET", "/posts", PostsResponse::class.java) as PostsResponse?)?.data?.first()?.id == np?.id, "new post on top of feed")
    call("POST", "/posts/${np?.id}/like", LikeResponse::class.java)
    check((call("GET", "/posts/${np?.id}", Post::class.java) as Post?)?.let { it.likesCount == 1 && it.isLiked == true } == true, "like increments")
    call("DELETE", "/posts/${np?.id}/like", LikeResponse::class.java)
    call("POST", "/posts/${np?.id}/comments", Comment::class.java, """{"content":"Same!"}""")
    val cs = call("GET", "/posts/${np?.id}/comments", CommentsResponse::class.java) as CommentsResponse?
    check(cs?.data?.size == 1, "comment stored")
    val cid = cs?.data?.firstOrNull()?.id
    call("POST", "/posts/comments/$cid/replies", CommentReply::class.java, """{"content":"Reply!"}""")
    check((call("GET", "/posts/comments/$cid/replies", RepliesResponse::class.java) as RepliesResponse?)?.data?.size == 1, "reply stored")
    call("POST", "/posts/comments/$cid/like", LikeResponse::class.java)
    call("PATCH", "/posts/${np?.id}", Post::class.java, """{"content":"Edited"}""")
    call("GET", "/posts", PostsResponse::class.java, query = mapOf("sortBy" to "popular"))
    call("GET", "/posts", PostsResponse::class.java, query = mapOf("mood" to "happy"))
    call("DELETE", "/posts/${np?.id}", null)
    call("GET", "/post-intelligence/movies", t<List<MovieSearchResult>>(), query = mapOf("query" to "dune"))
    call("GET", "/post-intelligence/gifs", t<List<String>>(), query = mapOf("mood" to "happy"))
    call("POST", "/post-intelligence/tags", TagSuggestion::class.java, """{"text":"Interstellar soundtrack in space"}""")
    call("POST", "/moderation/check", ModerationResponse::class.java, """{"input":"great movie"}""")
    val arts = call("GET", "/community-scraping/articles", t<List<CommunityArticle>>()) as List<*>?
    call("GET", "/community-scraping/articles/${(arts?.firstOrNull() as CommunityArticle?)?._id}", ArticleDetailDTO::class.java)
    val qr = call("POST", "/community-scraping/quotes/scene", QuoteSearchResponse::class.java, """{"input":"may the force be with you"}""") as QuoteSearchResponse?
    check(qr?.winner?.title?.contains("Star Wars") == true, "quote finder winner")
    val qr2 = call("POST", "/community-scraping/quotes/scene", QuoteSearchResponse::class.java, """{"input":"why so serious"}""") as QuoteSearchResponse?
    check(qr2?.winner?.title?.contains("Dark Knight") == true, "quote finder second quote")
    call("GET", "/memes/templates", t<List<MemeTemplate>>())
    call("GET", "/memes/community", PaginatedMemes::class.java, query = mapOf("page" to "1", "limit" to "20"))
    call("GET", "/memes/search-content", TmdbSearchResult::class.java, query = mapOf("query" to "matrix"))
    val gm = call("POST", "/memes/generate", Meme::class.java, """{"tmdbId":603,"tmdbType":"movie","templateId":"181913649","tone":"funny"}""") as Meme?
    check(gm?.captions?.values?.first()?.contains("The Matrix") == true, "AI meme captions mention the movie")
    call("POST", "/memes/create-manual", Meme::class.java, """{"tmdbId":27205,"tmdbType":"movie","title":"Inception","templateId":"87743020","templateName":"Two Buttons","captions":{"text0":"a","text1":"b"},"isPublic":true}""")
    check((call("GET", "/memes/my", PaginatedMemes::class.java) as PaginatedMemes?)?.memes?.size == 2, "my memes")
    call("POST", "/memes/${gm?._id}/like", null)
    call("POST", "/youtube/movie-reviews", t<List<YouTubeVideoResult>>(), """{"movie_name":"Dune"}""")
    call("POST", "/youtube/series-recaps", t<List<YouTubeVideoResult>>(), """{"series_name":"Breaking Bad","season":1}""")
    call("GET", "/tvdb/search", t<List<TvdbMediaResult>>(), query = mapOf("q" to "breaking"))
    call("GET", "/tvdb/series/81189/characters", t<List<TvdbCharacterResult>>())
    call("GET", "/tvdb/movie/27205/characters", t<List<TvdbCharacterResult>>())
    call("GET", "/tvdb/series/81189/details", TvdbSeriesDetails::class.java)

    // events
    val evs = call("GET", "/api/events", t<List<Event>>()) as List<*>?
    check(evs?.size == 3, "3 events")
    call("GET", "/api/events/status/ONGOING", t<List<Event>>())
    call("GET", "/api/events/e1", Event::class.java)
    val ed = call("GET", "/api/events/e1/details", EventDetails::class.java) as EventDetails?
    val cat = ed?.categories?.firstOrNull()
    call("GET", "/api/events/e1/categories", t<List<AwardCategory>>())
    call("GET", "/api/events/categories/${cat?.category?.id}/nominations", t<List<AwardNomination>>())
    call("POST", "/api/events/predictions", UserEventParticipation::class.java, """{"eventId":"e1","categoryId":"${cat?.category?.id}","nominationId":"${cat?.nominations?.get(1)?.id}"}""")
    val up = call("GET", "/api/events/me/predictions/e1", UserPredictions::class.java) as UserPredictions?
    check(up?.predictions?.firstOrNull()?.nominationId == cat?.nominations?.get(1)?.id, "prediction stored")
    call("GET", "/api/events/me/participation/e1", UserEventParticipation::class.java)
    call("GET", "/api/events/e1/leaderboard", t<List<tn.esprit.MOVIQ.Models.games.LeaderboardEntry>>())
    call("POST", "/api/events/refresh", t<List<RefreshResult>>())

    // AI
    val w0 = call("POST", "/whatif/generate", WhatIfResponse::class.java, """{"showName":"Breaking Bad","whatIfPrompt":"What if Walter never got sick?"}""") as WhatIfResponse?
    check(w0?.scene?.contains("Breaking Bad") == true && w0.choices?.size == 3, "what-if uses show and prompt")
    val w1 = call("POST", "/whatif/continue", WhatIfResponse::class.java, """{"whatIfId":"${w0?.whatIfId}","chosenId":"b"}""") as WhatIfResponse?
    val w2 = call("POST", "/whatif/continue", WhatIfResponse::class.java, """{"whatIfId":"${w0?.whatIfId}","chosenId":"a"}""") as WhatIfResponse?
    check(w1?.isEnded == false && w2?.isEnded == true, "what-if ends after 3 scenes")
    check(be.handle("GET", "/demo/whatif/${w0?.whatIfId}/0/narration", emptyMap(), "").body.contains("Breaking Bad"), "narration text url")
    call("GET", "/whatif/stories", t<List<SavedScenario>>())
    call("GET", "/api/cine-talk/characters", t<List<CineTalkCharacter>>())
    call("GET", "/api/cine-talk/characters/movie/603", t<List<CineTalkCharacter>>())
    val ct = call("POST", "/api/cine-talk/chat", ChatResponse::class.java, """{"characterId":"ct3","message":"tell me about the spoon","history":[]}""") as ChatResponse?
    check(ct?.response?.contains("spoon") == true, "cine-talk keyword reply")
    call("GET", "/characters/chats", t<List<AiCharacterChatListItem>>())
    call("GET", "/characters/ch1/chat", AiCharacterChatWithHistory::class.java)
    val nc = call("POST", "/characters", AiCharacter::class.java, """{"name":"Jesse Pinkman","source_media":"Breaking Bad","tmdb_id":1396,"tvdb_character_id":81189101,"avatar_source_url":null,"media_type":"series"}""") as AiCharacter?
    be.characterReply(nc?.id ?: "", "hello there")
    check((call("GET", "/characters/${nc?.id}/chat", AiCharacterChatWithHistory::class.java) as AiCharacterChatWithHistory?)?.messages?.size == 2, "character chat stored")
    call("POST", "/api/cine-ear/analyze", AudioAnalysisResult::class.java, """{}""")

    // every endpoint the app calls must have a route
    for (line in APP_ENDPOINTS) {
        val (m, p) = line.split(" ", limit = 2)
        checks++
        if (!be.matches(m, p.replace("x1", "e1"))) problems += "NO ROUTE: $line"
    }
    val report = "checks: $checks, problems: ${problems.size}\n" + problems.joinToString("\n") { " - $it" }
    File("build").mkdirs()
    File("build/demo-backend-report.txt").writeText(report)
    assertTrue(report, problems.isEmpty())
}
}
