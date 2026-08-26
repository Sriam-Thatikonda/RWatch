package com.baverika.r_watch

import android.app.Application
import com.baverika.r_watch.data.config.AppConfig
import com.baverika.r_watch.data.local.AppDatabase
import com.baverika.r_watch.data.remote.TmdbMetadataProvider
import com.baverika.r_watch.data.repository.BackupRepository
import com.baverika.r_watch.data.repository.EpisodeRepository
import com.baverika.r_watch.data.repository.MediaRepository
import com.baverika.r_watch.data.repository.StatisticsRepository
import com.baverika.r_watch.data.repository.UserMediaRepository
import com.baverika.r_watch.data.seed.SeedDataInitializer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class RWatchApplication : Application() {

    lateinit var database: AppDatabase
        private set

    lateinit var mediaRepository: MediaRepository
        private set

    lateinit var userMediaRepository: UserMediaRepository
        private set

    lateinit var episodeRepository: EpisodeRepository
        private set

    lateinit var statisticsRepository: StatisticsRepository
        private set

    lateinit var backupRepository: BackupRepository
        private set

    override fun onCreate() {
        super.onCreate()

        AppConfig.init(this)
        database = AppDatabase.getDatabase(this)

        val metadataProvider = TmdbMetadataProvider()
        mediaRepository = MediaRepository(
            mediaDao = database.mediaDao(),
            searchHistoryDao = database.searchHistoryDao(),
            metadataProvider = metadataProvider
        )

        seasonEpisodeDao = database.seasonEpisodeDao()

        episodeRepository = EpisodeRepository(
            mediaDao = database.mediaDao(),
            seasonEpisodeDao = database.seasonEpisodeDao(),
            userMediaDao = database.userMediaDao()
        )

        userMediaRepository = UserMediaRepository(
            userMediaDao = database.userMediaDao(),
            mediaDao = database.mediaDao(),
            seasonEpisodeDao = database.seasonEpisodeDao(),
            mediaRepository = mediaRepository
        )

        statisticsRepository = StatisticsRepository(
            userMediaDao = database.userMediaDao(),
            mediaDao = database.mediaDao(),
            seasonEpisodeDao = database.seasonEpisodeDao()
        )

        backupRepository = BackupRepository(
            userMediaDao = database.userMediaDao(),
            mediaDao = database.mediaDao(),
            seasonEpisodeDao = database.seasonEpisodeDao()
        )

        // Seed offline demo data if DB is empty
        CoroutineScope(Dispatchers.IO).launch {
            SeedDataInitializer.seedIfEmpty(
                mediaDao = database.mediaDao(),
                userMediaDao = database.userMediaDao(),
                seasonEpisodeDao = database.seasonEpisodeDao()
            )
        }
    }

    private lateinit var seasonEpisodeDao: com.baverika.r_watch.data.local.dao.SeasonEpisodeDao
}
