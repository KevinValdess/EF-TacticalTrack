# Entrega de la evaluación final

En el ZIP de AVA, instala `ENTREGA/app-release.apk`. Corresponde a la compilación `2b9455b` con cuatro perfiles. [Resultados del backend y de Android](https://github.com/KevinValdess/EF-TacticalTrack/actions/runs/47737571217).

| Archivo | Ubicación dentro del proyecto |
|---|---|
| APK firmado | `ENTREGA/app-release.apk` |
| Llave de evaluación | `APP/signing/tacticaltrack-ef.jks` |
| Plantilla de Gradle | `APP/keystore.properties.example` |

La llave se entrega en el ZIP privado de AVA. Para volver a firmar, copia la plantilla como `APP/keystore.properties`, usa el alias `tacticaltrack-ef` y completa las contraseñas de forma local. La instalación sobre una versión firmada con la llave de EA-3 requiere respaldar los datos locales y desinstalar esa versión primero.

- SHA-256 del APK: `a2b1d2d0acd66ca18076787dcf61452617c0b2534445f7502b5d0a6923c1f985`.
- SHA-256 del certificado: `74f4ebcf5bf3139be075d85334ddf2be4a56c07b6ab3121d2d6d5e8bbbc7bd74`.

Desde la raíz, verifica con `apksigner verify --verbose --print-certs ENTREGA/app-release.apk`. Para crear otro ZIP de entrega a partir de una copia Git con el APK y la llave disponibles, ejecuta `python scripts/preparar_entrega.py --apk ENTREGA/app-release.apk`.
