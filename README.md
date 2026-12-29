# Pichincha Transferencias

App Android (Kotlin) que escucha las notificaciones de transferencias recibidas del Banco Pichincha y las reenvía automáticamente a un grupo o chat de Telegram mediante un bot.

## Descargar e instalar el APK

Descarga la última versión desde **[Releases](https://github.com/darlock777/pichincha-transferencias-jefe/releases/latest)**.

Descarga directa (v1.0.2, APK de release firmado): https://github.com/darlock777/pichincha-transferencias-jefe/releases/download/v1.0.2/PichinchaTransferencias-v1.0.2.apk

> La v1.0.0 era un APK de depuración (debug). Usa la **v1.0.2** o superior.

### Permisos

La app pide **únicamente el acceso a notificaciones** (permiso especial que se activa en Ajustes; la app abre ese ajuste y muestra el estado). No solicita ubicación, contactos, cámara, almacenamiento ni ningún otro permiso de riesgo. El manifiesto solo declara `INTERNET` (permiso normal que Android no pregunta al usuario), necesario para enviar los mensajes a Telegram.

### Si Android muestra una advertencia de "app peligrosa" o "app desconocida"

Es normal en cualquier APK instalado fuera de Play Store; no significa que el archivo esté dañado. Para instalarlo:

1. **Desinstala antes cualquier versión anterior** de la app (la v1.0.0 debug tiene otra firma y Android no deja actualizarla: da error "App no instalada"). Ajustes → Apps → Pichincha Transferencias → Desinstalar.
2. **Permite instalar apps desconocidas** para la app con la que abres el APK (Chrome, Archivos, WhatsApp…): Ajustes → Aplicaciones → Acceso especial → Instalar apps desconocidas → elige la app → Permitir.
3. Cuando aparezca el aviso de **Play Protect** ("App no segura" / "App bloqueada"), pulsa **Más detalles → Instalar de todos modos**. Si no aparece esa opción, abre Play Store → foto de perfil → Play Protect → ⚙ (ajustes) → desactiva temporalmente "Analizar apps en busca de amenazas", instala el APK y vuelve a activarlo.
4. En **Xiaomi/HyperOS**, si lo bloquea la "verificación de apps", desactívala temporalmente en Ajustes → Privacidad/Protección.
5. Al abrir la app por primera vez, pulsa **Permitir acceso a notificaciones** y activa el interruptor de **Pichincha Transferencias**. Ese permiso especial de Android no se puede pedir con un popup: se concede en la pantalla de ajustes que abre la app.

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
