package tn.esprit.gamerapp.utils


import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import tn.esprit.planora.ModelViews.onLogoutClick
import tn.esprit.planora.R
import tn.esprit.planora.services.AuthService
import tn.esprit.planora.ui.theme.Purple


class MyNavItem(val icon: ImageVector, val title: String, val route: String)

val bottomNavigationItems = listOf(
    MyNavItem(Icons.Outlined.Home, "Home", "home"),
    MyNavItem(Icons.Outlined.ShoppingCart, "Store", "home"),
    MyNavItem(Icons.Outlined.AccountCircle, "Profile", "home")
)

@Composable
fun CustomBottomNavigationBar(navController: NavHostController, onPageChange: (text: String) -> Unit) {

    val currentDestination = navController.currentBackStackEntryAsState().value?.destination

    NavigationBar(containerColor = Purple) {
        bottomNavigationItems.forEachIndexed { index, item ->
            NavigationBarItem(
                selected = currentDestination?.route == item.route,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.startDestinationId)
                        launchSingleTop = true
                        onPageChange(item.title)
                    }
                },
                icon = { Icon(item.icon, contentDescription = item.title) },
                label = { Text(item.title) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.White,
                    unselectedIconColor = Color.Black,
                    selectedTextColor = Color.White,
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomTopAppBar(navController: NavHostController) {
    var expanded by remember { mutableStateOf(false) }
    var showAlert by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val authService = remember { AuthService() }
    
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Purple,
        ),
        title = { Text("Planora", color = Color.White) },
        actions = {
            Box {
                IconButton(onClick = {
                    expanded = !expanded
                }) {
                    Icon(imageVector = Icons.Filled.MoreVert, contentDescription = "", tint = Color.White)
                }

                DropdownMenu(expanded, onDismissRequest = { expanded = false }) {
                    DropdownMenuItem(
                        text = { Text("Logout") },
                        onClick = { 
                            expanded = false
                            showAlert = true
                        }
                    )
                }

                if (showAlert) {
                    AlertDialog(
                        title = { Text("Logout") },
                        text = { Text("Are you sure you want to logout?") },
                        onDismissRequest = {
                            showAlert = false
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                showAlert = false
                                onLogoutClick(navController, scope, authService)
                            }) {
                                Text("Yes")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = {
                                showAlert = false
                            }) {
                                Text("No")
                            }
                        })
                }
            }

        }
    )
}

@Preview
@Composable
fun PreviewTopBar(){
    CustomTopAppBar(rememberNavController())
}

@Preview
@Composable
fun PreviewNavBar(){
    CustomBottomNavigationBar(rememberNavController()) { }
}