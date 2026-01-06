package tn.esprit.MOVIQ.Views

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import kotlinx.coroutines.launch
import tn.esprit.MOVIQ.ModelViews.AppViewModel
import tn.esprit.MOVIQ.R
import tn.esprit.MOVIQ.ui.theme.PrimaryPurple
import tn.esprit.MOVIQ.utils.KtorConfig

import tn.esprit.MOVIQ.ModelViews.gamification.GamificationViewModel

@Composable
fun ProfileScreen(
    navController: NavController,
    appViewModel: AppViewModel,
    gamificationViewModel: GamificationViewModel // Inject GamificationViewModel
) {
    val scope = rememberCoroutineScope()
    var isLoggingOut by remember { mutableStateOf(false) }
    
    val userProfile = appViewModel.userProfile
    
    // Load gamification data
    LaunchedEffect(Unit) {
        if (gamificationViewModel.profile == null) {
            gamificationViewModel.loadData()
        }
    }
    val gamificationProfile = gamificationViewModel.profile

    Box(modifier = Modifier.fillMaxSize()) {

        // 🌫️ Voile pour lisibilité
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.45f),
                            PrimaryPurple.copy(alpha = 0.25f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(60.dp))

            // 👤 Avatar + Nom
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = 30.dp)
            ) {
                // Avatar avec halo violet
                Box(contentAlignment = Alignment.Center) {
                    // Halo violet (effet de bordure dégradée)
                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.sweepGradient(
                                    colors = listOf(
                                        Color(0xFFAA00FF),
                                        Color(0xFFFF00FF),
                                        Color(0xFFAA00FF)
                                    )
                                )
                            )
                            .blur(15.dp)
                    )

                    val avatarUrl = userProfile?.avatar?.let {
                        "${KtorConfig.BASE_URL}/uploads/$it"
                    } ?: "https://avatar.iran.liara.run/public/${if (userProfile?.gender == "girl") "girl" else "boy"}?username=${userProfile?.username}"

                    Image(
                        painter = rememberAsyncImagePainter(model = avatarUrl),
                        contentDescription = "Profile Avatar",
                        modifier = Modifier
                            .size(140.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Username
                Text(
                    text = userProfile?.username ?: "User",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                // 🏅 Equipped Badge (New Addition)
                gamificationProfile?.equippedBadge?.let { badge ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (badge.iconUrl.startsWith("http")) {
                            Image(
                                painter = rememberAsyncImagePainter(model = badge.iconUrl),
                                contentDescription = "Badge Icon",
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                            )
                        } else {
                            Text(
                                text = badge.iconUrl,
                                fontSize = 24.sp,
                                modifier = Modifier.padding(end = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = badge.name,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White
                        )
                        
                        // Level Indicator
                        gamificationProfile?.stats?.level?.let { level ->
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "•  Level $level",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Email
                Text(
                    text = userProfile?.email ?: "",
                    fontSize = 16.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }

            // ✏️ Bouton Éditer le profil
            Button(
                onClick = {
                    navController.navigate("edit-profile")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(25.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF0080FF).copy(alpha = 0.8f),
                                    PrimaryPurple.copy(alpha = 0.7f)
                                )
                            ),
                            shape = RoundedCornerShape(25.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Edit Profile",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 💬 Bio
            userProfile?.bio?.let { bio ->
                Text(
                    text = "$bio",
                    fontSize = 14.sp,
                    fontStyle = FontStyle.Italic,
                    color = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.padding(horizontal = 16.dp),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))
            }

            // 📋 Informations utilisateur
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassInfoCard(
                    icon = "person",
                    label = "Username",
                    value = userProfile?.username ?: "-"
                )

                GlassInfoCard(
                    icon = "email",
                    label = "Email",
                    value = userProfile?.email ?: "-"
                )

                userProfile?.gender?.let {
                    GlassInfoCard(
                        icon = "wc",
                        label = "Gender",
                        value = if (it == "boy") "Male" else "Female"
                    )
                }

                userProfile?.dateOfBirth?.let {
                    GlassInfoCard(
                        icon = "calendar",
                        label = "Date of Birth",
                        value = it.split("T")[0]
                    )
                }

                userProfile?.bio?.let {
                    GlassInfoCard(
                        icon = "quote",
                        label = "Bio",
                        value = it
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            // 🎬 Preferences & Settings
            Text(
                text = "Preferences & Settings",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 📊 Stats Card - NOUVEAU
                GlassInfoCard(
                    icon = "bar_chart",
                    label = "My Statistics",
                    value = "View details",
                    onClick = {
                        navController.navigate("stats")
                    }
                )

                // 🏆 Achievements
                GlassInfoCard(
                    icon = "award",
                    label = "Achievements",
                    value = "View all",
                    onClick = {
                        navController.navigate("achievements")
                    }
                )

                // 🃏 Collection
                GlassInfoCard(
                    icon = "cards",
                    label = "My Collection",
                    value = "View cards",
                    onClick = {
                        navController.navigate("collection")
                    }
                )

                // 🛡️ Badges
                GlassInfoCard(
                    icon = "shield",
                    label = "My Badges",
                    value = "Equip badge",
                    onClick = {
                        navController.navigate("badges")
                    }
                )
                
                // Followed Actors Card
                GlassInfoCard(
                    icon = "person",
                    label = "Followed Actors",
                    value = "View all",
                    onClick = {
                        navController.navigate("followedActors")
                    }
                )
                
                userProfile?.country?.let {
                    GlassInfoCard(
                        icon = "flag",
                        label = "Country",
                        value = it
                    )
                }

                userProfile?.favoriteGenres?.let { genres ->
                    if (genres.isNotEmpty()) {
                        GlassInfoCard(
                            icon = "movie",
                            label = "Favorite Genres",
                            value = genres.joinToString(" • ")
                        )
                    }
                }

                userProfile?.preferredLanguages?.let { languages ->
                    if (languages.isNotEmpty()) {
                        GlassInfoCard(
                            icon = "language",
                            label = "Preferred Languages",
                            value = languages.joinToString(" • ")
                        )
                    }
                }

                userProfile?.watchFrequency?.let {
                    GlassInfoCard(
                        icon = "tv",
                        label = "Watch Frequency",
                        value = it
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            // 🚪 Logout
            Button(
                onClick = {
                    scope.launch {
                        isLoggingOut = true
                        
                        // Logout (includes clearing Remember Me credentials)
                        appViewModel.logout()
                        
                        navController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                        isLoggingOut = false
                    }
                },
                enabled = !isLoggingOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(25.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Red.copy(alpha = 0.8f),
                                    Color.Red.copy(alpha = 0.6f)
                                )
                            ),
                            shape = RoundedCornerShape(25.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isLoggingOut) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Color.White
                        )
                    } else {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Log out",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(50.dp))
        }
    }
}

// MARK: - Carte d'information translucide (Glass Effect)
@Composable
fun GlassInfoCard(
    icon: String,
    label: String,
    value: String,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.1f))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icon with glass background
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = getIconEmoji(icon),
                fontSize = 20.sp,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.6f)
            )
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

// Helper function to get emoji icons
fun getIconEmoji(icon: String): String {
    return when (icon) {
        "person" -> "👤"
        "email" -> "✉️"
        "wc" -> "⚧"
        "calendar" -> "📅"
        "quote" -> "💬"
        "flag" -> "🏁"
        "movie" -> "🎬"
        "language" -> "🌐"
        "tv" -> "📺"
        "award" -> "🏆"
        "cards" -> "🃏"
        "shield" -> "🛡️"
        "bar_chart" -> "📊"
        else -> "ℹ️"
    }
}
