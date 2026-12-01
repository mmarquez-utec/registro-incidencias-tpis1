package sv.edu.utec.etps1.registroincidencias.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AsistenciaDao {
    @Insert
    suspend fun insertar(asistencia: Asistencia)

    @Query("SELECT * FROM asistencia ORDER BY id DESC")
    fun listar(): Flow<List<Asistencia>>
}
