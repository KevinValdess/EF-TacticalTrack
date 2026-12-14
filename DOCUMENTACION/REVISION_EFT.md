# Revisión del encargo DSY1105

La compilación de la revisión `4863ac5` completó la verificación del backend y de Android. [Ejecución y artefactos](https://github.com/KevinValdess/EF-TacticalTrack/actions/runs/49200614564).

| Requisito | Evidencia |
|---|---|
| Cuatro perfiles | Operario registra visitas. Supervisor revisa y decide. Administrador crea cuentas, asigna roles y gestiona su activación. Auditor consulta visitas y evidencias. Spring Security valida los permisos de la API y Android adapta las pantallas a la sesión. |
| Gestión de cuentas | Registro público como operario, edición del nombre, generación de código de recuperación y cambio de contraseña con invalidación de sesiones. |
| Backend y persistencia | 30 pruebas pasaron, incluida la migración de una tabla H2 con las dos opciones antiguas de rol. |
| Android | 75 pruebas ejecutadas sin fallos. JaCoCo midió 95,22 % de cobertura de líneas en la lógica incluida por el proyecto. |
| Publicación | La ejecución ofrece un JAR para Debian y un APK release que se firmó con la llave de evaluación final. |

El equipo registra la planificación en [TacticalTrack — Gestión Scrum](https://trello.com/b/6aced1a69c25b12c6eb00682/tacticaltrack-gestion-scrum). Queda por confirmar la prueba en el teléfono contra el servidor actualizado. [Guía de actualización](ACTUALIZAR_DEBIAN.md).
