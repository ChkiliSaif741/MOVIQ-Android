package tn.esprit.MOVIQ.Views.Roulette

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import tn.esprit.MOVIQ.Models.Movie
import tn.esprit.MOVIQ.Models.PreferenceInsights
import kotlin.random.Random

/* ---------------------------------------------------------- */
/*  POPCORN SURPRISE MAIN OVERLAY                             */
/* ---------------------------------------------------------- */

@Composable
fun PopCornSurpriseBox(
    preferenceInsights: PreferenceInsights?,
    recommendedMovies: List<Movie>,
    isLoadingRecommendations: Boolean = false,
    errorMessage: String? = null,
    onDismiss: () -> Unit,
    onAddToWatchlist: (Movie) -> Unit,
    watchlistMessage: String? = null,
    modifier: Modifier = Modifier
) {
    var animationState by remember { mutableStateOf(AnimationState.INITIAL) }

    // Animation globale : zoom de la boîte, overlay, contenu
    val boxScale by animateFloatAsState(
        targetValue = when (animationState) {
            AnimationState.INITIAL -> 0.8f
            AnimationState.SHAKING -> 1f
            AnimationState.EXPLODING -> 1.15f
            AnimationState.OPENED -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "boxScale"
    )

    val overlayAlpha by animateFloatAsState(
        targetValue = if (animationState >= AnimationState.SHAKING) 0.85f else 0f,
        animationSpec = tween(400),
        label = "overlayAlpha"
    )

    val contentAlpha by animateFloatAsState(
        targetValue = if (animationState >= AnimationState.OPENED) 1f else 0f,
        animationSpec = tween(500, delayMillis = 250),
        label = "contentAlpha"
    )

    // Séquence : arrivée → ébullition → explosion → reveal
    LaunchedEffect(Unit) {
        delay(180)
        animationState = AnimationState.SHAKING     // bouillonnement
        delay(550)
        animationState = AnimationState.EXPLODING   // flash + popcorn
        delay(650)
        animationState = AnimationState.OPENED      // contenu
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .zIndex(1000f)
    ) {
        // Overlay cinéma
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = overlayAlpha),
                            Color.Black.copy(alpha = overlayAlpha * 1.1f)
                        ),
                        center = androidx.compose.ui.geometry.Offset(0.5f, 0.4f),
                        radius = 1200f
                    )
                )
                .clickable(enabled = animationState >= AnimationState.OPENED) { onDismiss() }
        )

        // Boîte + explosion
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .scale(boxScale)
        ) {
            PopCornBoxAnimation(state = animationState)
        }

        // Particules de pop-corn
        // Explosion ultra premium
if (animationState >= AnimationState.EXPLODING) {
    PopCornMegaExplosion(
        particleCount = 28
    )
}



        // Contenu après ouverture (message IA + films)
        if (animationState >= AnimationState.OPENED) {
            // Log pour debug
            LaunchedEffect(recommendedMovies.size) {
                println("🎬 PopCornSurpriseBox: ${recommendedMovies.size} films à afficher")
                recommendedMovies.forEachIndexed { index, movie ->
                    println("  ${index + 1}. ${movie.title}")
                }
            }
            
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(contentAlpha)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 60.dp, bottom = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AIMessageBubble(
                    preferenceInsights = preferenceInsights,
                    modifier = Modifier.padding(bottom = 28.dp)
                )

                if (recommendedMovies.isNotEmpty()) {
                    Text(
                        text = "🍿 Tonight's Movies",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(recommendedMovies) { movie ->
                            RecommendedMovieCard(
                                movie = movie,
                                onAddToWatchlist = { onAddToWatchlist(movie) }
                            )
                        }
                    }
                } else if (isLoadingRecommendations) {
                    // État de chargement
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Color.White)
                    }
                } else if (errorMessage != null) {
                    // Message d'erreur
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Filled.AutoAwesome,
                            contentDescription = "recommandations",
                            tint = Color.Yellow.copy(alpha = 0.7f),
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = errorMessage,
                            fontSize = 15.sp,
                            color = Color.White.copy(alpha = 0.8f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                } else {
                    // Afficher un message si aucune recommandation n'est disponible
                    Text(
                        text = "Loading recommendations...",
                        fontSize = 16.sp,
                        color = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        println("🔙 PopCornSurpriseBox: 'Continue the adventure' button clicked - closing the box")
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFFC107),
                        contentColor = Color.Black
                    )
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "🍿", fontSize = 20.sp)
                        Text(
                            text = "Continue the adventure",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
        
        // Notification de watchlist au-dessus de tout
        watchlistMessage?.let { message ->
            // Extraire le titre du film du message
            val title = message.replace("✅ ", "").replace(" added to 'My Watchlist'", "")
            
            var notificationVisible by remember { mutableStateOf(true) }
            
            LaunchedEffect(message) {
                delay(3000) // Afficher pendant 3 secondes
                notificationVisible = false
            }
            
            AnimatedVisibility(
                visible = notificationVisible,
                enter = slideInVertically(
                    initialOffsetY = { -it },
                    animationSpec = spring(
                        dampingRatio = 0.7f,
                        stiffness = 300f
                    )
                ) + fadeIn(animationSpec = tween(300)),
                exit = slideOutVertically(
                    targetOffsetY = { -it },
                    animationSpec = tween(300)
                ) + fadeOut(animationSpec = tween(300))
            ) {
                Card(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 100.dp)
                        .zIndex(2000f) // Au-dessus de tout
                        .padding(horizontal = 20.dp)
                        .shadow(
                            elevation = 20.dp,
                            shape = RoundedCornerShape(20.dp),
                            spotColor = Color(0xFFFFC107).copy(alpha = 0.5f)
                        ),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF1A1A2E)
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        width = 1.5.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFFFFC107).copy(alpha = 0.6f),
                                Color(0xFF6B4CE5).copy(alpha = 0.4f)
                            )
                        )
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .padding(vertical = 16.dp, horizontal = 20.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.BookmarkAdd,
                            contentDescription = "Ajouté à la watchlist",
                            tint = Color(0xFFFFC107),
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            Text(
                                text = "Added to My Watchlist",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = title,
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

enum class AnimationState {
    INITIAL,
    SHAKING,
    EXPLODING,
    OPENED
}

/* ---------------------------------------------------------- */
/*  BOÎTE DE POPCORN : ÉBULLITION + EXPLOSION                 */
/* ---------------------------------------------------------- */

@Composable
fun PopCornBoxAnimation(state: AnimationState) {
    // Transition continue pour le "bouillonnement"
    val pulseTransition = rememberInfiniteTransition(label = "pulse")

    val wobbleRotation by pulseTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(90, easing = FastOutLinearInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wobble"
    )

    val breathingScale by pulseTransition.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathing"
    )

    val steamOffset by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = -24f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "steamOffset"
    )

    // Glow d'explosion
    val explosionAlpha by animateFloatAsState(
        targetValue = if (state >= AnimationState.EXPLODING) 1f else 0f,
        animationSpec = tween(450, easing = FastOutSlowInEasing),
        label = "explosionAlpha"
    )

    val effectiveRotation =
        if (state == AnimationState.SHAKING) wobbleRotation else 0f
    val effectiveScale =
        when (state) {
            AnimationState.SHAKING -> breathingScale
            AnimationState.EXPLODING -> 1.15f
            AnimationState.INITIAL -> 0.9f
            AnimationState.OPENED -> 1f
        }

    Box(
        modifier = Modifier
            .size(220.dp)
            .scale(effectiveScale)
            .rotate(effectiveRotation),
        contentAlignment = Alignment.Center
    ) {
        // Glow doré / flash d'explosion
        if (explosionAlpha > 0f) {
            Box(
                modifier = Modifier
                    .size(260.dp)
                    .alpha(explosionAlpha)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFFF8E1).copy(alpha = 0.8f),
                                Color(0xFFFFC107).copy(alpha = 0.5f),
                                Color.Transparent
                            )
                        ),
                        CircleShape
                    )
            )
        }

        // Petit nuage de vapeur au-dessus pendant l'ébullition
        if (state == AnimationState.SHAKING) {
            Box(
                modifier = Modifier
                    .offset(y = (-120).dp + steamOffset.dp)
                    .size(width = 90.dp, height = 40.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.26f),
                                Color.Transparent
                            )
                        ),
                        CircleShape
                    )
            )
        }

        // Boîte de pop-corn stylée cinéma
        Column(
            modifier = Modifier
                .size(width = 180.dp, height = 190.dp)
                .shadow(20.dp, RoundedCornerShape(28.dp))
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xFF1A0A0A)),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Popcorn (haut)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(70.dp)
                    .background(Color.Transparent),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.Top
            ) {
                repeat(5) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .offset(
                                x = (-8 + it * 8).dp,
                                y = (-6 - Random.nextInt(0, 4)).dp
                            )
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFFFFF3E0),
                                        Color(0xFFFFE0B2)
                                    )
                                ),
                                CircleShape
                            )
                    )
                }
            }

            // Corps rayé rouge / blanc
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF8B0000),
                                Color(0xFF5D0202)
                            )
                        )
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(5) { index ->
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .weight(1f)
                                .padding(horizontal = 2.dp)
                                .background(
                                    if (index % 2 == 0)
                                        Color.White.copy(alpha = 0.85f)
                                    else
                                        Color.Transparent
                                )
                        )
                    }
                }

                Text(
                    text = "MOVIQ",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFFFC107),
                    modifier = Modifier
                        .align(Alignment.Center)
                )
            }
        }
    }
}

/* ---------------------------------------------------------- */
/*  PARTICULES POPCORN (EXPLOSION)                            */
/* ---------------------------------------------------------- */

@Composable
fun PopCornParticles() {
    // On crée les particules une seule fois
    val particles = remember {
        List(26) {
            val angle = Random.nextFloat() * 360f
            val speed = 80f + Random.nextFloat() * 120f
            val rad = Math.toRadians(angle.toDouble())
            Particle(
                id = it,
                // on part autour du (0,0), Box centré à l'écran
                targetX = (speed * kotlin.math.cos(rad)).toFloat(),
                targetY = (speed * kotlin.math.sin(rad)).toFloat()
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        particles.forEach { particle ->
            val offsetX by animateFloatAsState(
                targetValue = particle.targetX,
                animationSpec = tween(
                    durationMillis = 900,
                    easing = FastOutSlowInEasing
                ),
                label = "particleX"
            )
            val offsetY by animateFloatAsState(
                targetValue = particle.targetY,
                animationSpec = tween(
                    durationMillis = 900,
                    easing = FastOutSlowInEasing
                ),
                label = "particleY"
            )
            val alpha by animateFloatAsState(
                targetValue = 0f,
                animationSpec = tween(
                    durationMillis = 900,
                    easing = LinearEasing
                ),
                label = "particleAlpha"
            )
            val scale by animateFloatAsState(
                targetValue = 0.3f,
                animationSpec = tween(
                    durationMillis = 900,
                    easing = FastOutSlowInEasing
                ),
                label = "particleScale"
            )

            key(particle.id) {
                Box(
                    modifier = Modifier
                        .offset(x = offsetX.dp, y = offsetY.dp)
                        .scale(1f - scale)
                        .alpha(alpha.coerceIn(0f, 1f))
                        .size(18.dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFFFF8E1),
                                    Color(0xFFFFE0B2)
                                )
                            ),
                            CircleShape
                        )
                )
            }
        }
    }
}



@Composable
fun PopCornMegaExplosion(
    modifier: Modifier = Modifier,
    particleCount: Int = 32,
) {
    val lifetime = 1400
    val fallLifetime = 2200

    // Démarrage synchro de toute l’animation
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        started = true
    }

    // Particules principales (popcorn qui explose)
    val particles = remember {
        List(particleCount) {
            val angle = Random.nextDouble(0.0, Math.PI * 2)
            val speed = Random.nextDouble(160.0, 320.0)
            val rot = Random.nextDouble(-480.0, 480.0)
            PopParticle(angle = angle, speed = speed, rotationSpeed = rot)
        }
    }

    // Débris façon 3D (petits rectangles)
    val debrisList = remember {
        List(18) {
            val angle = Random.nextDouble(0.0, Math.PI * 2)
            val distance = Random.nextDouble(90.0, 220.0)
            DebrisParticle(angle = angle, distance = distance)
        }
    }

    // Popcorn en slow-motion qui tombe après l’explosion
    val fallingPopcorn = remember {
        List(14) {
            FallingPopCorn(
                startX = Random.nextInt(-120, 120),
                endY = Random.nextInt(90, 220),
                size = Random.nextInt(14, 24)
            )
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {

        /* ------------------------------------------------------ */
        /* ÉNORME FLASH CINÉMA (screen flash)                     */
        /* ------------------------------------------------------ */
        val flashAlpha by animateFloatAsState(
            targetValue = if (started) 0f else 1f,
            animationSpec = tween(260, easing = FastOutLinearInEasing),
            label = "flashAlpha"
        )

        if (flashAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .size(520.dp)
                    .alpha(flashAlpha)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                Color(0xFFFFFDE7),
                                Color(0xFFFFF59D),
                                Color.Transparent
                            )
                        ),
                        CircleShape
                    )
            )
        }

        /* ------------------------------------------------------ */
        /* DOUBLE SHOCKWAVE DORÉE                                 */
        /* ------------------------------------------------------ */
        val shockScale by animateFloatAsState(
            targetValue = if (started) 3.1f else 0f,
            animationSpec = tween(650, easing = FastOutSlowInEasing),
            label = "shockScale"
        )
        val shockAlpha by animateFloatAsState(
            targetValue = if (started) 0f else 1f,
            animationSpec = tween(650),
            label = "shockAlpha"
        )

        Box(
            modifier = Modifier
                .size(80.dp)
                .scale(shockScale)
                .alpha(shockAlpha.coerceAtLeast(0f))
                .border(
                    8.dp,
                    Color(0xFFFFD54F).copy(alpha = 0.9f),
                    CircleShape
                )
        )

        val goldWaveScale by animateFloatAsState(
            targetValue = if (started) 4.1f else 0f,
            animationSpec = tween(900, easing = LinearOutSlowInEasing),
            label = "goldWaveScale"
        )
        val goldWaveAlpha by animateFloatAsState(
            targetValue = if (started) 0f else 1f,
            animationSpec = tween(900),
            label = "goldWaveAlpha"
        )

        Box(
            modifier = Modifier
                .size(110.dp)
                .scale(goldWaveScale)
                .alpha(goldWaveAlpha.coerceAtLeast(0f))
                .border(
                    5.dp,
                    Color(0xFFFFC107).copy(alpha = 0.55f),
                    CircleShape
                )
        )

        /* ------------------------------------------------------ */
        /* FLAMMES STYLISÉES (cœur de l’explosion)                */
        /* ------------------------------------------------------ */
        val flameScale by animateFloatAsState(
            targetValue = if (started) 1.7f else 0.4f,
            animationSpec = tween(720, easing = FastOutSlowInEasing),
            label = "flameScale"
        )
        val flameAlpha by animateFloatAsState(
            targetValue = if (started) 0f else 1f,
            animationSpec = tween(950),
            label = "flameAlpha"
        )

        Box(
            modifier = Modifier
                .size(120.dp)
                .scale(flameScale)
                .alpha(flameAlpha.coerceAtLeast(0f))
                .background(
                    Brush.radialGradient(
                        listOf(
                            Color(0xFFFFF176),
                            Color(0xFFFFB300),
                            Color(0xFFEF6C00),
                            Color.Transparent
                        )
                    ),
                    CircleShape
                )
        )

        /* ------------------------------------------------------ */
        /* POPCORN PROJECTILES (explosion radiale)                */
        /* ------------------------------------------------------ */
        particles.forEach { p ->
            val travel by animateFloatAsState(
                targetValue = if (started) p.speed.toFloat() else 0f,
                animationSpec = tween(lifetime, easing = FastOutSlowInEasing),
                label = "travel"
            )
            val fade by animateFloatAsState(
                targetValue = if (started) 0f else 1f,
                animationSpec = tween((lifetime * 0.8f).toInt()),
                label = "fade"
            )
            val rotate by animateFloatAsState(
                targetValue = if (started) p.rotationSpeed.toFloat() else 0f,
                animationSpec = tween(lifetime),
                label = "rotate"
            )

            val x = (kotlin.math.cos(p.angle) * travel)
            val y = (kotlin.math.sin(p.angle) * travel * 0.9f)
            val size = (18 + Random.nextInt(0, 12)).dp

            Box(
                modifier = Modifier
                    .offset(x.dp, y.dp)
                    .size(size)
                    .rotate(rotate)
                    .alpha(fade.coerceIn(0f, 1f))
                    .background(
                        Brush.radialGradient(
                            listOf(
                                Color(0xFFFFF8E1),
                                Color(0xFFFFE0B2),
                                Color(0xFFFFC107),
                                Color(0xFFFFA000)
                            )
                        ),
                        CircleShape
                    )
            )
        }

        /* ------------------------------------------------------ */
        /* DÉBRIS 3D                                              */
        /* ------------------------------------------------------ */
        debrisList.forEach { d ->
            val distance by animateFloatAsState(
                targetValue = if (started) d.distance.toFloat() else 0f,
                animationSpec = tween(lifetime, easing = FastOutSlowInEasing),
                label = "debrisDistance"
            )
            val alpha by animateFloatAsState(
                targetValue = if (started) 0f else 1f,
                animationSpec = tween(lifetime),
                label = "debrisAlpha"
            )

            val x = (kotlin.math.cos(d.angle) * distance)
            val y = (kotlin.math.sin(d.angle) * distance * 0.65f)

            Box(
                modifier = Modifier
                    .offset(x.dp, y.dp)
                    .size(width = 10.dp, height = 20.dp)
                    .alpha(alpha.coerceIn(0f, 1f))
                    .rotate(Random.nextInt(-40, 40).toFloat())
                    .shadow(6.dp, RoundedCornerShape(4.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFF5D4037),
                                Color(0xFF3E2723)
                            )
                        ),
                        RoundedCornerShape(4.dp)
                    )
            )
        }

        /* ------------------------------------------------------ */
        /* POPCORN EN SLOW-MO QUI TOMBE                           */
        /* ------------------------------------------------------ */
        fallingPopcorn.forEach { f ->
            val fallY by animateFloatAsState(
                targetValue = if (started) f.endY.toFloat() else 0f,
                animationSpec = tween(
                    durationMillis = fallLifetime,
                    easing = LinearOutSlowInEasing
                ),
                label = "fallY"
            )

            val alpha by animateFloatAsState(
                targetValue = if (started) 0f else 1f,
                animationSpec = tween(fallLifetime),
                label = "fallAlpha"
            )

            Box(
                modifier = Modifier
                    .offset(
                        x = f.startX.dp,
                        y = fallY.dp
                    )
                    .size(f.size.dp)
                    .alpha(alpha.coerceIn(0f, 1f))
                    .background(
                        Brush.radialGradient(
                            listOf(
                                Color(0xFFFFF8E1),
                                Color(0xFFFFE0B2)
                            )
                        ),
                        CircleShape
                    )
            )
        }

        /* ------------------------------------------------------ */
        /* ÉCLAIRS LUMINEUX (Lightning)                           */
        /* ------------------------------------------------------ */
        val lightningAlpha by animateFloatAsState(
            targetValue = if (started) 0f else 1f,
            animationSpec = tween(380),
            label = "lightningAlpha"
        )

        if (lightningAlpha > 0.02f) {
            listOf(-35f, 20f).forEach { angle ->
                Box(
                    modifier = Modifier
                        .size(width = 6.dp, height = 120.dp)
                        .rotate(angle)
                        .alpha(lightningAlpha)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFFFFFFFF),
                                    Color(0xFFFFF176),
                                    Color.Transparent
                                )
                            ),
                            RoundedCornerShape(50)
                        )
                )
            }
        }

        /* ------------------------------------------------------ */
        /* SPARKS / GLOW PARTIEL (avant-plan)                     */
        /* ------------------------------------------------------ */
        repeat(26) {
            val sparkProgress by animateFloatAsState(
                targetValue = if (started) 1f else 0f,
                animationSpec = tween(520, easing = LinearEasing),
                label = "sparkProgress"
            )

            val sAlpha = 1f - sparkProgress
            val distance = 40 + Random.nextInt(0, 90)

            Box(
                modifier = Modifier
                    .offset(
                        x = (sparkProgress * Random.nextInt(-distance, distance)).dp,
                        y = (sparkProgress * Random.nextInt(-distance, distance)).dp
                    )
                    .size((3 + Random.nextInt(0, 4)).dp)
                    .alpha(sAlpha.coerceIn(0f, 1f))
                    .background(Color(0xFFFFEB3B), CircleShape)
            )
        }
    }
}



data class DebrisParticle(
    val angle: Double,
    val distance: Double
)

data class FallingPopCorn(
    val startX: Int,
    val endY: Int,
    val size: Int
)

data class PopParticle(
    val angle: Double,
    val speed: Double,
    val rotationSpeed: Double
)



data class Particle(
    val id: Int,
    val targetX: Float,
    val targetY: Float
)

/* ---------------------------------------------------------- */
/*  MESSAGE IA                                                */
/* ---------------------------------------------------------- */

@Composable
fun AIMessageBubble(
    preferenceInsights: PreferenceInsights?,
    modifier: Modifier = Modifier
) {
    val message = remember(preferenceInsights) {
        generateAIMessage(preferenceInsights)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF1C0520),
                        Color(0xFF2A0A35),
                        Color(0xFF1C0520)
                    )
                )
            )
            .shadow(20.dp, RoundedCornerShape(24.dp))
            .padding(22.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = Color(0xFFFFC107),
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "MOVIQ AI",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFFC107)
                )
            }

            Divider(
                color = Color.White.copy(alpha = 0.2f),
                thickness = 1.dp
            )

            Text(
                text = message,
                fontSize = 15.sp,
                color = Color.White.copy(alpha = 0.94f),
                lineHeight = 22.sp,
                textAlign = TextAlign.Start
            )
        }
    }
}

fun generateAIMessage(insights: PreferenceInsights?): String {
    if (insights == null) {
        return "🍿 Après tes 10 derniers swipes, MOVIQ a capté une vibe intéressante dans tes choix. Continue à explorer, on est en train de cerner ton profil cinéma..."
    }

    val genres = insights.preferredGenres.take(3)
    val tone = insights.preferredTone.lowercase()

    return when {
        genres.any { it.equals("horror", true) || it.equals("thriller", true) } -> {
            "🎬 OK, là on est sur un mood frissons sérieux. Tes derniers swipes montrent une grosse attirance pour les thrillers psychologiques et les ambiances sombres. Voici une sélection spécialement pensée pour t’accrocher au siège ce soir..."
        }
        genres.any { it.equals("romance", true) || it.equals("drama", true) } -> {
            "🍿 Tes choix récents respirent l’émotion : romances, drames, histoires qui touchent. MOVIQ t’a préparé une playlist cinéma pleine de moments forts pour ta soirée..."
        }
        genres.any { it.equals("sci-fi", true) || it.equals("fantasy", true) } -> {
            "👽 Tu as l’âme d’un explorateur. Sci-Fi, mondes parallèles, aventures fantastiques… tes swipes récents le prouvent. Prêt(e) pour un voyage hors de la réalité ?"
        }
        genres.any { it.equals("action", true) || it.equals("adventure", true) } -> {
            "⚡ Explosion d’adrénaline détectée ! Cascades, poursuites, combats… MOVIQ a compris que tu veux du rythme. Voilà ta sélection dynamite pour ce soir."
        }
        "dark" in tone -> {
            "🌑 Tu sembles attiré(e) par des univers sombres, intenses, parfois dérangeants. Pas de souci, MOVIQ a préparé des films à la hauteur de cette vibe."
        }
        "feel-good" in tone -> {
            "😊 Tu veux du réconfort, des sourires, des fins qui font du bien. Voici une sélection feel-good calibrée pour te remonter le moral."
        }
        else -> {
            val genresText = genres.joinToString(", ")
            "🎬 Après tes derniers swipes, MOVIQ a détecté que tu es surtout intéressé(e) par : $genresText. Voici une sélection taillée pour toi, à regarder ce soir."
        }
    }
}

/* ---------------------------------------------------------- */
/*  CARTE FILM RECOMMANDÉ                                    */
/* ---------------------------------------------------------- */

@Composable
fun RecommendedMovieCard(
    movie: Movie,
    onAddToWatchlist: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .width(160.dp)
            .height(280.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1C0520)
        )
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                AsyncImage(
                    model = movie.posterUrl,
                    contentDescription = movie.title,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
                    contentScale = ContentScale.Crop
                )

                FloatingActionButton(
                    onClick = onAddToWatchlist,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(40.dp),
                    containerColor = Color(0xFFFFC107),
                    contentColor = Color.Black
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Ajouter",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = movie.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 2
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = null,
                        tint = Color(0xFFFFC107),
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = String.format("%.1f", movie.rating),
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}
