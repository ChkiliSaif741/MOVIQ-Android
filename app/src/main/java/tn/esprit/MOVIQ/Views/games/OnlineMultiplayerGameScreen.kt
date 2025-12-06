package tn.esprit.MOVIQ.Views.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tn.esprit.MOVIQ.ModelViews.games.OnlineMultiplayerViewModel

@Composable
fun OnlineMultiplayerGameScreen(
    viewModel: OnlineMultiplayerViewModel,
    onBack: () -> Unit
) {
    val currentRound by viewModel.currentRound.collectAsState()
    val totalRounds by viewModel.totalRounds.collectAsState()
    val questions by viewModel.questions.collectAsState()
    val userAnswer by viewModel.userAnswer.collectAsState()
    val isSubmitting by viewModel.isSubmitting.collectAsState()
    val isPlayer1 by viewModel.isPlayer1.collectAsState()
    val player1Score by viewModel.player1Score.collectAsState()
    val player2Score by viewModel.player2Score.collectAsState()
    val player1Name by viewModel.player1Name.collectAsState()
    val player2Name by viewModel.player2Name.collectAsState()
    val myPlayerName by viewModel.myPlayerName.collectAsState()
    val myAnswers by viewModel.myAnswers.collectAsState()
    val opponentAnswers by viewModel.opponentAnswers.collectAsState()

    val question = if (currentRound < questions.size) questions[currentRound] else null
    val myScore = if (isPlayer1) player1Score else player2Score
    val opponentScore = if (isPlayer1) player2Score else player1Score
    val opponentName = if (isPlayer1) (player2Name ?: "Opponent") else player1Name

    val myAnswerForRound = myAnswers.firstOrNull { it.round == currentRound }
    val opponentAnswerForRound = opponentAnswers.firstOrNull { it.round == currentRound }
    val bothAnswered = myAnswerForRound != null && opponentAnswerForRound != null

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
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    viewModel.cancelMatch()
                    onBack()
                }) {
                    Icon(
                        Icons.Default.ChevronLeft,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Online Match",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = "Round ${currentRound + 1} / $totalRounds",
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Scores
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // My Score
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            Color(0xFF40B8FF).copy(alpha = 0.3f),
                            RoundedCornerShape(16.dp)
                        )
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = myPlayerName,
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Text(
                        text = "$myScore",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "VS",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.CenterVertically)
                )

                // Opponent Score
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            Color.White.copy(alpha = 0.1f),
                            RoundedCornerShape(16.dp)
                        )
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = opponentName,
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Text(
                        text = "$opponentScore",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Emoji Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(
                        Color.White.copy(alpha = 0.1f),
                        RoundedCornerShape(26.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = question?.emojis ?: "🤔",
                    fontSize = 60.sp
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Answer Status or Input
            if (myAnswerForRound != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (myAnswerForRound.isCorrect) {
                                Color(0xFF2E4F17).copy(alpha = 0.3f)
                            } else {
                                Color(0xFF5C1919).copy(alpha = 0.3f)
                            },
                            RoundedCornerShape(16.dp)
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Your answer:",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 14.sp
                        )

                        Text(
                            text = if (myAnswerForRound.isCorrect) "✓ Correct" else "✗ Wrong",
                            color = if (myAnswerForRound.isCorrect) {
                                Color(0xFF7DFC00)
                            } else {
                                Color(0xFF6B6B6B)
                            },
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Text(
                        text = myAnswerForRound.answer,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                if (bothAnswered) {
                    Text(
                        text = "Waiting for next round...",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            } else {
                // Answer Input
                OutlinedTextField(
                    value = userAnswer,
                    onValueChange = { viewModel.updateUserAnswer(it) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Type your answer...", color = Color.White.copy(alpha = 0.5f)) },
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedTextColor = Color.White,
                        focusedTextColor = Color.White,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.45f),
                        focusedBorderColor = Color.White.copy(alpha = 0.8f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.08f),
                        focusedContainerColor = Color.White.copy(alpha = 0.12f)
                    ),
                    shape = RoundedCornerShape(20.dp),
                    enabled = !isSubmitting,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (userAnswer.isNotBlank() && !isSubmitting) {
                                viewModel.submitAnswer()
                            }
                        }
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Submit Button
                Button(
                    onClick = { viewModel.submitAnswer() },
                    enabled = userAnswer.isNotBlank() && !isSubmitting,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (userAnswer.isBlank() || isSubmitting) {
                            Color.White.copy(alpha = 0.2f)
                        } else {
                            Color(0xFF40B8FF)
                        }
                    ),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = "Submit Answer",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(vertical = 14.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))
        }
    }
}



