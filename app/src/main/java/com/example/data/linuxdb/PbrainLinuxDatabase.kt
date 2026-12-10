package com.example.data.linuxdb

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
  entities = [
    LinuxModuleEntity::class,
    LinuxTopicEntity::class,
    LinuxProgramEntity::class,
    LinuxProjectEntity::class
  ],
  version = 1,
  exportSchema = false
)
@TypeConverters(LinuxRoomTypeConverters::class)
abstract class PbrainLinuxDatabase : RoomDatabase() {

  abstract fun linuxCourseDao(): LinuxCourseDao

  companion object {
    @Volatile
    private var INSTANCE: PbrainLinuxDatabase? = null

    fun getInstance(context: Context): PbrainLinuxDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          PbrainLinuxDatabase::class.java,
          "pbrain_linux_curriculum.db"
        )
          .fallbackToDestructiveMigration()
          .build()
          .also { INSTANCE = it }
      }
    }
  }
}
