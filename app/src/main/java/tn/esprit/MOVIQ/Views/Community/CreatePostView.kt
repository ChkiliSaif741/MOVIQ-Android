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
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Models.Community.MediaType
import tn.esprit.MOVIQ.Models.Community.Mood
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
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )
    
    // Media picker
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
            // Top Bar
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
                    onClick = {
                        scope.launch {
                            val post = viewModel.createPost()
                            post?.let {
                                onCreate(it)
                            }
                        }
                    },
                    enabled = viewModel.isValid
                ) {
                    if (viewModel.isCreating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = "Post",
                            color = if (viewModel.isValid) {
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
            
            // Divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color.White.copy(alpha = 0.1f))
            )
            
            // Content
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                contentPadding = PaddingValues(top = 20.dp)
            ) {
                    // Text Editor
                    item {
                        TextField(
                            value = viewModel.text,
                            onValueChange = { viewModel.text = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 150.dp)
                                .clip(RoundedCornerShape(16.dp)),
                            placeholder = {
                                Text(
                                    text = "What's on your mind?",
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
                    
                    // AI Suggested Tags
                    item {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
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
                            }
                            
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(
                                    items = viewModel.aiSuggestedTags,
                                    key = { tag -> tag }
                                ) { tag ->
                                    SelectableTagChip(
                                        tag = tag,
                                        isSelected = viewModel.selectedTags.value.contains(tag),
                                        onToggle = { viewModel.toggleTag(tag) }
                                    )
                                }
                            }
                        }
                    }
                    
                    // Media Section
                    item {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Add Media",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                            
                            if (viewModel.selectedMedia != null) {
                                MediaPreview(
                                    mediaItem = viewModel.selectedMedia!!,
                                    onRemove = { viewModel.selectedMedia = null }
                                )
                            } else {
                                MediaPickerButton(
                                    onClick = {
                                        mediaPickerLauncher.launch(
                                            PickVisualMediaRequest(
                                                ActivityResultContracts.PickVisualMedia.ImageAndVideo
                                            )
                                        )
                                    }
                                )
                            }
                        }
                    }
                    
                    // Emotion Selector
                    item {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "How are you feeling?",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                            
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(Mood.values()) { mood ->
                                    EmotionChip(
                                        mood = mood,
                                        isSelected = viewModel.selectedEmotion == mood,
                                        onSelect = { viewModel.selectedEmotion = mood }
                                    )
                                }
                            }
                        }
                    }
                    
                    // Movie Tag (Optional)
                    item {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Tag a Movie (Optional)",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                            
                            TextField(
                                value = viewModel.selectedTMDBMovieId?.toString() ?: "",
                                onValueChange = { 
                                    viewModel.selectedTMDBMovieId = it.toIntOrNull()
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp)),
                                placeholder = {
                                    Text(
                                        text = "Enter TMDB Movie ID",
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
                                singleLine = true
                            )
                        }
                    }
                    
                    // Bottom spacing
                    item {
                        Spacer(modifier = Modifier.height(32.dp))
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
private fun MediaPreview(
    mediaItem: CreatePostViewModel.MediaItem,
    onRemove: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(16.dp))
    ) {
        when (mediaItem.type) {
            MediaType.IMAGE, MediaType.GIF -> {
                AsyncImage(
                    model = mediaItem.data,
                    contentDescription = "Selected media",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            MediaType.VIDEO -> {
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
                        .size(56.dp)
                        .align(Alignment.Center),
                    tint = Color.White.copy(alpha = 0.8f)
                )
            }
        }
        
        // Remove button
        IconButton(
            onClick = onRemove,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
                .size(32.dp)
                .background(
                    color = Color.Black.copy(alpha = 0.6f),
                    shape = CircleShape
                )
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Remove",
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun MediaPickerButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MoviqColors.CardBackground.copy(alpha = 0.2f))
            .border(
                width = 2.dp,
                color = Color.White.copy(alpha = 0.1f),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.AddPhotoAlternate,
                contentDescription = "Add media",
                modifier = Modifier.size(40.dp),
                tint = Color.White.copy(alpha = 0.6f)
            )
            
            Text(
                text = "Add Photo, Video or GIF",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.6f)
            )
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
                color = if (isSelected) {
                    mood.color
                } else {
                    Color.White.copy(alpha = 0.1f)
                },
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onSelect)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = mood.emoji,
            fontSize = 28.sp
        )
        
        Text(
            text = mood.value.capitalize(),
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = Color.White
        )
    }
}

private fun String.capitalize(): String {
    return this.lowercase().replaceFirstChar { it.uppercase() }
}
