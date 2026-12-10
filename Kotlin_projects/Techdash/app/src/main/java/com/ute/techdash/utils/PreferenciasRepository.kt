package com.ute.techdash.utils

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

// Extensión de Context — crea una sola instancia del DataStore
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "preferencias_app")

// Claves tipadas para cada preferencia
object PreferenciasKeys {
    val MODO_OSCURO     = booleanPreferencesKey("modo_oscuro")
    val NOMBRE_USUARIO  = stringPreferencesKey("nombre_usuario")
    val TAMANO_FUENTE   = intPreferencesKey("tamano_fuente")
    val PRIMERA_VEZ     = booleanPreferencesKey("primera_vez")
    val TOKEN_SESION    = stringPreferencesKey("token_sesion")
    val ULTIMA_BUSQUEDA = stringPreferencesKey("ultima_busqueda")
}

class PreferenciasRepository(private val context: Context) {

    // ── Lectura ──────────────────────────────────────────────────────

    val modoOscuro: Flow<Boolean> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { prefs -> prefs[PreferenciasKeys.MODO_OSCURO] ?: false }

    val nombreUsuario: Flow<String> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { prefs -> prefs[PreferenciasKeys.NOMBRE_USUARIO] ?: "" }

    val tamanioFuente: Flow<Int> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { prefs -> prefs[PreferenciasKeys.TAMANO_FUENTE] ?: 16 }

    val esPrimeraVez: Flow<Boolean> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { prefs -> prefs[PreferenciasKeys.PRIMERA_VEZ] ?: true }

    val tokenSesion: Flow<String?> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { prefs -> prefs[PreferenciasKeys.TOKEN_SESION] }

    // ── Escritura ────────────────────────────────────────────────────

    suspend fun setModoOscuro(activo: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[PreferenciasKeys.MODO_OSCURO] = activo
        }
    }

    suspend fun setNombreUsuario(nombre: String) {
        context.dataStore.edit { prefs ->
            prefs[PreferenciasKeys.NOMBRE_USUARIO] = nombre
        }
    }

    suspend fun setTamanioFuente(tamano: Int) {
        context.dataStore.edit { prefs ->
            prefs[PreferenciasKeys.TAMANO_FUENTE] = tamano.coerceIn(12, 24)
        }
    }

    suspend fun marcarPrimeraVezCompletada() {
        context.dataStore.edit { prefs ->
            prefs[PreferenciasKeys.PRIMERA_VEZ] = false
        }
    }

    suspend fun guardarToken(token: String) {
        context.dataStore.edit { prefs ->
            prefs[PreferenciasKeys.TOKEN_SESION] = token
        }
    }

    suspend fun cerrarSesion() {
        context.dataStore.edit { prefs ->
            prefs.remove(PreferenciasKeys.TOKEN_SESION)
            prefs.remove(PreferenciasKeys.NOMBRE_USUARIO)
        }
    }

    // Limpiar todas las preferencias
    suspend fun limpiarTodo() {
        context.dataStore.edit { it.clear() }
    }
}
