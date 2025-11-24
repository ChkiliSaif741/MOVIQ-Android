package tn.esprit.MOVIQ.Views.games

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.*
import kotlinx.coroutines.delay
import tn.esprit.MOVIQ.R

@Composable
fun EmojiMovieStartScreen(
    onBack: () -> Unit,
    onStartGame: (Int) -> Unit
) {
    val roundOptions = listOf(5, 10, 15, 20)
    var selectedRounds by remember { mutableStateOf<Int?>(null) }

    val animations = listOf(R.raw.fire, R.raw.idea, R.raw.money)
    var currentAnimIndex by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1800)
            currentAnimIndex = (currentAnimIndex + 1) % animations.size
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color.Black,
                        Color(0xFF3A0044),
                        Color(0xFF4B0082)
                    )
                )
            )
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,   // 🔥 CENTER EVERYTHING
            verticalArrangement = Arrangement.Top
        ) {

            // BACK BUTTON
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = "Back",
                    tint = Color.White,
                    modifier = Modifier
                        .size(32.dp)
                        .clickable { onBack() }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // TITLE
            Text(
                text = "Emoji Movie Game",
                color = Color.White,
                fontSize = 30.sp
            )
            Text(
                text = "Guess the movie using emojis",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.height(30.dp))

            // CENTERED LOTTIE ANIMATION
            Crossfade(targetState = currentAnimIndex) { index ->
                val composition by rememberLottieComposition(
                    LottieCompositionSpec.RawRes(animations[index])
                )
                val progress by animateLottieCompositionAsState(
                    composition = composition,
                    iterations = LottieConstants.IterateForever
                )

                LottieAnimation(
                    composition = composition,
                    progress = { progress },
                    modifier = Modifier
                        .size(220.dp)
                        .align(Alignment.CenterHorizontally) // 🔥 FORCE CENTER
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // ROUND SELECTION — CENTERED
            Text(
                "Number of Rounds",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.Center,    // 🔥 CENTER BUTTONS
                modifier = Modifier.fillMaxWidth()
            ) {
                roundOptions.forEach { rounds ->
                    RoundChip(
                        value = rounds,
                        isSelected = selectedRounds == rounds
                    ) { selectedRounds = rounds }

                    Spacer(modifier = Modifier.width(12.dp))
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // START BUTTON — CENTERED
            Button(
                onClick = { selectedRounds?.let(onStartGame) },
                enabled = selectedRounds != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 28.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedRounds == null)
                        Color.White.copy(alpha = 0.2f)
                    else
                        Color(0xFFB86BFF)
                )
            ) {
                Text(
                    text = if (selectedRounds == null)
                        "Choose number of rounds"
                    else
                        "Start Game",
                    color = Color.White,
                    modifier = Modifier.align(Alignment.CenterVertically)
                )
            }
        }
    }
}


@Composable
fun RoundChip(
    value: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (isSelected)
                    Color.White.copy(alpha = 0.20f)
                else
                    Color.White.copy(alpha = 0.08f)
            )
            .border(
                width = 1.dp,
                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.3f),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 18.dp, vertical = 10.dp)
    ) {
        Text(
            text = value.toString(),
            color = Color.White,
            fontSize = 16.sp
        )
    }
}
