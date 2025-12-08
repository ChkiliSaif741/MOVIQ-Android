// ✅ Exemple 1 : Navigation simple depuis n'importe quel écran

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun NavigateToStatsExample(navController: NavController) {
    Button(
        onClick = {
            navController.navigate("stats")
        },
        modifier = Modifier.padding(16.dp)
    ) {
        Icon(
            imageVector = Icons.Default.BarChart,
            contentDescription = "Statistiques"
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text("Voir mes statistiques")
    }
}

// ✅ Exemple 2 : Navigation depuis un menu déroulant
@Composable
fun MenuWithStatsNavigation(navController: NavController) {
    Column {
        TextButton(
            onClick = { navController.navigate("stats") }
        ) {
            Text("📊 Mes Statistiques")
        }
    }
}

// ✅ Exemple 3 : Navigation depuis l'écran Profile
@Composable
fun ProfileStatsButton(navController: NavController) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        onClick = { navController.navigate("stats") }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Icon(Icons.Default.BarChart, contentDescription = null)
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text("Statistiques", style = MaterialTheme.typography.titleMedium)
                Text("Découvrez vos habitudes de visionnage", 
                     style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
