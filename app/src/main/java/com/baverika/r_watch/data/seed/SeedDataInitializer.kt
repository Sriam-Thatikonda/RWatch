package com.baverika.r_watch.data.seed

import com.baverika.r_watch.data.local.dao.MediaDao
import com.baverika.r_watch.data.local.dao.SeasonEpisodeDao
import com.baverika.r_watch.data.local.dao.UserMediaDao
import com.baverika.r_watch.data.local.entity.EpisodeEntity
import com.baverika.r_watch.data.local.entity.EpisodeProgressEntity
import com.baverika.r_watch.data.local.entity.MediaEntity
import com.baverika.r_watch.data.local.entity.SeasonEntity
import com.baverika.r_watch.data.local.entity.UserMediaEntity
import com.baverika.r_watch.data.local.entity.WatchStatus
import java.util.UUID

object SeedDataInitializer {
    suspend fun seedIfEmpty(
        mediaDao: MediaDao,
        userMediaDao: UserMediaDao,
        seasonEpisodeDao: SeasonEpisodeDao
    ) {
        val existingCount = userMediaDao.getAllUserMediaWithMediaList().size
        if (existingCount > 0) return // Already seeded or has user data

        val now = System.currentTimeMillis()
        val day = 86400000L

        // 1. Movies
        val interstellar = MediaEntity(
            id = "tmdb_movie_157336",
            provider = "tmdb",
            providerId = 157336,
            mediaType = "MOVIE",
            title = "Interstellar",
            originalTitle = "Interstellar",
            releaseDate = "2014-11-05",
            year = 2014,
            overview = "The adventures of a group of explorers who make use of a newly discovered wormhole to surpass the limitations on human space travel and conquer the vast distances involved in an interstellar voyage.",
            posterPath = "https://image.tmdb.org/t/p/w500/gEU2QniE6E77NI6lCU6MxlNBvIx.jpg",
            backdropPath = "https://image.tmdb.org/t/p/w1280/xJHokMbljvjADYdit5fKSuVQwio.jpg",
            runtime = 169,
            rating = 8.4f,
            voteCount = 35000,
            director = "Christopher Nolan",
            castSummary = "Matthew McConaughey, Anne Hathaway, Jessica Chastain, Michael Caine"
        )

        val inception = MediaEntity(
            id = "tmdb_movie_27205",
            provider = "tmdb",
            providerId = 27205,
            mediaType = "MOVIE",
            title = "Inception",
            originalTitle = "Inception",
            releaseDate = "2010-07-15",
            year = 2010,
            overview = "Cobb, a skilled thief who steals corporate secrets through use of dream-sharing technology, is given the inverse task of planting an idea into the mind of a CEO.",
            posterPath = "https://image.tmdb.org/t/p/w500/oYuLEydU9A1BwW7TaV974io92v0.jpg",
            backdropPath = "https://image.tmdb.org/t/p/w1280/8ZTVqvKDQ8emSGUEMjsS4yHAiWp.jpg",
            runtime = 148,
            rating = 8.4f,
            voteCount = 36000,
            director = "Christopher Nolan",
            castSummary = "Leonardo DiCaprio, Joseph Gordon-Levitt, Elliot Page, Tom Hardy"
        )

        val oppenheimer = MediaEntity(
            id = "tmdb_movie_872585",
            provider = "tmdb",
            providerId = 872585,
            mediaType = "MOVIE",
            title = "Oppenheimer",
            originalTitle = "Oppenheimer",
            releaseDate = "2023-07-19",
            year = 2023,
            overview = "The story of J. Robert Oppenheimer's role in the development of the atomic bomb during World War II.",
            posterPath = "https://image.tmdb.org/t/p/w500/8Gxv8gSFCU0XGDykEGvC2z9qFvB.jpg",
            backdropPath = "https://image.tmdb.org/t/p/w1280/fm6K8Ofi3VJSpZ9W6Fu2rYyqv1X.jpg",
            runtime = 180,
            rating = 8.1f,
            voteCount = 9000,
            director = "Christopher Nolan",
            castSummary = "Cillian Murphy, Emily Blunt, Matt Damon, Robert Downey Jr."
        )

        mediaDao.insertMediaList(listOf(interstellar, inception, oppenheimer))

        // User Media for Movies
        val umInterstellar = UserMediaEntity(
            id = UUID.randomUUID().toString(),
            mediaId = interstellar.id,
            status = WatchStatus.PLAN_TO_WATCH.name,
            dateAdded = now - (5 * day),
            personalRating = 9.5f,
            notes = "Must rewatch in IMAX!"
        )

        val umOppenheimer = UserMediaEntity(
            id = UUID.randomUUID().toString(),
            mediaId = oppenheimer.id,
            status = WatchStatus.WATCHED.name,
            dateAdded = now - (10 * day),
            dateStarted = now - (3 * day),
            dateCompleted = now - (2 * day),
            personalRating = 9.0f,
            notes = "Masterpiece sound design and acting."
        )

        userMediaDao.insertUserMedia(umInterstellar)
        userMediaDao.insertUserMedia(umOppenheimer)

        // 2. Breaking Bad (TV Series)
        val bbMediaId = "tmdb_series_1399"
        val breakingBad = MediaEntity(
            id = bbMediaId,
            provider = "tmdb",
            providerId = 1399,
            mediaType = "SERIES",
            title = "Breaking Bad",
            originalTitle = "Breaking Bad",
            releaseDate = "2008-01-20",
            year = 2008,
            overview = "Walter White, a New Mexico chemistry teacher, is diagnosed with Stage III cancer and decides to team up with his former student Jesse Pinkman to manufacture and sell methamphetamine to secure his family's financial future.",
            posterPath = "https://image.tmdb.org/t/p/w500/ztkUQFLlC19CCMYHW9o1zWhJwqq.jpg",
            backdropPath = "https://image.tmdb.org/t/p/w1280/tsRy63MuZvMuZ8StmP6zOD8P82i.jpg",
            runtime = 45,
            rating = 9.5f,
            voteCount = 14000,
            castSummary = "Bryan Cranston, Aaron Paul, Anna Gunn, Dean Norris, Bob Odenkirk"
        )
        mediaDao.insertMedia(breakingBad)

        val bbSeasons = listOf(
            SeasonEntity("${bbMediaId}_s1", bbMediaId, 3577, 1, "Season 1", "High school chemistry teacher Walter White is diagnosed with inoperable lung cancer.", "2008-01-20", null, 7),
            SeasonEntity("${bbMediaId}_s2", bbMediaId, 3578, 2, "Season 2", "Walt and Jesse face mounting danger as they expand their business.", "2009-03-08", null, 13),
            SeasonEntity("${bbMediaId}_s3", bbMediaId, 3579, 3, "Season 3", "Walt attempts to keep his family together while managing Gus Fring's operation.", "2010-03-21", null, 13)
        )
        mediaDao.insertSeasons(bbSeasons)

        val bbS1Episodes = listOf(
            EpisodeEntity("${bbMediaId}_s1_e1", "${bbMediaId}_s1", bbMediaId, 62085, 1, 1, "Pilot", "Diagnosed with terminal lung cancer, chemistry teacher Walter White teams up with former student Jesse Pinkman.", "2008-01-20", 58),
            EpisodeEntity("${bbMediaId}_s1_e2", "${bbMediaId}_s1", bbMediaId, 62086, 1, 2, "Cat's in the Bag...", "Walt and Jesse attempt to dispose of two bodies.", "2008-01-27", 48),
            EpisodeEntity("${bbMediaId}_s1_e3", "${bbMediaId}_s1", bbMediaId, 62087, 1, 3, "...And the Bag's in the River", "Walt wrestles with whether or not to kill Krazy-8.", "2008-02-10", 48),
            EpisodeEntity("${bbMediaId}_s1_e4", "${bbMediaId}_s1", bbMediaId, 62088, 1, 4, "Cancer Man", "Walt tells his family about his cancer diagnosis.", "2008-02-17", 48),
            EpisodeEntity("${bbMediaId}_s1_e5", "${bbMediaId}_s1", bbMediaId, 62089, 1, 5, "Gray Matter", "Walt rejects financial assistance from his old friends.", "2008-02-24", 48),
            EpisodeEntity("${bbMediaId}_s1_e6", "${bbMediaId}_s1", bbMediaId, 62090, 1, 6, "Crazy Handful of Nothin'", "Walt shaved his head and adopts the alias Heisenberg.", "2008-03-02", 48),
            EpisodeEntity("${bbMediaId}_s1_e7", "${bbMediaId}_s1", bbMediaId, 62091, 1, 7, "A No-Rough-Stuff-Type Deal", "Walt and Jesse deal with Tuco Salamanca.", "2008-03-09", 48)
        )

        val bbS2Episodes = listOf(
            EpisodeEntity("${bbMediaId}_s2_e1", "${bbMediaId}_s2", bbMediaId, 62092, 2, 1, "Seven Thirty-Seven", "Walt and Jesse realize Tuco is unhinged.", "2009-03-08", 47),
            EpisodeEntity("${bbMediaId}_s2_e2", "${bbMediaId}_s2", bbMediaId, 62093, 2, 2, "Grilled", "Walt and Jesse are held hostage by Tuco.", "2009-03-15", 47),
            EpisodeEntity("${bbMediaId}_s2_e3", "${bbMediaId}_s2", bbMediaId, 62094, 2, 3, "Bit by a Dead Bee", "Walt and Jesse try to cover their tracks.", "2009-03-22", 47)
        )

        mediaDao.insertEpisodes(bbS1Episodes)
        mediaDao.insertEpisodes(bbS2Episodes)

        val umBreakingBadId = UUID.randomUUID().toString()
        val umBreakingBad = UserMediaEntity(
            id = umBreakingBadId,
            mediaId = bbMediaId,
            status = WatchStatus.WATCHING.name,
            dateAdded = now - (15 * day),
            dateStarted = now - (14 * day),
            personalRating = 10.0f,
            notes = "One of the best TV shows ever written."
        )
        userMediaDao.insertUserMedia(umBreakingBad)

        // Seed episode progress: S1E1, S1E2, S1E3 watched; S1E4 is NEXT!
        val progressList = listOf(
            EpisodeProgressEntity(UUID.randomUUID().toString(), umBreakingBadId, "${bbMediaId}_s1_e1", watched = true, watchedAt = now - (4 * day)),
            EpisodeProgressEntity(UUID.randomUUID().toString(), umBreakingBadId, "${bbMediaId}_s1_e2", watched = true, watchedAt = now - (3 * day)),
            EpisodeProgressEntity(UUID.randomUUID().toString(), umBreakingBadId, "${bbMediaId}_s1_e3", watched = true, watchedAt = now - (1 * day)),
            EpisodeProgressEntity(UUID.randomUUID().toString(), umBreakingBadId, "${bbMediaId}_s1_e4", watched = false),
            EpisodeProgressEntity(UUID.randomUUID().toString(), umBreakingBadId, "${bbMediaId}_s1_e5", watched = false),
            EpisodeProgressEntity(UUID.randomUUID().toString(), umBreakingBadId, "${bbMediaId}_s1_e6", watched = false),
            EpisodeProgressEntity(UUID.randomUUID().toString(), umBreakingBadId, "${bbMediaId}_s1_e7", watched = false)
        )
        seasonEpisodeDao.insertEpisodeProgressList(progressList)
    }
}
