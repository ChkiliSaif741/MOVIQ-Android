package tn.esprit.MOVIQ.Views.Roulette

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import tn.esprit.MOVIQ.Models.Movie
import tn.esprit.MOVIQ.Models.SwipeAction
import tn.esprit.MOVIQ.ModelViews.Roulette.RouletteViewModel
import tn.esprit.MOVIQ.services.RouletteService
import tn.esprit.MOVIQ.utils.TokenManager
import tn.esprit.MOVIQ.utils.ViewModelFactory
import io.ktor.client.HttpClient
import androidx.compose.ui.geometry.Offset

@Composable
fun MovieRouletteScreen(
    onNavigateBack: () -> Unit,
    onNavigateToDetails: (String) -> Unit,
    httpClient: HttpClient,
    tokenManager: TokenManager,
    viewModelFactory: ViewModelFactory
) {
    val viewModel: RouletteViewModel = viewModel(factory = viewModelFactory)
    
    val currentMovie by viewModel.currentMovie.collectAsState()
    val nextMovie by viewModel.nextMovie.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val swipeState by viewModel.swipeState.collectAsState()
    
    // Animations
    val offsetX by animateFloatAsState(
        targetValue = swipeState.offsetX,
        animationSpec = tween(300),
        label = "offsetX"
    )
    val offsetY by animateFloatAsState(
        targetValue = swipeState.offsetY,
        animationSpec = tween(300),
        label = "offsetY"
    )
    val rotation by animateFloatAsState(
        targetValue = swipeState.rotation,
        animationSpec = tween(300),
        label = "rotation"
    )
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF6B4CE5),
                        Color(0xFF1a1a2e)
                    )
                )
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Retour",
                        tint = Color.White
                    )
                }
                
                Text(
                    text = "Movie Roulette",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                
                IconButton(onClick = { /* Settings */ }) {
                    Icon(
                        Icons.Default.Settings,
                        contentDescription = "Paramètres",
                        tint = Color.White
                    )
                }
            }
            
            // Zone des cartes
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                when {
                    isLoading -> {
                        CircularProgressIndicator(color = Color.White)
                    }
                    errorMessage != null || currentMovie == null -> {
                        // Afficher un message d'erreur avec un bouton pour revenir
                        Column(
                            modifier = Modifier.padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Default.Movie,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.7f),
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = errorMessage ?: "Aucun film disponible",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Vous avez peut-être swipé tous les films disponibles !",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 14.sp,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                            Button(
                                onClick = onNavigateBack,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF6B4CE5)
                                )
                            ) {
                                Text("Retour", color = Color.White)
                            }
                        }
                    }
                    currentMovie != null -> {
                        // Carte suivante (en arrière)
                        nextMovie?.let { movie ->
                            MovieCard(
                                movie = movie,
                                modifier = Modifier
                                    .size(width = 320.dp, height = 580.dp)
                                    .scale(0.95f)
                                    .alpha(0.7f)
                                    .offset(y = 20.dp)
                            )
                        }
                        
                        // Carte principale
                        currentMovie?.let { movie ->
                            // Réinitialiser l'offset quand le film change
                            LaunchedEffect(movie.id) {
                                viewModel.resetSwipeState()
                            }
                            
                            MovieCard(
                                movie = movie,
                                modifier = Modifier
                                    .size(width = 320.dp, height = 580.dp)
                                    .pointerInput(movie.id) {
                                        detectDragGestures(
                                            onDragStart = {
                                                // Réinitialiser l'offset au début d'un nouveau geste de drag
                                                viewModel.updateSwipeState(0f, 0f)
                                                println("🎯 Drag started for movie: ${movie.id}")
                                            },
                                            onDragEnd = {
                                                println("🎯 Drag ended. OffsetX: ${viewModel.swipeState.value.offsetX}, OffsetY: ${viewModel.swipeState.value.offsetY}")
                                                // Vérifier que le film correspond toujours au film actuel avant de traiter le swipe
                                                val currentMovie = viewModel.currentMovie.value
                                                if (currentMovie != null && currentMovie.id == movie.id) {
                                                    viewModel.handleSwipeEnd(movie)
                                                } else {
                                                    // Si le film a changé pendant le drag, réinitialiser
                                                    viewModel.resetSwipeState()
                                                }
                                            }
                                        ) { change, dragAmount ->
                                            // Ajouter le déplacement relatif à l'offset actuel (accumulation)
                                            viewModel.addToSwipeState(dragAmount.x, dragAmount.y)
                                        }
                                    }
                                    .offset(x = offsetX.dp, y = offsetY.dp)
                                    .rotate(rotation)
                            )
                            
                            // Badge LIKE/NOPE
                            if (kotlin.math.abs(offsetX) > 50) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .offset(
                                            x = if (offsetX > 0) 120.dp else (-120).dp,
                                            y = (-200).dp
                                        )
                                ) {
                                    Text(
                                        text = if (offsetX > 0) "LIKE ❤️" else "NOPE 👎",
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (offsetX > 0) Color.Green else Color.Red,
                                        modifier = Modifier
                                            .background(
                                                Color.White.copy(alpha = 0.9f),
                                                RoundedCornerShape(10.dp)
                                            )
                                            .padding(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            
            // Actions rapides
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 40.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        currentMovie?.let { viewModel.swipeMovie(it, SwipeAction.DISLIKE) }
                    },
                    modifier = Modifier.size(60.dp)
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Dislike",
                        tint = Color.Red,
                        modifier = Modifier.size(50.dp)
                    )
                }
                
                Spacer(modifier = Modifier.width(40.dp))
                
                IconButton(
                    onClick = {
                        currentMovie?.let { onNavigateToDetails(it.id) }
                    },
                    modifier = Modifier.size(50.dp)
                ) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = "Détails",
                        tint = Color.Blue,
                        modifier = Modifier.size(40.dp)
                    )
                }
                
                Spacer(modifier = Modifier.width(40.dp))
                
                IconButton(
                    onClick = {
                        currentMovie?.let { viewModel.swipeMovie(it, SwipeAction.LIKE) }
                    },
                    modifier = Modifier.size(60.dp)
                ) {
                    Icon(
                        Icons.Default.Favorite,
                        contentDescription = "Like",
                        tint = Color.Green,
                        modifier = Modifier.size(50.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun MovieCard(
    movie: Movie,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column {
            // Poster
            AsyncImage(
                model = movie.posterUrl,
                contentDescription = movie.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(480.dp)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
                contentScale = ContentScale.Crop
            )
            
            // Infos
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1a1a2e))
                    .padding(16.dp)
            ) {
                Text(
                    text = movie.title,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Genres
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        movie.genres.take(2).forEach { genre ->
                            Text(
                                text = genre,
                                fontSize = 12.sp,
                                color = Color.White,
                                modifier = Modifier
                                    .background(
                                        Color.White.copy(alpha = 0.2f),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    
                    // Rating
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = "Rating",
                            tint = Color.Yellow,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = String.format("%.1f", movie.rating),
                            fontSize = 14.sp,
                            color = Color.White
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Synopsis
                Text(
                    text = movie.overview,
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.8f),
                    maxLines = 2
                )
            }
        }
    }
}

