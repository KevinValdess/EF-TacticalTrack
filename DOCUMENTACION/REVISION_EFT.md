# Revisión del encargo DSY1105

| Requisito | Evidencia actual | Validación pendiente |
|---|---|---|
| Cuatro roles con privilegios diferenciados | UserRole del servidor y AuthUser de Android admiten OPERARIO y SUPERVISOR. | Definir los otros dos roles y verificar sus acciones permitidas y denegadas en la API y en Android. |
| Inicio de sesión | AuthController ofrece login, consulta de sesión y logout. Android usa el nombre y el rol recibidos. | Recorrer ambos perfiles desde un teléfono con acceso al servidor. |
| Registro, recuperación y modificación de perfil | UserController crea cuentas y actualiza nombre y estado. Las rutas de Android incluyen login, visitas, evidencia, historial y supervisión. | Incorporar los tres recorridos de usuario y probar la recuperación de acceso. |
| Visitas, almacenamiento y recursos nativos | Android conserva visitas en Room. H2 mantiene datos del servicio. Hay integración de cámara, ubicación, Open-Meteo y FCM. | Probar permisos, captura, registro, clima y recepción del aviso con dispositivos de evaluación. |
| Pruebas | La ejecución de GitHub del 7 de diciembre UTC registró 27 pruebas del backend sin fallos. Los XML históricos de Android contienen 73 pruebas. | Consultar el resultado del trabajo Android para la revisión exacta publicada. |
| Firma y APK | El APK de EA-3 tiene firma v2 válida. Su certificado coincide con la llave del equipo. | Generar y verificar un nuevo APK después de implementar los flujos pendientes. |
| Autoría y planificación | El README enlaza los commits originales del equipo. | Incorporar el tablero real de Trello y sus tareas compartidas. |

[Pruebas de la integración](https://github.com/KevinValdess/EF-TacticalTrack/actions/runs/47735752077)
