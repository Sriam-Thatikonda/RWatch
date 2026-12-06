package com.baverika.r_watch

import com.baverika.r_watch.data.local.dao.MediaDao
import com.baverika.r_watch.data.local.dao.SeasonEpisodeDao
import com.baverika.r_watch.data.local.dao.UserMediaDao
import com.baverika.r_watch.data.local.entity.EpisodeEntity
import com.baverika.r_watch.data.local.entity.EpisodeProgressEntity
import com.baverika.r_watch.data.local.entity.GenreEntity
import com.baverika.r_watch.data.local.entity.MediaEntity
import com.baverika.r_watch.data.local.entity.MediaGenreCrossRef
import com.baverika.r_watch.data.local.entity.SeasonEntity
import com.baverika.r_watch.data.local.entity.UserMediaEntity
import com.baverika.r_watch.data.local.entity.WatchStatus
import com.baverika.r_watch.data.local.model.UserMediaWithMedia
import com.baverika.r_watch.data.repository.BackupRepository
import com.baverika.r_watch.data.repository.EpisodeRepository
import com.baverika.r_watch.data.repository.StatisticsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RepositoryBugFixTest {

    private class FakeMediaDao : MediaDao {
        val media = linkedMapOf<String, MediaEntity>()
        val seasons = linkedMapOf<String, SeasonEntity>()
        val episodes = linkedMapOf<String, EpisodeEntity>()
        val genres = linkedMapOf<Int, GenreEntity>()
        val crossRefs = mutableListOf<MediaGenreCrossRef>()

        override suspend fun insertMedia(media: MediaEntity) { this.media[media.id] = media }
        override suspend fun insertMediaList(mediaList: List<MediaEntity>) { mediaList.forEach { media[it.id] = it } }
        override suspend fun getMediaById(id: String): MediaEntity? = media[id]
        override suspend fun getMediaByProviderId(provider: String, providerId: Long, mediaType: String): MediaEntity? =
            media.values.firstOrNull { it.provider == provider && it.providerId == providerId && it.mediaType == mediaType }
        override suspend fun insertGenres(genres: List<GenreEntity>) { genres.forEach { this.genres[it.id] = it } }
        override suspend fun insertMediaGenreCrossRefs(refs: List<MediaGenreCrossRef>) { crossRefs.addAll(refs) }
        override suspend fun getGenresForMedia(mediaId: String): List<GenreEntity> =
            crossRefs.filter { it.media_id == mediaId }.mapNotNull { genres[it.genre_id] }
        override suspend fun insertSeasons(seasons: List<SeasonEntity>) { seasons.forEach { this.seasons[it.id] = it } }
        override suspend fun insertEpisodes(episodes: List<EpisodeEntity>) { episodes.forEach { this.episodes[it.id] = it } }
        override fun getSeasonsForMedia(mediaId: String): Flow<List<SeasonEntity>> =
            MutableStateFlow(seasons.values.filter { it.mediaId == mediaId }.sortedBy { it.seasonNumber })
        override suspend fun getSeasonsListForMedia(mediaId: String): List<SeasonEntity> =
            seasons.values.filter { it.mediaId == mediaId }.sortedBy { it.seasonNumber }
        override fun getEpisodesForSeason(seasonId: String): Flow<List<EpisodeEntity>> =
            MutableStateFlow(episodes.values.filter { it.seasonId == seasonId }.sortedBy { it.episodeNumber })
        override suspend fun getAllEpisodesForMedia(mediaId: String): List<EpisodeEntity> =
            episodes.values.filter { it.mediaId == mediaId }.sortedWith(compareBy({ it.seasonNumber }, { it.episodeNumber }))
        override suspend fun getSeasonByNumber(mediaId: String, seasonNumber: Int): SeasonEntity? =
            seasons.values.firstOrNull { it.mediaId == mediaId && it.seasonNumber == seasonNumber }
        override suspend fun getEpisodesListForSeason(seasonId: String): List<EpisodeEntity> =
            episodes.values.filter { it.seasonId == seasonId }.sortedBy { it.episodeNumber }
        override suspend fun clearUnusedMediaCache() {}
    }

    private class FakeUserMediaDao(private val mediaDao: FakeMediaDao) : UserMediaDao {
        val entries = linkedMapOf<String, UserMediaEntity>()
        private val flow = MutableStateFlow<List<UserMediaEntity>>(emptyList())

        private fun emit() { flow.value = entries.values.toList() }

        override suspend fun insertUserMedia(userMedia: UserMediaEntity): Long {
            if (entries.values.any { it.mediaId == userMedia.mediaId } || entries.containsKey(userMedia.id)) return -1L
            entries[userMedia.id] = userMedia
            emit()
            return 1L
        }

        override suspend fun updateUserMedia(userMedia: UserMediaEntity) {
            entries[userMedia.id] = userMedia
            emit()
        }

        override suspend fun getUserMediaById(id: String): UserMediaEntity? = entries[id]
        override suspend fun getUserMediaByMediaId(mediaId: String): UserMediaEntity? =
            entries.values.firstOrNull { it.mediaId == mediaId }

        override suspend fun getUserMediaWithMediaByMediaId(mediaId: String): UserMediaWithMedia? {
            val um = getUserMediaByMediaId(mediaId) ?: return null
            val m = mediaDao.getMediaById(mediaId) ?: return null
            return UserMediaWithMedia(um, m)
        }

        override suspend fun findExistingUserMedia(provider: String, providerId: Long, mediaType: String): UserMediaWithMedia? {
            val m = mediaDao.getMediaByProviderId(provider, providerId, mediaType) ?: return null
            return getUserMediaWithMediaByMediaId(m.id)
        }

        override fun getAllUserMediaWithMedia(): Flow<List<UserMediaWithMedia>> =
            flow.map { list -> list.mapNotNull { um -> mediaDao.media[um.mediaId]?.let { UserMediaWithMedia(um, it) } } }

        override suspend fun getAllUserMediaWithMediaList(): List<UserMediaWithMedia> =
            entries.values.mapNotNull { um -> mediaDao.media[um.mediaId]?.let { UserMediaWithMedia(um, it) } }

        override fun getUserMediaByStatus(status: String): Flow<List<UserMediaWithMedia>> =
            getAllUserMediaWithMedia().map { list -> list.filter { it.userMedia.status == status } }

        override suspend fun deleteUserMedia(userMediaId: String) {
            entries.remove(userMediaId)
            emit()
        }

        override suspend fun deleteAllUserMedia() {
            entries.clear()
            emit()
        }
    }

    private class FakeSeasonEpisodeDao(private val mediaDao: FakeMediaDao) : SeasonEpisodeDao {
        val progress = linkedMapOf<Pair<String, String>, EpisodeProgressEntity>()
        private val watchedCountFlow = MutableStateFlow(0)

        private fun emitCount() { watchedCountFlow.value = progress.values.count { it.watched } }

        override suspend fun insertEpisodeProgress(progress: EpisodeProgressEntity) {
            this.progress[progress.userMediaId to progress.episodeId] = progress
            emitCount()
        }

        override suspend fun insertEpisodeProgressList(progressList: List<EpisodeProgressEntity>) {
            progressList.forEach { this.progress[it.userMediaId to it.episodeId] = it }
            emitCount()
        }

        override fun getEpisodeProgressForUserMedia(userMediaId: String): Flow<List<EpisodeProgressEntity>> =
            MutableStateFlow(progress.values.filter { it.userMediaId == userMediaId })

        override suspend fun getEpisodeProgressListForUserMedia(userMediaId: String): List<EpisodeProgressEntity> =
            progress.values.filter { it.userMediaId == userMediaId }

        override suspend fun getProgressForEpisode(userMediaId: String, episodeId: String): EpisodeProgressEntity? =
            progress[userMediaId to episodeId]

        override suspend fun updateEpisodeProgress(userMediaId: String, episodeId: String, watched: Boolean, watchedAt: Long?) {
            val key = userMediaId to episodeId
            val existing = progress[key]
            if (existing != null) {
                progress[key] = existing.copy(watched = watched, watchedAt = watchedAt)
                emitCount()
            }
        }

        override suspend fun updateSeasonProgress(userMediaId: String, seasonId: String, watched: Boolean, watchedAt: Long?) {
            val epIds = mediaDao.getEpisodesListForSeason(seasonId).map { it.id }.toSet()
            progress.entries.forEach { (key, entity) ->
                if (key.first == userMediaId && key.second in epIds) {
                    progress[key] = entity.copy(watched = watched, watchedAt = watchedAt)
                }
            }
            emitCount()
        }

        override fun getWatchedEpisodeCount(userMediaId: String): Flow<Int> =
            MutableStateFlow(progress.values.count { it.userMediaId == userMediaId && it.watched })

        override suspend fun getWatchedEpisodeCountSync(userMediaId: String): Int =
            progress.values.count { it.userMediaId == userMediaId && it.watched }

        override suspend fun getTotalWatchedEpisodesAllTime(): Int =
            progress.values.count { it.watched }

        override fun observeTotalWatchedEpisodes(): Flow<Int> = watchedCountFlow

        override suspend fun getTotalWatchedEpisodeMinutes(): Long =
            progress.values.filter { it.watched }.sumOf { prog ->
                val ep = mediaDao.episodes[prog.episodeId]
                val media = ep?.let { mediaDao.media[it.mediaId] }
                (ep?.runtime ?: media?.runtime ?: 45).toLong()
            }

        override suspend fun getWatchedEpisodesSince(startTime: Long): Int =
            progress.values.count { it.watched && (it.watchedAt ?: 0L) >= startTime }

        override suspend fun getMostRecentlyWatchedEpisodeProgress(userMediaId: String): EpisodeProgressEntity? =
            progress.values.filter { it.userMediaId == userMediaId && it.watched && it.watchedAt != null }
                .maxByOrNull { it.watchedAt!! }
    }

    @Test
    fun backupRoundTripPreservesNullDatesAndUpdatesExistingEntry() = runBlocking {
        val mediaDao = FakeMediaDao()
        val userMediaDao = FakeUserMediaDao(mediaDao)
        val seasonEpisodeDao = FakeSeasonEpisodeDao(mediaDao)
        val repo = BackupRepository(userMediaDao, mediaDao, seasonEpisodeDao)

        val movie = MediaEntity(
            id = "tmdb_movie_157336",
            provider = "tmdb",
            providerId = 157336,
            mediaType = "MOVIE",
            title = "Interstellar",
            year = 2014
        )
        mediaDao.insertMedia(movie)
        userMediaDao.insertUserMedia(
            UserMediaEntity(
                id = "um-1",
                mediaId = movie.id,
                status = WatchStatus.PLAN_TO_WATCH.name,
                dateStarted = null,
                dateCompleted = null,
                notes = "Original note"
            )
        )

        val exported = repo.exportDataJson()

        // Mutate existing entry, then re-import exported JSON
        userMediaDao.updateUserMedia(
            userMediaDao.getUserMediaById("um-1")!!.copy(
                status = WatchStatus.DROPPED.name,
                notes = "Changed note"
            )
        )

        val importResult = repo.importDataJson(exported)
        assertTrue(importResult.isSuccess)
        assertEquals(1, importResult.getOrNull())

        val restored = userMediaDao.getUserMediaByMediaId(movie.id)!!
        assertEquals(WatchStatus.PLAN_TO_WATCH.name, restored.status)
        assertEquals("Original note", restored.notes)
        assertNull(restored.dateStarted)
        assertNull(restored.dateCompleted)
    }

    @Test
    fun unwatchingEpisodeRevertsCompletedSeriesStatus() = runBlocking {
        val mediaDao = FakeMediaDao()
        val userMediaDao = FakeUserMediaDao(mediaDao)
        val seasonEpisodeDao = FakeSeasonEpisodeDao(mediaDao)
        val episodeRepo = EpisodeRepository(mediaDao, seasonEpisodeDao, userMediaDao)

        val mediaId = "tmdb_series_1396"
        val seasonId = "${mediaId}_s1"
        mediaDao.insertMedia(MediaEntity(id = mediaId, providerId = 1396, mediaType = "SERIES", title = "Breaking Bad"))
        mediaDao.insertSeasons(listOf(SeasonEntity(id = seasonId, mediaId = mediaId, providerId = 1, seasonNumber = 1, name = "Season 1", episodeCount = 2)))
        mediaDao.insertEpisodes(
            listOf(
                EpisodeEntity(id = "${seasonId}_e1", seasonId = seasonId, mediaId = mediaId, providerId = 11, seasonNumber = 1, episodeNumber = 1, name = "Pilot", runtime = 58),
                EpisodeEntity(id = "${seasonId}_e2", seasonId = seasonId, mediaId = mediaId, providerId = 12, seasonNumber = 1, episodeNumber = 2, name = "Cat's in the Bag...", runtime = 48)
            )
        )
        userMediaDao.insertUserMedia(UserMediaEntity(id = "um-bb", mediaId = mediaId, status = WatchStatus.PLAN_TO_WATCH.name))

        episodeRepo.toggleSeasonWatched("um-bb", seasonId, true)
        assertEquals(WatchStatus.WATCHED.name, userMediaDao.getUserMediaById("um-bb")!!.status)

        // Unwatch one episode -> should revert to WATCHING and clear dateCompleted
        episodeRepo.toggleEpisodeWatched("um-bb", "${seasonId}_e2", false)
        val afterOneUnwatched = userMediaDao.getUserMediaById("um-bb")!!
        assertEquals(WatchStatus.WATCHING.name, afterOneUnwatched.status)
        assertNull(afterOneUnwatched.dateCompleted)

        // Unwatch remaining episode -> should revert to PLAN_TO_WATCH
        episodeRepo.toggleEpisodeWatched("um-bb", "${seasonId}_e1", false)
        val afterAllUnwatched = userMediaDao.getUserMediaById("um-bb")!!
        assertEquals(WatchStatus.PLAN_TO_WATCH.name, afterAllUnwatched.status)
        assertNull(afterAllUnwatched.dateCompleted)
    }

    @Test
    fun statisticsUsesActualEpisodeRuntime() = runBlocking {
        val mediaDao = FakeMediaDao()
        val userMediaDao = FakeUserMediaDao(mediaDao)
        val seasonEpisodeDao = FakeSeasonEpisodeDao(mediaDao)
        val statsRepo = StatisticsRepository(userMediaDao, mediaDao, seasonEpisodeDao)

        val mediaId = "tmdb_series_1396"
        val seasonId = "${mediaId}_s1"
        mediaDao.insertMedia(MediaEntity(id = mediaId, providerId = 1396, mediaType = "SERIES", title = "Breaking Bad", runtime = 45))
        mediaDao.insertSeasons(listOf(SeasonEntity(id = seasonId, mediaId = mediaId, providerId = 1, seasonNumber = 1, name = "Season 1", episodeCount = 1)))
        mediaDao.insertEpisodes(
            listOf(EpisodeEntity(id = "${seasonId}_e1", seasonId = seasonId, mediaId = mediaId, providerId = 11, seasonNumber = 1, episodeNumber = 1, name = "Pilot", runtime = 58))
        )
        userMediaDao.insertUserMedia(UserMediaEntity(id = "um-bb", mediaId = mediaId, status = WatchStatus.WATCHING.name))
        seasonEpisodeDao.insertEpisodeProgress(
            EpisodeProgressEntity(userMediaId = "um-bb", episodeId = "${seasonId}_e1", watched = true, watchedAt = System.currentTimeMillis())
        )

        val stats = statsRepo.calculateStatistics()
        assertEquals(1, stats.episodesWatched)
        assertEquals(58L, stats.totalWatchTimeMinutes)
    }
}
