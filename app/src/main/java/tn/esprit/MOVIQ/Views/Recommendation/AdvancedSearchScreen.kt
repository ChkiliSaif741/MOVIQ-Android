package tn.esprit.MOVIQ.Views.Recommendation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.*
import androidx.compose.material3.SliderDefaults
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import java.util.Calendar
import androidx.navigation.NavController
import coil.compose.AsyncImage
import tn.esprit.MOVIQ.Models.Movie
import tn.esprit.MOVIQ.Models.SearchSuggestion
import tn.esprit.MOVIQ.ModelViews.Recommendation.AdvancedSearchViewModel
import tn.esprit.MOVIQ.Views.Components.AuroraBackground
import tn.esprit.MOVIQ.Views.Components.NebulaButton
// Removed AnimatedBack import - using IconButton instead

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvancedSearchScreen(
    navController: NavController,
    viewModel: AdvancedSearchViewModel
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val totalResults by viewModel.totalResults.collectAsState()
    val suggestions by viewModel.suggestions.collectAsState()
    val showSuggestions by viewModel.showSuggestions.collectAsState()
    val isSearching by viewModel.isSearching.collectAsState()
    val isLoadingMore by viewModel.isLoadingMore.collectAsState()
    val hasMorePages by viewModel.hasMorePages.collectAsState()
    val activeFiltersCount by viewModel.activeFiltersCount.collectAsState()
    val filters by viewModel.filters.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    
    var showFiltersSheet by remember { mutableStateOf(false) }
    
    // Auto-search when filters change
    LaunchedEffect(filters) {
        if (searchQuery.isNotEmpty() || activeFiltersCount > 0) {
            viewModel.performSearch()
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1a1a2e))
    ) {
        // Aurora Background
        AuroraBackground()
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        Icons.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                
                Spacer(modifier = Modifier.width(8.dp))
                
                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.updateSearchQuery(it) },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    placeholder = { Text("Search for a movie...") },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.clearSearch() }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF6B4CE5),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
                    ),
                    shape = RoundedCornerShape(28.dp),
                    singleLine = true,
                    // Touche « Rechercher » du clavier : lance la recherche et ferme les suggestions
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { viewModel.submitSearch() })
                )
                
                Spacer(modifier = Modifier.width(8.dp))
                
                // Filter Button
                IconButton(
                    onClick = { showFiltersSheet = true },
                    modifier = Modifier
                        .size(56.dp)
                        .background(
                            if (activeFiltersCount > 0) Color(0xFF6B4CE5) else Color.White.copy(alpha = 0.1f),
                            RoundedCornerShape(16.dp)
                        )
                ) {
                    BadgedBox(
                        badge = {
                            if (activeFiltersCount > 0) {
                                Badge {
                                    Text(
                                        text = activeFiltersCount.toString(),
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    ) {
                        Icon(
                            Icons.Default.FilterList,
                            contentDescription = "Filters",
                            tint = Color.White
                        )
                    }
                }
            }
            
            // Suggestions Dropdown
            AnimatedVisibility(
                visible = showSuggestions && suggestions.isNotEmpty(),
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .heightIn(max = 300.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF1a1a2e).copy(alpha = 0.95f)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    LazyColumn {
                        items(suggestions) { suggestion ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.selectSuggestion(suggestion) }
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (suggestion.posterUrl != null) {
                                    AsyncImage(
                                        model = suggestion.posterUrl,
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = suggestion.title,
                                        color = Color.White,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    if (suggestion.releaseDate != null) {
                                        Text(
                                            text = suggestion.releaseDate.take(4),
                                            color = Color.White.copy(alpha = 0.6f),
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                            Divider(color = Color.White.copy(alpha = 0.1f))
                        }
                    }
                }
            }
            
            // Results
            if (searchQuery.isEmpty() && activeFiltersCount == 0) {
                // Empty State
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = null,
                            modifier = Modifier.size(80.dp),
                            tint = Color.White.copy(alpha = 0.3f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Search for a movie",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Use the search bar or filters to find movies",
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 14.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            } else {
                // Results Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isSearching) "Searching..." else "$totalResults results",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    if (activeFiltersCount > 0) {
                        TextButton(onClick = { viewModel.clearFilters() }) {
                            Text("Reset", color = Color(0xFF6B4CE5))
                        }
                    }
                }
                
                if (errorMessage != null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.Red.copy(alpha = 0.2f)
                        )
                    ) {
                        Text(
                            text = errorMessage ?: "Error",
                            color = Color.White,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
                
                // Movies Grid
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(searchResults) { movie ->
                        MovieCard(movie = movie, navController = navController)
                    }
                    
                    // Load More
                    if (hasMorePages) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isLoadingMore) {
                                    CircularProgressIndicator(color = Color(0xFF6B4CE5))
                                } else {
                                    TextButton(onClick = { viewModel.loadMoreResults() }) {
                                        Text("Load more", color = Color(0xFF6B4CE5))
                                    }
                                }
                            }
                        }
                    }
                }
                
                if (isSearching && searchResults.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Color(0xFF6B4CE5))
                    }
                }
            }
        }
        
        // Filters Bottom Sheet
        if (showFiltersSheet) {
            FiltersBottomSheet(
                filters = filters,
                onDismiss = { showFiltersSheet = false },
                onFiltersChange = { updated ->
                    viewModel.updateFilters { updated }
                },
                onApply = {
                    showFiltersSheet = false
                    viewModel.performSearch()
                },
                viewModel = viewModel
            )
        }
    }
}

@Composable
fun MovieCard(movie: Movie, navController: NavController) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                navController.navigate("movieDetail/${movie.id}")
            },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1a1a2e).copy(alpha = 0.8f)
        )
    ) {
        Column {
            AsyncImage(
                model = movie.posterUrl ?: "",
                contentDescription = movie.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                contentScale = androidx.compose.ui.layout.ContentScale.Crop
            )
            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                Text(
                    text = movie.title,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = null,
                        tint = Color(0xFFFFD700),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = String.format("%.1f", movie.rating),
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FiltersBottomSheet(
    filters: tn.esprit.MOVIQ.Models.AdvancedSearchRequest,
    onDismiss: () -> Unit,
    onFiltersChange: (tn.esprit.MOVIQ.Models.AdvancedSearchRequest) -> Unit,
    onApply: () -> Unit,
    viewModel: AdvancedSearchViewModel
) {
    var selectedGenres by remember { mutableStateOf(filters.genres?.toSet() ?: emptySet()) }
    var directorQuery by remember { mutableStateOf(filters.director ?: "") }
    var actorQuery by remember { mutableStateOf("") }
    var selectedActors by remember { mutableStateOf(filters.actors?.toSet() ?: emptySet()) }
    var minRating by remember { mutableStateOf(filters.minRating?.toFloat() ?: 0f) }
    var maxRating by remember { mutableStateOf(filters.maxRating?.toFloat() ?: 10f) }
    var minDuration by remember { mutableStateOf(filters.minDuration?.toFloat() ?: 0f) }
    var maxDuration by remember { mutableStateOf(filters.maxDuration?.toFloat() ?: 300f) }
    var sortBy by remember { mutableStateOf(filters.sortBy ?: "popularity") }
    var sortOrder by remember { mutableStateOf(filters.sortOrder ?: "desc") }
    
    // Collect person suggestions states at the top level for proper recomposition
    val personSuggestions by viewModel.personSuggestions.collectAsState()
    val showPersonSuggestions by viewModel.showPersonSuggestions.collectAsState()
    
    // Collect actor and director suggestions separately
    val actorSuggestions by viewModel.actorSuggestions.collectAsState()
    val showActorSuggestions by viewModel.showActorSuggestions.collectAsState()
    val directorSuggestions by viewModel.directorSuggestions.collectAsState()
    val showDirectorSuggestions by viewModel.showDirectorSuggestions.collectAsState()
    
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1a1a2e),
        contentColor = Color.White
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                Text(
                    text = "Search Filters",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            
            // Genres Section
            item {
                FilterSection(
                    title = "Genres",
                    icon = Icons.Default.Movie
                ) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(tn.esprit.MOVIQ.Models.MovieGenre.values().toList()) { genre ->
                            CustomFilterChip(
                                selected = selectedGenres.contains(genre.displayName),
                                label = genre.displayName,
                                icon = genre.icon,
                                onClick = {
                                    selectedGenres = if (selectedGenres.contains(genre.displayName)) {
                                        selectedGenres - genre.displayName
                                    } else {
                                        selectedGenres + genre.displayName
                                    }
                                    onFiltersChange(filters.copy(genres = selectedGenres.toList().takeIf { it.isNotEmpty() }))
                                }
                            )
                        }
                    }
                }
            }
            
            // Actors Section
            item {
                FilterSection(
                    title = "Actors",
                    icon = Icons.Default.Person
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = actorQuery,
                                onValueChange = { 
                                    actorQuery = it
                                    viewModel.searchActor(it)
                                },
                                placeholder = { Text("Search for an actor...", color = Color.White.copy(alpha = 0.5f)) },
                                modifier = Modifier.weight(1f),
                                leadingIcon = {
                                    Icon(Icons.Default.Search, contentDescription = null, tint = Color.White.copy(alpha = 0.7f))
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = Color(0xFF6B4CE5),
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
                                ),
                                singleLine = true,
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        if (actorQuery.isNotBlank() && !selectedActors.contains(actorQuery.trim())) {
                                            selectedActors = selectedActors + actorQuery.trim()
                                            actorQuery = ""
                                            viewModel.hideActorSuggestions()
                                            onFiltersChange(filters.copy(actors = selectedActors.toList()))
                                        }
                                    }
                                ),
                                keyboardOptions = KeyboardOptions(
                                    imeAction = ImeAction.Done
                                )
                            )
                            
                            Button(
                                onClick = {
                                    if (actorQuery.isNotBlank() && !selectedActors.contains(actorQuery.trim())) {
                                        selectedActors = selectedActors + actorQuery.trim()
                                        actorQuery = ""
                                        viewModel.hideActorSuggestions()
                                        onFiltersChange(filters.copy(actors = selectedActors.toList()))
                                    }
                                },
                                enabled = actorQuery.isNotBlank() && !selectedActors.contains(actorQuery.trim()),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF6B4CE5),
                                    disabledContainerColor = Color.White.copy(alpha = 0.2f)
                                ),
                                modifier = Modifier.height(56.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.White)
                            }
                        }
                        
                        // Actor Suggestions Dropdown
                        AnimatedVisibility(
                            visible = showActorSuggestions && actorSuggestions.isNotEmpty(),
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 200.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color(0xFF2D2D3A)
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                LazyColumn {
                                    items(actorSuggestions) { person ->
                                        Column {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        if (!selectedActors.contains(person.name)) {
                                                            selectedActors = selectedActors + person.name
                                                            actorQuery = ""
                                                            viewModel.hideActorSuggestions()
                                                            onFiltersChange(filters.copy(actors = selectedActors.toList()))
                                                        }
                                                    }
                                                    .padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                if (person.profileUrl != null) {
                                                    AsyncImage(
                                                        model = person.profileUrl,
                                                        contentDescription = null,
                                                        modifier = Modifier
                                                            .size(40.dp)
                                                            .clip(RoundedCornerShape(20.dp))
                                                    )
                                                    Spacer(modifier = Modifier.width(12.dp))
                                                }
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = person.name,
                                                        color = Color.White,
                                                        fontSize = 14.sp,
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                    person.knownFor?.let { known ->
                                                        Text(
                                                            text = known,
                                                            color = Color.White.copy(alpha = 0.6f),
                                                            fontSize = 12.sp
                                                        )
                                                    }
                                                }
                                            }
                                            Divider(color = Color.White.copy(alpha = 0.1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                    
                    if (selectedActors.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(selectedActors.toList()) { actor ->
                                SelectedChip(
                                    text = actor,
                                    onRemove = {
                                        selectedActors = selectedActors - actor
                                        onFiltersChange(filters.copy(actors = selectedActors.toList().takeIf { it.isNotEmpty() }))
                                    }
                                )
                            }
                        }
                    }
                }
            }
            
            // Director Section
            item {
                FilterSection(
                    title = "Director",
                    icon = Icons.Default.Person
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = directorQuery,
                                onValueChange = { 
                                    directorQuery = it
                                    viewModel.searchDirector(it)
                                },
                                placeholder = { Text("Director name...", color = Color.White.copy(alpha = 0.5f)) },
                                modifier = Modifier.weight(1f),
                                leadingIcon = {
                                    Icon(Icons.Default.Person, contentDescription = null, tint = Color.White.copy(alpha = 0.7f))
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = Color(0xFF6B4CE5),
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
                                ),
                                singleLine = true,
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        if (directorQuery.isNotBlank()) {
                                            viewModel.hideDirectorSuggestions()
                                            onFiltersChange(filters.copy(director = directorQuery.trim()))
                                        }
                                    }
                                ),
                                keyboardOptions = KeyboardOptions(
                                    imeAction = ImeAction.Done
                                )
                            )
                            
                            Button(
                                onClick = {
                                    if (directorQuery.isNotBlank()) {
                                        viewModel.hideDirectorSuggestions()
                                        onFiltersChange(filters.copy(director = directorQuery.trim()))
                                    }
                                },
                                enabled = directorQuery.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF6B4CE5),
                                    disabledContainerColor = Color.White.copy(alpha = 0.2f)
                                ),
                                modifier = Modifier.height(56.dp)
                            ) {
                                Icon(Icons.Default.Check, contentDescription = "Validate", tint = Color.White)
                            }
                        }
                        
                        // Director Suggestions Dropdown
                        AnimatedVisibility(
                            visible = showDirectorSuggestions && directorSuggestions.isNotEmpty() && directorQuery.isNotBlank(),
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 200.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color(0xFF2D2D3A)
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                LazyColumn {
                                    items(directorSuggestions) { person ->
                                        Column {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        directorQuery = person.name
                                                        viewModel.hideDirectorSuggestions()
                                                        onFiltersChange(filters.copy(director = person.name))
                                                    }
                                                    .padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                if (person.profileUrl != null) {
                                                    AsyncImage(
                                                        model = person.profileUrl,
                                                        contentDescription = null,
                                                        modifier = Modifier
                                                            .size(40.dp)
                                                            .clip(RoundedCornerShape(20.dp))
                                                    )
                                                    Spacer(modifier = Modifier.width(12.dp))
                                                }
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = person.name,
                                                        color = Color.White,
                                                        fontSize = 14.sp,
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                    person.knownFor?.let { known ->
                                                        Text(
                                                            text = known,
                                                            color = Color.White.copy(alpha = 0.6f),
                                                            fontSize = 12.sp
                                                        )
                                                    }
                                                }
                                            }
                                            Divider(color = Color.White.copy(alpha = 0.1f))
                                        }
                                    }
                                }
                            }
                        }
                        
                        // Display selected director
                        if (directorQuery.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier
                                    .background(
                                        color = Color(0xFF6B4CE5),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Person,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = directorQuery,
                                    color = Color.White,
                                    fontSize = 12.sp
                                )
                                IconButton(
                                    onClick = {
                                        directorQuery = ""
                                        onFiltersChange(filters.copy(director = null))
                                    },
                                    modifier = Modifier.size(20.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Remove",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            
            // Year Range Section
            item {
                var yearFrom by remember { mutableStateOf(filters.yearFrom?.toFloat() ?: 1900f) }
                var yearTo by remember { mutableStateOf(filters.yearTo?.toFloat() ?: Calendar.getInstance().get(Calendar.YEAR).toFloat()) }
                val currentYear = Calendar.getInstance().get(Calendar.YEAR)
                
                FilterSection(
                    title = "Release year",
                    icon = Icons.Default.DateRange
                ) {
                    // Year From Slider
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("From", fontSize = 14.sp, color = Color.White.copy(alpha = 0.7f))
                            Text(
                                "${yearFrom.toInt()}",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF6B4CE5)
                            )
                        }
                        Slider(
                            value = yearFrom,
                            onValueChange = { 
                                yearFrom = it
                                if (yearFrom > yearTo) yearTo = yearFrom
                                onFiltersChange(filters.copy(
                                    yearFrom = yearFrom.toInt(),
                                    yearTo = yearTo.toInt()
                                ))
                            },
                            valueRange = 1900f..currentYear.toFloat(),
                            modifier = Modifier.fillMaxWidth(),
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFF6B4CE5),
                                activeTrackColor = Color(0xFF6B4CE5),
                                inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                            )
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Year To Slider
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("To", fontSize = 14.sp, color = Color.White.copy(alpha = 0.7f))
                            Text(
                                "${yearTo.toInt()}",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF6B4CE5)
                            )
                        }
                        Slider(
                            value = yearTo,
                            onValueChange = { 
                                yearTo = it
                                if (yearTo < yearFrom) yearFrom = yearTo
                                onFiltersChange(filters.copy(
                                    yearFrom = yearFrom.toInt(),
                                    yearTo = yearTo.toInt()
                                ))
                            },
                            valueRange = 1900f..currentYear.toFloat(),
                            modifier = Modifier.fillMaxWidth(),
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFF6B4CE5),
                                activeTrackColor = Color(0xFF6B4CE5),
                                inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                            )
                        )
                    }
                    
                    // Year Range Display
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            "${yearFrom.toInt()} - ${yearTo.toInt()}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF6B4CE5),
                            modifier = Modifier
                                .background(
                                    Color(0xFF6B4CE5).copy(alpha = 0.2f),
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }
            
            // Rating Section
            item {
                FilterSection(
                    title = "Minimum Rating",
                    icon = Icons.Default.Star
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("0.0", fontSize = 14.sp, color = Color.White.copy(alpha = 0.7f))
                        Text(
                            String.format("%.1f", minRating),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFD700)
                        )
                        Text("10.0", fontSize = 14.sp, color = Color.White.copy(alpha = 0.7f))
                    }
                    Slider(
                        value = minRating,
                        onValueChange = { 
                            minRating = it
                            if (minRating > maxRating) maxRating = minRating
                            onFiltersChange(filters.copy(
                                minRating = minRating.toDouble(),
                                maxRating = maxRating.toDouble()
                            ))
                        },
                        valueRange = 0f..10f,
                        steps = 19,
                        modifier = Modifier.fillMaxWidth(),
                        colors = SliderDefaults.colors(
                            thumbColor = Color(0xFFFFD700),
                            activeTrackColor = Color(0xFFFFD700),
                            inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                        )
                    )
                }
            }
            
            // Duration Section
            item {
                FilterSection(
                    title = "Duration (minutes)",
                    icon = Icons.Default.AccessTime
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("0 min", fontSize = 14.sp, color = Color.White.copy(alpha = 0.7f))
                        Text(
                            "${minDuration.toInt()} - ${maxDuration.toInt()} min",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00BCD4)
                        )
                        Text("300 min", fontSize = 14.sp, color = Color.White.copy(alpha = 0.7f))
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Min Duration
                    Text("Minimum", fontSize = 12.sp, color = Color.White.copy(alpha = 0.6f))
                    Slider(
                        value = minDuration,
                        onValueChange = { 
                            minDuration = it
                            if (minDuration > maxDuration) maxDuration = minDuration
                            onFiltersChange(filters.copy(
                                minDuration = minDuration.toInt(),
                                maxDuration = maxDuration.toInt()
                            ))
                        },
                        valueRange = 0f..300f,
                        steps = 29,
                        modifier = Modifier.fillMaxWidth(),
                        colors = SliderDefaults.colors(
                            thumbColor = Color(0xFF00BCD4),
                            activeTrackColor = Color(0xFF00BCD4),
                            inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Max Duration
                    Text("Maximum", fontSize = 12.sp, color = Color.White.copy(alpha = 0.6f))
                    Slider(
                        value = maxDuration,
                        onValueChange = { 
                            maxDuration = it
                            if (maxDuration < minDuration) minDuration = maxDuration
                            onFiltersChange(filters.copy(
                                minDuration = minDuration.toInt(),
                                maxDuration = maxDuration.toInt()
                            ))
                        },
                        valueRange = 0f..300f,
                        steps = 29,
                        modifier = Modifier.fillMaxWidth(),
                        colors = SliderDefaults.colors(
                            thumbColor = Color(0xFF00BCD4),
                            activeTrackColor = Color(0xFF00BCD4),
                            inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                        )
                    )
                }
            }
            
            // Sort Options
            item {
                FilterSection(
                    title = "Sort by",
                    icon = Icons.Default.Sort
                ) {
                    val sortOptions = listOf(
                        "popularity" to "Popularity",
                        "rating" to "Rating",
                        "releaseDate" to "Release Date",
                        "title" to "Title",
                        "duration" to "Duration"
                    )
                    
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(sortOptions) { (value, label) ->
                            CustomFilterChip(
                                selected = sortBy == value,
                                label = label,
                                onClick = {
                                    sortBy = value
                                    onFiltersChange(filters.copy(sortBy = value))
                                }
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CustomFilterChip(
                            selected = sortOrder == "desc",
                            label = "Descending",
                            icon = "arrow_downward",
                            onClick = {
                                sortOrder = "desc"
                                onFiltersChange(filters.copy(sortOrder = "desc"))
                            },
                            modifier = Modifier.weight(1f)
                        )
                        CustomFilterChip(
                            selected = sortOrder == "asc",
                            label = "Ascending",
                            icon = "arrow_upward",
                            onClick = {
                                sortOrder = "asc"
                                onFiltersChange(filters.copy(sortOrder = "asc"))
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            
            // Action Buttons
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            selectedGenres = emptySet()
                            directorQuery = ""
                            selectedActors = emptySet()
                            minRating = 0f
                            maxRating = 10f
                            minDuration = 0f
                            maxDuration = 300f
                            sortBy = "popularity"
                            sortOrder = "desc"
                            onFiltersChange(tn.esprit.MOVIQ.Models.AdvancedSearchRequest())
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color.White
                        ),
                        border = ButtonDefaults.outlinedButtonBorder.copy(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.3f),
                                    Color.White.copy(alpha = 0.3f)
                                )
                            )
                        )
                    ) {
                        Text("Reset")
                    }
                    
                    NebulaButton(
                        text = "Apply",
                        onClick = onApply,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun FilterSection(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = Color(0xFF6B4CE5),
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
        content()
    }
}

@Composable
fun CustomFilterChip(
    selected: Boolean,
    label: String,
    icon: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    androidx.compose.material3.FilterChip(
        selected = selected,
        onClick = onClick,
        enabled = true,
        label = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = when (icon) {
                            "bolt" -> Icons.Default.FlashOn
                            "mood" -> Icons.Default.Mood
                            "theater_comedy" -> Icons.Default.TheaterComedy
                            "nightlight" -> Icons.Default.Nightlight
                            "favorite" -> Icons.Default.Favorite
                            "auto_awesome" -> Icons.Default.AutoAwesome
                            "warning" -> Icons.Default.Warning
                            "brush" -> Icons.Default.Brush
                            "movie" -> Icons.Default.Movie
                            "map" -> Icons.Default.Map
                            "help" -> Icons.Default.Help
                            "star" -> Icons.Default.Star
                            "search" -> Icons.Default.Search
                            "flag" -> Icons.Default.Flag
                            "terrain" -> Icons.Default.Terrain
                            "music_note" -> Icons.Default.MusicNote
                            "home" -> Icons.Default.Home
                            "arrow_downward" -> Icons.Default.ArrowDownward
                            "arrow_upward" -> Icons.Default.ArrowUpward
                            else -> Icons.Default.Circle
                        },
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(label, fontSize = 13.sp)
            }
        },
        modifier = modifier,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Color(0xFF6B4CE5),
            containerColor = Color.White.copy(alpha = 0.1f),
            selectedLabelColor = Color.White,
            labelColor = Color.White
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            selectedBorderColor = Color(0xFF6B4CE5),
            borderColor = Color.White.copy(alpha = 0.3f),
            selectedBorderWidth = 2.dp,
            borderWidth = 1.dp
        )
    )
}

@Composable
fun SelectedChip(
    text: String,
    onRemove: () -> Unit
) {
    Surface(
        color = Color(0xFF6B4CE5),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = text,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.width(6.dp))
            IconButton(
                onClick = onRemove,
                modifier = Modifier.size(18.dp)
            ) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Remove",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

