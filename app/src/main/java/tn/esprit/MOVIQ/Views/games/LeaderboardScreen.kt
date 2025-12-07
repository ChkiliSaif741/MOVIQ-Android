package tn.esprit.MOVIQ.Views.games

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import tn.esprit.MOVIQ.Models.games.LeaderboardEntry
import tn.esprit.MOVIQ.viewmodels.games.LeaderboardViewModel

@Composable
fun LeaderboardScreen(
    onBack: () -> Unit,
    userId: String? = null,
    vm: LeaderboardViewModel = viewModel()
) {
    println("🏆 LeaderboardScreen initialized with userId: $userId")
    
    // Load data when screen opens or userId changes
    LaunchedEffect(userId) {
        println("🔄 Loading leaderboard data for userId: $userId")
        vm.loadLeaderboard(userId)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF000000),
                        Color(0xFF240027),
                        Color(0xFF3A0067)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // HEADER
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Default.ChevronLeft,
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Leaderboard",
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Emoji Movie Champions",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 14.sp
                    )
                }

                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = Color(0xFFFFD700),
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // SCROLLABLE CONTENT
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
            if (vm.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = Color(0xFFD178FF),
                        strokeWidth = 3.dp
                    )
                }
            } else if (vm.errorMessage != null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            vm.errorMessage ?: "Unknown error",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { vm.loadLeaderboard(userId) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFB86BFF)
                            )
                        ) {
                            Text("Retry")
                        }
                    }
                }
            } else if (vm.leaderboard.isEmpty()) {
                println("📋 Leaderboard is empty")
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No scores yet. Be the first!",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 16.sp
                    )
                }
            } else {
                println("📋 Rendering leaderboard with ${vm.leaderboard.size} entries")
                
                // TOP 3 PODIUM
                val top3 = vm.leaderboard.take(3)
                println("🏆 Top 3: ${top3.size} players")
                
                if (top3.isNotEmpty()) {
                    PodiumDisplay(top3, userId)
                    Spacer(modifier = Modifier.height(24.dp))
                }

                // REMAINING PLAYERS
                val remaining = vm.leaderboard.drop(3)
                println("📋 Remaining: ${remaining.size} players")
                
                if (remaining.isNotEmpty()) {
                    Text(
                        "Other Players",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        remaining.forEach { entry ->
                            println("👤 Rendering player: ${entry.username}")
                            PlayerCard(entry, entry.userId == userId)
                        }
                    }
                }
                    }
                }
            }
        }
    }


@Composable
private fun PodiumDisplay(top3: List<LeaderboardEntry>, currentUserId: String?) {
    println("🎪 PodiumDisplay called with ${top3.size} entries")
    
    // Arrange as: 2nd, 1st, 3rd
    val arranged = listOfNotNull(
        top3.getOrNull(1), // 2nd place
        top3.getOrNull(0), // 1st place
        top3.getOrNull(2)  // 3rd place
    )
    
    println("🎪 Arranged podium: ${arranged.size} players")

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        arranged.forEachIndexed { index, entry ->
            println("🎪 Rendering podium player $index: ${entry.username}")
            PodiumPlayer(entry, entry.userId == currentUserId)
        }
    }
    println("🎪 PodiumDisplay completed")
}

@Composable
private fun PodiumPlayer(entry: LeaderboardEntry, isCurrentUser: Boolean) {
    println("👤 PodiumPlayer: ${entry.username}, rank ${entry.rank}")
    
    val height = when (entry.rank) {
        1 -> 140.dp
        2 -> 120.dp
        3 -> 100.dp
        else -> 100.dp
    }

    val color = when (entry.rank) {
        1 -> Color(0xFFFFD700) // Gold
        2 -> Color(0xFFC0C0C0) // Silver
        3 -> Color(0xFFCD7F32) // Bronze
        else -> Color(0xFFB86BFF)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(100.dp)
    ) {
        println("👤 Rendering crown for rank ${entry.rank}")
        // Crown for 1st place
        if (entry.rank == 1) {
            Text("👑", fontSize = 32.sp)
            Spacer(modifier = Modifier.height(4.dp))
        }

        println("👤 Rendering avatar")
        // Avatar circle
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
                .background(
                    if (isCurrentUser) Color(0xFFD178FF) else color.copy(alpha = 0.3f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                entry.username.take(2).uppercase(),
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        println("👤 Rendering username and score")
        // Username
        Text(
            entry.username,
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = if (isCurrentUser) FontWeight.Bold else FontWeight.Normal
        )

        // Score
        Text(
            "${entry.totalScore} pts",
            color = color,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        println("👤 Rendering podium base")
        // Podium
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                .background(color.copy(alpha = 0.3f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "#${entry.rank}",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
    println("👤 PodiumPlayer completed for ${entry.username}")
}

@Composable
private fun PlayerCard(entry: LeaderboardEntry, isCurrentUser: Boolean) {
    println("🃏 PlayerCard: ${entry.username}, rank ${entry.rank}")
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isCurrentUser) 
                    Color(0xFFD178FF).copy(alpha = 0.25f)
                else 
                    Color.White.copy(alpha = 0.08f)
            )
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Rank
            Text(
                "#${entry.rank}",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.width(40.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            // Username
            Text(
                entry.username,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = if (isCurrentUser) FontWeight.Bold else FontWeight.Normal,
                modifier = Modifier.weight(1f)
            )

            // Games played
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "${entry.totalScore} pts",
                    color = Color(0xFFFFD700),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "${entry.gamesPlayed} games",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 12.sp
                )
            }
        }
    }
    println("🃏 PlayerCard completed for ${entry.username}")
}
