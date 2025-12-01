package cd.kongadan.notesapp.ui.utils

sealed interface UIEvent {
    data class Navigate(val route:String): UIEvent
    object NavigateBack: UIEvent
}