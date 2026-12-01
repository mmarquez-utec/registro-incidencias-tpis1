# Registro de asistencias

Aplicación Android desarrollada como proyecto integrador de la materia **Técnicas de Producción Industrial de Software I** (UTEC, ciclo 02-2026). El repositorio conserva el nombre técnico `RegistroIncidencias`; desde la semana 7 el proyecto se orientó al registro de asistencias.

## Propósito

Un docente o encargado de grupo necesita anotar rápidamente si un grupo o alumno estuvo **presente**, **ausente** o **justificado** en un horario, y poder consultar esos registros después. Las anotaciones en papel o en notas sueltas se pierden o no se pueden revisar con orden.

La aplicación permite capturar cada asistencia desde el teléfono, validarla y guardarla en una base de datos local, de modo que los registros siguen disponibles aunque la aplicación se cierre.

## Funcionalidades

- Captura una identificación breve (grupo o alumno) y una descripción del horario.
- Teclado contextual con capitalización por oración y acciones IME **Next** / **Done**.
- Selección táctil del estado de asistencia: **Presente**, **Ausente** o **Justificado**.
- Validación al guardar: si falta un dato, marca en rojo el campo y muestra un mensaje.
- Guardado de cada asistencia en SQLite mediante Room, con fecha y hora de registro.
- Lista de asistencias guardadas, de la más reciente a la más antigua, que persiste al cerrar y reabrir la aplicación.
- Estado del formulario en un `ViewModel`: los datos escritos se conservan al rotar el dispositivo.
- Lectura informativa del acelerómetro (X, Y, Z y detección de movimiento moderado).
- Bitácora del ciclo de vida de `MainActivity` en Logcat con la etiqueta `TPIS1_LIFECYCLE`.

## Arquitectura

```
UI (Compose)              ViewModel                     Datos (Room)
RegistroAsistenciaScreen  AsistenciaViewModel           AsistenciaDao ──► AppDatabase ──► SQLite
  │  eventos ───────────►  guardar(), seleccionarEstado()  insertar()         registro_asistencias.db
  │  ◄─────────── estado   titulo, descripcion, mensaje
  │  ◄─────────── StateFlow<List<Asistencia>> ◄── Flow ◄─ listar()
```

| Capa | Archivo | Responsabilidad |
| --- | --- | --- |
| UI | `MainActivity.kt` | `RegistroAsistenciaScreen` muestra el formulario, la lista y el sensor; envía eventos al ViewModel. |
| ViewModel | `AsistenciaViewModel.kt` | Guarda el estado del formulario, valida, inserta en una corrutina (`viewModelScope`) y expone la lista como `StateFlow`. |
| Entity | `data/Asistencia.kt` | Tabla `asistencia`. |
| DAO | `data/AsistenciaDao.kt` | `insertar` (`suspend`) y `listar` (`Flow`, ordenado por `id DESC`). |
| Database | `data/AppDatabase.kt` | `RoomDatabase` versión 1 con una única instancia creada con el contexto de aplicación. |

### Modelo de datos

Tabla `asistencia`:

| Columna | Tipo | Descripción |
| --- | --- | --- |
| `id` | INTEGER, PK autoincremental | Identificador del registro. |
| `identificacion` | TEXT | Grupo o alumno, por ejemplo `Grupo B - Base de datos`. |
| `descripcion` | TEXT | Detalle del horario o aula. |
| `estado` | TEXT | `Presente`, `Ausente` o `Justificado`. |
| `fechaRegistro` | INTEGER | Fecha y hora del guardado en milisegundos. |

## Tecnologías

- Kotlin, Jetpack Compose y Material 3
- AndroidX Lifecycle 2.9 (ViewModel y `collectAsStateWithLifecycle`)
- Room 2.8 con KSP (SQLite local)
- Gradle con Android Gradle Plugin 9, compileSdk/targetSdk 37, minSdk 24

## Requisitos

- Android Studio reciente con el JDK que incluye.
- Teléfono o emulador con Android 7.0 (API 24) o superior.

## Ejecución

1. Clonar este repositorio.
2. Abrir la carpeta del proyecto en Android Studio y esperar la sincronización de Gradle.
3. Conectar un teléfono con depuración USB o iniciar un emulador.
4. Seleccionar el dispositivo y presionar **Run app**.

También puede instalarse desde la terminal:

```powershell
.\gradlew.bat installDebug
```

## Uso y comprobación

1. Presionar **Guardar asistencia** con el formulario vacío: aparecen los mensajes de validación.
2. Escribir una identificación y una descripción, y tocar un estado.
3. Presionar **Guardar asistencia**: aparece `Asistencia guardada: <identificación> - Estado: <estado>` y el registro en **Asistencias guardadas**.
4. Rotar el dispositivo con datos escritos: el formulario conserva los valores.
5. Detener la aplicación (Forzar detención en Ajustes o **Stop** en Android Studio) y volver a abrirla sin desinstalar: los registros siguen en la lista.

## Pruebas

Pruebas unitarias (lógica de movimiento y `AsistenciaViewModel` con un DAO en memoria) y compilación:

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```

Pruebas de interfaz (validación, retroalimentación, guardado y lista) con un dispositivo conectado:

```powershell
.\gradlew.bat connectedDebugAndroidTest
```

> Las pruebas de interfaz usan la base real de la aplicación y, al terminar, Gradle desinstala la app, lo que borra las asistencias guardadas. Ejecútalas antes de preparar datos para una demostración.

## Limitaciones y mejoras posibles

- No hay catálogos de alumnos, materias ni horarios: la identificación es texto libre.
- No se pueden editar ni eliminar registros desde la aplicación.
- Los datos solo existen en el dispositivo; no hay respaldo ni sincronización.
- El acelerómetro es informativo y no participa en la marcación.

Como siguiente paso se propone agregar catálogos de grupos y horarios, edición y eliminación por `id`, filtros por fecha y una base en memoria para las pruebas de interfaz.

## Historial del ciclo

| Semana | Avance |
| --- | --- |
| 6–7 | Formulario con estado en Compose y orientación a registro de asistencias. |
| 10 | Teclado contextual e interacción táctil. |
| 11 | Lectura del acelerómetro. |
| 14 | Bitácora del ciclo de vida de `MainActivity`. |
| 16 | Estado del formulario en `AsistenciaViewModel`. |
| 18 | Persistencia local con Room y validación visible al guardar. |
| Final | Documentación y entrega integradora. |
