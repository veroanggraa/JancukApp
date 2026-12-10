package dev.veroanggra.jancukapp.domain.repository

import dev.veroanggra.jancukapp.domain.model.NoteSaveResult

interface NoteRepository {
    suspend fun saveNote(title: String, points: List<String>): NoteSaveResult
    suspend fun getAllNotes(): List<NoteSaveResult>
}
