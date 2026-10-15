package sv.edu.utec.etps1.registroincidencias

import org.junit.Test

import org.junit.Assert.*

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun detectaMovimientoModeradoAlCambiarLaLectura() {
        val previous = AccelerometerReading(x = 0f, y = 0f, z = 9.8f)
        val current = AccelerometerReading(x = 3f, y = 0f, z = 9.8f)

        assertTrue(hasModerateMovement(previous, current))
    }

    @Test
    fun noMarcaMovimientoConLecturaInicialOEstable() {
        val reading = AccelerometerReading(x = 0f, y = 0f, z = 9.8f)

        assertFalse(hasModerateMovement(null, reading))
        assertFalse(hasModerateMovement(reading, reading))
    }
}
