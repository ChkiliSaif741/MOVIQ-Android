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
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import tn.esprit.MOVIQ.ModelViews.Community.CommunityArticleDetailViewModel
import tn.esprit.MOVIQ.ModelViews.Community.CommunityNewsViewModel
import tn.esprit.MOVIQ.ModelViews.Community.NewsTab
import tn.esprit.MOVIQ.ModelViews.Community.VideoReviewsViewModel
import tn.esprit.MOVIQ.services.CommunityArticle
import tn.esprit.MOVIQ.ui.theme.MoviqColors
import java.net.URLEncoder
import tn.esprit.MOVIQ.Views.Community.Components.YouTubeVideoCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityNewsScreen(
    navController: NavController,
    viewModel: CommunityNewsViewModel = viewModel(),
    videoReviewsViewModel: VideoReviewsViewModel = viewModel()
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Community Hub", color = Color.White)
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
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .padding(paddingValues)
        ) {
            NewsTabs(
                selectedTab = viewModel.selectedTab,
                onTabSelected = { viewModel.selectTab(it) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            when (viewModel.selectedTab) {
                NewsTab.NEWS -> NewsList(
                    articles = viewModel.articles,
                    isLoading = viewModel.isLoading,
                    errorMessage = viewModel.errorMessage,
                    onRetry = { viewModel.fetchArticles() },
                    onReadMore = { article ->
                        val encodedLink = URLEncoder.encode(article.link, "UTF-8")
                        navController.navigate("CommunityNewsDetail/$encodedLink")
                    }
                )

                NewsTab.VIDEO_REVIEWS -> VideoReviewsContent(viewModel = videoReviewsViewModel)
            }
        }
    }
}

@Composable
private fun NewsTabs(
    selectedTab: NewsTab,
    onTabSelected: (NewsTab) -> Unit
) {
    val tabs = listOf(NewsTab.NEWS, NewsTab.VIDEO_REVIEWS)
    val selectedIndex = tabs.indexOf(selectedTab)

    TabRow(
        selectedTabIndex = selectedIndex,
        containerColor = Color.Transparent,
        contentColor = Color.White,
        indicator = { tabPositions ->
            if (selectedIndex >= 0) {
                TabRowDefaults.Indicator(
                    modifier = Modifier
                        .tabIndicatorOffset(tabPositions[selectedIndex])
                        .height(3.dp),
                    color = MoviqColors.PurpleGradientStart
                )
            }
        }
    ) {
        tabs.forEachIndexed { index, tab ->
            Tab(
                selected = index == selectedIndex,
                onClick = { onTabSelected(tab) },
                text = {
                    Text(
                        text = if (tab == NewsTab.NEWS) "News" else "Movie Reviews",
                        fontWeight = if (index == selectedIndex) FontWeight.Bold else FontWeight.Normal
                    )
                }
            )
        }
    }
}

@Composable
private fun NewsList(
    articles: List<CommunityArticle>,
    isLoading: Boolean,
    errorMessage: String?,
    onRetry: () -> Unit,
    onReadMore: (CommunityArticle) -> Unit
) {
    if (isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = MoviqColors.PurpleGradientStart)
        }
        return
    }

    if (errorMessage != null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = errorMessage,
                    color = Color.White,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = onRetry) {
                    Text("Retry")
                }
            }
        }
        return
    }

    if (articles.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No articles available",
                color = Color.White.copy(alpha = 0.7f)
            )
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        items(articles) { article ->
            ArticleCard(article = article, onReadMore = { onReadMore(article) })
        }
    }
}

@Composable
private fun ArticleCard(
    article: CommunityArticle,
    onReadMore: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MoviqColors.BackgroundPrimary.copy(alpha = 0.9f),
                        MoviqColors.BackgroundSecondary.copy(alpha = 0.9f)
                    )
                )
            )
            .padding(16.dp)
    ) {
        if (article.image != null) {
            AsyncImage(
                model = article.image,
                contentDescription = article.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(18.dp)),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Movie,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.5f),
                    modifier = Modifier.size(48.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = extractSource(article.link),
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = article.title,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 20.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Button(
                onClick = onReadMore,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MoviqColors.PurpleGradientStart
                )
            ) {
                Text("Read More")
            }
        }
    }
}

private fun extractSource(link: String): String {
    return try {
        val uri = android.net.Uri.parse(link)
        uri.host ?: ""
    } catch (e: Exception) {
        ""
    }
}

@Composable
private fun VideoReviewsContent(
    viewModel: VideoReviewsViewModel
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(modifier = Modifier.zIndex(1f)) {
            OutlinedTextField(
                value = viewModel.movieName,
                onValueChange = { viewModel.updateMovieName(it) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search movie title…") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MoviqColors.PurpleGradientStart,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.4f),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = MoviqColors.PurpleGradientStart,
                    focusedContainerColor = Color.White.copy(alpha = 0.08f),
                    unfocusedContainerColor = Color.White.copy(alpha = 0.08f)
                ),
                trailingIcon = {
                    if (viewModel.movieName.isNotEmpty()) {
                        IconButton(onClick = { viewModel.updateMovieName("") }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Clear",
                                tint = Color.White.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            )

            if (viewModel.movieSearchResults.isNotEmpty()) {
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
                        items(viewModel.movieSearchResults) { movie ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.selectMovie(movie) }
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (!movie.poster.isNullOrBlank()) {
                                    AsyncImage(
                                        model = movie.poster,
                                        contentDescription = null,
                                        modifier = Modifier
                                            .width(40.dp)
                                            .height(60.dp)
                                            .clip(RoundedCornerShape(4.dp)),
                                        contentScale = ContentScale.Crop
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
                                        Text("🎬", fontSize = 20.sp)
                                    }
                                }
                                
                                Column {
                                    Text(
                                        text = movie.name,
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                            if (movie != viewModel.movieSearchResults.last()) {
                                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = { viewModel.search() },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MoviqColors.PurpleGradientStart
            )
        ) {
            Text("Search Reviews", fontWeight = FontWeight.Bold)
        }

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
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = viewModel.errorMessage ?: "Unable to load reviews",
                        color = Color.White,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Button(
                        onClick = { viewModel.search() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MoviqColors.PurpleGradientStart
                        )
                    ) {
                        Text("Retry")
                    }
                }
            }

            viewModel.videos.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Search for a movie to discover community favorite reviews.",
                        color = Color.White.copy(alpha = 0.75f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 120.dp)
                ) {
                    items(viewModel.videos) { video ->
                        YouTubeVideoCard(video = video)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityArticleDetailScreen(
    navController: NavController,
    articleLink: String,
    viewModel: CommunityArticleDetailViewModel = viewModel()
) {
    LaunchedEffect(articleLink) {
        viewModel.load(articleLink)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Article", color = Color.White)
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (viewModel.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MoviqColors.PurpleGradientStart)
                }
            } else if (viewModel.errorMessage != null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = viewModel.errorMessage ?: "Error",
                        color = Color.White
                    )
                }
            } else {
                viewModel.detail?.let { detail ->
                    ArticleDetailContent(detail = detail)
                }
            }
        }
    }
}

@Composable
private fun ArticleDetailContent(detail: tn.esprit.MOVIQ.services.CommunityArticleDetail) {
    val paragraphs = remember(detail.content) {
        detail.content.split("\n\n").filter { it.isNotBlank() }
    }
    
    // Use first content image as header if available
    val headerImage = detail.contentImages.firstOrNull()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Header Image
        if (headerImage != null) {
            item {
                AsyncImage(
                    model = headerImage,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp),
                    contentScale = ContentScale.Crop
                )
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = if (headerImage != null) 20.dp else 20.dp)
            ) {
                Text(
                    text = detail.title,
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 34.sp
                )

                if (!detail.subheadline.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = detail.subheadline,
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 18.sp,
                        lineHeight = 24.sp
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))

                // Author Row
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!detail.authorAvatar.isNullOrBlank()) {
                        AsyncImage(
                            model = detail.authorAvatar,
                            contentDescription = detail.author,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(androidx.compose.foundation.shape.CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(androidx.compose.foundation.shape.CircleShape)
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.7f)
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    Column {
                        if (!detail.author.isNullOrBlank()) {
                            Text(
                                text = detail.author,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        val date = detail.publishDateFormatted ?: detail.publishDate
                        if (!date.isNullOrBlank()) {
                            Text(
                                text = date,
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 12.sp
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        // Content - just paragraphs, no interspersed images
        items(paragraphs) { paragraph ->
            Text(
                text = paragraph.trim(),
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 17.sp,
                lineHeight = 26.sp,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
            )
        }
    }
}
