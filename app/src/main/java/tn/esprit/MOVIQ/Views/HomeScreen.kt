package tn.esprit.MOVIQ.Views

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import tn.esprit.MOVIQ.ui.theme.previewColor

@Composable
fun HomeScreen(navController: NavController){

}

@Preview(showBackground = true, backgroundColor = previewColor)
@Composable
fun PreviewHomeScreen(){
    HomeScreen(rememberNavController())
}