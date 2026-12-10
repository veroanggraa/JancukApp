package dev.veroanggra.jancukapp.domain.usecase

import dev.veroanggra.jancukapp.domain.model.NoteSaveResult
import dev.veroanggra.jancukapp.domain.repository.NoteRepository

class GetSessionNotesUseCase(private val repository: NoteRepository) {
    suspend operator fun invoke(): List<NoteSaveResult> = repository.getAllNotes()
}
