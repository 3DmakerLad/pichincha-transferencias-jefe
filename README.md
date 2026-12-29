# Pichincha Transferencias

App Android (Kotlin) que escucha las notificaciones de transferencias recibidas del Banco Pichincha y las reenvía automáticamente a un grupo o chat de Telegram mediante un bot.

## Descargar el APK

Descarga la última versión desde **[Releases](https://github.com/darlock777/pichincha-transferencias-jefe/releases/latest)** (`app-debug.apk`). Es un APK de depuración (debug), instalable en Android 8.0 o superior permitiendo la instalación de orígenes desconocidos.

Descarga directa: https://github.com/darlock777/pichincha-transferencias-jefe/releases/download/v1.0.0/app-debug.apk

## Características

- Escucha las notificaciones solo de la app del banco configurada (por defecto `com.pichincha.banca.movil`).
- Extrae monto, cliente, código de referencia y fecha/hora del texto de la notificación.
- Descarta notificaciones de seguridad (OTP, claves, códigos de verificación).
- Reenvía cada transferencia nueva a Telegram usando la Bot API.
- Guarda un historial local de las últimas 50 transferencias detectadas y evita reenvíos duplicados.
- Pantalla de configuración con validación, prueba de envío, estado del permiso de acceso a notificaciones e historial.

## Requisitos

- Android 8.0 (API 26) o superior.
- Un bot de Telegram y el chat ID de un grupo/chat donde el bot pueda escribir.
- Para compilar: JDK 17 y Android SDK con `platforms;android-34` y `build-tools;34.0.0` (Android Studio o `sdkmanager`). Gradle 8.2 se descarga con el wrapper incluido.

## Configuración en el teléfono

1. **Crea el bot**: en Telegram habla con [@BotFather](https://t.me/BotFather), usa `/newbot` y copia el token que te da.
2. **Obtén el chat ID**: agrega el bot a tu grupo, envía un mensaje y consulta `https://api.telegram.org/bot<TU_TOKEN>/getUpdates` para ver el `chat.id` (los grupos suelen empezar con `-100`).
3. Instala la app (`app-debug.apk`) y abre **Pichincha Transferencias**.
4. Ingresa el **token**, el **chat ID** y, si hace falta, el **paquete de la app del banco**. Pulsa **Guardar configuración**.
5. Pulsa **Probar envío**: debe llegar un mensaje de prueba al grupo.
6. Pulsa **Permitir acceso a notificaciones** y activa el interruptor de **Pichincha Transferencias** en los ajustes del sistema.
7. Cuando llegue una notificación de transferencia del banco, la app la detectará y la reenviará al grupo.

> **Paquete del banco**: el valor por defecto es `com.pichincha.banca.movil`. Si tu versión de la app del banco usa otro paquete, cámbialo en la pantalla de configuración. Puedes verificarlo con `adb shell pm list packages | findstr -i pichincha`.

## Compilar

Desde Android Studio: abre la carpeta del proyecto y sincroniza Gradle.

Desde la terminal (Windows):

```powershell
# Ajusta las rutas si es necesario
$env:JAVA_HOME = "C:\ruta\al\jdk-17"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
Set-Content local.properties "sdk.dir=C\:\\Users\\TU_USUARIO\\AppData\\Local\\Android\\Sdk"

.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon
```

También puedes ejecutar `compilar.bat`.

- APK: `app\build\outputs\apk\debug\app-debug.apk`
- Instalar: `adb install -r app\build\outputs\apk\debug\app-debug.apk`
- Pruebas unitarias del parser: `.\gradlew.bat testDebugUnitTest`

## Estructura

```
app/src/main/java/com/example/pichinchatransferencias/
  ui/MainActivity.kt                       Pantalla de configuración e historial
  service/TransferenciaListenerService.kt  Escucha de notificaciones
  model/ParserBancoPichincha.kt            Parser del texto de la notificación
  model/TransferenciaData.kt               Modelo de datos
  data/ConfigStore.kt                      Configuración (SharedPreferences)
  data/TransferenciaStore.kt               Historial local y deduplicación
  network/TelegramClient.kt                Envío a la Bot API de Telegram
app/src/test/java/…/ParserBancoPichinchaTest.kt  Pruebas unitarias del parser
```

Para instrucciones detalladas de continuación (para otra IA o desarrollador), consulta [`AGENTS.md`](AGENTS.md).

## Privacidad y avisos

- El token del bot y el chat ID se guardan en las `SharedPreferences` privadas de la app; no se incluyen en el repositorio.
- La app solo procesa notificaciones cuyo paquete coincida con el paquete del banco configurado.
- Proyecto no oficial, sin relación con Banco Pichincha. Úsalo únicamente con tus propias cuentas y notificaciones.
- El parser se basa en patrones de texto y puede requerir ajustes según la redacción real de las notificaciones del banco.

## Licencia

Sin licencia definida.
