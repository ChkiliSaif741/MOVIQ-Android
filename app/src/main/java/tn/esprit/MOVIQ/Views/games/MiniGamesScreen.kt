package tn.esprit.MOVIQ.Views.games

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.ChangeCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import tn.esprit.MOVIQ.viewmodels.games.MiniGameType
import tn.esprit.MOVIQ.viewmodels.games.MiniGamesViewModel

@Composable
fun MiniGamesScreen(
    onBack: () -> Unit,
    vm: MiniGamesViewModel = viewModel()
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color.Black,
                        Color(0xFF3B0A45),
                        Color(0xFF4B0082)
                    )
                )
            )
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.Top
        ) {

            Spacer(modifier = Modifier.height(12.dp))

            // HEADER
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close",
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier
                        .size(32.dp)
                        .clickable { onBack() }
                )
                Spacer(modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text("Mini Games", color = Color.White, fontSize = 32.sp)
                Text("Fun cinematic challenges", color = Color.White.copy(alpha = 0.7f), fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.weight(1f))

            Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {

                MiniGameCard(
                    icon = Icons.Default.Face,
                    title = "Emoji Movie",
                    subtitle = "Guess the movie from emojis",
                ) { vm.selectGame(MiniGameType.EmojiGuess) }

                MiniGameCard(
                    icon = Icons.Default.TextFields,
                    title = "Unscramble",
                    subtitle = "Rebuild the movie title",
                ) { vm.selectGame(MiniGameType.UnscrambleTitle) }

                MiniGameCard(
                    icon = Icons.Default.ChangeCircle,
                    title = "Replay the Scene",
                    subtitle = "Repeat the emoji sequence",
                ) { vm.selectGame(MiniGameType.MovieSwipe) }
            }

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
private fun MiniGameCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .clickable { onClick() }
            .padding(vertical = 20.dp, horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Icon(icon, null, tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(32.dp))

        Spacer(modifier = Modifier.width(16.dp))

        Column {
            Text(title, color = Color.White, fontSize = 20.sp)
            Text(subtitle, color = Color.White.copy(alpha = 0.6f), fontSize = 14.sp)
        }

        Spacer(modifier = Modifier.weight(1f))

        Icon(Icons.Default.ChevronRight, null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(20.dp))
    }
}
