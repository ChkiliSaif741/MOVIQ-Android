package tn.esprit.MOVIQ.Views.Community

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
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
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.request.ImageRequest
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.Models.Community.Comment
import tn.esprit.MOVIQ.Models.Community.CommentReply
import tn.esprit.MOVIQ.Models.Community.MediaType
import tn.esprit.MOVIQ.ModelViews.Community.PostDetailViewModel
import tn.esprit.MOVIQ.Views.Community.Components.HashtagsView
import tn.esprit.MOVIQ.Views.Community.Components.MoodIcon
import tn.esprit.MOVIQ.Views.Community.Components.VideoPlayer
import tn.esprit.MOVIQ.ui.theme.MoviqColors
import tn.esprit.MOVIQ.utils.KtorConfig
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostDetailView(
    postId: String,
    navController: NavController,
    viewModel: PostDetailViewModel = viewModel()
) {
    var currentUserId by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        currentUserId = KtorConfig.tokenManager?.getUserId()
        Log.d("PostDetailView", "🔍 Retrieved currentUserId: ${currentUserId ?: "NULL"}")

        val token = KtorConfig.tokenManager?.getAccessToken()
        Log.d("PostDetailView", "🔍 Retrieved token: ${token?.take(30) ?: "NULL"}...")
    }

    LaunchedEffect(postId) {
        viewModel.loadPost(postId)
    }
    
    // Show moderation error as toast
    LaunchedEffect(viewModel.moderationError) {
        viewModel.moderationError?.let { error ->
            android.widget.Toast.makeText(context, error, android.widget.Toast.LENGTH_LONG).show()
            viewModel.moderationError = null
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Post", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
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
        bottomBar = {
            CommentInputBar(
                text = viewModel.replyText,
                onTextChange = { viewModel.replyText = it },
                onSend = {
                    viewModel.postComment()
                    coroutineScope.launch {
                        kotlinx.coroutines.delay(100)
                        listState.animateScrollToItem(2)
                    }
                },
                activeReplyUsername = viewModel.activeReplyCommentId?.let { commentId ->
                    viewModel.comments.find { it.id == commentId }?.user?.username
                },
                onCancelReply = { viewModel.activeReplyCommentId = null }
            )
        },
        containerColor = Color.Transparent
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (viewModel.isLoading && viewModel.post == null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MoviqColors.PurpleGradientStart)
                }
            } else {
                viewModel.post?.let { post ->
                    LazyColumn(
                        state = listState, // Add state parameter
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Post Content (index 0)
                        item {
                            PostDetailContent(
                                post = post,
                                onLikeToggle = { viewModel.togglePostLike() },
                                onDeletePost = {
                                    viewModel.deletePost(post.id) {
                                        navController.popBackStack()
                                    }
                                },
                                onEditPost = { newContent ->
                                    viewModel.updatePost(post.id, newContent) {}
                                },
                                currentUserId = currentUserId
                            )
                        }

                        // Reactions Summary (index 1)
                        item {
                            PostDetailReactions(post = post)
                        }

                        // Comments Header (index 2)
                        item {
                            Text(
                                text = "Comments (${post.commentsCount})",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }

                        // Comments List (starting from index 3)
                        if (viewModel.comments.isEmpty() && !viewModel.isLoadingComments) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "No comments yet\nBe the first to comment!",
                                        color = Color.White.copy(alpha = 0.5f),
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        } else {
                            items(viewModel.comments) { comment ->
                                CommentItem(
                                    comment = comment,
                                    replies = viewModel.replies[comment.id] ?: emptyList(),
                                    onLikeToggle = { viewModel.toggleCommentLike(comment.id) },
                                    onReplyClick = { viewModel.activeReplyCommentId = comment.id },
                                    onReplyLikeToggle = { replyId ->
                                        viewModel.toggleReplyLike(comment.id, replyId)
                                    },
                                    onDeleteComment = {
                                        viewModel.deleteComment(comment.id)
                                    },
                                    onEditComment = { newContent ->
                                        viewModel.updateComment(comment.id, newContent)
                                    },
                                    onDeleteReply = { replyId ->
                                        viewModel.deleteReply(comment.id, replyId)
                                    },
                                    onEditReply = { replyId, newContent ->
                                        viewModel.updateReply(comment.id, replyId, newContent)
                                    },
                                    currentUserId = currentUserId
                                )
                            }
                        }

                        if (viewModel.isLoadingComments) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        color = MoviqColors.PurpleGradientStart
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
@Composable
private fun PostDetailContent(
    post: tn.esprit.MOVIQ.Models.Community.Post,
    onLikeToggle: () -> Unit,
    onDeletePost: () -> Unit = {},
    onEditPost: (String) -> Unit = {},
    currentUserId: String? = null
) {
    var showMenu by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var editedContent by remember { mutableStateOf(post.content) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        MoviqColors.BackgroundPrimary.copy(alpha = 0.6f),
                        MoviqColors.BackgroundSecondary.copy(alpha = 0.6f)
                    )
                ),
                shape = RoundedCornerShape(24.dp)
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.08f),
                shape = RoundedCornerShape(24.dp)
            )
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Author
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            val avatarUrl = post.user.avatar?.let {
                "${KtorConfig.BASE_URL}/uploads/$it"
            } ?: run {
                val gender = post.user.gender ?: "boy"
                val username = post.user.username ?: "user"
                val base = if (gender == "girl") {
                    "https://avatar.iran.liara.run/public/girl"
                } else {
                    "https://avatar.iran.liara.run/public/boy"
                }
                "$base?username=$username"
            }

            Box(
                modifier = Modifier
                    .size(60.dp)
                    .border(
                        width = 3.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                MoviqColors.PurpleGradientStart,
                                Color(0xFF9C27B0)
                            )
                        ),
                        shape = CircleShape
                    )
            ) {
                AsyncImage(
                    model = avatarUrl,
                    contentDescription = "Avatar",
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .align(Alignment.Center),
                    contentScale = ContentScale.Crop
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = post.user.username ?: "Unknown",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatDate(post.createdAt),
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.5f)
                    )

                    post.mood?.let { mood ->
                        Box(
                            modifier = Modifier
                                .size(3.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.15f))
                        )

                        MoodIcon(mood = mood, size = 12.dp)
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // More options menu (show only if user owns the post)
            if (currentUserId != null && currentUserId == post.user.id) {
                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "More options",
                            tint = Color.White.copy(alpha = 0.7f)
                        )
                    }

                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Edit") },
                            onClick = {
                                showMenu = false
                                editedContent = post.content
                                showEditDialog = true
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Edit, contentDescription = null)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Delete", color = Color.Red) },
                            onClick = {
                                showMenu = false
                                showDeleteDialog = true
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red)
                            }
                        )
                    }
                }
            }
        }

        // Edit Dialog
        if (showEditDialog) {
            AlertDialog(
                onDismissRequest = { showEditDialog = false },
                title = { Text("Edit Post") },
                text = {
                    TextField(
                        value = editedContent,
                        onValueChange = { editedContent = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Edit your post...") }
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        onEditPost(editedContent)
                        showEditDialog = false
                    }) {
                        Text("Save")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEditDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }

        // Delete Confirmation Dialog
        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Delete Post") },
                text = { Text("Are you sure you want to delete this post? This action cannot be undone.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            onDeletePost()
                            showDeleteDialog = false
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = Color.Red)
                    ) {
                        Text("Delete")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }

        // Content
        if (post.content.isNotEmpty()) {
            Text(
                text = post.content,
                color = Color.White,
                fontSize = 16.sp,
                lineHeight = 22.sp
            )
        }

        // Hashtags
        if (post.parsedTags.isNotEmpty()) {
            HashtagsView(tags = post.parsedTags)
        }

        // Movie
        post.movieData?.let { movieData ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = MoviqColors.CardBackground.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Movie Poster
                if (movieData.poster != null) {
                    AsyncImage(
                        model = movieData.poster,
                        contentDescription = "Movie Poster",
                        modifier = Modifier
                            .size(width = 60.dp, height = 85.dp)
                            .clip(RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(width = 60.dp, height = 85.dp)
                            .background(
                                color = Color(0xFF2A2A2A),
                                shape = RoundedCornerShape(10.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🎬", fontSize = 28.sp)
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = movieData.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 2
                    )
                    
                    if (movieData.genres.isNotEmpty()) {
                        Text(
                            text = movieData.genres.take(2).joinToString(" • "),
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.6f),
                            maxLines = 1
                        )
                    }
                    
                    movieData.rating?.let { rating ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "⭐",
                                fontSize = 12.sp
                            )
                            Text(
                                text = String.format("%.1f", rating),
                                fontSize = 13.sp,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }
        }

        // Media
        post.mediaURL?.let { mediaUrl ->
            when (post.mediaType) {
                MediaType.GIF -> {
                    // Use Coil with GIF decoder for animated GIFs
                    val context = androidx.compose.ui.platform.LocalContext.current
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(mediaUrl)
                            .decoderFactory(
                                if (android.os.Build.VERSION.SDK_INT >= 28) {
                                    ImageDecoderDecoder.Factory()
                                } else {
                                    GifDecoder.Factory()
                                }
                            )
                            .build(),
                        contentDescription = "GIF",
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.FillWidth
                    )
                }
                MediaType.IMAGE -> {
                    AsyncImage(
                        model = mediaUrl,
                        contentDescription = "Post image",
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.FillWidth
                    )
                }
                MediaType.VIDEO -> {
                    VideoPlayer(
                        videoUrl = mediaUrl,
                        height = 250.dp,
                        autoPlay = true,
                    )
                }
                null -> {
                    AsyncImage(
                        model = mediaUrl,
                        contentDescription = "Post media",
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.FillWidth
                    )
                }
            }
        }

        // Like button
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onLikeToggle)
                .padding(vertical = 8.dp)
        ) {
            Icon(
                imageVector = if (post.isLiked == true) {
                    Icons.Filled.Favorite
                } else {
                    Icons.Outlined.FavoriteBorder
                },
                contentDescription = "Like",
                modifier = Modifier.size(24.dp),
                tint = if (post.isLiked == true) {
                    MoviqColors.PurpleGradientStart
                } else {
                    Color.White.copy(alpha = 0.7f)
                }
            )

            Text(
                text = "${post.likesCount} likes",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White
            )
        }
    }
}

@Composable
private fun PostDetailReactions(post: tn.esprit.MOVIQ.Models.Community.Post) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "${post.likesCount} likes",
            fontSize = 14.sp,
            color = Color.White.copy(alpha = 0.7f)
        )

        Text(
            text = "${post.commentsCount} comments",
            fontSize = 14.sp,
            color = Color.White.copy(alpha = 0.7f)
        )
    }
}

@Composable
private fun CommentItem(
    comment: Comment,
    replies: List<CommentReply>,
    onLikeToggle: () -> Unit,
    onReplyClick: () -> Unit,
    onReplyLikeToggle: (String) -> Unit,
    onDeleteComment: () -> Unit = {},
    onEditComment: (String) -> Unit = {},
    onDeleteReply: (String) -> Unit = {},
    onEditReply: (String, String) -> Unit = { _, _ -> },
    currentUserId: String? = null
) {
    var showMenu by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var editedContent by remember { mutableStateOf(comment.content) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Comment
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val avatarUrl = comment.user.avatar?.let {
                "${KtorConfig.BASE_URL}/uploads/$it"
            } ?: run {
                val gender = comment.user.gender ?: "boy"
                val username = comment.user.username ?: "user"
                val base = if (gender == "girl") {
                    "https://avatar.iran.liara.run/public/girl"
                } else {
                    "https://avatar.iran.liara.run/public/boy"
                }
                "$base?username=$username"
            }

            AsyncImage(
                model = avatarUrl,
                contentDescription = "Avatar",
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                color = MoviqColors.CardBackground.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = comment.user.username ?: "Unknown",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Text(
                            text = comment.content,
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.9f),
                            lineHeight = 18.sp
                        )
                    }

                    // More options menu (show only if user owns the comment)
                    if (currentUserId != null && currentUserId == comment.user.id) {
                        Box {
                            IconButton(
                                onClick = { showMenu = true },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "More options",
                                    tint = Color.White.copy(alpha = 0.7f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Edit") },
                                    onClick = {
                                        showMenu = false
                                        editedContent = comment.content
                                        showEditDialog = true
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Default.Edit, contentDescription = null)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Delete", color = Color.Red) },
                                    onClick = {
                                        showMenu = false
                                        showDeleteDialog = true
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red)
                                    }
                                )
                            }
                        }
                    }
                }

                // Edit Dialog
                if (showEditDialog) {
                    AlertDialog(
                        onDismissRequest = { showEditDialog = false },
                        title = { Text("Edit Comment") },
                        text = {
                            TextField(
                                value = editedContent,
                                onValueChange = { editedContent = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("Edit your comment...") }
                            )
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                onEditComment(editedContent)
                                showEditDialog = false
                            }) {
                                Text("Save")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showEditDialog = false }) {
                                Text("Cancel")
                            }
                        }
                    )
                }

                // Delete Confirmation Dialog
                if (showDeleteDialog) {
                    AlertDialog(
                        onDismissRequest = { showDeleteDialog = false },
                        title = { Text("Delete Comment") },
                        text = { Text("Are you sure you want to delete this comment?") },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    onDeleteComment()
                                    showDeleteDialog = false
                                },
                                colors = ButtonDefaults.textButtonColors(contentColor = Color.Red)
                            ) {
                                Text("Delete")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showDeleteDialog = false }) {
                                Text("Cancel")
                            }
                        }
                    )
                }

                Row(
                    modifier = Modifier.padding(start = 12.dp, top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = formatDate(comment.createdAt),
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.5f)
                    )

                    Text(
                        text = if (comment.isLiked == true) "Liked" else "Like",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (comment.isLiked == true) {
                            MoviqColors.PurpleGradientStart
                        } else {
                            Color.White.copy(alpha = 0.7f)
                        },
                        modifier = Modifier.clickable(onClick = onLikeToggle)
                    )

                    Text(
                        text = "Reply",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.clickable(onClick = onReplyClick)
                    )

                    if (comment.likesCount > 0) {
                        Text(
                            text = "${comment.likesCount} likes",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }

        // Replies
        if (replies.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 52.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                replies.forEach { reply ->
                    ReplyItem(
                        reply = reply,
                        onLikeToggle = { onReplyLikeToggle(reply.id) },
                        onDeleteReply = { onDeleteReply(reply.id) },
                        onEditReply = { newContent -> onEditReply(reply.id, newContent) },
                        currentUserId = currentUserId
                    )
                }
            }
        }
    }
}

@Composable
private fun ReplyItem(
    reply: CommentReply,
    onLikeToggle: () -> Unit,
    onDeleteReply: () -> Unit = {},
    onEditReply: (String) -> Unit = {},
    currentUserId: String? = null
) {
    var showMenu by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var editedContent by remember { mutableStateOf(reply.content) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val avatarUrl = reply.user.avatar?.let {
            "${KtorConfig.BASE_URL}/uploads/$it"
        } ?: run {
            val gender = reply.user.gender ?: "boy"
            val username = reply.user.username ?: "user"
            val base = if (gender == "girl") {
                "https://avatar.iran.liara.run/public/girl"
            } else {
                "https://avatar.iran.liara.run/public/boy"
            }
            "$base?username=$username"
        }

        AsyncImage(
            model = avatarUrl,
            contentDescription = "Avatar",
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Crop
        )

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            color = MoviqColors.CardBackground.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = reply.user.username ?: "Unknown",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Text(
                        text = reply.content,
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.9f),
                        lineHeight = 16.sp
                    )
                }

                // More options menu (show only if user owns the reply)
                if (currentUserId != null && currentUserId == reply.user.id) {
                    Box {
                        IconButton(
                            onClick = { showMenu = true },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "More options",
                                tint = Color.White.copy(alpha = 0.7f),
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Edit") },
                                onClick = {
                                    showMenu = false
                                    editedContent = reply.content
                                    showEditDialog = true
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Edit, contentDescription = null)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Delete", color = Color.Red) },
                                onClick = {
                                    showMenu = false
                                    showDeleteDialog = true
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red)
                                }
                            )
                        }
                    }
                }
            }

            // Edit Dialog
            if (showEditDialog) {
                AlertDialog(
                    onDismissRequest = { showEditDialog = false },
                    title = { Text("Edit Reply") },
                    text = {
                        TextField(
                            value = editedContent,
                            onValueChange = { editedContent = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Edit your reply...") }
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            onEditReply(editedContent)
                            showEditDialog = false
                        }) {
                            Text("Save")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showEditDialog = false }) {
                            Text("Cancel")
                        }
                    }
                )
            }

            // Delete Confirmation Dialog
            if (showDeleteDialog) {
                AlertDialog(
                    onDismissRequest = { showDeleteDialog = false },
                    title = { Text("Delete Reply") },
                    text = { Text("Are you sure you want to delete this reply?") },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                onDeleteReply()
                                showDeleteDialog = false
                            },
                            colors = ButtonDefaults.textButtonColors(contentColor = Color.Red)
                        ) {
                            Text("Delete")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDeleteDialog = false }) {
                            Text("Cancel")
                        }
                    }
                )
            }

            Row(
                modifier = Modifier.padding(start = 10.dp, top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = formatDate(reply.createdAt),
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.5f)
                )

                Text(
                    text = if (reply.isLiked == true) "Liked" else "Like",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (reply.isLiked == true) {
                        MoviqColors.PurpleGradientStart
                    } else {
                        Color.White.copy(alpha = 0.7f)
                    },
                    modifier = Modifier.clickable(onClick = onLikeToggle)
                )

                if (reply.likesCount > 0) {
                    Text(
                        text = "${reply.likesCount}",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.5f)
                    )
                }
            }
        }
    }
}

@Composable
private fun CommentInputBar(
    text: String,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit,
    activeReplyUsername: String?,
    onCancelReply: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MoviqColors.BackgroundStart)
    ) {
        // Reply indicator
        if (activeReplyUsername != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MoviqColors.CardBackground.copy(alpha = 0.3f))
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Replying to @$activeReplyUsername",
                    fontSize = 13.sp,
                    color = MoviqColors.PurpleGradientStart
                )

                IconButton(onClick = onCancelReply) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cancel",
                        tint = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = text,
                onValueChange = onTextChange,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp)),
                placeholder = {
                    Text(
                        text = "Write a comment...",
                        color = Color.White.copy(alpha = 0.4f)
                    )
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
                maxLines = 3
            )

            IconButton(
                onClick = onSend,
                enabled = text.isNotBlank(),
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        brush = if (text.isNotBlank()) {
                            Brush.linearGradient(
                                colors = listOf(
                                    MoviqColors.PurpleGradientStart,
                                    MoviqColors.PurpleGradientEnd
                                )
                            )
                        } else {
                            Brush.linearGradient(
                                colors = listOf(
                                    Color.Gray.copy(alpha = 0.3f),
                                    Color.Gray.copy(alpha = 0.3f)
                                )
                            )
                        },
                        shape = CircleShape
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Send",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

private fun formatDate(date: Date): String {
    val now = Date()
    val diff = now.time - date.time

    return when {
        diff < 60_000 -> "Just now"
        diff < 3600_000 -> "${diff / 60_000}m ago"
        diff < 86400_000 -> "${diff / 3600_000}h ago"
        diff < 604800_000 -> "${diff / 86400_000}d ago"
        else -> SimpleDateFormat("MMM dd", Locale.getDefault()).format(date)
    }
}
