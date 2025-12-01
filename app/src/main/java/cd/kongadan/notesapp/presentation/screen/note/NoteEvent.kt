package cd.kongadan.notesapp.presentation.screen.note

sealed interface NoteEvent {
    data class TitleChange(val value: String): NoteEvent
    data class ContentChange(val value: String): NoteEvent
    object Save: NoteEvent
    object NavigateBack: NoteEvent
    object Delete: NoteEvent
}