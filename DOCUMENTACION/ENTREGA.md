# Entrega de la evaluación final

Instala el [APK firmado](../ENTREGA/app-release.apk) desde el repositorio o abre `ENTREGA/app-release.apk` en el ZIP de AVA. La versión 1.3.1 corresponde a la compilación `4863ac5` con cuatro perfiles. [Resultados del backend y de Android](https://github.com/KevinValdess/EF-TacticalTrack/actions/runs/49200614564).

| Archivo | Ubicación dentro del proyecto |
|---|---|
| APK firmado | `ENTREGA/app-release.apk` |
| Llave de evaluación | `APP/signing/tacticaltrack-ef.jks` |
| Plantilla de Gradle | `APP/keystore.properties.example` |

El ZIP de AVA incluye la llave de evaluación protegida. GitHub contiene el [certificado público del firmante](../APP/signing/tacticaltrack-ef.pem). Para volver a firmar, copia la plantilla como `APP/keystore.properties`, usa el alias `tacticaltrack-ef` y completa las contraseñas de forma local. La instalación sobre una versión firmada con la llave de EA-3 requiere respaldar los datos locales y desinstalar esa versión primero.

- SHA-256 del APK: `a61ebd317c209fb663fa482cd681337a67d5cfc33286559bdce6fc6537da81c5`.
- SHA-256 del certificado: `74f4ebcf5bf3139be075d85334ddf2be4a56c07b6ab3121d2d6d5e8bbbc7bd74`.

Desde la raíz, verifica con `apksigner verify --verbose --print-certs ENTREGA/app-release.apk`. Para crear otro ZIP de entrega a partir de una copia Git con el APK y la llave disponibles, ejecuta `python scripts/preparar_entrega.py --apk ENTREGA/app-release.apk`.
