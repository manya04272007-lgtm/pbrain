package com.example.data.aidb

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
  entities = [
    AiModuleEntity::class,
    AiTopicEntity::class,
    AiProgramEntity::class,
    AiProjectEntity::class
  ],
  version = 1,
  exportSchema = false
)
@TypeConverters(AiRoomTypeConverters::class)
abstract class PbrainAiDatabase : RoomDatabase() {

  abstract fun aiCourseDao(): AiCourseDao

  companion object {
    @Volatile
    private var INSTANCE: PbrainAiDatabase? = null

    fun getInstance(context: Context): PbrainAiDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          PbrainAiDatabase::class.java,
          "pbrain_ai_curriculum.db"
        )
          .fallbackToDestructiveMigration()
          .build()
          .also { INSTANCE = it }
      }
    }
  }
}
