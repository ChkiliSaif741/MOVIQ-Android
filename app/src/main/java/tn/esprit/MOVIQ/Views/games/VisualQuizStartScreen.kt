package tn.esprit.MOVIQ.Views.games

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
fun VisualQuizStartScreen(
    onBack: () -> Unit,
    onStartGame: (Int, String, String) -> Unit
) {
    val rounds = listOf(5, 10, 15, 20)
    val categories = listOf("All", "Action", "Comedy", "Animation", "Sci-Fi", "Horror")
    val producers = listOf("All", "Disney", "Marvel", "Pixar", "Warner Bros", "Universal")

    var selectedRounds by remember { mutableStateOf<Int?>(5) }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedProducer by remember { mutableStateOf("All") }

    val animations = listOf(R.raw.panda_popcorn) // Panda for Visual Quiz
    var animIndex by remember { mutableStateOf(0) }

    Box(
        modifier = Modifier.fillMaxSize()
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
                "Visual Quiz",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                "Identify movie posters/scenes",
                color = Color.White.copy(0.7f),
                fontSize = 15.sp
            )

            Spacer(Modifier.weight(0.5f))

            // Animation (Joystick)
            val composition by rememberLottieComposition(
                LottieCompositionSpec.RawRes(R.raw.joystick)
            )
            val progress by animateLottieCompositionAsState(
                composition,
                iterations = LottieConstants.IterateForever
            )

            LottieAnimation(
                composition,
                progress = { progress },
                modifier = Modifier.size(220.dp) // Reduced slightly to avoid overflow on standard screens
            )

            Spacer(Modifier.weight(0.5f))

            // Rounds
            VisualSectionTitle("Number of Rounds")
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                rounds.forEachIndexed { index, round ->
                    VisualRoundChip(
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

            // Producer (SWIPE)
            VisualSwipeSelector(
                title = "Production Studio",
                options = producers,
                selectedOption = selectedProducer,
                onOptionChange = { option: String -> selectedProducer = option }
            )

            Spacer(Modifier.weight(0.5f))

            // Category (SWIPE)
            VisualSwipeSelector(
                title = "Genre/Category",
                options = categories,
                selectedOption = selectedCategory,
                onOptionChange = { option: String -> selectedCategory = option }
            )

            Spacer(Modifier.weight(0.8f))

            // START BTN
            VisualStartButton(
                enabled = selectedRounds != null,
                onClick = {
                    onStartGame(selectedRounds!!, selectedCategory, selectedProducer)
                }
            )
            
            Spacer(Modifier.height(24.dp))
        }
    }
}

// --- UI HELPERS (Adapted for Visual Quiz) ---

@Composable
fun VisualSectionTitle(text: String) {
    Text(
        text,
        color = Color.White.copy(0.9f),
        fontSize = 17.sp,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
fun VisualStartButton(enabled: Boolean, onClick: () -> Unit) {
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
        Text("Start Quiz", color = Color.White, fontSize = 17.sp)
    }
}

@Composable
fun VisualRoundChip(value: Int, isSelected: Boolean, onClick: () -> Unit) {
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
private fun VisualSwipeSelector(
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
                            if ((index == 0 && dragOffset > 0) || (index == options.lastIndex && dragOffset < 0)) {
                                dragOffset -= dragAmount * 0.7f
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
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
