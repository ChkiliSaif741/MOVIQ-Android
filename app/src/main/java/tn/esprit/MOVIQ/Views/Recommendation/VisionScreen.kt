package tn.esprit.MOVIQ.Views.Recommendation

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import tn.esprit.MOVIQ.Models.Movie
import tn.esprit.MOVIQ.ModelViews.Recommendation.VisionViewModel
import tn.esprit.MOVIQ.Views.shared.AnimatedBackground

@Composable
fun VisionScreen(
    navController: NavController,
    viewModel: VisionViewModel = VisionViewModel()
) {
    val selectedImage by viewModel.selectedImage.collectAsState()
    val selectedAnalysisType by viewModel.analysisType.collectAsState()
    val suggestedMovies by viewModel.suggestedMovies.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val confidence by viewModel.confidence.collectAsState()
    val mood by viewModel.mood.collectAsState()
    val analysisText by viewModel.analysisText.collectAsState()
    val detectedItems by viewModel.detectedItems.collectAsState()
    
    val context = LocalContext.current
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            try {
                val bitmap = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                    val source = android.graphics.ImageDecoder.createSource(context.contentResolver, it)
                    android.graphics.ImageDecoder.decodeBitmap(source)
                } else {
                    android.provider.MediaStore.Images.Media.getBitmap(context.contentResolver, it)
                }
                viewModel.analyzeImage(bitmap)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    val analysisTypes = listOf("ambiance", "actor", "movie")
    
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Animated background
        AnimatedBackground()
        
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Header
            item {
                VisionHeader(navController)
            }
            
            // Image Upload Section
            item {
                ImageUploadSection(
                    selectedImage = selectedImage,
                    onImageSelected = { galleryLauncher.launch("image/*") }
                )
            }
            
            // Analysis Type Selection
            item {
                AnalysisTypeSelector(
                    selectedType = selectedAnalysisType,
                    onTypeSelected = { viewModel.setAnalysisType(it) }
                )
            }
            
            // Analyze Button
            item {
                Button(
                    onClick = {
                        selectedImage?.let { bitmap ->
                            viewModel.analyzeImage(bitmap)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(horizontal = 20.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF00BCD4)
                    ),
                    enabled = !isLoading && selectedImage != null
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = "Analyser l'image",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
            
            // Error Message
            if (errorMessage != null) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .background(Color.Red.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                            .padding(16.dp)
                    ) {
                        Text(
                            text = errorMessage ?: "",
                            color = Color.Red,
                            fontSize = 14.sp
                        )
                    }
                }
            }
            
            // Analysis Results
            if (confidence > 0) {
                item {
                    VisionAnalysisResults(
                        confidence = confidence,
                        mood = mood,
                        detectedItems = detectedItems,
                        analysisText = analysisText
                    )
                }
            }
            
            // Results
            if (suggestedMovies.isNotEmpty()) {
                item {
                    VisionResults(
                        movies = suggestedMovies,
                        navController = navController
                    )
                }
            }
        }
    }
}

@Composable
private fun VisionHeader(navController: NavController) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        IconButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier.size(40.dp)
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
        
        Column {
            Text(
                text = "Analyse d'image",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "Reconnaissance d'images",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun ImageUploadSection(
    selectedImage: Bitmap?,
    onImageSelected: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (selectedImage != null) "Image sélectionnée" else "Sélectionnez une image",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            
            if (selectedImage != null) {
                Button(
                    onClick = onImageSelected,
                    modifier = Modifier
                        .height(36.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF6B4CE5)
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Changer",
                        modifier = Modifier.size(16.dp),
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Changer",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )
                }
            }
        }
        
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.05f))
                .clickable(onClick = onImageSelected),
            contentAlignment = Alignment.Center
        ) {
            if (selectedImage != null) {
                androidx.compose.material3.Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Image(
                        bitmap = selectedImage.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoCamera,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = Color(0xFF00BCD4)
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text(
                        text = "Appuyez pour sélectionner une image",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun AnalysisTypeSelector(
    selectedType: String,
    onTypeSelected: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Text(
            text = "Type d'analyse",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        
        val types = listOf(
            "ambiance" to "🎨 Ambiance",
            "actor" to "👤 Acteur",
            "movie" to "🎬 Film"
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            types.forEach { (typeValue, typeLabel) ->
                AnalysisTypeChip(
                    label = typeLabel,
                    isSelected = selectedType == typeValue,
                    onClick = { onTypeSelected(typeValue) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun AnalysisTypeChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isSelected)
                    Color(0xFF00BCD4)
                else
                    Color.White.copy(alpha = 0.1f)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )
    }
}

@Composable
private fun VisionAnalysisResults(
    confidence: Int,
    mood: String,
    detectedItems: List<String>,
    analysisText: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Résultats de l'analyse",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        
        // Confidence Score
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Confiance",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.7f)
            )
            
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(8.dp)
                    .padding(horizontal = 12.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.White.copy(alpha = 0.1f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(confidence / 100f)
                        .background(Color(0xFF00BCD4))
                )
            }
            
            Text(
                text = "$confidence%",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF00BCD4)
            )
        }
        
        // Mood
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Ambiance",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.7f)
            )
            
            Text(
                text = mood.replaceFirstChar { it.uppercase() },
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF00BCD4)
            )
        }
        
        // Detected Items
        if (detectedItems.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Éléments détectés",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.7f)
                )
                
                Wrap(
                    modifier = Modifier.fillMaxWidth(),
                    items = detectedItems,
                    spacing = 8.dp
                ) { item ->
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF00BCD4).copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = item,
                            fontSize = 12.sp,
                            color = Color(0xFF00BCD4)
                        )
                    }
                }
            }
        }
        
        // Analysis Text
        if (analysisText.isNotEmpty()) {
            Text(
                text = analysisText,
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.8f),
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
private fun Wrap(
    modifier: Modifier = Modifier,
    items: List<String>,
    spacing: androidx.compose.ui.unit.Dp,
    content: @Composable (String) -> Unit
) {
    var width = 0
    val itemWidths = mutableListOf<Int>()
    
    Column(modifier = modifier) {
        var currentRow = mutableListOf<String>()
        
        items.forEach { item ->
            currentRow.add(item)
        }
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            currentRow.forEach { item ->
                content(item)
            }
        }
    }
}

@Composable
private fun VisionResults(
    movies: List<Movie>,
    navController: NavController
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Text(
            text = "Films recommandés",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(movies) { movie ->
                MovieCard(
                    movie = movie,
                    onClick = {
                        navController.navigate("movieDetail/${movie.id}")
                    }
                )
            }
        }
    }
}
