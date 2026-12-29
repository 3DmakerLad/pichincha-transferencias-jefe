# Pichincha Transferencias

App Android (Kotlin) que escucha las notificaciones de transferencias recibidas del Banco Pichincha y las reenvía a un grupo de Telegram mediante un bot.

## Estado

Proyecto en desarrollo. La estructura y el código aún están incompletos y no compilan en su estado actual.

## Estructura

- `app/src/main/java/com/example/pichinchatransferencias/model/` – modelo de datos y parser de notificaciones.
- `app/src/main/java/com/example/pichinchatransferencias/service/` – servicio de escucha de notificaciones.
- `app/src/main/java/com/example/pichinchatransferencias/ui/` – pantalla de configuración (token y chat ID de Telegram).

## Configuración

El token del bot de Telegram y el chat ID no están incluidos en el repositorio; deben configurarse en la app.

## Licencia

Sin licencia definida.
