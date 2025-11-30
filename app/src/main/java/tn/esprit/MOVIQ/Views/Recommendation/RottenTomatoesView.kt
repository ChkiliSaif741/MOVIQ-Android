package tn.esprit.MOVIQ.Views.Recommendation

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tn.esprit.MOVIQ.Models.RottenTomatoesData
import tn.esprit.MOVIQ.Models.RottenTomatoesReview

@Composable
fun RottenTomatoesView(
    rottenTomatoesData: RottenTomatoesData,
    onOpenUrl: (String) -> Unit = {}
) {
    var selectedReviewIndex by remember { mutableStateOf<Int?>(null) }
    var showAllReviews by remember { mutableStateOf(false) }
    
    val isCriticsConsensusFresh = rottenTomatoesData.rottenTomatoesScore >= 60
    val isAudienceFresh = rottenTomatoesData.audienceScore >= 60
    
    val displayedReviews = if (showAllReviews) {
        rottenTomatoesData.reviews
    } else {
        rottenTomatoesData.reviews.take(3)
    }
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black)
    ) {
        // ===== PREMIUM HEADER WITH LOGO =====
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF1F1F1F),
                            Color(0xFF141414)
                        )
                    )
                )
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Rotten Tomatoes Logo Placeholder
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFFF2241C),
                                Color(0xFFCC0D0A)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(4.dp)
                ) {
                    Text(
                        text = "RT",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "CRITIC",
                        fontSize = 6.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
            
            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Rotten Tomatoes",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Movie Critics & Audience Scores",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.7f)
                )
            }
        }
        
        // ===== SCORE SECTION =====
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF262626))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Score Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Critics Tomatometer
                Box(modifier = Modifier.weight(1f)) {
                    ScoreCard(
                        score = rottenTomatoesData.rottenTomatoesScore,
                        label = "Critics",
                        subtitle = "Tomatometer",
                        isFresh = isCriticsConsensusFresh,
                        emoji = "🍅"
                    )
                }
                
                // Audience Score
                Box(modifier = Modifier.weight(1f)) {
                    ScoreCard(
                        score = rottenTomatoesData.audienceScore,
                        label = "Audience",
                        subtitle = "Popcornmeter",
                        isFresh = isAudienceFresh,
                        emoji = "🍿"
                    )
                }
            }
            
            // Consensus Box
            val consensus = rottenTomatoesData.consensus?.trim()
            if (!consensus.isNullOrEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "CRITICS CONSENSUS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.6f),
                        letterSpacing = 0.5.sp
                    )
                    
                    Text(
                        text = cleanConsensusText(consensus),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color.White,
                        lineHeight = 20.sp,
                        maxLines = 4
                    )
                }
            }
        }
        
        // ===== REVIEWS SECTION =====
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF1A1A1A))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "TOP REVIEWS",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.6f),
                    letterSpacing = 0.5.sp
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${rottenTomatoesData.reviews.size}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Critics Reviewed",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
            }
            
            // Reviews List
            if (rottenTomatoesData.reviews.isNotEmpty()) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    displayedReviews.forEachIndexed { index, review ->
                        ReviewCardPremium(
                            review = review,
                            isExpanded = selectedReviewIndex == index,
                            onToggle = {
                                selectedReviewIndex = if (selectedReviewIndex == index) null else index
                            }
                        )
                    }
                }
                
                // Show More Button
                if (rottenTomatoesData.reviews.size > 3 && !showAllReviews) {
                    Button(
                        onClick = { showAllReviews = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White.copy(alpha = 0.05f)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Voir tous les avis (${rottenTomatoesData.reviews.size})",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFF2241C)
                        )
                    }
                }
                
                if (showAllReviews && rottenTomatoesData.reviews.size > 3) {
                    Button(
                        onClick = {
                            showAllReviews = false
                            selectedReviewIndex = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White.copy(alpha = 0.05f)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Masquer les avis",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.6f)
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.02f))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.ErrorOutline,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.5f),
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Aucune critique disponible",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                }
            }
        }
        
        // ===== CTA BUTTON =====
        if (rottenTomatoesData.url.isNotEmpty()) {
            Button(
                onClick = { onOpenUrl(rottenTomatoesData.url) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent
                ),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.OpenInNew,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Voir sur Rotten Tomatoes",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun ScoreCard(
    score: Int,
    label: String,
    subtitle: String,
    isFresh: Boolean,
    emoji: String
) {
    val scoreColor = when {
        score >= 75 -> Color(0xFFFF4D00) // Orange-red (Fresh)
        score >= 60 -> Color(0xFFF28000) // Orange
        else -> Color(0xFF4D4D4D) // Gray (Rotten)
    }
    
    val statusEmoji = if (score >= 60) "🍅" else "🍎"
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.03f))
            .border(1.dp, scoreColor.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Score Circle with Progress Ring
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(80.dp)
        ) {
            // Background circle
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.05f))
            )
            
            // Progress ring (simplified - showing score percentage)
            CircularProgressIndicator(
                progress = score / 100f,
                modifier = Modifier.fillMaxSize(),
                color = scoreColor,
                strokeWidth = 4.dp,
                trackColor = Color.White.copy(alpha = 0.1f)
            )
            
            // Emoji + Score
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = statusEmoji,
                    fontSize = 24.sp
                )
                Text(
                    text = "$score%",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
        
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
            Text(
                text = subtitle,
                fontSize = 10.sp,
                fontWeight = FontWeight.Normal,
                color = Color.White.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
private fun ReviewCardPremium(
    review: RottenTomatoesReview,
    isExpanded: Boolean,
    onToggle: () -> Unit
) {
    val isFresh = review.isFresh ?: true
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(
                Color.White.copy(alpha = if (isExpanded) 0.08f else 0.04f)
            )
            .border(
                1.dp,
                Color.White.copy(alpha = if (isExpanded) 0.12f else 0.06f),
                RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onToggle)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header with Fresh/Rotten Badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Fresh/Rotten Badge
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isFresh) "🍅" else "🍎",
                    fontSize = 14.sp
                )
                Text(
                    text = if (isFresh) "Fresh" else "Rotten",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isFresh) Color(0xFFFF4D00) else Color(0xFF999999)
                )
            }
            
            // Rating Stars
            if (review.rating.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    repeat(5) { index ->
                        Text(
                            text = if (review.rating.contains("★") && index < 4) "★" else "☆",
                            fontSize = 12.sp,
                            color = Color(0xFFFFCC00)
                        )
                    }
                }
            }
        }
        
        // Critic Name and Source
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = review.criticName,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                maxLines = 1
            )
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Article,
                    contentDescription = null,
                    modifier = Modifier.size(10.dp),
                    tint = Color.White.copy(alpha = 0.5f)
                )
                Text(
                    text = review.criticSource,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color.White.copy(alpha = 0.6f),
                    maxLines = 1
                )
            }
        }
        
        // Review Text
        Text(
            text = review.reviewText,
            fontSize = 13.sp,
            fontWeight = FontWeight.Normal,
            color = Color.White.copy(alpha = 0.85f),
            maxLines = if (isExpanded) Int.MAX_VALUE else 3,
            lineHeight = 18.sp
        )
        
        // Expand indicator
        if (!isExpanded && review.reviewText.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Appuyez pour voir plus",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.5f)
                )
                Icon(
                    imageVector = Icons.Default.ExpandMore,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Color.White.copy(alpha = 0.5f)
                )
            }
        }
    }
}

private fun cleanConsensusText(text: String): String {
    return text
        .replace("Critics Consensus\n", "")
        .replace("Read Critics Reviews", "")
        .trim()
}

