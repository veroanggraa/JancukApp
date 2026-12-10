package dev.veroanggra.jancukapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(entities = [NoteEntity::class], version = 1, exportSchema = false)
@TypeConverters(NoteConverters::class)
abstract class JancukDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
}
