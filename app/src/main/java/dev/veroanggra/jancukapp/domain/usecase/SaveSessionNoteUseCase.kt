package dev.veroanggra.jancukapp.domain.usecase

import dev.veroanggra.jancukapp.domain.model.NoteSaveResult
import dev.veroanggra.jancukapp.domain.repository.NoteRepository

class SaveSessionNoteUseCase(private val repository: NoteRepository) {
    suspend operator fun invoke(title: String, points: List<String>): NoteSaveResult =
        repository.saveNote(title, points)
}
