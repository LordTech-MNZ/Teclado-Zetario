# Validación

## Automatizada

- Ejecutar `bash tests/run-codec-tests.sh` (Java 17+).
- El workflow valida los tests, ejecuta assembleDebug y lintDebug, comprueba la firma con apksigner y genera SHA-256.

## Comprobación manual en Tecno Spark 10C / Android 12

- Instalar el APK firmado y abrir la pantalla principal.
- Confirmar que se puede habilitar y seleccionar el IME.
- Comprobar los 29 signos, incluyendo CH, LL, Ñ y Q.
- Probar ZET y LAT, mayúscula/nombre, espacio, eliminar selección o carácter, Enter y 123.
- Probar que una contraseña fuerza LAT (privacidad; no se registra el texto).
- Cambiar el estilo de fuente y reabrir el teclado.
- Verificar en el cuaderno que el signo A se reconoce como el del manuscrito; comparar el resto con el alfabeto original.
- Escribir "Zetaria ru, kiri loriz." en LAT y verificar la vista previa con glifos y la romanización.
- Copiar ZET y LAT por separado; comprobar el resultado en el cuaderno.
- Guardar el PNG y abrirlo desde Archivos/Galería.
- Cerrar y volver a abrir el IME; comprobar que recuerda estilo y modo.
- Probar otra app: los glifos solo se ven si su fuente los admite. LAT debe conservar el texto sin cuadros.
- Verificar que el APK no requiere red ni permisos de almacenamiento general.

Estas son pruebas pendientes de un dispositivo real; no se ha realizado una instalación en el Tecno.
