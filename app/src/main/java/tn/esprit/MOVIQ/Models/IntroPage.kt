package tn.esprit.MOVIQ.Models

data class IntroPage(
    val iconName: String,
    val title: String,
    val description: String
)

val introPages = listOf(
    IntroPage(
        iconName = "movie",
        title = "Welcome to MOVIQ",
        description = "Your ultimate platform to discover, watch, and share amazing movies with a global community."
    ),
    IntroPage(
        iconName = "psychology",
        title = "AI-Powered Recommendations",
        description = "Get personalized movie suggestions based on your taste, mood, and viewing history."
    ),
    IntroPage(
        iconName = "camera",
        title = "Visual Recognition",
        description = "Snap a scene or poster and instantly discover the movie, cast, and where to watch it."
    ),
    IntroPage(
        iconName = "chat",
        title = "Interactive Chatbot",
        description = "Ask our AI assistant anything about movies, actors, directors, or get instant recommendations."
    ),
    IntroPage(
        iconName = "groups",
        title = "Social Features",
        description = "Connect with movie lovers, share reviews, create watchlists, and join discussions."
    ),
    IntroPage(
        iconName = "games",
        title = "Fun & Games",
        description = "Challenge yourself with movie trivia, quizzes, and interactive games to test your cinema knowledge."
    )
)
