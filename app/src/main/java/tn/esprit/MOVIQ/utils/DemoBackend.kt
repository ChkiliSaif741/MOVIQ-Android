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

    private val releaseDates = mapOf(
        "m1" to "2010-07-16", "m2" to "2014-11-07", "m3" to "2008-07-18", "m4" to "2019-05-30", "m5" to "2021-10-22",
        "m6" to "2016-12-09", "m7" to "2001-07-20", "m8" to "2019-10-04", "m9" to "2017-11-22", "m10" to "1994-09-23",
        "m11" to "2019-04-26", "m12" to "2017-02-24")
    private val castPhotos = mapOf(
        "Leonardo DiCaprio" to "/wo2hJpn04vbtmh0B9utCFdsQhxM.jpg", "Cillian Murphy" to "/llkbyWKwpfowZ6C8peBjIV9jj99.jpg",
        "Timothée Chalamet" to "/BE2sdjpgsa2rNTFa66f7upkaOP.jpg", "Zendaya" to "/3WdOloHpjtjL96uVOhFRRCcYSwq.jpg")
    private val roles = mapOf(
        "m1/Leonardo DiCaprio" to "Dom Cobb", "m1/Cillian Murphy" to "Robert Fischer", "m1/Joseph Gordon-Levitt" to "Arthur",
        "m1/Elliot Page" to "Ariadne", "m5/Timothée Chalamet" to "Paul Atreides", "m5/Zendaya" to "Chani",
        "m5/Rebecca Ferguson" to "Lady Jessica")

    private fun movie(
        id: String, title: String, synopsis: String, genres: List<String>, duration: Int,
        year: String, poster: String, rating: Double, director: String, actors: List<String>,
        reason: String, score: Int
    ) = Movie(
        id = id, title = title, synopsis = synopsis, genre = genres, duration = duration,
        releaseDate = releaseDates[id] ?: "$year-01-01", posterUrl = "$TMDB/$poster.jpg", backdropUrl = "$TMDB/$poster.jpg",
        rating = rating, actors = actors, director = director, tmdbId = null, trailerUrl = null,
        cast = actors.mapIndexed { i, name -> CastMember(i + 1, name, roles["$id/$name"] ?: "", castPhotos[name]) },
        originalLanguage = "en", budget = null, revenue = null, dominantColor = null,
        recommendationReason = reason, relevanceScore = score
    )

    private val movies = listOf(
        movie("m1", "Inception", "A thief who steals secrets through dreams must plant an idea in an heir's mind.",
            listOf("Sci-Fi", "Action"), 148, "2010", "9gk7adHYeDvHkCSEqAvQNLV5Uge", 8.8,
            "Christopher Nolan", listOf("Leonardo DiCaprio", "Cillian Murphy", "Joseph Gordon-Levitt", "Elliot Page"),
            "You love complex plots and sci-fi", 96),
        movie("m2", "Interstellar", "Explorers travel through a wormhole in space to save humanity.",
            listOf("Sci-Fi", "Drama"), 169, "2014", "gEU2QniE6E77NI6lCU6MxlNBvIx", 8.7,
            "Christopher Nolan", listOf("Matthew McConaughey", "Anne Hathaway", "Jessica Chastain"),
            "Same director as your favorite movies", 94),
        movie("m3", "The Dark Knight", "Batman faces the Joker, who plunges Gotham into chaos.",
            listOf("Action", "Crime"), 152, "2008", "qJ2tW6WMUDux911r6m7haRef0WH", 9.0,
            "Christopher Nolan", listOf("Christian Bale", "Heath Ledger", "Aaron Eckhart"),
            "Highly rated by users like you", 92),
        movie("m4", "Parasite", "A poor family slowly infiltrates a wealthy household.",
            listOf("Thriller", "Drama"), 132, "2019", "7IiTTgloJzvGI1TAYymCfbfl3vT", 8.5,
            "Bong Joon-ho", listOf("Song Kang-ho", "Choi Woo-shik", "Park So-dam"),
            "Perfect for a curious mood", 90),
        movie("m5", "Dune", "Paul Atreides must survive on Arrakis, the most dangerous planet in the universe.",
            listOf("Sci-Fi", "Adventure"), 155, "2021", "d5NXSklXo0qyIYkgV94XAgMIckC", 8.0,
            "Denis Villeneuve", listOf("Timothée Chalamet", "Zendaya", "Rebecca Ferguson"),
            "Trending in your community this week", 88),
        movie("m6", "La La Land", "An actress and a jazz pianist chase their dreams in Los Angeles.",
            listOf("Romance", "Musical"), 128, "2016", "uDO8zWDhfWwoFdKS4fzkUJt0Rf0", 8.0,
            "Damien Chazelle", listOf("Ryan Gosling", "Emma Stone"),
            "Ideal for a relaxing evening", 86),
        movie("m7", "Spirited Away", "A young girl is trapped in a mysterious world of spirits.",
            listOf("Animation", "Fantasy"), 125, "2001", "39wmItIWsg5sZMyRUHLkWBcuVCM", 8.6,
            "Hayao Miyazaki", listOf("Rumi Hiiragi", "Miyu Irino"),
            "A classic for a happy mood", 85),
        movie("m8", "Joker", "Failed comedian Arthur Fleck slowly descends into madness.",
            listOf("Drama", "Crime"), 122, "2019", "udDclJoHjfjb8Ekgsd4FDteOkCU", 8.4,
            "Todd Phillips", listOf("Joaquin Phoenix", "Robert De Niro"),
            "Matches your taste for intense dramas", 83),
        movie("m9", "Coco", "Miguel enters the Land of the Dead to uncover his family's story.",
            listOf("Animation", "Family"), 105, "2017", "gGEsBPAijhVUFoiNpgZXqRVWJt2", 8.4,
            "Lee Unkrich", listOf("Anthony Gonzalez", "Gael García Bernal"),
            "Short and moving, perfect when time is short", 82),
        movie("m10", "The Shawshank Redemption", "A wrongly convicted banker forms a lasting friendship in prison.",
            listOf("Drama"), 142, "1994", "q6y0Go1tsGEsmtFryDOJo3dEmqu", 9.3,
            "Frank Darabont", listOf("Tim Robbins", "Morgan Freeman"),
            "The highest rated movie on your list", 80),
        movie("m11", "Avengers: Endgame", "The remaining Avengers try to undo Thanos's actions.",
            listOf("Action", "Adventure"), 181, "2019", "or06FN3Dka5tukK1e9sl16pB3iy", 8.4,
            "Anthony and Joe Russo", listOf("Robert Downey Jr.", "Chris Evans", "Scarlett Johansson"),
            "For an energetic mood", 78),
        movie("m12", "Get Out", "A young man uncovers the disturbing secret of his girlfriend's family.",
            listOf("Horror", "Thriller"), 104, "2017", "tFXcEccSQMf3lfhfXKSU9iRBpa3", 7.7,
            "Jordan Peele", listOf("Daniel Kaluuya", "Allison Williams"),
            "For a night of thrills", 76)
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
        dateOfBirth = "2001-05-14", gender = "boy", bio = "Sci-fi fan and Christopher Nolan enthusiast.",
        avatar = null, country = "Tunisia", preferredLanguages = listOf("French", "English"),
        favoriteGenres = listOf("Sci-Fi", "Thriller", "Drama"), watchFrequency = "weekly",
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


    // ---- Données des nouveaux écrans (bandes-annonces, acteurs, playlists, événements) ----
    private val trailerKeys = mapOf(
        "m1" to "YoHD9XEInc0", "m2" to "zSWdZVtXT7E", "m3" to "EXeTwQWrcwY", "m4" to "5xH0HfJHsaY",
        "m5" to "n9xhJrPXop4", "m6" to "0pdqf4P9MB8", "m7" to "ByXuk9QqQkk", "m8" to "zAGVQLHvwOY",
        "m9" to "Ga6RYejo6Hk", "m10" to "6hB3S9bIaco", "m11" to "TcMBFSGVi1c", "m12" to "DzfpyUB60YY"
    )
    private fun thumb(key: String) = "https://img.youtube.com/vi/$key/hqdefault.jpg"

    private fun trailers() = listOf("m5", "m2", "m3", "m11", "m1", "m4").map(::byId).map { m ->
        val k = trailerKeys.getValue(m.id)
        DailyTrailer(m.id, m.title, m.posterUrl, m.backdropUrl, m.rating, m.releaseDate, "t-${m.id}", k,
            "${m.title}: Official Trailer", thumb(k), "https://www.youtube.com/watch?v=$k", "2026-12-08T09:00:00Z")
    }

    private fun videos(id: String): MovieVideosResponse {
        val k = trailerKeys[id] ?: "YoHD9XEInc0"
        val v = MovieVideo("v-$id", k, "Official Trailer", "YouTube", "Trailer", 1080, true,
            "2026-01-01T00:00:00Z", "https://www.youtube.com/watch?v=$k", thumb(k))
        return MovieVideosResponse(listOf(v), listOf(v), emptyList(), v)
    }

    private fun prov(id: Int, name: String, logo: String) = WatchProvider(id, name, "/$logo.jpg", null, id)
    private fun providers() = WatchProvidersResponse(
        flatrate = listOf(prov(8, "Netflix", "pbpMk2JmcoNnQwx5JGpXngfoWtp"), prov(337, "Disney Plus", "97yvRBw1GzX7fXprcF80er19ot"),
            prov(119, "Amazon Prime Video", "dQeAar5H991VYporEjUspolDarG")),
        rent = listOf(prov(2, "Apple TV", "9ghgSC0MA082EL6HLCW3GalykFD")), buy = emptyList(), link = null
    )

    private data class A(val id: Int, val name: String, val photo: String, val bio: String, val born: String, val place: String, val films: List<String>, val genres: List<String>)
    private val actors = listOf(
        A(6193, "Leonardo DiCaprio", "wo2hJpn04vbtmh0B9utCFdsQhxM", "American actor and producer, Oscar winner for The Revenant. Frequent collaborator of Martin Scorsese and Christopher Nolan.", "1974-11-11", "Los Angeles, California, USA", listOf("m1"), listOf("Drama", "Thriller", "Sci-Fi")),
        A(1190668, "Timothée Chalamet", "BE2sdjpgsa2rNTFa66f7upkaOP", "French-American actor known for Call Me by Your Name and as Paul Atreides in Dune.", "1995-12-27", "New York, USA", listOf("m5", "m2"), listOf("Drama", "Sci-Fi", "Romance")),
        A(2037, "Cillian Murphy", "llkbyWKwpfowZ6C8peBjIV9jj99", "Irish actor, Oscar winner for Oppenheimer and a long-time Christopher Nolan collaborator.", "1976-05-25", "Douglas, Cork, Ireland", listOf("m1", "m3"), listOf("Drama", "Thriller", "Sci-Fi")),
        A(505710, "Zendaya", "3WdOloHpjtjL96uVOhFRRCcYSwq", "American actress and singer, Chani in Dune and Rue in Euphoria.", "1996-09-01", "Oakland, California, USA", listOf("m5"), listOf("Drama", "Sci-Fi", "Action"))
    )
    private fun photo(a: A) = "https://image.tmdb.org/t/p/w500/${a.photo}.jpg"
    private fun actorDetails(a: A) = ActorDetails(
        id = a.id, name = a.name, biography = a.bio, birthday = a.born, placeOfBirth = a.place,
        knownForDepartment = "Acting", profilePath = "/${a.photo}.jpg", profileUrl = photo(a), popularity = 85.0,
        totalMovies = 38, averageRating = "7.6", topGenres = a.genres,
        profileImages = listOf(ProfileImage(photo(a), 0.667, 750, 500)),
        recentMovies = (a.films + listOf("m2", "m4", "m6")).distinct().take(5).map(::byId).map {
            ActorMovie(it.id, it.title, "", it.releaseDate, null, it.posterUrl, it.rating)
        },
        genreDistribution = a.genres.mapIndexed { i, g -> GenreCount(g, 14 - i * 4, 40.0 - i * 12) },
        decadeStats = listOf(DecadeStats("2000s", 12, 7.4, a.genres[0], null), DecadeStats("2010s", 16, 7.8, a.genres[0], null), DecadeStats("2020s", 10, 7.5, a.genres[1], null))
    )
    private val rumors = listOf(
        ActorRumor("r1", 1190668, "Timothée Chalamet", photo(actors[1]), "upcoming_project", "Dune: Messiah confirmed for 2026",
            "Timothée Chalamet returns as Paul Atreides in the third chapter directed by Denis Villeneuve.", "$TMDB/d5NXSklXo0qyIYkgV94XAgMIckC.jpg", "2026-12-05", "TMDB", true),
        ActorRumor("r2", 2037, "Cillian Murphy", photo(actors[2]), "trending", "New project with Christopher Nolan?",
            "After Oppenheimer, Cillian Murphy is reportedly in talks to reunite with Nolan on his next film.", "$TMDB/9gk7adHYeDvHkCSEqAvQNLV5Uge.jpg", "2026-12-03", "Variety", false),
        ActorRumor("r3", 6193, "Leonardo DiCaprio", photo(actors[0]), "recent_release", "DiCaprio tops the most followed actors",
            "Leonardo DiCaprio remains the most followed actor in the MOVIQ community this month.", "$TMDB/9gk7adHYeDvHkCSEqAvQNLV5Uge.jpg", "2026-12-01", "MOVIQ", true),
        ActorRumor("r4", 505710, "Zendaya", photo(actors[3]), "upcoming_project", "Zendaya joins a new sci-fi movie",
            "She is expected to headline a project shooting in 2027.", "$TMDB/d5NXSklXo0qyIYkgV94XAgMIckC.jpg", "2026-11-28", "Deadline", false)
    )

    private fun wl(id: String, name: String, desc: String, ids: List<String>, def: Boolean = false) = Watchlist(
        id, profile.id, name, desc, ids.map(::byId).map { WatchlistMovie(it.id, "2026-12-01T20:00:00Z", it) }, def,
        "2026-10-01T10:00:00Z", "2026-12-08T10:00:00Z")
    private val watchlists = listOf(
        wl("w1", "This Weekend", "My weekend picks", listOf("m5", "m2", "m4", "m12"), true),
        wl("w2", "Nolan", "Every Christopher Nolan movie", listOf("m1", "m2", "m3")),
        wl("w3", "Family Night", "Movies for everyone", listOf("m9", "m7", "m6"))
    )

    private val eventsJson = """[
      {"_id":"e1","type":"Oscars","name":"Oscars 2027","edition":99,"description":"The 99th Academy Awards honor the best films of the year.","startDate":"2027-03-14T00:00:00Z","endDate":"2027-03-14T23:59:00Z","status":"À venir","logoUrl":null,"bannerUrl":"$TMDB/gEU2QniE6E77NI6lCU6MxlNBvIx.jpg","totalParticipants":1284,"totalPredictions":5630},
      {"_id":"e2","type":"Golden Globes","name":"Golden Globes 2027","edition":84,"description":"The Golden Globes celebrate the year's best movies and TV series.","startDate":"2027-01-10T00:00:00Z","endDate":"2027-01-10T23:59:00Z","status":"À venir","logoUrl":null,"bannerUrl":"$TMDB/d5NXSklXo0qyIYkgV94XAgMIckC.jpg","totalParticipants":842,"totalPredictions":3105},
      {"_id":"e3","type":"César","name":"César 2027","edition":52,"description":"The 52nd César Awards for French cinema.","startDate":"2027-02-26T00:00:00Z","endDate":"2027-02-26T23:59:00Z","status":"À venir","logoUrl":null,"bannerUrl":"$TMDB/uDO8zWDhfWwoFdKS4fzkUJt0Rf0.jpg","totalParticipants":516,"totalPredictions":1987},
      {"_id":"e4","type":"Festival de Cannes","name":"Festival de Cannes 2026","edition":79,"description":"The Palme d'Or and the festival's official selection.","startDate":"2026-05-12T00:00:00Z","endDate":"2026-05-23T23:59:00Z","status":"Terminé","logoUrl":null,"bannerUrl":"$TMDB/7IiTTgloJzvGI1TAYymCfbfl3vT.jpg","totalParticipants":930,"totalPredictions":4211}
    ]"""

    private var rouletteIndex = 0
    private val rouletteOrder = listOf("m5", "m4", "m2", "m6", "m3", "m9", "m12", "m7", "m1", "m10", "m8", "m11")
    private fun nextRoulette() = RouletteMovieResponse(byId(rouletteOrder[rouletteIndex++ % rouletteOrder.size]), true, 20, null)


    // ---------- Community (demo) ----------
    private fun u(id: String, name: String) = """{"_id":"$id","email":"$name@moviq.app","username":"$name"}"""
    private fun post(id: String, user: String, mid: String, text: String, mood: String, likes: Int, comments: Int, ago: String): String {
        val m = byId(mid)
        return """{"_id":"$id","user":$user,"tmdb_movie_id":${100 + id.length},"movie_data":{"title":"${m.title}","poster":"${m.posterUrl}","genres":["${m.genre.firstOrNull() ?: "Drama"}"],"releaseDate":"${m.releaseDate}","rating":${m.rating}},"content":"$text","mood":"$mood","tags":["${m.title.replace(" ", "")}","MovieNight"],"likes_count":$likes,"comments_count":$comments,"createdAt":"$ago","updatedAt":"$ago","isLikedByCurrentUser":${likes % 2 == 0}}"""
    }
    private val postsJson by lazy { """{"data":[""" + listOf(
        post("p1", u("u2", "sarah.films"), "m1", "Rewatched Inception tonight. The hallway fight still has no business being this good.", "excited", 248, 32, "2026-12-09T19:40:00Z"),
        post("p2", u("u3", "cinephile_amine"), "m3", "Dune is pure visual poetry. Hans Zimmer deserved every award.", "happy", 187, 21, "2026-12-09T17:10:00Z"),
        post("p3", u("u4", "nour.watches"), "m5", "Parasite's third act had me holding my breath for 20 minutes straight.", "thriller", 312, 44, "2026-12-09T14:05:00Z"),
        post("p4", u("u5", "yassine_dev"), "m7", "Interstellar soundtrack + rain outside = the perfect Sunday.", "sad", 156, 18, "2026-12-08T21:30:00Z")
    ).joinToString(",") + """],"hasMore":false,"total":4,"page":1,"limit":10,"totalPages":1}""" }
    private fun meme(id: String, mid: String, top: String, bottom: String, likes: Int): String {
        val m = byId(mid)
        return """{"_id":"$id","userId":"u2","tmdbId":${100 + likes},"tmdbType":"movie","title":"${m.title}","posterPath":"${m.posterUrl}","templateId":"t1","templateName":"Classic","captions":{"top":"$top","bottom":"$bottom"},"memeUrl":"${m.backdropUrl}","creationMethod":"ai","isPublic":true,"likes":$likes,"shares":${likes / 4},"createdAt":"2026-12-09T10:00:00Z"}"""
    }
    private val memesJson by lazy { """{"memes":[""" + listOf(
        meme("me1", "m1", "When the movie ends", "But you're still not sure if it's a dream", 421),
        meme("me2", "m3", "Me after one episode", "The spice must flow", 318),
        meme("me3", "m7", "One hour on that planet", "Seven years on my watchlist", 502),
        meme("me4", "m5", "Rich family's basement", "Plot twist incoming", 276)
    ).joinToString(",") + """],"total":4,"page":1,"limit":20,"hasMore":false}""" }
    private fun aiChar(id: String, name: String, media: String, photo: String) =
        """{"_id":"$id","name":"$name","source_media":"$media","tmdb_id":null,"avatar_url":"https://image.tmdb.org/t/p/w185$photo","avatar_source_url":null,"tvdb_character_id":null,"media_type":"movie"}"""
    private val aiChars by lazy { listOf(
        Triple("ac1", "Tony Stark", "Iron Man") to "/5qHNjhtjMD4YWH3UP0rm4tKwxCL.jpg",
        Triple("ac2", "Thomas Shelby", "Peaky Blinders") to "/llkbyWKwpfowZ6C8peBjIV9jj99.jpg",
        Triple("ac3", "Paul Atreides", "Dune") to "/BE2sdjpgsa2rNTFa66f7upkaOP.jpg",
        Triple("ac4", "Dom Cobb", "Inception") to "/wo2hJpn04vbtmh0B9utCFdsQhxM.jpg"
    ) }
    private val aiLast = listOf("Genius, billionaire, playboy, philanthropist. What do you need?", "By order of the Peaky Blinders.", "The spice must flow.", "Dreams feel real while we're in them.")
    private val aiChatsJson by lazy { "[" + aiChars.mapIndexed { i, (c, ph) ->
        """{"chatId":"ch${i + 1}","character":${aiChar(c.first, c.second, c.third, ph)},"lastMessage":"${aiLast[i]}","lastMessageRole":"assistant","lastMessageAt":"2026-12-09T1${8 - i}:00:00Z"}"""
    }.joinToString(",") + "]" }
    private val articlesJson = """[
 {"_id":"a1","title":"Christopher Nolan's The Odyssey: first footage revealed","link":"https://example.com/1","image":"$TMDB/xlaY2zyzMfkhk0HSC5VUwzoZPU1.jpg"},
 {"_id":"a2","title":"Dune: Part Three officially starts filming","link":"https://example.com/2","image":"$TMDB/d5NXSklXo0qyIYkgV94XAgMIckC.jpg"},
 {"_id":"a3","title":"The 10 most anticipated movies of 2027","link":"https://example.com/3","image":"$TMDB/gEU2QniE6E77NI6lCU6MxlNBvIx.jpg"},
 {"_id":"a4","title":"Interstellar returns to IMAX for its anniversary","link":"https://example.com/4","image":"$TMDB/rAiYTfKGqDCRIIqo664sY9XZIvQ.jpg"}]"""
    private val ytJson = """[
 {"videoId":"YoHD9XEInc0","url":"https://youtu.be/YoHD9XEInc0","title":"Inception — Full Review: A Masterpiece of Modern Cinema","channel_name":"CineCritic","description":"Why Inception still holds up."},
 {"videoId":"zSWdZVtXT7E","url":"https://youtu.be/zSWdZVtXT7E","title":"Interstellar Explained in 10 Minutes","channel_name":"Movie Lab","description":"Time, gravity and love."},
 {"videoId":"n9xhJrPXop4","url":"https://youtu.be/n9xhJrPXop4","title":"Dune: Visual Breakdown","channel_name":"Frame by Frame","description":"Villeneuve's cinematography."}]"""


    private val emojiJson = """[
 {"emojis":"🦁👑🌅","answer":"The Lion King"},
 {"emojis":"🚢🧊💔","answer":"Titanic"},
 {"emojis":"🌀💤🏙️","answer":"Inception"},
 {"emojis":"🦇🃏🌃","answer":"The Dark Knight"},
 {"emojis":"🚀🌽⏳","answer":"Interstellar"},
 {"emojis":"🏜️🪱👁️","answer":"Dune"},
 {"emojis":"🐟🔍🌊","answer":"Finding Nemo"},
 {"emojis":"🧙‍♂️💍🌋","answer":"The Lord of the Rings"},
 {"emojis":"👻🚫📞","answer":"Ghostbusters"},
 {"emojis":"🦖🏝️🧬","answer":"Jurassic Park"}]"""
    private fun aiHistory(id: String): String {
        val (c, ph) = aiChars.firstOrNull { it.first.first == id } ?: aiChars[0]
        val lines = when (id) {
            "ac2" -> listOf("assistant" to "By order of the Peaky Blinders. What brings you to Birmingham?", "user" to "Which movie should I watch tonight?", "assistant" to "Something with ambition. Try The Godfather. Family, business, and nobody gets to say no twice.")
            "ac3" -> listOf("assistant" to "The spice must flow. Ask me anything about Arrakis.", "user" to "What's the best sci-fi movie ever?", "assistant" to "Fear is the mind-killer, but I'd still say Interstellar. Time, love, and the stars.")
            "ac4" -> listOf("assistant" to "Dreams feel real while we're in them.", "user" to "Is the top still spinning?", "assistant" to "I didn't look. I chose to go home to my children. That was the point.")
            else -> listOf("assistant" to "Genius, billionaire, playboy, philanthropist. What do you need?", "user" to "Recommend me a movie like Iron Man", "assistant" to "Easy. Watch The Dark Knight. Different suit, same idea: a hero who builds his own rules.", "user" to "And something more fun?", "assistant" to "Guardians of the Galaxy. Great music, a talking raccoon, and almost as charming as me.")
        }
        val msgs = lines.mapIndexed { i, (r, t) -> """{"_id":"msg$i","role":"$r","content":"$t","createdAt":"2026-12-09T18:0$i:00Z"}""" }.joinToString(",")
        return """{"chatId":"ch-$id","character":${aiChar(c.first, c.second, c.third, ph)},"messages":[$msgs]}"""
    }

    private fun json(text: String, scope: MockRequestHandleScope) =
        scope.respond(text, HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))


    private fun withProd(m: Movie, company: ProductionCompany, writer: Writer) = MovieWithProduction(
        m.id, m.title, m.synopsis, m.genre, m.duration, m.releaseDate, m.posterUrl, m.backdropUrl, m.rating,
        m.actors, m.director, null, listOf(company), listOf(writer))
    private fun cousins(id: String): CinematicCousins {
        val syncopy = ProductionCompany(9996, "Syncopy", null)
        val nolan = Writer(525, "Christopher Nolan", "Screenplay")
        val src = byId(id)
        return CinematicCousins(withProd(src, syncopy, nolan), syncopy, nolan,
            listOf("m2", "m3", "m1", "m5").filter { it != src.id }.take(3).map { withProd(byId(it), syncopy, nolan) },
            "Strong", "These movies share the same studio and writer as ${src.title}.")
    }

    private val characters = listOf(
        CineTalkCharacter("c1", "Dom Cobb", "m1", photo(actors[0]), "You know how to tell you're dreaming? You never remember how it started. Ask me anything.", "Actor", "Dom Cobb", "Inception"),
        CineTalkCharacter("c2", "Robert Fischer", "m1", photo(actors[2]), "My father left me an empire… and a lot of questions. What do you want to know?", "Actor", "Robert Fischer", "Inception"),
        CineTalkCharacter("c3", "Paul Atreides", "m5", photo(actors[1]), "Arrakis taught me patience. Let's talk about the desert, or whatever brings you here.", "Actor", "Paul Atreides", "Dune"),
        CineTalkCharacter("c4", "Chani", "m5", photo(actors[3]), "The Fremen don't trust easily. But I'm listening.", "Actor", "Chani", "Dune")
    )
    private fun characterReply(body: String?): String {
        val q = body?.let { Regex("\"message\"\\s*:\\s*\"([^\"]*)\"").find(it)?.groupValues?.get(1) }?.lowercase().orEmpty()
        val who = body?.let { Regex("\"characterId\"\\s*:\\s*\"([^\"]*)\"").find(it)?.groupValues?.get(1) } ?: "c1"
        return when {
            who == "c1" && ("top" in q || "ending" in q || "end" in q) -> "The spinning top? What matters isn't whether it falls. It's that I finally chose to look at my children."
            who == "c1" -> "An idea is the most resilient parasite. Once it takes hold, it's almost impossible to get rid of. That's why we always go deeper."
            who == "c3" -> "Fear is the mind-killer… but on Arrakis, the spice decides everything."
            else -> "Good question! It's all in the details, watch it a second time and you'll see."
        }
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
                hasCompletedSetup = true, message = "Login successful"
            )
            path.endsWith("/auth/refresh") -> TokenResponse("demo-access-token", "demo-refresh-token")
            path.endsWith("/auth/logout") -> LogoutResponse(200, "Logout successful")
            path.contains("/auth/") -> mapOf("success" to true, "message" to "OK (demo)")
            path.endsWith("/user/me") || path.endsWith("/api/users/me") -> profile
            path.endsWith("/user/avatar") -> mapOf("avatar" to "")

            path.endsWith("/api/recommendations") -> RecommendationResponse(
                movies = picksFor(body), reason = "Based on your mood, available time and favorite genres",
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
                preferredGenres = listOf("Sci-Fi", "Thriller", "Drama"),
                preferredActors = listOf("Leonardo DiCaprio", "Timothée Chalamet"),
                preferredAmbiance = listOf("Mysterious", "Epic"),
                dominantEmotion = listOf("Curious", "Excited"),
                watchingPreferences = WatchingPreferences(150, "Evening", "Friday"),
                createdAt = "2025-10-01T10:00:00Z", updatedAt = "2026-01-10T10:00:00Z"
            )
            path.endsWith("/statistics") -> ViewingStatistics(
                totalMoviesWatched = 127, totalHoursWatched = 156.5, favoriteGenre = "Sci-Fi",
                averageRating = 4.2, dominantMood = "Curious", mostWatchedActor = "Leonardo DiCaprio",
                streakDays = 7,
                genreBreakdown = mapOf("Sci-Fi" to 14, "Thriller" to 10, "Drama" to 9, "Action" to 8, "Animation" to 6),
                moodTrend = mapOf("Curious" to 12, "Excited" to 9, "Relaxed" to 8, "Happy" to 7, "Nostalgic" to 4),
                monthlyWatchedMovies = listOf(3, 4, 2, 5, 6, 4, 3, 5, 4, 3, 4, 4)
            )
            path.endsWith("/top-genres") -> mapOf("Sci-Fi" to 14, "Thriller" to 10, "Drama" to 9, "Action" to 8, "Animation" to 6)
            path.endsWith("/mood-distribution") -> mapOf("Curious" to 12, "Excited" to 9, "Relaxed" to 8, "Happy" to 7, "Nostalgic" to 4)
            path.contains("/personalized/advanced") -> listOf("m1", "m4", "m5", "m2", "m8").map(::byId)
            path.contains("/universe/cousins/") -> cousins(path.substringAfterLast("/"))
            path.contains("/cine-talk/characters/movie/") -> characters.filter { it.movie == path.substringAfterLast("/") }.ifEmpty { characters.take(2) }
            path.endsWith("/cine-talk/characters") -> characters
            path.endsWith("/cine-talk/chat") -> ChatResponse(characterReply(body))
            path.contains("/trailers/daily") -> trailers()
            path.contains("/videos/") -> videos(path.substringAfterLast("/"))
            path.contains("/watch-providers/") -> providers()
            path.contains("/reviews/rotten-tomatoes") -> return scope.respond("{}", HttpStatusCode.NotFound, headersOf(HttpHeaders.ContentType, "application/json"))
            path.endsWith("/followed-actors") && get -> actors.map(::actorDetails)
            path.contains("/followed-actors") -> mapOf("success" to true)
            path.contains("/actor/rumors") -> rumors
            path.endsWith("/rumors/saved") -> rumors.take(2)
            path.contains("/rumors/") && path.endsWith("/saved") -> mapOf("saved" to true)
            path.contains("/rumors") -> mapOf("success" to true)
            path.contains("/actor/search/") -> actorDetails(actors.firstOrNull { java.net.URLDecoder.decode(path.substringAfterLast("/"), "UTF-8").contains(it.name.substringBefore(" "), true) } ?: actors[0])
            path.contains("/recommendations/actor/") -> actorDetails(actors.firstOrNull { it.id.toString() == path.substringAfterLast("/") } ?: actors[0])
            path.contains("/movies/by-actor") -> listOf("m1", "m2", "m3", "m5").map(::byId)
            path.contains("/movies/by-country") -> {
                val c = request.url.parameters["country"].orEmpty().lowercase()
                val top = when {
                    "united states" in c || c == "usa" || c == "us" -> listOf("m1", "m2", "m3", "m11", "m6")
                    "korea" in c -> listOf("m4", "m8", "m12")
                    "japan" in c -> listOf("m7", "m9", "m6")
                    "mexico" in c -> listOf("m9", "m6", "m7")
                    "canada" in c -> listOf("m5", "m2", "m1")
                    "kingdom" in c || "england" in c -> listOf("m3", "m1", "m2")
                    "france" in c -> listOf("m6", "m1", "m10")
                    else -> emptyList()
                }
                val rest = movies.map { it.id }.sortedBy { (it + c).hashCode() }
                (top + rest).distinct().take(5).map(::byId)
            }
            path.contains("/movies/upcoming") -> listOf("m5", "m11", "m2", "m6").map(::byId)
            path.endsWith("/watchlist") && get -> watchlists
            path.contains("/watchlist/add") || path.contains("/watchlist/remove") -> watchlists[0]
            path.contains("/watchlist/") && get -> watchlists.firstOrNull { it.id == path.substringAfterLast("/") } ?: watchlists[0]
            path.contains("/watchlist") -> watchlists[0]
            path.contains("/search/suggestions") -> {
                val q = request.url.parameters["query"].orEmpty().lowercase()
                movies.filter { it.title.lowercase().contains(q) || it.director?.lowercase()?.contains(q) == true }
                    .ifEmpty { movies.take(4) }.take(5).map { SearchSuggestion(it.id, it.title, it.releaseDate, it.posterUrl) }
            }
            path.contains("/search/person") -> emptyList<Any>()
            path.contains("/search/advanced") -> {
                val q = body?.let { Regex("\"query\"\\s*:\\s*\"([^\"]*)\"").find(it)?.groupValues?.get(1) }?.lowercase().orEmpty()
                val found = movies.filter { q.isBlank() || it.title.lowercase().contains(q) || it.director?.lowercase()?.contains(q) == true || it.genre.any { g -> g.lowercase().contains(q) } }
                AdvancedSearchResponse(found.ifEmpty { movies.take(6) }, found.size.coerceAtLeast(6), 1, 1)
            }
            path.startsWith("/api/roulette/next") || path.endsWith("/roulette/swipe") -> nextRoulette()
            path.endsWith("/roulette/stats") -> RouletteStats(18, 7, mapOf("Sci-Fi" to 8, "Drama" to 5, "Thriller" to 4), 140, "2026-12-08T21:00:00Z")
            path.endsWith("/roulette/cooldown-info") -> CooldownInfo(false, 0, 0, 0, 0, null)
            path.contains("/roulette/recommendations") -> listOf("m2", "m5", "m1", "m4", "m6").map(::byId)
            path.contains("/roulette/reset") -> mapOf("success" to true)
            path.contains("/emoji-game/generate") -> return json(emojiJson, scope)
            path.contains("/emoji-game/validate") -> return json("""{"correct":true,"similarity":0.97}""", scope)
            path.contains("/characters/") && path.endsWith("/chat") -> return json(aiHistory(path.substringAfter("/characters/").substringBefore("/")), scope)
            path.contains("/vision/gemini/detect-film-subjects") -> return json("""{"decision":"film","subjects":[{"label":"Leonardo DiCaprio","type":"actor","confidence":0.96,"bounding_box":[0.19,0.04,0.48,0.45]}],"confidence":0.96,"timestamp":"2026-12-09T20:00:00Z"}""", scope)
            path.endsWith("/posts") || path.contains("/posts?") -> return json(postsJson, scope)
            path.contains("/memes/community") || path.contains("/memes/my") -> return json(memesJson, scope)
            path.endsWith("/characters/chats") -> return json(aiChatsJson, scope)
            path == "/community-scraping/articles" -> return json(articlesJson, scope)
            path.contains("/youtube/") -> return json(ytJson, scope)
            path.contains("/whatif/stories") -> return json("[]", scope)
            path == "/api/events" || path.startsWith("/api/events/status") -> return json(eventsJson, scope)
            path.contains("/movies/trending") -> listOf("m5", "m3", "m11", "m4", "m12").map(::byId)
            path.contains("/similar/") -> byId(path.substringAfterLast("/")).let { ref ->
                movies.filter { it.id != ref.id }
                    .sortedWith(compareByDescending<Movie> { m -> m.genre.count { it in ref.genre } }.thenByDescending { it.rating })
                    .take(6)
            }
            path.contains("/details/") -> byId(path.substringAfterLast("/"))
            path.endsWith("/reviews") -> mapOf("success" to true)
            path.endsWith("/api/vision/analyze") -> ImageAnalysisResponse(
                detectedItems = listOf("City at night", "Neon lights", "Rain"),
                suggestedMovies = listOf("m3", "m1", "m8").map(::byId),
                confidence = 0.87, ambiance = "Urban and mysterious"
            )
            else -> return run {
                android.util.Log.w("DEMO404", "${request.method.value} $path ${request.url.encodedQuery}")
                scope.respond(
                """{"message":"Route not simulated in demo mode"}""", HttpStatusCode.NotFound,
                headersOf(HttpHeaders.ContentType, "application/json")
            ) }
        }
        if (!get) println("🎬 [DEMO] ${request.method.value} $path")
        return scope.respond(gson.toJson(payload), HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
    }

    /** Demo-mode assistant reply (the real assistant goes through the backend and Gemini). */
    fun chatReply(question: String): String {
        val q = question.lowercase()
        fun list(vararg ids: String) = ids.map(::byId).joinToString("\n") { "• ${it.title} (${it.releaseDate?.take(4)}) — ★ ${it.rating}, ${it.duration} min" }
        return when {
            listOf("science", "sci-fi", "space", "future").any { it in q } ->
                "Here are 3 sci-fi movies for tonight:\n" + list("m2", "m1", "m5") +
                    "\n\nBased on your profile, I'd start with Interstellar."
            listOf("scary", "horror", "thrill").any { it in q } ->
                "For a night of thrills:\n" + list("m12", "m4", "m8")
            listOf("sad", "moving", "cry", "drama").any { it in q } ->
                "Movies that will touch you:\n" + list("m10", "m9", "m6")
            listOf("funny", "happy", "light", "family", "kids").any { it in q } ->
                "Something light and happy:\n" + list("m7", "m9", "m6")
            listOf("short", "little time", "quick").any { it in q } ->
                "Under 2 hours, no problem:\n" + list("m12", "m9", "m8")
            listOf("action", "energy", "adrenaline").any { it in q } ->
                "Pure action:\n" + list("m3", "m11", "m5")
            else ->
                "Based on your taste (sci-fi, thriller, drama), I recommend:\n" + list("m1", "m4", "m2") +
                    "\n\nYou can also tell me how you feel right now."
        }
    }
}
