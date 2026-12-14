# TacticalTrack

DSY1105 · Desarrollo de Aplicaciones Móviles · Evaluación Final Transversal.

Aplicación Android para registrar y verificar visitas en terreno. Permite asociar cada visita a un punto de venta y un equipo, adjuntar una fotografía y ubicación GPS, y revisar su aprobación o rechazo. Una API propia en Spring Boot guarda los registros y gestiona los avisos al supervisor mediante Firebase Cloud Messaging. El clima del lugar se consulta en Open-Meteo.

## Integrantes

| Integrante | Cuenta GitHub |
|---|---|
| Kevin Valdés | [KevinValdess](https://github.com/KevinValdess) |
| Jonathan Aliaga | [JonaSlack](https://github.com/JonaSlack) |
| Victor Salas | [victor-salas89](https://github.com/victor-salas89) |

## Estructura

| Carpeta | Contenido |
|---|---|
| [APP](APP/) | Aplicación Kotlin con Jetpack Compose, ViewModels, Retrofit, Room y pruebas unitarias. |
| [API](API/) | Servicio Java con Spring Boot, JPA, H2, Firebase Admin y pruebas. |

El README general está en la raíz de la rama `main`. La configuración del equipo, los datos de H2, las contraseñas y las credenciales de servicios se mantienen fuera de Git.

## Estado del código

La app incluye el acceso mediante `POST /api/auth/login`, la recuperación del usuario con `GET /api/auth/me` y el cierre de sesión con `POST /api/auth/logout`. Obtiene el nombre y el rol desde el servidor; el token se guarda cifrado mediante Android Keystore.

La evaluación final incorpora cuatro perfiles. El administrador gestiona cuentas y permisos, el auditor lee las visitas y sus evidencias, el operario registra visitas y el supervisor revisa su estado. La app permite registrar operarios, editar el nombre de perfil y recuperar la contraseña con un código personal de un solo uso.

Para preparar las cuentas iniciales, descargar el JAR y actualizar la instalación existente, consulta [la guía de Debian y Android](DOCUMENTACION/ACTUALIZAR_DEBIAN.md). La entrega anterior y el historial del equipo se conservan en [EA-3](https://github.com/KevinValdess/EA-3-TacticalTrack/commits/main/).

## Contrato de autenticación

| Acción | Método y ruta | Resultado esperado |
|---|---|---|
| Ingresar con correo y contraseña | `POST /api/auth/login` | Token Bearer y usuario con su rol |
| Restaurar la sesión | `GET /api/auth/me` | Usuario correspondiente al token |
| Cerrar sesión | `POST /api/auth/logout` | HTTP 204. Una consulta posterior a `me` con ese token recibe 401 |

[Contrato Retrofit de Android](APP/app/src/main/java/cl/duoc/tacticaltrack/data/remote/AuthApi.kt) · [Controlador Spring Boot](API/src/main/java/cl/duoc/tacticaltrack/backend/auth/AuthController.java) · [Pruebas HTTP de sesión y permisos](API/src/test/java/cl/duoc/tacticaltrack/backend/auth/AuthSecurityTest.java).

## Colaboración del equipo

La historia del proyecto comienza en EA-2. Estos commits permiten revisar el cambio técnico y su autor en GitHub.

| Integrante | Aporte durante EA-2 |
|---|---|
| Jonathan Aliaga | [Estado y validación del login](https://github.com/JonaSlack/EA-2-TacticalTrack/commit/53e22158976bb7d36dced015256529a413117f2c) |
| Víctor Salas | [Validaciones y manejo de errores en visitas](https://github.com/JonaSlack/EA-2-TacticalTrack/commit/25ea74fd0d7edad43c5bd2d8ee5b529fe54c6f84) |
| Kevin Valdés | [Evidencia fotográfica y GPS](https://github.com/JonaSlack/EA-2-TacticalTrack/commit/c6e38422661978844461a61bb29b5f9672e8d146) |

[Historial de EA-3](https://github.com/KevinValdess/EA-3-TacticalTrack/commits/main/) · [Historial de la evaluación final](https://github.com/KevinValdess/EF-TacticalTrack/commits/main/).

El equipo organiza las tareas de login, formularios, evidencia nativa y pruebas en [TacticalTrack — Gestión Scrum](https://trello.com/b/6aced1a69c25b12c6eb00682/tacticaltrack-gestion-scrum). El tablero es visible para los miembros del espacio de trabajo.

## Evidencias y entrega

[Presentación técnica de 10 minutos](DOCUMENTACION/TacticalTrack_Defensa_10min.pptx) · [Informe técnico](DOCUMENTACION/TacticalTrack_Informe_Tecnico.docx) · [Guía de estudio](DOCUMENTACION/TacticalTrack_Guia_de_Estudio.docx)

Pasaron 30 pruebas del backend y 75 de Android. La cobertura de líneas de la lógica incluida en JaCoCo fue de 95,22 %. [Ejecución con los informes](https://github.com/KevinValdess/EF-TacticalTrack/actions/runs/49200614564). La prueba en un teléfono contra la instancia actualizada de Debian queda pendiente de confirmación.

## Requisitos

- JDK 17.
- Maven para la API.
- Android Studio, SDK 35 y Build Tools 35.0.0 para la app.
- Un teléfono o emulador con Google Play services para las notificaciones.
- Conexión a Tailscale para acceder al servidor privado del equipo.

## Obtener el proyecto

```bash
git clone https://github.com/KevinValdess/EF-TacticalTrack.git
cd EF-TacticalTrack
```

## API y base de datos

Desde `API/`:

```bash
mvn test
mvn spring-boot:run
```

La API escucha por defecto en `http://localhost:8080`. Para comprobarla:

```bash
curl http://localhost:8080/api/points
```

H2 se ejecuta dentro del proceso de la API: no hay que iniciar otro servicio de base de datos. Por defecto conserva sus datos en `API/data/tacticaltrack.mv.db` cuando se arranca desde esa carpeta. Mantener ese archivo y la misma ruta de conexión para conservar los registros.

| Variable | Valor predeterminado | Uso |
|---|---|---|
| `PORT` | `8080` | Puerto de la API. |
| `DB_URL` | `jdbc:h2:file:./data/tacticaltrack` | Ruta de la base persistente. |
| `DB_USER` | `sa` | Usuario de H2. |
| `DB_PASSWORD` | Vacía | Contraseña de H2. |
| `PUSH_ENABLED` | `false` | Activa el envío de notificaciones. |
| `FIREBASE_PROJECT_ID` | Vacío | ID del proyecto de Firebase. |
| `GOOGLE_APPLICATION_CREDENTIALS` | Sin definir | Ruta del JSON privado de la cuenta de servicio. |
| `PUSH_POLL_MS` | `15000` | Intervalo de revisión de avisos, en milisegundos. |

La instancia desplegada del equipo utiliza el puerto local `18080` y la base `jdbc:h2:file:/var/lib/tacticaltrack/tacticaltrack`, definidos en su configuración del servidor.

### API externa de clima

La app usa Retrofit para consultar `GET https://api.open-meteo.com/v1/forecast`, con los parámetros `latitude`, `longitude`, `current=temperature_2m,weather_code` y `timezone=auto`. El resultado aparece en el detalle de la visita como temperatura, código meteorológico y hora del dato. Es clima actual de referencia, no una reconstrucción del clima histórico de la visita.

### Recursos incluidos en esta copia de la API

| Recurso | Ruta |
|---|---|
| Puntos de venta | `/api/points` |
| Equipos | `/api/assets` |
| Visitas | `/api/visits` |
| Dispositivos del supervisor | `/api/devices/{installationId}` |
| Estado del aviso | `/api/notifications/{visitId}` |

Los controladores de `API/src/main/java/cl/duoc/tacticaltrack/backend/` definen los métodos y cuerpos de las solicitudes. Los archivos de `API/src/test/` incluyen ejemplos de las operaciones.

## App Android

Abrir `APP/` como proyecto en Android Studio y seleccionar JDK 17 para Gradle.

La URL del backend se define al compilar y debe terminar en `/`. El valor predeterminado `http://10.0.2.2:8080/` apunta al computador desde el emulador; para el login requiere una API que incluya el módulo de autenticación.

Para usar el servidor del equipo desde PowerShell, dentro de `APP/`:

```powershell
.\gradlew.bat assembleDebug "-PbackendUrl=https://server.tailc8b8f3.ts.net:8443/"
```

En Linux o macOS:

```bash
chmod +x gradlew
./gradlew assembleDebug -PbackendUrl=https://server.tailc8b8f3.ts.net:8443/
```

El APK de depuración se genera en `APP/app/build/outputs/apk/debug/app-debug.apk`.

El teléfono debe estar conectado a la red Tailscale correspondiente. Si el nombre del servidor no resuelve, revisar que el cliente esté utilizando el DNS de Tailscale.

### Usuarios y visitas

Los usuarios se gestionan en la API del servidor. El rol determina las opciones que muestra la app, y el nombre recibido se utiliza en el saludo y en los nuevos registros. Cambiar un nombre no modifica el autor guardado en visitas anteriores.

La app permite registrar visitas con fotografía, ubicación y estado del equipo; editar y eliminar registros; y revisar su aprobación o rechazo. Room conserva la última copia de las visitas en el teléfono. Para iniciar o recuperar una sesión se necesita conexión con la API.

## Firebase y notificaciones

### Android

1. Registrar en Firebase una app con el identificador `cl.duoc.tacticaltrack`.
2. Descargar `google-services.json` y guardarlo en `APP/app/google-services.json`.
3. Usar el mismo proyecto de Firebase que el servidor y recompilar.

Se conserva el archivo de configuración Android que ya estaba publicado en el proyecto de origen. Ese archivo configura el cliente; no sustituye la credencial privada de Firebase Admin.

### Servidor

Guardar el JSON de la cuenta de servicio fuera del repositorio y configurar su ruta. Ejemplo en Linux:

```bash
export GOOGLE_APPLICATION_CREDENTIALS="/ruta/privada/firebase-admin.json"
export FIREBASE_PROJECT_ID="id-del-proyecto"
export PUSH_ENABLED=true
cd API
mvn spring-boot:run
```

En el servidor del equipo, estas variables se administran en `/etc/tacticaltrack/api.env` y la credencial se guarda en `/etc/tacticaltrack/firebase-admin.json`.

Para comprobar el envío, iniciar sesión como supervisor, activar los avisos en Inicio y aceptar el permiso de Android. Registrar una visita desde otro dispositivo y comprobar que llega la notificación. El identificador del supervisor se obtiene de la sesión.

La API guarda el aviso junto con la visita y procesa el envío por separado. Si falla la conexión con Firebase, reintenta el envío. El historial de la app permite revisar las visitas aunque un aviso no llegue.

## APK firmado

[Descargar el APK firmado 1.3.1](ENTREGA/app-release.apk). El mismo archivo está en el ZIP preparado para AVA. El [certificado público de firma](APP/signing/tacticaltrack-ef.pem) permite comprobar el firmante. El ZIP de AVA contiene la llave en `APP/signing/tacticaltrack-ef.jks`, junto a la [plantilla de Gradle](APP/keystore.properties.example). [Rutas, alias y huellas de verificación](DOCUMENTACION/ENTREGA.md).

## Pruebas

API, desde `API/`:

```bash
mvn test
```

Android, desde `APP/`, en PowerShell:

```powershell
.\gradlew.bat testDebugUnitTest logicCoverageReport verifyLogicCoverage lintVitalRelease
```

En Linux o macOS, usar `./gradlew`. El informe de cobertura queda en `APP/app/build/reports/jacoco/logicCoverageReport/html/index.html`.

Consultar [las pruebas y su alcance](DOCUMENTACION/PRUEBAS.md) y descargar los informes generados por GitHub Actions. Las pruebas de autenticación Android comprueban el contrato HTTP con respuestas simuladas. Para validar la integración completa, probar contra la API desplegada el login, la recuperación de sesión, el cierre de sesión, las visitas y las notificaciones.

## Archivos locales

Conservar fuera de Git el JSON privado de Firebase Admin, `keystore.properties`, las llaves de firma, `local.properties`, los archivos de entorno y las bases de datos. Los directorios de compilación y las cachés también están excluidos.
