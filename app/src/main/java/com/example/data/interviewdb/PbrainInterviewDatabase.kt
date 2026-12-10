package com.example.data.interviewdb

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import java.lang.ref.WeakReference

@Database(
  entities = [
    InterviewTextQuestionEntity::class,
    InterviewAptitudeQuestionEntity::class,
    InterviewCodingChallengeEntity::class,
    CachedMockQuestionEntity::class,
    CachedInterviewEvaluationEntity::class,
    CachedInterviewCodingOutputEntity::class,
    InterviewProgressCacheEntity::class
  ],
  version = 1,
  exportSchema = false
)
@TypeConverters(InterviewPrepRoomTypeConverters::class)
abstract class PbrainInterviewDatabase : RoomDatabase() {

  abstract fun interviewPrepDao(): InterviewPrepDao

  companion object {
    @Volatile
    private var INSTANCE: PbrainInterviewDatabase? = null

    @Volatile
    private var instanceAppRef: WeakReference<Context>? = null

    fun getInstance(context: Context): PbrainInterviewDatabase {
      val appContext = context.applicationContext ?: context
      val existing = INSTANCE
      if (existing != null && existing.isOpen && instanceAppRef?.get() === appContext) {
        return existing
      }
      return synchronized(this) {
        val doubleChecked = INSTANCE
        if (doubleChecked != null && doubleChecked.isOpen && instanceAppRef?.get() === appContext) {
          doubleChecked
        } else {
          Room.databaseBuilder(
            appContext,
            PbrainInterviewDatabase::class.java,
            "pbrain_interview_prep_cache.db"
          )
            .fallbackToDestructiveMigration()
            .build()
            .also {
              INSTANCE = it
              instanceAppRef = WeakReference(appContext)
            }
        }
      }
    }
  }
}
