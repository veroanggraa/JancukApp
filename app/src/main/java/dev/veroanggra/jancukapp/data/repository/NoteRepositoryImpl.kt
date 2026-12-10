package dev.veroanggra.jancukapp.data.repository

import dev.veroanggra.jancukapp.data.local.NoteDao
import dev.veroanggra.jancukapp.data.local.NoteEntity
import dev.veroanggra.jancukapp.domain.model.NoteSaveResult
import dev.veroanggra.jancukapp.domain.repository.NoteRepository

/** Room-backed session-note store, so notes survive across app restarts and process death. */
class NoteRepositoryImpl(private val noteDao: NoteDao) : NoteRepository {

    override suspend fun saveNote(title: String, points: List<String>): NoteSaveResult {
        val noteId = noteDao.insert(NoteEntity(title = title, points = points))
        return NoteSaveResult(noteId = noteId, title = title, points = points, isSaved = true)
    }

    override suspend fun getAllNotes(): List<NoteSaveResult> =
        noteDao.getAll().map { entity ->
            NoteSaveResult(noteId = entity.noteId, title = entity.title, points = entity.points, isSaved = true)
        }
}
