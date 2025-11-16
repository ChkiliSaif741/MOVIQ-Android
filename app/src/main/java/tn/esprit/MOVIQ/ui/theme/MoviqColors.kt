package tn.esprit.MOVIQ.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object MoviqColors {
    // Primary Purple Gradient
    val PurpleGradientStart = Color(0xFFA259FF)
    val PurpleGradientEnd = Color(0xFF7B2CBF)
    
    // Background Colors
    val BackgroundStart = Color(0xFF1C0B2E)
    val BackgroundEnd = Color(0xFF0A0514)
    val BackgroundPrimary = Color(0xFF1E0A3A)
    val BackgroundSecondary = Color(0xFF2D0F56)
    val BackgroundTertiary = Color(0xFF3D2355)
    
    // Card Background
    val CardBackground = Color(0xFF2A2232)
    
    // Text Colors
    val TextPrimary = Color.White
    val TextSecondary = Color.White.copy(alpha = 0.7f)
    val TextTertiary = Color.White.copy(alpha = 0.5f)
    val TextPlaceholder = Color.White.copy(alpha = 0.4f)
    
    // Accent Colors
    val AccentGold = Color(0xFFC8A05C)
    val AccentBrown = Color(0xFF8B5A3C)
    
    // Common Gradients
    val purpleGradient = Brush.horizontalGradient(
        colors = listOf(PurpleGradientStart, PurpleGradientEnd)
    )
    
    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF1C0B2E), Color(0xFF0A0514))
    )
    
    val cardGradient = Brush.linearGradient(
        colors = listOf(BackgroundPrimary, BackgroundSecondary)
    )
}
