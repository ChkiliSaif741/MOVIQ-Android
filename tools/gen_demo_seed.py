#!/usr/bin/env python3
"""Builds app/src/main/assets/demo/seed.json: the starting database of the in-app fake backend
(app/src/main/java/tn/esprit/MOVIQ/demo/FakeBackend.kt) used by `-Pdemo=true` builds.

Run from the repo root:  python3 tools/gen_demo_seed.py
Every launch of the demo app starts from this same data, so results are always the same.
"""
import json
import os

OUT = os.path.join(os.path.dirname(__file__), "..", "app", "src", "main", "assets", "demo", "seed.json")
IMG = "https://image.tmdb.org/t/p/"

# tmdbId, title, year, rating, runtime, genres, director, cast (actor, character), poster, backdrop (or None),
# trailer key (or None), color, country, company, writer, synopsis
M = [
    (27205, "Inception", 2010, 8.4, 148, ["Action", "Science Fiction", "Thriller"], "Christopher Nolan",
     [("Leonardo DiCaprio", "Cobb"), ("Joseph Gordon-Levitt", "Arthur"), ("Elliot Page", "Ariadne"), ("Tom Hardy", "Eames")],
     "/ljsZTbVsrQSqZgWeep2B1QiDKuh.jpg", "/s3TBrRGB1iav7gFOCNx3H31MoES.jpg", "YoHD9XEInc0", "#1B2A41", "US", "Syncopy", "Christopher Nolan",
     "A thief who steals secrets from inside dreams is offered one last job: plant an idea instead of taking one."),
    (157336, "Interstellar", 2014, 8.4, 169, ["Adventure", "Drama", "Science Fiction"], "Christopher Nolan",
     [("Matthew McConaughey", "Cooper"), ("Anne Hathaway", "Brand"), ("Jessica Chastain", "Murph"), ("Michael Caine", "Professor Brand")],
     "/gEU2QniE6E77NI6lCU6MxlNBvIx.jpg", "/xJHokMbljvjADYdit5fK5VQsXEG.jpg", "zSWdZVtXT7E", "#0B1F3A", "US", "Syncopy", "Jonathan Nolan",
     "With Earth dying, a former pilot leads a crew through a wormhole in search of a new home for humanity."),
    (155, "The Dark Knight", 2008, 8.5, 152, ["Drama", "Action", "Crime", "Thriller"], "Christopher Nolan",
     [("Christian Bale", "Bruce Wayne"), ("Heath Ledger", "Joker"), ("Aaron Eckhart", "Harvey Dent"), ("Gary Oldman", "Gordon")],
     "/qJ2tW6WMUDux911r6m7haRef0WH.jpg", "/nMKdUUepR0i5zn0y1T4CsSB5chy.jpg", "EXeTwQWrcwY", "#1A1A1A", "US", "Warner Bros. Pictures", "Jonathan Nolan",
     "Batman raises the stakes in his war on crime as the Joker pushes Gotham into chaos."),
    (550, "Fight Club", 1999, 8.4, 139, ["Drama", "Thriller"], "David Fincher",
     [("Brad Pitt", "Tyler Durden"), ("Edward Norton", "The Narrator"), ("Helena Bonham Carter", "Marla Singer")],
     "/pB8BM7pdSp6B6Ih7QZ4DrQ3PmJK.jpg", "/hZkgoQYus5vegHoetLkCJzb17zJ.jpg", "qtRKdVHc-cE", "#3B2A1A", "US", "20th Century Fox", "Jim Uhls",
     "An insomniac office worker and a soap salesman start an underground club that spirals out of control."),
    (680, "Pulp Fiction", 1994, 8.5, 154, ["Thriller", "Crime"], "Quentin Tarantino",
     [("John Travolta", "Vincent Vega"), ("Samuel L. Jackson", "Jules Winnfield"), ("Uma Thurman", "Mia Wallace"), ("Bruce Willis", "Butch")],
     "/d5iIlFn5s0ImszYzBPb8JPIfbXD.jpg", "/suaEOtk1N1sgg2MTM7oZd2cfVp3.jpg", "s7EdQ4FqbhY", "#4A2A0F", "US", "Miramax", "Quentin Tarantino",
     "The lives of two hitmen, a boxer and a gangster's wife intertwine in four tales of violence and redemption."),
    (603, "The Matrix", 1999, 8.2, 136, ["Action", "Science Fiction"], "Lana Wachowski",
     [("Keanu Reeves", "Neo"), ("Laurence Fishburne", "Morpheus"), ("Carrie-Anne Moss", "Trinity"), ("Hugo Weaving", "Agent Smith")],
     "/f89U3ADr1oiB1s9GkdPOEpXUk5H.jpg", "/fNG7i7RqMErkcqhohV2a6cV1Ehy.jpg", "vKQi3bBA1y8", "#0F2E1C", "US", "Warner Bros. Pictures", "Lilly Wachowski",
     "A hacker learns that reality is a simulation and joins a rebellion against the machines that built it."),
    (496243, "Parasite", 2019, 8.5, 133, ["Comedy", "Thriller", "Drama"], "Bong Joon-ho",
     [("Song Kang-ho", "Kim Ki-taek"), ("Lee Sun-kyun", "Park Dong-ik"), ("Cho Yeo-jeong", "Choi Yeon-gyo"), ("Choi Woo-shik", "Kim Ki-woo")],
     "/7IiTTgloJzvGI1TAYymCfbfl3vT.jpg", "/TU9NIjwzjoKPwQHoHshkFcQUCG.jpg", "5xH0HfJHsaY", "#243B2F", "KR", "Barunson E&A", "Bong Joon-ho",
     "A poor family schemes its way into the lives of a wealthy household, with consequences nobody planned."),
    (129, "Spirited Away", 2001, 8.5, 125, ["Animation", "Family", "Fantasy"], "Hayao Miyazaki",
     [("Rumi Hiiragi", "Chihiro"), ("Miyu Irino", "Haku"), ("Mari Natsuki", "Yubaba")],
     "/39wmItIWsg5sZMyRUHLkWBcuVCM.jpg", "/Ab8mkHmkYADjU7wQiOkia9BzGvS.jpg", "ByXuk9QqQkk", "#3E2A5C", "JP", "Studio Ghibli", "Hayao Miyazaki",
     "A girl wandering into a world of spirits must work in a bathhouse to free her parents."),
    (238, "The Godfather", 1972, 8.7, 175, ["Drama", "Crime"], "Francis Ford Coppola",
     [("Marlon Brando", "Vito Corleone"), ("Al Pacino", "Michael Corleone"), ("James Caan", "Sonny"), ("Diane Keaton", "Kay Adams")],
     "/3bhkrj58Vtu7enYsRolD1fZdja1.jpg", "/tmU7GeKVybMWFButWEGl2M4GeiP.jpg", "sY1S34973zA", "#2B1A10", "US", "Paramount Pictures", "Mario Puzo",
     "The aging patriarch of a crime dynasty hands control to his reluctant youngest son."),
    (244786, "Whiplash", 2014, 8.4, 107, ["Drama", "Music"], "Damien Chazelle",
     [("Miles Teller", "Andrew Neiman"), ("J.K. Simmons", "Terence Fletcher"), ("Paul Reiser", "Jim Neiman")],
     "/7fn624j5lj3xTme2SgiLCeuedmO.jpg", "/6bbZ6XyvgfjhQwbplnUh1LSj1ky.jpg", "7d_jQycdQGo", "#3A2410", "US", "Blumhouse Productions", "Damien Chazelle",
     "A young jazz drummer is pushed to the edge by an abusive conservatory instructor."),
    (438631, "Dune", 2021, 7.8, 155, ["Science Fiction", "Adventure"], "Denis Villeneuve",
     [("Timothée Chalamet", "Paul Atreides"), ("Rebecca Ferguson", "Lady Jessica"), ("Oscar Isaac", "Duke Leto"), ("Zendaya", "Chani")],
     "/d5NXSklXo0qyIYkgV94XAgMIckC.jpg", "/jYEW5xZkZk2WTrdbMGAPFuBqbDc.jpg", "n9xhJrPXop4", "#5A3A1A", "US", "Legendary Pictures", "Eric Roth",
     "A noble heir is thrust into a war for control of the desert planet Arrakis and its priceless spice."),
    (693134, "Dune: Part Two", 2024, 8.2, 167, ["Science Fiction", "Adventure"], "Denis Villeneuve",
     [("Timothée Chalamet", "Paul Atreides"), ("Zendaya", "Chani"), ("Rebecca Ferguson", "Lady Jessica"), ("Austin Butler", "Feyd-Rautha")],
     "/1pdfLvkbY9ohJlCjQH2CZjjYVvJ.jpg", "/xOMo8BRK7PfcJv9JCnx7s5hj0PX.jpg", "Way9Dexny3w", "#6A4A1A", "US", "Legendary Pictures", "Jon Spaihts",
     "Paul unites with Chani and the Fremen on a path of revenge against those who destroyed his family."),
    (872585, "Oppenheimer", 2023, 8.1, 181, ["Drama", "History"], "Christopher Nolan",
     [("Cillian Murphy", "J. Robert Oppenheimer"), ("Emily Blunt", "Kitty Oppenheimer"), ("Robert Downey Jr.", "Lewis Strauss"), ("Matt Damon", "Leslie Groves")],
     "/8Gxv8gSFCU0XGDykEGv7zR1n2ua.jpg", "/fm6KqXpk3M2HVveHwCrBSSBaO0V.jpg", "uYPbbksJxIg", "#3B1F0F", "US", "Syncopy", "Christopher Nolan",
     "The story of the physicist who led the Manhattan Project and the weight of what it unleashed."),
    (545611, "Everything Everywhere All at Once", 2022, 7.8, 139, ["Action", "Adventure", "Science Fiction"], "Daniel Kwan",
     [("Michelle Yeoh", "Evelyn Wang"), ("Stephanie Hsu", "Joy Wang"), ("Ke Huy Quan", "Waymond Wang"), ("Jamie Lee Curtis", "Deirdre")],
     "/w3LxiVYdWWRvEVdn5RYq6jIqkb1.jpg", "/ss0Os3uWJfQAENILHZUdX8Tt1OC.jpg", "wxN1T1uxQ2g", "#3A1F4A", "US", "A24", "Daniel Scheinert",
     "A laundromat owner is pulled into a multiverse war and discovers she may be the only one who can stop it."),
    (335984, "Blade Runner 2049", 2017, 7.6, 164, ["Science Fiction", "Drama"], "Denis Villeneuve",
     [("Ryan Gosling", "K"), ("Harrison Ford", "Rick Deckard"), ("Ana de Armas", "Joi")],
     "/gajva2L0rPYkEWjzgKTDpzG6Hkt.jpg", "/ilRyazdMJwN05exqhwK4tMKBYZs.jpg", "gCcx85zbxz4", "#4A2A1A", "US", "Alcon Entertainment", "Hampton Fancher",
     "A new blade runner unearths a secret that could plunge what remains of society into chaos."),
    (76341, "Mad Max: Fury Road", 2015, 7.6, 120, ["Action", "Adventure", "Science Fiction"], "George Miller",
     [("Tom Hardy", "Max Rockatansky"), ("Charlize Theron", "Furiosa"), ("Nicholas Hoult", "Nux")],
     "/8tZYtuWezp8JbcsvHYO0O46tFbo.jpg", "/phszHPFVhPHhMZgo0fWTKORKPOX.jpg", "hEJnMQG9ev8", "#5A2A0A", "AU", "Village Roadshow Pictures", "George Miller",
     "In a desert wasteland, a drifter and a rebel warrior flee a tyrant across a lawless road."),
    (324857, "Spider-Man: Into the Spider-Verse", 2018, 8.4, 117, ["Animation", "Action", "Adventure"], "Peter Ramsey",
     [("Shameik Moore", "Miles Morales"), ("Jake Johnson", "Peter B. Parker"), ("Hailee Steinfeld", "Gwen Stacy")],
     "/8Vt6mWEReuy4Of61Lnj5Xj704m8.jpg", "/7d6EY00g1c39SGZOoCJ5Py9nNth.jpg", "tg52up16eq0", "#2A1A5A", "US", "Sony Pictures Animation", "Phil Lord",
     "Teen Miles Morales becomes Spider-Man and meets spider-people from other dimensions."),
    (475557, "Joker", 2019, 8.1, 122, ["Crime", "Thriller", "Drama"], "Todd Phillips",
     [("Joaquin Phoenix", "Arthur Fleck"), ("Robert De Niro", "Murray Franklin"), ("Zazie Beetz", "Sophie")],
     "/udDclJoHjfjb8Ekgsd4FDteOkCU.jpg", "/n6bUvigpRFqSwmPp1m2YADdbRBc.jpg", "zAGVQLHvwOY", "#3A2A0A", "US", "Warner Bros. Pictures", "Scott Silver",
     "A failed comedian descends into madness and becomes Gotham's symbol of chaos."),
    (98, "Gladiator", 2000, 8.2, 155, ["Action", "Drama", "Adventure"], "Ridley Scott",
     [("Russell Crowe", "Maximus"), ("Joaquin Phoenix", "Commodus"), ("Connie Nielsen", "Lucilla")],
     "/ty8TGRuvJLPUmAR1H1nRIsgwvim.jpg", None, "owK1qxDselE", "#4A3A1A", "US", "DreamWorks Pictures", "David Franzoni",
     "A betrayed Roman general becomes a gladiator and sets out to avenge his family."),
    (278, "The Shawshank Redemption", 1994, 8.7, 142, ["Drama", "Crime"], "Frank Darabont",
     [("Tim Robbins", "Andy Dufresne"), ("Morgan Freeman", "Red"), ("Bob Gunton", "Warden Norton")],
     "/9cqNxx0GxF0bflZmeSMuL5tnGzr.jpg", None, None, "#2A2A3A", "US", "Castle Rock Entertainment", "Frank Darabont",
     "A banker sentenced to life in prison finds hope and friendship over two decades behind bars."),
    (13, "Forrest Gump", 1994, 8.5, 142, ["Comedy", "Drama", "Romance"], "Robert Zemeckis",
     [("Tom Hanks", "Forrest Gump"), ("Robin Wright", "Jenny"), ("Gary Sinise", "Lt. Dan")],
     "/arw2vcBveWOVZr6pxd9XTd1TdQa.jpg", None, None, "#3A4A2A", "US", "Paramount Pictures", "Eric Roth",
     "A kind man with a simple outlook witnesses and shapes decades of American history."),
    (346698, "Barbie", 2023, 7.0, 114, ["Comedy", "Adventure", "Fantasy"], "Greta Gerwig",
     [("Margot Robbie", "Barbie"), ("Ryan Gosling", "Ken"), ("America Ferrera", "Gloria")],
     "/iuFNMS8U5cb6xfzi51Dbkovj7vM.jpg", None, None, "#C2407A", "US", "Warner Bros. Pictures", "Greta Gerwig",
     "Barbie leaves the perfect world of Barbieland and discovers the joys and perils of the real one."),
    (634649, "Spider-Man: No Way Home", 2021, 7.9, 148, ["Action", "Adventure", "Science Fiction"], "Jon Watts",
     [("Tom Holland", "Peter Parker"), ("Zendaya", "MJ"), ("Benedict Cumberbatch", "Doctor Strange")],
     "/1g0dhYtq4irTY1GPXvft6k4YLjm.jpg", None, None, "#2A1A3A", "US", "Marvel Studios", "Chris McKenna",
     "With his identity revealed, Peter asks Doctor Strange for help, and the multiverse breaks open."),
    (361743, "Top Gun: Maverick", 2022, 8.2, 131, ["Action", "Drama"], "Joseph Kosinski",
     [("Tom Cruise", "Maverick"), ("Miles Teller", "Rooster"), ("Jennifer Connelly", "Penny")],
     "/62HCnUTziyWcpDaBO2i1DX17ljH.jpg", None, None, "#4A3A2A", "US", "Paramount Pictures", "Ehren Kruger",
     "Maverick returns to train a group of young pilots for a near-impossible mission."),
    (414906, "The Batman", 2022, 7.7, 177, ["Crime", "Mystery", "Thriller"], "Matt Reeves",
     [("Robert Pattinson", "Bruce Wayne"), ("Zoë Kravitz", "Selina Kyle"), ("Paul Dano", "The Riddler")],
     "/74xTEgt7R36Fpooo50r9T25onhq.jpg", None, None, "#3A0A0A", "US", "Warner Bros. Pictures", "Peter Craig",
     "In his second year fighting crime, Batman follows the Riddler's trail into Gotham's corruption."),
    (313369, "La La Land", 2016, 7.9, 128, ["Comedy", "Drama", "Romance", "Music"], "Damien Chazelle",
     [("Ryan Gosling", "Sebastian"), ("Emma Stone", "Mia"), ("John Legend", "Keith")],
     "/uDO8zWDhfWwoFdKS4fzkUJt0Rf0.jpg", None, None, "#2A2A5A", "US", "Lionsgate", "Damien Chazelle",
     "A jazz pianist and an aspiring actress fall in love while chasing their dreams in Los Angeles."),
    (419430, "Get Out", 2017, 7.6, 104, ["Mystery", "Thriller", "Horror"], "Jordan Peele",
     [("Daniel Kaluuya", "Chris Washington"), ("Allison Williams", "Rose Armitage"), ("Bradley Whitford", "Dean Armitage")],
     "/tFXcEccSQMf3lfhfXKSU9iRBpa3.jpg", None, None, "#1A2A1A", "US", "Blumhouse Productions", "Jordan Peele",
     "A young man's visit to his girlfriend's family estate becomes a nightmare."),
    (329865, "Arrival", 2016, 7.6, 116, ["Drama", "Science Fiction", "Mystery"], "Denis Villeneuve",
     [("Amy Adams", "Louise Banks"), ("Jeremy Renner", "Ian Donnelly"), ("Forest Whitaker", "Colonel Weber")],
     "/x2FJsf1ElAgr63Y3PNPtJrcmpoe.jpg", None, None, "#3A4A4A", "US", "Lava Bear Films", "Eric Heisserer",
     "A linguist races to communicate with mysterious visitors before tensions turn into war."),
    (546554, "Knives Out", 2019, 7.8, 130, ["Comedy", "Crime", "Mystery"], "Rian Johnson",
     [("Daniel Craig", "Benoit Blanc"), ("Ana de Armas", "Marta Cabrera"), ("Chris Evans", "Ransom Drysdale")],
     "/pThyQovXQrw2m0s9x82twj48Jq4.jpg", None, None, "#4A2A1A", "US", "Lionsgate", "Rian Johnson",
     "A detective investigates the death of a wealthy crime novelist and his very suspicious family."),
    (120, "The Lord of the Rings: The Fellowship of the Ring", 2001, 8.4, 179, ["Adventure", "Fantasy", "Action"], "Peter Jackson",
     [("Elijah Wood", "Frodo"), ("Ian McKellen", "Gandalf"), ("Viggo Mortensen", "Aragorn"), ("Orlando Bloom", "Legolas")],
     "/6oom5QYQ2yQTMJIbnvbkBL9cHo6.jpg", None, None, "#2A3A1A", "NZ", "New Line Cinema", "Fran Walsh",
     "A hobbit sets out with eight companions to destroy a ring that could doom Middle-earth."),
    (671, "Harry Potter and the Philosopher's Stone", 2001, 7.9, 152, ["Adventure", "Fantasy", "Family"], "Chris Columbus",
     [("Daniel Radcliffe", "Harry Potter"), ("Emma Watson", "Hermione Granger"), ("Rupert Grint", "Ron Weasley")],
     "/wuMc08IPKEatf9rnMNXvIDxqP4W.jpg", None, None, "#3A2A1A", "GB", "Heyday Films", "Steve Kloves",
     "An orphan discovers he is a wizard and begins his first year at Hogwarts."),
    (105, "Back to the Future", 1985, 8.3, 116, ["Adventure", "Comedy", "Science Fiction"], "Robert Zemeckis",
     [("Michael J. Fox", "Marty McFly"), ("Christopher Lloyd", "Doc Brown"), ("Lea Thompson", "Lorraine")],
     "/fNOH9f1aA7XRTzl1sAOx9iF553Q.jpg", None, None, "#4A2A0A", "US", "Amblin Entertainment", "Bob Gale",
     "A teenager is accidentally sent thirty years into the past in a time-traveling DeLorean."),
    (329, "Jurassic Park", 1993, 7.9, 127, ["Adventure", "Science Fiction"], "Steven Spielberg",
     [("Sam Neill", "Alan Grant"), ("Laura Dern", "Ellie Sattler"), ("Jeff Goldblum", "Ian Malcolm")],
     "/oU7Oq2kFAAlGqbU4VoAE36g4hoI.jpg", None, None, "#2A3A2A", "US", "Amblin Entertainment", "Michael Crichton",
     "A theme park of cloned dinosaurs goes terribly wrong during a preview tour."),
    (348, "Alien", 1979, 8.2, 117, ["Horror", "Science Fiction"], "Ridley Scott",
     [("Sigourney Weaver", "Ripley"), ("Tom Skerritt", "Dallas"), ("John Hurt", "Kane")],
     "/vfrQk5IPloGg1v9Rzbh2Eg3VGyM.jpg", None, None, "#0A1A1A", "GB", "Brandywine Productions", "Dan O'Bannon",
     "The crew of a commercial spacecraft encounters a deadly lifeform after answering a distress call."),
    (354912, "Coco", 2017, 8.2, 105, ["Family", "Animation", "Fantasy", "Music"], "Lee Unkrich",
     [("Anthony Gonzalez", "Miguel"), ("Gael García Bernal", "Héctor"), ("Benjamin Bratt", "Ernesto de la Cruz")],
     "/gGEsBPAijhVUFoiNpgZXqRVWJt2.jpg", None, None, "#5A2A4A", "US", "Pixar", "Adrian Molina",
     "A boy who dreams of music journeys to the Land of the Dead to uncover his family's history."),
    (862, "Toy Story", 1995, 8.0, 81, ["Animation", "Adventure", "Family", "Comedy"], "John Lasseter",
     [("Tom Hanks", "Woody"), ("Tim Allen", "Buzz Lightyear"), ("Don Rickles", "Mr. Potato Head")],
     "/uXDfjJbdP4ijW5hWSBrPrlKpxab.jpg", None, None, "#2A4A6A", "US", "Pixar", "Joss Whedon",
     "A cowboy doll feels threatened when a flashy space ranger becomes his owner's favorite toy."),
    (8587, "The Lion King", 1994, 8.3, 89, ["Family", "Animation", "Drama"], "Roger Allers",
     [("Matthew Broderick", "Simba"), ("James Earl Jones", "Mufasa"), ("Jeremy Irons", "Scar")],
     "/sKCr78MXSLixwmZ8DyJLrpMsd15.jpg", None, None, "#6A4A1A", "US", "Walt Disney Pictures", "Irene Mecchi",
     "A young lion prince flees his kingdom after his father's death, and must return to reclaim it."),
    (808, "Shrek", 2001, 7.7, 90, ["Animation", "Comedy", "Fantasy", "Family"], "Andrew Adamson",
     [("Mike Myers", "Shrek"), ("Eddie Murphy", "Donkey"), ("Cameron Diaz", "Fiona")],
     "/iB64vpL3dIObOtMZgX3RqdVdQDc.jpg", None, None, "#3A5A1A", "US", "DreamWorks Animation", "Ted Elliott",
     "An ogre's swamp is overrun by fairy-tale creatures, so he strikes a deal to rescue a princess."),
]

UPCOMING = [(1022789, "Inside Out 2", 2026, 7.6, 96, ["Animation", "Family", "Comedy"], "Kelsey Mann",
             [("Amy Poehler", "Joy"), ("Maya Hawke", "Anxiety")], "/vpnVM9B6NMmQpWeZvzLvDESb2QY.jpg", None, None, "#4A2A6A",
             "US", "Pixar", "Meg LeFauve", "Riley's mind welcomes new emotions as she becomes a teenager.")]

LANG = {"US": "English", "GB": "English", "AU": "English", "NZ": "English", "KR": "Korean", "JP": "Japanese"}
LANGCODE = {"English": "en", "Korean": "ko", "Japanese": "ja"}


def slug_id(s):
    return abs(hash_str(s)) % 900000 + 100000


def hash_str(s):
    h = 0
    for ch in s:
        h = (h * 31 + ord(ch)) & 0x7FFFFFFF
    return h


def movie(c, upcoming=False):
    (mid, title, year, rating, runtime, genres, director, cast, poster, backdrop, trailer, color, country, company, writer, syn) = c
    lang = LANG[country]
    return {
        "id": str(mid), "title": title, "synopsis": syn, "genre": genres, "duration": runtime,
        "releaseDate": f"{year}-{(mid % 12) + 1:02d}-{(mid % 27) + 1:02d}",
        "posterUrl": IMG + "w500" + poster,
        "backdropUrl": IMG + ("w1280" + backdrop if backdrop else "w780" + poster),
        "rating": rating, "actors": [a for a, _ in cast], "director": director, "tmdbId": mid,
        "trailerUrl": f"https://www.youtube.com/watch?v={trailer}" if trailer else None,
        "cast": [{"id": slug_id(a), "name": a, "character": ch, "profilePath": None} for a, ch in cast],
        "originalLanguage": LANGCODE[lang], "language": lang,
        "budget": f"${40 + (mid % 160)}M", "revenue": 150000000 + (mid % 900) * 1000000,
        "dominantColor": color,
        # extra seed fields (ignored by the app's models)
        "country": country, "company": {"id": slug_id(company) % 9000 + 1, "name": company},
        "writer": {"id": slug_id(writer), "name": writer, "job": "Screenplay"}, "trailerKey": trailer,
        "upcoming": upcoming, "year": year,
    }


movies = [movie(c) for c in M] + [movie(c, True) for c in UPCOMING]

SHOWS = [
    {"id": "305288", "name": "Stranger Things", "type": "series", "poster": IMG + "w500/49WJfeN0moxb9IPfGn8AIqMGskD.jpg",
     "characters": [["Eleven", "Millie Bobby Brown"], ["Mike Wheeler", "Finn Wolfhard"], ["Jim Hopper", "David Harbour"], ["Steve Harrington", "Joe Keery"]],
     "seasons": [8, 9, 8, 9, 8]},
    {"id": "81189", "name": "Breaking Bad", "type": "series", "poster": IMG + "w500/ggFHVNu6YYI5L9pCfOacjizRGt.jpg",
     "characters": [["Walter White", "Bryan Cranston"], ["Jesse Pinkman", "Aaron Paul"], ["Saul Goodman", "Bob Odenkirk"]],
     "seasons": [7, 13, 13, 13, 16]},
    {"id": "121361", "name": "Game of Thrones", "type": "series", "poster": IMG + "w500/1XS1oqL89opfnbLl8WnZY1O1uJx.jpg",
     "characters": [["Jon Snow", "Kit Harington"], ["Daenerys Targaryen", "Emilia Clarke"], ["Tyrion Lannister", "Peter Dinklage"]],
     "seasons": [10, 10, 10, 10, 10, 10, 7, 6]},
    {"id": "73244", "name": "The Office", "type": "series", "poster": IMG + "w500/7DJKHzAi83BmQrWLrYYOqcoKfhR.jpg",
     "characters": [["Michael Scott", "Steve Carell"], ["Dwight Schrute", "Rainn Wilson"], ["Jim Halpert", "John Krasinski"]],
     "seasons": [6, 22, 25, 19, 28, 26, 26, 24, 25]},
]

ME = {"_id": "demo-user-1", "email": "saif.chekili@moviq.app", "username": "Saif", "dateOfBirth": "2001-05-14",
      "gender": "boy", "bio": "Cinephile. Sci-fi and slow burns.", "avatar": None, "country": "Tunisia",
      "preferredLanguages": ["English", "French", "Arabic"], "favoriteGenres": ["Science Fiction", "Thriller", "Drama"],
      "watchFrequency": "Weekly", "hasCompletedSetup": True}

USERS = [
    {"_id": "u1", "gender": "boy", "email": "cinephilex@moviq.app", "username": "CinephileX", "avatar": None, "hasCompletedSetup": True},
    {"_id": "u2", "gender": "girl", "email": "noirnina@moviq.app", "username": "NoirNina", "avatar": None, "hasCompletedSetup": True},
    {"_id": "u3", "gender": "boy", "email": "reelrami@moviq.app", "username": "ReelRami", "avatar": None, "hasCompletedSetup": True},
    {"_id": "u4", "gender": "boy", "email": "popcornpete@moviq.app", "username": "PopcornPete", "avatar": None, "hasCompletedSetup": True},
    {"_id": "u5", "gender": "girl", "email": "lina.frames@moviq.app", "username": "LinaFrames", "avatar": None, "hasCompletedSetup": True},
]

POSTS = [
    ("p1", "u1", 157336, "Interstellar's docking scene still gives me goosebumps. The organ score is doing half the work.", "excited", ["interstellar", "nolan", "soundtrack"], 128, "2026-10-14T18:30:00.000Z"),
    ("p2", "u2", 496243, "Parasite deserves every award it got. The staircase shots tell the whole story without a word.", "thriller", ["parasite", "bongjoonho"], 96, "2026-10-13T21:10:00.000Z"),
    ("p3", "u3", 129, "Rewatched Spirited Away tonight. Still the most comforting movie ever made.", "happy", ["ghibli", "classic"], 210, "2026-10-12T20:00:00.000Z"),
    ("p4", "demo-user-1", 693134, "Dune: Part Two in IMAX was unreal. The sound design alone is worth the ticket.", "excited", ["dune", "scifi", "imax"], 64, "2026-10-11T19:45:00.000Z"),
    ("p5", "u2", 550, "Fight Club hits differently at 25 than it did at 15.", "neutral", ["fightclub", "fincher"], 87, "2026-10-10T23:05:00.000Z"),
    ("p6", "u4", 419430, "Get Out is a perfect horror movie and I will not be taking questions.", "thriller", ["horror", "jordanpeele"], 143, "2026-10-09T17:20:00.000Z"),
    ("p7", "u5", 313369, "La La Land's epilogue is the most bittersweet ten minutes in cinema.", "sad", ["lalaland", "musical"], 119, "2026-10-08T22:40:00.000Z"),
]
COMMENTS = {
    "p1": [("u2", "Hans Zimmer cooked on this one."), ("u3", "Watching it in IMAX changed my life."), ("u5", "That ending, though!")],
    "p2": [("u1", "The peach scene. Genius."), ("u4", "Bong Joon-ho never misses.")],
    "p3": [("u1", "No-Face is my spirit animal."), ("demo-user-1", "The train scene is pure peace.")],
    "p4": [("u3", "Austin Butler was terrifying."), ("u5", "Sandworm riding in IMAX!")],
    "p5": [("u3", "First rule: we don't talk about it.")],
    "p6": [("u1", "The tea cup scene lives rent free in my head.")],
    "p7": [("u2", "I'm still not over it.")],
}

ARTICLES = [
    ("art1", 872585, "Oppenheimer sweeps the season: what it means for big auteur films", "Jamie Cole"),
    ("art2", 693134, "Dune: Part Two and the sound design that shook theaters", "Priya Shah"),
    ("art3", 545611, "Everything Everywhere's cast looks back on an unlikely awards run", "Marco Ruiz"),
    ("art4", 76341, "Fury Road at 10: why practical stunts still win", "Ella Brooks"),
    ("art5", 324857, "How Spider-Verse invented a new visual language for animation", "Sam Okafor"),
    ("art6", 414906, "The Batman sequel: everything we know so far", "Nora Lind"),
]

EVENTS = [
    {"_id": "e1", "type": "Oscars", "name": "Academy Awards", "edition": 99, "status": "À venir", "startDate": "2027-01-22", "endDate": "2027-03-14",
     "description": "Hollywood's biggest night. Predict the winners in every category and climb the leaderboard.",
     "history": "First held in 1929, the Academy Awards honor artistic and technical merit in film.", "officialLink": "https://www.oscars.org",
     "totalParticipants": 1240, "totalPredictions": 8630},
    {"_id": "e2", "type": "Golden Globes", "name": "Golden Globe Awards", "edition": 84, "status": "En cours", "startDate": "2026-10-01", "endDate": "2027-01-10",
     "description": "Honoring excellence in film and television, voted by international journalists.",
     "history": "Presented since 1944.", "officialLink": "https://goldenglobes.com", "totalParticipants": 860, "totalPredictions": 5120},
    {"_id": "e3", "type": "Festival de Cannes", "name": "Festival de Cannes", "edition": 79, "status": "Terminé", "startDate": "2026-05-12", "endDate": "2026-05-23",
     "description": "The Riviera's legendary film festival and its Palme d'Or.", "history": "Held every year since 1946.",
     "officialLink": "https://www.festival-cannes.com", "totalParticipants": 530, "totalPredictions": 2410},
]
CATEGORIES = [
    ("BEST_FILM", "Best Picture", 20, [("Oppenheimer", 872585), ("Dune: Part Two", 693134), ("Barbie", 346698), ("Top Gun: Maverick", 361743), ("The Batman", 414906)]),
    ("BEST_DIRECTOR", "Best Director", 15, [("Christopher Nolan", 872585), ("Denis Villeneuve", 693134), ("Greta Gerwig", 346698), ("Matt Reeves", 414906)]),
    ("BEST_ACTOR", "Best Actor", 10, [("Cillian Murphy", 872585), ("Timothée Chalamet", 693134), ("Robert Pattinson", 414906), ("Tom Cruise", 361743)]),
    ("BEST_ACTRESS", "Best Actress", 10, [("Margot Robbie", 346698), ("Zendaya", 693134), ("Emily Blunt", 872585), ("Zoë Kravitz", 414906)]),
    ("BEST_SUPPORTING_ACTOR", "Best Supporting Actor", 10, [("Robert Downey Jr.", 872585), ("Ryan Gosling", 346698), ("Austin Butler", 693134), ("Paul Dano", 414906)]),
    ("BEST_MUSIC", "Best Original Score", 5, [("Oppenheimer", 872585), ("Dune: Part Two", 693134), ("The Batman", 414906)]),
]
# Cannes 2026 (finished): winners known
CANNES = [("BEST_FILM", "Palme d'Or", 20, [("Parasite", 496243, True), ("Whiplash", 244786, False), ("Arrival", 329865, False)]),
          ("BEST_DIRECTOR", "Best Director", 15, [("Bong Joon-ho", 496243, True), ("Damien Chazelle", 244786, False), ("Denis Villeneuve", 329865, False)])]

MEME_TEMPLATES = [
    {"id": "181913649", "name": "Drake Hotline Bling", "url": "https://i.imgflip.com/30b1gx.jpg", "width": 1200, "height": 1200, "box_count": 2},
    {"id": "112126428", "name": "Distracted Boyfriend", "url": "https://i.imgflip.com/1ur9b0.jpg", "width": 1200, "height": 800, "box_count": 3},
    {"id": "87743020", "name": "Two Buttons", "url": "https://i.imgflip.com/1g8my4.jpg", "width": 600, "height": 908, "box_count": 3},
    {"id": "129242436", "name": "Change My Mind", "url": "https://i.imgflip.com/24y43o.jpg", "width": 482, "height": 361, "box_count": 2},
    {"id": "131087935", "name": "Running Away Balloon", "url": "https://i.imgflip.com/261o3j.jpg", "width": 761, "height": 1024, "box_count": 5},
    {"id": "217743513", "name": "UNO Draw 25 Cards", "url": "https://i.imgflip.com/3lmzyx.jpg", "width": 500, "height": 494, "box_count": 2},
]
MEMES = [
    ("m1", "u1", 27205, "181913649", {"text0": "Explaining Inception at dinner", "text1": "Spinning a fork and walking away"}, "manual", 142, "2026-10-14T10:00:00.000Z"),
    ("m2", "u3", 157336, "129242436", {"text0": "One hour on Miller's planet is worth it", "text1": ""}, "ai", 98, "2026-10-13T10:00:00.000Z"),
    ("m3", "u2", 603, "87743020", {"text0": "Red pill", "text1": "Blue pill", "text2": "Me"}, "ai", 77, "2026-10-12T10:00:00.000Z"),
    ("m4", "u4", 550, "112126428", {"text0": "Me", "text1": "Rule #1", "text2": "Talking about Fight Club"}, "manual", 61, "2026-10-11T10:00:00.000Z"),
]

CINETALK = [
    {"id": "ct1", "name": "Dom Cobb", "movie": "Inception", "role": "Actor", "character": "Cobb", "movieTitle": "Inception", "movieId": "27205",
     "greeting": "You mustn't be afraid to dream a little bigger. Ask me anything about the dream heist.",
     "replies": {"top|totem|spin": "The top is my totem. If it keeps spinning, I'm in someone else's dream. I'll let you decide if it fell.",
                 "dream|level|layer": "Three levels down: the van, the hotel, the snow fortress. Every level, time slows down twenty times.",
                 "mal|wife": "Mal is my guilt in my subconscious. The real Mal is gone, and I have to let her go.",
                 "": "An idea is like a virus: resilient, highly contagious. What do you want to know about the job?"}},
    {"id": "ct2", "name": "Christopher Nolan", "movie": "Interstellar", "role": "Director", "character": None, "movieTitle": "Interstellar", "movieId": "157336",
     "greeting": "Time is the real antagonist in this film. What would you like to know?",
     "replies": {"black hole|gargantua|science": "We worked with Kip Thorne so the black hole would follow real physics. The renders even produced new scientific papers.",
                 "corn|farm": "We actually grew 500 acres of corn for the farm scenes, and sold it afterwards.",
                 "ending|tesseract|murph": "The tesseract is about love being something we can't explain yet still perceive across time.",
                 "": "I like practical effects wherever possible: real sets, real corn fields, real spaceships in front of the camera."}},
    {"id": "ct3", "name": "Neo", "movie": "The Matrix", "role": "Actor", "character": "Neo", "movieTitle": "The Matrix", "movieId": "603",
     "greeting": "I know kung fu. Red pill or blue pill?",
     "replies": {"red|pill": "I took the red pill. Remember: all I'm offering is the truth, nothing more.",
                 "spoon": "There is no spoon. It is not the spoon that bends, it is only yourself.",
                 "agent|smith": "Agent Smith is a program, but he wants out of the Matrix as much as we do.",
                 "": "The Matrix is everywhere. It is the world that has been pulled over your eyes."}},
    {"id": "ct4", "name": "Greta Gerwig", "movie": "Barbie", "role": "Director", "character": None, "movieTitle": "Barbie", "movieId": "346698",
     "greeting": "Hi Barbie! Ask me about making the pinkest movie ever.",
     "replies": {"pink|paint": "We used so much pink paint that the movie caused a worldwide shortage of one shade.",
                 "ken": "Ken's journey was about finding out he's Kenough, all on his own.",
                 "": "I wanted Barbie to feel joyful and funny, but also honest about growing up."}},
]

AI_CHARACTERS = [
    {"_id": "ch1", "name": "Dom Cobb", "source_media": "Inception", "tmdb_id": 27205, "avatar_url": None,
     "avatar_source_url": "https://ui-avatars.com/api/?name=Dom+Cobb&background=7d3c98&color=fff&size=256", "tvdb_character_id": None, "media_type": "movie"},
    {"_id": "ch2", "name": "Walter White", "source_media": "Breaking Bad", "tmdb_id": 1396, "avatar_url": None,
     "avatar_source_url": "https://ui-avatars.com/api/?name=Walter+White&background=2a4a2a&color=fff&size=256", "tvdb_character_id": 81189001, "media_type": "series"},
]
AI_CHATS = {"ch1": [("user", "Is the top still spinning?", "2026-10-14T21:58:00.000Z"), ("assistant", "Never stop questioning what's real.", "2026-10-14T22:00:00.000Z")],
            "ch2": [("user", "Who are you?", "2026-10-13T20:08:00.000Z"), ("assistant", "I am not in danger. I am the one who knocks.", "2026-10-13T20:10:00.000Z")]}

QUOTES = [
    ("may the force be with you", "Star Wars (1977)", "Obi-Wan Kenobi", "01:46:12", "vZ734NWnAHA"),
    ("i'll be back", "The Terminator (1984)", "The Terminator", "00:57:30", "k64P4l2Wmeg"),
    ("why so serious", "The Dark Knight (2008)", "The Joker", "01:12:34", "EXeTwQWrcwY"),
    ("to infinity and beyond", "Toy Story (1995)", "Buzz Lightyear", "00:21:05", "v-PjgYDrg70"),
    ("here's looking at you kid", "Casablanca (1942)", "Rick Blaine", "01:32:50", "BkL9l7qovsE"),
    ("you mustn't be afraid to dream a little bigger darling", "Inception (2010)", "Eames", "01:05:20", "YoHD9XEInc0"),
    ("do not go gentle into that good night", "Interstellar (2014)", "Professor Brand", "00:37:40", "zSWdZVtXT7E"),
    ("there is no spoon", "The Matrix (1999)", "Spoon Boy", "01:13:58", "vKQi3bBA1y8"),
    ("the first rule of fight club is you do not talk about fight club", "Fight Club (1999)", "Tyler Durden", "00:48:41", "qtRKdVHc-cE"),
    ("i'm gonna make him an offer he can't refuse", "The Godfather (1972)", "Vito Corleone", "00:23:56", "sY1S34973zA"),
    ("not quite my tempo", "Whiplash (2014)", "Terence Fletcher", "00:29:10", "7d_jQycdQGo"),
    ("life is like a box of chocolates", "Forrest Gump (1994)", "Forrest Gump", "00:02:55", "bLvqoHBptjg"),
    ("get busy living or get busy dying", "The Shawshank Redemption (1994)", "Red", "01:58:01", "6hB3S9bIaco"),
    ("you shall not pass", "The Fellowship of the Ring (2001)", "Gandalf", "02:14:20", "V75dMMIW2B4"),
    ("great scott", "Back to the Future (1985)", "Doc Brown", "01:30:12", "qvsgGtivCgs"),
    ("life finds a way", "Jurassic Park (1993)", "Ian Malcolm", "00:28:33", "lc0UehYemQA"),
    ("are you not entertained", "Gladiator (2000)", "Maximus", "01:22:45", "owK1qxDselE"),
    ("i am inevitable", "Avengers: Endgame (2019)", "Thanos", "02:41:10", "TcMBFSGVi1c"),
    ("the spice must flow", "Dune (2021)", "Baron Harkonnen", "00:51:02", "n9xhJrPXop4"),
    ("i'm just ken", "Barbie (2023)", "Ken", "01:28:40", "pBk4NYhWNMM"),
]

EMOJI = {
    "general": [("🧑‍🚀🌌🕳️⏳", "Interstellar"), ("🦇🃏🌃", "The Dark Knight"), ("💊🔴🔵🕶️", "The Matrix"), ("🛌💭🌀🔫", "Inception"),
                ("🍑🏠🪨🌧️", "Parasite"), ("🤵🐴🍊", "The Godfather"), ("🥁🩸🎷", "Whiplash"), ("🏜️🪱🧂", "Dune"),
                ("🚢🧊💔", "Titanic"), ("🦖🏝️🧬", "Jurassic Park"), ("👽🥚🚀", "Alien"), ("🚗⚡🕰️", "Back to the Future")],
    "animation": [("👧🐉🛁", "Spirited Away"), ("🤠🚀🧸", "Toy Story"), ("🦁👑🌅", "The Lion King"), ("🟢👹🏰🫏", "Shrek"),
                  ("🎸💀🌼", "Coco"), ("🕷️🧑🏽🎨", "Spider-Man: Into the Spider-Verse"), ("😀😢😡😰🧠", "Inside Out 2"), ("🎈🏠👴", "Up")],
    "action": [("🏎️🔥🏜️", "Mad Max: Fury Road"), ("✈️🕶️🇺🇸", "Top Gun: Maverick"), ("🗡️🏛️🦁", "Gladiator"), ("🦇🔎❓", "The Batman"),
               ("🕷️🌀🧙‍♂️", "Spider-Man: No Way Home"), ("💍🌋🧝", "The Lord of the Rings: The Fellowship of the Ring")],
}

NINE = [
    {"question": "Pick the films directed by Christopher Nolan", "category": "directors",
     "correctAnswers": ["Inception", "Interstellar", "Oppenheimer", "The Dark Knight"],
     "bombAnswers": ["Arrival", "Titanic", "Jaws", "Heat", "Alien"]},
    {"question": "Pick the animated films", "category": "animation",
     "correctAnswers": ["Spirited Away", "Coco", "Toy Story", "Shrek"],
     "bombAnswers": ["Joker", "Dune", "Gladiator", "Get Out", "Barbie"]},
    {"question": "Pick the films that won Best Picture", "category": "awards",
     "correctAnswers": ["Parasite", "Gladiator", "The Godfather", "Oppenheimer"],
     "bombAnswers": ["Inception", "The Dark Knight", "Fight Club", "Pulp Fiction", "Whiplash"]},
    {"question": "Pick the films starring Ryan Gosling", "category": "actors",
     "correctAnswers": ["La La Land", "Barbie", "Blade Runner 2049", "Drive"],
     "bombAnswers": ["Titanic", "Joker", "Whiplash", "Arrival", "Knives Out"]},
    {"question": "Pick the films released before 2000", "category": "general",
     "correctAnswers": ["The Godfather", "Pulp Fiction", "Jurassic Park", "Alien"],
     "bombAnswers": ["Inception", "Dune", "Coco", "Barbie", "Get Out"]},
]

SCENES = [
    ("A man spins a small top on a table and walks away before anyone sees if it falls.", "Inception", ["Inception", "Tenet", "Memento", "The Prestige"], 2010),
    ("A hacker is offered a red pill and a blue pill by a man in a long leather coat.", "The Matrix", ["The Matrix", "Tron", "Blade Runner", "Dark City"], 1999),
    ("A family of four sneaks into a rich house one by one, pretending to be strangers.", "Parasite", ["Parasite", "Burning", "Oldboy", "Snowpiercer"], 2019),
    ("A father watches years of video messages from his children after one hour on a water planet.", "Interstellar", ["Interstellar", "Gravity", "The Martian", "Ad Astra"], 2014),
    ("A drummer plays until his hands bleed while his teacher throws a chair at him.", "Whiplash", ["Whiplash", "La La Land", "Black Swan", "Rocky"], 2014),
    ("A boy plays a guitar at the grave of a famous musician on the Day of the Dead.", "Coco", ["Coco", "Encanto", "Up", "Soul"], 2017),
    ("A man in a clown suit dances down a long flight of stairs.", "Joker", ["Joker", "It", "The Dark Knight", "Taxi Driver"], 2019),
    ("A lawyer-turned-scientist sees a sea of jelly-filled glasses ripple as something huge approaches.", "Jurassic Park", ["Jurassic Park", "Godzilla", "Kong: Skull Island", "Cloverfield"], 1993),
    ("A crew member convulses at dinner before something bursts out of his chest.", "Alien", ["Alien", "The Thing", "Event Horizon", "Life"], 1979),
    ("A warrior rides a giant sandworm across the desert for the first time.", "Dune: Part Two", ["Dune: Part Two", "Mad Max: Fury Road", "Star Wars", "Lawrence of Arabia"], 2024),
]

UNSCRAMBLE_HINTS = {
    "Inception": "Dreams within dreams", "Interstellar": "A journey through a wormhole", "The Matrix": "Red pill or blue pill?",
    "Dune": "Spice, sand and sandworms", "Parasite": "A family infiltrates a rich home", "Coco": "The Land of the Dead",
    "Joker": "Gotham's clown prince", "Whiplash": "Not quite my tempo", "Alien": "In space no one can hear you scream",
    "Shrek": "An ogre and a talking donkey", "Gladiator": "Are you not entertained?", "Barbie": "Life in plastic",
    "Arrival": "Learning an alien language", "Get Out": "A terrifying family visit",
}

TRIVIA = [
    ("Who directed the movie Jaws (1975)?", "Steven Spielberg", ["George Lucas", "Ridley Scott", "James Cameron"], "easy"),
    ("Which film won the first Academy Award for Best Animated Feature?", "Shrek", ["Toy Story", "Spirited Away", "Monsters, Inc."], "medium"),
    ("In The Matrix, which pill does Neo take?", "Red", ["Blue", "Green", "Yellow"], "easy"),
    ("What is the name of the hobbit played by Elijah Wood?", "Frodo", ["Sam", "Bilbo", "Pippin"], "easy"),
    ("Which planet do they visit first in Interstellar?", "Miller's planet", ["Mann's planet", "Edmunds' planet", "Mars"], "medium"),
    ("Who composed the score for Inception?", "Hans Zimmer", ["John Williams", "Howard Shore", "Ennio Morricone"], "easy"),
    ("What year was Pulp Fiction released?", "1994", ["1992", "1996", "1999"], "medium"),
    ("Which actor plays Paul Atreides in Dune?", "Timothée Chalamet", ["Tom Holland", "Austin Butler", "Ansel Elgort"], "easy"),
    ("Parasite was the first non-English film to win which Oscar?", "Best Picture", ["Best Director", "Best Score", "Best Editing"], "medium"),
    ("In Back to the Future, what speed must the DeLorean reach?", "88 mph", ["77 mph", "99 mph", "121 mph"], "easy"),
    ("What is the name of the AI in 2001: A Space Odyssey?", "HAL 9000", ["Skynet", "Ultron", "JARVIS"], "medium"),
    ("Which studio produced Spirited Away?", "Studio Ghibli", ["Toei Animation", "Pixar", "Madhouse"], "easy"),
    ("Who played the Joker in The Dark Knight?", "Heath Ledger", ["Jack Nicholson", "Jared Leto", "Joaquin Phoenix"], "easy"),
    ("Which film features the quote 'Here's looking at you, kid'?", "Casablanca", ["Citizen Kane", "Gone with the Wind", "Vertigo"], "hard"),
    ("How many Academy Awards did The Lord of the Rings: The Return of the King win?", "11", ["9", "7", "13"], "hard"),
]

ACHIEVEMENTS = [
    {"id": "a1", "title": "Quiz Starter", "description": "Finish your first game", "iconUrl": "", "category": "GAMEPLAY",
     "condition": {"type": "GAMES_PLAYED", "target": 1, "gameMode": None}, "reward": {"xp": 50, "badgeId": "b1", "cardRandomRarity": "COMMON"}},
    {"id": "a2", "title": "On a Roll", "description": "Play 10 games", "iconUrl": "", "category": "GAMEPLAY",
     "condition": {"type": "GAMES_PLAYED", "target": 10, "gameMode": None}, "reward": {"xp": 150, "badgeId": "b2", "cardRandomRarity": "RARE"}},
    {"id": "a3", "title": "Perfect Score", "description": "Answer every question right in a game", "iconUrl": "", "category": "GAMEPLAY",
     "condition": {"type": "PERFECT_GAME", "target": 1, "gameMode": None}, "reward": {"xp": 200, "badgeId": "b3", "cardRandomRarity": "EPIC"}},
    {"id": "a4", "title": "Social Butterfly", "description": "Publish 3 community posts", "iconUrl": "", "category": "SOCIAL",
     "condition": {"type": "POSTS", "target": 3, "gameMode": None}, "reward": {"xp": 100, "badgeId": None, "cardRandomRarity": None}},
    {"id": "a5", "title": "Collector", "description": "Collect 5 cards", "iconUrl": "", "category": "COLLECTION",
     "condition": {"type": "CARDS", "target": 5, "gameMode": None}, "reward": {"xp": 250, "badgeId": "b4", "cardRandomRarity": "LEGENDARY"}},
]
BADGES = [{"id": "b1", "name": "First Spin", "iconUrl": "", "rarity": "COMMON"},
          {"id": "b2", "name": "Quiz Whiz", "iconUrl": "", "rarity": "RARE"},
          {"id": "b3", "name": "Cinephile", "iconUrl": "", "rarity": "EPIC"},
          {"id": "b4", "name": "Legend", "iconUrl": "", "rarity": "LEGENDARY"}]
SETS = [("s1", "Sci-Fi Essentials", [27205, 157336, 603, 438631, 335984, 329865], "b3"),
        ("s2", "Animation Classics", [129, 862, 8587, 808, 354912, 324857], "b2"),
        ("s3", "Crime & Noir", [155, 238, 680, 550, 475557, 414906], "b4")]
RARITY = ["COMMON", "COMMON", "RARE", "RARE", "EPIC", "LEGENDARY"]

LEADERBOARD = [("u1", "CinephileX", 4820, 64), ("u2", "NoirNina", 3120, 33), ("u3", "ReelRami", 2540, 29),
               ("u4", "PopcornPete", 1980, 22), ("u5", "LinaFrames", 1450, 17)]

RUMORS = [
    ("Leonardo DiCaprio", "upcoming_project", "Leonardo DiCaprio in talks for a new Scorsese period drama", "Sources say the project is in early development with a 2028 target."),
    ("Timothée Chalamet", "trending", "Timothée Chalamet tops the box office again", "His latest film opened at number one in 40 countries."),
    ("Zendaya", "upcoming_project", "Zendaya joins a mysterious sci-fi project", "The role is under wraps, but filming starts next spring."),
    ("Cillian Murphy", "recent_release", "Cillian Murphy's new drama premieres at Venice", "Critics praise a restrained, powerful performance."),
    ("Margot Robbie", "trending", "Margot Robbie's production company signs a major deal", "The deal covers three original films over five years."),
]

seed = {
    "movies": movies, "shows": SHOWS, "me": ME, "users": USERS,
    "posts": [{"id": p[0], "userId": p[1], "movieId": p[2], "content": p[3], "mood": p[4], "tags": p[5], "likes": p[6], "createdAt": p[7]} for p in POSTS],
    "comments": {k: [{"userId": u, "content": t} for u, t in v] for k, v in COMMENTS.items()},
    "articles": [{"id": a[0], "movieId": a[1], "title": a[2], "author": a[3]} for a in ARTICLES],
    "events": EVENTS,
    "categories": [{"type": c[0], "name": c[1], "points": c[2], "nominees": [{"name": n, "movieId": m} for n, m in c[3]]} for c in CATEGORIES],
    "cannes": [{"type": c[0], "name": c[1], "points": c[2], "nominees": [{"name": n, "movieId": m, "winner": w} for n, m, w in c[3]]} for c in CANNES],
    "memeTemplates": MEME_TEMPLATES,
    "memes": [{"id": m[0], "userId": m[1], "movieId": m[2], "templateId": m[3], "captions": m[4], "method": m[5], "likes": m[6], "createdAt": m[7]} for m in MEMES],
    "cineTalk": CINETALK, "aiCharacters": AI_CHARACTERS,
    "aiChats": {k: [{"role": r, "content": c, "createdAt": t} for r, c, t in v] for k, v in AI_CHATS.items()},
    "quotes": [{"line": q[0], "title": q[1], "speaker": q[2], "timestamp": q[3], "video": q[4]} for q in QUOTES],
    "emoji": {k: [{"emojis": e, "answer": a} for e, a in v] for k, v in EMOJI.items()},
    "nineGuess": NINE,
    "scenes": [{"description": s[0], "correctAnswer": s[1], "options": s[2], "year": s[3]} for s in SCENES],
    "unscrambleHints": UNSCRAMBLE_HINTS,
    "trivia": [{"question": t[0], "correct": t[1], "incorrect": t[2], "difficulty": t[3]} for t in TRIVIA],
    "achievements": ACHIEVEMENTS, "badges": BADGES,
    "sets": [{"id": s[0], "name": s[1], "movieIds": s[2], "badgeId": s[3]} for s in SETS], "rarity": RARITY,
    "leaderboard": [{"userId": l[0], "username": l[1], "totalScore": l[2], "gamesPlayed": l[3]} for l in LEADERBOARD],
    "rumors": [{"actor": r[0], "type": r[1], "title": r[2], "content": r[3]} for r in RUMORS],
}
os.makedirs(os.path.dirname(OUT), exist_ok=True)
with open(OUT, "w", encoding="utf-8") as f:
    json.dump(seed, f, ensure_ascii=False, separators=(",", ":"))
print("seed.json:", len(movies), "movies,", os.path.getsize(OUT) // 1024, "KB")
