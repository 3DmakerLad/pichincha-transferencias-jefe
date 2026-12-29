@echo off
setlocal
cd /d "%~dp0"

if "%~1"=="" (
  echo Uso: instalar_por_usb.bat ruta\al\PichinchaTransferencias-v1.0.2.apk
  echo.
  echo Descarga el APK desde:
  echo https://github.com/darlock777/pichincha-transferencias-jefe/releases/latest
  echo.
  echo Antes debes activar "Depuracion USB" en el telefono y aceptar el aviso
  echo "Permitir depuracion USB" al conectarlo a la PC.
  pause
  exit /b 1
)

set "APK=%~1"
if not exist "%APK%" (
  echo No se encontro el APK: %APK%
  pause
  exit /b 1
)

set "ADB=adb"
where adb >nul 2>nul
if errorlevel 1 (
  if exist "%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe" (
    set "ADB=%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe"
  ) else (
    echo No se encontro adb.
    echo Instala Android platform-tools y agrega adb al PATH, o descargalo de:
    echo https://developer.android.com/tools/releases/platform-tools
    pause
    exit /b 1
  )
)

echo Comprobando telefono conectado...
"%ADB%" devices
echo.
echo Instalando %APK% ...
"%ADB%" install -r "%APK%"
if errorlevel 1 (
  echo.
  echo No se pudo instalar. Revisa:
  echo  - Que el telefono este desbloqueado y hayas aceptado "Permitir depuracion USB".
  echo  - Que "Depuracion USB" este activada en Opciones de desarrollador.
  echo  - Desinstala la version anterior si el error habla de firmas distintas.
  echo  - En Xiaomi/HyperOS activa "Instalar via USB".
) else (
  echo.
  echo Instalacion completada. Abre "Pichincha Transferencias" en el telefono.
)
echo.
pause
