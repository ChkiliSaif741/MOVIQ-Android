# 🎬 MOVIQ — Your AI movie companion (Android)

Native Android app for movie discovery and recommendations, built with **Kotlin** and **Jetpack Compose**.

## ▶️ Demo videos

Click a preview to watch the full video in your browser.

<table>
  <tr>
    <th>Horizontal 16:9 (3 min 40)</th>
    <th>Vertical 9:16 (3 min 40)</th>
  </tr>
  <tr>
    <td><a href="https://cdn.jsdelivr.net/gh/ChkiliSaif741/MOVIQ-Android@2154d0fe026d68f6073d9de9dbf4689204d54dd3/docs/demo/MOVIQ_Demo_Horizontal.mp4"><img src="docs/demo/preview_horizontal.gif" width="520" alt="MOVIQ horizontal demo"></a></td>
    <td><a href="https://cdn.jsdelivr.net/gh/ChkiliSaif741/MOVIQ-Android@2154d0fe026d68f6073d9de9dbf4689204d54dd3/docs/demo/MOVIQ_Demo_Vertical.mp4"><img src="docs/demo/preview_vertical.gif" width="220" alt="MOVIQ vertical demo"></a></td>
  </tr>
</table>

▶️ Watch: [Horizontal video](https://cdn.jsdelivr.net/gh/ChkiliSaif741/MOVIQ-Android@2154d0fe026d68f6073d9de9dbf4689204d54dd3/docs/demo/MOVIQ_Demo_Horizontal.mp4) · [Vertical video](https://cdn.jsdelivr.net/gh/ChkiliSaif741/MOVIQ-Android@2154d0fe026d68f6073d9de9dbf4689204d54dd3/docs/demo/MOVIQ_Demo_Vertical.mp4)

## ✨ Features

| Feature | What it does |
| --- | --- |
| AI Vision | Upload a photo: face detection, actor recognition, his movies |
| AI Movie Roulette | Swipe movies right or left, the AI learns your taste |
| Ciné-Talk | Chat with the characters of a movie |
| World Tour | 3D globe, automatic tour of top movies country by country |
| AI Characters | Real-time chat with characters (Socket.IO) |
| Emoji Movie game | Guess the movie from emojis against the clock |
| Mood-based suggestion | Mood + free time → the perfect film |
| Community hub | Feed, AI memes, cinema news |
| Personalized home | Picks for you, stats, trending movies, daily trailers |
| Details & Cinematic Universe | Trailer, cast, where to watch, graph of related movies |
| Smart search | Instant suggestions and advanced filters |
| Playlists, actors & events | Playlists, followed actors and rumors, award events |
| Stats & profile | Movie DNA, favorite genres, profile |

## 🏗 Architecture

```
UI       Jetpack Compose · Material 3 · Navigation · Coil
  ↓
State    ViewModels · StateFlow · Coroutines (MVVM)
  ↓
Data     Ktor Client · REST · Bearer auth + token refresh · Socket.IO
  ↓
Backend  NestJS API · AI services (vision, chat, recommendations)
```

## 🛠 Tech stack

- **UI:** Jetpack Compose, Material 3, Navigation Compose, Coil
- **Architecture:** MVVM, ViewModel + StateFlow, Coroutines
- **Network:** Ktor Client (Bearer auth with token refresh)
- **Security:** tokens stored with EncryptedSharedPreferences

## 🧪 About the demo

The NestJS backend is no longer hosted. The videos were recorded with an offline demo mode
(Ktor `MockEngine` returning sample data), available on the
[`demo-android-v2`](https://github.com/ChkiliSaif741/MOVIQ-Android/tree/demo-android-v2) branch.

## 👥 Team

- Saief Chekili — [@ChkiliSaif741](https://github.com/ChkiliSaif741)
- Oussema Hafsi — [@hafsioussema](https://github.com/hafsioussema) · [LinkedIn](https://www.linkedin.com/in/oussemahafsi)
- Rayen Korbi — [@Rayen1406](https://github.com/Rayen1406)
