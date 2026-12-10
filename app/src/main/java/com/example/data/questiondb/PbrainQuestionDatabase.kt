package com.example.data.questiondb

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
  entities = [Question::class],
  version = 1,
  exportSchema = false
)
@TypeConverters(QuestionTypeConverters::class)
abstract class PbrainQuestionDatabase : RoomDatabase() {

  abstract fun questionDao(): QuestionDao

  companion object {
    @Volatile
    private var INSTANCE: PbrainQuestionDatabase? = null

    fun getInstance(context: Context): PbrainQuestionDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          PbrainQuestionDatabase::class.java,
          "pbrain_questions.db"
        ).build().also { INSTANCE = it }
      }
    }
  }
}
