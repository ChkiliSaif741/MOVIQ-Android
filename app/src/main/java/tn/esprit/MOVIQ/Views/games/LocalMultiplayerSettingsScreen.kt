package tn.esprit.MOVIQ.Views.games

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import com.airbnb.lottie.compose.*
import kotlinx.coroutines.delay
import tn.esprit.MOVIQ.R
import tn.esprit.MOVIQ.viewmodels.games.LocalMultiplayerViewModel

@Composable
fun LocalMultiplayerSettingsScreen(
    vm: LocalMultiplayerViewModel,
    onBack: () -> Unit,
    onStartGame: () -> Unit
) {
    // 🔥 Animation cycle (fire -> idea -> money)
    val animations = listOf(R.raw.fire, R.raw.idea, R.raw.money)
    var animIndex by remember { mutableStateOf(0) }
    
    LaunchedEffect(Unit) {
        while (true) {
            delay(1600)
            animIndex = (animIndex + 1) % animations.size
        }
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
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // HEADER
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.Default.ChevronLeft,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = "Game Settings",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold
                )
                
                Spacer(modifier = Modifier.weight(1f))
                
                IconButton(onClick = {}, enabled = false) {
                     Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = Color.Transparent)
                }
            }
            
            Spacer(modifier = Modifier.weight(0.4f))

            // ANIMATION CENTER
            val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(animations[animIndex]))
            LottieAnimation(
                composition = composition,
                iterations = LottieConstants.IterateForever,
                modifier = Modifier.size(150.dp)
            )

            Spacer(modifier = Modifier.weight(0.4f))

            // ROUNDS
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Number of rounds",
                    color = Color.White.copy(0.9f),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    vm.roundsOptions.forEachIndexed { index, r ->
                        SettingRoundChip(
                            value = r,
                            isSelected = vm.selectedRounds == r,
                            onClick = { vm.selectedRounds = r }
                        )
                        if (index < vm.roundsOptions.size - 1) {
                            Spacer(Modifier.width(12.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(0.6f))
            
            // DIFFICULTY (swipe)
            ServicesSwipeSelector(
                title = "Difficulty",
                options = vm.difficulties,
                selectedOption = vm.selectedDifficulty,
                onOptionChange = { option: String -> vm.selectedDifficulty = option }
            )

            Spacer(modifier = Modifier.weight(0.5f))

            // CATEGORY (swipe) - conditional based on game type
            if (vm.selectedGame == "Nine Guesses") {
                ServicesSwipeSelector(
                    title = "Category",
                    options = vm.nineGuessCategories,
                    selectedOption = vm.selectedNineGuessCategory,
                    onOptionChange = { option: String -> vm.selectedNineGuessCategory = option }
                )
            } else {
                ServicesSwipeSelector(
                    title = "Category",
                    options = vm.categories,
                    selectedOption = vm.selectedCategory,
                    onOptionChange = { option: String -> vm.selectedCategory = option }
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = onStartGame,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
                    .height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFB86BFF)
                )
            ) {
                Text(
                    text = "Start Game",
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun SettingRoundChip(
    value: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 50.dp, minHeight = 40.dp)
            .background(
                if (isSelected) Color(0xFFB86BFF).copy(alpha = 0.25f) else Color.White.copy(alpha = 0.08f),
                RoundedCornerShape(12.dp)
            )
            .border(
                1.5.dp,
                if (isSelected) Color(0xFFB86BFF) else Color.White.copy(alpha = 0.3f),
                RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "$value",
            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.8f),
            fontSize = 15.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
        )
    }
}

@Composable
private fun ServicesSwipeSelector(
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
            fontSize = 18.sp,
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
                .height(60.dp)
                .padding(horizontal = 25.dp)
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

            // Text with slide animation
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
