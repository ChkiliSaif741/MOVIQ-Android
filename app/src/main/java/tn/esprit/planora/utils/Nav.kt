package tn.esprit.gamerapp.utils


import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import tn.esprit.planora.R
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
fun CustomTopAppBar(title: String) {

    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Purple,
        ),
        title = { Text(title, color = Color.White) },
        actions = {
            Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = Color.White)

        }
    )

}

@Preview
@Composable
fun PreviewTopBar(){
    CustomTopAppBar("Planora")
}

@Preview
@Composable
fun PreviewNavBar(){
    CustomBottomNavigationBar(rememberNavController()) { }
}