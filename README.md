# Pichincha Transferencias

App Android (Kotlin) que escucha las notificaciones de transferencias recibidas del Banco Pichincha y las reenvía automáticamente a un grupo o chat de Telegram mediante un bot.

![Pichincha Transferencias](docs/portada.png)

## Capturas

| Pantalla principal | Mensajes en Telegram |
| --- | --- |
| <img src="docs/capturas/app-principal.png" alt="Pantalla principal: permiso, reenvío automático, conexión con Telegram e historial" width="300"> | <img src="docs/capturas/telegram-grupo.png" alt="Transferencias reenviadas por el bot al grupo de Telegram" width="300"> |

> Imágenes ilustrativas de la interfaz (v1.0.6) con datos de ejemplo; los campos de configuración muestran valores ficticios.

## Descargar e instalar el APK

Descarga la última versión desde **[Releases](https://github.com/darlock777/pichincha-transferencias-jefe/releases/latest)**.

Descarga directa (v1.0.6, APK de release firmado): https://github.com/darlock777/pichincha-transferencias-jefe/releases/download/v1.0.6/PichinchaTransferencias-v1.0.6.apk

> La v1.0.0 era un APK de depuración (debug). Usa la **v1.0.6** o superior.

### Permisos

La app pide **únicamente el acceso a notificaciones** (permiso especial que se activa en Ajustes; la app abre ese ajuste y muestra el estado). No solicita ubicación, contactos, cámara, almacenamiento ni ningún otro permiso de riesgo. El manifiesto solo declara `INTERNET` (permiso normal que Android no pregunta al usuario), necesario para enviar los mensajes a Telegram.

### No me deja activar el interruptor de notificaciones ("Ajuste restringido")

En **Android 13 o superior**, las apps instaladas fuera de Play Store tienen bloqueado el acceso a notificaciones: al intentar activar el interruptor aparece **"Ajuste restringido"** o el interruptor está gris. Se desbloquea así:

1. Abre **Ajustes → Apps → Pichincha Transferencias** (o mantén pulsado el icono de la app → **Información de la app**; en la app también puedes pulsar **Permitir acceso a notificaciones → Información de la app**).
2. Pulsa el menú **⋮** (tres puntos, arriba a la derecha) y elige **"Permitir ajustes restringidos"** (puede llamarse "Allow restricted settings").
3. Confirma con tu huella, patrón o PIN.
4. Vuelve a **Ajustes → Notificaciones → Acceso a notificaciones** (o **Ajustes → Aplicaciones → Acceso especial → Acceso a notificaciones**) y activa el interruptor de **Pichincha Transferencias**.

> Si el menú **⋮** no muestra "Permitir ajustes restringidos", primero pulsa **Permitir acceso a notificaciones** en la app e intenta activar el interruptor una vez; después repite los pasos 1 y 2.
>
> En **Xiaomi/HyperOS** suele estar en: Ajustes → Apps → Administrar apps → Pichincha Transferencias → ⋮ → Permitir ajustes restringidos (o Ajustes → Privacidad → Protección → Ajustes restringidos).

**Alternativa por USB (ADB)** con el teléfono conectado y Depuración USB activada:

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb shell appops set com.example.pichinchatransferencias ACCESS_RESTRICTED_SETTINGS allow
& $adb shell cmd notification allow_listener com.example.pichinchatransferencias/.service.TransferenciaListenerService
```

El primer comando quita la restricción y el segundo activa el acceso a notificaciones directamente (equivale a encender el interruptor). Para comprobar que quedó activo, abre la app: debe decir **"✔ Acceso a notificaciones activado"**.

### Si Android muestra una advertencia de "app peligrosa" o "app desconocida"

Es normal en cualquier APK instalado fuera de Play Store; no significa que el archivo esté dañado. Para instalarlo:

1. **Desinstala antes cualquier versión anterior** de la app (la v1.0.0 debug tiene otra firma y Android no deja actualizarla: da error "App no instalada"). Ajustes → Apps → Pichincha Transferencias → Desinstalar.
2. **Permite instalar apps desconocidas** para la app con la que abres el APK (Chrome, Archivos, WhatsApp…): Ajustes → Aplicaciones → Acceso especial → Instalar apps desconocidas → elige la app → Permitir.
3. Cuando aparezca el aviso de **Play Protect** ("App no segura" / "App bloqueada"), pulsa **Más detalles → Instalar de todos modos**. Si no aparece esa opción, abre Play Store → foto de perfil → Play Protect → ⚙ (ajustes) → desactiva temporalmente "Analizar apps en busca de amenazas", instala el APK y vuelve a activarlo.
4. En **Xiaomi/HyperOS**, si lo bloquea la "verificación de apps", desactívala temporalmente en Ajustes → Privacidad/Protección.
5. Al abrir la app por primera vez, pulsa **Permitir acceso a notificaciones** y activa el interruptor de **Pichincha Transferencias**. Ese permiso especial de Android no se puede pedir con un popup: se concede en la pantalla de ajustes que abre la app. Si el interruptor está bloqueado ("Ajuste restringido"), mira la sección [No me deja activar el interruptor de notificaciones](#no-me-deja-activar-el-interruptor-de-notificaciones-ajuste-restringido).

### Instalar por USB (Depuración USB / ADB) — alternativa si Play Store bloquea

Si Play Protect bloquea la instalación del APK, puedes instalar la app por cable USB usando **ADB**, sin pasar por Play Store.

**1. Preparar el teléfono (activar Depuración USB):**

1. Abre **Ajustes → Acerca del teléfono** (o "Información del teléfono") y toca **Número de compilación** 7 veces hasta que diga "Ya eres desarrollador".
2. Ve a **Ajustes → Sistema → Opciones de desarrollador** y activa **Depuración USB**.
   - En Xiaomi/HyperOS activa también **Instalar vía USB**.
3. Conecta el teléfono a la PC con un cable USB de datos (no solo de carga).
4. En el teléfono aparece el aviso **"¿Permitir depuración USB?"**: márcalo y pulsa **Permitir** (si no aparece, desconecta y reconecta el cable o cambia el modo USB a "Transferencia de archivos").

**2. Preparar la PC (ADB):**

- Ya viene con Android Studio: carpeta `C:\Users\TU_USUARIO\AppData\Local\Android\Sdk\platform-tools\adb.exe`.
- Si no lo tienes, descarga [platform-tools de Android](https://developer.android.com/tools/releases/platform-tools), descomprímelo y usa la ruta donde quede `adb.exe`.

**3. Descargar el APK e instalarlo** (PowerShell, en la carpeta que elijas):

```powershell
# Descargar el APK v1.0.6
Invoke-WebRequest -Uri "https://github.com/darlock777/pichincha-transferencias-jefe/releases/download/v1.0.6/PichinchaTransferencias-v1.0.6.apk" -OutFile "PichinchaTransferencias-v1.0.6.apk"

# Ruta de adb (ajústala si lo tienes en otro lado)
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"

# Comprobar que el teléfono está conectado y autorizado (debe decir "device")
& $adb devices

# Instalar (el -r actualiza si ya existe una versión con la misma firma)
& $adb install -r "PichinchaTransferencias-v1.0.6.apk"

# Opcional: activar el acceso a notificaciones sin tocar el teléfono
& $adb shell appops set com.example.pichinchatransferencias ACCESS_RESTRICTED_SETTINGS allow
& $adb shell cmd notification allow_listener com.example.pichinchatransferencias/.service.TransferenciaListenerService
```

Al final de la instalación debe aparecer **`Success`**. También puedes hacer doble clic en **`instalar_por_usb.bat`** del repositorio pasando la ruta del APK como argumento: `instalar_por_usb.bat PichinchaTransferencias-v1.0.6.apk`.

**Problemas frecuentes con ADB:**

| Mensaje | Solución |
| --- | --- |
| No aparece ningún teléfono en `adb devices` | Cable de datos, Depuración USB activada, aceptar el aviso "Permitir depuración USB" en el teléfono. |
| El teléfono aparece como `unauthorized` | Desbloquea el teléfono y acepta el aviso "Permitir depuración USB" (marca "Siempre permitir"). |
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` o "signatures do not match" | Desinstala la versión anterior de la app e intenta de nuevo. |
| `INSTALL_FAILED_USER_RESTRICTED` (Xiaomi/MIUI) | Activa **Instalar vía USB** en Opciones de desarrollador e inicia sesión en tu cuenta Mi. |
| Play Protect bloquea incluso por ADB | Play Store → perfil → Play Protect → ⚙ → desactiva temporalmente "Analizar apps en busca de amenazas" y reintenta. |

## Características

- Escucha las notificaciones solo de la app del banco configurada (por defecto `com.pichincha.banca.movil`).
- Extrae monto, cliente, código de referencia y fecha/hora del texto de la notificación.
- Descarta notificaciones de seguridad (OTP, claves, códigos de verificación).
- Reenvía cada transferencia nueva a Telegram usando la Bot API.
- Guarda un historial local de las últimas 50 transferencias detectadas y evita reenvíos duplicados.
- Interfaz Material 3 en azul y amarillo: encabezado, tarjetas para permiso, reenvío automático, conexión con Telegram e historial, con el estado del permiso destacado en verde/rojo y cada transferencia en su propia tarjeta (monto, cliente, referencia y fecha).
- **Botón Iniciar / Detener registro**: pausa o reanuda el reenvío cuando quieras sin quitar el permiso de notificaciones ni desinstalar la app. Mientras está detenido no se procesa ni se guarda nada.
- **Bot/chat editables en cualquier momento**: el token y el chat ID se pueden cambiar desde la app y se aplican al instante al pulsar **Guardar** (no hace falta reinstalar).
- **Acceso directo a los ajustes de batería** para evitar que Android pause la app en segundo plano.
- **Reintento de envíos fallidos**: si no hay internet o Telegram falla, la transferencia queda marcada como **"⏳ Pendiente de envío"** en el historial y se reintenta automáticamente al llegar otra notificación, al volver a la app o al guardar la configuración; también hay un botón **Reintentar envío (N pendientes)**.
- **Parser mejorado**: reconoce más formatos de notificación (montos en USD, montos sin `$`, nombres en mayúsculas, fechas con mes en letras, horas tipo `14h30`, número de operación/comprobante, etc.) y descarta transferencias rechazadas, fallidas o revertidas.
- Pantalla de configuración con validación, prueba de envío, estado del permiso de acceso a notificaciones e historial.

## Requisitos

- Android 8.0 (API 26) o superior.
- Un bot de Telegram y el chat ID de un grupo/chat donde el bot pueda escribir.
- Para compilar: JDK 17 y Android SDK con `platforms;android-34` y `build-tools;34.0.0` (Android Studio o `sdkmanager`). Gradle 8.2 se descarga con el wrapper incluido.

## Configuración en el teléfono

1. **Crea el bot**: en Telegram habla con [@BotFather](https://t.me/BotFather), usa `/newbot` y copia el token que te da.
2. **Obtén el chat ID**: agrega el bot a tu grupo, envía un mensaje y consulta `https://api.telegram.org/bot<TU_TOKEN>/getUpdates` para ver el `chat.id` (los grupos suelen empezar con `-100`).
3. Instala la app (ver [Descargar e instalar el APK](#descargar-e-instalar-el-apk)) y abre **Pichincha Transferencias**.
4. Ingresa el **token**, el **chat ID** y, si hace falta, el **paquete de la app del banco**. Pulsa **Guardar configuración**.
5. Pulsa **Probar envío**: debe llegar un mensaje de prueba al grupo.
6. Pulsa **Permitir acceso a notificaciones** y activa el interruptor de **Pichincha Transferencias** en los ajustes del sistema. Si aparece bloqueado o dice "Ajuste restringido", sigue los pasos de [No me deja activar el interruptor de notificaciones](#no-me-deja-activar-el-interruptor-de-notificaciones-ajuste-restringido).
7. En la tarjeta **Reenvío automático** pulsa **Iniciar registro** (si ya guardaste la configuración y el permiso está activo, queda iniciado solo). Cuando quieras pausar el reenvío, pulsa **Detener registro**; para reanudarlo, **Iniciar registro**.
8. Si Android pausa la app en segundo plano, pulsa **Abrir ajustes de batería** (o ve a Ajustes → Apps → Pichincha Transferencias → Batería) y elige **Sin restricciones**.
9. Cuando llegue una notificación de transferencia del banco, la app la detectará y la reenviará al grupo.

> **Cambiar de bot o de grupo más adelante**: edita el **token** o el **chat ID** en la tarjeta *Conexión con Telegram*, pulsa **Guardar** y luego **Probar envío** para comprobar el nuevo destino. Los cambios se aplican de inmediato; no hace falta reinstalar ni volver a dar permisos.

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
