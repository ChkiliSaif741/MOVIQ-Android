package tn.esprit.MOVIQ.utils

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Games
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.launch

// MARK: - Model
class MyNavItem(val icon: ImageVector, val title: String, val route: String)

val bottomNavigationItems = listOf(
    MyNavItem(Icons.Outlined.Home, "Home", "home"),
    MyNavItem(Icons.Outlined.Search, "Discover", "Discover"),
    MyNavItem(Icons.Outlined.People, "Community", "Community"),
    MyNavItem(Icons.Outlined.Games, "Games", "Games"),
    MyNavItem(Icons.Outlined.AccountCircle, "Profile", "profile")
)

@Composable
fun CustomBottomNavigationBar(
    navController: NavController,
    onTitleChange: (String) -> Unit
) {
    val currentRoute =
        navController.currentBackStackEntryFlow.collectAsState(null).value?.destination?.route

Surface(
    modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 8.dp, vertical = 8.dp)
        .shadow(8.dp, RoundedCornerShape(24.dp))
        .padding(bottom = 16.dp), // <-- Correction
    color = Color.White.copy(alpha = 0.15f),
    shape = RoundedCornerShape(24.dp)
) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            bottomNavigationItems.forEach { item ->
                val selected = currentRoute == item.route

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            onTitleChange(item.title)
                            if (currentRoute != item.route) {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        item.icon,
                        contentDescription = item.title,
                        tint = if (selected) Color.White else Color.Gray.copy(alpha = 0.8f),
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = item.title,
                        fontSize = 11.sp,
                        color = if (selected) Color.White else Color.Gray.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

@Composable
fun CustomTopAppBar(navController: NavController) {
    var showMenu by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.45f)) // PAS DE GRADIENT, NORMAL
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "MOVIQ",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
            )
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = { showMenu = !showMenu }) {
                Icon(
                    Icons.Default.Menu,
                    contentDescription = "Menu",
                    tint = Color.White
                )
            }
        }

        AnimatedVisibility(
            visible = showMenu,
            enter = androidx.compose.animation.fadeIn(tween(250)),
            exit = androidx.compose.animation.fadeOut(tween(250))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .align(Alignment.TopEnd),
                horizontalAlignment = Alignment.End
            ) {
                Spacer(modifier = Modifier.height(60.dp))
                Column(
                    modifier = Modifier
                        .background(Color.White, shape = RoundedCornerShape(10.dp))
                        .shadow(4.dp)
                ) {
                    // Bouton Statistiques
                    TextButton(
                        onClick = {
                            navController.navigate("stats")
                            showMenu = false
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Text(text = "📊 Statistiques", color = Color.Black)
                    }
                    
                    Divider()
                    
                    // Bouton Logout
                    TextButton(
                        onClick = {
                            showLogoutDialog = true
                            showMenu = false
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Text(text = "Logout", color = Color.Black)
                    }
                }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Logout") },
            text = { Text("Are you sure you want to logout?") },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutDialog = false
                    scope.launch {
                        navController.navigate("login") {
                            popUpTo("home") { inclusive = true }
                        }
                    }
                }) {
                    Text("Yes", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("No")
                }
            }
        )
    }
}
