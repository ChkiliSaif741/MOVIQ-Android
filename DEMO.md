# MOVIQ Android — Démo

Application Android native de recommandation de films, en **Kotlin** et **Jetpack Compose** (architecture MVVM).

![Aperçu de la démo](docs/demo/apercu.gif)

▶️ **Vidéo complète (1 min 50, 1080p) :** [docs/demo/MOVIQ_Demo_Android.mp4](docs/demo/MOVIQ_Demo_Android.mp4)

## Fonctionnalités présentées

| | Fonctionnalité | Ce qu'elle fait |
| --- | --- | --- |
| 01 | Recommandations personnalisées | Films adaptés aux goûts, tendances, statistiques |
| 02 | Fiche film détaillée | Synopsis, casting, films similaires par genre |
| 03 | Suggestion selon l'humeur | Humeur + temps disponible → film proposé |
| 04 | Assistant de recommandation | Demande en langage naturel, réponse avec une sélection |
| 05 | Statistiques et profil | Tendances de visionnage, genres préférés, profil |

## Stack technique

- **UI :** Jetpack Compose, Material 3, Navigation Compose (transitions animées), Coil
- **Architecture :** MVVM, ViewModel + StateFlow, Coroutines
- **Réseau :** Ktor Client (authentification Bearer avec rafraîchissement du jeton)
- **Sécurité :** jetons stockés avec EncryptedSharedPreferences

## Mode démo (données simulées)

Le back-end NestJS de MOVIQ n'est plus hébergé. Pour la démo, l'application tourne avec un
**serveur simulé** : [`DemoBackend.kt`](app/src/main/java/tn/esprit/MOVIQ/utils/DemoBackend.kt)
remplace le moteur HTTP de Ktor par un `MockEngine` qui renvoie des données fictives.
Les services, ViewModels et écrans restent inchangés. Pour revenir au vrai serveur :
`DemoBackend.ENABLED = false`.

## Contact

**Oussema Hafsi** — élève ingénieur à ESPRIT (option SIM), développeur mobile et full-stack

- LinkedIn : [linkedin.com/in/oussemahafsi](https://www.linkedin.com/in/oussemahafsi)
- GitHub : [github.com/hafsioussema](https://github.com/hafsioussema)
