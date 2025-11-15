# Guide d'intégration des Recommandations dans MainActivity

## Étape 1: Importer les dépendances

Assurez-vous que `build.gradle.kts` contient:

```gradle
dependencies {
    // Ktor
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.cio)
    implementation(libs.ktor.client.content.negotiation)
    implementation("io.ktor:ktor-client-auth:2.3.7")
    implementation(libs.ktor.serialization.gson)
    
    // Coil pour les images
    implementation("io.coil-kt:coil-compose:2.5.0")
    
    // Compose
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.navigation.compose)
    
    // Lifecycle
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.6.1")
}
```

## Étape 2: Intégrer dans MainActivity

### Option A: Navigation séparée (recommandée)

```kotlin
package tn.esprit.MOVIQ

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import io.ktor.client.HttpClient
import tn.esprit.MOVIQ.services.AuthService
import tn.esprit.MOVIQ.utils.HttpClientConfig
import tn.esprit.MOVIQ.Views.RecommendationNavigation
import tn.esprit.MOVIQ.Views.HomeScreen
import tn.esprit.MOVIQ.Views.ProfileScreen
import tn.esprit.MOVIQ.Views.DiscoverScreen

class MainActivity : ComponentActivity() {
    
    private lateinit var authService: AuthService
    private lateinit var httpClient: HttpClient
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialiser les services
        authService = AuthService.getInstance(this)
        httpClient = HttpClientConfig.createHttpClient(authService)
        
        setContent {
            val navController = rememberNavController()
            
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color(0xFF1a1a2e)
            ) {
                NavHost(
                    navController = navController,
                    startDestination = "home"
                ) {
                    composable("home") {
                        HomeScreen(navController)
                    }
                    
                    composable("profile") {
                        ProfileScreen(navController)
                    }
                    
                    composable("discover") {
                        DiscoverScreen(navController)
                    }
                    
                    // Intégrer la navigation des recommandations
                    navigation(
                        startDestination = "recommendation_home",
                        route = "recommendations"
                    ) {
                        addRecommendationNavigation(
                            navController = navController,
                            httpClient = httpClient,
                            authService = authService
                        )
                    }
                }
            }
        }
    }
}
```

### Option B: Écran unique de recommandations

```kotlin
composable("recommendations") {
    RecommendationNavigation(
        navController = navController,
        httpClient = httpClient,
        authService = authService
    )
}
```

## Étape 3: Ajouter les routes de navigation

Dans votre écran principal (HomeScreen), ajoutez les boutons de navigation:

```kotlin
@Composable
fun HomeScreen(navController: NavController) {
    Column {
        // ... autres contenu ...
        
        Button(
            onClick = { navController.navigate("recommendations") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text("Recommandations")
        }
    }
}
```

## Étape 4: Configurer les permissions (si nécessaire)

Pour la vision (image upload), ajoutez à `AndroidManifest.xml`:

```xml
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />
<uses-permission android:name="android.permission.CAMERA" />
```

## Étape 5: Vérifier la configuration du backend

Assurez-vous que le backend est accessible:

```kotlin
// Dans RecommendationService.kt, vérifiez l'URL
private val apiBaseURL = "http://localhost:3000"  // À adapter selon votre config
```

Pour un vrai serveur:
```kotlin
private val apiBaseURL = "https://your-api-domain.com"
```

## Étape 6: Tester l'intégration

1. **Lancer l'application**
2. **Naviguer vers Recommandations**
3. **Vérifier que les données se chargent**:
   - Profil utilisateur
   - Films personnalisés
   - Tendances
   - Statistiques

## Dépannage

### Les données ne se chargent pas

1. Vérifier que le backend est en cours d'exécution
2. Vérifier l'URL du backend dans `RecommendationService.kt`
3. Vérifier que le token d'authentification est valide
4. Vérifier les logs: `println("❌ Error: ...")`

### Erreur de sérialisation

1. Vérifier que les modèles correspondent au backend
2. Vérifier les `@SerialName` pour les champs avec snake_case

### Images ne s'affichent pas

1. Vérifier que Coil est correctement configuré
2. Vérifier les URLs des images
3. Vérifier les permissions de réseau

### Navigation ne fonctionne pas

1. Vérifier que les routes sont correctement définies
2. Vérifier que les arguments sont passés correctement
3. Vérifier les logs de navigation

## Architecture recommandée

```
MainActivity
├── HomeScreen
├── ProfileScreen
├── DiscoverScreen
└── Recommendations (NavGraph)
    ├── RecommendationHomeScreen
    ├── SuggestionScreen
    ├── ChatbotScreen
    ├── VisionScreen
    ├── StatsScreen
    └── MovieDetailScreen
```

## Partage du ViewModel

Le ViewModel est créé une seule fois et partagé entre tous les écrans de recommandations:

```kotlin
// Dans RecommendationNavigation.kt
val factory = ViewModelFactory(httpClient, authService)
val viewModel = ViewModelProvider.create(
    factory = factory,
    modelClass = RecommendationViewModel::class.java
)

// Utilisé dans tous les composables
RecommendationHomeScreen(navController, viewModel)
SuggestionScreen(navController, viewModel)
// etc...
```

## Optimisations

1. **Lazy loading**: Les films se chargent à la demande
2. **Caching**: Les données sont conservées dans le ViewModel
3. **Pagination**: À implémenter pour les listes longues
4. **Offline support**: À implémenter avec Room

## Prochaines étapes

1. Implémenter le sélecteur d'image pour Vision
2. Connecter le chatbot à l'API réelle
3. Ajouter la persistance locale avec Room
4. Implémenter les notifications
5. Ajouter les tests unitaires

## Support

Pour toute question ou problème, consultez:
- `RECOMMENDATION_IMPLEMENTATION.md` - Documentation technique
- Logs de l'application
- Backend API documentation
