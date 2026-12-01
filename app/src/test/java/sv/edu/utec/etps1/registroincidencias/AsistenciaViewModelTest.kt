package sv.edu.utec.etps1.registroincidencias

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AsistenciaViewModelTest {

    @Test
    fun espaciosNoCompletanElFormulario() {
        val vm = AsistenciaViewModel()
        vm.actualizarTitulo("   ")
        vm.actualizarDescripcion("   ")
        vm.seleccionarEstado("Presente")

        assertFalse(vm.formularioCompleto)
    }

    @Test
    fun seleccionarEstadoActualizaEstadoYMensaje() {
        val vm = AsistenciaViewModel()
        vm.seleccionarEstado("Ausente")

        assertEquals("Ausente", vm.estadoAsistencia)
        assertEquals(MensajeAsistencia.EstadoSeleccionado("Ausente"), vm.mensaje)
    }

    @Test
    fun prepararRegistroUsaTituloSinEspaciosExtremos() {
        val vm = AsistenciaViewModel()
        vm.actualizarTitulo("  Grupo A  ")
        vm.actualizarDescripcion("Horario de la mañana")
        vm.seleccionarEstado("Presente")

        assertTrue(vm.formularioCompleto)
        vm.prepararRegistro()

        assertEquals(MensajeAsistencia.RegistroPreparado("Grupo A", "Presente"), vm.mensaje)
    }

    @Test
    fun prepararRegistroIncompletoNoCambiaElMensaje() {
        val vm = AsistenciaViewModel()
        vm.actualizarTitulo("Grupo A")
        vm.prepararRegistro()

        assertEquals(MensajeAsistencia.Inicial, vm.mensaje)
    }
}
