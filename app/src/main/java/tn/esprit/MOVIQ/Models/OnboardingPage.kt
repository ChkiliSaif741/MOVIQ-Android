package tn.esprit.MOVIQ.Models

data class OnboardingPage(
    val title: String,
    val subtitle: String,
    val imageName: String? = null
)

val onboardingPages = listOf(
    OnboardingPage(
        title = "Welcome to MOVIQ",
        subtitle = "Discover and connect with unique talents.",
        imageName = null
    ),
    OnboardingPage(
        title = "Explore Opportunities",
        subtitle = "Collaborate, learn, and grow your creative journey.",
        imageName = null
    ),
    OnboardingPage(
        title = "Share Your Story",
        subtitle = "Build your profile and inspire others around the world.",
        imageName = null
    )
)
