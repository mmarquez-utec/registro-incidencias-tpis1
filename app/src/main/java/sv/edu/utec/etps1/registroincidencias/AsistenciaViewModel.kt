package sv.edu.utec.etps1.registroincidencias

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

sealed interface MensajeAsistencia {
    data object Inicial : MensajeAsistencia
    data class EstadoSeleccionado(val estado: String) : MensajeAsistencia
    data class RegistroPreparado(val titulo: String, val estado: String) : MensajeAsistencia
}

fun formularioCompleto(titulo: String, descripcion: String, estado: String): Boolean =
    titulo.isNotBlank() && descripcion.isNotBlank() && estado.isNotBlank()

class AsistenciaViewModel : ViewModel() {
    var titulo by mutableStateOf("")
        private set
    var descripcion by mutableStateOf("")
        private set
    var estadoAsistencia by mutableStateOf("")
        private set
    var mensaje by mutableStateOf<MensajeAsistencia>(MensajeAsistencia.Inicial)
        private set

    val formularioCompleto: Boolean
        get() = formularioCompleto(titulo, descripcion, estadoAsistencia)

    fun actualizarTitulo(valor: String) {
        titulo = valor
    }

    fun actualizarDescripcion(valor: String) {
        descripcion = valor
    }

    fun seleccionarEstado(estado: String) {
        estadoAsistencia = estado
        mensaje = MensajeAsistencia.EstadoSeleccionado(estado)
    }

    fun prepararRegistro() {
        if (!formularioCompleto) return
        mensaje = MensajeAsistencia.RegistroPreparado(titulo.trim(), estadoAsistencia)
    }
}
