package com.ute.techdash.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ute.techdash.ui.ajustes.PantallaAjustes
import com.ute.techdash.ui.hardware.DashboardHardware
import com.ute.techdash.ui.hardware.gps.PantallaGPS
import com.ute.techdash.ui.hardware.sensores.PantallaSensores
import com.ute.techdash.ui.media.PantallaStreaming
import com.ute.techdash.ui.multimedia.PantallaMultimedia
import com.ute.techdash.ui.notificaciones.PantallaConfigFCM
import com.ute.techdash.ui.notificaciones.PantallaNotificacionesLocales
import com.ute.techdash.ui.permisos.PantallaPermisos
import com.ute.techdash.ui.tareas.PantallaTareas

@Composable
fun TechDashNavGraph() {
    val navController = rememberNavController()
    NavHost(navController, startDestination = "dashboard") {
        composable("dashboard")     { PantallaDashboard(navController) }
        composable("permisos")      {
            PantallaPermisos(
                onTodosConcedidos = {
                    navController.navigate("dashboard") {
                        popUpTo("permisos") { inclusive = true }
                    }
                }
            )
        }
        composable("multimedia")    { PantallaMultimedia() }
        composable("gps")           { PantallaGPS() }
        composable("sensores")      { PantallaSensores() }
        composable("hardware")      { DashboardHardware() }
        composable("ajustes")       { PantallaAjustes() }
        composable("tareas")        { PantallaTareas() }
        composable("notificaciones"){ PantallaNotificacionesLocales() }
        composable("config_fcm")    { PantallaConfigFCM() }
        composable("streaming")     { PantallaStreaming() }
    }
}
