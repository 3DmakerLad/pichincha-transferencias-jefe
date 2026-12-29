# AGENTS.md — Guía para continuar este proyecto (para una IA o desarrollador en otra PC)

Este archivo resume el estado, la arquitectura y las tareas pendientes de la app **Pichincha Transferencias**.
Léelo antes de modificar cualquier archivo.

## 1. Qué es la app

App Android nativa (Kotlin, Views + Material 3) que:

1. Escucha las notificaciones del sistema con un `NotificationListenerService`.
2. Filtra solo las notificaciones de la app del banco configurada (por defecto `com.pichincha.banca.movil`).
3. Interpreta el texto de la notificación con `ParserBancoPichincha` (monto, cliente, referencia, fecha/hora).
4. Guarda las transferencias detectadas en un historial local (máx. 50, en SharedPreferences como JSON).
5. Reenvía cada transferencia nueva como mensaje de texto a un grupo/chat de Telegram usando la Bot API (`sendMessage`).

La pantalla principal permite configurar token del bot, chat ID y paquete del banco; probar el envío; abrir los ajustes de acceso a notificaciones; y ver/limpiar el historial.

## 2. Estado actual

- El proyecto **compila** (`assembleDebug` y `assembleRelease`) y las **pruebas unitarias pasan** (`testDebugUnitTest`, 22/22: 20 del parser + 2 de formato de Telegram).
- Versiones: AGP 8.2.2, Gradle 8.2 (wrapper incluido), Kotlin 1.9.22, compileSdk/targetSdk 34, minSdk 26, JDK 17. `versionCode = 7`, `versionName = "1.0.6"`.
- **Reintentos y pendientes (v1.0.6)**: `TransferenciaData.enviada` (por defecto `false`; los registros viejos del JSON sin el campo se leen como `true` para no reenviar historial antiguo). `TransferenciaStore.pendientes()` y `marcarEnviada()`. `network/EnvioPendientes.enviar()` (sincronizado, envía de la más antigua a la más reciente y se detiene al primer fallo) lo usan el servicio (al llegar una notificación) y `MainActivity` (auto en `onResume`/al guardar si el reenvío está activo, y botón `btnReintentar`). En el historial, `item_historial.tvEstadoEnvio` muestra "⏳ Pendiente de envío" y `btnReintentar` aparece con el conteo.
- **Parser (v1.0.6)**: además de lo anterior, `PALABRAS_EXCLUIDAS` descarta operaciones fallidas/rechazadas/canceladas/revertidas; nuevos montos (`USD`, sufijo `USD`, "por 85,50" sin símbolo, prioridad `MONTO/IMPORTE/VALOR` → `por $` → `USD` → `$` → sufijo USD → sin símbolo); nombres con "de parte de", "enviado por", "a la cuenta de", "transferencia [recibida] de NOMBRE" (lookahead de mayúscula con `(?-i:...)`); referencias con "Número de operación/transacción/comprobante", "Comprobante/Operación #"; fechas con mes en letras y horas `14h30`/con segundos. Pruebas en `ParserBancoPichinchaTest` (20) y `TelegramClientTest` (2).
- **Reenvío automático (Iniciar / Detener registro)**: `ConfigStore.reenvioActivo` (clave `reenvio_activo`; si nunca se ha tocado, por defecto es `telegramConfigurado`). `TransferenciaListenerService.onNotificationPosted` sale sin procesar si está en `false` (no guarda historial ni envía). En la UI es la tarjeta `Reenvío automático` (`tvEstadoReenvio`, `btnServicio`, `btnBateria`); `MainActivity.alternarReenvio()` exige permiso de notificaciones y Telegram configurado para iniciar. `btnBateria` abre `Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS`. El token y chat ID ya se podían editar en cualquier momento (se leen de `ConfigStore` en cada notificación); la UI lo indica en `subtitulo_telegram`.
- **Interfaz (v1.0.4)**: rediseño Material 3 en azul/amarillo (colores Pichincha) con encabezado degradado (`drawable/bg_header.xml`), tarjetas redondeadas (`EstiloTarjeta` en `themes.xml`) para permiso, Telegram e historial, campos `EstiloCampo`, iconos vectoriales `ic_bell`, `ic_send`, `ic_history` sobre círculo amarillo (`bg_icono.xml`) y cada transferencia en `layout/item_historial.xml` (`ItemHistorialBinding` en `MainActivity.mostrarHistorial`). El ícono de la app es amarillo con el check azul. Tema claro (`Theme.Material3.Light.NoActionBar`).
- **Permisos**: la app solo pide acceso a notificaciones (permiso especial, vía ajustes del sistema; `MainActivity` muestra un diálogo al abrir si no está concedido). El manifiesto solo declara `INTERNET` (permiso normal, no pregunta al usuario) para Telegram. NO agregar permisos de riesgo (ubicación, contactos, almacenamiento, etc.).
- **Ajuste restringido (Android 13+)**: las apps instaladas fuera de Play Store tienen bloqueado el interruptor de acceso a notificaciones. Se desbloquea en Ajustes → Apps → Pichincha Transferencias → ⋮ → "Permitir ajustes restringidos" (el menú ⋮ a veces aparece solo después de intentar activar el interruptor una vez). Por ADB: `adb shell appops set com.example.pichinchatransferencias ACCESS_RESTRICTED_SETTINGS allow` y `adb shell cmd notification allow_listener com.example.pichinchatransferencias/.service.TransferenciaListenerService`. El diálogo de permiso de `MainActivity` tiene un botón "Información de la app" (`Settings.ACTION_APPLICATION_DETAILS_SETTINGS`) para llegar rápido a ese menú. Está documentado en el README.
- No hay `local.properties` ni `keystore.properties` en el repo (están en `.gitignore`): cada PC debe crearlos.
- **Firma de release**: `app/build.gradle.kts` lee `keystore.properties` (raíz del proyecto) si existe y firma con esa clave; si no existe, `assembleRelease` genera un APK sin firmar y `assembleDebug` sigue funcionando igual.
  - En la PC original: keystore en `C:\Users\USUARIO\AndroidKeys\pichincha-release.jks`, alias `pichincha`; las contraseñas están en `keystore.properties` de la raíz del proyecto (`C:\Users\USUARIO\AndroidProjects\pichincha-transferencias-jefe\keystore.properties`; la copia antigua estaba en `D:\pichincha-transferencias-jefe`, unidad que ya no está conectada). NO se suben al repo. Hay que respaldar ambos archivos: sin ellos no se pueden publicar actualizaciones que instalen sobre la versión anterior.
  - En otra PC: pedir el keystore o generar uno nuevo (`keytool -genkeypair ...`) y crear `keystore.properties` con `storeFile`, `storePassword`, `keyAlias`, `keyPassword`. Ojo: un APK firmado con otra clave NO se instala encima del existente (hay que desinstalar antes).
- GitHub Releases publicadas: `v1.0.6` (reintento de envíos pendientes + parser mejorado + más pruebas), `v1.0.5` (Iniciar/Detener registro y ajustes de batería), `v1.0.4` (interfaz rediseñada), `v1.0.3` (ayuda de "Ajuste restringido"), `v1.0.2`, `v1.0.1` y `v1.0.0` (debug antigua, obsoleta).
- Sin CI todavía.

## 3. Cómo compilar y probar

Requisitos en la PC nueva: **JDK 17**, **Android SDK** con `platforms;android-34`, `build-tools;34.0.0` y `platform-tools` (Android Studio los instala; si no, usar `sdkmanager`). El wrapper descarga Gradle 8.2 solo.

Windows (PowerShell):

```powershell
# Opción A: Android Studio → abrir la carpeta y sincronizar Gradle.
# Opción B: línea de comandos
$env:JAVA_HOME = "C:\ruta\al\jdk-17"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
# Si no existe local.properties:
# Set-Content local.properties "sdk.dir=C\:\\Users\\TU_USUARIO\\AppData\\Local\\Android\\Sdk"

.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon
.\gradlew.bat assembleRelease --no-daemon   # APK firmado si existe keystore.properties
```

- APK debug: `app\build\outputs\apk\debug\app-debug.apk`
- APK release: `app\build\outputs\apk\release\app-release.apk` (firmado con esquema v2; verificar con `apksigner verify --verbose --print-certs`)
- También existe `compilar.bat` (ejecuta `gradlew.bat assembleDebug --no-daemon`).
- **Instalación por USB (ADB)**: el README tiene la guía paso a paso ("Instalar por USB (Depuración USB / ADB)") y el script `instalar_por_usb.bat <apk>` para Windows. Sirve cuando Play Protect bloquea la instalación desde el teléfono; no requiere cambios en la app. La app solo debe pedir acceso a notificaciones (no agregar permisos).
- Instalar en un teléfono con depuración USB: `adb install -r app\build\outputs\apk\debug\app-debug.apk`
- Ver logs del servicio: `adb logcat -s TransferenciaListener Telegram`

## 4. Mapa de archivos

```
settings.gradle.kts / build.gradle.kts / gradle.properties   Configuración Gradle
gradle/wrapper/ + gradlew(.bat)                             Wrapper de Gradle 8.2
compilar.bat                                                Script de compilación (Windows)
instalar_por_usb.bat                                        Instala un APK por USB con ADB (alternativa a Play Protect)
app/build.gradle.kts                                        Configuración del módulo :app
app/src/main/AndroidManifest.xml                            Activity launcher + servicio listener
app/src/main/java/com/example/pichinchatransferencias/
  ui/MainActivity.kt                 Pantalla de configuración, prueba e historial (ViewBinding)
  service/TransferenciaListenerService.kt  NotificationListenerService
  model/ParserBancoPichincha.kt      Parser de texto de notificación (lógica pura, testeable)
  model/TransferenciaData.kt         Data class (monto, nombreTransferente, codigoReferencia, fechaHora, textoCompleto)
  data/ConfigStore.kt                SharedPreferences de configuración (token, chat ID, paquete banco)
  data/TransferenciaStore.kt         Historial JSON + deduplicación por clave
  network/TelegramClient.kt          POST a https://api.telegram.org/bot<token>/sendMessage + formateo del mensaje
  network/EnvioPendientes.kt         Envío/reintento sincronizado de las transferencias pendientes
app/src/main/res/
  layout/activity_main.xml           UI: encabezado + tarjetas (permiso, Telegram, historial)
  layout/item_historial.xml          Ítem de transferencia en el historial (monto, fecha, cliente, ref.)
  values/strings.xml, colors.xml, themes.xml (paleta Pichincha, EstiloTarjeta, EstiloCampo)
  drawable/bg_header.xml, bg_icono.xml, bg_item_historial.xml, ic_bell.xml, ic_send.xml, ic_history.xml, ic_power.xml
  drawable/ic_launcher_foreground.xml + mipmap-anydpi-v26/ic_launcher*.xml (ícono adaptativo amarillo/azul)
app/src/test/java/.../ParserBancoPichinchaTest.kt   Pruebas JUnit 4 del parser
```

## 5. Flujo de datos

1. Llega una notificación → `TransferenciaListenerService.onNotificationPosted(sbn)`.
2. Se descarta si `!ConfigStore.reenvioActivo` (registro detenido) o si `sbn.packageName != ConfigStore.paqueteBanco`.
3. Se toma el texto: `EXTRA_BIG_TEXT` → `EXTRA_TEXT` → `EXTRA_TITLE`.
4. `ParserBancoPichincha.parsearSms(texto)` devuelve `TransferenciaData?` (null si es OTP/clave o no es transferencia).
5. `TransferenciaStore.agregarSiNueva()` deduplica (misma clave = no se duplica) y guarda como pendiente (`enviada = false`, máx. 50).
6. Si hay token y chat ID, `EnvioPendientes.enviar()` envía a Telegram la nueva y las pendientes en un `ExecutorService` de un solo hilo; cada éxito se marca con `marcarEnviada()`. Si falla, queda pendiente para el próximo reintento.
7. `MainActivity` en `onResume` actualiza estado del permiso de listener e historial.

## 6. Decisiones de diseño

- **Sin Room/Compose/WorkManager**: se simplificó a Views + SharedPreferences JSON + `HttpURLConnection` para reducir dependencias y facilitar la compilación. Si se necesita reintento offline, agregar WorkManager.
- **Parser puro en `model`**: no depende de Android, por eso se prueba con JUnit local.
- **Monto normalizado** a formato decimal con punto y 2 decimales (`1.234,56` → `1234.56`; `85,50` → `85.50`).
- **Bloqueo de seguridad**: si el texto contiene OTP, CLAVE, INICIO DE SESIÓN, CÓDIGO DE VERIFICACIÓN/SEGURIDAD o TOKEN DE SEGURIDAD, se descarta.
- **Mensaje Telegram en texto plano** (sin `parse_mode`) para evitar problemas de escape.
- **Token en SharedPreferences sin cifrar** (privadas de la app). Ver tareas pendientes.

## 7. Tareas pendientes / cómo seguir

Mejoras sugeridas (en orden de prioridad):

1. **Validar el parser con notificaciones reales** de la app del Banco Pichincha (Ecuador): ajustar `ParserBancoPichincha.kt` y añadir casos a `ParserBancoPichinchaTest.kt`. Formatos alternativos a cubrir: “Recibiste una transferencia de…”, “Transferencia exitosa…”, montos sin `$`, referencias con prefijos distintos.
2. **Confirmar el paquete real** de la app del banco. Por defecto se usa `com.pichincha.banca.movil`; se puede cambiar desde la UI. Para verificarlo en el teléfono: `adb shell pm list packages | findstr -i pichincha`.
3. **Reintentos**: si falla el envío a Telegram (sin internet), hoy solo se registra en log. Encolar pendientes (WorkManager/Room o guardar en `TransferenciaStore` un flag `enviada` y reintentar).
4. **Seguridad del token**: usar `EncryptedSharedPreferences` (`androidx.security:security-crypto`) o DataStore cifrado.
5. **Notificaciones propias opcionales**: mostrar una notificación local de confirmación/error (requiere permiso `POST_NOTIFICATIONS` en Android 13+).
6. **Pruebas instrumentadas** y pruebas de `TransferenciaStore`/`TelegramClient` (este último con MockWebServer o inyección de URL).
7. **Firma de release** (keystore fuera del repo) y quizá workflow de GitHub Actions para `assembleDebug` + tests.
8. **Idioma**: la UI está en español; si se agrega otro idioma, crear `values-en/strings.xml`.

## 8. Reglas para agentes

- No subir a Git: `local.properties`, keystores (`*.jks`, `*.keystore`), tokens reales de Telegram ni `app/build/`.
- Mantener el texto de la UI en español y el `applicationId` actual salvo petición expresa.
- Ejecutar antes de cada commit: `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon`.
- Actualizar este archivo y `README.md` si se cambia la arquitectura o se agregan funciones.
- El repo remoto es `https://github.com/darlock777/pichincha-transferencias-jefe` (rama `main`).
