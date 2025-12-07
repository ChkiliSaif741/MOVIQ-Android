package tn.esprit.MOVIQ.Views.games

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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

            Spacer(Modifier.height(10.dp))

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

            Spacer(Modifier.height(25.dp))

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
                    modifier = Modifier.size(160.dp)
                )
            }

            Spacer(Modifier.height(20.dp))

            // Rounds
            SectionTitle("Number of Rounds")
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                rounds.forEach {
                    RoundChip(
                        value = it,
                        isSelected = selectedRounds == it,
                        onClick = { selectedRounds = it }
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            // Difficulty (SWIPE)
            SwipeSelector(
                title = "Difficulty",
                options = difficulties,
                selectedOption = selectedDifficulty,
                onOptionChange = { option -> selectedDifficulty = option }
            )



            Spacer(Modifier.height(25.dp))

            // Category (SWIPE)
            SwipeSelector(
                title = "Category",
                options = categories,
                selectedOption = selectedCategory,
                onOptionChange = { option -> selectedCategory = option }
            )

            Spacer(Modifier.height(25.dp))



            // START BTN
            StartButton(
                enabled = selectedRounds != null,
                onClick = {
                    onStartGame(selectedRounds!!, selectedDifficulty, selectedCategory)
                }
            )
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
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (isSelected) Color.White.copy(0.15f)
                else Color.White.copy(0.07f)
            )
            .border(
                1.dp,
                if (isSelected) Color.White else Color.White.copy(0.4f),
                RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        Text("$value", color = Color.White)
    }
}



@Composable
fun SwipeSelector(
    title: String,
    options: List<String>,
    selectedOption: String,
    onOptionChange: (String) -> Unit
) {
    var index by remember { mutableStateOf(options.indexOf(selectedOption)) }

    // Slide animation offset
    var slideOffset by remember { mutableStateOf(0f) }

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
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Swipe left or right",
            color = Color.White.copy(alpha = 0.55f),
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .padding(horizontal = 30.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.12f))
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            // Reset slide offset after animation
                            slideOffset = 0f
                        }
                    ) { _, dragAmount ->

                        slideOffset = dragAmount / 4f   // smooth movement

                        if (dragAmount < -75) {   // Swipe left
                            if (index < options.lastIndex) {
                                index++
                                onOptionChange(options[index])
                            } else {
                                slideOffset = -20f  // bounce
                            }
                        }

                        if (dragAmount > 75) {    // Swipe right
                            if (index > 0) {
                                index--
                                onOptionChange(options[index])
                            } else {
                                slideOffset = 20f  // bounce
                            }
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {

            // Animated arrows
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "◀",
                    color = Color.White.copy(
                        alpha = if (index > 0) arrowAlpha else 0.15f
                    ),
                    fontSize = 18.sp
                )
                Text(
                    "▶",
                    color = Color.White.copy(
                        alpha = if (index < options.lastIndex) arrowAlpha else 0.15f
                    ),
                    fontSize = 18.sp
                )
            }

            // Slide animation
            Box(
                modifier = Modifier.offset(x = slideOffset.dp),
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
