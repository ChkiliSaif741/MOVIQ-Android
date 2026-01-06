package tn.esprit.MOVIQ.Views.gamification

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import tn.esprit.MOVIQ.ModelViews.gamification.GamificationViewModel
import tn.esprit.MOVIQ.Models.gamification.Badge

import androidx.compose.ui.graphics.Brush

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BadgeSelectionScreen(
    onBack: () -> Unit,
    viewModel: GamificationViewModel = viewModel()
) {
    LaunchedEffect(Unit) { viewModel.loadData() }

    // User's owned badge IDs
    val ownedBadgeIds = remember(viewModel.profile) {
        viewModel.profile?.badges?.map { it.id }?.toSet() ?: emptySet()
    }
    
    val equippedBadgeId = viewModel.profile?.equippedBadge?.id

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color.Black,
                        Color(0xFF3B0A45),
                        Color(0xFF4B0082)
                    )
                )
            )
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Select Badge", color = Color.White) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            },
            containerColor = Color.Transparent
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
            ) {
                if (viewModel.isLoading) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFFB86BFF))
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(viewModel.allBadges) { badge ->
                            val isOwned = badge.id in ownedBadgeIds
                            val isEquipped = badge.id == equippedBadgeId
                            
                            BadgeItem(
                                badge = badge,
                                isOwned = isOwned,
                                isEquipped = isEquipped,
                                onClick = {
                                    if (isOwned && !isEquipped) {
                                        viewModel.equipBadge(badge.id)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BadgeItem(badge: Badge, isOwned: Boolean, isEquipped: Boolean, onClick: () -> Unit) {
    val borderColor = if (isEquipped) Color(0xFF4CAF50) else if (isOwned) Color.Gray else Color.Transparent
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF1E1E1E))
            .border(if (isEquipped) 2.dp else 0.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable(enabled = isOwned) { onClick() }
            .padding(12.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(64.dp)
        ) {
            // Icon
            if (badge.iconUrl.startsWith("http")) {
                AsyncImage(
                    model = badge.iconUrl,
                    contentDescription = null,
                    modifier = Modifier.size(56.dp).clip(CircleShape).then(if (!isOwned) Modifier.alpha(0.3f) else Modifier)
                )
            } else {
                Text(
                    text = badge.iconUrl,
                    fontSize = 40.sp,
                    color = if (isOwned) Color.Unspecified else Color.White.copy(alpha = 0.2f)
                )
            }
            
            // Overlays
            if (!isOwned) {
                 Icon(Icons.Default.Lock, contentDescription = null, tint = Color.White.copy(alpha = 0.5f))
            }
            if (isEquipped) {
                 Box(
                     modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(24.dp)
                        .background(Color(0xFF4CAF50), CircleShape)
                        .padding(2.dp)
                 ) {
                     Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.fillMaxSize())
                 }
            }
        }
        
        Spacer(Modifier.height(8.dp))
        
        Text(
            text = badge.name,
            color = if (isOwned) Color.White else Color.Gray,
            fontSize = 12.sp,
            fontWeight = if (isEquipped) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1
        )
    }
}
