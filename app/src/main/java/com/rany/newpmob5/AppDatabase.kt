package com.rany.post5.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.rany.post5.model.PostModel

@Database(entities = [PostModel::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun postDao(): PostDao
}
