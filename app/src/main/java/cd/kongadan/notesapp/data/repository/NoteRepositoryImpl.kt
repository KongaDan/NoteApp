package cd.kongadan.notesapp.data.repository

import cd.kongadan.notesapp.data.local.dao.NoteDao
import cd.kongadan.notesapp.data.mapper.toEntity
import cd.kongadan.notesapp.data.mapper.toNote
import cd.kongadan.notesapp.domain.model.Note
import cd.kongadan.notesapp.domain.repository.NoteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class NoteRepositoryImpl(
    private val dao: NoteDao
): NoteRepository {
    override fun getAllNotes(): Flow<List<Note>> {
        return dao.getAllNotes()
            .map { noteList ->
                noteList.map { note ->
                    note.toNote()
                }
            }
    }

    override suspend fun getNoteById(id: Int): Note? {
       return dao.getNoteById(id)?.toNote()
    }

    override suspend fun insertNote(note: Note) {
        dao.insertNote(note.toEntity())
    }

    override suspend fun deleteNote(note: Note) {
        dao.deleteNote(note.toEntity())
    }

    override suspend fun updateNote(note: Note) {
        dao.updateNote(note.toEntity())
    }
}