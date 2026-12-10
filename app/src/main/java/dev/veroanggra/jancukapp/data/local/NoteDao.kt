package dev.veroanggra.jancukapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface NoteDao {
    @Insert
    suspend fun insert(note: NoteEntity): Long

    @Query("SELECT * FROM session_notes ORDER BY noteId DESC")
    suspend fun getAll(): List<NoteEntity>
}
