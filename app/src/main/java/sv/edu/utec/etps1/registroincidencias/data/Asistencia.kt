package sv.edu.utec.etps1.registroincidencias.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "asistencia")
data class Asistencia(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val identificacion: String,
    val descripcion: String,
    val estado: String,
    val fechaRegistro: Long
)
