package com.example.data.quizdb

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
  entities = [QuizQuestionEntity::class, QuizOptionEntity::class],
  version = 1,
  exportSchema = false
)
@TypeConverters(QuizTypeConverters::class)
abstract class PbrainQuizDatabase : RoomDatabase() {

  abstract fun quizDao(): QuizDao

  companion object {
    @Volatile
    private var INSTANCE: PbrainQuizDatabase? = null

    fun getInstance(context: Context): PbrainQuizDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          PbrainQuizDatabase::class.java,
          "pbrain_quiz_engine.db"
        ).build().also { INSTANCE = it }
      }
    }
  }
}
