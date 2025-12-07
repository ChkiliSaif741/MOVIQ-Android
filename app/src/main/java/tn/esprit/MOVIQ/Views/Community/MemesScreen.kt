package tn.esprit.MOVIQ.Views.Community

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.request.SuccessResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tn.esprit.MOVIQ.ModelViews.MemeGenerateState
import tn.esprit.MOVIQ.ModelViews.MemeListState
import tn.esprit.MOVIQ.ModelViews.MemeViewModel
import tn.esprit.MOVIQ.Models.Meme
import tn.esprit.MOVIQ.Models.MemeTemplate
import tn.esprit.MOVIQ.Models.TmdbContent
import tn.esprit.MOVIQ.ui.theme.MoviqColors
import java.io.File
import java.io.FileOutputStream

// Colors
object MemeColors {
    val DarkBackground = Color(0xFF0A0A0F)
    val DarkSurface = Color(0xFF12121A)
    val AccentPurple = Color(0xFF8B5CF6)
    val AccentPink = Color(0xFFEC4899)
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFB0B0B0)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemesScreen(
    navController: NavController,
    viewModel: MemeViewModel = viewModel()
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showCreateSheet by remember { mutableStateOf(false) }
    var showContentPicker by remember { mutableStateOf(false) }
    var showTemplateSheet by remember { mutableStateOf(false) }
    var showMemeEditor by remember { mutableStateOf(false) }
    var selectedTemplateForEditor by remember { mutableStateOf<MemeTemplate?>(null) }
    var createMode by remember { mutableStateOf<String?>(null) }
    var expandedMeme by remember { mutableStateOf<Meme?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val communityState by viewModel.communityState.collectAsState()
    val myMemesState by viewModel.myMemesState.collectAsState()
    val generateState by viewModel.generateState.collectAsState()
    val templates by viewModel.templates.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val isSearching by viewModel.isSearching.collectAsState()
    val selectedContent by viewModel.selectedContent.collectAsState()

    LaunchedEffect(selectedTab) {
        if (selectedTab == 1) {
            viewModel.loadMyMemes()
        }
    }

    LaunchedEffect(generateState) {
        if (generateState is MemeGenerateState.Success) {
            val meme = (generateState as MemeGenerateState.Success).meme
            
            // Only show fullscreen for AI memes
            if (meme.creationMethod == "ai") {
                expandedMeme = meme
            }
            
            // Prepend new meme to myMemes list
            viewModel.prependNewMeme(meme)
            viewModel.resetGenerateState()
        }
    }

    // Force refresh when screen resumes (fixes manual creation reload)
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                 viewModel.loadMyMemes(refresh = true)
                 viewModel.loadCommunityMemes(refresh = true)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }


    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar
            TopAppBar(
                title = {
                    Text("Memes", color = MemeColors.TextPrimary, fontWeight = FontWeight.Bold)
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = MemeColors.TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )

            // Tabs
            TabRow(
                selectedTabIndex = selectedTab,
                modifier = Modifier.padding(horizontal = 16.dp),
                containerColor = Color.Transparent,
                contentColor = MemeColors.AccentPurple,
                indicator = { tabPositions ->
                    Box(
                        Modifier
                            .tabIndicatorOffset(tabPositions[selectedTab])
                            .height(3.dp)
                            .padding(horizontal = 24.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(MemeColors.AccentPurple, MemeColors.AccentPink)
                                ),
                                RoundedCornerShape(1.5.dp)
                            )
                    )
                }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Community", color = if (selectedTab == 0) MemeColors.AccentPurple else MemeColors.TextSecondary) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("My Memes", color = if (selectedTab == 1) MemeColors.AccentPurple else MemeColors.TextSecondary) }
                )
            }

            // Content
            Box(modifier = Modifier.weight(1f)) {
                when (selectedTab) {
                    0 -> MemeGrid(
                        state = communityState,
                        keyPrefix = "community",
                        onLoadMore = { viewModel.loadCommunityMemes() },
                        onRefresh = { viewModel.loadCommunityMemes(refresh = true) },
                        onLike = viewModel::likeMeme,
                        onShare = viewModel::shareMeme,
                        onMemeClick = { expandedMeme = it }
                    )
                    1 -> MemeGrid(
                        state = myMemesState,
                        keyPrefix = "my",
                        onLoadMore = { viewModel.loadMyMemes() },
                        onRefresh = { viewModel.loadMyMemes(refresh = true) },
                        onLike = viewModel::likeMeme,
                        onShare = viewModel::shareMeme,
                        onMemeClick = { expandedMeme = it }
                    )
                }
            }
        }

        // FAB on BOTH tabs
        FloatingActionButton(
            onClick = { showCreateSheet = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp),
            containerColor = MemeColors.AccentPurple
        ) {
            Icon(Icons.Default.Add, "Create Meme", tint = Color.White)
        }

        // Fullscreen Meme Viewer
        expandedMeme?.let { meme ->
            FullscreenMemeViewer(
                meme = meme,
                onDismiss = { expandedMeme = null },
                onLike = { viewModel.likeMeme(meme._id) },
                onShare = { viewModel.shareMeme(meme._id) }
            )
        }

        // Create Bottom Sheet
        if (showCreateSheet) {
            ModalBottomSheet(
                onDismissRequest = { showCreateSheet = false },
                containerColor = MemeColors.DarkSurface
            ) {
                CreateMemeOptions(
                    onAiGenerate = {
                        createMode = "ai"
                        showCreateSheet = false
                        showContentPicker = true
                    },
                    onManualCreate = {
                        // Skip content picker for manual mode - go directly to template
                        createMode = "manual"
                        showCreateSheet = false
                        showTemplateSheet = true
                    }
                )
            }
        }

        // Content Picker Sheet
        if (showContentPicker) {
            ModalBottomSheet(
                onDismissRequest = {
                    showContentPicker = false
                    viewModel.clearSelectedContent()
                    searchQuery = ""
                },
                containerColor = MemeColors.DarkSurface
            ) {
                ContentPicker(
                    searchQuery = searchQuery,
                    onSearchQueryChange = {
                        searchQuery = it
                        viewModel.searchTmdbContent(it)
                    },
                    searchResults = searchResults,
                    isSearching = isSearching,
                    onSelectContent = { content ->
                        viewModel.selectContent(content)
                        showContentPicker = false
                        showTemplateSheet = true
                    }
                )
            }
        }

        // Template Picker Sheet
        if (showTemplateSheet) {
            ModalBottomSheet(
                onDismissRequest = {
                    showTemplateSheet = false
                    viewModel.clearSelectedContent()
                },
                containerColor = MemeColors.DarkSurface
            ) {
                TemplatePicker(
                    templates = templates,
                    onSelect = { template ->
                        showTemplateSheet = false
                        if (createMode == "ai") {
                            selectedContent?.let { content ->
                                viewModel.generateAiMeme(
                                    tmdbId = content.id,
                                    tmdbType = content.media_type,
                                    templateId = template.id,
                                    tone = "funny"
                                )
                            }
                        } else {
                            // Manual mode - go directly to editor without content
                            val encodedUrl = java.net.URLEncoder.encode(template.url, "UTF-8")
                            navController.navigate("manual_meme_editor/$encodedUrl/${template.name}/${template.id}")
                        }
                    }
                )
            }
        }

        // Logic for loading overlay
        if (generateState is MemeGenerateState.Loading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = MemeColors.AccentPurple)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Creating your meme...", color = MemeColors.TextPrimary)
                }
            }
        }
    }
}

@Composable
private fun FullscreenMemeViewer(
    meme: Meme,
    onDismiss: () -> Unit,
    onLike: () -> Unit,
    onShare: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.95f))
                .clickable(onClick = onDismiss)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center
            ) {
                // Close button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, "Close", tint = Color.White)
                    }
                }

                // Meme Image
                AsyncImage(
                    model = meme.fullMemeUrl,
                    contentDescription = meme.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(16.dp)
                        .clickable(enabled = false) {},
                    contentScale = ContentScale.Fit
                )

                // Actions
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalArrangement = Arrangement.Center // Centered since only one item
                ) {
                    // Share Image
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(onClick = {
                            scope.launch {
                                shareImageFromUrl(context, meme.fullMemeUrl)
                                onShare()
                            }
                        }) {
                            Icon(Icons.Default.Share, "Share", tint = Color.White, modifier = Modifier.size(32.dp))
                        }
                        Text("Share", color = Color.White, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun MemeEditorDialog(
    template: MemeTemplate,
    onDismiss: () -> Unit,
    onSave: (Map<String, String>) -> Unit
) {
    val captions = remember { mutableStateMapOf<String, String>() }

    // Initialize captions
    LaunchedEffect(template) {
        for (i in 0 until template.box_count) {
            captions["text$i"] = ""
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            MoviqColors.BackgroundPrimary,
                            MoviqColors.BackgroundSecondary
                        )
                    )
                )
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, "Close", tint = Color.White)
                }
                Text("Edit Meme", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                TextButton(
                    onClick = { onSave(captions.toMap()) },
                    enabled = captions.values.any { it.isNotBlank() }
                ) {
                    Text("Save", color = MemeColors.AccentPurple, fontWeight = FontWeight.Bold)
                }
            }

            // Template Preview with captions overlay
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(16.dp)
            ) {
                AsyncImage(
                    model = template.url,
                    contentDescription = template.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.Center),
                    contentScale = ContentScale.Fit
                )

                // Caption overlays - positioned based on box count
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    for (i in 0 until template.box_count) {
                        val alignment = when {
                            i == 0 -> Alignment.TopCenter
                            i == template.box_count - 1 -> Alignment.BottomCenter
                            else -> Alignment.Center
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = alignment as Alignment
                        ) {
                            Text(
                                text = captions["text$i"] ?: "",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                                    .padding(8.dp)
                            )
                        }
                    }
                }
            }

            // Caption Input Fields
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MemeColors.DarkSurface)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Add your captions:", color = Color.White, fontWeight = FontWeight.Medium)

                for (i in 0 until template.box_count) {
                    val label = when (i) {
                        0 -> "Top text"
                        template.box_count - 1 -> "Bottom text"
                        else -> "Text ${i + 1}"
                    }
                    OutlinedTextField(
                        value = captions["text$i"] ?: "",
                        onValueChange = { captions["text$i"] = it },
                        label = { Text(label) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MemeColors.AccentPurple,
                            unfocusedBorderColor = Color.Gray,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedLabelColor = MemeColors.AccentPurple,
                            unfocusedLabelColor = Color.Gray
                        ),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { onSave(captions.toMap()) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = captions.values.any { it.isNotBlank() },
                    colors = ButtonDefaults.buttonColors(containerColor = MemeColors.AccentPurple)
                ) {
                    Text("Generate Meme", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun MemeGrid(
    state: MemeListState,
    keyPrefix: String,
    onLoadMore: () -> Unit,
    onRefresh: () -> Unit,
    onLike: (String) -> Unit,
    onShare: (String) -> Unit,
    onMemeClick: (Meme) -> Unit
) {
    when (state) {
        is MemeListState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MemeColors.AccentPurple)
            }
        }
        is MemeListState.Error -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("😔", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(state.message, color = MemeColors.TextSecondary)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onRefresh) { Text("Retry") }
                }
            }
        }
        is MemeListState.Success -> {
            if (state.memes.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("😂", fontSize = 64.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("No memes yet", color = MemeColors.TextPrimary, fontSize = 18.sp)
                        Text("Be the first to create one!", color = MemeColors.TextSecondary)
                    }
                }
            } else {
                val gridState = rememberLazyGridState()

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    state = gridState,
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.memes, key = { "$keyPrefix-${it._id}" }) { meme ->
                        MemeCard(
                            meme = meme,
                            onLike = onLike,
                            onShare = onShare,
                            onClick = { onMemeClick(meme) }
                        )
                    }

                    if (state.hasMore) {
                        item {
                            LaunchedEffect(Unit) { onLoadMore() }
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = MemeColors.AccentPurple,
                                    strokeWidth = 2.dp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MemeCard(
    meme: Meme,
    onLike: (String) -> Unit,
    onShare: (String) -> Unit,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MoviqColors.BackgroundPrimary.copy(alpha = 0.7f),
                        MoviqColors.BackgroundSecondary.copy(alpha = 0.7f)
                    )
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Column {
            AsyncImage(
                model = meme.fullMemeUrl,
                contentDescription = meme.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                contentScale = ContentScale.Crop
            )

            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    meme.title,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    // Just Share
                    Surface(
                        color = Color.White.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .clickable {
                                scope.launch {
                                    shareImageFromUrl(context, meme.fullMemeUrl)
                                    onShare(meme._id)
                                }
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Share,
                                contentDescription = "Share",
                                tint = Color.White.copy(alpha = 0.9f),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Share",
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateMemeOptions(
    onAiGenerate: () -> Unit,
    onManualCreate: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Create Meme",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MemeColors.TextPrimary
        )

        Spacer(modifier = Modifier.height(24.dp))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onAiGenerate),
            shape = RoundedCornerShape(16.dp),
            color = Color.Transparent
        ) {
            Box(
                modifier = Modifier
                    .background(
                        Brush.horizontalGradient(
                            listOf(MemeColors.AccentPurple, MemeColors.AccentPink)
                        ),
                        RoundedCornerShape(16.dp)
                    )
                    .padding(20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, "AI", tint = Color.White)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Generate with AI", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("AI creates funny captions", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onManualCreate),
            shape = RoundedCornerShape(16.dp),
            color = MemeColors.DarkBackground
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Edit, "Manual", tint = MemeColors.AccentPurple)
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("Create Manually", color = MemeColors.TextPrimary, fontWeight = FontWeight.Bold)
                    Text("Write your own captions", color = MemeColors.TextSecondary, fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun ContentPicker(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    searchResults: List<TmdbContent>,
    isSearching: Boolean,
    onSelectContent: (TmdbContent) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
    ) {
        Text(
            "Search Movie/TV Show",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MemeColors.TextPrimary
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Search TextField
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search for a movie or TV show...") },
            leadingIcon = {
                Icon(Icons.Default.Search, "Search", tint = MemeColors.AccentPurple)
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(Icons.Default.Close, "Clear", tint = Color.Gray)
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MemeColors.AccentPurple,
                unfocusedBorderColor = Color.Gray,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Results
        when {
            isSearching -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MemeColors.AccentPurple)
                }
            }
            searchQuery.isBlank() -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Search for a movie or TV show", color = Color.Gray)
                    }
                }
            }
            searchResults.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No results found", color = Color.Gray)
                }
            }
            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.height(400.dp)
                ) {
                    items(searchResults, key = { it.id }) { content ->
                        Column(
                            modifier = Modifier.clickable { onSelectContent(content) },
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            AsyncImage(
                                model = content.posterUrl ?: "",
                                contentDescription = content.displayTitle,
                                modifier = Modifier
                                    .aspectRatio(0.67f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MemeColors.DarkBackground),
                                contentScale = ContentScale.Crop,
                                placeholder = painterResource(android.R.drawable.ic_menu_gallery),
                                error = painterResource(android.R.drawable.ic_menu_report_image)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                content.displayTitle,
                                color = MemeColors.TextSecondary,
                                fontSize = 10.sp,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TemplatePicker(
    templates: List<MemeTemplate>,
    onSelect: (MemeTemplate) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
    ) {
        Text(
            "Pick a Template",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MemeColors.TextPrimary
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.height(400.dp)
        ) {
            items(templates, key = {it.id}) { template ->
                Column(
                    modifier = Modifier.clickable { onSelect(template) },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AsyncImage(
                        model = template.url,
                        contentDescription = template.name,
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        template.name,
                        color = MemeColors.TextSecondary,
                        fontSize = 10.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

// Helper function to share image from URL
private suspend fun shareImageFromUrl(context: Context, imageUrl: String) {
    withContext(Dispatchers.IO) {
        try {
            val loader = ImageLoader(context)
            val request = ImageRequest.Builder(context)
                .data(imageUrl)
                .allowHardware(false)
                .build()

            val result = (loader.execute(request) as? SuccessResult)?.drawable
            val bitmap = (result as? BitmapDrawable)?.bitmap ?: return@withContext

            val cachePath = File(context.cacheDir, "images")
            cachePath.mkdirs()
            val file = File(cachePath, "shared_meme.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                file
            )

            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_STREAM, uri)
                type = "image/png"
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share Meme"))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
