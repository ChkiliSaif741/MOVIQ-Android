package tn.esprit.MOVIQ.Views.Community

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import tn.esprit.MOVIQ.ModelViews.AudioPlaybackState
import tn.esprit.MOVIQ.ModelViews.WhatIfState
import tn.esprit.MOVIQ.ModelViews.WhatIfTab
import tn.esprit.MOVIQ.ModelViews.WhatIfViewModel
import tn.esprit.MOVIQ.Models.WhatIfChoice
import tn.esprit.MOVIQ.Models.WhatIfResponse

// Cinematic color palette
object WhatIfColors {
    val DarkBackground = Color(0xFF0A0A0F)
    val DarkSurface = Color(0xFF12121A)
    val AccentPurple = Color(0xFFA259FF)
    val AccentPink = Color(0xFFFF006E)
    val AccentBlue = Color(0xFF3B82F6)
    val GlowPurple = Color(0xFF8B5CF6)
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFB0B0B0)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WhatIfScreen(
    navController: NavController,
    viewModel: WhatIfViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()
    val showName by viewModel.showName.collectAsState()
    val whatIfPrompt by viewModel.whatIfPrompt.collectAsState()
    val audioState by viewModel.audioState.collectAsState()
    val currentTab by viewModel.currentTab.collectAsState()
    val stories by viewModel.stories.collectAsState()
    val currentPreviewChoiceId by viewModel.currentPreviewChoiceId.collectAsState()
    val focusManager = LocalFocusManager.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WhatIfColors.DarkBackground)
    ) {
        // Animated background gradient
        AnimatedGradientBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            // Top Bar
            TopAppBar(
                title = {
                    Text(
                        "What If?",
                        color = WhatIfColors.TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = WhatIfColors.TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                ),
                actions = {
                    if (state is WhatIfState.Success) {
                        IconButton(onClick = { viewModel.reset() }) {
                            Icon(
                                Icons.Default.Refresh,
                                contentDescription = "New Story",
                                tint = WhatIfColors.AccentPurple
                            )
                        }
                    }
                }
            )

            // Tab Switcher
            if (state is WhatIfState.Idle) {
                TabRow(
                    selectedTabIndex = if (currentTab == WhatIfTab.CREATE) 0 else 1,
                    containerColor = Color.Transparent,
                    contentColor = WhatIfColors.AccentPurple,
                    divider = {},
                    indicator = { tabPositions ->
                        TabRowDefaults.Indicator(
                            Modifier.tabIndicatorOffset(tabPositions[if (currentTab == WhatIfTab.CREATE) 0 else 1]),
                            color = WhatIfColors.AccentPurple
                        )
                    }
                ) {
                    Tab(
                        selected = currentTab == WhatIfTab.CREATE,
                        onClick = { viewModel.switchTab(WhatIfTab.CREATE) },
                        text = { Text("Create", color = if (currentTab == WhatIfTab.CREATE) WhatIfColors.AccentPurple else WhatIfColors.TextSecondary) }
                    )
                    Tab(
                        selected = currentTab == WhatIfTab.SAVED,
                        onClick = { viewModel.switchTab(WhatIfTab.SAVED) },
                        text = { Text("Saved", color = if (currentTab == WhatIfTab.SAVED) WhatIfColors.AccentPurple else WhatIfColors.TextSecondary) }
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            when (val currentState = state) {
                is WhatIfState.Idle -> {
                    if (currentTab == WhatIfTab.CREATE) {
                        InputScreen(
                            showName = showName,
                            whatIfPrompt = whatIfPrompt,
                            onShowNameChange = viewModel::updateShowName,
                            onPromptChange = viewModel::updateWhatIfPrompt,
                            onGenerate = {
                                focusManager.clearFocus()
                                viewModel.generate()
                            }
                        )
                    } else {
                        SavedStoriesScreen(
                            stories = stories,
                            onResume = viewModel::resumeStory
                        )
                    }
                }
                is WhatIfState.Loading -> {
                    LoadingScreen()
                }
                is WhatIfState.Success -> {
                    StoryScreen(
                        response = currentState.response,
                        audioState = audioState,
                        onPlayNarration = { viewModel.playNarration(currentState.response) },
                        onStopAudio = { viewModel.stopAudio() },
                        onChooseOption = viewModel::chooseOption,
                        onRestart = { viewModel.reset() }
                    )
                }
                is WhatIfState.Error -> {
                    ErrorScreen(
                        message = currentState.message,
                        onRetry = { viewModel.generate() },
                        onReset = { viewModel.reset() }
                    )
                }
            }
        }
    }
}

@Composable
private fun AnimatedGradientBackground() {
    val infiniteTransition = rememberInfiniteTransition(label = "bg")
    val offset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "offset"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        WhatIfColors.DarkBackground,
                        Color(0xFF1A0A2E).copy(alpha = 0.5f + offset * 0.3f),
                        WhatIfColors.DarkBackground
                    )
                )
            )
    )
}

@Composable
private fun InputScreen(
    showName: String,
    whatIfPrompt: String,
    onShowNameChange: (String) -> Unit,
    onPromptChange: (String) -> Unit,
    onGenerate: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        contentPadding = PaddingValues(vertical = 24.dp)
    ) {
        item {
            // Hero Section
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "✨",
                    fontSize = 48.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Explore Alternate Realities",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = WhatIfColors.TextPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "What if your favorite characters made different choices?",
                    fontSize = 14.sp,
                    color = WhatIfColors.TextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }

        item {
            // Show Name Input
            GlowingTextField(
                value = showName,
                onValueChange = onShowNameChange,
                label = "Show or Movie Name",
                placeholder = "e.g., Breaking Bad, Game of Thrones...",
                leadingIcon = Icons.Default.Tv
            )
        }

        item {
            // What If Input
            GlowingTextField(
                value = whatIfPrompt,
                onValueChange = onPromptChange,
                label = "Your What-If Question",
                placeholder = "What if Walter White never cooked meth?",
                leadingIcon = Icons.Default.QuestionMark,
                singleLine = false,
                minLines = 3,
                imeAction = ImeAction.Done,
                onImeAction = onGenerate
            )
        }

        item {
            // Generate Button
            GenerateButton(
                enabled = showName.isNotBlank() && whatIfPrompt.length >= 10,
                onClick = onGenerate
            )
        }

        item {
            // Example Prompts
            ExamplePrompts(
                onSelect = { show, prompt ->
                    onShowNameChange(show)
                    onPromptChange(prompt)
                }
            )
        }
    }
}

@Composable
private fun GlowingTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector,
    singleLine: Boolean = true,
    minLines: Int = 1,
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: () -> Unit = {}
) {
    Column {
        Text(
            label,
            color = WhatIfColors.TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(placeholder, color = WhatIfColors.TextSecondary.copy(alpha = 0.5f))
            },
            leadingIcon = {
                Icon(leadingIcon, contentDescription = null, tint = WhatIfColors.AccentPurple)
            },
            singleLine = singleLine,
            minLines = minLines,
            modifier = Modifier
                .fillMaxWidth()
                .shadow(8.dp, RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = WhatIfColors.AccentPurple,
                unfocusedBorderColor = WhatIfColors.DarkSurface,
                focusedContainerColor = WhatIfColors.DarkSurface,
                unfocusedContainerColor = WhatIfColors.DarkSurface,
                cursorColor = WhatIfColors.AccentPurple,
                focusedTextColor = WhatIfColors.TextPrimary,
                unfocusedTextColor = WhatIfColors.TextPrimary
            ),
            keyboardOptions = KeyboardOptions(imeAction = imeAction),
            keyboardActions = KeyboardActions(onDone = { onImeAction() })
        )
    }
}

@Composable
private fun GenerateButton(
    enabled: Boolean,
    onClick: () -> Unit
) {
    val animatedAlpha by animateFloatAsState(
        targetValue = if (enabled) 1f else 0.5f,
        animationSpec = tween(300),
        label = "alpha"
    )

    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .shadow(16.dp, RoundedCornerShape(28.dp)),
        shape = RoundedCornerShape(28.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent
        ),
        contentPadding = PaddingValues(0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            WhatIfColors.AccentPurple.copy(alpha = animatedAlpha),
                            WhatIfColors.AccentPink.copy(alpha = animatedAlpha)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = Color.White
                )
                Text(
                    "Generate What-If Scenario",
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun ExamplePrompts(
    onSelect: (show: String, prompt: String) -> Unit
) {
    val examples = listOf(
        "Breaking Bad" to "What if Walter White accepted Gretchen and Elliott's money?",
        "Game of Thrones" to "What if Ned Stark never went to King's Landing?",
        "Stranger Things" to "What if Eleven stayed in the Upside Down?",
        "The Office" to "What if Michael Scott never left Dunder Mifflin?"
    )

    Column {
        Text(
            "Try an example:",
            color = WhatIfColors.TextSecondary,
            fontSize = 12.sp
        )
        Spacer(modifier = Modifier.height(12.dp))
        examples.forEach { (show, prompt) ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clickable { onSelect(show, prompt) },
                shape = RoundedCornerShape(12.dp),
                color = WhatIfColors.DarkSurface.copy(alpha = 0.6f)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("💡", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            show,
                            color = WhatIfColors.AccentPurple,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            prompt,
                            color = WhatIfColors.TextPrimary,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Animated loading indicator
            val infiniteTransition = rememberInfiniteTransition(label = "loading")
            val rotation by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(2000, easing = LinearEasing)
                ),
                label = "rotation"
            )

            Box(
                modifier = Modifier
                    .size(100.dp)
                    .background(
                        Brush.sweepGradient(
                            listOf(
                                WhatIfColors.AccentPurple,
                                WhatIfColors.AccentPink,
                                WhatIfColors.AccentBlue,
                                WhatIfColors.AccentPurple
                            )
                        ),
                        CircleShape
                    )
                    .blur(20.dp)
            )

            CircularProgressIndicator(
                modifier = Modifier.size(48.dp),
                color = WhatIfColors.AccentPurple,
                strokeWidth = 3.dp
            )

            Text(
                "Creating your alternate reality...",
                color = WhatIfColors.TextSecondary,
                fontSize = 16.sp
            )

            val loadingTexts = listOf(
                "Rewriting history...",
                "Exploring possibilities...",
                "Crafting your story...",
                "Building parallel worlds..."
            )
            var currentTextIndex by remember { mutableIntStateOf(0) }

            LaunchedEffect(Unit) {
                while (true) {
                    kotlinx.coroutines.delay(2000)
                    currentTextIndex = (currentTextIndex + 1) % loadingTexts.size
                }
            }

            AnimatedContent(
                targetState = loadingTexts[currentTextIndex],
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "text"
            ) { text ->
                Text(
                    text,
                    color = WhatIfColors.AccentPurple,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
private fun SavedStoriesScreen(
    stories: List<tn.esprit.MOVIQ.Models.SavedScenario>,
    onResume: (tn.esprit.MOVIQ.Models.SavedScenario) -> Unit
) {
    if (stories.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.MenuBook, contentDescription = null, tint = WhatIfColors.TextSecondary.copy(alpha = 0.3f), modifier = Modifier.size(64.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text("No saved stories yet", color = WhatIfColors.TextSecondary.copy(alpha = 0.6f))
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            items(stories.size) { index ->
                val story = stories[index]
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable { onResume(story) },
                    shape = RoundedCornerShape(16.dp),
                    color = WhatIfColors.DarkSurface
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(story.showName, color = WhatIfColors.AccentPurple, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(story.title, color = WhatIfColors.TextPrimary, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (story.isEnded) Color.Green.copy(alpha = 0.2f) else Color.Blue.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    if (story.isEnded) "Completed" else "In Progress",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    fontSize = 10.sp,
                                    color = WhatIfColors.TextPrimary.copy(alpha = 0.7f)
                                )
                            }
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = WhatIfColors.TextSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun StoryScreen(
    response: WhatIfResponse,
    audioState: AudioPlaybackState,
    onPlayNarration: () -> Unit,
    onStopAudio: () -> Unit,
    onChooseOption: (WhatIfChoice) -> Unit,
    onRestart: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        // Title
        item {
            Text(
                response.title,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = WhatIfColors.TextPrimary,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        // Audio Control & Scene
        item {
            SceneCard(
                scene = response.scene,
                isPlaying = audioState == AudioPlaybackState.PLAYING_NARRATION,
                onPlay = onPlayNarration,
                onStop = onStopAudio
            )
        }

        // Choices
        // Choices or The End
        item {
            if (response.isEnded == true) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("THE END", fontSize = 32.sp, fontWeight = FontWeight.Black, color = WhatIfColors.TextPrimary)
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = onRestart,
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = WhatIfColors.AccentPurple)
                    ) {
                        Text("Start New Story", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                Text(
                    "Choose your path:",
                    color = WhatIfColors.TextSecondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        if (response.isEnded != true) {
            response.choices?.forEachIndexed { index, choice ->
                item {
                    ChoiceCard(
                        choice = choice,
                        index = index,
                        onChoose = { onChooseOption(choice) }
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable
private fun SceneCard(
    scene: String,
    isPlaying: Boolean,
    onPlay: () -> Unit,
    onStop: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(16.dp, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        color = WhatIfColors.DarkSurface
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Audio Waveform Animation
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isPlaying) {
                        AudioWaveform()
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "Playing narration...",
                            color = WhatIfColors.AccentPurple,
                            fontSize = 12.sp
                        )
                    } else {
                        Icon(
                            Icons.Default.VolumeUp,
                            contentDescription = null,
                            tint = WhatIfColors.TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Narration",
                            color = WhatIfColors.TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }

                IconButton(
                    onClick = if (isPlaying) onStop else onPlay
                ) {
                    Icon(
                        if (isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Stop" else "Play",
                        tint = WhatIfColors.AccentPurple
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 16.dp),
                color = WhatIfColors.TextSecondary.copy(alpha = 0.2f)
            )

            Text(
                scene,
                color = WhatIfColors.TextPrimary,
                fontSize = 16.sp,
                lineHeight = 26.sp
            )
        }
    }
}

@Composable
private fun AudioWaveform() {
    val infiniteTransition = rememberInfiniteTransition(label = "wave")

    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        repeat(5) { index ->
            val height by infiniteTransition.animateFloat(
                initialValue = 8f,
                targetValue = 20f,
                animationSpec = infiniteRepeatable(
                    animation = tween(300 + index * 100, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "height$index"
            )

            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(height.dp)
                    .background(
                        WhatIfColors.AccentPurple,
                        RoundedCornerShape(1.5.dp)
                    )
            )
        }
    }
}

@Composable
private fun ChoiceCard(
    choice: WhatIfChoice,
    index: Int,
    onChoose: () -> Unit
) {
    val gradients = listOf(
        listOf(Color(0xFF667EEA), Color(0xFF764BA2)),
        listOf(Color(0xFFF093FB), Color(0xFFF5576C)),
        listOf(Color(0xFF4FACFE), Color(0xFF00F2FE))
    )

    val choiceLabels = listOf("A", "B", "C")
    
    // Safely get text or default
    val choiceText = choice.text ?: "Unknown Choice"
    val choiceId = choice.id ?: "unknown"
    val previewLine = choice.previewLine ?: ""

    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "scale"
    )

    // Glow animation
    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer(scaleX = scale, scaleY = scale)
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(20.dp),
                spotColor = gradients[index][0].copy(alpha = glowAlpha)
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onChoose
            ),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(gradients[index].map { it.copy(alpha = 0.15f) })
                )
                .border(
                    width = 1.dp,
                    brush = Brush.horizontalGradient(gradients[index]),
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(16.dp)
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Choice Label
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(
                                Brush.horizontalGradient(gradients[index]),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            choiceLabels[index],
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        choiceText,
                        color = WhatIfColors.TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        modifier = Modifier.weight(1f)
                    )

                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Preview line (quote)
                if (previewLine.isNotBlank()) {
                    Text(
                        "\"$previewLine\"",
                        color = WhatIfColors.TextSecondary,
                        fontSize = 13.sp,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Consequence teaser
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.TrendingUp,
                        contentDescription = null,
                        tint = gradients[index][0],
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    choice.consequence?.let {
                        Text(
                            it,
                            color = gradients[index][0],
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }

@Composable
private fun ErrorScreen(
    message: String,
    onRetry: () -> Unit,
    onReset: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("😔", fontSize = 48.sp)
            Text(
                "Something went wrong",
                color = WhatIfColors.TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                message,
                color = WhatIfColors.TextSecondary,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = onReset,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = WhatIfColors.TextPrimary
                    )
                ) {
                    Text("Start Over")
                }
                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WhatIfColors.AccentPurple
                    )
                ) {
                    Text("Try Again")
                }
            }
        }
    }
}
