# Actualizar TacticalTrack en Debian

La versión final añade ADMINISTRADOR y AUDITOR. El supervisor existente conserva su rol. El administrador crea cuentas, asigna roles y activa o desactiva usuarios. El auditor consulta visitas, fotos, coordenadas y decisiones. La API verifica los permisos en cada solicitud. Tanto el supervisor como el operario conservan las operaciones previas sobre visitas; solo el supervisor aprueba o rechaza.

## Antes de actualizar

1. Abre la ejecución correcta en GitHub Actions. Descarga y descomprime el artefacto **TacticalTrack-API-Debian**. Contiene el JAR ejecutable verificado con Java 17. En el servidor puedes construir el mismo JAR desde `API/` con `mvn clean verify`.
2. Identifica tu unidad con `systemctl list-units --type=service --all | grep -i tactical`. Consulta `systemctl show NOMBRE.service -p User -p WorkingDirectory -p ExecStart -p EnvironmentFiles`. Usa la ruta del JAR que aparece en ExecStart y conserva el puerto, DB_URL y configuración Firebase existentes.
3. Detén esa unidad y respalda el JAR anterior y el directorio completo de H2 con los permisos originales. Si DB_URL es relativa, resuélvela desde WorkingDirectory. Copia el nuevo JAR al directorio del servicio con el nombre y los permisos del anterior. La app usa `ddl-auto=update`. La actualización añade un campo opcional de recuperación y amplía los valores admitidos en la columna de roles.

## Primer arranque

Añade estas variables al archivo de entorno privado que ya utiliza tu unidad. Conserva las demás variables. Usa valores propios en lugar de los ejemplos entre ángulos.

```ini
USERS_BOOTSTRAP_ENABLED=true
USERS_BOOTSTRAP_PASSWORD=<clave de evaluación de 6 o más caracteres, máximo 72 bytes>
USERS_BOOTSTRAP_ADMIN_PASSWORD=<clave administrativa distinta, mínimo 12 caracteres y máximo 72 bytes>
```

Inicia la unidad y revisa `systemctl status NOMBRE.service` y `journalctl -u NOMBRE.service -n 60`. El arranque crea las cuentas ausentes. Conserva las contraseñas de usuarios existentes. El administrador inicial es `admin@duoc.cl`; el auditor inicial es `auditor@duoc.cl`. La cuenta previa `ad@duoc.cl` sigue siendo supervisora. Tras comprobar el acceso, cambia `USERS_BOOTSTRAP_ENABLED=false`, retira las dos claves de arranque del archivo de entorno y reinicia el servicio.

## Prueba en el teléfono

Instala la nueva versión de Android con acceso a la misma red Tailscale. El APK firmado de EA-3 solo reconoce dos roles. Para compilar y firmar en Windows, abre una copia actualizada de APP con la llave del equipo en la ruta establecida en keystore.properties. Ejecuta:

```powershell
.\gradlew.bat assembleRelease "-PbackendUrl=https://server.tailc8b8f3.ts.net:8443/"
```

| Cuenta | Comprobación |
|---|---|
| Administrador | Crear un auditor, cambiar su rol y desactivar la cuenta. Probar que luego no puede iniciar sesión. |
| Auditor | Abrir una visita y comprobar la foto, el GPS y su estado. |
| Operario | Registrar una visita con evidencia. Comprobar que llega al supervisor. |
| Supervisor | Aprobar o rechazar la visita y verificar el cambio desde auditoría. |
| Cuenta nueva | Registrarse como operario, guardar el código de recuperación, editar el nombre desde Mi perfil y cambiar la contraseña usando el código. |

Las cuentas antiguas obtienen un código desde **Mi perfil → Generar nuevo código de recuperación**. El código es de un solo uso. Tras recuperar el acceso se cierran las sesiones y la persona puede generar otro código. En caso de problemas de migración, detener el servicio antes de recuperar juntos el JAR y la base respaldados. La restauración de la base descarta las escrituras posteriores al respaldo.

