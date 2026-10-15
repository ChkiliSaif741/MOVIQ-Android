package tn.esprit.MOVIQ

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.junit.Assert.assertTrue
import org.junit.Test
import tn.esprit.MOVIQ.Models.*
import tn.esprit.MOVIQ.Models.Community.CommentsResponse
import tn.esprit.MOVIQ.Models.Community.Comment
import tn.esprit.MOVIQ.Models.Community.PostsResponse
import tn.esprit.MOVIQ.Models.Community.Post
import tn.esprit.MOVIQ.Models.Community.RepliesResponse
import tn.esprit.MOVIQ.services.ArticleDetailDTO
import tn.esprit.MOVIQ.services.CommunityArticle
import tn.esprit.MOVIQ.services.YouTubeVideoResult
import tn.esprit.MOVIQ.Models.gamification.Achievement
import tn.esprit.MOVIQ.Models.gamification.Badge
import tn.esprit.MOVIQ.Models.gamification.CollectionSet
import tn.esprit.MOVIQ.Models.gamification.GamificationProfile
import tn.esprit.MOVIQ.Models.games.LeaderboardEntry
import tn.esprit.MOVIQ.Models.games.MatchStatusResponse
import tn.esprit.MOVIQ.Models.games.ScoreResponse
import tn.esprit.MOVIQ.services.games.NineGuessQuestion
import tn.esprit.MOVIQ.services.games.ReplaySceneQuestion
import tn.esprit.MOVIQ.services.games.UnscrambleQuestion
import java.io.File
import java.lang.reflect.Type
import kotlin.reflect.full.memberProperties
import kotlin.reflect.jvm.isAccessible

/**
 * Parses every JSON file in assets/demo with the app's own data classes and reports required (non-null)
 * fields that the mock JSON leaves out, so a demo build cannot silently break a screen.
 */
class DemoAssetsTest {
    private val gson = Gson()
    private val dir = File("src/main/assets/demo")
    private val problems = mutableListOf<String>()

    private inline fun <reified T> typeOf(): Type = object : TypeToken<T>() {}.type

    private fun parse(file: String, type: Type) {
        val f = File(dir, file)
        if (!f.exists()) {
            problems += "$file: missing"
            return
        }
        try {
            check(gson.fromJson<Any?>(f.readText(), type), file)
        } catch (e: Exception) {
            problems += "$file: cannot parse (${e.message})"
        }
    }

    private fun check(value: Any?, path: String) {
        when (value) {
            null -> return
            is Enum<*> -> return
            is Collection<*> -> value.forEachIndexed { i, v -> check(v, "$path[$i]") }
            is Map<*, *> -> value.forEach { (k, v) -> check(v, "$path.$k") }
            else -> {
                val k = value::class
                if (!k.java.name.startsWith("tn.esprit")) return
                for (p in k.memberProperties) {
                    val v = try {
                        p.isAccessible = true
                        p.getter.call(value)
                    } catch (e: Throwable) {
                        continue
                    }
                    if (v == null && !p.returnType.isMarkedNullable) problems += "$path.${p.name} is null but required"
                    else check(v, "$path.${p.name}")
                }
            }
        }
    }

    @Test
    fun allDemoAssetsMatchTheModels() {
        val movies = typeOf<List<Movie>>()
        listOf("personalized", "trending", "upcoming", "by_country", "similar", "roulette_recs").forEach { parse("$it.json", movies) }
        dir.listFiles { f -> f.name.startsWith("details_") }?.forEach { parse(it.name, Movie::class.java) }
        (0..8).forEach { parse("roulette_$it.json", RouletteMovieResponse::class.java) }
        (0..2).forEach { parse("whatif_$it.json", WhatIfResponse::class.java) }

        parse("auth_login.json", LoginResponse::class.java)
        parse("me.json", UserProfile::class.java)
        parse("recommendations.json", RecommendationResponse::class.java)
        parse("quick.json", QuickSuggestion::class.java)
        parse("quick_history.json", typeOf<List<QuickSuggestion>>())
        parse("search_advanced.json", AdvancedSearchResponse::class.java)
        parse("search_suggestions.json", typeOf<List<SearchSuggestion>>())
        parse("search_person.json", typeOf<List<PersonSuggestion>>())
        parse("taste_profile.json", UserTasteProfile::class.java)
        parse("statistics.json", ViewingStatistics::class.java)
        parse("top_genres.json", typeOf<Map<String, Int>>())
        parse("mood_distribution.json", typeOf<Map<String, Int>>())
        parse("watchlist_one.json", Watchlist::class.java)
        parse("watchlist_list.json", typeOf<List<Watchlist>>())
        parse("providers.json", WatchProvidersResponse::class.java)
        parse("videos.json", MovieVideosResponse::class.java)
        parse("trailers_daily.json", typeOf<List<DailyTrailer>>())
        parse("rt.json", RottenTomatoesData::class.java)
        parse("roulette_stats.json", RouletteStats::class.java)
        parse("roulette_cooldown.json", CooldownInfo::class.java)
        parse("roulette_insights.json", PreferenceInsights::class.java)
        parse("roulette_analyze.json", AnalyzePreferencesResponse::class.java)
        parse("emoji.json", typeOf<List<tn.esprit.MOVIQ.services.games.EmojiPuzzleDto>>())
        parse("nine.json", typeOf<List<NineGuessQuestion>>())
        parse("unscramble.json", typeOf<List<UnscrambleQuestion>>())
        parse("replay.json", typeOf<List<ReplaySceneQuestion>>())
        parse("leaderboard.json", typeOf<List<LeaderboardEntry>>())
        parse("score_stats.json", tn.esprit.MOVIQ.Models.games.UserStats::class.java)
        parse("score_post.json", ScoreResponse::class.java)
        parse("match_status.json", MatchStatusResponse::class.java)
        parse("gam_profile.json", GamificationProfile::class.java)
        parse("achievements.json", typeOf<List<Achievement>>())
        parse("badges.json", typeOf<List<Badge>>())
        parse("collection.json", typeOf<List<CollectionSet>>())
        parse("whatif_stories.json", typeOf<List<SavedScenario>>())

        parse("posts_list.json", PostsResponse::class.java)
        listOf("post_default", "post_p1", "post_p2", "post_p3", "post_p4", "post_p5").forEach { parse("$it.json", Post::class.java) }
        parse("comments.json", CommentsResponse::class.java)
        parse("comment_one.json", Comment::class.java)
        parse("replies.json", RepliesResponse::class.java)
        parse("articles.json", typeOf<List<CommunityArticle>>())
        parse("article_default.json", ArticleDetailDTO::class.java)
        parse("meme_templates.json", typeOf<List<MemeTemplate>>())
        parse("memes_community.json", PaginatedMemes::class.java)
        parse("memes_my.json", PaginatedMemes::class.java)
        parse("meme_one.json", Meme::class.java)
        parse("meme_search.json", TmdbSearchResult::class.java)
        parse("characters_chats.json", typeOf<List<AiCharacterChatListItem>>())
        parse("characters_chat.json", AiCharacterChatWithHistory::class.java)
        parse("character_new.json", AiCharacter::class.java)
        parse("cinetalk_characters.json", typeOf<List<CineTalkCharacter>>())
        (0..2).forEach { parse("cinetalk_reply_$it.json", ChatResponse::class.java) }
        parse("cineear.json", AudioAnalysisResult::class.java)
        parse("youtube_results.json", typeOf<List<YouTubeVideoResult>>())
        parse("actor.json", ActorDetails::class.java)
        parse("rumors.json", typeOf<List<ActorRumor>>())

        File("build").mkdirs()
        File("build/demo-assets-report.txt").writeText(if (problems.isEmpty()) "OK: all demo assets match the models" else problems.joinToString("\n"))
        assertTrue("Demo asset problems:\n" + problems.joinToString("\n"), problems.isEmpty())
    }
}
