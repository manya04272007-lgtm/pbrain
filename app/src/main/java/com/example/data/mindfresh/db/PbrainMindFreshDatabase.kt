package com.example.data.mindfresh.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import java.lang.ref.WeakReference

@Database(
  entities = [
    MindFreshQuestionEntity::class,
    MindFreshCategoryCacheEntity::class,
    MindFreshProgressCacheEntity::class
  ],
  version = 1,
  exportSchema = false
)
@TypeConverters(MindFreshRoomTypeConverters::class)
abstract class PbrainMindFreshDatabase : RoomDatabase() {

  abstract fun mindFreshDao(): MindFreshDao

  companion object {
    @Volatile
    private var INSTANCE: PbrainMindFreshDatabase? = null

    @Volatile
    private var instanceAppRef: WeakReference<Context>? = null

    fun getInstance(context: Context): PbrainMindFreshDatabase {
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
            PbrainMindFreshDatabase::class.java,
            "pbrain_mind_fresh_cache.db"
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
