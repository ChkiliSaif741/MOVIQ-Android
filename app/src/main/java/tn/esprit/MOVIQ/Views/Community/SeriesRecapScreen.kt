package tn.esprit.MOVIQ.Views.Community

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import tn.esprit.MOVIQ.ModelViews.Community.SeriesRecapViewModel
import tn.esprit.MOVIQ.Views.Community.Components.YouTubeVideoCard
import tn.esprit.MOVIQ.ui.theme.MoviqColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeriesRecapScreen(
    navController: NavController,
    viewModel: SeriesRecapViewModel = viewModel()
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Series Recaps", color = Color.White) },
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
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent,
                    titleContentColor = Color.White
                ),
                scrollBehavior = scrollBehavior
            )
        },
        containerColor = Color.Transparent
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SearchSection(viewModel = viewModel)

                when {
                    viewModel.isLoading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = MoviqColors.PurpleGradientStart)
                        }
                    }

                    viewModel.errorMessage != null -> {
                        ErrorState(
                            message = viewModel.errorMessage ?: "Something went wrong",
                            onRetry = { viewModel.search() }
                        )
                    }

                    viewModel.videos.isEmpty() -> {
                        EmptyState()
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            contentPadding = PaddingValues(bottom = 140.dp)
                        ) {
                            items(viewModel.videos) { video ->
                                YouTubeVideoCard(video = video)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchSection(viewModel: SeriesRecapViewModel) {
    var seasonExpanded by remember { mutableStateOf(false) }
    var episodeExpanded by remember { mutableStateOf(false) }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Series Search Field with Suggestions
        Box(modifier = Modifier.zIndex(1f)) {
            OutlinedTextField(
                value = viewModel.seriesName,
                onValueChange = { viewModel.updateSeriesName(it) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search series title…", color = Color.White.copy(alpha = 0.6f)) },
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = Color.White.copy(alpha = 0.08f),
                    unfocusedContainerColor = Color.White.copy(alpha = 0.08f),
                    focusedIndicatorColor = MoviqColors.PurpleGradientStart,
                    unfocusedIndicatorColor = Color.White.copy(alpha = 0.4f),
                    cursorColor = MoviqColors.PurpleGradientStart
                ),
                trailingIcon = {
                    if (viewModel.seriesName.isNotEmpty()) {
                        IconButton(onClick = { viewModel.updateSeriesName("") }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Clear",
                                tint = Color.White.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            )

            if (viewModel.seriesSearchResults.isNotEmpty()) {
                androidx.compose.material3.Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 56.dp)
                        .heightIn(max = 250.dp),
                    shape = RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp),
                    color = Color(0xFF2A2A2A),
                    shadowElevation = 8.dp
                ) {
                    LazyColumn {
                        items(viewModel.seriesSearchResults) { series ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.selectSeries(series) }
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (!series.poster.isNullOrBlank()) {
                                    coil.compose.AsyncImage(
                                        model = series.poster,
                                        contentDescription = null,
                                        modifier = Modifier
                                            .width(40.dp)
                                            .height(60.dp)
                                            .clip(RoundedCornerShape(4.dp)),
                                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .width(40.dp)
                                            .height(60.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color.Gray.copy(alpha = 0.3f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("📺", fontSize = 20.sp)
                                    }
                                }
                                
                                Column {
                                    Text(
                                        text = series.name,
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                            if (series != viewModel.seriesSearchResults.last()) {
                                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DropdownField(
                label = "Season",
                options = viewModel.availableSeasons.map { it.toString() },
                selected = viewModel.season.toString(),
                expanded = seasonExpanded,
                onExpandedChange = { seasonExpanded = it },
                onSelected = {
                    viewModel.updateSeason(it.toInt())
                    seasonExpanded = false
                },
                modifier = Modifier.weight(1f),
                enabled = viewModel.availableSeasons.isNotEmpty()
            )

            DropdownField(
                label = "Episode (optional)",
                options = listOf("All episodes") + viewModel.availableEpisodes.map { it.toString() },
                selected = viewModel.episode?.toString() ?: "All episodes",
                expanded = episodeExpanded,
                onExpandedChange = { episodeExpanded = it },
                onSelected = { selection ->
                    if (selection == "All episodes") {
                        viewModel.updateEpisode(null)
                    } else {
                        viewModel.updateEpisode(selection.toInt())
                    }
                    episodeExpanded = false
                },
                modifier = Modifier.weight(1f),
                enabled = viewModel.availableEpisodes.isNotEmpty()
            )
        }

        Button(
            onClick = { viewModel.search() },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MoviqColors.PurpleGradientStart
            ),
            enabled = viewModel.selectedSeries != null
        ) {
            Text("Find Recaps", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DropdownField(
    label: String,
    options: List<String>,
    selected: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            color = Color.White.copy(alpha = if (enabled) 0.8f else 0.4f),
            fontSize = 12.sp
        )
        Spacer(modifier = Modifier.height(4.dp))

        ExposedDropdownMenuBox(
            expanded = expanded && enabled,
            onExpandedChange = { if (enabled) onExpandedChange(it) }
        ) {
            OutlinedTextField(
                value = selected,
                onValueChange = {},
                readOnly = true,
                enabled = enabled,
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth(),
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                },
                colors = TextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    disabledTextColor = Color.White.copy(alpha = 0.5f),
                    focusedContainerColor = Color.White.copy(alpha = 0.08f),
                    unfocusedContainerColor = Color.White.copy(alpha = 0.08f),
                    disabledContainerColor = Color.White.copy(alpha = 0.04f),
                    focusedIndicatorColor = MoviqColors.PurpleGradientStart,
                    unfocusedIndicatorColor = Color.White.copy(alpha = 0.4f),
                    disabledIndicatorColor = Color.White.copy(alpha = 0.2f),
                    cursorColor = MoviqColors.PurpleGradientStart
                )
            )
            ExposedDropdownMenu(
                expanded = expanded && enabled,
                onDismissRequest = { onExpandedChange(false) }
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = { onSelected(option) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ErrorState(
    message: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = message,
            color = Color.White,
            fontSize = 16.sp
        )
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(
                containerColor = MoviqColors.PurpleGradientStart
            )
        ) {
            Text("Retry")
        }
    }
}

@Composable
private fun EmptyState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Search a series to discover curated recap videos.",
            color = Color.White.copy(alpha = 0.8f),
            fontSize = 16.sp
        )
    }
}

