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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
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
import sv.edu.utec.etps1.registroincidencias.ui.theme.RegistroIncidenciasTheme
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
fun RegistroAsistenciaScreen() {
    var titulo by rememberSaveable { mutableStateOf("") }
    var descripcion by rememberSaveable { mutableStateOf("") }
    var estadoAsistencia by rememberSaveable { mutableStateOf("") }
    val mensajeInicial = stringResource(R.string.feedback_initial)
    var mensaje by rememberSaveable { mutableStateOf(mensajeInicial) }

    val formularioCompleto = titulo.isNotBlank() &&
        descripcion.isNotBlank() &&
        estadoAsistencia.isNotBlank()
    val context = LocalContext.current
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
            .imePadding()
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
            value = titulo,
            onValueChange = { titulo = it },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("tituloInput"),
            label = { Text(stringResource(R.string.field_title)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Next
            )
        )

        OutlinedTextField(
            value = descripcion,
            onValueChange = { descripcion = it },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("descripcionInput"),
            label = { Text(stringResource(R.string.field_description)) },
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
                    selected = estadoAsistencia == estado,
                    onClick = {
                        estadoAsistencia = estado
                        mensaje = context.getString(
                            R.string.feedback_status_selected,
                            estado
                        )
                    },
                    label = { Text(estado) },
                    modifier = Modifier.testTag(etiquetaPrueba)
                )
            }
        }

        Button(
            onClick = {
                mensaje = context.getString(
                    R.string.feedback_report_ready,
                    titulo.trim(),
                    estadoAsistencia
                )
                focusManager.clearFocus()
            },
            enabled = formularioCompleto,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("crearReporteButton")
        ) {
            Text(stringResource(R.string.action_create_report))
        }

        AccelerometerMovementCard()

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
fun RegistroAsistenciasPreview() {
    RegistroIncidenciasTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            RegistroAsistenciaScreen()
        }
    }
}
