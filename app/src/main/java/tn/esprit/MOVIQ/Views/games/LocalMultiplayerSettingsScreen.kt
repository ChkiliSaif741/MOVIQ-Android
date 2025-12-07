package tn.esprit.MOVIQ.Views.games

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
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
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // HEADER
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.Default.ChevronLeft,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "Game Settings",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }




            Spacer(modifier = Modifier.height(30.dp))

            // 🔥 Lottie ANIMATION LOOP
            Crossfade(targetState = animIndex) { idx ->
                val composition by rememberLottieComposition(
                    LottieCompositionSpec.RawRes(animations[idx])
                )
                val progress by animateLottieCompositionAsState(
                    composition = composition,
                    iterations = LottieConstants.IterateForever
                )

                LottieAnimation(
                    composition = composition,
                    progress = { progress },
                    modifier = Modifier.size(160.dp)
                )
            }

            Spacer(modifier = Modifier.height(25.dp))

            // ROUNDS
            Text(
                text = "Number of rounds",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                vm.roundsOptions.forEach { r ->
                    RoundChip(
                        value = r,
                        isSelected = vm.selectedRounds == r,
                        onClick = { vm.selectedRounds = r }
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // DIFFICULTY (swipe)
            SwipeSelector(
                title = "Difficulty",
                options = vm.difficulties,
                selectedOption = vm.selectedDifficulty,
                onOptionChange = { option -> vm.selectedDifficulty = option }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // CATEGORY (swipe)
            SwipeSelector(
                title = "Category",
                options = vm.categories,
                selectedOption = vm.selectedCategory,
                onOptionChange = { option -> vm.selectedCategory = option }
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = onStartGame,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFB86BFF)
                )
            ) {
                Text(
                    text = "Start Game",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
