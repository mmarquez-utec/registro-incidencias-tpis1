package sv.edu.utec.etps1.registroincidencias

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RegistroIncidenciaScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    private val mensajeIncompleto =
        "Completa la identificación, la descripción y el estado antes de guardar."

    @Test
    fun guardarFormularioVacioMuestraValidacion() {
        composeTestRule.onNodeWithTag("guardarButton").performClick()

        composeTestRule.onNodeWithTag("mensajeEstado")
            .assertTextEquals(mensajeIncompleto)
        composeTestRule.onNodeWithTag("errorEstado").assertIsDisplayed()
    }

    @Test
    fun muestraLaSeccionDeMovimientoDelDispositivo() {
        composeTestRule.onNodeWithTag("sensorMovementCard")
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag("sensorAvailability")
            .assertIsDisplayed()
    }

    @Test
    fun guardarSinEstadoSeleccionadoMuestraValidacion() {
        composeTestRule.onNodeWithTag("tituloInput")
            .performTextInput("Grupo A - Matemática")
        composeTestRule.onNodeWithTag("descripcionInput")
            .performTextInput("Registro de asistencia del horario de la mañana.")
        composeTestRule.onNodeWithTag("guardarButton").performClick()

        composeTestRule.onNodeWithTag("errorEstado").assertIsDisplayed()
    }

    @Test
    fun espaciosNoSeConsideranInformacionValida() {
        composeTestRule.onNodeWithTag("tituloInput").performTextInput("   ")
        composeTestRule.onNodeWithTag("descripcionInput").performTextInput("   ")
        composeTestRule.onNodeWithTag("estadoPresenteChip").performClick()
        composeTestRule.onNodeWithTag("guardarButton").performClick()

        composeTestRule.onNodeWithTag("mensajeEstado")
            .assertTextEquals(mensajeIncompleto)
    }

    @Test
    fun tocarEstadoMuestraRetroalimentacionVisible() {
        composeTestRule.onNodeWithTag("estadoPresenteChip").performClick()

        composeTestRule.onNodeWithTag("mensajeEstado")
            .assertIsDisplayed()
            .assertTextEquals("Estado seleccionado: Presente")
    }

    @Test
    fun guardarAsistenciaLaMuestraEnLaLista() {
        val identificacion = "Prueba ${System.currentTimeMillis()}"
        composeTestRule.onNodeWithTag("tituloInput").performTextInput(identificacion)
        composeTestRule.onNodeWithTag("descripcionInput")
            .performTextInput("Registro de asistencia del horario de la mañana.")
        composeTestRule.onNodeWithTag("estadoPresenteChip").performClick()

        composeTestRule.onNodeWithTag("guardarButton").performClick()

        composeTestRule.onNodeWithTag("mensajeEstado")
            .assertTextEquals("Asistencia guardada: $identificacion - Estado: Presente")
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodes(hasText(identificacion))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeTestRule.onNodeWithText(identificacion)
            .performScrollTo()
            .assertIsDisplayed()
    }
}
