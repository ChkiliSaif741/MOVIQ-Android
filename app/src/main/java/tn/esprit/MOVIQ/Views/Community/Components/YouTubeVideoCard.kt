package tn.esprit.MOVIQ.Views.Community.Components

import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView
import tn.esprit.MOVIQ.services.YouTubeVideoResult
import tn.esprit.MOVIQ.ui.theme.MoviqColors

@Composable
fun YouTubeVideoCard(
    video: YouTubeVideoResult,
    modifier: Modifier = Modifier
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MoviqColors.BackgroundPrimary.copy(alpha = 0.95f),
                        MoviqColors.BackgroundSecondary.copy(alpha = 0.95f)
                    )
                )
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        YouTubePlayerComposable(
            videoId = video.videoId,
            lifecycleOwner = lifecycleOwner,
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(18.dp))
        )

        androidx.compose.material3.Text(
            text = video.title,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )

        androidx.compose.material3.Text(
            text = "by ${video.channelName}",
            color = Color.White.copy(alpha = 0.75f),
            fontSize = 14.sp
        )

        androidx.compose.material3.Text(
            text = video.description,
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 14.sp,
            lineHeight = 18.sp,
            maxLines = 4
        )

        Spacer(modifier = Modifier.height(4.dp))
    }
}

@Composable
fun YouTubePlayerComposable(
    videoId: String,
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val youtubePlayerView = remember {
        YouTubePlayerView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            // Disable automatic initialization - we'll initialize manually
            enableAutomaticInitialization = false
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    // Player automatically resumes
                }
                Lifecycle.Event.ON_PAUSE -> {
                    // Player automatically pauses
                }
                Lifecycle.Event.ON_DESTROY -> {
                    youtubePlayerView.release()
                }
                else -> {}
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)
        lifecycleOwner.lifecycle.addObserver(youtubePlayerView)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            lifecycleOwner.lifecycle.removeObserver(youtubePlayerView)
            youtubePlayerView.release()
        }
    }

    AndroidView(
        factory = {
            youtubePlayerView.apply {
                // Initialize with listener
                initialize(object : AbstractYouTubePlayerListener() {
                    override fun onReady(youTubePlayer: YouTubePlayer) {
                        // Cue video instead of load - requires user to click play
                        // This shows the thumbnail and user must click to start playback
                        youTubePlayer.cueVideo(videoId, 0f)
                    }
                    
                    override fun onError(youTubePlayer: YouTubePlayer, error: com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants.PlayerError) {
                        // Handle errors gracefully
                        android.util.Log.e("YouTubePlayer", "Error playing video: $error")
                    }
                })
            }
        },
        modifier = modifier
    )
}

