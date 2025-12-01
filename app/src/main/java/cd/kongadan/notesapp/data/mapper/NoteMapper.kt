package cd.kongadan.notesapp.data.mapper

import cd.kongadan.notesapp.data.local.entity.NoteEntity
import cd.kongadan.notesapp.domain.model.Note

fun NoteEntity.toNote(): Note = Note(
    this.id, this.title, this.content
)

fun Note.toEntity(): NoteEntity = NoteEntity(
    this.id, this.title, this.content
)