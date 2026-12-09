# MOVIQ Android — Demo

Native Android movie recommendation app built with **Kotlin** and **Jetpack Compose** (MVVM).

![Demo preview](docs/demo/preview.gif)

▶️ **Full demo, horizontal 16:9 (3 min):** [docs/demo/MOVIQ_Demo_Horizontal.mp4](docs/demo/MOVIQ_Demo_Horizontal.mp4)
📱 **Full demo, vertical 9:16:** [docs/demo/MOVIQ_Demo_Vertical.mp4](docs/demo/MOVIQ_Demo_Vertical.mp4)

## Features shown

| # | Feature | What it does |
| --- | --- | --- |
| 01 | Sign in | Login with remember-me and token refresh |
| 02 | AI Movie Roulette | Swipe movies right or left, the AI learns your taste |
| 03 | Ciné-Talk | Chat with the characters of a movie |
| 04 | Movie Globe | 3D globe, tap a country to see its movies |
| 05 | Mood-based suggestion | Mood + free time → the perfect film |
| 06 | Personalized home | Picks for you, stats, trending movies, daily trailers |
| 07 | Movie details | Trailer, cast, where to watch |
| 08 | Smart search | Instant suggestions and advanced filters |
| 09 | Playlists, actors & events | Playlists, followed actors and rumors, award events |
| 10 | Community hub | Feed, AI memes, AI characters, news |
| 11 | Stats & profile | Movie DNA, profile |
| 11 | Movie games | Emoji Movie, multiplayer, visual quiz |

## Tech stack

- **UI:** Jetpack Compose, Material 3, Navigation Compose, Coil
- **Architecture:** MVVM, ViewModel + StateFlow, Coroutines
- **Network:** Ktor Client (Bearer auth with token refresh)
- **Security:** tokens stored with EncryptedSharedPreferences

## Demo mode (simulated data)

The MOVIQ NestJS backend is no longer hosted. For this demo the app runs against a
**simulated server**: [`DemoBackend.kt`](app/src/main/java/tn/esprit/MOVIQ/utils/DemoBackend.kt)
replaces Ktor's HTTP engine with a `MockEngine` that returns sample data. Services,
ViewModels and screens are unchanged. To use the real server again: `DemoBackend.ENABLED = false`.

## Contact

**Oussema Hafsi** — engineering student at ESPRIT (SIM), mobile and full-stack developer

- LinkedIn: [linkedin.com/in/oussemahafsi](https://www.linkedin.com/in/oussemahafsi)
- GitHub: [github.com/hafsioussema](https://github.com/hafsioussema)
