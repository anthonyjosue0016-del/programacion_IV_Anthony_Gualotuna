package com.ute.techdash.notificaciones

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AccionesNotificacionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val tareaId = intent.getIntExtra("tarea_id", -1)
        val notifId = intent.getIntExtra("notif_id", -1)

        when (intent.action) {
            "COMPLETAR_TAREA" -> {
                println("Tarea $tareaId marcada como completada desde notificación")
                NotificacionesHelper.cancelar(context, notifId)
            }
            "ELIMINAR_TAREA"  -> {
                println("Tarea $tareaId eliminada desde notificación")
                NotificacionesHelper.cancelar(context, notifId)
            }
        }
    }
}
