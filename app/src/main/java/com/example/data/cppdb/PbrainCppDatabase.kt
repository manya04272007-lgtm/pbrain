package com.example.data.cppdb

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
  entities = [CppTierEntity::class, CppLessonEntity::class],
  version = 1,
  exportSchema = false
)
@TypeConverters(CppRoomTypeConverters::class)
abstract class PbrainCppDatabase : RoomDatabase() {

  abstract fun cppLessonDao(): CppLessonDao

  companion object {
    @Volatile
    private var INSTANCE: PbrainCppDatabase? = null

    fun getInstance(context: Context): PbrainCppDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          PbrainCppDatabase::class.java,
          "pbrain_cpp_curriculum.db"
        ).build().also { INSTANCE = it }
      }
    }
  }
}
