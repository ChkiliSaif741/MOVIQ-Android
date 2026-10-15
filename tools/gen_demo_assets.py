#!/usr/bin/env python3
"""Generates app/src/main/assets/demo/*.json, the mock API responses used by `-Pdemo=true` builds.

Run from the repo root:  python3 tools/gen_demo_assets.py
The JSON mirrors the data classes in app/src/main/java/tn/esprit/MOVIQ/Models (checked by DemoAssetsTest).
"""
import json
import os

OUT = os.path.join(os.path.dirname(__file__), "..", "app", "src", "main", "assets", "demo")
os.makedirs(OUT, exist_ok=True)
IMG = "https://image.tmdb.org/t/p/"

# id, title, year, rating, runtime, genres, director, cast, poster, backdrop, trailer key, color, synopsis
CATALOG = [
    (27205, "Inception", 2010, 8.4, 148, ["Action", "Science Fiction", "Thriller"], "Christopher Nolan",
     ["Leonardo DiCaprio", "Joseph Gordon-Levitt", "Elliot Page", "Tom Hardy"], "/ljsZTbVsrQSqZgWeep2B1QiDKuh.jpg",
     "/s3TBrRGB1iav7gFOCNx3H31MoES.jpg", "YoHD9XEInc0", "#1B2A41",
     "A thief who steals secrets from inside dreams is offered one last job: plant an idea instead of taking one."),
    (157336, "Interstellar", 2014, 8.4, 169, ["Adventure", "Drama", "Science Fiction"], "Christopher Nolan",
     ["Matthew McConaughey", "Anne Hathaway", "Jessica Chastain", "Michael Caine"], "/gEU2QniE6E77NI6lCU6MxlNBvIx.jpg",
     "/xJHokMbljvjADYdit5fK5VQsXEG.jpg", "zSWdZVtXT7E", "#0B1F3A",
     "With Earth dying, a former pilot leads a crew through a wormhole in search of a new home for humanity."),
    (155, "The Dark Knight", 2008, 8.5, 152, ["Drama", "Action", "Crime", "Thriller"], "Christopher Nolan",
     ["Christian Bale", "Heath Ledger", "Aaron Eckhart", "Gary Oldman"], "/qJ2tW6WMUDux911r6m7haRef0WH.jpg",
     "/nMKdUUepR0i5zn0y1T4CsSB5chy.jpg", "EXeTwQWrcwY", "#1A1A1A",
     "Batman raises the stakes in his war on crime as the Joker pushes Gotham into chaos."),
    (550, "Fight Club", 1999, 8.4, 139, ["Drama", "Thriller"], "David Fincher",
     ["Brad Pitt", "Edward Norton", "Helena Bonham Carter"], "/pB8BM7pdSp6B6Ih7QZ4DrQ3PmJK.jpg",
     "/hZkgoQYus5vegHoetLkCJzb17zJ.jpg", "qtRKdVHc-cE", "#3B2A1A",
     "An insomniac office worker and a soap salesman start an underground club that spirals out of control."),
    (680, "Pulp Fiction", 1994, 8.5, 154, ["Thriller", "Crime"], "Quentin Tarantino",
     ["John Travolta", "Samuel L. Jackson", "Uma Thurman", "Bruce Willis"], "/d5iIlFn5s0ImszYzBPb8JPIfbXD.jpg",
     "/suaEOtk1N1sgg2MTM7oZd2cfVp3.jpg", "s7EdQ4FqbhY", "#4A2A0F",
     "The lives of two hitmen, a boxer and a gangster's wife intertwine in four tales of violence and redemption."),
    (603, "The Matrix", 1999, 8.2, 136, ["Action", "Science Fiction"], "Lana & Lilly Wachowski",
     ["Keanu Reeves", "Laurence Fishburne", "Carrie-Anne Moss", "Hugo Weaving"], "/f89U3ADr1oiB1s9GkdPOEpXUk5H.jpg",
     "/fNG7i7RqMErkcqhohV2a6cV1Ehy.jpg", "vKQi3bBA1y8", "#0F2E1C",
     "A hacker learns that reality is a simulation and joins a rebellion against the machines that built it."),
    (496243, "Parasite", 2019, 8.5, 133, ["Comedy", "Thriller", "Drama"], "Bong Joon-ho",
     ["Song Kang-ho", "Lee Sun-kyun", "Cho Yeo-jeong", "Choi Woo-shik"], "/7IiTTgloJzvGI1TAYymCfbfl3vT.jpg",
     "/TU9NIjwzjoKPwQHoHshkFcQUCG.jpg", "5xH0HfJHsaY", "#243B2F",
     "A poor family schemes its way into the lives of a wealthy household, with consequences nobody planned."),
    (129, "Spirited Away", 2001, 8.5, 125, ["Animation", "Family", "Fantasy"], "Hayao Miyazaki",
     ["Rumi Hiiragi", "Miyu Irino", "Mari Natsuki"], "/39wmItIWsg5sZMyRUHLkWBcuVCM.jpg",
     "/Ab8mkHmkYADjU7wQiOkia9BzGvS.jpg", "ByXuk9QqQkk", "#3E2A5C",
     "A girl wandering into a world of spirits must work in a bathhouse to free her parents."),
    (238, "The Godfather", 1972, 8.7, 175, ["Drama", "Crime"], "Francis Ford Coppola",
     ["Marlon Brando", "Al Pacino", "James Caan", "Diane Keaton"], "/3bhkrj58Vtu7enYsRolD1fZdja1.jpg",
     "/tmU7GeKVybMWFButWEGl2M4GeiP.jpg", "sY1S34973zA", "#2B1A10",
     "The aging patriarch of a crime dynasty hands control to his reluctant youngest son."),
    (244786, "Whiplash", 2014, 8.4, 107, ["Drama", "Music"], "Damien Chazelle",
     ["Miles Teller", "J.K. Simmons", "Paul Reiser"], "/7fn624j5lj3xTme2SgiLCeuedmO.jpg",
     "/6bbZ6XyvgfjhQwbplnUh1LSj1ky.jpg", "7d_jQycdQGo", "#3A2410",
     "A young jazz drummer is pushed to the edge by an abusive conservatory instructor."),
    (438631, "Dune", 2021, 7.8, 155, ["Science Fiction", "Adventure"], "Denis Villeneuve",
     ["Timothée Chalamet", "Rebecca Ferguson", "Oscar Isaac", "Zendaya"], "/d5NXSklXo0qyIYkgV94XAgMIckC.jpg",
     "/jYEW5xZkZk2WTrdbMGAPFuBqbDc.jpg", "n9xhJrPXop4", "#5A3A1A",
     "A noble heir is thrust into a war for control of the desert planet Arrakis and its priceless spice."),
    (872585, "Oppenheimer", 2023, 8.1, 181, ["Drama", "History"], "Christopher Nolan",
     ["Cillian Murphy", "Emily Blunt", "Robert Downey Jr.", "Matt Damon"], "/8Gxv8gSFCU0XGDykEGv7zR1n2ua.jpg",
     "/fm6KqXpk3M2HVveHwCrBSSBaO0V.jpg", "uYPbbksJxIg", "#3B1F0F",
     "The story of the physicist who led the Manhattan Project and the weight of what it unleashed."),
    (545611, "Everything Everywhere All at Once", 2022, 7.8, 139, ["Action", "Adventure", "Science Fiction"],
     "Daniel Kwan & Daniel Scheinert", ["Michelle Yeoh", "Stephanie Hsu", "Ke Huy Quan", "Jamie Lee Curtis"],
     "/w3LxiVYdWWRvEVdn5RYq6jIqkb1.jpg", "/ss0Os3uWJfQAENILHZUdX8Tt1OC.jpg", "wxN1T1uxQ2g", "#3A1F4A",
     "A laundromat owner is pulled into a multiverse war and discovers she may be the only one who can stop it."),
    (335984, "Blade Runner 2049", 2017, 7.6, 164, ["Science Fiction", "Drama"], "Denis Villeneuve",
     ["Ryan Gosling", "Harrison Ford", "Ana de Armas"], "/gajva2L0rPYkEWjzgKTDpzG6Hkt.jpg",
     "/ilRyazdMJwN05exqhwK4tMKBYZs.jpg", "gCcx85zbxz4", "#4A2A1A",
     "A new blade runner unearths a secret that could plunge what remains of society into chaos."),
    (76341, "Mad Max: Fury Road", 2015, 7.6, 120, ["Action", "Adventure", "Science Fiction"], "George Miller",
     ["Tom Hardy", "Charlize Theron", "Nicholas Hoult"], "/8tZYtuWezp8JbcsvHYO0O46tFbo.jpg",
     "/phszHPFVhPHhMZgo0fWTKORKPOX.jpg", "hEJnMQG9ev8", "#5A2A0A",
     "In a desert wasteland, a drifter and a rebel warrior flee a tyrant across a lawless road."),
    (324857, "Spider-Man: Into the Spider-Verse", 2018, 8.4, 117, ["Animation", "Action", "Adventure"],
     "Bob Persichetti, Peter Ramsey, Rodney Rothman", ["Shameik Moore", "Jake Johnson", "Hailee Steinfeld"],
     "/8Vt6mWEReuy4Of61Lnj5Xj704m8.jpg", "/7d6EY00g1c39SGZOoCJ5Py9nNth.jpg", "tg52up16eq0", "#2A1A5A",
     "Teen Miles Morales becomes Spider-Man and meets spider-people from other dimensions."),
    (475557, "Joker", 2019, 8.1, 122, ["Crime", "Thriller", "Drama"], "Todd Phillips",
     ["Joaquin Phoenix", "Robert De Niro", "Zazie Beetz"], "/udDclJoHjfjb8Ekgsd4FDteOkCU.jpg",
     "/n6bUvigpRFqSwmPp1m2YADdbRBc.jpg", "zAGVQLHvwOY", "#3A2A0A",
     "A failed comedian descends into madness and becomes Gotham's symbol of chaos."),
    (98, "Gladiator", 2000, 8.2, 155, ["Action", "Drama", "Adventure"], "Ridley Scott",
     ["Russell Crowe", "Joaquin Phoenix", "Connie Nielsen"], "/ty8TGRuvJLPUmAR1H1nRIsgwvim.jpg",
     "/Ar7QuJ7sg3yNVxtTpVxYsWkCP2v.jpg", "owK1qxDselE", "#4A3A1A",
     "A betrayed Roman general becomes a gladiator and sets out to avenge his family."),
]
BY_ID = {c[0]: c for c in CATALOG}


def movie(c, reason=None, score=None, full=True):
    d = {
        "id": str(c[0]), "title": c[1], "synopsis": c[12], "genre": c[5], "duration": c[4],
        "releaseDate": f"{c[2]}-07-15", "posterUrl": IMG + "w500" + c[8], "backdropUrl": IMG + "w1280" + c[9],
        "rating": c[3], "actors": c[7], "director": c[6], "tmdbId": c[0],
        "trailerUrl": f"https://www.youtube.com/watch?v={c[10]}",
        "originalLanguage": "en", "language": "English", "dominantColor": c[11],
    }
    if full:
        d["cast"] = [{"id": c[0] * 10 + i, "name": n, "character": ch, "profilePath": None}
                     for i, (n, ch) in enumerate(zip(c[7], ["Lead", "Co-lead", "Supporting", "Supporting"]))]
        d["budget"] = "$" + str(60 + (c[0] % 140)) + "M"
        d["revenue"] = 250000000 + (c[0] % 700) * 1000000
    if reason:
        d["recommendationReason"] = reason
    if score:
        d["relevanceScore"] = score
    return d


def write(name, obj):
    with open(os.path.join(OUT, name), "w", encoding="utf-8") as f:
        json.dump(obj, f, ensure_ascii=False, indent=1)


def movies(ids, reason=None):
    return [movie(BY_ID[i], reason=reason, score=98 - n * 2 if reason else None, full=False)
            for n, i in enumerate(ids)]


ALL = [c[0] for c in CATALOG]
write("personalized.json", movies([157336, 27205, 335984, 438631, 603, 872585, 545611, 76341],
                                  "Matches your taste for mind-bending sci-fi"))
write("trending.json", movies([872585, 438631, 545611, 475557, 324857, 157336, 155]))
write("upcoming.json", movies([76341, 98, 335984, 438631, 244786]))
write("by_country.json", movies([496243, 129, 238, 680]))
write("similar.json", movies([157336, 603, 335984, 438631, 545611, 76341]))
write("recommendations.json", {"movies": movies([27205, 157336, 335984, 603, 438631]),
                               "reason": "Handpicked for your love of mind-bending sci-fi", "matchScore": 0.94})
write("quick.json", {"id": "q1", "movie": movie(BY_ID[157336], full=False),
                     "reason": "You like thoughtful sci-fi and have a free evening: this is a perfect fit.",
                     "matchPercentage": 96})
write("quick_history.json", [
    {"id": "q%d" % i, "movie": movie(BY_ID[m], full=False), "reason": r, "matchPercentage": p}
    for i, (m, r, p) in enumerate([(27205, "Great for a curious mood.", 94), (603, "A classic you may enjoy again.", 91),
                                   (496243, "Sharp and surprising.", 89), (129, "A warm, imaginative watch.", 87)])])

for c in CATALOG:
    d = movie(c, full=True)
    write(f"details_{c[0]}.json", d)
write("details_default.json", movie(BY_ID[27205], full=True))

write("search_advanced.json", {"movies": movies(ALL), "total": len(ALL), "page": 1, "totalPages": 1})
write("search_suggestions.json", [{"id": str(c[0]), "title": c[1], "releaseDate": f"{c[2]}-07-15",
                                   "posterUrl": IMG + "w185" + c[8]} for c in CATALOG[:8]])
write("search_person.json", [
    {"id": 6193, "name": "Leonardo DiCaprio", "knownFor": "Acting", "profilePath": None, "popularity": 42.1},
    {"id": 525, "name": "Christopher Nolan", "knownFor": "Directing", "profilePath": None, "popularity": 38.4},
    {"id": 1190668, "name": "Timothée Chalamet", "knownFor": "Acting", "profilePath": None, "popularity": 55.0}])
write("taste_profile.json", {"_id": "tp1", "id": "tp1", "userId": "demo-user-1", "preferredGenres": ["Science Fiction", "Thriller", "Drama"],
                            "preferredActors": ["Leonardo DiCaprio", "Cillian Murphy"],
                            "preferredAmbiance": ["Mind-bending", "Atmospheric"],
                            "dominantEmotion": ["Curious", "Thrilled"],
                            "watchingPreferences": {"preferredDuration": 140, "preferredTimeOfDay": "evening",
                                                    "preferredDayOfWeek": "Saturday"},
                            "createdAt": "2026-01-10T10:00:00.000Z", "updatedAt": "2026-03-01T10:00:00.000Z"})
write("statistics.json", {"totalMoviesWatched": 128, "totalHoursWatched": 296.5, "favoriteGenre": "Science Fiction",
                          "averageRating": 7.9, "dominantMood": "Curious", "mostWatchedActor": "Leonardo DiCaprio",
                          "streakDays": 5,
                          "genreBreakdown": {"Science Fiction": 38, "Thriller": 27, "Drama": 24, "Action": 19, "Animation": 12},
                          "moodTrend": {"Curious": 14, "Thrilled": 9, "Relaxed": 6, "Inspired": 5},
                          "monthlyWatchedMovies": [8, 11, 9, 14, 12, 10, 13, 9, 15, 12, 11, 14]})
write("top_genres.json", {"Science Fiction": 38, "Thriller": 27, "Drama": 24, "Action": 19, "Animation": 12})
write("mood_distribution.json", {"Curious": 14, "Thrilled": 9, "Relaxed": 6, "Inspired": 5, "Nostalgic": 3})
wl_movies = [{"movieId": str(i), "addedAt": "2026-03-0%dT12:00:00.000Z" % (n + 1), "movie": movie(BY_ID[i], full=False)}
             for n, i in enumerate([157336, 438631, 872585, 496243])]
write("watchlist_one.json", {"_id": "wl1", "id": "wl1", "userId": "demo-user-1", "name": "Watch Later", "description": "My queue",
                             "movies": wl_movies, "isDefault": True, "createdAt": "2026-01-10T10:00:00.000Z",
                             "updatedAt": "2026-03-04T10:00:00.000Z"})
write("watchlist_list.json", [json.load(open(os.path.join(OUT, "watchlist_one.json")))])
write("providers.json", {"flatrate": [
    {"provider_id": 8, "provider_name": "Netflix", "logo_path": "/pbpMk2JmcoNnQwx5JGpXngfoWtp.jpg", "display_priority": 1},
    {"provider_id": 119, "provider_name": "Amazon Prime Video", "logo_path": "/emthp39XA2YScoYL1p0sdbAH2WA.jpg", "display_priority": 2}],
    "rent": [{"provider_id": 2, "provider_name": "Apple TV", "logo_path": "/peURlLlr8jggOwK53fJ5wdQl05y.jpg",
              "formattedPrice": "$3.99"}], "buy": [], "link": "https://www.themoviedb.org/movie/157336/watch"})
write("videos.json", (lambda v: {"videos": [v], "trailers": [v], "teasers": [], "mainTrailer": v})(
    {"id": "v1", "key": "zSWdZVtXT7E", "name": "Official Trailer", "site": "YouTube", "type": "Trailer", "size": 1080,
     "official": True, "publishedAt": "2014-06-01T00:00:00.000Z",
     "youtubeUrl": "https://www.youtube.com/watch?v=zSWdZVtXT7E",
     "thumbnailUrl": "https://i.ytimg.com/vi/zSWdZVtXT7E/hqdefault.jpg"}))
write("trailers_daily.json", [
    {"movieId": str(c[0]), "movieTitle": c[1], "moviePoster": IMG + "w500" + c[8], "movieBackdrop": IMG + "w1280" + c[9],
     "movieRating": c[3], "movieReleaseDate": f"{c[2]}-07-15", "trailerId": "t%d" % c[0], "trailerKey": c[10],
     "trailerName": "Official Trailer", "trailerThumbnail": f"https://i.ytimg.com/vi/{c[10]}/hqdefault.jpg",
     "youtubeUrl": f"https://www.youtube.com/watch?v={c[10]}", "publishedAt": "2026-03-01T00:00:00.000Z"}
    for c in [BY_ID[i] for i in (872585, 438631, 545611, 76341)]])
write("rt.json", {"rottenTomatoesScore": 87, "audienceScore": 91, "url": "https://www.rottentomatoes.com",
                  "consensus": "Ambitious, visually stunning and emotionally resonant.", "totalReviewsCount": 412,
                  "reviews": [
                      {"id": "r1", "criticName": "Alex Morgan", "criticSource": "The Daily Reel", "rating": "4/5",
                       "reviewText": "A bold, beautifully made film that rewards attention.", "isFresh": True},
                      {"id": "r2", "criticName": "Sam Rivera", "criticSource": "Cinema Weekly", "rating": "3.5/5",
                       "reviewText": "Overlong in places, but the ideas and craft carry it.", "isFresh": True}]})

# ---- roulette
for n, i in enumerate([155, 603, 129, 550, 680, 244786, 238, 98, 475557]):
    write(f"roulette_{n}.json", {"movie": movie(BY_ID[i], full=False), "hasMore": True, "remainingCount": 9 - n})
write("roulette_stats.json", {"totalLikes": 34, "totalDislikes": 21,
                              "preferredGenres": {"Science Fiction": 14, "Thriller": 11, "Drama": 9},
                              "preferredDuration": 140, "lastSwipeAt": "2026-03-04T19:20:00.000Z"})
write("roulette_cooldown.json", {"active": False, "remainingTimeMs": 0, "hours": 0, "minutes": 0, "seconds": 0})
insights = {"preferredGenres": ["Science Fiction", "Thriller", "Drama"], "preferredThemes": ["Time", "Identity", "Power"],
            "preferredTone": "dark", "preferredDuration": "long", "preferredRating": "high",
            "preferredEra": ["2010s", "2000s"],
            "personalityProfile": "The Mind-Bender: you chase ambitious stories that make you think after the credits.",
            "recommendations": ["Dune", "Blade Runner 2049", "Arrival"],
            "analysisReasoning": "You liked 82% of sci-fi picks and skipped most light comedies.",
            "keyObservations": ["Strong preference for high-concept plots", "Rarely likes films under 100 minutes"],
            "confidenceScores": {"genres": 90, "themes": 82, "tone": 76, "overall": 85},
            "dataPoints": {"totalSwipes": 55, "likes": 34, "dislikes": 21, "averageRating": 7.9,
                           "mostLikedGenre": "Science Fiction"}}
write("roulette_insights.json", insights)
write("roulette_analyze.json", {"success": True, "message": "Analysis complete", "insights": insights})
write("roulette_recs.json", movies([335984, 438631, 872585, 545611, 76341], "AI pick from your swipes"))

# ---- games
emoji = [("🧑‍🚀🌌🕳️⏳", "Interstellar"), ("🦇🃏🌃", "The Dark Knight"), ("💊🔴🔵🕶️", "The Matrix"),
         ("🛌💭🌀🔫", "Inception"), ("🍝🦐🚪🤝", "Parasite"), ("🤵🐴🍊", "The Godfather"),
         ("🥁🔥🎷", "Whiplash"), ("🏜️🪱🧂", "Dune")]
write("emoji.json", [{"emojis": e, "answer": a} for e, a in emoji])
write("nine.json", [
    {"question": "Pick the films directed by Christopher Nolan", "category": "directors",
     "correctAnswers": ["Inception", "Interstellar", "Oppenheimer", "Tenet"],
     "bombAnswers": ["Avatar", "Titanic", "Jaws", "Heat", "Casino"],
     "allAnswers": ["Inception", "Avatar", "Interstellar", "Titanic", "Oppenheimer", "Jaws", "Tenet", "Heat", "Casino"]},
    {"question": "Pick the animated films", "category": "animation",
     "correctAnswers": ["Spirited Away", "Coco", "Up", "Soul"],
     "bombAnswers": ["Joker", "Dune", "Gladiator", "Heat", "Fargo"],
     "allAnswers": ["Spirited Away", "Joker", "Coco", "Dune", "Up", "Gladiator", "Soul", "Heat", "Fargo"]},
    {"question": "Pick the films that won Best Picture", "category": "awards",
     "correctAnswers": ["Parasite", "Gladiator", "The Godfather", "Oppenheimer"],
     "bombAnswers": ["Inception", "The Dark Knight", "Fight Club", "Pulp Fiction", "Whiplash"],
     "allAnswers": ["Parasite", "Inception", "Gladiator", "The Dark Knight", "The Godfather", "Fight Club", "Oppenheimer", "Pulp Fiction", "Whiplash"]}])
write("unscramble.json", [
    {"scrambledTitle": "RETSLELRANIT", "availableLetters": list("RETSLELRANIT"), "correctTitle": "Interstellar",
     "hint": "Nolan's journey through a wormhole", "year": 2014},
    {"scrambledTitle": "XIRTAM EHT", "availableLetters": list("XIRTAMEHT"), "correctTitle": "The Matrix",
     "hint": "Red pill or blue pill?", "year": 1999},
    {"scrambledTitle": "DENU", "availableLetters": list("DENU"), "correctTitle": "Dune",
     "hint": "Spice, sand and sandworms", "year": 2021}])
write("replay.json", [
    {"description": "A man spins a small top on a table and walks away before it can fall.", "correctAnswer": "Inception",
     "options": ["Inception", "Tenet", "Memento", "The Prestige"], "year": 2010},
    {"description": "A hacker is offered a red pill and a blue pill.", "correctAnswer": "The Matrix",
     "options": ["The Matrix", "Tron", "Blade Runner", "Dark City"], "year": 1999},
    {"description": "A family of four sneaks into a rich house one by one, pretending to be strangers.", "correctAnswer": "Parasite",
     "options": ["Parasite", "Burning", "Oldboy", "Snowpiercer"], "year": 2019}])
write("leaderboard.json", [
    {"userId": "u1", "username": "CinephileX", "totalScore": 4820, "rank": 1, "gamesPlayed": 64},
    {"userId": "demo-user-1", "username": "Saif", "totalScore": 3910, "rank": 2, "gamesPlayed": 41},
    {"userId": "u3", "username": "NoirNina", "totalScore": 3120, "rank": 3, "gamesPlayed": 33},
    {"userId": "u4", "username": "ReelRami", "totalScore": 2540, "rank": 4, "gamesPlayed": 29},
    {"userId": "u5", "username": "PopcornPete", "totalScore": 1980, "rank": 5, "gamesPlayed": 22}])
write("score_stats.json", {"userId": "demo-user-1", "totalScore": 3910, "gamesPlayed": 41, "rank": 2, "highestScore": 880})
write("score_post.json", {"id": "s1", "userId": "demo-user-1", "totalScore": 640,
                          "gamification": {"xpGained": 120, "levelUp": False, "currentLevel": 7,
                                           "achievementsUnlocked": [], "droppedCard": None}})
write("match_status.json", {"matchId": "m1", "player1Id": "demo-user-1", "player1Name": "Saif", "player1Score": 0,
                            "player2Id": "u1", "player2Name": "CinephileX", "player2Score": 0, "currentRound": 1,
                            "totalRounds": 3, "status": "active",
                            "questions": [{"emojis": e, "answer": a} for e, a in emoji[:3]],
                            "player1Answers": [], "player2Answers": [], "winnerId": None, "isPrivate": False})

# ---- gamification
badges = [{"id": "b1", "name": "First Spin", "iconUrl": "", "rarity": "COMMON"},
          {"id": "b2", "name": "Quiz Whiz", "iconUrl": "", "rarity": "RARE"},
          {"id": "b3", "name": "Cinephile", "iconUrl": "", "rarity": "EPIC"},
          {"id": "b4", "name": "Legend", "iconUrl": "", "rarity": "LEGENDARY"}]
ach = [{"id": "a1", "title": "Quiz Starter", "description": "Finish your first quiz", "iconUrl": "", "category": "GAMEPLAY",
        "condition": {"type": "GAMES_PLAYED", "target": 1, "gameMode": None}, "reward": {"xp": 50, "badgeId": "b1", "cardRandomRarity": None}},
       {"id": "a2", "title": "On Fire", "description": "Win 10 games", "iconUrl": "", "category": "GAMEPLAY",
        "condition": {"type": "WINS", "target": 10, "gameMode": None}, "reward": {"xp": 200, "badgeId": "b2", "cardRandomRarity": "RARE"}},
       {"id": "a3", "title": "Social Butterfly", "description": "Post in the community", "iconUrl": "", "category": "SOCIAL",
        "condition": {"type": "POSTS", "target": 5, "gameMode": None}, "reward": {"xp": 100, "badgeId": None, "cardRandomRarity": None}}]
write("badges.json", badges)
write("achievements.json", ach)
write("gam_profile.json", {"stats": {"xp": 1240, "level": 7}, "equippedBadge": badges[1], "badges": badges[:3],
                           "achievements": ach[:2],
                           "collectionCards": [{"cardId": "c1", "acquiredAt": "2026-02-01T10:00:00.000Z", "isNew": True},
                                               {"cardId": "c2", "acquiredAt": "2026-02-10T10:00:00.000Z", "isNew": False}],
                           "collectionCount": 2})
cards = [{"id": "c%d" % i, "title": t, "imageUrl": IMG + "w500" + BY_ID[m][8], "rarity": r, "collectionSetId": "s1",
          "type": "MOVIE_POSTER"} for i, (t, m, r) in enumerate(
    [("Inception", 27205, "RARE"), ("Interstellar", 157336, "EPIC"), ("Dune", 438631, "COMMON"), ("Joker", 475557, "LEGENDARY")], 1)]
write("collection.json", [{"id": "s1", "name": "Sci-Fi Essentials", "cardIds": ["c1", "c2", "c3", "c4"],
                           "completionReward": {"badgeId": "b4", "xp": 500}, "cards": cards}])

# ---- what if
steps = [
    ("The Dark Knight", "What if Batman never returned after the Joker?",
     "The Night Gotham Went Quiet", "Without the Bat, the city holds its breath. The Joker's last gag lands on an empty rooftop, and Harvey Dent steps into the light alone.",
     ["Dent takes a darker path", "Gordon builds a task force", "Alfred reveals a secret"]),
    (None, None, "The Shadow Council", "A cabal of officers forms around Gordon. They share one rule: no masks. But someone in the room is already wearing one.",
     ["Expose the mole", "Trust no one", "Go public"]),
    (None, None, "The End", "Gotham learns to guard itself. Years later a child paints a bat on a wall, and the city smiles because it chooses to believe again.", []),
]
for n, (_, _, title, scene, choices) in enumerate(steps):
    ch = [{"id": "abc"[k], "text": t, "previewLine": t + "...", "consequence": "A new path opens."} for k, t in enumerate(choices)]
    write(f"whatif_{n}.json", {"whatIfId": "w1", "title": title, "scene": scene,
                               "audio": {"narration": scene, "choices": {"a": choices[0] if choices else "", "b": choices[1] if choices else "", "c": choices[2] if choices else ""}},
                               "choices": ch, "isEnded": n == len(steps) - 1})
write("whatif_stories.json", [{"_id": "ws1", "whatIfId": "w0", "showName": "Stranger Things",
                               "initialPrompt": "What if Eleven never left the lab?", "title": "The Lab Remains",
                               "isEnded": False, "updatedAt": "2026-03-02T10:00:00.000Z",
                               "lastResponse": json.load(open(os.path.join(OUT, "whatif_0.json")))}])
# ---- quotes
write("quotes.json", {"winner": {"videoUrl": "https://www.youtube.com/watch?v=zSWdZVtXT7E", "timestamp": "01:46:12",
                                 "title": "Interstellar - Do not go gentle", "thumbnailUrl": "https://i.ytimg.com/vi/zSWdZVtXT7E/hqdefault.jpg",
                                 "confidence": 0.96, "reasoning": "Exact match with the subtitle line and speaker."},
                      "others": [{"videoUrl": "https://www.youtube.com/watch?v=YoHD9XEInc0", "timestamp": "00:12:40",
                                  "title": "Inception - You mustn't be afraid to dream a little bigger",
                                  "thumbnailUrl": "https://i.ytimg.com/vi/YoHD9XEInc0/hqdefault.jpg", "confidence": 0.41, "reasoning": "Similar tone."}]})

# ---- community, events, memes, characters, actors (part 2)
def user(i, name):
    return {"_id": i, "email": name.lower() + "@example.com", "username": name, "avatar": None, "hasCompletedSetup": True}


USERS = [user("u1", "CinephileX"), user("u3", "NoirNina"), user("u4", "ReelRami"), user("demo-user-1", "Saif")]
POSTS_SRC = [
    ("p1", 0, 157336, "Interstellar's docking scene still gives me goosebumps. The organ score is doing half the work.", "excited", ["interstellar", "nolan", "soundtrack"], 128, 3),
    ("p2", 1, 496243, "Parasite deserves every award it got. The staircase shots tell the whole story without a word.", "thriller", ["parasite", "bongjoonho"], 96, 2),
    ("p3", 2, 129, "Rewatched Spirited Away tonight. Still the most comforting movie ever made.", "happy", ["ghibli", "classic"], 210, 3),
    ("p4", 3, 438631, "Dune Part Two next? Honestly the sound design alone is worth the IMAX ticket.", "excited", ["dune", "scifi"], 64, 2),
    ("p5", 1, 550, "Fight Club hits differently at 25 than it did at 15.", "neutral", ["fightclub", "fincher"], 87, 2),
]


def post(src):
    pid, u, mid, text, mood, tags, likes, cc = src
    c = BY_ID[mid]
    return {"_id": pid, "user": USERS[u], "tmdb_movie_id": mid,
            "movie_data": {"title": c[1], "poster": IMG + "w500" + c[8], "genres": c[5], "releaseDate": f"{c[2]}-07-15", "rating": c[3]},
            "content": text, "mood": mood, "tags": tags, "likes_count": likes, "comments_count": cc,
            "media_url": None, "media_type": None, "createdAt": "2026-03-0%dT18:30:00.000Z" % (int(pid[1]) % 5 + 1),
            "updatedAt": "2026-03-0%dT18:30:00.000Z" % (int(pid[1]) % 5 + 1), "isLikedByCurrentUser": False}


for src in POSTS_SRC:
    write(f"post_{src[0]}.json", post(src))
write("post_default.json", post(POSTS_SRC[0]))
write("posts_list.json", {"data": [post(s) for s in POSTS_SRC], "nextCursor": None, "hasMore": False, "total": len(POSTS_SRC),
                          "page": 1, "limit": 10, "totalPages": 1})
comments = [{"_id": "c%d" % i, "user": USERS[(i + 1) % 3], "post": "p1", "content": t, "likes_count": 12 - i * 3,
             "replies_count": 1 if i == 0 else 0, "createdAt": "2026-03-0%dT20:00:00.000Z" % (i + 1),
             "updatedAt": "2026-03-0%dT20:00:00.000Z" % (i + 1), "isLikedByCurrentUser": False}
            for i, t in enumerate(["Hans Zimmer cooked on this one.", "Watching it in IMAX changed my life.", "That ending, though!"])]
write("comments.json", {"data": comments, "nextCursor": None, "hasMore": False, "total": 3, "page": 1, "limit": 10, "totalPages": 1})
write("comment_one.json", comments[0])
write("replies.json", {"data": [{"_id": "r1", "user": USERS[2], "comment": "c0", "post": "p1", "content": "Totally agree!",
                                 "likes_count": 2, "createdAt": "2026-03-03T21:00:00.000Z", "updatedAt": "2026-03-03T21:00:00.000Z",
                                 "isLikedByCurrentUser": False}], "total": 1, "page": 1, "limit": 10, "totalPages": 1})
write("like_ok.json", {"message": "ok"})

arts = [(c[0], t, c[9]) for c, t in zip([BY_ID[i] for i in (872585, 438631, 545611, 76341, 324857)],
                                         ["Oppenheimer sweeps the season: what it means for blockbusters",
                                          "Dune Part Two: the sound design that shook theaters",
                                          "Everything Everywhere's cast reunites for a retrospective",
                                          "Fury Road at 10: why practical stunts still win",
                                          "Spider-Verse sequel lands a new visual language"])]
write("articles.json", [{"_id": "art%d" % c, "title": t, "link": "https://example.com/news/%d" % c, "image": IMG + "w780" + b} for c, t, b in arts])
write("article_default.json", {"title": arts[0][1], "publishedAt": "2026-03-02T09:00:00.000Z",
                               "details": {"author": {"name": "Jamie Cole", "avatar": None},
                                           "content": {"text": "Critics and audiences agree: this is a landmark year for ambitious cinema. From bold sound design to practical stunts, filmmakers are betting on spectacle that feels real. We looked at the numbers, the craft and the stories behind the headlines.\n\nIn conversations with crews, one theme repeated: constraints breed creativity. The result is a season of films that reward the big screen and still hold up at home."},
                                           "media": {"contentImages": [IMG + "w780" + arts[0][2]]}}})

ev = [("e1", "Oscars", "Academy Awards", 99, "À venir", "2027-03-07", "2027-03-08", "Hollywood's biggest night. Predict the winners and climb the leaderboard."),
      ("e2", "Golden Globes", "Golden Globe Awards", 84, "En cours", "2026-01-05", "2026-04-30", "Honoring excellence in film and television."),
      ("e3", "Festival de Cannes", "Festival de Cannes", 79, "Terminé", "2026-05-12", "2026-05-23", "The Riviera's legendary film festival and the Palme d'Or.")]
events = [{"_id": i, "type": t, "name": n, "edition": ed, "description": d, "history": "Founded to celebrate the best in cinema.",
           "officialLink": "https://example.com", "startDate": sd, "endDate": ed_, "status": st, "logoUrl": None, "bannerUrl": None,
           "totalParticipants": 1200 - k * 300, "totalPredictions": 5400 - k * 1300}
          for k, (i, t, n, ed, st, sd, ed_, d) in enumerate(ev)]
write("events.json", events)
write("event_default.json", events[0])
cats = [("cat1", "BEST_FILM", "Best Picture", [("Oppenheimer", 872585), ("Dune", 438631), ("Parasite", 496243), ("Everything Everywhere All at Once", 545611)]),
        ("cat2", "BEST_DIRECTOR", "Best Director", [("Christopher Nolan", 872585), ("Denis Villeneuve", 438631), ("Bong Joon-ho", 496243)]),
        ("cat3", "BEST_ACTOR", "Best Actor", [("Cillian Murphy", 872585), ("Timothée Chalamet", 438631), ("Joaquin Phoenix", 475557)])]


def nomination(cid, k, name, mid):
    c = BY_ID[mid]
    return {"_id": f"{cid}n{k}", "eventId": "e1", "categoryId": cid, "nomineeName": name, "movieId": str(mid),
            "movieData": {"id": str(mid), "title": c[1], "posterUrl": IMG + "w500" + c[8], "tmdbId": mid},
            "isWinner": False, "predictionCount": 120 - k * 25}


cwn = [{"category": {"_id": cid, "eventId": "e1", "type": ct, "name": nm, "description": None, "pointsValue": 10},
        "nominations": [nomination(cid, k, n, m) for k, (n, m) in enumerate(noms)]} for cid, ct, nm, noms in cats]
write("event_details.json", {"event": events[0], "categories": cwn, "totalCategories": len(cats),
                             "totalNominations": sum(len(c["nominations"]) for c in cwn)})
write("event_categories.json", [c["category"] for c in cwn])
write("event_nominations_cat1.json", cwn[0]["nominations"])
write("event_nominations_default.json", cwn[0]["nominations"])
write("event_participation.json", {"_id": "ep1", "userId": "demo-user-1", "eventId": "e1", "totalPoints": 40, "correctPredictions": 4,
                                   "totalPredictions": 7, "rank": 2, "earnedBadges": ["b1"], "joinedAt": "2026-02-01T10:00:00.000Z"})
write("event_predictions.json", {"predictions": [{"categoryId": "cat1", "categoryName": "Best Picture", "nominationId": "cat1n0",
                                                  "nomineeName": "Oppenheimer", "predictedAt": "2026-02-02T10:00:00.000Z",
                                                  "isCorrect": None, "pointsEarned": 0}],
                                 "totalPoints": 40, "correctPredictions": 4, "totalPredictions": 7, "rank": 2})

tmpl = [("181913649", "Drake Hotline Bling", "https://i.imgflip.com/30b1gx.jpg", 1200, 1200, 2),
        ("112126428", "Distracted Boyfriend", "https://i.imgflip.com/1ur9b0.jpg", 1200, 800, 3),
        ("87743020", "Two Buttons", "https://i.imgflip.com/1g8my4.jpg", 600, 908, 3),
        ("129242436", "Change My Mind", "https://i.imgflip.com/24y43o.jpg", 482, 361, 1)]
write("meme_templates.json", [{"id": i, "name": n, "url": u, "width": w, "height": h, "box_count": b} for i, n, u, w, h, b in tmpl])
memes = [{"_id": "m%d" % k, "userId": "u%d" % (k + 1), "tmdbId": mid, "tmdbType": "movie", "title": BY_ID[mid][1],
          "posterPath": BY_ID[mid][8], "templateId": tmpl[k][0], "templateName": tmpl[k][1],
          "captions": {"0": a, "1": b}, "memeUrl": tmpl[k][2], "creationMethod": "ai" if k % 2 else "manual", "isPublic": True,
          "likes": 40 + k * 17, "shares": 5 + k, "createdAt": "2026-03-0%dT10:00:00.000Z" % (k + 1), "updatedAt": "2026-03-0%dT10:00:00.000Z" % (k + 1)}
         for k, (mid, a, b) in enumerate([(27205, "Explaining Inception", "Everyone nodding politely"), (157336, "Black hole: 1 hour", "Earth: 7 years"),
                                          (603, "Red pill", "Blue pill"), (550, "First rule of Fight Club", "Rewatching it for the 5th time")])]
write("memes_community.json", {"memes": memes, "total": len(memes), "page": 1, "limit": 20, "hasMore": False})
write("memes_my.json", {"memes": memes[:1], "total": 1, "page": 1, "limit": 20, "hasMore": False})
write("meme_one.json", memes[0])
write("meme_search.json", {"results": [{"id": c[0], "title": c[1], "poster_path": c[8], "backdrop_path": c[9], "overview": c[12],
                                       "media_type": "movie", "release_date": f"{c[2]}-07-15"} for c in CATALOG[:6]]})

chars = [{"_id": "ch1", "name": "Dom Cobb", "source_media": "Inception", "tmdb_id": 27205, "avatar_url": None,
          "avatar_source_url": "https://ui-avatars.com/api/?name=Dom+Cobb&background=7d3c98&color=fff&size=256",
          "tvdb_character_id": None, "media_type": "movie"},
         {"_id": "ch2", "name": "Neo", "source_media": "The Matrix", "tmdb_id": 603, "avatar_url": None,
          "avatar_source_url": "https://ui-avatars.com/api/?name=Neo&background=0f2e1c&color=fff&size=256",
          "tvdb_character_id": None, "media_type": "movie"}]
write("characters_chats.json", [{"chatId": "cc1", "character": chars[0], "lastMessage": "Never stop questioning what's real.",
                                 "lastMessageRole": "assistant", "lastMessageAt": "2026-03-03T22:00:00.000Z"},
                                {"chatId": "cc2", "character": chars[1], "lastMessage": "There is no spoon.",
                                 "lastMessageRole": "assistant", "lastMessageAt": "2026-03-02T20:10:00.000Z"}])
write("characters_chat.json", {"chatId": "cc1", "character": chars[0], "messages": [
    {"_id": "mm1", "role": "user", "content": "Is the top still spinning?", "createdAt": "2026-03-03T21:58:00.000Z"},
    {"_id": "mm2", "role": "assistant", "content": "Never stop questioning what's real.", "createdAt": "2026-03-03T22:00:00.000Z"}]})
write("character_new.json", chars[0])
cine_chars = [{"id": "ct1", "name": "Dom Cobb", "movie": "Inception", "avatarUrl": "https://ui-avatars.com/api/?name=Dom+Cobb&background=7d3c98&color=fff&size=256",
               "greeting": "You mustn't be afraid to dream a little bigger. Ask me anything about the dream heist.", "role": "Actor", "character": "Cobb", "movieTitle": "Inception"},
              {"id": "ct2", "name": "Christopher Nolan", "movie": "Interstellar", "avatarUrl": "https://ui-avatars.com/api/?name=Christopher+Nolan&background=1b2a41&color=fff&size=256",
               "greeting": "Time is the real antagonist. What do you want to know?", "role": "Director", "character": None, "movieTitle": "Interstellar"},
              {"id": "ct3", "name": "Neo", "movie": "The Matrix", "avatarUrl": "https://ui-avatars.com/api/?name=Neo&background=0f2e1c&color=fff&size=256",
               "greeting": "I know kung fu. Want the red pill or the blue pill?", "role": "Actor", "character": "Neo", "movieTitle": "The Matrix"}]
write("cinetalk_characters.json", cine_chars)
for k, r in enumerate(["That's a great question. In my world, the answer is rarely what it seems at first.",
                       "Funny you should ask: the scene was shot practically, no green screen, just a lot of rehearsal.",
                       "If you liked that, you would probably enjoy Blade Runner 2049 and Arrival next."]):
    write(f"cinetalk_reply_{k}.json", {"response": r})
write("cineear.json", {"success": True, "confidence": 0.94, "type": "movie", "title": "Interstellar", "year": 2014,
                       "scene_type": "Docking sequence", "actors_detected": ["Matthew McConaughey", "Anne Hathaway"],
                       "audio_signature": {"music_style": "Organ-driven orchestral", "dominant_emotion": "Awe", "environment": "Space station"},
                       "psychological_impact": "Builds tension through rising organ chords and silence.",
                       "recommendations": {"similar": ["Arrival", "Gravity"], "opposite": ["The Hangover"], "hidden_gem": "Moon"},
                       "blind_mode_question": "Which planet did the crew visit first?", "social_message": "Identified Interstellar with MOVIQ!",
                       "transcription": "Do not go gentle into that good night."})
write("youtube_results.json", [{"videoId": "zSWdZVtXT7E", "url": "https://www.youtube.com/watch?v=zSWdZVtXT7E", "title": "Interstellar - Review",
                                "channel_name": "Cinema Reviews", "description": "A spoiler-free review of Interstellar.",
                                "embedUrl": "https://www.youtube.com/embed/zSWdZVtXT7E", "thumbnailUrl": "https://i.ytimg.com/vi/zSWdZVtXT7E/hqdefault.jpg"},
                               {"videoId": "YoHD9XEInc0", "url": "https://www.youtube.com/watch?v=YoHD9XEInc0", "title": "Inception - Explained",
                                "channel_name": "Film Theory Lab", "description": "Breaking down the layers of Inception.",
                                "embedUrl": "https://www.youtube.com/embed/YoHD9XEInc0", "thumbnailUrl": "https://i.ytimg.com/vi/YoHD9XEInc0/hqdefault.jpg"}])
dc = BY_ID[27205]
actor = {"id": 6193, "name": "Leonardo DiCaprio", "biography": "American actor and producer known for intense, transformative performances and a long collaboration with Martin Scorsese.",
         "birthday": "1974-11-11", "placeOfBirth": "Los Angeles, California, USA", "knownForDepartment": "Acting", "profilePath": None,
         "popularity": 42.1, "gender": 2, "alsoKnownAs": ["Leo"], "totalMovies": 52, "averageRating": "7.6",
         "topGenres": ["Drama", "Thriller", "Science Fiction"], "profileImages": [],
         "recentMovies": [{"id": str(dc[0]), "title": dc[1], "character": "Cobb", "releaseDate": f"{dc[2]}-07-15", "posterPath": dc[8],
                           "posterUrl": IMG + "w500" + dc[8], "rating": dc[3]}],
         "genreDistribution": [{"genre": "Drama", "count": 24, "percentage": 46.2}, {"genre": "Thriller", "count": 14, "percentage": 26.9}],
         "decadeStats": [{"decade": "2010s", "movieCount": 12, "averageRating": 7.8, "topGenre": "Drama", "bestMovie": "Inception"}]}
write("actor.json", actor)
write("rumors.json", [{"id": "ru1", "actorId": 6193, "actorName": "Leonardo DiCaprio", "actorProfileUrl": None, "type": "upcoming_project",
                       "title": "New collaboration with Scorsese in development", "content": "Sources say a new period drama is in early development.",
                       "imageUrl": None, "date": "2026-03-01", "source": "TMDB", "verified": True}])

print("generated", len(os.listdir(OUT)), "files in", os.path.abspath(OUT))
