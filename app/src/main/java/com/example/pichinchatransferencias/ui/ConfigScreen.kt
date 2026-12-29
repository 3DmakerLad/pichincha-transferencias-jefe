@Composable
fun ConfigScreen(navegarAtras: () -> Unit) {
    var token by remember { mutableStateOf("") }
    var chatId by remember { mutableStateOf("") }
    var mostrandoErrores por remember { false }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp) {
            it -> it -> i
        }
    ) {
        Text(
            text = "Configuración Bot Telegram",
            style = MaterialTheme.typography.h5,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Campo Token
        OutlinedTextField(
            value = token,
            onValueChange = { token = it },
            label = { Text("Token de BotFather") },
            supportingText = {
                if (token.isNotBlank()) {
                    Text("Token guardado", style = MaterialTheme.typography.bodySmall)
                } else {
                    Text("Obtenlo en @BotFather", style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.error))
                }
            }
        )

        // Campo Chat ID
        OutlinedTextField(
            value = chatId,
            onValueChange = { chatId = it },
            label = { Text("Chat ID del Grupo") },
            supportingText = {
                if (chatId.isNotBlank()) {
                    Text("Grupo configurado", style = MaterialTheme.typography.bodySmall)
                } else {
                    Text("Crea un grupo y añade el bot", style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.error))
                }
            }
        )

        // Botón Guardar
        OutlinedButton(
            onClick = {
                // Aquí guardaríamos token y chatId en SharedPreferences/DataStore
                // Por ahora solo mostramos un toast simulado
                Toast.makeText(
                    LocalContext.current,
                    "Guardando configuración...\nToken: $token\nChat ID: $chatId",
                    Toast.LENGTH_LONG
                ).show()
            },
            text = "Guardar configuración"
        )

        // Botón Probar envío
        Button(
            onClick = {
                // Lógica de prueba: intentar enviar un mensaje de prueba
                if (token.isNotBlank() && chatId.isNotBlank()) {
                    Toast.makeText(
                        LocalContext.current,
                        "Probando envío a Telegram...",
                        Toast.LENGTH_SHORT
                    ).show()
                    // Aquí llamaríamos a la función de envío
                } else {
                    Toast.makeText(
                        LocalContext.current,
                        "Faltan rellenar token y chat ID",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            text = "Probar envío"
        )

        // Botón para conceder permiso de notificaciones
        OutlinedButton(
            onClick = {
                // Abrir Ajustes > Aplicaciones > Acceso a notificaciones
                val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_PERMISSION)
                    .data(Uri.parse("package:${context.packageName}"))
                if (intent.resolveActivity(LocalContext.current.packageManager) != null) {
                    contexto.startActivity(intent)
                } else {
                    // Alternativa: Ajustes generales
                    val intentGeneral = Intent(Settings.ACTION_NOTIFICATION_SETTINGS)
                        .putExtra("app_package", context.packageName)
                        .putExtra("app_uid", context.applicationContext.applicationInfo.uid)
                    contexto.startActivity(intentGeneral)
                }
            },
            text = "Conceder permiso de notificaciones"
        )

        // Texto informativo
        Text(
            text = "La app permanecerá en segundo plano y reenviará notificaciones\n del Banco Pichincha al grupo de Telegram seleccionado.",
            style = MaterialTheme.typography.body2,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}