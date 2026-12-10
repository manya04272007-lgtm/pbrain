package com.example.data.progressdb

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
  entities = [
    CompletedTopicEntity::class,
    QuizScoreEntity::class,
    ProgressSeedMarkerEntity::class
  ],
  version = 1,
  exportSchema = false
)
@TypeConverters(ProgressTypeConverters::class)
abstract class PbrainProgressDatabase : RoomDatabase() {

  abstract fun progressDao(): ProgressDao

  companion object {
    @Volatile
    private var INSTANCE: PbrainProgressDatabase? = null

    fun getInstance(context: Context): PbrainProgressDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          PbrainProgressDatabase::class.java,
          "pbrain_user_progress.db"
        )
          .fallbackToDestructiveMigration()
          .build()
          .also { INSTANCE = it }
      }
    }
  }
}
