package com.ute.techdash.notificaciones

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.ute.techdash.MainActivity

class MiFirebaseMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        val titulo   = message.notification?.title ?: message.data["titulo"] ?: "Notificación"
        val cuerpo   = message.notification?.body  ?: message.data["cuerpo"] ?: ""
        val pantalla = message.data["pantalla"]

        println("FCM recibido — Tipo: ${if (message.notification != null) "notification" else "data"}")
        println("Título: $titulo | Cuerpo: $cuerpo | Pantalla: $pantalla")

        if (isAppEnPrimerPlano()) {
            mostrarNotificacionLocal(titulo, cuerpo, pantalla)
        }
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        println("Nuevo token FCM: $token")
        enviarTokenAlBackend(token)
    }

    private fun mostrarNotificacionLocal(
        titulo:   String,
        cuerpo:   String,
        pantalla: String?
    ) {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            pantalla?.let { putExtra("destino", it) }
        }
        NotificacionesHelper.conAccion(
            context      = this,
            id           = System.currentTimeMillis().toInt(),
            titulo       = titulo,
            mensaje      = cuerpo,
            textoAccion  = "Abrir",
            intentAccion = intent
        )
    }

    private fun enviarTokenAlBackend(token: String) {
        println("Registrando token en el backend: $token")
    }

    private fun isAppEnPrimerPlano(): Boolean {
        val activityManager = getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager ?: return false
        val appProcesses    = activityManager.runningAppProcesses ?: return false
        return appProcesses.any {
            it.importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND
                    && it.processName == packageName
        }
    }
}
