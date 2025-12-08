package tn.esprit.MOVIQ.Views.games

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tn.esprit.MOVIQ.ModelViews.games.OnlineMultiplayerViewModel

@Composable
fun OnlineMultiplayerResultsScreen(
    viewModel: OnlineMultiplayerViewModel,
    onExit: () -> Unit
) {
    val myPlayerId by viewModel.myPlayerId.collectAsState()
    val myPlayerName by viewModel.myPlayerName.collectAsState()
    val isPlayer1 by viewModel.isPlayer1.collectAsState()
    val player1Score by viewModel.player1Score.collectAsState()
    val player2Score by viewModel.player2Score.collectAsState()
    val player1Name by viewModel.player1Name.collectAsState()
    val player2Name by viewModel.player2Name.collectAsState()
    val winnerId by viewModel.winnerId.collectAsState()
    val totalRounds by viewModel.totalRounds.collectAsState()
    val selectedDifficulty by viewModel.selectedDifficulty.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()

    val myScore = if (isPlayer1) player1Score else player2Score
    val opponentScore = if (isPlayer1) player2Score else player1Score
    val opponentName = if (isPlayer1) (player2Name ?: "Opponent") else player1Name

    val isWinner = winnerId == myPlayerId
    val isTie = winnerId == null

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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Result Header
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(top = 40.dp)
            ) {
                Text(
                    text = when {
                        isWinner -> "🎉 You Won!"
                        isTie -> "🤝 It's a Tie!"
                        else -> "😔 You Lost"
                    },
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Final Score",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 18.sp
                )
            }

            // Scores
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(30.dp)
            ) {
                // My Score
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (isWinner) {
                                Color(0xFF40B8FF).copy(alpha = 0.3f)
                            } else {
                                Color.White.copy(alpha = 0.1f)
                            },
                            RoundedCornerShape(20.dp)
                        )
                        .padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = myPlayerName,
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Text(
                        text = "$myScore",
                        color = Color.White,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "VS",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.CenterVertically)
                )

                // Opponent Score
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (!isWinner && !isTie) {
                                Color(0xFF40B8FF).copy(alpha = 0.3f)
                            } else {
                                Color.White.copy(alpha = 0.1f)
                            },
                            RoundedCornerShape(20.dp)
                        )
                        .padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = opponentName,
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Text(
                        text = "$opponentScore",
                        color = Color.White,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Match Details
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Color.White.copy(alpha = 0.08f),
                        RoundedCornerShape(20.dp)
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Match Details",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ResultsDetailRow(label = "Rounds", value = "$totalRounds")
                    ResultsDetailRow(label = "Difficulty", value = selectedDifficulty)
                    ResultsDetailRow(label = "Category", value = selectedCategory)
                }
            }

            // Back Button
            Button(
                onClick = {
                    viewModel.reset()
                    onExit()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF40B8FF)
                ),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(
                    text = "Back to Games",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(vertical = 14.dp)
                )
            }
        }
    }
}

@Composable
fun ResultsDetailRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 14.sp
        )

        Text(
            text = value,
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}



