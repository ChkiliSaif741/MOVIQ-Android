package tn.esprit.MOVIQ.Views.Recommendation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import tn.esprit.MOVIQ.Models.Watchlist
import tn.esprit.MOVIQ.ModelViews.Recommendation.WatchlistViewModel
import tn.esprit.MOVIQ.services.RecommendationService
import tn.esprit.MOVIQ.utils.ViewModelFactory
import tn.esprit.MOVIQ.utils.TokenManager
import io.ktor.client.HttpClient
import tn.esprit.MOVIQ.utils.KtorConfig
import tn.esprit.MOVIQ.Views.Components.AuroraBackground
import tn.esprit.MOVIQ.Views.Components.NebulaButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WatchlistScreen(
    navController: NavController,
    httpClient: HttpClient = KtorConfig.client
) {
    val context = LocalContext.current
    val tokenManager = remember { TokenManager(context) }
    val factory = ViewModelFactory(httpClient, tokenManager)
    val viewModel: WatchlistViewModel = viewModel(factory = factory)
    var showCreateDialog by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        viewModel.loadWatchlists()
    }
    
    val watchlists by viewModel.watchlists.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    
    Box(modifier = Modifier.fillMaxSize()) {
        AuroraBackground()
        
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("My Playlists", color = Color.White) },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
                        }
                    },
                    actions = {
                        IconButton(onClick = { showCreateDialog = true }) {
                            Icon(Icons.Default.Add, "Add", tint = Color.White)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent // Transparent top bar
                    )
                )
            },
            containerColor = Color.Transparent
        ) { paddingValues ->
        if (isLoading && watchlists.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF6B4CE5))
            }
        } else if (watchlists.isEmpty()) {
            EmptyWatchlistView(
                onCreateClick = { showCreateDialog = true },
                modifier = Modifier.padding(paddingValues)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(watchlists) { watchlist ->
                    WatchlistCard(
                        watchlist = watchlist,
                        viewModel = viewModel,
                        navController = navController
                    )
                }
            }
        }
        
        if (showCreateDialog) {
            CreateWatchlistDialog(
                viewModel = viewModel,
                onDismiss = { showCreateDialog = false }
            )
        }
    }
    }
}

@Composable
private fun EmptyWatchlistView(
    onCreateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.PlaylistAdd,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = Color.White.copy(alpha = 0.3f)
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "No Playlists",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "Create your first playlist to save movies for later",
            fontSize = 14.sp,
            color = Color.White.copy(alpha = 0.7f),
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        NebulaButton(
            text = "Create Playlist",
            onClick = onCreateClick
        )
    }
}

@Composable
private fun WatchlistCard(
    watchlist: Watchlist,
    viewModel: WatchlistViewModel,
    navController: NavController
) {
    var showDeleteAlert by remember { mutableStateOf(false) }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.05f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = watchlist.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    
                    if (!watchlist.description.isNullOrEmpty()) {
                        Text(
                            text = watchlist.description ?: "",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                    
                    Text(
                        text = "${watchlist.movies.size} movie${if (watchlist.movies.size > 1) "s" else ""}",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.5f)
                    )
                }
                
                if (!watchlist.isDefault) {
                    IconButton(onClick = { showDeleteAlert = true }) {
                        Icon(
                            Icons.Default.Delete,
                            "Delete",
                            tint = Color.Red
                        )
                    }
                }
            }
            
            if (watchlist.movies.isEmpty()) {
                Text(
                    text = "No movies in this playlist",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.5f),
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(watchlist.movies.take(5)) { watchlistMovie ->
                        AsyncImage(
                            model = watchlistMovie.movie.posterUrl,
                            contentDescription = watchlistMovie.movie.title,
                            modifier = Modifier
                                .size(width = 80.dp, height = 120.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    navController.navigate("movieDetail/${watchlistMovie.movie.id}")
                                },
                            contentScale = ContentScale.Crop
                        )
                    }
                    
                    if (watchlist.movies.size > 5) {
                        item {
                            // Show all movies button - navigate to watchlist detail or just show more
                            Box(
                                modifier = Modifier
                                    .size(width = 80.dp, height = 120.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "+${watchlist.movies.size - 5}",
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    
    if (showDeleteAlert) {
        AlertDialog(
            onDismissRequest = { showDeleteAlert = false },
            title = { Text("Delete Playlist") },
            text = { Text("Are you sure you want to delete this playlist?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteWatchlist(watchlist.id)
                        showDeleteAlert = false
                    }
                ) {
                    Text("Delete", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAlert = false }) {
                    Text("Cancel", color = Color.White)
                }
            },
            containerColor = Color(0xFF1A1A2E),
            titleContentColor = Color.White,
            textContentColor = Color.White
        )
    }
}

@Composable
private fun CreateWatchlistDialog(
    viewModel: WatchlistViewModel,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
        AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Playlist", color = Color.White) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Playlist Name") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF6B4CE5),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.5f)
                    )
                )
                
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF6B4CE5),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.5f)
                    )
                )
            }
        },
        confirmButton = {
            NebulaButton(
                text = "Create",
                onClick = {
                    viewModel.createWatchlist(
                        name = if (name.isEmpty()) "My Playlist" else name,
                        description = if (description.isEmpty()) null else description
                    )
                    onDismiss()
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.White)
            }
        },
        containerColor = Color(0xFF1A1A2E),
        titleContentColor = Color.White,
        textContentColor = Color.White
    )
}

