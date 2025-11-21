package tn.esprit.MOVIQ.Views.Community

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.request.ImageRequest
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Models.Community.MediaType
import tn.esprit.MOVIQ.Models.Community.Mood
import tn.esprit.MOVIQ.Models.Community.MovieSearchResult
import tn.esprit.MOVIQ.Models.Community.Post
import tn.esprit.MOVIQ.ModelViews.Community.CreatePostViewModel
import tn.esprit.MOVIQ.ui.theme.MoviqColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostView(
    onDismiss: () -> Unit,
    onCreate: (Post) -> Unit,
    viewModel: CreatePostViewModel = viewModel()
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    
    // Show moderation error as toast
    LaunchedEffect(viewModel.moderationError) {
        viewModel.moderationError?.let { error ->
            android.widget.Toast.makeText(context, error, android.widget.Toast.LENGTH_LONG).show()
            viewModel.moderationError = null
        }
    }

    val mediaPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let {
            scope.launch {
                viewModel.handleMediaSelection(context, it)
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MoviqColors.BackgroundStart,
        sheetGesturesEnabled = false,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxHeight(0.95f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            MoviqColors.BackgroundStart,
                            MoviqColors.BackgroundEnd
                        )
                    )
                )
        ) {
            TopBar(
                onDismiss = onDismiss,
                onPost = {
                    scope.launch {
                        val post = viewModel.createPost()
                        post?.let { onCreate(it) }
                    }
                },
                isValid = viewModel.isValid,
                isCreating = viewModel.isCreating
            )

            Divider(
                modifier = Modifier.fillMaxWidth(),
                thickness = 1.dp,
                color = Color.White.copy(alpha = 0.1f)
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
                contentPadding = PaddingValues(vertical = 20.dp)
            ) {
                item {
                    MovieSearchSection(
                        searchQuery = viewModel.movieSearchQuery,
                        onSearchQueryChange = { viewModel.onMovieSearchQueryChange(it) },
                        searchResults = viewModel.movieSearchResults,
                        selectedMovie = viewModel.selectedMovie,
                        onMovieSelect = { viewModel.selectMovie(it) },
                        onClearSelection = { viewModel.clearMovieSelection() },
                        showDropdown = viewModel.showMovieDropdown,
                        isSearching = viewModel.isSearchingMovies
                    )
                }

                item {
                    EmotionSection(
                        selectedEmotion = viewModel.selectedEmotion,
                        onEmotionSelect = { viewModel.selectEmotion(it) }
                    )
                }

                item {
                    ContentSection(
                        text = viewModel.text,
                        onTextChange = { viewModel.onTextChange(it) }
                    )
                }

                item {
                    AITagsSection(
                        suggestedTags = viewModel.aiSuggestedTags,
                        selectedTags = viewModel.selectedTags.value,
                        onToggleTag = { viewModel.toggleTag(it) },
                        isGenerating = viewModel.isGeneratingTags
                    )
                }

                item {
                    MediaGifSection(
                        selectedMedia = viewModel.selectedMedia,
                        gifSuggestions = viewModel.gifSuggestions,
                        isLoadingGifs = viewModel.isLoadingGifs,
                        onUploadClick = {
                            mediaPickerLauncher.launch(
                                PickVisualMediaRequest(
                                    ActivityResultContracts.PickVisualMedia.ImageAndVideo
                                )
                            )
                        },
                        onGifSelect = { viewModel.selectGif(it) },
                        onRemoveMedia = { viewModel.removeMedia() }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}

@Composable
private fun TopBar(
    onDismiss: () -> Unit,
    onPost: () -> Unit,
    isValid: Boolean,
    isCreating: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onDismiss) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close",
                tint = Color.White
            )
        }

        Text(
            text = "Create Post",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        TextButton(
            onClick = onPost,
            enabled = isValid && !isCreating
        ) {
            if (isCreating) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = "Post",
                    color = if (isValid) {
                        MoviqColors.PurpleGradientStart
                    } else {
                        Color.White.copy(alpha = 0.4f)
                    },
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun MovieSearchSection(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    searchResults: List<MovieSearchResult>,
    selectedMovie: MovieSearchResult?,
    onMovieSelect: (MovieSearchResult) -> Unit,
    onClearSelection: () -> Unit,
    showDropdown: Boolean,
    isSearching: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Tag a Movie (Optional)",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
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
                        text = "Search for a movie...",
                        color = Color.White.copy(alpha = 0.4f)
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Movie,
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
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear",
                                    tint = Color.White.copy(alpha = 0.6f)
                                )
                            }
                        }
                    }
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MoviqColors.CardBackground.copy(alpha = 0.3f),
                    unfocusedContainerColor = MoviqColors.CardBackground.copy(alpha = 0.2f),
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
                        .padding(top = 60.dp)
                        .heightIn(max = 300.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MoviqColors.CardBackground.copy(alpha = 0.95f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    LazyColumn {
                        items(searchResults) { movie ->
                            MovieResultItem(
                                movie = movie,
                                onSelect = { onMovieSelect(movie) }
                            )
                        }
                    }
                }
            }
        }

        if (selectedMovie != null) {
            SelectedMovieCard(movie = selectedMovie)
        }
    }
}

@Composable
private fun MovieResultItem(
    movie: MovieSearchResult,
    onSelect: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        movie.poster?.let { posterUrl ->
            AsyncImage(
                model = posterUrl,
                contentDescription = movie.title,
                modifier = Modifier
                    .size(width = 40.dp, height = 60.dp)
                    .clip(RoundedCornerShape(6.dp)),
                contentScale = ContentScale.Crop
            )
        } ?: Box(
            modifier = Modifier
                .size(width = 40.dp, height = 60.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.Gray),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Movie,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.5f)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = movie.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White
            )

            movie.releaseDate?.let { date ->
                Text(
                    text = date.take(4),
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.6f)
                )
            }

            movie.rating?.let { rating ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = Color(0xFFFFD700)
                    )
                    Text(
                        text = String.format("%.1f", rating),
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectedMovieCard(movie: MovieSearchResult) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MoviqColors.CardBackground.copy(alpha = 0.4f))
            .border(
                width = 2.dp,
                color = MoviqColors.PurpleGradientStart.copy(alpha = 0.5f),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        movie.poster?.let { posterUrl ->
            AsyncImage(
                model = posterUrl,
                contentDescription = movie.title,
                modifier = Modifier
                    .size(width = 50.dp, height = 75.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = movie.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            movie.releaseDate?.let { date ->
                Text(
                    text = "Release: ${date.take(4)}",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.6f)
                )
            }
        }

        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = "Selected",
            tint = MoviqColors.PurpleGradientStart,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun EmotionSection(
    selectedEmotion: Mood?,
    onEmotionSelect: (Mood) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "How are you feeling?",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(Mood.values()) { mood ->
                EmotionChip(
                    mood = mood,
                    isSelected = selectedEmotion == mood,
                    onSelect = { onEmotionSelect(mood) }
                )
            }
        }
    }
}

@Composable
private fun EmotionChip(
    mood: Mood,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isSelected) {
                    mood.color.copy(alpha = 0.3f)
                } else {
                    MoviqColors.CardBackground.copy(alpha = 0.2f)
                }
            )
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) mood.color else Color.White.copy(alpha = 0.1f),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onSelect)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(text = mood.emoji, fontSize = 28.sp)
        Text(
            text = mood.value.capitalize(),
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = Color.White
        )
    }
}

@Composable
private fun ContentSection(
    text: String,
    onTextChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "What's on your mind?",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )

        TextField(
            value = text,
            onValueChange = onTextChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 150.dp)
                .clip(RoundedCornerShape(16.dp)),
            placeholder = {
                Text(
                    text = "Share your thoughts...",
                    color = Color.White.copy(alpha = 0.4f)
                )
            },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MoviqColors.CardBackground.copy(alpha = 0.3f),
                unfocusedContainerColor = MoviqColors.CardBackground.copy(alpha = 0.2f),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = MoviqColors.PurpleGradientStart,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            maxLines = 10
        )
    }
}

@Composable
private fun AITagsSection(
    suggestedTags: List<String>,
    selectedTags: Set<String>,
    onToggleTag: (String) -> Unit,
    isGenerating: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = MoviqColors.PurpleGradientStart,
                modifier = Modifier.size(18.dp)
            )

            Text(
                text = "AI Suggested Tags",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )

            if (isGenerating) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    color = MoviqColors.PurpleGradientStart,
                    strokeWidth = 2.dp
                )
            }
        }

        if (suggestedTags.isEmpty() && !isGenerating) {
            Text(
                text = "Start typing to get AI tag suggestions...",
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.5f),
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
            )
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(items = suggestedTags, key = { it }) { tag ->
                    SelectableTagChip(
                        tag = tag,
                        isSelected = selectedTags.contains(tag),
                        onToggle = { onToggleTag(tag) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectableTagChip(
    tag: String,
    isSelected: Boolean,
    onToggle: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (isSelected) {
                    Brush.horizontalGradient(
                        colors = listOf(
                            MoviqColors.PurpleGradientStart,
                            MoviqColors.PurpleGradientEnd
                        )
                    )
                } else {
                    Brush.horizontalGradient(
                        colors = listOf(
                            MoviqColors.CardBackground.copy(alpha = 0.3f),
                            MoviqColors.CardBackground.copy(alpha = 0.2f)
                        )
                    )
                }
            )
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) {
                    Color.White.copy(alpha = 0.3f)
                } else {
                    Color.White.copy(alpha = 0.1f)
                },
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onToggle)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = Color.White
                )
            }

            Text(
                text = tag,
                fontSize = 14.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = Color.White
            )
        }
    }
}

@Composable
private fun MediaGifSection(
    selectedMedia: CreatePostViewModel.MediaItem?,
    gifSuggestions: List<String>,
    isLoadingGifs: Boolean,
    onUploadClick: () -> Unit,
    onGifSelect: (String) -> Unit,
    onRemoveMedia: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Add Media or GIF",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                if (selectedMedia == null) {
                    UploadMediaCard(onClick = onUploadClick)
                } else {
                    SelectedMediaCard(
                        mediaItem = selectedMedia,
                        onRemove = onRemoveMedia
                    )
                }
            }

            if (isLoadingGifs) {
                item {
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MoviqColors.CardBackground.copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = MoviqColors.PurpleGradientStart,
                            strokeWidth = 2.dp
                        )
                    }
                }
            } else {
                items(gifSuggestions) { gifUrl ->
                    GifSuggestionCard(
                        gifUrl = gifUrl,
                        isSelected = selectedMedia?.isGif == true && selectedMedia.data == gifUrl,
                        onSelect = { onGifSelect(gifUrl) }
                    )
                }
            }
        }
    }
}

@Composable
private fun UploadMediaCard(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(120.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MoviqColors.CardBackground.copy(alpha = 0.2f))
            .border(
                width = 2.dp,
                color = Color.White.copy(alpha = 0.1f),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Upload,
                contentDescription = "Upload",
                modifier = Modifier.size(32.dp),
                tint = Color.White.copy(alpha = 0.6f)
            )

            Text(
                text = "Upload",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
private fun SelectedMediaCard(
    mediaItem: CreatePostViewModel.MediaItem,
    onRemove: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(120.dp)
            .clip(RoundedCornerShape(12.dp))
    ) {
        when {
            mediaItem.isGif -> {
                AsyncImage(
                    model = mediaItem.data as String,
                    contentDescription = "Selected GIF",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            mediaItem.type == MediaType.IMAGE || mediaItem.type == MediaType.GIF -> {
                AsyncImage(
                    model = mediaItem.data as ByteArray,
                    contentDescription = "Selected media",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            mediaItem.type == MediaType.VIDEO -> {
                mediaItem.thumbnail?.let { thumbnail ->
                    AsyncImage(
                        model = thumbnail,
                        contentDescription = "Video thumbnail",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }

                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Video",
                    modifier = Modifier
                        .size(40.dp)
                        .align(Alignment.Center),
                    tint = Color.White.copy(alpha = 0.8f)
                )
            }
        }

        IconButton(
            onClick = onRemove,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(4.dp)
                .size(24.dp)
                .background(
                    color = Color.Black.copy(alpha = 0.6f),
                    shape = CircleShape
                )
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Remove",
                tint = Color.White,
                modifier = Modifier.size(14.dp)
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(6.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(MoviqColors.PurpleGradientStart.copy(alpha = 0.8f))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                text = "Selected",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

@Composable
private fun GifSuggestionCard(
    gifUrl: String,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val context = LocalContext.current
    Box(
        modifier = Modifier
            .size(120.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(
                width = if (isSelected) 3.dp else 1.dp,
                color = if (isSelected) {
                    MoviqColors.PurpleGradientStart
                } else {
                    Color.White.copy(alpha = 0.1f)
                },
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onSelect)
    ) {
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(gifUrl)
                .decoderFactory(
                    if (android.os.Build.VERSION.SDK_INT >= 28) {
                        ImageDecoderDecoder.Factory()
                    } else {
                        GifDecoder.Factory()
                    }
                )
                .build(),
            contentDescription = "GIF suggestion",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        if (isSelected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(24.dp)
                    .background(
                        color = MoviqColors.PurpleGradientStart,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Selected",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

private fun String.capitalize(): String {
    return this.lowercase().replaceFirstChar { it.uppercase() }
}