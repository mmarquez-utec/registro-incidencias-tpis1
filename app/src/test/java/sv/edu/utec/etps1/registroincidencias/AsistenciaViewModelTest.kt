package sv.edu.utec.etps1.registroincidencias

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import sv.edu.utec.etps1.registroincidencias.data.Asistencia
import sv.edu.utec.etps1.registroincidencias.data.AsistenciaDao

private class AsistenciaDaoEnMemoria : AsistenciaDao {
    val registros = MutableStateFlow<List<Asistencia>>(emptyList())

    override suspend fun insertar(asistencia: Asistencia) {
        registros.value = listOf(asistencia.copy(id = registros.value.size + 1)) + registros.value
    }

    override fun listar(): Flow<List<Asistencia>> = registros
}

@OptIn(ExperimentalCoroutinesApi::class)
class AsistenciaViewModelTest {
    private val dao = AsistenciaDaoEnMemoria()
    private lateinit var vm: AsistenciaViewModel

    @Before
    fun preparar() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        vm = AsistenciaViewModel(dao, reloj = { 1_000L })
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
    }

    @Test
    fun espaciosNoCompletanElFormulario() {
        vm.actualizarTitulo("   ")
        vm.actualizarDescripcion("   ")
        vm.seleccionarEstado("Presente")

        assertFalse(vm.formularioCompleto)
    }

    @Test
    fun seleccionarEstadoActualizaEstadoYMensaje() {
        vm.seleccionarEstado("Ausente")

        assertEquals("Ausente", vm.estadoAsistencia)
        assertEquals(MensajeAsistencia.EstadoSeleccionado("Ausente"), vm.mensaje)
    }

    @Test
    fun guardarIncompletoMuestraValidacionYNoInserta() {
        vm.actualizarTitulo("Grupo A")
        vm.guardar()

        assertTrue(vm.mostrarErrores)
        assertEquals(MensajeAsistencia.FormularioIncompleto, vm.mensaje)
        assertTrue(dao.registros.value.isEmpty())
    }

    @Test
    fun guardarCompletoInsertaYLimpiaElFormulario() {
        vm.actualizarTitulo("  Grupo A  ")
        vm.actualizarDescripcion("Horario de la mañana")
        vm.seleccionarEstado("Presente")

        vm.guardar()

        assertEquals(
            listOf(
                Asistencia(
                    id = 1,
                    identificacion = "Grupo A",
                    descripcion = "Horario de la mañana",
                    estado = "Presente",
                    fechaRegistro = 1_000L
                )
            ),
            dao.registros.value
        )
        assertEquals(MensajeAsistencia.AsistenciaGuardada("Grupo A", "Presente"), vm.mensaje)
        assertEquals("", vm.titulo)
        assertEquals("", vm.estadoAsistencia)
        assertFalse(vm.mostrarErrores)
    }
}
