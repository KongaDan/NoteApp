package cd.kongadan.notesapp.presentation.screen.note

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cd.kongadan.notesapp.domain.model.Note
import cd.kongadan.notesapp.domain.repository.NoteRepository
import cd.kongadan.notesapp.ui.utils.UIEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NoteViewModel @Inject constructor(
    private val repository: NoteRepository,
    private val savedStateHandle: SavedStateHandle
): ViewModel() {
    private val _state = MutableStateFlow(NoteState())
    val state = _state.asStateFlow()

    private val _event = Channel<UIEvent>()
    val event = _event.receiveAsFlow()

    init {
        val id: Int = savedStateHandle.get<Int>("id") ?: -1
        if(id != -1){
            viewModelScope.launch {
                repository.getNoteById(id)?.let { note ->
                    _state.update { screenState ->
                        screenState.copy(
                            id = note.id,
                            content = note.content,
                            title = note.title
                        )
                    }
                }
            }
        }
    }
    private fun sendEvent(event: UIEvent){
        viewModelScope.launch {
            _event.send(event)
        }
    }
    fun onEvent(event: NoteEvent){
        when(event){
            is NoteEvent.ContentChange -> {
                _state.update { it.copy(content = event.value) }

            }
            is NoteEvent.TitleChange -> {
                _state.update {
                    it.copy(title = event.value)
                }

            }
            NoteEvent.NavigateBack -> sendEvent(UIEvent.NavigateBack)
            NoteEvent.Save -> {
                viewModelScope.launch {
                    val state = state.value
                    if(state.id == null || state.id == -1 ){
                        repository.insertNote(
                            Note(
                                id = null,
                                title = state.title,
                                content = state.content
                            )
                        )
                    }else {
                        repository.updateNote(
                            note = Note(
                                id = state.id,
                                title = state.title,
                                content = state.content
                            )
                        )
                    }
                    sendEvent(UIEvent.NavigateBack)
                }

            }
            NoteEvent.Delete -> {
                viewModelScope.launch {
                    val state = state.value
                    val note= Note(
                        id = state.id,
                        title = state.title,
                        content = state.content
                    )
                    repository.deleteNote(note)
                }
                sendEvent(UIEvent.NavigateBack)
            }


        }
    }

}