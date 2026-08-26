package com.baverika.r_watch.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.baverika.r_watch.data.local.dao.MediaDao
import com.baverika.r_watch.data.local.dao.SearchHistoryDao
import com.baverika.r_watch.data.local.dao.SeasonEpisodeDao
import com.baverika.r_watch.data.local.dao.UserMediaDao
import com.baverika.r_watch.data.local.entity.EpisodeEntity
import com.baverika.r_watch.data.local.entity.EpisodeProgressEntity
import com.baverika.r_watch.data.local.entity.GenreEntity
import com.baverika.r_watch.data.local.entity.MediaEntity
import com.baverika.r_watch.data.local.entity.MediaGenreCrossRef
import com.baverika.r_watch.data.local.entity.SearchHistoryEntity
import com.baverika.r_watch.data.local.entity.SeasonEntity
import com.baverika.r_watch.data.local.entity.UserMediaEntity

@Database(
    entities = [
        MediaEntity::class,
        GenreEntity::class,
        MediaGenreCrossRef::class,
        SeasonEntity::class,
        EpisodeEntity::class,
        UserMediaEntity::class,
        EpisodeProgressEntity::class,
        SearchHistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun mediaDao(): MediaDao
    abstract fun userMediaDao(): UserMediaDao
    abstract fun seasonEpisodeDao(): SeasonEpisodeDao
    abstract fun searchHistoryDao(): SearchHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "rwatch_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
