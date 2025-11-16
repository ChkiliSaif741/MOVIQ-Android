package tn.esprit.MOVIQ.Views.Community.Components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import tn.esprit.MOVIQ.Models.Community.Mood

@Composable
fun MoodIcon(
    mood: Mood,
    size: Dp = 11.dp,
    modifier: Modifier = Modifier
) {
    Icon(
        imageVector = getMoodIcon(mood),
        contentDescription = mood.value,
        modifier = modifier.size(size),
        tint = mood.color.copy(alpha = 0.9f)
    )
}

private fun getMoodIcon(mood: Mood): ImageVector {
    return when (mood) {
        Mood.HAPPY -> Icons.Default.SentimentSatisfied
        Mood.SAD -> Icons.Default.Cloud
        Mood.NEUTRAL -> Icons.Default.SentimentNeutral
        Mood.THRILLER -> Icons.Default.Bolt
        Mood.EXCITED -> Icons.Default.Star
        Mood.ANGRY -> Icons.Default.Whatshot
    }
}
