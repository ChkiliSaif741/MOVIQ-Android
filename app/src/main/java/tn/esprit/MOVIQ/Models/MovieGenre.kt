package tn.esprit.MOVIQ.Models

enum class MovieGenre(val displayName: String, val icon: String) {
    ACTION("Action", "bolt"),
    COMEDY("Comedy", "mood"),
    DRAMA("Drama", "theater_comedy"),
    HORROR("Horror", "nightlight"),
    ROMANCE("Romance", "favorite"),
    SCIFI("Sci-Fi", "auto_awesome"),
    THRILLER("Thriller", "warning"),
    ANIMATION("Animation", "brush"),
    DOCUMENTARY("Documentary", "movie"),
    ADVENTURE("Adventure", "map"),
    MYSTERY("Mystery", "help"),
    FANTASY("Fantasy", "star"),
    CRIME("Crime", "search"),
    WAR("War", "flag"),
    WESTERN("Western", "terrain"),
    MUSICAL("Musical", "music_note"),
    FAMILY("Family", "home")
}
