package tn.esprit.MOVIQ.Models.gamification

import com.google.gson.annotations.SerializedName

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val iconUrl: String,
    val category: String, // GAMEPLAY, SOCIAL, COLLECTION
    val condition: AchievementCondition?,
    val reward: AchievementReward?
)

data class AchievementCondition(
    val type: String,
    val target: Int,
    val gameMode: String?
)

data class AchievementReward(
    val xp: Int,
    val badgeId: String?,
    val cardRandomRarity: String?
)

data class Badge(
    val id: String,
    val name: String,
    val iconUrl: String,
    val rarity: String // COMMON, RARE, EPIC, LEGENDARY
)

data class Card(
    val id: String,
    val title: String,
    val imageUrl: String,
    val rarity: String, // COMMON, RARE, EPIC, LEGENDARY
    val collectionSetId: String,
    val type: String // MOVIE_POSTER, SCENE, CHARACTER
)

data class CollectionSet(
    val id: String,
    val name: String,
    val cardIds: List<String>,
    val completionReward: CompletionReward?,
    // Enriched on frontend if needed or fully populated from backend
    val cards: List<Card>? = null
)

data class CompletionReward(
    val badgeId: String,
    val xp: Int
)

data class GamificationProfile(
    val stats: UserStats,
    val equippedBadge: Badge?,
    val badges: List<Badge>,
    val achievements: List<Achievement>,
    val collectionCards: List<UserCard>,
    val collectionCount: Int
)

data class UserCard(
    val cardId: String,
    val acquiredAt: String,
    val isNew: Boolean
)

data class UserStats(
    val xp: Int,
    val level: Int
)

data class GamificationGameResult(
    val xpGained: Int,
    val levelUp: Boolean,
    val currentLevel: Int,
    val achievementsUnlocked: List<Achievement>,
    val droppedCard: Card?
)
