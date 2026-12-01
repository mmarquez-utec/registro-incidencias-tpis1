# Registro de asistencias

Aplicación Android desarrollada como parte de la materia **Técnicas de Producción Industrial de Software I**. El objetivo del proyecto es evolucionar hacia una herramienta para registrar asistencia de alumnos en horarios definidos y consultar reportes básicos durante el ciclo.

## Funcionalidad implementada

- Captura una identificación breve del registro de asistencia.
- Captura una descripción o detalle del horario en un campo multilínea.
- Configura el teclado contextual con capitalización por oración y acciones IME **Next** / **Done**.
- Permite seleccionar mediante toque el estado de asistencia: **Presente**, **Ausente** o **Justificado**.
- Mantiene los datos del formulario en un `ViewModel`, conservándolos al rotar el dispositivo.
- Valida al guardar que los campos tengan información y exista un estado seleccionado; marca en rojo lo que falta.
- Guarda cada asistencia en una base de datos local SQLite mediante Room.
- Muestra la lista de asistencias guardadas, que sigue disponible al cerrar y volver a abrir la aplicación.
- Muestra retroalimentación visible al seleccionar un estado y al guardar el registro.
- Integra una lectura inicial del acelerómetro para mostrar movimiento del dispositivo.

> Esta versión todavía no administra catálogos reales de alumnos, horarios o materias.

## Sensor integrado

La pantalla usa el acelerómetro del dispositivo mediante `SensorManager` y `SensorEventListener`. Muestra los valores X, Y y Z en m/s², además de un mensaje que indica si hay movimiento moderado.

La lectura es únicamente informativa: todavía no marca asistencias de forma automática. Si el dispositivo no cuenta con acelerómetro, la aplicación muestra un mensaje claro para documentar esa limitación.

## Bitácora del ciclo de vida

Como avance de la semana 14, `MainActivity` registra en Logcat sus callbacks de ciclo de vida con la etiqueta `TPIS1_LIFECYCLE`: `onCreate`, `onStart`, `onResume`, `onPause`, `onStop` y `onDestroy`.

Para observarlos en un teléfono o emulador, ejecuta la aplicación desde Android Studio, abre Logcat y filtra por `TPIS1_LIFECYCLE`. Limpia el registro antes de cada escenario y prueba la apertura inicial, Home y regreso, rotación del dispositivo y Back seguido de una nueva apertura.

La secuencia puede variar según la versión de Android, el fabricante y la acción realizada. La evidencia debe reflejar únicamente los callbacks observados en el dispositivo.

## Estado con ViewModel

Como avance de la semana 16, el estado del formulario se trasladó a `AsistenciaViewModel`: identificación, descripción, estado de asistencia y mensaje de retroalimentación. El composable `RegistroAsistenciaScreen` obtiene el ViewModel con `viewModel()`, lee sus valores y envía los eventos de escritura, selección y preparación mediante funciones como `actualizarTitulo` y `seleccionarEstado`.

El ViewModel sobrevive a los cambios de configuración, por lo que los datos siguen visibles después de rotar el dispositivo sin depender de `rememberSaveable`. La lectura del acelerómetro se mantiene como estado de la UI porque depende del ciclo de vida de la pantalla.

## Persistencia local con Room

Como avance de la semana 18, las asistencias se guardan con Room 2.8 (sobre SQLite) en el archivo `registro_asistencias.db`:

- `data/Asistencia.kt`: `@Entity` de la tabla `asistencia` con `id` autogenerado, `identificacion`, `descripcion`, `estado` y `fechaRegistro`.
- `data/AsistenciaDao.kt`: `@Dao` con `insertar` (función `suspend`) y `listar`, que devuelve un `Flow` ordenado del registro más reciente al más antiguo.
- `data/AppDatabase.kt`: `RoomDatabase` con una única instancia creada con el contexto de aplicación.

`AsistenciaViewModel` recibe el DAO mediante `AsistenciaViewModel.Factory`, valida el formulario y llama a `insertar` dentro de `viewModelScope.launch`, por lo que la escritura no ocurre en el hilo principal. La pantalla observa `listar()` con `collectAsStateWithLifecycle` y se actualiza sola cuando se guarda un registro.

Para comprobar la persistencia: guarda una asistencia, detén la aplicación (Forzar detención en Ajustes o **Stop** en Android Studio) y vuelve a abrirla sin borrar datos ni desinstalar.

## Visión del proyecto

En próximas versiones, la aplicación podrá incorporar:

- Registro y consulta de alumnos.
- Definición de horarios de clase.
- Marcación de asistencia por horario.
- Reportería básica para revisar asistencia por alumno, fecha u horario.

## Tecnologías

- Kotlin
- Jetpack Compose
- Material 3
- ViewModel (AndroidX Lifecycle)
- Room 2.8 + KSP (SQLite local)
- Gradle
- Android SDK 37

## Requisitos

- Android Studio
- JDK configurado por Android Studio
- Dispositivo o emulador con Android 7.0 (API 24) o superior

## Ejecución

1. Clonar o descargar este repositorio.
2. Abrir la carpeta del proyecto en Android Studio.
3. Esperar a que finalice la sincronización de Gradle.
4. Conectar un teléfono con la depuración USB habilitada o iniciar un emulador.
5. Seleccionar el dispositivo y presionar **Run app**.

## Comprobación

1. Presionar **Guardar asistencia** con el formulario vacío y verificar los mensajes de validación.
2. Escribir una identificación y una descripción.
3. Seleccionar un estado de asistencia mediante toque.
4. Presionar **Guardar asistencia**.
5. Verificar el mensaje `Asistencia guardada: <identificación> - Estado: <estado>` y el nuevo registro en **Asistencias guardadas**.
6. Detener y volver a abrir la aplicación; el registro debe seguir en la lista.

Las pruebas locales pueden ejecutarse en Windows con:

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```

La prueba de interfaz requiere un dispositivo o emulador conectado:

```powershell
.\gradlew.bat connectedDebugAndroidTest
```

Las pruebas de interfaz usan la base real de la aplicación, y al terminar Gradle desinstala la app de prueba, lo que borra las asistencias guardadas. Ejecútalas antes de preparar datos para una demostración.

## Estado del proyecto

Actividad de la semana 18: persistencia local de asistencias con Room.

El avance actual demuestra entrada de texto, acción del teclado, selección táctil, validación, retroalimentación en pantalla, lectura del acelerómetro, registro del ciclo de vida, estado conservado por un ViewModel durante la rotación y registros guardados que sobreviven al cierre de la aplicación. Los catálogos y la reportería real quedan fuera de esta versión.
