# Teclado Zetario 2.1
**Teclado Android independiente para el idioma Zetario 2.0.** Los 29 caracteres y sus fuentes corresponden al alfabeto digitalizado del prototipo original. No requiere root, Shizuku, ADB ni conexión para escribir.

## Compilar GRATIS mediante GitHub Actions

El proyecto no incluye un APK precompilado. GitHub Actions lo genera y lo firma en modo de prueba (debug). No necesitas instalar Android Studio para este procedimiento.

1. Descomprime el ZIP. En la raíz extraída deben estar `.github`, `app`, `tests`, `docs`, `settings.gradle`, `build.gradle`, `gradle.properties` y este README.
2. En https://github.com/new crea un repositorio nuevo, por ejemplo **Teclado-Zetario**. Si quieres utilizar Git, resulta más sencillo comenzar vacío, sin README automático.
3. Sube **todo el contenido de la carpeta**, no el ZIP, ni una carpeta contenedora. Asegúrate de que el archivo `.github/workflows/build-apk.yml` quede directamente en la raíz del repositorio (dentro de las carpetas indicadas). En un explorador móvil, puede ser necesario activar «Mostrar archivos ocultos».
4. Confirma el commit. El workflow **Compilar Teclado Zetario** se ejecuta automáticamente al subir el código.
5. En el repositorio abre **Actions → Compilar Teclado Zetario**. Si quieres lanzar otra compilación, pulsa **Run workflow** y elige la rama. Si GitHub pide habilitar Actions, hazlo en Settings → Actions.
6. Espera a que el trabajo termine con éxito. Abre esa ejecución y baja a **Artifacts**. Descarga **Teclado-Zetario-APK**, que contiene `Teclado_Zetario_2.1.0.apk` y `SHA256SUMS.txt`. Si GitHub entrega el artefacto dentro de otro ZIP, extráelo.
7. En el teléfono, abre el APK desde Archivos. Autoriza temporalmente la instalación desde ese origen si Android lo pide; luego puedes desactivar ese permiso. No desactives las demás protecciones.

GitHub Actions puede tener límites de minutos/almacenamiento según el plan y la visibilidad del repositorio. Consulta la cuenta antes de ejecutar repetidamente. El proyecto no paga ninguna API ni servidor de traducción.

### Subir desde Git (opcional)

Si tienes Git en tu PC, ejecuta estos comandos desde la raíz del proyecto extraído. Sustituye TU_USUARIO por tu nombre real de GitHub y autentícate con el método normal de GitHub.

```bash
git init
git add .
git commit -m "Teclado Zetario 2.1"
git branch -M main
git remote add origin https://github.com/TU_USUARIO/Teclado-Zetario.git
git push -u origin main
```

La raíz del repositorio debe quedar así:

```text
.github/
  workflows/
    build-apk.yml
app/
  src/main/
  build.gradle
docs/
tests/
.gitignore
build.gradle
gradle.properties
settings.gradle
README.md
```

## Activar en un teléfono Android

1. Abre la app Teclado Zetario.
2. Pulsa **1. Activar en ajustes**, habilita el método de entrada cuando aparezca en la lista.
3. Regresa y pulsa **2. Elegir Teclado Zetario**. Selecciona el teclado.
4. Pulsa el texto del cuaderno para probarlo. El teclado viene con el modo ZET seleccionado inicialmente. Puedes cambiar a LAT en la barra superior.
5. El botón 🌐 permite regresar a tu teclado habitual.

El manifiesto declara soporte desde Android 6 (API 23); el proyecto se compila con SDK 35 y está destinado también a teléfonos Android 12 como el Tecno Spark 10C. No se ha probado en un teléfono real.

## Escrituras y modos

- **ZET**: introduce los caracteres privados U+E000–U+E01C. Cada tecla muestra el glifo original y su equivalencia latina.
- **LAT**: introduce la romanización, útil en WhatsApp u otras aplicaciones sin fuente zetaria.
- **Nombre** en ZET: introduce la marca muda q del sistema de escritura. En LAT se usa **Mayús**.
- CH y LL son signos individuales en modo ZET; en LAT introducen sus dígrafos.
- **123** da acceso a números y puntuación. Espacio, borrar, entrada y selector de teclado completan los controles.
- El cuaderno muestra la romanización y la vista previa nativa, permite copiar ambos formatos y guardar una imagen PNG mediante el selector de documentos de Android.

La app incorpora las tres fuentes **Digital, Monumental y Manuscrito**. Se cambia el estilo desde su pantalla principal. El teclado recoge la selección cuando se vuelve a abrir. Las fuentes conservan las mismas 29 asignaciones y ligaduras originales.

### Límite Unicode, importante

Instalar un IME no sustituye la fuente de todo Android. En aplicaciones sin los glifos puede aparecer un cuadro vacío al introducir ZET. Usa LAT, usa el editor integrado, o comparte la imagen PNG. Para la futura aplicación Zetaria se debe empaquetar la tipografía TTF correspondiente y usarla en los elementos de texto. La representación nativa utiliza puntos de uso privado; no se trata de una escritura asignada oficialmente por Unicode.

## Firma: actualizar sin reinstalar

Por defecto se genera un APK de pruebas **firmado con una clave debug distinta en cada runner limpio**. Android puede rechazar instalar una nueva compilación encima de otra si sus firmas difieren. Para probar otra versión puedes desinstalar la anterior (se perderán los ajustes de la app).

Si prefieres que todas tus compilaciones tengan la misma firma de pruebas, configura opcionalmente **ZETARIO_DEBUG_KEYSTORE_B64** como secret de GitHub Actions. Genera tu propia clave en un equipo con Java (no subas el archivo a Git):

```bash
keytool -genkeypair -v -keystore zetario-debug.keystore -storetype JKS \
  -storepass android -keypass android -alias androiddebugkey \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -dname "CN=Zetario Debug,O=Zetaria"
```

Codifica el archivo en base64, sin saltos de línea (por ejemplo en Linux):

```bash
base64 -w 0 zetario-debug.keystore
```

En el repositorio: **Settings → Secrets and variables → Actions → New repository secret**. Usa el nombre indicado y pega el resultado. Guarda tu archivo de clave en un lugar privado. La siguiente ejecución lo restaurará temporalmente y firmará el debug de forma consistente. No publiques la clave ni el valor del secreto; es para desarrollo. El APK sigue siendo una compilación debug, no destinada a distribución pública en Play Store. Para una publicación oficial prepara una firma release propia, con configuración específica y contraseñas diferentes.

## Compilación local (opcional)

Java 17, Android SDK 35, Build Tools 35.0.0, Gradle 8.7 y Android Gradle Plugin 8.6.1. No se incluye binario de Gradle Wrapper: el workflow descarga Gradle 8.7 mediante setup-gradle. Para usar una instalación local de Gradle:

```bash
gradle :app:assembleDebug :app:lintDebug
```

El APK queda en `app/build/outputs/apk/debug/app-debug.apk`. Si quieres generar el wrapper, ejecuta `gradle wrapper --gradle-version 8.7` con los requisitos previos instalados.

## Privacidad

No contiene permiso INTERNET, publicidad, analítica ni dependencias de bibliotecas de interfaz externas. El IME escribe únicamente en la conexión activa de Android. No guarda un historial de lo escrito. Las preferencias guardan el modo y estilo de fuente; las acciones de copiar y exportar son explícitas.

## Comprobaciones

La prueba de Java verifica el mapeo de 29 signos, los dos dígrafos, nombres y una ida y vuelta entre PUA y romanización. La integridad de las seis tipografías y los XML fue comprobada; el YAML y la sintaxis Java fueron validados. **No se ejecutó la compilación Android completa ni la instalación en un dispositivo en el entorno de preparación**, por falta del SDK y Gradle. El workflow ejecuta compilación, Android Lint, verificación de firma y comprobación del manifiesto del APK.

- Android: https://developer.android.com/build/releases/about-agp
- Gradle Actions: https://github.com/gradle/actions
- Descarga de artefactos: https://docs.github.com/en/actions/how-tos/manage-workflow-runs/download-workflow-artifacts

Conserva el crédito al alfabeto original: diseño de Orlando Heredia, Zetario 2.0. El proyecto no declara una licencia de distribución en nombre del creador; puede elegirla al publicar el nuevo repositorio.
