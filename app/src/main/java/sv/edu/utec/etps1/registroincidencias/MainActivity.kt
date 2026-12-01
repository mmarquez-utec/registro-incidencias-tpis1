package sv.edu.utec.etps1.registroincidencias

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import sv.edu.utec.etps1.registroincidencias.data.Asistencia
import sv.edu.utec.etps1.registroincidencias.ui.theme.RegistroIncidenciasTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.sqrt

data class AccelerometerReading(
    val x: Float,
    val y: Float,
    val z: Float
)

private const val MODERATE_MOVEMENT_THRESHOLD = 2f

fun hasModerateMovement(
    previous: AccelerometerReading?,
    current: AccelerometerReading
): Boolean {
    if (previous == null) return false

    val difference = sqrt(
        (current.x - previous.x) * (current.x - previous.x) +
            (current.y - previous.y) * (current.y - previous.y) +
            (current.z - previous.z) * (current.z - previous.z)
    )
    return difference >= MODERATE_MOVEMENT_THRESHOLD
}

class MainActivity : ComponentActivity() {
    companion object {
        private const val LIFECYCLE_TAG = "TPIS1_LIFECYCLE"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(LIFECYCLE_TAG, "onCreate")
        setContent {
            RegistroIncidenciasTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    RegistroAsistenciaScreen()
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(LIFECYCLE_TAG, "onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(LIFECYCLE_TAG, "onResume")
    }

    override fun onPause() {
        Log.d(LIFECYCLE_TAG, "onPause")
        super.onPause()
    }

    override fun onStop() {
        Log.d(LIFECYCLE_TAG, "onStop")
        super.onStop()
    }

    override fun onDestroy() {
        Log.d(LIFECYCLE_TAG, "onDestroy")
        super.onDestroy()
    }
}

@Composable
fun RegistroAsistenciaScreen(
    vm: AsistenciaViewModel = viewModel(factory = AsistenciaViewModel.Factory)
) {
    val registros by vm.registros.collectAsStateWithLifecycle()
    val mensaje = when (val estadoMensaje = vm.mensaje) {
        MensajeAsistencia.Inicial -> stringResource(R.string.feedback_initial)
        MensajeAsistencia.FormularioIncompleto -> stringResource(R.string.feedback_incomplete)
        is MensajeAsistencia.EstadoSeleccionado ->
            stringResource(R.string.feedback_status_selected, estadoMensaje.estado)
        is MensajeAsistencia.AsistenciaGuardada -> stringResource(
            R.string.feedback_saved,
            estadoMensaje.identificacion,
            estadoMensaje.estado
        )
    }
    val errorTitulo = vm.mostrarErrores && vm.titulo.isBlank()
    val errorDescripcion = vm.mostrarErrores && vm.descripcion.isBlank()
    val errorEstado = vm.mostrarErrores && vm.estadoAsistencia.isBlank()
    val opcionesEstado = listOf(
        stringResource(R.string.status_present) to "estadoPresenteChip",
        stringResource(R.string.status_absent) to "estadoAusenteChip",
        stringResource(R.string.status_excused) to "estadoJustificadoChip"
    )
    val focusManager: FocusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = stringResource(R.string.screen_title),
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = stringResource(R.string.screen_instruction),
            style = MaterialTheme.typography.bodyLarge
        )

        OutlinedTextField(
            value = vm.titulo,
            onValueChange = vm::actualizarTitulo,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("tituloInput"),
            label = { Text(stringResource(R.string.field_title)) },
            isError = errorTitulo,
            supportingText = if (errorTitulo) {
                { Text(stringResource(R.string.error_required)) }
            } else {
                null
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Next
            )
        )

        OutlinedTextField(
            value = vm.descripcion,
            onValueChange = vm::actualizarDescripcion,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("descripcionInput"),
            label = { Text(stringResource(R.string.field_description)) },
            isError = errorDescripcion,
            supportingText = if (errorDescripcion) {
                { Text(stringResource(R.string.error_required)) }
            } else {
                null
            },
            minLines = 3,
            maxLines = 4,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = { focusManager.clearFocus() }
            )
        )

        Text(
            text = stringResource(R.string.attendance_status_title),
            style = MaterialTheme.typography.titleMedium
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            opcionesEstado.forEach { (estado, etiquetaPrueba) ->
                FilterChip(
                    selected = vm.estadoAsistencia == estado,
                    onClick = { vm.seleccionarEstado(estado) },
                    label = { Text(estado) },
                    modifier = Modifier.testTag(etiquetaPrueba)
                )
            }
        }
        if (errorEstado) {
            Text(
                text = stringResource(R.string.error_status_required),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.testTag("errorEstado")
            )
        }

        Button(
            onClick = {
                vm.guardar()
                focusManager.clearFocus()
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("guardarButton")
        ) {
            Text(stringResource(R.string.action_save))
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.feedback_heading),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = mensaje,
                    modifier = Modifier.testTag("mensajeEstado")
                )
            }
        }

        AsistenciasGuardadasCard(registros)

        AccelerometerMovementCard()
    }
}

@Composable
fun AsistenciasGuardadasCard(registros: List<Asistencia>) {
    val formatoFecha = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("listaAsistencias")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.saved_title),
                style = MaterialTheme.typography.titleMedium
            )
            if (registros.isEmpty()) {
                Text(stringResource(R.string.saved_empty))
            }
            registros.forEachIndexed { indice, asistencia ->
                if (indice > 0) HorizontalDivider()
                Column(modifier = Modifier.testTag("asistenciaItem")) {
                    Text(
                        text = asistencia.identificacion,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = stringResource(
                            R.string.saved_item_detail,
                            asistencia.estado,
                            formatoFecha.format(Date(asistencia.fechaRegistro))
                        ),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = asistencia.descripcion,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
fun AccelerometerMovementCard() {
    val context = LocalContext.current
    val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    var reading by remember {
        mutableStateOf(AccelerometerReading(x = 0f, y = 0f, z = 0f))
    }
    var movementDetected by remember { mutableStateOf(false) }

    DisposableEffect(accelerometer) {
        if (accelerometer == null) {
            onDispose { }
        } else {
            var previousReading: AccelerometerReading? = null
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val currentReading = AccelerometerReading(
                        x = event.values[0],
                        y = event.values[1],
                        z = event.values[2]
                    )
                    movementDetected = hasModerateMovement(previousReading, currentReading)
                    reading = currentReading
                    previousReading = currentReading
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }

            sensorManager.registerListener(
                listener,
                accelerometer,
                SensorManager.SENSOR_DELAY_NORMAL
            )

            onDispose { sensorManager.unregisterListener(listener) }
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sensorMovementCard")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.sensor_title),
                style = MaterialTheme.typography.titleMedium
            )

            if (accelerometer == null) {
                Text(
                    text = stringResource(R.string.sensor_not_available),
                    modifier = Modifier.testTag("sensorAvailability")
                )
            } else {
                Text(
                    text = stringResource(R.string.sensor_available),
                    modifier = Modifier.testTag("sensorAvailability")
                )
                Text(stringResource(R.string.sensor_axis_value, "X", reading.x))
                Text(stringResource(R.string.sensor_axis_value, "Y", reading.y))
                Text(stringResource(R.string.sensor_axis_value, "Z", reading.z))
                Text(
                    text = stringResource(
                        if (movementDetected) {
                            R.string.sensor_moderate_movement
                        } else {
                            R.string.sensor_no_significant_movement
                        }
                    ),
                    modifier = Modifier.testTag("sensorMovementStatus")
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AsistenciasGuardadasPreview() {
    RegistroIncidenciasTheme {
        AsistenciasGuardadasCard(
            registros = listOf(
                Asistencia(
                    id = 1,
                    identificacion = "Grupo A - Programación",
                    descripcion = "Clase de las 8:00 a. m.",
                    estado = "Presente",
                    fechaRegistro = 0L
                )
            )
        )
    }
}
