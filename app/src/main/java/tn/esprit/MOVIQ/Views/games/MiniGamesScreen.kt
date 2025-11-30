package tn.esprit.MOVIQ.Views.games

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Abc
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tn.esprit.MOVIQ.models.games.MiniGameType
import tn.esprit.MOVIQ.viewmodels.games.MiniGamesViewModel

@Composable
fun MiniGamesScreen(
    onBack: () -> Unit,
    onSoloQuiz: () -> Unit,
    onUnscramble: () -> Unit,
    onReplayScene: () -> Unit,
    vm: MiniGamesViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val icons = mapOf(
        MiniGameType.SoloQuiz to Icons.Default.AutoStories,
        MiniGameType.UnscrambleTitle to Icons.Default.Abc,
        MiniGameType.ReplayScene to Icons.Default.Replay
    )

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
        ) {

            Spacer(modifier = Modifier.height(12.dp))

            // BACK BUTTON
            Icon(
                imageVector = Icons.Default.ChevronLeft,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier
                    .size(32.dp)
                    .clickable { onBack() }
            )

            Spacer(modifier = Modifier.height(10.dp))

            // TITLE
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Mini Games",
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Fun cinematic challenges",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            // LIST OF MINI-GAMES
            vm.miniGames.forEach { miniGame ->
                MiniGameCard(
                    title = miniGame.type.title,
                    subtitle = miniGame.type.subtitle,
                    icon = icons[miniGame.type]!!,
                    onClick = {
                        when (miniGame.type) {
                            MiniGameType.SoloQuiz -> onSoloQuiz()
                            MiniGameType.UnscrambleTitle -> onUnscramble()
                            MiniGameType.ReplayScene -> onReplayScene()
                        }
                    }
                )
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
fun MiniGameCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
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

        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.9f),
            modifier = Modifier.size(32.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column {
            Text(
                title,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                subtitle,
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 14.sp
            )
        }
    }
}
