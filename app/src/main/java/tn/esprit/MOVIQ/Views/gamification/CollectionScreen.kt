package tn.esprit.MOVIQ.Views.gamification

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import tn.esprit.MOVIQ.ModelViews.gamification.GamificationViewModel
import tn.esprit.MOVIQ.Models.gamification.Card

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollectionScreen(
    onBack: () -> Unit,
    viewModel: GamificationViewModel = viewModel()
) {
    LaunchedEffect(Unit) { viewModel.loadData() }

    // User's owned card IDs
    val ownedCardIds = remember(viewModel.profile) {
        viewModel.profile?.collectionCards?.map { it.cardId }?.toSet() ?: emptySet()
    }

    // Selected card for dialog
    var selectedCard by remember { mutableStateOf<Card?>(null) }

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
                    title = { Text("My Collection", color = Color.White) },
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
                // Summary Stats
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${ownedCardIds.size} / ${viewModel.allCards.size} Cards Collected",
                        color = Color.Gray
                    )
                }

                if (viewModel.isLoading) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFFB86BFF))
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 100.dp),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(viewModel.allCards) { card ->
                            val isOwned = card.id in ownedCardIds
                            CardItem(card = card, isOwned = isOwned, onClick = {
                                if (isOwned) selectedCard = card
                            })
                        }
                    }
                }
            }
        }
    }

    if (selectedCard != null) {
        CardDetailDialog(card = selectedCard!!, onDismiss = { selectedCard = null })
    }
}

@Composable
fun CardItem(card: Card, isOwned: Boolean, onClick: () -> Unit) {
    val rarityColor = getRarityColor(card.rarity)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(enabled = isOwned) { onClick() }
    ) {
        Box(
            modifier = Modifier
                .aspectRatio(0.67f) // Poster ratio
                .clip(RoundedCornerShape(8.dp))
                .background(if (isOwned) Color.Transparent else Color(0xFF2A2A2A))
                .border(
                    width = if (isOwned) 2.dp else 0.dp,
                    color = if (isOwned) rarityColor else Color.Transparent,
                    shape = RoundedCornerShape(8.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isOwned) {
                AsyncImage(
                    model = card.imageUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    error = androidx.compose.ui.res.painterResource(android.R.drawable.ic_menu_gallery)
                )
            } else {
                Text("?", color = Color.Gray, fontSize = 32.sp, fontWeight = FontWeight.Bold)
            }
        }
        
        Spacer(Modifier.height(8.dp))
        
        Text(
            text = if (isOwned) card.title else "???",
            color = if (isOwned) Color.White else Color.Gray,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

@Composable
fun CardDetailDialog(card: Card, onDismiss: () -> Unit) {
    val rarityColor = getRarityColor(card.rarity)

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF1A1A1A))
                .border(2.dp, rarityColor, RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Text(
                    text = card.rarity,
                    color = rarityColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                
                Spacer(Modifier.height(16.dp))

                // Image
                AsyncImage(
                    model = card.imageUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.7f)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop,
                    error = androidx.compose.ui.res.painterResource(android.R.drawable.ic_menu_gallery)
                )

                Spacer(Modifier.height(16.dp))

                Text(
                    text = card.title,
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "Collection Set",
                    color = Color.Gray,
                    fontSize = 12.sp
                )
                 Text(
                    text = card.collectionSetId.uppercase().replace("_", " "),
                    color = Color.White,
                    fontSize = 14.sp
                )
            }
        }
    }
}

fun getRarityColor(rarity: String): Color {
    return when (rarity) {
        "COMMON" -> Color(0xFFB0BEC5)
        "RARE" -> Color(0xFF42A5F5)
        "EPIC" -> Color(0xFFAA00FF)
        "LEGENDARY" -> Color(0xFFFFD700)
        else -> Color.White
    }
}
