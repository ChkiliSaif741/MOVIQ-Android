package tn.esprit.MOVIQ.Views.Community

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import tn.esprit.MOVIQ.ModelViews.Community.AiCreateCharacterViewModel
import tn.esprit.MOVIQ.Models.Community.MovieSearchResult
import tn.esprit.MOVIQ.ui.theme.MoviqColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiCreateCharacterScreen(
    navController: NavController,
    viewModel: AiCreateCharacterViewModel = viewModel()
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Create AI Character", color = Color.White)
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        containerColor = Color.Transparent
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                text = "Choose a movie or series and name your AI character.",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 14.sp
            )

            MovieSearchField(
                searchQuery = viewModel.movieSearchQuery,
                onSearchQueryChange = { viewModel.onMovieSearchQueryChange(it) },
                searchResults = viewModel.movieSearchResults,
                selectedMovie = viewModel.selectedMovie,
                onMovieSelect = { viewModel.selectMovie(it) },
                onClearSelection = { viewModel.clearMovieSelection() },
                showDropdown = viewModel.showMovieDropdown,
                isSearching = viewModel.isSearchingMovies
            )

            OutlinedTextField(
                value = viewModel.characterName,
                onValueChange = { viewModel.onCharacterNameChange(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp)),
                label = {
                    Text("Character name", color = Color.White.copy(alpha = 0.8f))
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MoviqColors.CardBackground.copy(alpha = 0.4f),
                    unfocusedContainerColor = MoviqColors.CardBackground.copy(alpha = 0.3f),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = MoviqColors.PurpleGradientStart,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                singleLine = true
            )

            if (viewModel.errorMessage != null) {
                Text(
                    text = viewModel.errorMessage ?: "",
                    color = Color(0xFFFF6B6B),
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    viewModel.createCharacter { character ->
                        navController.navigate("AiCharacterChat/${character.id}") {
                            popUpTo("AiCharacterHub") { inclusive = false }
                        }
                    }
                },
                enabled = viewModel.canCreate,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MoviqColors.PurpleGradientStart,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                if (viewModel.isCreating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Create & Start Chatting",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun MovieSearchField(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    searchResults: List<MovieSearchResult>,
    selectedMovie: MovieSearchResult?,
    onMovieSelect: (MovieSearchResult) -> Unit,
    onClearSelection: () -> Unit,
    showDropdown: Boolean,
    isSearching: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Source movie or series",
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )

        Box {
            TextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp)),
                placeholder = {
                    Text(
                        text = "Search TMDb…",
                        color = Color.White.copy(alpha = 0.4f)
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Movie,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.6f)
                    )
                },
                trailingIcon = {
                    when {
                        isSearching -> {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MoviqColors.PurpleGradientStart,
                                strokeWidth = 2.dp
                            )
                        }

                        selectedMovie != null -> {
                            IconButton(onClick = onClearSelection) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Clear",
                                    tint = Color.White.copy(alpha = 0.6f)
                                )
                            }
                        }
                    }
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MoviqColors.CardBackground.copy(alpha = 0.4f),
                    unfocusedContainerColor = MoviqColors.CardBackground.copy(alpha = 0.3f),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = MoviqColors.PurpleGradientStart,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                singleLine = true
            )

            if (showDropdown && searchResults.isNotEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 56.dp)
                        .heightIn(max = 260.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MoviqColors.CardBackground.copy(alpha = 0.95f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    LazyColumn {
                        items(searchResults) { movie ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onMovieSelect(movie) }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = movie.title,
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                movie.releaseDate?.let { date ->
                                    Text(
                                        text = date.take(4),
                                        color = Color.White.copy(alpha = 0.6f),
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        selectedMovie?.let { movie ->
            Text(
                text = "Selected: ${'$'}{movie.title}",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 13.sp
            )
        }
    }
}
