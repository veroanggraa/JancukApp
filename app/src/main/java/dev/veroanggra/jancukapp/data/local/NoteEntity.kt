package dev.veroanggra.jancukapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter

private const val POINTS_SEPARATOR = "\u0001"

@Entity(tableName = "session_notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val noteId: Long = 0,
    val title: String,
    val points: List<String>
)

class NoteConverters {
    @TypeConverter
    fun fromPoints(points: List<String>): String = points.joinToString(POINTS_SEPARATOR)

    @TypeConverter
    fun toPoints(raw: String): List<String> = if (raw.isEmpty()) emptyList() else raw.split(POINTS_SEPARATOR)
}
