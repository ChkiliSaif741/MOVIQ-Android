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
import tn.esprit.MOVIQ.R

// MARK: - Model
class MyNavItem(val icon: ImageVector, val title: String, val route: String)

private val allNavigationItems = listOf(
    MyNavItem(Icons.Outlined.Home, "Home", "home"),
    MyNavItem(Icons.Outlined.Search, "Discover", "Discover"),
    MyNavItem(Icons.Outlined.People, "Community", "Community"),
    MyNavItem(Icons.Outlined.Games, "Games", "Games"),
    MyNavItem(Icons.Outlined.AccountCircle, "Profile", "profile")
)

// En mode démo, seuls les onglets terminés sont affichés
val bottomNavigationItems = if (DemoBackend.ENABLED)
    allNavigationItems.filter { it.route == "home" || it.route == "profile" }
else allNavigationItems

// MARK: - Custom Bottom Navigation Bar
@Composable
fun CustomBottomNavigationBar(
    navController: NavController,
    onTitleChange: (String) -> Unit
) {
    val currentRoute = navController.currentBackStackEntryFlow.collectAsState(null).value?.destination?.route

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        // Fond plus opaque et sans ombre : une ombre sous une surface translucide laissait voir un rectangle
        color = Color(0xFF1B1035).copy(alpha = 0.72f),
        shape = RoundedCornerShape(24.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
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

// MARK: - Custom Top App Bar
@Composable
fun CustomTopAppBar(navController: NavController) {
    var showMenu by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.45f))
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
                Box(
                    modifier = Modifier
                        .background(Color.White, shape = RoundedCornerShape(10.dp))
                        .shadow(4.dp)
                ) {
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
                        // Redirige vers l’écran de login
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
