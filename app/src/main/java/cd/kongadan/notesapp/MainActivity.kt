package cd.kongadan.notesapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import cd.kongadan.notesapp.presentation.screen.NoteListViewModel
import cd.kongadan.notesapp.presentation.screen.note.NoteScreen
import cd.kongadan.notesapp.presentation.screen.note.NoteViewModel
import cd.kongadan.notesapp.presentation.screen.note_list.NoteListScreen
import cd.kongadan.notesapp.ui.theme.NotesAppTheme
import cd.kongadan.notesapp.ui.utils.Route
import cd.kongadan.notesapp.ui.utils.UIEvent
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NotesAppTheme {
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = Route.NOTE_LIST){
                    composable(route = Route.NOTE_LIST){
                        val viewModel = hiltViewModel<NoteListViewModel>()
                        val noteList by viewModel.noteList.collectAsStateWithLifecycle()
                        NoteListScreen(
                            noteList = noteList,
                            onNoteClick = { note ->
                                navController.navigate("${Route.NOTE}?id=${note.id}")
                            },
                            onAddNoteClick = {
                                navController.navigate(Route.NOTE)
                            }
                        )
                    }

                    composable(route = "${Route.NOTE}?id={id}",
                               arguments = listOf(
                                   navArgument("id"){
                                       type = NavType.IntType
                                       defaultValue = -1
                                   }
                               )
                    ){
                        val viewModel = hiltViewModel<NoteViewModel>()
                        val state by viewModel.state.collectAsStateWithLifecycle()
                        LaunchedEffect(true) {
                            viewModel.event.collect { event ->
                                when(event){
                                    is UIEvent.NavigateBack -> {
                                        navController.popBackStack()
                                    }
                                    else -> {}
                                }
                            }
                        }
                        NoteScreen(state = state , onEvent = viewModel::onEvent)
                    }
                }
            }
        }
    }
}
