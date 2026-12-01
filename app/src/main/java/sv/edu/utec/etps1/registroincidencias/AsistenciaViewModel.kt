package sv.edu.utec.etps1.registroincidencias

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import sv.edu.utec.etps1.registroincidencias.data.AppDatabase
import sv.edu.utec.etps1.registroincidencias.data.Asistencia
import sv.edu.utec.etps1.registroincidencias.data.AsistenciaDao

sealed interface MensajeAsistencia {
    data object Inicial : MensajeAsistencia
    data object FormularioIncompleto : MensajeAsistencia
    data class EstadoSeleccionado(val estado: String) : MensajeAsistencia
    data class AsistenciaGuardada(val identificacion: String, val estado: String) : MensajeAsistencia
}

fun formularioCompleto(titulo: String, descripcion: String, estado: String): Boolean =
    titulo.isNotBlank() && descripcion.isNotBlank() && estado.isNotBlank()

class AsistenciaViewModel(
    private val dao: AsistenciaDao,
    private val reloj: () -> Long = System::currentTimeMillis
) : ViewModel() {
    var titulo by mutableStateOf("")
        private set
    var descripcion by mutableStateOf("")
        private set
    var estadoAsistencia by mutableStateOf("")
        private set
    var mensaje by mutableStateOf<MensajeAsistencia>(MensajeAsistencia.Inicial)
        private set
    var mostrarErrores by mutableStateOf(false)
        private set

    val registros: StateFlow<List<Asistencia>> = dao.listar().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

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

    fun guardar() {
        if (!formularioCompleto) {
            mostrarErrores = true
            mensaje = MensajeAsistencia.FormularioIncompleto
            return
        }

        val asistencia = Asistencia(
            identificacion = titulo.trim(),
            descripcion = descripcion.trim(),
            estado = estadoAsistencia,
            fechaRegistro = reloj()
        )
        viewModelScope.launch {
            dao.insertar(asistencia)
            mensaje = MensajeAsistencia.AsistenciaGuardada(asistencia.identificacion, asistencia.estado)
            limpiarFormulario()
        }
    }

    private fun limpiarFormulario() {
        titulo = ""
        descripcion = ""
        estadoAsistencia = ""
        mostrarErrores = false
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val aplicacion = checkNotNull(this[APPLICATION_KEY])
                AsistenciaViewModel(AppDatabase.getInstance(aplicacion).asistenciaDao())
            }
        }
    }
}
