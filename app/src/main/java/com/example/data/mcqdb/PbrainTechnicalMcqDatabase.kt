package com.example.data.mcqdb

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
  entities = [
    TechnicalSubjectEntity::class,
    McqQuestionEntity::class,
    McqOptionEntity::class
  ],
  version = 1,
  exportSchema = false
)
@TypeConverters(TechnicalMcqTypeConverters::class)
abstract class PbrainTechnicalMcqDatabase : RoomDatabase() {

  abstract fun technicalMcqDao(): TechnicalMcqDao

  companion object {
    @Volatile
    private var INSTANCE: PbrainTechnicalMcqDatabase? = null

    fun getInstance(context: Context): PbrainTechnicalMcqDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          PbrainTechnicalMcqDatabase::class.java,
          "pbrain_technical_mcq_bank.db"
        ).build().also { INSTANCE = it }
      }
    }
  }
}
