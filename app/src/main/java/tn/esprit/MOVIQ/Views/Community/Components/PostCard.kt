package tn.esprit.MOVIQ.Views.Community.Components

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.request.ImageRequest
import tn.esprit.MOVIQ.Models.Community.MediaType
import tn.esprit.MOVIQ.Models.Community.Post
import tn.esprit.MOVIQ.ui.theme.MoviqColors
import tn.esprit.MOVIQ.utils.KtorConfig
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun PostCard(
    post: Post,
    onLikeToggle: () -> Unit,
    onShareToggle: () -> Unit,
    onPostClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(24.dp),
                spotColor = Color.Black.copy(alpha = 0.4f)
            )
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
                brush = if (post.isTrending) {
                    Brush.linearGradient(
                        colors = listOf(
                            Color.Yellow.copy(alpha = 0.4f),
                            Color(0xFFFF9800).copy(alpha = 0.3f)
                        )
                    )
                } else {
                    Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.08f),
                            Color.White.copy(alpha = 0.04f)
                        )
                    )
                },
                shape = RoundedCornerShape(24.dp)
            )
            .clickable(onClick = onPostClick)
            .padding(20.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Author Row
            AuthorRow(post = post)
            
            // Content
            if (post.content.isNotEmpty()) {
                Text(
                    text = post.content,
                    color = Color.White,
                    fontSize = 15.sp,
                    lineHeight = 19.sp
                )
            }
            
            // Hashtags
            if (post.parsedTags.isNotEmpty()) {
                HashtagsView(
                    tags = post.parsedTags,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            
            // Movie Card
            post.movieData?.let { movieData ->
                MovieCard(movieData = movieData)
            }
            
            // Media
            post.mediaURL?.let { mediaUrl ->
                MediaContent(
                    mediaUrl = mediaUrl,
                    mediaType = post.mediaType
                )
            }
            
            // Divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color.White.copy(alpha = 0.1f))
            )
            
            // Interactions
            InteractionRow(
                post = post,
                onLikeToggle = onLikeToggle,
                onShareToggle = { sharePost(context, post) }
            )
        }
    }
}

@Composable
private fun AuthorRow(post: Post) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Avatar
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
                .size(56.dp)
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
                    .size(50.dp)
                    .clip(CircleShape)
                    .align(Alignment.Center),
                contentScale = ContentScale.Crop
            )
        }
        
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = post.user.username ?: "Unknown",
                fontSize = 17.sp,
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
                
                // Mood icon
                post.mood?.let { mood ->
                    Box(
                        modifier = Modifier
                            .size(3.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.15f))
                    )
                    
                    MoodIcon(mood = mood, size = 11.dp)
                }
            }
        }
    }
}

@Composable
private fun MovieCard(movieData: tn.esprit.MOVIQ.Models.Community.MovieData) {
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

@Composable
private fun MediaContent(
    mediaUrl: String,
    mediaType: MediaType?
) {
    when (mediaType) {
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
                height = 200.dp,
                autoPlay = true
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

@Composable
private fun InteractionRow(
    post: Post,
    onLikeToggle: () -> Unit,
    onShareToggle: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(30.dp)
    ) {
        // Like button
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable(onClick = onLikeToggle)
        ) {
            Icon(
                imageVector = if (post.isLiked == true) {
                    Icons.Filled.Favorite
                } else {
                    Icons.Outlined.FavoriteBorder
                },
                contentDescription = "Like",
                modifier = Modifier.size(20.dp),
                tint = if (post.isLiked == true) {
                    MoviqColors.PurpleGradientStart
                } else {
                    Color.White.copy(alpha = 0.7f)
                }
            )
            
            if (post.likesCount > 0) {
                Text(
                    text = formatCount(post.likesCount),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }
        
        // Comment
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.ChatBubbleOutline,
                contentDescription = "Comments",
                modifier = Modifier.size(20.dp),
                tint = Color.White.copy(alpha = 0.7f)
            )
            
            if (post.commentsCount > 0) {
                Text(
                    text = formatCount(post.commentsCount),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }
        
        // Share
        Icon(
            imageVector = Icons.Default.Send,
            contentDescription = "Share",
            modifier = Modifier
                .size(20.dp)
                .clickable(onClick = onShareToggle),
            tint = Color.White.copy(alpha = 0.7f)
        )
        
        Spacer(modifier = Modifier.weight(1f))
        
        // Bookmark
        Icon(
            imageVector = Icons.Outlined.Bookmark,
            contentDescription = "Bookmark",
            modifier = Modifier.size(22.dp),
            tint = Color.White.copy(alpha = 0.8f)
        )
    }
}

private fun formatDate(date: Date): String {
    val formatter = SimpleDateFormat("HH:mm", Locale.getDefault())
    return formatter.format(date)
}

private fun formatCount(count: Int): String {
    return if (count >= 1000) {
        String.format("%.1fk", count / 1000.0)
    } else {
        count.toString()
    }
}

private fun sharePost(context: Context, post: Post) {
    val shareText = buildString {
        // Post content
        appendLine(post.content)
        appendLine()
        
        // Add hashtags
        if (post.parsedTags.isNotEmpty()) {
            appendLine(post.parsedTags.joinToString(" ") { "#$it" })
            appendLine()
        }
        
        // Add movie info if available
        post.movieData?.let { movie ->
            appendLine("🎬 ${movie.title}")
            if (movie.genres.isNotEmpty()) {
                appendLine("Genre: ${movie.genres.joinToString(", ")}")
            }
            appendLine()
        }
        
        // Add author info
        appendLine("Shared from MOVIQ by @${post.user.username ?: "user"}")
        
        // Add media URL if available
        post.mediaURL?.let { 
            appendLine()
            appendLine("Media: $it")
        }
    }
    
    val sendIntent = Intent().apply {
        action = Intent.ACTION_SEND
        
        // If there's media, try to include it
        if (post.mediaURL != null) {
            type = when (post.mediaType) {
                MediaType.IMAGE, MediaType.GIF -> "image/*"
                MediaType.VIDEO -> "video/*"
                else -> "text/plain"
            }
            // Note: For remote URLs, we're sharing the text with URL
            // For actual media sharing, we'd need to download and cache locally
            putExtra(Intent.EXTRA_TEXT, shareText)
        } else {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        
        // Add app branding
        putExtra(Intent.EXTRA_TITLE, "Share from MOVIQ")
    }
    
    val shareIntent = Intent.createChooser(sendIntent, "Share post via")
    context.startActivity(shareIntent)
}
