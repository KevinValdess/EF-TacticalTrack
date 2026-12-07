# Revisión del encargo DSY1105

La compilación de la revisión `2b9455b` completó la verificación del backend y de Android. [Ejecución y artefactos](https://github.com/KevinValdess/EF-TacticalTrack/actions/runs/47737571217).

| Requisito | Evidencia |
|---|---|
| Cuatro perfiles | Operario registra visitas. Supervisor revisa y decide. Administrador crea cuentas, asigna roles y gestiona su activación. Auditor consulta visitas y evidencias. Spring Security valida los permisos de la API y Android adapta las pantallas a la sesión. |
| Gestión de cuentas | Registro público como operario, edición del nombre, generación de código de recuperación y cambio de contraseña con invalidación de sesiones. |
| Backend y persistencia | 30 pruebas pasaron, incluida la migración de una tabla H2 con las dos opciones antiguas de rol. |
| Android | 75 pruebas ejecutadas sin fallos. JaCoCo midió 95,22 % de cobertura de líneas en la lógica incluida por el proyecto. |
| Publicación | La ejecución ofrece un JAR para Debian y un APK release para firmar con la llave del equipo. |

Para cerrar la entrega quedan la firma del APK final, la prueba en el teléfono contra el servidor actualizado y la evidencia real del trabajo en Trello. [Guía de actualización](ACTUALIZAR_DEBIAN.md).
