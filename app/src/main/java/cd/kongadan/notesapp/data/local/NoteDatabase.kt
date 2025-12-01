package cd.kongadan.notesapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import cd.kongadan.notesapp.data.local.dao.NoteDao
import cd.kongadan.notesapp.data.local.entity.NoteEntity

@Database(
    version = 1,
    entities = [NoteEntity::class]
)
abstract class NoteDatabase: RoomDatabase() {

    abstract val dao: NoteDao
    companion object{
        const val name ="note_db"
    }
}