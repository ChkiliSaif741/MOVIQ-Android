# Implémentation des Recommandations - Android

## Vue d'ensemble

Cette implémentation Android reproduit exactement la fonctionnalité de recommandations iOS avec le même backend NestJS.

## Architecture

### 1. Modèles de données (`Models/Movie.kt`)
- `Movie` - Modèle principal des films avec tous les champs TMDB
- `CastMember` - Acteurs avec photos de profil
- `UserProfile` - Profil utilisateur avec genres préférés
- `ViewingStatistics` - Statistiques de visionnage
- `QuickSuggestion` - Suggestion rapide avec raison
- `ChatMessage` - Messages pour le chatbot
- Et autres modèles de support

### 2. Service de recommandations (`services/RecommendationService.kt`)
Service singleton qui gère tous les appels API:

**Endpoints principaux:**
- `getPersonalizedRecommendations()` - Recommandations personnalisées
- `getTrendingMovies()` - Films tendance
- `getQuickSuggestion()` - Suggestion rapide
- `getUserProfile()` - Profil utilisateur
- `getViewingStatistics()` - Statistiques
- `getSimilarMovies()` - Films similaires
- `getMovieDetails()` - Détails d'un film
- `analyzeImage()` - Analyse d'image pour vision

### 3. ViewModel (`ModelViews/RecommendationViewModel.kt`)
Gère l'état de l'application avec Kotlin Flow:

**StateFlow:**
- `recommendations` - Films recommandés
- `personalizedMovies` - Films personnalisés
- `trendingMovies` - Films tendance
- `viewingStats` - Statistiques
- `userProfile` - Profil utilisateur
- `isLoading`, `isTrendingLoading`, `isPersonalizedLoading` - États de chargement

**Méthodes:**
- `getRecommendations()` - Charge les recommandations
- `getQuickSuggestion()` - Charge une suggestion
- `getUserProfile()` - Charge le profil
- `getPersonalizedRecommendations()` - Charge les films personnalisés
- `getTrendingMovies()` - Charge les tendances
- `addMovieReview()` - Ajoute un avis

### 4. Écrans (Views/)

#### RecommendationHomeScreen
Écran principal avec:
- En-tête avec icône sparkles
- Section "Pour vous" avec films personnalisés
- Boutons d'action rapide (4 cartes)
- Statistiques rapides (3 KPIs)
- Catégories populaires
- Tendances actuelles

#### SuggestionScreen
- Sélection d'humeur (6 options)
- Sélection de durée (5 options)
- Affichage de la suggestion avec détails

#### StatsScreen
- Statistiques principales (films, heures, note, streak)
- Genre préféré
- Humeur dominante
- Répartition par genre
- Tendance d'humeur (graphique)

#### ChatbotScreen
- Interface de chat
- Messages utilisateur et bot
- Champ de saisie avec envoi

#### VisionScreen
- Upload d'image
- Sélection du type d'analyse (ambiance, acteur, film)
- Affichage des résultats

#### MovieDetailScreen
- En-tête avec backdrop et poster
- Titre, note, durée, genres
- 3 onglets: Synopsis, Casting, Similaires
- Affichage du casting avec photos
- Films similaires

## Intégration avec le Backend

### Configuration
```kotlin
// Dans MainActivity ou Application
val authService = AuthService.getInstance(context)
val httpClient = HttpClientConfig.createHttpClient(authService)
val factory = ViewModelFactory(httpClient, authService)
val viewModel = ViewModelProvider(this, factory).get(RecommendationViewModel::class.java)
```

### Endpoints utilisés
- `GET /api/users/me` - Profil utilisateur
- `GET /api/recommendations/personalized/advanced` - Recommandations personnalisées
- `GET /api/recommendations/movies/trending` - Tendances
- `GET /api/recommendations/users/me/statistics` - Statistiques
- `GET /api/recommendations/users/me/taste-profile` - Profil de goût
- `GET /api/recommendations/similar/:movieId` - Films similaires
- `GET /api/recommendations/details/:movieId` - Détails du film
- `POST /api/recommendations/quick` - Suggestion rapide
- `POST /api/vision/analyze` - Analyse d'image

### Authentification
Tous les appels incluent le token Bearer:
```
Authorization: Bearer {token}
```

## Design et UI

### Couleurs
- Fond: Gradient bleu-noir (`#1a1a2e` → `#0f3460`)
- Primaire: Violet (`#6B4CE5`)
- Accent: Cyan (`#00BCD4`)
- Succès: Vert (`#4CAF50`)
- Attention: Orange (`#FF6F00`)

### Composants réutilisables
- `MovieCard` - Carte de film avec poster, titre, genres, note
- `StatCard` - Carte de statistique
- `QuickActionCard` - Bouton d'action rapide
- `MoodChip` / `DurationChip` - Chips sélectionnables
- `CastMemberItem` - Affichage d'acteur

### Animations
- Transitions fluides entre écrans
- Chargement avec `CircularProgressIndicator`
- Scroll automatique dans le chat

## État de chargement

Chaque écran gère les états:
- **Chargement**: `CircularProgressIndicator`
- **Vide**: Placeholders avec shimmer
- **Erreur**: Message d'erreur affichable
- **Succès**: Affichage des données

## Flux de données

1. **Au lancement**:
   - `getUserProfile()` → Récupère profil + genres
   - `getViewingStatistics()` → Récupère stats
   - `getTrendingMovies()` → Récupère tendances
   - `getPersonalizedRecommendations()` → Récupère recommandations

2. **Suggestion rapide**:
   - Utilisateur sélectionne mood + durée
   - `getQuickSuggestion(mood, duration)` → Appel API
   - Affichage du film suggéré

3. **Détails du film**:
   - `getMovieDetails(movieId)` → Récupère détails
   - `getSimilarMovies(movieId)` → Récupère similaires
   - Affichage dans onglets

4. **Analyse d'image**:
   - Utilisateur sélectionne image + type
   - `analyzeImage(base64, type)` → Appel API
   - Affichage des films recommandés

## Prochaines étapes

1. **Intégration du sélecteur d'image**:
   - Utiliser `ActivityResultContracts.PickVisualMedia`
   - Convertir en base64 pour l'API

2. **Intégration du chatbot**:
   - Connecter à l'endpoint `/api/chatbot`
   - Gérer les suggestions de films du bot

3. **Persistance locale**:
   - Room database pour cache
   - Historique des suggestions

4. **Notifications**:
   - Notifications pour nouvelles recommandations
   - Rappels de visionnage

5. **Tests**:
   - Tests unitaires pour le ViewModel
   - Tests d'intégration pour le service
   - Tests UI avec Compose

## Dépendances

```gradle
// Ktor
implementation(libs.ktor.client.core)
implementation(libs.ktor.client.cio)
implementation(libs.ktor.client.content.negotiation)
implementation(libs.ktor.serialization.gson)

// Coil pour les images
implementation("io.coil-kt:coil-compose:2.5.0")

// Compose
implementation(libs.androidx.compose.ui)
implementation(libs.androidx.compose.material3)
implementation(libs.androidx.navigation.compose)
```

## Fichiers créés

```
Models/
  └── Movie.kt (modèles de données)

Services/
  └── RecommendationService.kt (service API)

ModelViews/
  └── RecommendationViewModel.kt (ViewModel)

Views/
  ├── RecommendationHomeScreen.kt (écran principal)
  ├── SuggestionScreen.kt (suggestions)
  ├── StatsScreen.kt (statistiques)
  ├── ChatbotScreen.kt (chatbot)
  ├── VisionScreen.kt (analyse d'image)
  └── MovieDetailScreen.kt (détails du film)

Utils/
  ├── ViewModelFactory.kt (factory)
  └── HttpClientConfig.kt (configuration Ktor)
```

## Notes importantes

1. **Sérialisation**: Utilise Gson via Ktor pour la sérialisation JSON
2. **Coroutines**: Tous les appels API utilisent `withContext(Dispatchers.IO)`
3. **StateFlow**: Utilisé pour la réactivité avec Compose
4. **Navigation**: Utilise `NavController` pour naviguer entre écrans
5. **Images**: Coil pour le chargement asynchrone avec fallback

## Compatibilité

- Kotlin 1.9+
- Compose 1.5+
- Android API 24+
- Ktor Client 2.3+
