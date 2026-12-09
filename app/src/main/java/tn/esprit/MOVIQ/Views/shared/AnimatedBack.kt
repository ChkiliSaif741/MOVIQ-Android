package tn.esprit.MOVIQ.Views.shared

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import kotlin.math.min

@Composable
fun AnimatedBackground() {
    val infiniteTransition = rememberInfiniteTransition(label = "gradient_anim")

    // ⚡️ Plus rapide (~4s comme SwiftUI)
    val animateProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gradient_shift"
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val width = constraints.maxWidth.toFloat()
        val height = constraints.maxHeight.toFloat()
        val diagonal = min(width, height) * 0.8f
        // Écart minimal entre les deux points : évite une arête nette quand l'animation passe par 0
        val progress = 0.45f + 0.55f * animateProgress

        // 🌈 Direction : haut-gauche → bas-droite (identique iOS ajusté)
        val startOffset = Offset(
            x = width / 2f - diagonal * progress,
            y = height / 2f - diagonal * progress
        )
        val endOffset = Offset(
            x = width / 2f + diagonal * progress,
            y = height / 2f + diagonal * progress
        )

        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        // 🎨 Couleurs identiques à SwiftUI
                        colors = listOf(
                            Color(0xFFA46AF5), // primaryPurple.opacity(0.85)
                            Color(0xFF3A1D6E),
                            Color.Black
                        ),
                        start = startOffset,
                        end = endOffset
                    )
                )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AnimatedBackgroundPreview() {
    AnimatedBackground()
}