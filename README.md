# Agencia de Oportunidades

App móvil para una agencia que gestiona oportunidades comerciales y activaciones corporativas (ferias, jornadas de beneficios, eventos en empresas). El ejecutivo registra la oportunidad, el supervisor la revisa y la confirma, y el equipo de activaciones coordina el evento y registra el resultado.

Asignatura: DSY1105 Desarrollo de Aplicaciones Móviles, Duoc UC.

## Integrantes

- José Ignacio Zúñiga
- Marco Leufuman

## Repositorios y planificación

- App Android: https://github.com/JoseIgnacio10/Agencia_oportunidades_APP_DATOS_MOVILES
- Microservicio de eventos: https://github.com/MarcoLeufuman/eventos-service
- Trello: https://trello.com/b/lLzRvwK7

## Funcionalidades

**Cuentas de usuario** (Room, tabla `usuarios`)
- Inicio de sesión con validación de correo y clave.
- Registro de usuarios: nombre, correo, clave con confirmación y perfil. Si el correo ya existe, la app avisa en vez de cerrarse.
- Recuperación de contraseña: se confirma el correo y el nombre de la cuenta y se define una clave nueva.
- Mi perfil: cambiar el nombre y la clave del usuario que inició sesión.

**Perfiles** (4 roles con permisos distintos)
- Ejecutivo comercial: crea, edita y elimina oportunidades, registra el contacto y las gestiones.
- Supervisor comercial: revisa las oportunidades, cambia el estado (Pendiente, En gestión, Confirmada, Descartada), registra gestiones y administra el catálogo de eventos.
- Gestión de activaciones: ve solo las oportunidades confirmadas, programa la activación, define sus restricciones, la marca como realizada y registra el resultado.
- Administrador: tiene los permisos del ejecutivo y del supervisor juntos.

Los permisos están en `model/Rol.kt`: una `sealed class` donde cada perfil hereda de `Rol` y sobrescribe lo que puede hacer, y las pantallas le preguntan al rol (por ejemplo `rol.puedeCrearOportunidades()`) en vez de comparar el perfil a mano.

**Oportunidades** (Room)
- Formulario con validaciones, fecha con formato automático, organización desde una lista y datos del contacto.
- Foto de evidencia con la cámara (CameraX) o elegida desde la galería con el selector de fotos de Android, que no pide permisos extra.
- Carga de datos desde un código QR (ML Kit).
- Lista con búsqueda y pantalla de detalle con contacto, seguimiento de gestiones, activación y resultado.

**Activaciones** (Room)
- Restricciones del evento según el tipo de público. Para público infantil son obligatorias todas (sin alcohol, música apta para todo público, sin tabaco ni vapeo y supervisión de un adulto); para público familiar, las tres primeras. Las obligatorias quedan marcadas y no se pueden quitar.
- Resultado de la activación con asistentes reales, leads y comentario.
- Evaluación del evento (Exitoso, Regular o Con problemas) con el detalle de cómo salió.

**Catálogo de eventos** (microservicio propio)
- Listar, crear, editar y eliminar eventos desde la app. Los datos se guardan en MongoDB Atlas a través del microservicio en Spring Boot.

**Feriados de Chile** (API externa)
- Muestra los feriados del año actual desde la API pública Nager.Date.

## Base de datos local (Room)

Tablas: `usuarios`, `oportunidades`, `organizaciones`, `contactos`, `gestiones`, `activaciones`, `resultados`. La base está en la versión 7 y tiene migraciones de la 1 a la 7, así que al actualizar la app no se pierden los datos. La 6 agrega el usuario administrador y la 7 agrega el tipo de público y las restricciones a `activaciones`, y la evaluación y el detalle a `resultados`.

## Endpoints utilizados

**Microservicio propio** `eventos-service` (Spring Boot + MongoDB Atlas). Desde el emulador se llama con `http://10.0.2.2:8080`.

| Método | Endpoint | Uso en la app |
|---|---|---|
| GET | `/api/eventos` | Lista del catálogo |
| GET | `/api/eventos/{id}` | Buscar un evento |
| POST | `/api/eventos` | Crear evento |
| PUT | `/api/eventos/{id}` | Editar evento |
| DELETE | `/api/eventos/{id}` | Eliminar evento |

**API externa** Nager.Date (sin API key)

| Método | Endpoint | Uso en la app |
|---|---|---|
| GET | `https://date.nager.at/api/v3/PublicHolidays/{anio}/CL` | Pantalla de feriados |

Las dos se consumen con Retrofit (`remote/RetrofitInstance.kt`), cada una con su propia interfaz: `ApiService` para el microservicio y `FeriadoService` para la API externa.

## Estructura del proyecto

```
app/src/main/java/com/example/agenciasoportunidades/
├── MainActivity.kt
├── model/                 UiState, errores, modelos de la API y Rol
│   └── data/local/        Room: AppDatabase, entidades y DAO
├── remote/                Retrofit: ApiService, FeriadoService, RetrofitInstance
├── repository/            EventoRepository, FeriadoRepository
├── viewmodel/             Login, Usuario, Oportunidad, Evento y Feriado
├── navigation/            AppNavigation
└── ui/
    ├── screens/           Pantallas en Compose
    └── theme/
```

Arquitectura MVVM: la pantalla observa el `StateFlow` del ViewModel, el ViewModel llama al repositorio (Retrofit) o al DAO (Room).

## Pasos para ejecutar

1. Levantar el microservicio (ver el README de `eventos-service`). Tiene que quedar corriendo en el puerto 8080.
2. Clonar este repositorio y abrirlo en Android Studio.
3. Sincronizar Gradle y ejecutar la app en un emulador (el emulador y el microservicio deben estar en el mismo PC).
4. Ingresar con alguno de los usuarios de prueba:

| Perfil | Correo | Clave |
|---|---|---|
| Ejecutivo comercial | ejecutivo@agenciaficticia.cl | Agencia2026 |
| Supervisor comercial | supervisor@agenciaficticia.cl | Agencia2026 |
| Gestión de activaciones | activaciones@agenciaficticia.cl | Agencia2026 |
| Administrador | admin@agenciaficticia.cl | Agencia2026 |

También se puede crear una cuenta nueva desde "Crear cuenta" en la pantalla de inicio.

Para probar el flujo completo: crear una oportunidad con el ejecutivo, confirmarla con el supervisor y después entrar con activaciones para programar la activación, definir las restricciones, registrar el resultado y evaluar el evento.

## Pruebas unitarias

Hechas con Kotest, MockK y JUnit, siguiendo el ejemplo de la guía `apirest0111-tests`. Se simula el repositorio con MockK para no depender de internet ni del microservicio.

| Archivo | Carpeta | Qué prueba |
|---|---|---|
| `EventoViewModelTest` | `src/test` | Carga de eventos desde el repositorio y validación del formulario vacío |
| `FeriadoViewModelTest` | `src/test` | Carga de feriados y mensaje de error cuando falla la API |
| `EventosScreenTest` | `src/androidTest` | La pantalla muestra el título, los eventos y el botón del supervisor |
| `FeriadosScreenTest` | `src/androidTest` | La pantalla muestra el feriado y su fecha |

Comandos:

```
gradlew testDebugUnitTest
gradlew connectedDebugAndroidTest
```

El segundo necesita el emulador abierto. Las pruebas de interfaz usan Espresso 3.7.0 para que funcionen en el emulador que trae Android Studio por defecto (Android 17); con la versión anterior fallaban ahí.

## APK firmado y llave

- APK: `app/release/app-release.apk`
- Llave: `app/agencia-release.jks` (alias `agencia`)
- Configuración: bloque `signingConfigs` en `app/build.gradle.kts`

Para generarlo de nuevo:

```
gradlew assembleRelease
```

El APK queda en `app/build/outputs/apk/release/`.

Verificación de la firma:

![APK firmado y llave](capturas/apk-firmado.png)
