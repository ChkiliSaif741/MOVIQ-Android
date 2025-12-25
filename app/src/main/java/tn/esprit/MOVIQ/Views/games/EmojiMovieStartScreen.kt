package tn.esprit.MOVIQ.Views.games

import androidx.compose.animation.Crossfade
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.*
import kotlinx.coroutines.delay
import tn.esprit.MOVIQ.R

@Composable
fun EmojiMovieStartScreen(
    onBack: () -> Unit,
    onStartGame: (Int, String, String) -> Unit
) {
    val rounds = listOf(5, 10, 15, 20)
    val difficulties = listOf("Easy", "Medium", "Hard")
    val categories = listOf("All", "Action", "Comedy", "Animation", "Sci-Fi", "Horror")

    var selectedRounds by remember { mutableStateOf<Int?>(null) }
    var selectedDifficulty by remember { mutableStateOf("Easy") }
    var selectedCategory by remember { mutableStateOf("All") }

    val animations = listOf(R.raw.fire, R.raw.idea, R.raw.money)
    var animIndex by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1500)
            animIndex = (animIndex + 1) % animations.size
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1A0028), Color(0xFF3C0061))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Back Btn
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

            Spacer(Modifier.weight(0.3f))

            // Titles
            Text(
                "Emoji Movie Game",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                "Guess the movie using emojis",
                color = Color.White.copy(0.7f),
                fontSize = 15.sp
            )

            Spacer(Modifier.weight(0.5f))

            // Animation — smaller and centered
            Crossfade(targetState = animIndex) { idx ->
                val composition by rememberLottieComposition(
                    LottieCompositionSpec.RawRes(animations[idx])
                )
                val progress by animateLottieCompositionAsState(
                    composition,
                    iterations = LottieConstants.IterateForever
                )

                LottieAnimation(
                    composition,
                    progress = { progress },
                    modifier = Modifier.size(150.dp)
                )
            }

            Spacer(Modifier.weight(0.5f))

            // Rounds
            SectionTitle("Number of Rounds")
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                rounds.forEachIndexed { index, round ->
                    RoundChip(
                        value = round,
                        isSelected = selectedRounds == round,
                        onClick = { selectedRounds = round }
                    )
                    if (index < rounds.size - 1) {
                        Spacer(Modifier.width(14.dp))
                    }
                }
            }

            Spacer(Modifier.weight(0.6f))

            // Difficulty (SWIPE)
            SwipeSelector(
                title = "Difficulty",
                options = difficulties,
                selectedOption = selectedDifficulty,
                onOptionChange = { option: String -> selectedDifficulty = option }
            )

            Spacer(Modifier.weight(0.5f))

            // Category (SWIPE)
            SwipeSelector(
                title = "Category",
                options = categories,
                selectedOption = selectedCategory,
                onOptionChange = { option: String -> selectedCategory = option }
            )

            Spacer(Modifier.weight(0.8f))

            // START BTN
            StartButton(
                enabled = selectedRounds != null,
                onClick = {
                    onStartGame(selectedRounds!!, selectedDifficulty, selectedCategory)
                }
            )
            
            Spacer(Modifier.height(24.dp))
        }
    }
}

// --- SMALL UI HELPERS ---

@Composable
fun SectionTitle(text: String) {
    Text(
        text,
        color = Color.White.copy(0.9f),
        fontSize = 17.sp,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
fun StartButton(enabled: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (enabled) Color(0xFFB86BFF) else Color.White.copy(0.2f)
        )
    ) {
        Text("Start Game", color = Color.White, fontSize = 17.sp)
    }
}



@Composable
fun RoundChip(value: Int, isSelected: Boolean, onClick: () -> Unit) {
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
            "$value", 
            color = if (isSelected) Color.White else Color.White.copy(0.8f),
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            fontSize = 15.sp
        )
    }
}



@Composable
private fun SwipeSelector(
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
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Swipe left or right",
            color = Color.White.copy(alpha = 0.5f),
            fontSize = 11.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(16.dp))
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
            // Animated arrows
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 15.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "◀",
                    color = Color.White.copy(
                        alpha = if (index > 0) arrowAlpha else 0.15f
                    ),
                    fontSize = 16.sp
                )
                Text(
                    "▶",
                    color = Color.White.copy(
                        alpha = if (index < options.lastIndex) arrowAlpha else 0.15f
                    ),
                    fontSize = 16.sp
                )
            }

            // Text with slide animation
            Box(
                modifier = Modifier.offset(x = animatedOffset),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = options[index],
                    fontSize = 19.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
