package tn.esprit.MOVIQ.services.games

import io.ktor.client.call.body
import io.ktor.client.request.headers
import io.ktor.client.request.post
import io.ktor.client.request.get
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import tn.esprit.MOVIQ.Models.games.CreateScoreDto
import tn.esprit.MOVIQ.Models.games.ScoreResponse
import tn.esprit.MOVIQ.utils.KtorConfig

class ScoreService {
    private val client = KtorConfig.client
    private val baseUrl = KtorConfig.BASE_URL + "/scores"

    suspend fun submitScore(accessToken: String, dto: CreateScoreDto): ScoreResponse? {
        return try {
            val response: ScoreResponse = client.post(baseUrl) {
                headers {
                    append(HttpHeaders.Authorization, "Bearer $accessToken")
                }
                contentType(ContentType.Application.Json)
                setBody(dto)
            }.body()
            
            // Post-process for testing and duplicate prevention
            processGamificationResponse(response, accessToken)
        } catch (e: Exception) {
            e.printStackTrace()
            // Fallback for offline/error: Generate a local response so the user still gets "XP" and "Cards"
            val fallbackResponse = ScoreResponse(
                id = "local_${System.currentTimeMillis()}",
                userId = dto.userId,
                totalScore = dto.totalScore,
                gamification = tn.esprit.MOVIQ.Models.gamification.GamificationGameResult(
                    xpGained = dto.totalScore, // Award full score as XP in offline mode
                    levelUp = false,
                    currentLevel = 1,
                    achievementsUnlocked = emptyList(),
                    droppedCard = null // Will be populated by processGamificationResponse
                )
            )
            processGamificationResponse(fallbackResponse, accessToken)
        }
    }

    companion object {
        // Track recently won cards globally to prevent duplicates across games
        private val recentlyWonCards = mutableSetOf<String>()
        // Cache for all available cards from backend
        private var cachedAllCards: List<tn.esprit.MOVIQ.Models.gamification.Card>? = null
    }
    private val gamificationService = tn.esprit.MOVIQ.services.GamificationService()
    
    suspend fun submitEmojiScore(
        submission: tn.esprit.MOVIQ.Models.games.ScoreSubmission,
        accessToken: String? = null
    ): ScoreResponse? {
        // Mapping ScoreSubmission to CreateScoreDto for backend consistency
        val dto = CreateScoreDto(
            userId = submission.userId,
            username = submission.username,
            gameMode = submission.gameMode,
            totalScore = submission.totalScore,
            difficulty = submission.difficulty,
            baseScore = submission.baseScore,
            difficultyMultiplier = submission.difficultyMultiplier,
            timeBonus = submission.timeBonus,
            timeTaken = submission.timeTaken.toInt(),
            correctAnswers = submission.correctAnswers,
            totalQuestions = submission.totalQuestions
        )
        
        return try {
            val response: ScoreResponse = client.post(baseUrl) {
                contentType(ContentType.Application.Json)
                setBody(dto)
            }.body()
            
            // Post-process for testing and duplicate prevention
            processGamificationResponse(response, accessToken)
        } catch (e: Exception) {
            e.printStackTrace()
            // Fallback for offline/error: Generate a local response so the user still gets "XP" and "Cards"
            val fallbackResponse = ScoreResponse(
                id = "local_${System.currentTimeMillis()}",
                userId = dto.userId,
                totalScore = dto.totalScore,
                gamification = tn.esprit.MOVIQ.Models.gamification.GamificationGameResult(
                    xpGained = dto.totalScore, // Award full score as XP in offline mode
                    levelUp = false,
                    currentLevel = 1,
                    achievementsUnlocked = emptyList(),
                    droppedCard = null // Will be populated by processGamificationResponse
                )
            )
            processGamificationResponse(fallbackResponse, accessToken)
        }
    }
    
    
    
    private suspend fun processGamificationResponse(
        response: ScoreResponse,
        accessToken: String?
    ): ScoreResponse {
        val gamification = response.gamification ?: return response
        
        // Ensure we always try to drop a card for engagement
        val shouldDropCard = true 
        
        // 1. Determine the Card Pool (Real vs Fallback)
        var poolCards: List<tn.esprit.MOVIQ.Models.gamification.Card> = emptyList()
        
        if (accessToken != null) {
            try {
                // Check cache first
                if (cachedAllCards == null) {
                    val sets = gamificationService.getCollection(accessToken)
                    val fetchedCards = sets.flatMap { it.cards ?: emptyList() }
                    if (fetchedCards.isNotEmpty()) {
                        cachedAllCards = fetchedCards
                    }
                }
                poolCards = cachedAllCards ?: emptyList()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        
        // 2. Fallback to Mock Cards if offline or fetch failed
        if (poolCards.isEmpty()) {
            poolCards = listOf(
                tn.esprit.MOVIQ.Models.gamification.Card(
                    id = "card_shawshank",
                    title = "The Shawshank Redemption",
                    imageUrl = "https://image.tmdb.org/t/p/w500/q6y0Go1tsGEsmtFryDOJo3dEmqu.jpg",
                    rarity = "RARE",
                    collectionSetId = "classics",
                    type = "MOVIE_POSTER"
                ),
                tn.esprit.MOVIQ.Models.gamification.Card(
                    id = "card_godfather",
                    title = "The Godfather",
                    imageUrl = "https://image.tmdb.org/t/p/w500/3bhkrj58Vtu7enYsRolD1fZdja1.jpg",
                    rarity = "LEGENDARY",
                    collectionSetId = "classics",
                    type = "MOVIE_POSTER"
                ),
                tn.esprit.MOVIQ.Models.gamification.Card(
                    id = "card_pulp",
                    title = "Pulp Fiction",
                    imageUrl = "https://image.tmdb.org/t/p/w500/d5iIlFn5s0ImszYzBPb8JPIfbXD.jpg",
                    rarity = "EPIC",
                    collectionSetId = "90s",
                    type = "MOVIE_POSTER"
                ),
                tn.esprit.MOVIQ.Models.gamification.Card(
                    id = "card_inception",
                    title = "Inception",
                    imageUrl = "https://image.tmdb.org/t/p/w500/9gk7adHYeDvHkCSEqAvQNLV5Uge.jpg",
                    rarity = "EPIC",
                    collectionSetId = "modern",
                    type = "MOVIE_POSTER"
                ),
                tn.esprit.MOVIQ.Models.gamification.Card(
                    id = "card_interstellar",
                    title = "Interstellar",
                    imageUrl = "https://image.tmdb.org/t/p/w500/gEU2QniE6E77NI6lCU6MxlNBvIx.jpg",
                    rarity = "RARE",
                    collectionSetId = "modern",
                    type = "MOVIE_POSTER"
                ),
                tn.esprit.MOVIQ.Models.gamification.Card(
                    id = "card_darkknight",
                    title = "The Dark Knight",
                    imageUrl = "https://image.tmdb.org/t/p/w500/qJ2tW6WMUDux911r6m7haRef0WH.jpg",
                    rarity = "LEGENDARY",
                    collectionSetId = "superhero",
                    type = "MOVIE_POSTER"
                ),
                tn.esprit.MOVIQ.Models.gamification.Card(
                    id = "card_forrest",
                    title = "Forrest Gump",
                    imageUrl = "https://image.tmdb.org/t/p/w500/arw2vcBveWOVZr6pxd9XTd1TdQa.jpg",
                    rarity = "RARE",
                    collectionSetId = "classics",
                    type = "MOVIE_POSTER"
                ),
                tn.esprit.MOVIQ.Models.gamification.Card(
                    id = "card_matrix",
                    title = "The Matrix",
                    imageUrl = "https://image.tmdb.org/t/p/w500/f89U3ADr1oiB1s9GkdPOEpXUk5H.jpg",
                    rarity = "EPIC",
                    collectionSetId = "scifi",
                    type = "MOVIE_POSTER"
                ),
                tn.esprit.MOVIQ.Models.gamification.Card(
                    id = "card_fightclub",
                    title = "Fight Club",
                    imageUrl = "https://image.tmdb.org/t/p/w500/pB8BM7pdSp6B6Ih7QZ4DrQ3PmJK.jpg",
                    rarity = "EPIC",
                    collectionSetId = "90s",
                    type = "MOVIE_POSTER"
                ),
                tn.esprit.MOVIQ.Models.gamification.Card(
                    id = "card_parasite",
                    title = "Parasite",
                    imageUrl = "https://image.tmdb.org/t/p/w500/7IiTTgloJzvGI1TAYymCfbfl3vT.jpg",
                    rarity = "LEGENDARY",
                    collectionSetId = "modern",
                    type = "MOVIE_POSTER"
                )
            )
        }
        
        // 3. Get user's owned cards to avoid duplicates
        val ownedCardIds = if (accessToken != null) {
            try {
                val profile = gamificationService.getProfile(accessToken)
                profile?.collectionCards?.map { it.cardId }?.toSet() ?: emptySet()
            } catch (e: Exception) {
                e.printStackTrace()
                emptySet()
            }
        } else {
            emptySet()
        }
        
        val originalCard = gamification.droppedCard
        
        // RADICAL SOLUTION: We trust the backend completely for card drops. 
        // We no longer "invent" cards on the client (visual freebies) to ensure
        // everything you see is accurately persisted in the database.
        
        if (originalCard != null) {
            println("✅ Won card from backend: ${originalCard.title}")
            recentlyWonCards.add(originalCard.id)
            if (recentlyWonCards.size > 20) {
                 recentlyWonCards.remove(recentlyWonCards.first())
            }
        }
        
        return response
    }

    suspend fun getLeaderboard(gameMode: String): List<tn.esprit.MOVIQ.Models.games.LeaderboardEntry> {
        return try {
             client.get("$baseUrl/leaderboard") {
                 url {
                     parameters.append("gameMode", gameMode)
                 }
             }.body()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun getUserStats(userId: String): tn.esprit.MOVIQ.Models.games.UserStats? {
        return try {
            client.get("$baseUrl/stats?userId=$userId").body()
        } catch (e: Exception) {
            e.printStackTrace()
             // Return dummy for now if fails, to avoid crashes
            tn.esprit.MOVIQ.Models.games.UserStats(userId, 0, 0, 0, 0)
        }
    }

    suspend fun getUserRank(userId: String, gameMode: String): Int {
         return try {
             // Assuming backend returns an integer or object
             // For now, return 0 if failed
             0
         } catch (e: Exception) {
             0
         }
    }
}
