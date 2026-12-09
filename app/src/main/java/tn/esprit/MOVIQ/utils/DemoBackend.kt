package tn.esprit.MOVIQ.utils

import com.google.gson.Gson
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.cio.CIO
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.TextContent
import io.ktor.http.headersOf
import io.ktor.http.HttpHeaders
import kotlinx.coroutines.delay
import tn.esprit.MOVIQ.Models.*

/**
 * Mode démo : simule le back-end NestJS de MOVIQ (hébergé auparavant sur Fly.io)
 * avec des données fictives, grâce au MockEngine de Ktor.
 * Les services, ViewModels et écrans ne changent pas : seul le moteur HTTP est remplacé.
 * Mettre ENABLED à false pour revenir au vrai serveur.
 */
object DemoBackend {
    const val ENABLED = true

    private val gson = Gson()

    fun engine(): HttpClientEngine = if (ENABLED) MockEngine { request -> handle(this, request) } else CIO.create()

    private const val TMDB = "https://image.tmdb.org/t/p/w500"

    private fun movie(
        id: String, title: String, synopsis: String, genres: List<String>, duration: Int,
        year: String, poster: String, rating: Double, director: String, actors: List<String>,
        reason: String, score: Int
    ) = Movie(
        id = id, title = title, synopsis = synopsis, genre = genres, duration = duration,
        releaseDate = "$year-01-01", posterUrl = "$TMDB/$poster.jpg", backdropUrl = "$TMDB/$poster.jpg",
        rating = rating, actors = actors, director = director, tmdbId = null, trailerUrl = null,
        cast = actors.mapIndexed { i, name -> CastMember(i + 1, name, "", null) },
        originalLanguage = "en", budget = null, revenue = null, dominantColor = null,
        recommendationReason = reason, relevanceScore = score
    )

    private val movies = listOf(
        movie("m1", "Inception", "Un voleur capable d'entrer dans les rêves doit implanter une idée dans l'esprit d'un héritier.",
            listOf("Science-Fiction", "Action"), 148, "2010", "9gk7adHYeDvHkCSEqAvQNLV5Uge", 8.8,
            "Christopher Nolan", listOf("Leonardo DiCaprio", "Joseph Gordon-Levitt", "Elliot Page"),
            "Tu aimes les intrigues complexes et la science-fiction", 96),
        movie("m2", "Interstellar", "Des explorateurs traversent un trou de ver pour sauver l'humanité.",
            listOf("Science-Fiction", "Drame"), 169, "2014", "gEU2QniE6E77NI6lCU6MxlNBvIx", 8.7,
            "Christopher Nolan", listOf("Matthew McConaughey", "Anne Hathaway", "Jessica Chastain"),
            "Même réalisateur que tes films préférés", 94),
        movie("m3", "The Dark Knight", "Batman affronte le Joker, qui plonge Gotham dans le chaos.",
            listOf("Action", "Crime"), 152, "2008", "qJ2tW6WMUDux911r6m7haRef0WH", 9.0,
            "Christopher Nolan", listOf("Christian Bale", "Heath Ledger", "Aaron Eckhart"),
            "Très bien noté par les utilisateurs qui te ressemblent", 92),
        movie("m4", "Parasite", "Une famille modeste s'infiltre peu à peu chez une famille riche.",
            listOf("Thriller", "Drame"), 132, "2019", "7IiTTgloJzvGI1TAYymCfbfl3vT", 8.5,
            "Bong Joon-ho", listOf("Song Kang-ho", "Choi Woo-shik", "Park So-dam"),
            "Parfait pour une humeur curieuse", 90),
        movie("m5", "Dune", "Paul Atréides doit survivre sur Arrakis, la planète la plus dangereuse de l'univers.",
            listOf("Science-Fiction", "Aventure"), 155, "2021", "d5NXSklXo0qyIYkgV94XAgMIckC", 8.0,
            "Denis Villeneuve", listOf("Timothée Chalamet", "Rebecca Ferguson", "Zendaya"),
            "Tendance cette semaine dans ta communauté", 88),
        movie("m6", "La La Land", "Une actrice et un pianiste de jazz poursuivent leurs rêves à Los Angeles.",
            listOf("Romance", "Musical"), 128, "2016", "uDO8zWDhfWwoFdKS4fzkUJt0Rf0", 8.0,
            "Damien Chazelle", listOf("Ryan Gosling", "Emma Stone"),
            "Idéal pour une soirée détente", 86),
        movie("m7", "Le Voyage de Chihiro", "Une fillette se retrouve piégée dans un monde peuplé d'esprits.",
            listOf("Animation", "Fantastique"), 125, "2001", "39wmItIWsg5sZMyRUHLkWBcuVCM", 8.6,
            "Hayao Miyazaki", listOf("Rumi Hiiragi", "Miyu Irino"),
            "Un classique à voir pour une humeur joyeuse", 85),
        movie("m8", "Joker", "Arthur Fleck, comique raté, sombre peu à peu dans la folie.",
            listOf("Drame", "Crime"), 122, "2019", "udDclJoHjfjb8Ekgsd4FDteOkCU", 8.4,
            "Todd Phillips", listOf("Joaquin Phoenix", "Robert De Niro"),
            "Correspond à ton goût pour les drames intenses", 83),
        movie("m9", "Coco", "Miguel rejoint le monde des morts pour découvrir l'histoire de sa famille.",
            listOf("Animation", "Famille"), 105, "2017", "gGEsBPAijhVUFoiNpgZXqRVWJt2", 8.4,
            "Lee Unkrich", listOf("Anthony Gonzalez", "Gael García Bernal"),
            "Court et émouvant, parfait si tu as peu de temps", 82),
        movie("m10", "Les Évadés", "Un banquier condamné à tort se lie d'amitié avec un détenu.",
            listOf("Drame"), 142, "1994", "q6y0Go1tsGEsmtFryDOJo3dEmqu", 9.3,
            "Frank Darabont", listOf("Tim Robbins", "Morgan Freeman"),
            "Le film le mieux noté de ta liste", 80),
        movie("m11", "Avengers: Endgame", "Les Avengers restants tentent d'inverser l'action de Thanos.",
            listOf("Action", "Aventure"), 181, "2019", "or06FN3Dka5tukK1e9sl16pB3iy", 8.4,
            "Anthony et Joe Russo", listOf("Robert Downey Jr.", "Chris Evans", "Scarlett Johansson"),
            "Pour une humeur énergique", 78),
        movie("m12", "Get Out", "Un jeune homme découvre le terrible secret de la famille de sa compagne.",
            listOf("Horreur", "Thriller"), 104, "2017", "tFXcEccSQMf3lfhfXKSU9iRBpa3", 7.7,
            "Jordan Peele", listOf("Daniel Kaluuya", "Allison Williams"),
            "Pour une soirée frissons", 76)
    )

    private val moodPicks = mapOf(
        "happy" to listOf("m7", "m6", "m9", "m11", "m1"),
        "sad" to listOf("m10", "m9", "m6", "m2", "m7"),
        "excited" to listOf("m11", "m3", "m5", "m1", "m2"),
        "exciting" to listOf("m11", "m5", "m3", "m1", "m2"),
        "thriller" to listOf("m4", "m12", "m3", "m8", "m1"),
        "drama" to listOf("m10", "m8", "m4", "m2", "m6"),
        "relaxed" to listOf("m6", "m7", "m9", "m10", "m2"),
        "scared" to listOf("m12", "m4", "m8", "m3", "m1"),
        "romantic" to listOf("m6", "m2", "m9", "m7", "m10")
    )

    private val profile = UserProfile(
        id = "demo-user", email = "demo@moviq.app", username = "Oussema",
        dateOfBirth = "2001-05-14", gender = "boy", bio = "Fan de science-fiction et de films de Nolan.",
        avatar = null, country = "Tunisie", preferredLanguages = listOf("Français", "Anglais"),
        favoriteGenres = listOf("Science-Fiction", "Thriller", "Drame"), watchFrequency = "weekly",
        hasCompletedSetup = true
    )

    private fun byId(id: String) = movies.firstOrNull { it.id == id } ?: movies.first()

    private fun picksFor(body: String?): List<Movie> {
        val mood = moodPicks.keys.firstOrNull { body?.contains("\"$it\"", ignoreCase = true) == true }
        val picks = (moodPicks[mood] ?: listOf("m1", "m2", "m4", "m5", "m6")).map(::byId)
        // Respecte le temps disponible envoyé par l'app (en minutes)
        val minutes = body?.let { Regex("\"availableTime\"\\s*:\\s*(\\d+)").find(it)?.groupValues?.get(1)?.toIntOrNull() }
        val fitting = if (minutes != null) picks.filter { it.duration <= minutes } else picks
        return fitting.ifEmpty { picks.sortedBy { it.duration } }
    }

    private suspend fun handle(scope: MockRequestHandleScope, request: io.ktor.client.request.HttpRequestData): HttpResponseData {
        delay(120) // latence courte
        val path = request.url.encodedPath
        val body = (request.body as? TextContent)?.text
        val get = request.method == HttpMethod.Get

        val payload: Any = when {
            path.endsWith("/auth/login") || path.contains("/auth/google/exchange-code") -> LoginResponse(
                accessToken = "demo-access-token", refreshToken = "demo-refresh-token",
                userId = profile.id, email = profile.email, username = profile.username,
                hasCompletedSetup = true, message = "Connexion réussie"
            )
            path.endsWith("/auth/refresh") -> TokenResponse("demo-access-token", "demo-refresh-token")
            path.endsWith("/auth/logout") -> LogoutResponse(200, "Déconnexion réussie")
            path.contains("/auth/") -> mapOf("success" to true, "message" to "OK (démo)")
            path.endsWith("/user/me") || path.endsWith("/api/users/me") -> profile
            path.endsWith("/user/avatar") -> mapOf("avatar" to "")

            path.endsWith("/api/recommendations") -> RecommendationResponse(
                movies = picksFor(body), reason = "Basé sur ton humeur, ton temps disponible et tes genres préférés",
                matchScore = 0.92
            )
            path.endsWith("/api/recommendations/quick") -> picksFor(body).first().let {
                QuickSuggestion("q-${it.id}", it, it.recommendationReason ?: "", it.relevanceScore ?: 90)
            }
            path.endsWith("/quick/history") -> listOf("m2", "m4", "m6", "m9").map(::byId).map {
                QuickSuggestion("h-${it.id}", it, it.recommendationReason ?: "", it.relevanceScore ?: 85)
            }
            path.endsWith("/taste-profile") -> UserTasteProfile(
                id = "taste-1", userId = profile.id,
                preferredGenres = listOf("Science-Fiction", "Thriller", "Drame"),
                preferredActors = listOf("Leonardo DiCaprio", "Timothée Chalamet"),
                preferredAmbiance = listOf("Mystérieuse", "Épique"),
                dominantEmotion = listOf("Curieux", "Excité"),
                watchingPreferences = WatchingPreferences(150, listOf(20, 21, 22), listOf("Vendredi", "Samedi"), 7.0),
                createdAt = "2025-10-01T10:00:00Z", updatedAt = "2026-01-10T10:00:00Z"
            )
            path.endsWith("/statistics") -> ViewingStatistics(
                totalMoviesWatched = 47, totalHoursWatched = 98.5, favoriteGenre = "Science-Fiction",
                averageRating = 4.2, dominantMood = "Curieux", mostWatchedActor = "Leonardo DiCaprio",
                streakDays = 6,
                genreBreakdown = mapOf("Science-Fiction" to 14, "Thriller" to 10, "Drame" to 9, "Action" to 8, "Animation" to 6),
                moodTrend = mapOf("Curieux" to 12, "Excité" to 9, "Détendu" to 8, "Joyeux" to 7, "Nostalgique" to 4),
                monthlyWatchedMovies = listOf(3, 4, 2, 5, 6, 4, 3, 5, 4, 3, 4, 4)
            )
            path.endsWith("/top-genres") -> mapOf("Science-Fiction" to 14, "Thriller" to 10, "Drame" to 9, "Action" to 8, "Animation" to 6)
            path.endsWith("/mood-distribution") -> mapOf("Curieux" to 12, "Excité" to 9, "Détendu" to 8, "Joyeux" to 7, "Nostalgique" to 4)
            path.contains("/personalized/advanced") -> listOf("m1", "m4", "m5", "m2", "m8").map(::byId)
            path.contains("/movies/trending") -> listOf("m5", "m3", "m11", "m4", "m12").map(::byId)
            path.contains("/similar/") -> byId(path.substringAfterLast("/")).let { ref ->
                movies.filter { it.id != ref.id }
                    .sortedWith(compareByDescending<Movie> { m -> m.genre.count { it in ref.genre } }.thenByDescending { it.rating })
                    .take(6)
            }
            path.contains("/details/") -> byId(path.substringAfterLast("/"))
            path.endsWith("/reviews") -> mapOf("success" to true)
            path.endsWith("/api/vision/analyze") -> ImageAnalysisResponse(
                detectedItems = listOf("Ville la nuit", "Néons", "Pluie"),
                suggestedMovies = listOf("m3", "m1", "m8").map(::byId),
                confidence = 0.87, ambiance = "Urbaine et mystérieuse"
            )
            else -> return scope.respond(
                """{"message":"Route non simulée en mode démo"}""", HttpStatusCode.NotFound,
                headersOf(HttpHeaders.ContentType, "application/json")
            )
        }
        if (!get) println("🎬 [DEMO] ${request.method.value} $path")
        return scope.respond(gson.toJson(payload), HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
    }

    /** Réponse de l'assistant en mode démo (le vrai assistant passe par le back-end et Gemini). */
    fun chatReply(question: String): String {
        val q = question.lowercase()
        fun list(vararg ids: String) = ids.map(::byId).joinToString("\n") { "• ${it.title} (${it.releaseDate?.take(4)}) — ★ ${it.rating}, ${it.duration} min" }
        return when {
            listOf("science", "sci-fi", "espace", "futur").any { it in q } ->
                "Voici 3 films de science-fiction pour ce soir :\n" + list("m2", "m1", "m5") +
                    "\n\nVu ton profil, je commencerais par Interstellar."
            listOf("peur", "horreur", "frisson", "thriller").any { it in q } ->
                "Pour une soirée frissons :\n" + list("m12", "m4", "m8")
            listOf("triste", "émouv", "pleurer", "drame").any { it in q } ->
                "Des films qui touchent :\n" + list("m10", "m9", "m6")
            listOf("rire", "joyeux", "léger", "famille", "enfant").any { it in q } ->
                "Quelque chose de léger et joyeux :\n" + list("m7", "m9", "m6")
            listOf("court", "peu de temps", "1h", "rapide").any { it in q } ->
                "Moins de 2 heures, c'est possible :\n" + list("m12", "m9", "m8")
            listOf("action", "énergie", "adrénaline").any { it in q } ->
                "De l'action pure :\n" + list("m3", "m11", "m5")
            else ->
                "D'après tes goûts (science-fiction, thriller, drame), je te recommande :\n" + list("m1", "m4", "m2") +
                    "\n\nTu peux aussi me dire ton humeur du moment."
        }
    }
}
