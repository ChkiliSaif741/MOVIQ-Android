package tn.esprit.MOVIQ.Views.Roulette

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.zIndex
import kotlin.random.Random
import tn.esprit.MOVIQ.ModelViews.Roulette.RouletteViewModel
import tn.esprit.MOVIQ.Views.Components.AuroraBackground
import tn.esprit.MOVIQ.Views.Components.NebulaButton

@Composable
fun RouletteSessionSummaryScreen(
    viewModel: RouletteViewModel,
    onContinue: () -> Unit,
    onViewSelection: () -> Unit,
    onViewPreferences: () -> Unit
) {
    val sessionStats by viewModel.sessionStats.collectAsState()
    val totalLikes by viewModel.totalLikes.collectAsState()
    val totalSwipes by viewModel.totalSwipes.collectAsState()
    val badge = remember(sessionStats.totalSwipes, totalLikes) { viewModel.getBadge() }
    val preferenceInsights by viewModel.preferenceInsights.collectAsState()
    val isLoadingInsights by viewModel.isLoadingInsights.collectAsState()

    // Chargement automatique des insights IA
    LaunchedEffect(totalSwipes) {
        if (totalSwipes >= 10 && preferenceInsights == null && !isLoadingInsights) {
            delay(400)
            viewModel.loadPreferenceInsights()
        }
    }
    
    // Animation de confettis au montage
    var showConfetti by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(300)
        showConfetti = true
        delay(2000)
        showConfetti = false
    }

    // Background type salle de cinéma + projecteur
    val transition = rememberInfiniteTransition(label = "bgTransition")
    val shift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            tween(16000, easing = LinearEasing),
            RepeatMode.Reverse
        ),
        label = "bgShift"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        AuroraBackground()
        // Légère lumière de projecteur au centre
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer(alpha = 0.55f)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0x33FFFFFF),
                            Color.Transparent
                        ),
                        center = Offset(0.5f, 0.15f),
                        radius = 900f
                    )
                )
        )

        // ---- CONTENU SCROLLABLE (corps) ----
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 160.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(28.dp))

            CinemaTopBanner()

            Spacer(modifier = Modifier.height(28.dp))
            
            // Confettis animés
            if (showConfetti) {
                ConfettiAnimation()
            }

            // Icône animée
            var iconScale by remember { mutableStateOf(0.5f) }
            LaunchedEffect(Unit) {
                delay(200)
                iconScale = 1.0f
            }
            
            Text(
                text = "🎬",
                fontSize = 64.sp,
                modifier = Modifier
                    .scale(iconScale)
                    .shadow(12.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))
            
            // Titre animé
            var titleAlpha by remember { mutableStateOf(0f) }
            LaunchedEffect(Unit) {
                delay(400)
                titleAlpha = 1f
            }

            Text(
                text = "Session Summary",
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(titleAlpha)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Ticket de cinéma avec stats
            CinemaTicketCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CinemaStatRow("❤️", "Liked", "${sessionStats.likes}")
                    CinemaStatRow("❌", "Disliked", "${sessionStats.dislikes}")
                    if (sessionStats.saved > 0) {
                        CinemaStatRow("📌", "Saved", "${sessionStats.saved}")
                    }
                    CinemaStatRow("🎬", "Total Swipes", "${sessionStats.totalSwipes}")
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Badge style récompense ciné
            badge?.let {
                CinemaAwardBadge(text = it)
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (sessionStats.preferredGenres.isNotEmpty()) {
                Text(
                    text = "AI spotted a new favorite genre: ${sessionStats.preferredGenres.first()}",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Insights IA version cinéma
            preferenceInsights?.let { insights ->
                Spacer(modifier = Modifier.height(26.dp))

                AIReelCard(
                    title = "AI Personality Insight",
                    emoji = "🎞️",
                    body = insights.personalityProfile
                )

                if (insights.preferredGenres.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(18.dp))
                    AIReelCard(
                        title = "Preferred Genres",
                        emoji = "📽️",
                        body = insights.preferredGenres.joinToString(", ")
                    )
                }

                if (insights.recommendations.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(18.dp))
                    AIReelCard(
                        title = "AI Recommendations",
                        emoji = "🍿",
                        body = insights.recommendations.joinToString("\n• ", prefix = "• ")
                    )
                }
            }

            if (isLoadingInsights && preferenceInsights == null) {
                Spacer(modifier = Modifier.height(30.dp))
                CircularProgressIndicator(
                    modifier = Modifier.size(26.dp),
                    color = Color(0xFFFFC107)
                )
            }
        }

        // ---- BOUTONS FIXÉS EN BAS ----
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NebulaButton(
                text = "View My Selection",
                onClick = onViewSelection
            )

            NebulaButton(
                text = "Back to Roulette",
                onClick = {
                    viewModel.resetSessionStats()
                    onContinue()
                }
            )

            OutlinedButton(
                onClick = onViewPreferences,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(25.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.White
                ),
                border = ButtonDefaults.outlinedButtonBorder.copy(
                    width = 1.dp,
                    brush = Brush.horizontalGradient(
                        listOf(
                            Color(0xFF0080FF).copy(alpha = 0.8f), 
                            tn.esprit.MOVIQ.ui.theme.PrimaryPurple.copy(alpha = 0.9f)
                        )
                    )
                )
            ) {
                Text(
                    text = "View Full AI Profile",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

/* -------------------------------------------------------------------------- */
/*  HEADER CINÉMA + IA                                                        */
/* -------------------------------------------------------------------------- */

@Composable
fun CinemaTopBanner() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(999.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Color(0x661C0630),
                        Color(0x66110022)
                    )
                )
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.AutoAwesome,
            contentDescription = null,
            tint = Color(0xFFFFC107),
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "MOVIQ AI · Cinema Taste Detection",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White.copy(alpha = 0.95f)
        )
    }
}

/* -------------------------------------------------------------------------- */
/*  TICKET STYLE CARD                                                         */
/* -------------------------------------------------------------------------- */

@Composable
fun CinemaTicketCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(26.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(20.dp, shape)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF160018),
                        Color(0xFF220028),
                        Color(0xFF160018)
                    )
                )
            )
    ) {
        // Bords perforés façon ticket
        Row(
            modifier = Modifier
                .matchParentSize()
                .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(40.dp)
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color.Black.copy(alpha = 0.4f))
            )
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(40.dp)
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color.Black.copy(alpha = 0.4f))
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White.copy(alpha = 0.02f))
                .padding(vertical = 12.dp),
            content = content
        )
    }
}

/* -------------------------------------------------------------------------- */
/*  STAT LIGNE AVEC ICÔNES CINÉ                                              */
/* -------------------------------------------------------------------------- */

@Composable
fun CinemaStatRow(
    icon: String,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(text = icon, fontSize = 20.sp)
            Text(
                text = label,
                fontSize = 15.sp,
                color = Color.White,
                fontWeight = FontWeight.Medium
            )
        }

        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFFFC107)
        )
    }
}

/* -------------------------------------------------------------------------- */
/*  BADGE RÉCOMPENSE STYLE AWARD                                             */
/* -------------------------------------------------------------------------- */

@Composable
fun CinemaAwardBadge(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(18.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Color(0xFF3E2723),
                        Color(0xFF5D4037)
                    )
                )
            )
            .padding(vertical = 14.dp, horizontal = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "🏆 $text",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFFFFE082),
            textAlign = TextAlign.Center
        )
    }
}

/* -------------------------------------------------------------------------- */
/*  CARTE IA STYLE BOBINE DE FILM                                            */
/* -------------------------------------------------------------------------- */

@Composable
fun AIReelCard(
    title: String,
    emoji: String,
    body: String
) {
    // Animation légère d’apparition
    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(200)
        revealed = true
    }

    val alphaAnim by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = tween(400),
        label = "reel_alpha"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer(alpha = alphaAnim)
            .shadow(18.dp, RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF1A061A),
                        Color(0xFF250829),
                        Color(0xFF120012)
                    )
                )
            )
            .padding(18.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = emoji,
                    fontSize = 22.sp
                )
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }

            Divider(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                color = Color.White.copy(alpha = 0.15f),
                thickness = 1.dp
            )

            if (body.isBlank()) {
                AISkeletonLoaderCinema()
            } else {
                Text(
                    text = body,
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.9f),
                    lineHeight = 19.sp
                )
            }
        }
    }
}

/* -------------------------------------------------------------------------- */
/*  BOUTONS STYLE CINÉ                                                        */
/* -------------------------------------------------------------------------- */

@Composable
fun CinemaPrimaryButton(
    text: String,
    onClick: () -> Unit,
    accent: Color = Color(0xFFFFC107)
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF1C0520)
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)
    ) {
        Text(
            text = text,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = accent
        )
    }
}

@Composable
fun CinemaSecondaryButton(
    text: String,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = Color.White
        ),
        border = ButtonDefaults.outlinedButtonBorder.copy(
            width = 1.dp,
            brush = Brush.horizontalGradient(
                listOf(
                    Color(0xFFFFC107),
                    Color(0xFFAB47BC)
                )
            )
        )
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

/* -------------------------------------------------------------------------- */
/*  SQUELETTE CHARGEMENT VERSION CINÉ                                        */
/* -------------------------------------------------------------------------- */

@Composable
fun AISkeletonLoaderCinema() {
    val transition = rememberInfiniteTransition(label = "skeleton")
    val alpha by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            tween(900, easing = LinearEasing),
            RepeatMode.Reverse
        ),
        label = "skeleton_alpha"
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        repeat(3) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.White.copy(alpha = alpha * 0.6f))
            )
        }
    }
}

/* -------------------------------------------------------------------------- */
/*  CONFETTIS ANIMATION                                                       */
/* -------------------------------------------------------------------------- */

@Composable
fun ConfettiAnimation() {
    val confettiParticles = remember {
        (1..30).map {
            ConfettiParticle(
                id = it,
                color = when (Random.nextInt(4)) {
                    0 -> Color(0xFFFFC107) // Jaune
                    1 -> Color(0xFF6B4CE5) // Violet
                    2 -> Color(0xFFFF6B6B) // Rose
                    else -> Color(0xFF4ECDC4) // Cyan
                },
                startX = Random.nextFloat() * 1000f - 500f,
                startY = -50f,
                targetX = Random.nextFloat() * 1000f - 500f,
                targetY = 1500f + Random.nextFloat() * 500f,
                rotation = Random.nextFloat() * 360f
            )
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(999f),
        contentAlignment = Alignment.TopCenter
    ) {
        confettiParticles.forEach { particle ->
            val offsetY by animateFloatAsState(
                targetValue = particle.targetY,
                animationSpec = tween(
                    durationMillis = 2000 + Random.nextInt(1000),
                    easing = LinearEasing
                ),
                label = "confettiY_${particle.id}"
            )
            val offsetX by animateFloatAsState(
                targetValue = particle.targetX,
                animationSpec = tween(
                    durationMillis = 2000 + Random.nextInt(1000),
                    easing = LinearEasing
                ),
                label = "confettiX_${particle.id}"
            )
            val rotation by animateFloatAsState(
                targetValue = particle.rotation + 360f,
                animationSpec = tween(
                    durationMillis = 2000 + Random.nextInt(1000),
                    easing = LinearEasing
                ),
                label = "confettiRot_${particle.id}"
            )
            val alpha by animateFloatAsState(
                targetValue = 0f,
                animationSpec = tween(
                    durationMillis = 2000,
                    easing = LinearEasing
                ),
                label = "confettiAlpha_${particle.id}"
            )
            
            Box(
                modifier = Modifier
                    .offset(x = offsetX.dp, y = offsetY.dp)
                    .size(12.dp)
                    .rotate(rotation)
                    .alpha(alpha.coerceIn(0f, 1f))
                    .background(particle.color, CircleShape)
            )
        }
    }
}

data class ConfettiParticle(
    val id: Int,
    val color: Color,
    val startX: Float,
    val startY: Float,
    val targetX: Float,
    val targetY: Float,
    val rotation: Float
)
