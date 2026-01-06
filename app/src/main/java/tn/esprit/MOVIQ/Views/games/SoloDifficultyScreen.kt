package tn.esprit.MOVIQ.Views.solo

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.*
import tn.esprit.MOVIQ.R
import tn.esprit.MOVIQ.ModelViews.games.SoloDifficultyViewModel
import tn.esprit.MOVIQ.Views.shared.AnimatedBackground

@Composable
fun SoloDifficultyScreen(
    viewModel: SoloDifficultyViewModel = SoloDifficultyViewModel(),
    onBack: () -> Unit = {},
    onDifficultySelected: (String, String, Int) -> Unit = { _, _, _ -> }
) {
    // Data Options
    val difficulties = listOf("Easy", "Medium", "Hard")
    val categories = listOf("All Genres", "Action", "Comedy", "Drama", "Sci-Fi", "Horror", "Romance", "Anime")
    val roundsOptions = listOf("5", "10", "15", "20")

    // State
    var selectedDifficulty by remember { mutableStateOf("Easy") }
    var selectedCategory by remember { mutableStateOf("All Genres") }
    var selectedRounds by remember { mutableStateOf("10") }

    Box(modifier = Modifier.fillMaxSize()) {
        
        // 1. Animated Background
        AnimatedBackground()

        // 2. Dark Overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF000000), Color(0xFF1E003D), Color(0xFF350066))
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // HEADER
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.ChevronLeft,
                    contentDescription = "Back",
                    tint = Color.White,
                    modifier = Modifier
                        .size(32.dp)
                        .clickable { onBack() }
                )
            }

            Spacer(Modifier.weight(0.2f))

            // TITLE & ANIMATION
            Text(
                "Solo Quiz Setup",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Configure your challenge",
                color = Color.White.copy(0.7f),
                fontSize = 16.sp
            )

            Spacer(Modifier.height(24.dp))

            // Animation (Brain/Quiz Theme)
            val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.purple_questions))
            val progress by animateLottieCompositionAsState(composition, iterations = 1)

            LottieAnimation(
                composition,
                { progress },
                modifier = Modifier.size(180.dp)
            )

            Spacer(Modifier.weight(0.5f))

            // ---------------- SETTINGS ----------------

            // ROUNDS SELECTOR
            Text(
                "Number of Rounds",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            
            Spacer(Modifier.height(10.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                roundsOptions.forEachIndexed { index, roundStr ->
                    val isSelected = selectedRounds == roundStr
                    SoloRoundChip(
                        value = roundStr,
                        isSelected = isSelected,
                        onClick = { selectedRounds = roundStr }
                    )
                    if (index < roundsOptions.size - 1) {
                        Spacer(Modifier.width(14.dp))
                    }
                }
            }
            
            Spacer(Modifier.height(24.dp))

            // DIFFICULTY SELECTOR
            SoloSwipeSelector(
                title = "Difficulty Level",
                options = difficulties,
                selectedOption = selectedDifficulty,
                onOptionChange = { selectedDifficulty = it }
            )

            Spacer(Modifier.height(16.dp))

            // CATEGORY SELECTOR
            SoloSwipeSelector(
                title = "Movie Genre",
                options = categories,
                selectedOption = selectedCategory,
                onOptionChange = { selectedCategory = it }
            )
            


            Spacer(Modifier.weight(0.8f))

            // START BUTTON
            Button(
                onClick = { 
                    // Lowercase difficulty to match ID expectations likely (Easy -> easy)
                    onDifficultySelected(selectedDifficulty.lowercase(), selectedCategory, selectedRounds.toInt()) 
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFB86BFF)
                ),
                elevation = ButtonDefaults.buttonElevation(8.dp)
            ) {
                Text(
                    "Start Quiz",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}


// --- COMPONENTS ---

@Composable
private fun SoloSwipeSelector(
    title: String,
    options: List<String>,
    selectedOption: String,
    onOptionChange: (String) -> Unit
) {
    var index by remember(options) { mutableStateOf(options.indexOf(selectedOption).coerceAtLeast(0)) }
    var dragOffset by remember { mutableStateOf(0f) }
    val animatedOffset by animateDpAsState(
        targetValue = dragOffset.dp,
        animationSpec = tween(durationMillis = 300, easing = LinearEasing),
        label = "SwipeAnimation"
    )

    // Arrow pulse
    val arrowAlpha by rememberInfiniteTransition().animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = title,
            color = Color.White.copy(alpha = 0.9f),
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White.copy(alpha = 0.1f))
                .pointerInput(options) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (dragOffset > 60) {
                                if (index > 0) {
                                    index--
                                    onOptionChange(options[index])
                                }
                            } else if (dragOffset < -60) {
                                if (index < options.lastIndex) {
                                    index++
                                    onOptionChange(options[index])
                                }
                            }
                            dragOffset = 0f
                        },
                        onHorizontalDrag = { _, dragAmount ->
                            dragOffset += dragAmount
                            // Resistance at edges
                            if ((index == 0 && dragOffset > 0) || (index == options.lastIndex && dragOffset < 0)) {
                                dragOffset -= dragAmount * 0.7f
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            // Arrows
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "◀",
                    color = Color.White.copy(
                        alpha = if (index > 0) arrowAlpha else 0.1f
                    ),
                    fontSize = 18.sp
                )
                Text(
                    "▶",
                    color = Color.White.copy(
                        alpha = if (index < options.lastIndex) arrowAlpha else 0.1f
                    ),
                    fontSize = 18.sp
                )
            }

            // Selected Text
            Box(
                modifier = Modifier.offset(x = animatedOffset),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = options[index],
                    fontSize = 20.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun SoloRoundChip(value: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isSelected) Color(0xFFB86BFF).copy(0.25f)
                else Color.White.copy(0.08f)
            )
            .border(
                1.5.dp,
                if (isSelected) Color(0xFFB86BFF) else Color.White.copy(0.3f),
                RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            value, 
            color = if (isSelected) Color.White else Color.White.copy(0.8f),
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            fontSize = 15.sp
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
fun SoloDifficultyScreenPreview() {
    SoloDifficultyScreen()
}
