package tn.esprit.MOVIQ.Views.Community

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Models.Community.Mood
import tn.esprit.MOVIQ.ModelViews.Community.CommunityFeedViewModel
import tn.esprit.MOVIQ.Views.Community.Components.PostCard
import tn.esprit.MOVIQ.ui.theme.MoviqColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityFeedView(
    navController: NavController,
    viewModel: CommunityFeedViewModel = viewModel()
) {
    var showCreatePost by remember { mutableStateOf(false) }
    val listState = rememberLazyListState() // Add LazyListState
    val coroutineScope = rememberCoroutineScope() // Add CoroutineScope

    LaunchedEffect(Unit) {
        viewModel.fetchPosts()
    }

    // Scroll to top when filter changes
    LaunchedEffect(viewModel.shouldScrollToTop) {
        if (viewModel.shouldScrollToTop) {
            coroutineScope.launch {
                listState.animateScrollToItem(0)
                viewModel.resetScrollToTop()
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar with back button
            TopBar(
                onBackClick = { navController.popBackStack() },
                searchQuery = viewModel.searchQuery,
                onSearchChange = { viewModel.searchQuery = it },
                onSearchClear = { viewModel.searchQuery = "" }
            )

            // Filter Tabs
            FilterTabs(
                currentFilter = viewModel.currentFilter,
                onFilterChange = { viewModel.onFilterChanged(it) }
            )

            // Mood Filter
            if (viewModel.currentFilter == CommunityFeedViewModel.FilterType.MOOD) {
                MoodFilterRow(
                    selectedMood = viewModel.selectedMood,
                    onMoodSelected = { viewModel.onMoodChanged(it) }
                )
            }

            // Posts List
            val filteredPosts = viewModel.filteredPosts()

            if (viewModel.isLoading && viewModel.posts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MoviqColors.PurpleGradientStart)
                }
            } else if (filteredPosts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (viewModel.searchQuery.isNotEmpty()) {
                            "No posts match your search"
                        } else {
                            "No posts yet"
                        },
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 16.sp
                    )
                }
            } else {
                LazyColumn(
                    state = listState, // Add state parameter
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    itemsIndexed(
                        items = filteredPosts,
                        key = { _, post -> post.id }
                    ) { index, post ->
                        PostCard(
                            post = post,
                            onLikeToggle = { viewModel.toggleLike(post) },
                            onShareToggle = { /* Handled internally by PostCard */ },
                            onPostClick = { navController.navigate("post/${post.id}") }
                        )

                        // Trigger load more when reaching the last few items
                        if (index >= filteredPosts.size - 2 && !viewModel.isLoadingMore) {
                            LaunchedEffect(Unit) {
                                viewModel.loadMoreIfNeeded()
                            }
                        }
                    }

                    if (viewModel.isLoadingMore) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(32.dp),
                                    color = MoviqColors.PurpleGradientStart
                                )
                            }
                        }
                    }
                }
            }
        }

        // Floating Action Button
        FloatingActionButton(
            onClick = { showCreatePost = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
                .size(64.dp),
            containerColor = Color.Transparent
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                MoviqColors.PurpleGradientStart,
                                MoviqColors.PurpleGradientEnd
                            )
                        ),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Create Post",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }

    // Create Post Dialog
    if (showCreatePost) {
        CreatePostView(
            onDismiss = { showCreatePost = false },
            onCreate = { newPost ->
                viewModel.posts.add(0, newPost)
                showCreatePost = false
            }
        )
    }
}

@Composable
private fun TopBar(
    onBackClick: () -> Unit,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onSearchClear: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
            Text(
                text = "Feed",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Search Bar
        TextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp)),
            placeholder = {
                Text(
                    text = "Search posts...",
                    color = Color.White.copy(alpha = 0.4f)
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = Color.White.copy(alpha = 0.5f)
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = onSearchClear) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear",
                            tint = Color.White.copy(alpha = 0.5f)
                        )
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
    }
}

@Composable
private fun FilterTabs(
    currentFilter: CommunityFeedViewModel.FilterType,
    onFilterChange: (CommunityFeedViewModel.FilterType) -> Unit
) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(CommunityFeedViewModel.FilterType.values()) { filter ->
            FilterChip(
                isSelected = currentFilter == filter,
                label = filter.displayName,
                onClick = { onFilterChange(filter) }
            )
        }
    }
}

@Composable
private fun FilterChip(
    isSelected: Boolean,
    label: String,
    onClick: () -> Unit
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
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = Color.White
        )
    }
}

@Composable
private fun MoodFilterRow(
    selectedMood: Mood?,
    onMoodSelected: (Mood?) -> Unit
) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // All moods option
        item {
            MoodChip(
                emoji = "🌟",
                label = "All",
                color = MoviqColors.PurpleGradientStart,
                isSelected = selectedMood == null,
                onClick = { onMoodSelected(null) }
            )
        }

        items(Mood.values()) { mood ->
            MoodChip(
                emoji = mood.emoji,
                label = mood.value.capitalize(),
                color = mood.color,
                isSelected = selectedMood == mood,
                onClick = { onMoodSelected(mood) }
            )
        }
    }
}

@Composable
private fun MoodChip(
    emoji: String,
    label: String,
    color: Color,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(
                if (isSelected) {
                    color.copy(alpha = 0.3f)
                } else {
                    MoviqColors.CardBackground.copy(alpha = 0.2f)
                }
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = emoji, fontSize = 18.sp)
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = Color.White
            )
        }
    }
}

private fun String.capitalize(): String {
    return this.lowercase().replaceFirstChar { it.uppercase() }
}