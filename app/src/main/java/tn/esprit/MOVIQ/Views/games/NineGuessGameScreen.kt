package tn.esprit.MOVIQ.Views.games

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import tn.esprit.MOVIQ.services.games.NineGuessQuestion
import tn.esprit.MOVIQ.viewmodels.games.LocalMultiplayerViewModel
import tn.esprit.MOVIQ.viewmodels.games.PlayerGroup

@Composable
fun NineGuessGameScreen(
    viewModel: LocalMultiplayerViewModel,
    question: NineGuessQuestion,
    onComplete: () -> Unit,
    onBack: () -> Unit
) {
    var selectedAnswers by remember { mutableStateOf(setOf<String>()) }
    var bombHit by remember { mutableStateOf<String?>(null) }
    var timeRemaining by remember { mutableStateOf(60) }
    
    // Timer effect
    LaunchedEffect(question.question) {
        // Reset state for new question
        selectedAnswers = setOf()
        bombHit = null
        timeRemaining = 60
        
        // Start timer
        while (timeRemaining > 0 && bombHit == null && selectedAnswers.filter { question.correctAnswers.contains(it) }.size < 9) {
            delay(1000)
            timeRemaining--
        }
        
        if (timeRemaining == 0 || bombHit != null || selectedAnswers.filter { question.correctAnswers.contains(it) }.size == 9) {
            delay(if (bombHit != null) 1000 else 0)
            completeRound(viewModel, selectedAnswers, question, bombHit)
            onComplete()
        }
    }
    
    val currentRound = viewModel.currentRoundIndex + 1
    val totalRounds = viewModel.selectedRounds
    
    // Get current teams
    val groups = viewModel.groups
    val phoneHolderIndex = viewModel.currentPlayerIndex
    val answererIndex = (viewModel.currentPlayerIndex + 1) % groups.size
    
    val phoneHolderGroup = groups.getOrNull(phoneHolderIndex)
    val answererGroup = groups.getOrNull(answererIndex)
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A0028),
                        Color(0xFF3C0061)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header with back button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White,
                    modifier = Modifier
                        .size(28.dp)
                        .clickable { onBack() }
                )
                
                Spacer(modifier = Modifier.weight(1f))
                
                Text(
                    text = "Round $currentRound/$totalRounds",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.7f)
                )
                
                Spacer(modifier = Modifier.weight(1f))
                
                // Balance for centering
                Spacer(modifier = Modifier.size(28.dp))
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Role Indicators
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Phone Holder
                if (phoneHolderGroup != null) {
                    RoleCard(
                        emoji = "📱",
                        title = "${phoneHolderGroup.name} holds phone",
                        subtitle = "Read the question",
                        color = phoneHolderGroup.color,
                        modifier = Modifier.weight(1f)
                    )
                }
                
                // Answerer
                if (answererGroup != null) {
                    RoleCard(
                        emoji = "🗣️",
                        title = "${answererGroup.name} answers",
                        subtitle = "${answererGroup.members.size} player${if (answererGroup.members.size > 1) "s" else ""}",
                        color = answererGroup.color,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // Question and Timer
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = question.question,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = question.category,
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.7f)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Timer with animation
                TimerDisplay(timeRemaining)
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Progress bar
                LinearProgressIndicator(
                    progress = timeRemaining / 60f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (timeRemaining <= 10) Color.Red else Color(0xFF9D4EDD),
                    trackColor = Color.White.copy(alpha = 0.2f)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Score display
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Found: ${selectedAnswers.filter { question.correctAnswers.contains(it) }.size}/9",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Green
                )
                
                if (bombHit != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("💣", fontSize = 14.sp)
                        Text(
                            "Bomb!",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Red
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Answer Grid (3x4)
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(question.allAnswers) { answer ->
                    AnswerButton(
                        answer = answer,
                        isSelected = selectedAnswers.contains(answer),
                        isCorrect = question.correctAnswers.contains(answer),
                        isBomb = question.bombAnswers.contains(answer),
                        wasBombHit = bombHit == answer,
                        onClick = {
                            if (!selectedAnswers.contains(answer)) {
                                selectedAnswers = selectedAnswers + answer
                                
                                if (question.bombAnswers.contains(answer)) {
                                    bombHit = answer
                                }
                            }
                        }
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun RoleCard(
    emoji: String,
    title: String,
    subtitle: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .background(color.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(emoji, fontSize = 20.sp)
        Column {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(color, CircleShape)
                )
                Text(
                    title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = color
                )
            }
            Text(
                subtitle,
                fontSize = 11.sp,
                color = color.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun TimerDisplay(timeRemaining: Int) {
    val infiniteTransition = rememberInfiniteTransition(label = "timer")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (timeRemaining <= 10) 1.05f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )
    
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .background(
                if (timeRemaining <= 10) Color.Red.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.08f),
                RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Text(
            "⏱️",
            fontSize = 24.sp,
            modifier = Modifier.scale(scale)
        )
        Text(
            "${timeRemaining}s",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = if (timeRemaining <= 10) Color.Red else Color.White,
            modifier = Modifier.scale(scale)
        )
    }
}

@Composable
fun AnswerButton(
    answer: String,
    isSelected: Boolean,
    isCorrect: Boolean,
    isBomb: Boolean,
    wasBombHit: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = when {
        wasBombHit -> Color.Red.copy(alpha = 0.6f)
        isSelected && isCorrect -> Color.Green.copy(alpha = 0.6f)
        isSelected -> Color.White.copy(alpha = 0.2f)
        else -> Color.White.copy(alpha = 0.08f)
    }
    
    val borderColor = when {
        wasBombHit -> Color.Red
        isSelected && isCorrect -> Color.Green
        else -> Color.White.copy(alpha = 0.3f)
    }
    
    val borderWidth = if (isSelected) 2.dp else 1.dp
    
    Box(
        modifier = Modifier
            .height(70.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .border(borderWidth, borderColor, RoundedCornerShape(12.dp))
            .clickable(enabled = !isSelected) { onClick() }
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = answer,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            textAlign = TextAlign.Center,
            lineHeight = 16.sp,
            maxLines = 2
        )
    }
}

private fun completeRound(
    viewModel: LocalMultiplayerViewModel,
    selectedAnswers: Set<String>,
    question: NineGuessQuestion,
    bombHit: String?
) {
    val correctCount = selectedAnswers.filter { question.correctAnswers.contains(it) }.size
    val hitBomb = bombHit != null
    
    // Award points: 10 per correct answer, -5 if hit bomb
    val points = (correctCount * 10) - (if (hitBomb) 5 else 0)
    
    // Points go to the ANSWERING team (next player/group)
    val answeringTeamIndex = (viewModel.currentPlayerIndex + 1) % viewModel.groups.size
    val answeringGroup = viewModel.groups.getOrNull(answeringTeamIndex)
    
    if (answeringGroup != null) {
        val updatedScores = viewModel.scores.toMutableMap()
        updatedScores[answeringGroup.name] = (updatedScores[answeringGroup.name] ?: 0) + points
        viewModel.scores = updatedScores
    }
}
